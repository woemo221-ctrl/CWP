package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AwardDefinition
import com.example.data.AwardProgressItem
import com.example.data.CommunityMessage
import com.example.data.CwpReferenceCatalog
import com.example.data.CwpRepository
import com.example.data.CwpSection
import com.example.data.EarnedAwardRecord
import com.example.data.FunnelLead
import com.example.data.GeminiChatTurn
import com.example.data.GeminiRequestState
import com.example.data.JobApplication
import com.example.data.JobListing
import com.example.data.MemberDirectoryEntry
import com.example.data.PaymentIntentRecord
import com.example.data.PledgeEntry
import com.example.data.PoolCheckin
import com.example.data.PoolTeam
import com.example.data.PrivateMessage
import com.example.data.PrivateThread
import com.example.data.SkillProfile
import com.example.data.SponsorEntry
import com.example.data.SponsorRateTier
import com.example.data.UiState
import com.example.data.VentureProposal
import com.example.data.WishListItem
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

class CwpViewModel(
    private val repository: CwpRepository,
    val currentUserId: String,
    val currentUserName: String,
) : ViewModel() {

    private val _selectedSection = MutableStateFlow(CwpSection.PLEDGE)
    val selectedSection: StateFlow<CwpSection> = _selectedSection.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _selectedPrivateThreadId = MutableStateFlow<String?>(null)
    val selectedPrivateThreadId: StateFlow<String?> = _selectedPrivateThreadId.asStateFlow()

    private val _geminiHistory = MutableStateFlow<List<GeminiChatTurn>>(emptyList())
    val geminiHistory: StateFlow<List<GeminiChatTurn>> = _geminiHistory.asStateFlow()

    private val _geminiRequestState = MutableStateFlow<GeminiRequestState>(GeminiRequestState.Idle)
    val geminiRequestState: StateFlow<GeminiRequestState> = _geminiRequestState.asStateFlow()

    private var lastFailedGeminiPrompt: Pair<String, Boolean>? = null
    private var geminiStreamJob: Job? = null

    private val geminiModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are the Collective Wealth Project (CWP) Strategy Co-Pilot for WoeCo.
                    Ground every answer in CWP's real transparent charter:
                    - Mission: 10,000 people at ${'$'}100/month (${'$'}1,000,000/month, ${'$'}12,000,000/year) building businesses, buying land, and creating jobs in low-income communities.
                    - Manager Rule: "The manager eats only when the ventures win." (10% of profits only).
                    - Honesty Disclosure: WoeCo is a for-profit business, not a 501(c)(3). Gifts are not tax-deductible. Cash App handle is ${'$'}gtuclean.
                    - Capital Split: 40% Ventures & Land Acquisition, 25% Community & Wish List (1,000 monthly winners capped at ${'$'}100), 15% Operations & Tech, 10% Capital Reserve Buffer, 5% Outreach & Money Pools, 5% Legal, Compliance & Audit.
                    - Save-First Timeline: Dec 2026 Sign & Lock Founding Seats -> Jan 1, 2027 Money Begins -> All 2027 Save -> Jan 2028 Build Begins.
                    - Venture #1: Madison County, Missouri — 28.52 wooded acres, ${'$'}93,995 acquisition target, hybrid on/off-grid log cabin mini resort.
                    - App Sections: Pledge (${'$'}10/${'$'}25/${'$'}50/${'$'}100 ladder), Ventures, Jobs, Money Pool Game (30/60/90-day runs), Wish List, Skill Builder, Donate/Pay, Sponsors, Outreach Funnel, Investor Kit, Community & Private Chat, Badges & Awards.
                    Keep answers clear, structured, actionable, and concise. Never claim contributions are tax-deductible.
                    """.trimIndent()
                )
            },
        )
    }

    init {
        viewModelScope.launch {
            repository.ensureMemberDirectoryEntry(currentUserName)
        }
    }

    private fun <T> Flow<List<T>>.toUiStateFlow(label: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val publicPledges: StateFlow<UiState<List<PledgeEntry>>> =
        repository.observePublicPledges()
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("pledges")

    val myPledges: StateFlow<UiState<List<PledgeEntry>>> =
        repository.observeMyPledges(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("my pledges")

    val ventureProposals: StateFlow<UiState<List<VentureProposal>>> =
        repository.observeVentureProposals()
            .map { list -> list.sortedByDescending { it.endorsementsCount } }
            .toUiStateFlow("venture proposals")

    val jobListings: StateFlow<UiState<List<JobListing>>> =
        repository.observeJobListings()
            .map { list ->
                list.sortedWith(
                    compareByDescending<JobListing> { it.pinnedSponsor }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }
            .toUiStateFlow("job listings")

    val myJobApplications: StateFlow<UiState<List<JobApplication>>> =
        repository.observeMyJobApplications(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("my job applications")

    val poolTeams: StateFlow<UiState<List<PoolTeam>>> =
        repository.observePoolTeams()
            .map { list -> list.sortedByDescending { it.points } }
            .toUiStateFlow("money pool squads")

    val poolCheckins: StateFlow<UiState<List<PoolCheckin>>> =
        repository.observePoolCheckins()
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("money pool check-ins")

    val wishItems: StateFlow<UiState<List<WishListItem>>> =
        repository.observeWishItems()
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("wish items")

    val skillProfiles: StateFlow<UiState<List<SkillProfile>>> =
        repository.observeSkillProfiles()
            .map { list -> list.sortedByDescending { it.endorsementsCount } }
            .toUiStateFlow("skill profiles")

    val sponsors: StateFlow<UiState<List<SponsorEntry>>> =
        repository.observeSponsors()
            .map { list -> list.sortedByDescending { it.monthlyRateUsd } }
            .toUiStateFlow("sponsors")

    val funnelLeads: StateFlow<UiState<List<FunnelLead>>> =
        repository.observeFunnelLeads(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("funnel leads")

    val paymentIntents: StateFlow<UiState<List<PaymentIntentRecord>>> =
        repository.observePaymentIntents(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("payment intents")

    val earnedAwards: StateFlow<UiState<List<EarnedAwardRecord>>> =
        repository.observeEarnedAwards(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("earned awards")

    val memberDirectory: StateFlow<UiState<List<MemberDirectoryEntry>>> =
        repository.observeMemberDirectory()
            .map { list -> list.filter { it.userId != currentUserId }.sortedBy { it.displayName } }
            .toUiStateFlow("member directory")

    val communityMessages: StateFlow<UiState<List<CommunityMessage>>> =
        repository.observeCommunityMessages()
            .map { list -> list.sortedBy { it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("community chat")

    val privateThreads: StateFlow<UiState<List<PrivateThread>>> =
        repository.observePrivateThreads(currentUserId)
            .map { list -> list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("private threads")

    @OptIn(ExperimentalCoroutinesApi::class)
    val activePrivateMessages: StateFlow<UiState<List<PrivateMessage>>> =
        _selectedPrivateThreadId
            .flatMapLatest { threadId ->
                if (threadId.isNullOrBlank()) {
                    flowOf(emptyList())
                } else {
                    repository.observePrivateMessages(threadId, currentUserId)
                        .map { list -> list.sortedBy { it.createdAt ?: Timestamp(0, 0) } }
                }
            }
            .toUiStateFlow("private messages")

    private data class CapitalActivitySnapshot(
        val pledgeCount: Long,
        val activatedPledgeCount: Long,
        val ventureProposalCount: Long,
    )

    private data class PoolAndCommunitySnapshot(
        val launchedPoolCount: Long,
        val checkinCount: Long,
        val maxStreak: Long,
        val reachedGoalCount: Long,
        val skillProfileCount: Long,
        val communityMessageCount: Long,
        val advancedLeadCount: Long,
    )

    private val capitalActivityFlow: Flow<CapitalActivitySnapshot> = combine(
        myPledges,
        ventureProposals,
    ) { pledgesState, venturesState ->
        val pledges = (pledgesState as? UiState.Success)?.data.orEmpty()
        val ventures = (venturesState as? UiState.Success)?.data.orEmpty()
        CapitalActivitySnapshot(
            pledgeCount = pledges.size.toLong(),
            activatedPledgeCount = pledges.count { it.status == "activated" }.toLong(),
            ventureProposalCount = ventures.count { it.userId == currentUserId }.toLong(),
        )
    }

    private val poolAndCommunityActivityFlow: Flow<PoolAndCommunitySnapshot> = combine(
        poolTeams,
        poolCheckins,
        skillProfiles,
        communityMessages,
        funnelLeads,
    ) { teamsState, checkinsState, skillsState, chatState, leadsState ->
        val teams = (teamsState as? UiState.Success)?.data.orEmpty()
        val myCheckins = (checkinsState as? UiState.Success)?.data.orEmpty().filter { it.userId == currentUserId }
        val myParticipatedTeamIds = (teams.filter { it.userId == currentUserId }.map { it.id } +
            myCheckins.map { it.teamId }).toSet()
        val mySquads = teams.filter { it.id in myParticipatedTeamIds }
        val mySkills = (skillsState as? UiState.Success)?.data.orEmpty().filter { it.userId == currentUserId }
        val myChats = (chatState as? UiState.Success)?.data.orEmpty().filter { it.userId == currentUserId }
        val myLeads = (leadsState as? UiState.Success)?.data.orEmpty()

        PoolAndCommunitySnapshot(
            launchedPoolCount = teams.count { it.userId == currentUserId }.toLong(),
            checkinCount = myCheckins.size.toLong(),
            maxStreak = mySquads.maxOfOrNull { it.streakDays } ?: 0L,
            reachedGoalCount = mySquads.count { it.savedAmountUsd >= it.goalAmountUsd }.toLong(),
            skillProfileCount = mySkills.size.toLong(),
            communityMessageCount = myChats.size.toLong(),
            advancedLeadCount = myLeads.count { it.stage in listOf("MEMBER", "ADVOCATE") }.toLong(),
        )
    }

    val awardProgress: StateFlow<List<AwardProgressItem>> = combine(
        capitalActivityFlow,
        poolAndCommunityActivityFlow,
        earnedAwards,
    ) { cap, comm, claimedState ->
        val claimedMap = (claimedState as? UiState.Success)?.data.orEmpty()
            .associateBy { it.awardId }

        CwpReferenceCatalog.awardDefinitions.map { def ->
            val current = when (def.id) {
                "founding_seat" -> cap.pledgeCount
                "activated_builder" -> cap.activatedPledgeCount
                "pool_captain" -> comm.launchedPoolCount
                "steady_saver" -> comm.checkinCount
                "streak_keeper" -> comm.maxStreak
                "goal_finisher" -> comm.reachedGoalCount
                "venture_architect" -> cap.ventureProposalCount
                "skill_certified" -> comm.skillProfileCount
                "town_hall_voice" -> comm.communityMessageCount
                "outreach_advocate" -> comm.advancedLeadCount
                else -> 0L
            }
            val claimedRecord = claimedMap[def.id]
            AwardProgressItem(
                definition = def,
                current = current.coerceAtMost(def.target),
                claimed = claimedRecord != null,
                claimedAt = claimedRecord?.createdAt,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CwpReferenceCatalog.awardDefinitions.map {
            AwardProgressItem(definition = it, current = 0L, claimed = false)
        },
    )

    fun selectSection(section: CwpSection) {
        _selectedSection.value = section
    }

    fun selectPrivateThread(threadId: String?) {
        _selectedPrivateThreadId.value = threadId
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showStatus(message: String) {
        _statusMessage.value = message
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            val result = block()
            _statusMessage.value = result.fold(
                onSuccess = { successMessage },
                onFailure = { it.localizedMessage ?: "Action could not be completed." },
            )
        }
    }

    fun createPledge(
        displayName: String,
        tierAmount: Long,
        seatNumber: Long,
        note: String?,
        visibility: String,
    ) = runAction("Founding pledge recorded on the live ledger.") {
        repository.createPledge(displayName, tierAmount, seatNumber, note, visibility)
    }

    fun activatePledge(pledgeId: String, tierAmount: Long) =
        runAction("Pledge marked Activated.") {
            repository.activatePledge(pledgeId, tierAmount)
        }

    fun createVentureProposal(
        proposerName: String,
        title: String,
        location: String,
        acres: Double,
        estimatedCostUsd: Long,
        summary: String,
        offGridHybrid: Boolean,
    ) = runAction("Venture proposal published.") {
        repository.createVentureProposal(
            proposerName, title, location, acres, estimatedCostUsd, summary, offGridHybrid
        )
    }

    fun endorseVentureProposal(proposalId: String, currentCount: Long) =
        runAction("Venture proposal endorsed (+1).") {
            repository.endorseVentureProposal(proposalId, currentCount)
        }

    fun createJobListing(
        title: String,
        ventureName: String,
        location: String,
        compensation: String,
        jobType: String,
        pinnedSponsor: Boolean,
    ) = runAction("Job opening posted to board.") {
        repository.createJobListing(title, ventureName, location, compensation, jobType, pinnedSponsor)
    }

    fun submitJobApplication(
        jobId: String,
        jobTitle: String,
        ventureName: String,
        applicantName: String,
        contactHandle: String,
        skillsSummary: String,
    ) = runAction("Application submitted privately.") {
        repository.submitJobApplication(
            jobId, jobTitle, ventureName, applicantName, contactHandle, skillsSummary
        )
    }

    fun createMoneyPoolRun(
        teamName: String,
        captainName: String,
        city: String,
        runDays: Long,
        goalTitle: String,
        goalAmountUsd: Long,
        membersCount: Long,
    ) = runAction("${runDays}-Day Money Pool squad launched.") {
        repository.createMoneyPoolRun(
            teamName, captainName, city, runDays, goalTitle, goalAmountUsd, membersCount
        )
    }

    fun logMoneyPoolCheckin(
        team: PoolTeam,
        memberName: String,
        amountUsd: Long,
        note: String?,
    ) = runAction("Saved \$$amountUsd toward ${team.goalTitle} (+10 pts).") {
        repository.logMoneyPoolCheckin(team, memberName, amountUsd, note)
    }

    fun submitWishItem(
        requesterName: String,
        itemTitle: String,
        category: String,
        amountUsd: Long,
        story: String?,
    ) = runAction("Free Wish List entry submitted.") {
        repository.submitWishItem(requesterName, itemTitle, category, amountUsd, story)
    }

    fun createSkillProfile(
        memberName: String,
        headline: String,
        level: String,
        skills: List<String>,
    ) = runAction("Skill Builder portfolio published.") {
        repository.createSkillProfile(memberName, headline, level, skills)
    }

    fun endorseSkillProfile(profileId: String, currentCount: Long) =
        runAction("Member endorsed (+1).") {
            repository.endorseSkillProfile(profileId, currentCount)
        }

    fun createSponsorEntry(
        sponsorName: String,
        tier: SponsorRateTier,
        tagline: String,
    ) = runAction("Sponsor added to the Sponsors Wall.") {
        repository.createSponsorEntry(sponsorName, tier, tagline)
    }

    fun captureFunnelLead(
        fullName: String,
        email: String,
        phone: String?,
        city: String,
        interestArea: String,
    ) = runAction("Lead captured in your outreach pipeline.") {
        repository.captureFunnelLead(fullName, email, phone, city, interestArea)
    }

    fun advanceFunnelLeadStage(leadId: String, nextStage: String) =
        runAction("Lead moved to $nextStage.") {
            repository.advanceFunnelLeadStage(leadId, nextStage)
        }

    fun logPaymentRouteIntent(amountUsd: Long, purpose: String, riskAccepted: Boolean) =
        runAction("Risk terms logged. Routing to Cash App \$gtuclean.") {
            repository.logPaymentRouteIntent(amountUsd, purpose, riskAccepted)
        }

    fun sendCommunityMessage(channel: String, body: String) =
        runAction("Sent to #$channel") {
            repository.sendCommunityMessage(currentUserName, channel, body)
        }

    fun openPrivateChatWith(member: MemberDirectoryEntry) {
        viewModelScope.launch {
            val result = repository.openOrCreatePrivateThread(
                otherUserId = member.userId,
                otherDisplayName = member.displayName,
                myDisplayName = currentUserName,
            )
            result.onSuccess { threadId ->
                _selectedPrivateThreadId.value = threadId
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Unable to open private chat."
            }
        }
    }

    fun sendPrivateMessage(thread: PrivateThread, body: String) =
        runAction("Private message sent") {
            repository.sendPrivateMessage(thread, currentUserName, body)
        }

    fun claimAward(definition: AwardDefinition) =
        runAction("Award unlocked: ${definition.title} (+${definition.xp} XP)!") {
            repository.claimEarnedAwards(listOf(definition))
        }

    fun claimAllReadyAwards(items: List<AwardProgressItem>) {
        val ready = items.filter { it.readyToClaim }.map { it.definition }
        if (ready.isEmpty()) return
        val totalXp = ready.sumOf { it.xp }
        runAction("Claimed ${ready.size} award(s) for +$totalXp XP!") {
            repository.claimEarnedAwards(ready)
        }
    }

    fun sendGeminiPrompt(prompt: String, includeLiveSnapshot: Boolean = true) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        val currentState = _geminiRequestState.value
        if (currentState is GeminiRequestState.Loading || currentState is GeminiRequestState.Streaming) return

        val priorTurns = _geminiHistory.value
        _geminiHistory.value = priorTurns + GeminiChatTurn(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed,
        )
        launchGeminiStream(
            priorTurns = priorTurns,
            userPrompt = trimmed,
            includeLiveSnapshot = includeLiveSnapshot,
        )
    }

    fun retryLastGeminiPrompt() {
        val failed = lastFailedGeminiPrompt ?: return
        val currentState = _geminiRequestState.value
        if (currentState is GeminiRequestState.Loading || currentState is GeminiRequestState.Streaming) return
        val priorTurns = _geminiHistory.value.dropLastWhile { it.isUser }
        launchGeminiStream(
            priorTurns = priorTurns,
            userPrompt = failed.first,
            includeLiveSnapshot = failed.second,
        )
    }

    fun clearGeminiChat() {
        geminiStreamJob?.cancel()
        lastFailedGeminiPrompt = null
        _geminiHistory.value = emptyList()
        _geminiRequestState.value = GeminiRequestState.Idle
    }

    private fun launchGeminiStream(
        priorTurns: List<GeminiChatTurn>,
        userPrompt: String,
        includeLiveSnapshot: Boolean,
    ) {
        geminiStreamJob?.cancel()
        geminiStreamJob = viewModelScope.launch {
            _geminiRequestState.value = GeminiRequestState.Loading
            lastFailedGeminiPrompt = userPrompt to includeLiveSnapshot

            val effectivePrompt = if (includeLiveSnapshot) {
                val seats = (publicPledges.value as? UiState.Success)?.data?.size ?: 0
                val mySeatCount = (myPledges.value as? UiState.Success)?.data?.size ?: 0
                val squadsCount = (poolTeams.value as? UiState.Success)?.data?.size ?: 0
                val claimedAwards = awardProgress.value.count { it.claimed }
                val totalAwards = awardProgress.value.size
                val xp = awardProgress.value.filter { it.claimed }.sumOf { it.definition.xp }
                val rank = CwpReferenceCatalog.rankForXp(xp).title
                """
                [Live CWP Snapshot: Member=$currentUserName | Public Founding Seats=$seats/10000 | My Pledges=$mySeatCount | Money Pool Squads=$squadsCount | Rank=$rank ($claimedAwards/$totalAwards awards)]
                
                $userPrompt
                """.trimIndent()
            } else {
                userPrompt
            }

            val accumulatedText = StringBuilder()
            try {
                val historyContents = priorTurns.map { turn ->
                    content(if (turn.isUser) "user" else "model") {
                        text(turn.text)
                    }
                }
                val chat = geminiModel.startChat(history = historyContents)
                withTimeout(60_000L) {
                    chat.sendMessageStream(effectivePrompt).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulatedText.append(chunkText)
                            _geminiRequestState.value =
                                GeminiRequestState.Streaming(accumulatedText.toString())
                        }
                    }
                }
                val finalText = accumulatedText.toString().trim()
                if (finalText.isNotBlank()) {
                    lastFailedGeminiPrompt = null
                    _geminiHistory.value = _geminiHistory.value + GeminiChatTurn(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = finalText,
                    )
                    _geminiRequestState.value = GeminiRequestState.Idle
                } else {
                    _geminiRequestState.value =
                        GeminiRequestState.Error("Gemini returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini streaming timed out", e)
                _geminiRequestState.value =
                    GeminiRequestState.Error("Gemini request timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                _geminiRequestState.value = GeminiRequestState.Error(
                    e.localizedMessage ?: "Gemini request failed. Check connection and App Check status."
                )
            }
        }
    }

    private companion object {
        const val TAG = "CwpViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
