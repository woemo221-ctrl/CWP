package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CwpRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private inline fun <reified T> observePublicQuery(
        collectionPath: String,
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(collectionPath)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, collectionPath)
                    }
                    throw error
                }
        )
    }

    private inline fun <reified T> observeUserSubcollection(
        userId: String,
        subcollection: String,
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch; refusing cross-user read." }
        val path = "users/$userId/$subcollection"
        emitAll(
            db.collection("users").document(userId).collection(subcollection)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicPledges(): Flow<List<PledgeEntry>> = observePublicQuery("pledges")

    fun observeMyPledges(userId: String): Flow<List<PledgeEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "pledges"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { it.toObjects(PledgeEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeVentureProposals(): Flow<List<VentureProposal>> = observePublicQuery("venture_proposals")
    fun observeJobListings(): Flow<List<JobListing>> = observePublicQuery("job_listings")
    fun observeMyJobApplications(userId: String): Flow<List<JobApplication>> =
        observeUserSubcollection(userId, "job_applications")
    fun observePoolTeams(): Flow<List<PoolTeam>> = observePublicQuery("pool_teams")
    fun observePoolCheckins(): Flow<List<PoolCheckin>> = observePublicQuery("pool_checkins")
    fun observeWishItems(): Flow<List<WishListItem>> = observePublicQuery("wish_items")
    fun observeSkillProfiles(): Flow<List<SkillProfile>> = observePublicQuery("skill_profiles")
    fun observeSponsors(): Flow<List<SponsorEntry>> = observePublicQuery("sponsors")
    fun observeFunnelLeads(userId: String): Flow<List<FunnelLead>> =
        observeUserSubcollection(userId, "funnel_leads")
    fun observePaymentIntents(userId: String): Flow<List<PaymentIntentRecord>> =
        observeUserSubcollection(userId, "payment_intents")
    fun observeEarnedAwards(userId: String): Flow<List<EarnedAwardRecord>> =
        observeUserSubcollection(userId, "earned_awards")
    fun observeMemberDirectory(): Flow<List<MemberDirectoryEntry>> = observePublicQuery("member_directory")
    fun observeCommunityMessages(): Flow<List<CommunityMessage>> = observePublicQuery("community_messages")

    fun observePrivateThreads(userId: String): Flow<List<PrivateThread>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "private_threads"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { it.toObjects(PrivateThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePrivateMessages(threadId: String, userId: String): Flow<List<PrivateMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "private_threads/$threadId/messages"
        emitAll(
            db.collection("private_threads").document(threadId).collection("messages")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { it.toObjects(PrivateMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureMemberDirectoryEntry(displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "member_directory/$uid"
        return try {
            val docRef = db.collection("member_directory").document(uid)
            val snap = docRef.get().await()
            val cleanName = displayName.trim().ifBlank { "WoeCo Member" }.take(60)
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "roleTag" to "WoeCo Member",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "roleTag" to "WoeCo Member",
                        "visibility" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createPledge(
        displayName: String,
        tierAmount: Long,
        seatNumber: Long,
        note: String?,
        visibility: String,
    ): Result<Unit> {
        var docPath = "pledges"
        return try {
            val uid = requireUserId()
            require(tierAmount in CwpReferenceCatalog.pledgeLadder) { "Tier must be $10, $25, $50, or $100." }
            require(seatNumber in 1L..10_000L) { "Seat number must be between 1 and 10,000." }
            val cleanName = displayName.trim().ifBlank { "WoeCo Member" }.take(60)
            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(200)
            val cleanVisibility = if (visibility == "private") "private" else "public"
            val docRef = db.collection("pledges").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "tierAmount" to tierAmount,
                "seatNumber" to seatNumber,
                "note" to cleanNote,
                "visibility" to cleanVisibility,
                "status" to "pledged",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun activatePledge(pledgeId: String, tierAmount: Long): Result<Unit> {
        val docPath = "pledges/$pledgeId"
        return try {
            requireUserId()
            require(pledgeId.isNotBlank())
            require(tierAmount in CwpReferenceCatalog.pledgeLadder)
            db.collection("pledges").document(pledgeId).update(
                mapOf(
                    "tierAmount" to tierAmount,
                    "status" to "activated",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createVentureProposal(
        proposerName: String,
        title: String,
        location: String,
        acres: Double,
        estimatedCostUsd: Long,
        summary: String,
        offGridHybrid: Boolean,
    ): Result<Unit> {
        var docPath = "venture_proposals"
        return try {
            val uid = requireUserId()
            require(title.trim().length >= 2) { "Title must be at least 2 characters." }
            require(location.trim().length >= 2) { "Location must be at least 2 characters." }
            require(acres > 0.0 && acres <= 100_000.0) { "Acres must be greater than 0." }
            require(estimatedCostUsd in 1000L..100_000_000L) { "Estimated cost must be >= $1,000." }
            require(summary.trim().length >= 5) { "Summary must be at least 5 characters." }
            val docRef = db.collection("venture_proposals").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "proposerName" to proposerName.trim().ifBlank { "Member" }.take(60),
                "title" to title.trim().take(80),
                "location" to location.trim().take(80),
                "acres" to acres,
                "estimatedCostUsd" to estimatedCostUsd,
                "summary" to summary.trim().take(400),
                "offGridHybrid" to offGridHybrid,
                "endorsementsCount" to 0L,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun endorseVentureProposal(proposalId: String, currentCount: Long): Result<Unit> {
        val docPath = "venture_proposals/$proposalId"
        return try {
            requireUserId()
            db.collection("venture_proposals").document(proposalId).update(
                mapOf(
                    "endorsementsCount" to currentCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createJobListing(
        title: String,
        ventureName: String,
        location: String,
        compensation: String,
        jobType: String,
        pinnedSponsor: Boolean,
    ): Result<Unit> {
        var docPath = "job_listings"
        return try {
            val uid = requireUserId()
            require(title.trim().length >= 2) { "Job title required." }
            require(ventureName.trim().length >= 2) { "Venture name required." }
            require(location.trim().length >= 2) { "Location required." }
            require(compensation.trim().length >= 2) { "Compensation required." }
            val validType = jobType.takeIf { it in listOf("Full-Time", "Part-Time", "Contract", "Apprentice") } ?: "Full-Time"
            val docRef = db.collection("job_listings").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(80),
                "ventureName" to ventureName.trim().take(80),
                "location" to location.trim().take(80),
                "compensation" to compensation.trim().take(60),
                "jobType" to validType,
                "pinnedSponsor" to pinnedSponsor,
                "visibility" to "public",
                "status" to "open",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitJobApplication(
        jobId: String,
        jobTitle: String,
        ventureName: String,
        applicantName: String,
        contactHandle: String,
        skillsSummary: String,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/job_applications"
        return try {
            val uid = requireUserId()
            require(contactHandle.trim().length >= 2) { "Contact handle or phone required." }
            require(skillsSummary.trim().length >= 2) { "Skills summary required." }
            val docRef = db.collection("users").document(uid).collection("job_applications").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "jobId" to jobId.take(128),
                "jobTitle" to jobTitle.trim().take(80),
                "ventureName" to ventureName.trim().take(80),
                "applicantName" to applicantName.trim().ifBlank { "Member" }.take(60),
                "contactHandle" to contactHandle.trim().take(100),
                "skillsSummary" to skillsSummary.trim().take(300),
                "status" to "submitted",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createMoneyPoolRun(
        teamName: String,
        captainName: String,
        city: String,
        runDays: Long,
        goalTitle: String,
        goalAmountUsd: Long,
        membersCount: Long,
    ): Result<Unit> {
        var docPath = "pool_teams"
        return try {
            val uid = requireUserId()
            require(teamName.trim().length >= 2) { "Squad name required." }
            require(city.trim().length >= 2) { "City required." }
            require(runDays in CwpReferenceCatalog.moneyPoolRuns) { "Run must be 30, 60, or 90 days." }
            require(goalTitle.trim().length >= 2) { "Member goal title required." }
            require(goalAmountUsd in 10L..25_000L) { "Goal amount must be $10..$25,000." }
            require(membersCount in 1L..50L) { "Members count must be 1..50." }
            val docRef = db.collection("pool_teams").document()
            docPath = docRef.path
            val category = "${runDays}-Day Run"
            val payload = mapOf(
                "userId" to uid,
                "teamName" to teamName.trim().take(60),
                "captainName" to captainName.trim().ifBlank { "Captain" }.take(60),
                "city" to city.trim().take(60),
                "poolCategory" to category,
                "runDays" to runDays,
                "goalTitle" to goalTitle.trim().take(80),
                "goalAmountUsd" to goalAmountUsd,
                "savedAmountUsd" to 0L,
                "streakDays" to 0L,
                "points" to 10L,
                "membersCount" to membersCount,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logMoneyPoolCheckin(
        team: PoolTeam,
        memberName: String,
        amountUsd: Long,
        note: String?,
    ): Result<Unit> {
        val docPath = "pool_teams/${team.id}"
        return try {
            val uid = requireUserId()
            require(team.id.isNotBlank())
            require(amountUsd in 1L..500L) { "Each check-in must be between $1 and $500." }
            val checkinRef = db.collection("pool_checkins").document()
            val teamRef = db.collection("pool_teams").document(team.id)
            val newSaved = (team.savedAmountUsd + amountUsd).coerceAtMost(100_000L)
            val newPoints = (team.points + 10L).coerceAtMost(100_000L)
            val newStreak = (team.streakDays + 1L).coerceAtMost(365L)

            val checkinPayload = mapOf(
                "userId" to uid,
                "teamId" to team.id,
                "teamName" to team.teamName.take(60),
                "memberName" to memberName.trim().ifBlank { "Member" }.take(60),
                "amountUsd" to amountUsd,
                "note" to note?.trim()?.takeIf { it.isNotEmpty() }?.take(160),
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }

            db.batch().apply {
                set(checkinRef, checkinPayload)
                update(
                    teamRef,
                    mapOf(
                        "savedAmountUsd" to newSaved,
                        "streakDays" to newStreak,
                        "points" to newPoints,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitWishItem(
        requesterName: String,
        itemTitle: String,
        category: String,
        amountUsd: Long,
        story: String?,
    ): Result<Unit> {
        var docPath = "wish_items"
        return try {
            val uid = requireUserId()
            require(itemTitle.trim().length >= 2) { "Wish item title required." }
            require(amountUsd in 1L..CwpReferenceCatalog.WISH_LIST_CAP_USD) {
                "Wish List entries are capped at $100."
            }
            val validCat = category.takeIf {
                it in listOf("Essentials", "Tools & Gear", "Education", "Family Support", "Community")
            } ?: "Essentials"
            val docRef = db.collection("wish_items").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "requesterName" to requesterName.trim().ifBlank { "Member" }.take(60),
                "itemTitle" to itemTitle.trim().take(80),
                "category" to validCat,
                "amountUsd" to amountUsd,
                "story" to story?.trim()?.takeIf { it.isNotEmpty() }?.take(240),
                "visibility" to "public",
                "status" to "entered",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createSkillProfile(
        memberName: String,
        headline: String,
        level: String,
        skills: List<String>,
    ): Result<Unit> {
        var docPath = "skill_profiles"
        return try {
            val uid = requireUserId()
            require(headline.trim().length >= 2) { "Headline required." }
            val cleanSkills = skills.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(10)
            require(cleanSkills.isNotEmpty()) { "Enter at least 1 learned skill." }
            val validLevel = level.takeIf { it in listOf("Apprentice", "Builder", "Lead", "Master") } ?: "Builder"
            val docRef = db.collection("skill_profiles").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "memberName" to memberName.trim().ifBlank { "Member" }.take(60),
                "headline" to headline.trim().take(100),
                "level" to validLevel,
                "skills" to cleanSkills,
                "endorsementsCount" to 0L,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun endorseSkillProfile(profileId: String, currentCount: Long): Result<Unit> {
        val docPath = "skill_profiles/$profileId"
        return try {
            requireUserId()
            db.collection("skill_profiles").document(profileId).update(
                mapOf(
                    "endorsementsCount" to currentCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createSponsorEntry(
        sponsorName: String,
        tier: SponsorRateTier,
        tagline: String,
    ): Result<Unit> {
        var docPath = "sponsors"
        return try {
            val uid = requireUserId()
            require(sponsorName.trim().length >= 2) { "Sponsor name required." }
            require(tagline.trim().length >= 2) { "Sponsor tagline required." }
            val docRef = db.collection("sponsors").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "sponsorName" to sponsorName.trim().take(60),
                "tier" to tier.code,
                "monthlyRateUsd" to tier.monthlyRateUsd,
                "tagline" to tagline.trim().take(140),
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun captureFunnelLead(
        fullName: String,
        email: String,
        phone: String?,
        city: String,
        interestArea: String,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/funnel_leads"
        return try {
            val uid = requireUserId()
            require(fullName.trim().isNotEmpty()) { "Full name required." }
            require(email.trim().length >= 3 && email.contains("@")) { "Valid email required." }
            require(city.trim().isNotEmpty()) { "City required." }
            val docRef = db.collection("users").document(uid).collection("funnel_leads").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "fullName" to fullName.trim().take(80),
                "email" to email.trim().take(120),
                "phone" to phone?.trim()?.takeIf { it.isNotEmpty() }?.take(30),
                "city" to city.trim().take(80),
                "interestArea" to interestArea.trim().ifBlank { "Founding Pledge" }.take(80),
                "stage" to "CAPTURED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun advanceFunnelLeadStage(leadId: String, nextStage: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val docPath = "users/${uid ?: "unauthenticated"}/funnel_leads/$leadId"
        return try {
            val authedUid = requireUserId()
            require(nextStage in CwpReferenceCatalog.funnelStages)
            db.collection("users").document(authedUid).collection("funnel_leads").document(leadId)
                .update(
                    mapOf(
                        "stage" to nextStage,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logPaymentRouteIntent(
        amountUsd: Long,
        purpose: String,
        riskAccepted: Boolean,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/payment_intents"
        return try {
            val uid = requireUserId()
            require(riskAccepted) { "Risk terms must be accepted before routing to Cash App." }
            require(amountUsd in 1L..100_000L) { "Amount must be between $1 and $100,000." }
            val docRef = db.collection("users").document(uid).collection("payment_intents").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "amountUsd" to amountUsd,
                "destinationHandle" to "\$gtuclean",
                "riskAccepted" to true,
                "purpose" to purpose.trim().ifBlank { "Community Contribution" }.take(100),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendCommunityMessage(
        senderName: String,
        channel: String,
        body: String,
    ): Result<Unit> {
        var docPath = "community_messages"
        return try {
            val uid = requireUserId()
            val cleanBody = body.trim().take(500)
            require(cleanBody.isNotEmpty()) { "Message cannot be empty." }
            val validChannel = channel.takeIf { it in CwpReferenceCatalog.chatChannels } ?: "General"
            val docRef = db.collection("community_messages").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "senderName" to senderName.trim().ifBlank { "Member" }.take(60),
                "channel" to validChannel,
                "body" to cleanBody,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun openOrCreatePrivateThread(
        otherUserId: String,
        otherDisplayName: String,
        myDisplayName: String,
    ): Result<String> {
        val uid = requireUserId()
        require(otherUserId.isNotBlank() && otherUserId != uid) { "Select another member to message." }
        val sortedPair = listOf(uid to myDisplayName, otherUserId to otherDisplayName).sortedBy { it.first }
        val threadId = "${sortedPair[0].first}_${sortedPair[1].first}"
        val docPath = "private_threads/$threadId"
        return try {
            val docRef = db.collection("private_threads").document(threadId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "participantUids" to sortedPair.map { it.first },
                        "participantLabels" to sortedPair.map { it.second.trim().ifBlank { "Member" }.take(60) },
                        "createdBy" to uid,
                        "lastMessage" to "Private chat opened",
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(threadId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendPrivateMessage(
        thread: PrivateThread,
        senderName: String,
        body: String,
    ): Result<Unit> {
        val docPath = "private_threads/${thread.id}/messages"
        return try {
            val uid = requireUserId()
            require(uid in thread.participantUids) { "Not a participant in this thread." }
            val cleanBody = body.trim().take(500)
            require(cleanBody.isNotEmpty()) { "Message cannot be empty." }
            val threadRef = db.collection("private_threads").document(thread.id)
            val msgRef = threadRef.collection("messages").document()

            db.batch().apply {
                set(
                    msgRef,
                    mapOf(
                        "senderId" to uid,
                        "senderName" to senderName.trim().ifBlank { "Member" }.take(60),
                        "participantUids" to thread.participantUids,
                        "body" to cleanBody,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                update(
                    threadRef,
                    mapOf(
                        "lastMessage" to cleanBody.take(300),
                        "lastSenderId" to uid,
                        "participantLabels" to thread.participantLabels,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimEarnedAwards(definitions: List<AwardDefinition>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val basePath = "users/$uid/earned_awards"
        return try {
            require(definitions.isNotEmpty()) { "No unlocked awards to claim." }
            val batch = db.batch()
            definitions.forEach { def ->
                val ref = db.collection("users").document(uid).collection("earned_awards").document(def.id)
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "awardId" to def.id,
                        "title" to def.title.take(80),
                        "tier" to def.tier,
                        "xp" to def.xp.coerceIn(50L, 1000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, basePath)
            Result.failure(e)
        }
    }
}
