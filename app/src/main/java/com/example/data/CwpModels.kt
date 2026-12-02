package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CwpSection(
    val number: Int,
    val label: String,
    val shortTitle: String,
) {
    PLEDGE(1, "1. Pledge", "Pledge"),
    VENTURES(2, "2. Ventures", "Ventures"),
    JOBS(3, "3. Jobs", "Jobs"),
    MONEY_POOL(4, "4. Money Pool", "Pool"),
    WISH_LIST(5, "5. Wish List", "Wish"),
    SKILL_BUILDER(6, "6. Skill Builder", "Skills"),
    DONATE_PAY(7, "7. Donate / Pay", "Donate"),
    SPONSORS(8, "8. Sponsors", "Sponsors"),
    FUNNEL(9, "9. Funnel", "Funnel"),
    INVESTOR_KIT(10, "10. Investor Kit", "Kit"),
    CHAT(11, "11. Chat", "Chat"),
    AWARDS(12, "12. Awards", "Awards"),
    GEMINI_AI(13, "13. Gemini AI", "Gemini"),
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class GeminiChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
)

sealed interface GeminiRequestState {
    data object Idle : GeminiRequestState
    data object Loading : GeminiRequestState
    data class Streaming(val partialText: String) : GeminiRequestState
    data class Error(val message: String) : GeminiRequestState
}

@Keep
@IgnoreExtraProperties
data class PledgeEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val tierAmount: Long = 100L,
    val seatNumber: Long = 1L,
    val note: String? = null,
    val visibility: String = "public",
    val status: String = "pledged",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VentureProposal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val proposerName: String = "",
    val title: String = "",
    val location: String = "",
    val acres: Double = 1.0,
    val estimatedCostUsd: Long = 10000L,
    val summary: String = "",
    val offGridHybrid: Boolean = true,
    val endorsementsCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class JobListing(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val ventureName: String = "",
    val location: String = "",
    val compensation: String = "",
    val jobType: String = "Full-Time",
    val pinnedSponsor: Boolean = false,
    val visibility: String = "public",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class JobApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val ventureName: String = "",
    val applicantName: String = "",
    val contactHandle: String = "",
    val skillsSummary: String = "",
    val status: String = "submitted",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PoolTeam(
    @DocumentId val id: String = "",
    val userId: String = "",
    val teamName: String = "",
    val captainName: String = "",
    val city: String = "",
    val poolCategory: String = "30-Day Run",
    val runDays: Long = 30L,
    val goalTitle: String = "Community Goal",
    val goalAmountUsd: Long = 300L,
    val savedAmountUsd: Long = 0L,
    val streakDays: Long = 0L,
    val points: Long = 0L,
    val membersCount: Long = 2L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PoolCheckin(
    @DocumentId val id: String = "",
    val userId: String = "",
    val teamId: String = "",
    val teamName: String = "",
    val memberName: String = "",
    val amountUsd: Long = 10L,
    val note: String? = null,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WishListItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val requesterName: String = "",
    val itemTitle: String = "",
    val category: String = "Essentials",
    val amountUsd: Long = 50L,
    val story: String? = null,
    val visibility: String = "public",
    val status: String = "entered",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SkillProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberName: String = "",
    val headline: String = "",
    val level: String = "Builder",
    val skills: List<String> = emptyList(),
    val endorsementsCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SponsorEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sponsorName: String = "",
    val tier: String = "WALL_50",
    val monthlyRateUsd: Long = 50L,
    val tagline: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FunnelLead(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String? = null,
    val city: String = "",
    val interestArea: String = "",
    val stage: String = "CAPTURED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentIntentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amountUsd: Long = 100L,
    val destinationHandle: String = "\$gtuclean",
    val riskAccepted: Boolean = true,
    val purpose: String = "Founding Seat Contribution",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MemberDirectoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val roleTag: String = "WoeCo Member",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CommunityMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val channel: String = "General",
    val body: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PrivateThread(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantLabels: List<String> = emptyList(),
    val createdBy: String = "",
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PrivateMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val participantUids: List<String> = emptyList(),
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class EarnedAwardRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val awardId: String = "",
    val title: String = "",
    val tier: String = "Bronze",
    val xp: Long = 100L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class AwardDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val tier: String,
    val xp: Long,
    val target: Long,
)

data class AwardProgressItem(
    val definition: AwardDefinition,
    val current: Long,
    val claimed: Boolean,
    val claimedAt: Timestamp? = null,
) {
    val unlocked: Boolean get() = current >= definition.target
    val readyToClaim: Boolean get() = unlocked && !claimed
    val progressFraction: Float
        get() = (current.toFloat() / definition.target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
}

data class MemberRankInfo(
    val title: String,
    val nextTitle: String?,
    val currentXp: Long,
    val nextThresholdXp: Long,
    val levelNumber: Int,
)

data class FundSplitSlice(
    val label: String,
    val percent: Int,
    val purpose: String,
)

data class TimelineMilestone(
    val dateWindow: String,
    val title: String,
    val detail: String,
)

data class SponsorRateTier(
    val code: String,
    val name: String,
    val priceLabel: String,
    val monthlyRateUsd: Long,
    val placementDetail: String,
)

object CwpReferenceCatalog {
    const val MAX_FOUNDING_SEATS = 10_000
    const val WISH_LIST_MONTHLY_WINNERS = 1_000
    const val WISH_LIST_CAP_USD = 100L

    val pledgeLadder = listOf(10L, 25L, 50L, 100L)
    val moneyPoolRuns = listOf(30L, 60L, 90L)
    val chatChannels = listOf("General", "Money Pools", "Ventures", "Skill Share")

    val awardDefinitions = listOf(
        AwardDefinition(
            id = "founding_seat",
            title = "Founding Seat Holder",
            subtitle = "Claim at least 1 seat on the Collective Wealth Pledge ledger.",
            category = "Capital",
            tier = "Bronze",
            xp = 100L,
            target = 1L,
        ),
        AwardDefinition(
            id = "activated_builder",
            title = "Activated Builder",
            subtitle = "Activate a founding seat pledge toward the 2027 Save-First charter.",
            category = "Capital",
            tier = "Gold",
            xp = 250L,
            target = 1L,
        ),
        AwardDefinition(
            id = "pool_captain",
            title = "Money Pool Captain",
            subtitle = "Launch a 30-, 60-, or 90-day Money Pool savings squad.",
            category = "Money Pool",
            tier = "Silver",
            xp = 150L,
            target = 1L,
        ),
        AwardDefinition(
            id = "steady_saver",
            title = "Steady Saver",
            subtitle = "Log 3 savings check-ins toward any Money Pool squad goal.",
            category = "Money Pool",
            tier = "Bronze",
            xp = 150L,
            target = 3L,
        ),
        AwardDefinition(
            id = "streak_keeper",
            title = "7-Day Streak Keeper",
            subtitle = "Build a 7-day savings check-in streak on a Money Pool squad.",
            category = "Money Pool",
            tier = "Gold",
            xp = 300L,
            target = 7L,
        ),
        AwardDefinition(
            id = "goal_finisher",
            title = "Goal Finisher",
            subtitle = "Reach 100% of a Money Pool squad savings goal.",
            category = "Money Pool",
            tier = "Diamond",
            xp = 500L,
            target = 1L,
        ),
        AwardDefinition(
            id = "venture_architect",
            title = "Venture Architect",
            subtitle = "Propose a land or business venture for community review.",
            category = "Capital",
            tier = "Silver",
            xp = 200L,
            target = 1L,
        ),
        AwardDefinition(
            id = "skill_certified",
            title = "Craft & Skill Builder",
            subtitle = "Publish a Skill Builder portfolio for venture staffing.",
            category = "Community",
            tier = "Bronze",
            xp = 150L,
            target = 1L,
        ),
        AwardDefinition(
            id = "town_hall_voice",
            title = "Town Hall Voice",
            subtitle = "Send 3 messages in Community Chat channels.",
            category = "Community",
            tier = "Bronze",
            xp = 100L,
            target = 3L,
        ),
        AwardDefinition(
            id = "outreach_advocate",
            title = "Outreach Advocate",
            subtitle = "Advance an outreach lead to Member or Advocate stage.",
            category = "Community",
            tier = "Gold",
            xp = 300L,
            target = 1L,
        ),
    )

    fun rankForXp(xp: Long): MemberRankInfo = when {
        xp < 250L -> MemberRankInfo("Seedling", "Builder", xp, 250L, 1)
        xp < 600L -> MemberRankInfo("Builder", "Steward", xp, 600L, 2)
        xp < 1100L -> MemberRankInfo("Steward", "Captain", xp, 1100L, 3)
        xp < 1800L -> MemberRankInfo("Captain", "WoeCo Legend", xp, 1800L, 4)
        else -> MemberRankInfo("WoeCo Legend", null, xp, 2200L, 5)
    }

    val fundSplit = listOf(
        FundSplitSlice("Ventures & Land Acquisition", 40, "Buying land, log cabin mini resort buildouts, and local business equity"),
        FundSplitSlice("Community & Wish List", 25, "1,000 monthly Wish List awards (<= $100) and direct neighborhood relief"),
        FundSplitSlice("Operations & Tech Infrastructure", 15, "CWP ledger transparency, solar/off-grid telemetry, and platform ops"),
        FundSplitSlice("Capital Reserve Buffer", 10, "Liquid reserve safeguarding venture commitments through build phases"),
        FundSplitSlice("Outreach & Money Pools", 5, "Community activation, 30/60/90-day money pool sprints, and referral mobilization"),
        FundSplitSlice("Legal, Compliance & Audit", 5, "Entity filings, transparent accounting, and land title closings"),
    )

    val saveFirstTimeline = listOf(
        TimelineMilestone("Dec 2026", "Sign & Lock Founding Seats", "Open founding seats toward 10,000 cap. Zero premature spend."),
        TimelineMilestone("Jan 1, 2027", "Money Begins", "Monthly pledges activate cleanly under the save-first charter."),
        TimelineMilestone("All of 2027", "Save All 2027", "12 months of disciplined capital accumulation up to $12M run-rate."),
        TimelineMilestone("Jan 2028", "Build Begins", "Deploy saved capital into Madison County, MO & community ventures."),
    )

    val sponsorRates = listOf(
        SponsorRateTier("PINNED_JOB_25", "Pinned Job Listing (Ad)", "$25 / listing", 25L, "Pinned to top of Jobs tab with explicit AD label"),
        SponsorRateTier("WALL_50", "Sponsors Wall", "$50 / mo", 50L, "Permanent logo & tagline card on the public Sponsors Wall"),
        SponsorRateTier("BANNER_150", "Venture Banner", "$150 / mo", 150L, "Featured placement alongside Venture #1 & build updates"),
        SponsorRateTier("TOURNAMENT_500", "Tournament Sponsor", "$500 / event", 500L, "Headline sponsor across Money Pool sprints & community events"),
    )

    val funnelStages = listOf("CAPTURED", "PLEDGED", "ACTIVATED", "MEMBER", "ADVOCATE")

    val featuredVentureSpecs = listOf(
        "Location" to "Madison County, Missouri",
        "Acreage" to "28.52 wooded acres",
        "Acquisition Target" to "$93,995",
        "Concept" to "Log Cabin Mini Resort",
        "Power & Utilities" to "Hybrid On/Off-Grid Solar + Well",
        "Design Ethos" to "Self-Sustainable, High-Tech, Nature-Aware",
    )

    val geminiQuickPrompts = listOf(
        "30/60/90 Money Pool Plan" to "Help me design a 30/60/90-day Money Pool squad savings game for a small community goal, including suggested check-in cadences and milestone rewards.",
        "Venture #1 Breakdown" to "Break down Venture #1 in Madison County, Missouri (28.52 acres at $93,995 for a hybrid on/off-grid log cabin mini resort) and how it fits the 40/25/15/10/5/5 capital split.",
        "Investor Kit Pitch" to "Write a crisp 60-second Investor Kit pitch covering 10,000 seats at $100/mo, the 10% profit-only manager rule, the Save-First 2027 timeline, and WoeCo's for-profit disclosure.",
        "Outreach Script" to "Draft an honest, neighbor-friendly outreach script to invite community members into the CWP funnel and free $100-capped Wish List.",
    )

    val onePageSpecSummary = """
COLLECTIVE WEALTH PROJECT (CWP) — A WOECO INITIATIVE
Tagline: 10,000 people. $100 a month. $1,000,000 a month building businesses, buying land, and creating jobs in low-income communities.
Manager Rule: The manager eats only when the ventures win (10% of profits only).
Honesty Disclosure: WoeCo is a for-profit business, not a 501(c)(3). Gifts are not tax-deductible.
Contact: collectivewealthproject@gmail.com | 419-813-7608 | Columbus, Ohio | Cash App ${'$'}gtuclean

13 CORE MODULES
1. Pledge: Live pledge ledger, 10,000 founding seats countdown, $10/$25/$50/$100 ladder, fund calculator, pledge wall.
2. Ventures: Venture #1 Madison County, MO (28.52 acres, $93,995 log cabin mini resort — hybrid on/off-grid, self-sustainable, high-tech, nature-aware).
3. Jobs: Venture openings + apply flow; paid pinned listings labeled as ads.
4. Money Pool: 30, 60, and 90-day money pool saving runs — squads saving together for a small member goal.
5. Wish List: Free entry, $100 cap, 1,000 winners drawn monthly.
6. Skill Builder: Member portfolios, Skills Learned showcase, levels, peer endorsements.
7. Donate / Pay: Routes to Cash App ${'$'}gtuclean behind risk-acknowledgment checkbox.
8. Sponsors: Rate card (Wall $50/mo, Venture Banner $150/mo, Pinned Job $25, Tournament $500) + wall.
9. Funnel: Lead capture door + pipeline (Captured -> Pledged -> Activated -> Member -> Advocate).
10. Investor Kit: Live pledge count, 40/25/15/10/5/5 fund split, 10% profit-only manager rule, Save-First timeline (Sign Dec 2026 -> Money Jan 1, 2027 -> Save all 2027 -> Build Jan 2028).
11. Community & Private Chat: Town-hall channel chat + private 1:1 member direct messaging.
12. Badges & Awards: Live progress milestones, XP rank system, and durable Firestore award claims.
13. Gemini AI Co-Pilot: Streaming strategy, Money Pool planning, Venture analysis, and outreach assistant powered by Firebase AI Logic.

SISTER BUILD: CWP Beta (invite-only, Woe one-time invite codes, crewed onto exclusive ventures with missions).
    """.trimIndent()
}
