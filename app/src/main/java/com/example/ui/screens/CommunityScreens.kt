package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CwpReferenceCatalog
import com.example.data.JobApplication
import com.example.data.JobListing
import com.example.data.PoolCheckin
import com.example.data.PoolTeam
import com.example.data.SkillProfile
import com.example.data.UiState
import com.example.data.WishListItem
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.ErrorStateBox
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.WoeSectionCard
import com.example.ui.components.formatUsd
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.SlateLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WhitePure

@Composable
fun JobsSectionScreen(
    defaultApplicantName: String,
    jobsState: UiState<List<JobListing>>,
    myApplicationsState: UiState<List<JobApplication>>,
    onCreateJob: (String, String, String, String, String, Boolean) -> Unit,
    onApplyJob: (JobListing, String, String, String) -> Unit,
) {
    var showPostDialog by remember { mutableStateOf(false) }
    var applyingToJob by remember { mutableStateOf<JobListing?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(
                    badge = "SECTION 03 · VENTURE CAREERS",
                    title = "Jobs Board",
                    subtitle = "Ventures post openings, community members apply. Paid pinned listings (\$25) are explicitly labeled as ads.",
                )
            }
            Button(
                onClick = { showPostDialog = true },
                modifier = Modifier.testTag("post_job_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Post Job")
            }
        }

        when (jobsState) {
            UiState.Loading -> LoadingStateBox("job listings")
            is UiState.Error -> ErrorStateBox(jobsState.message)
            is UiState.Success -> {
                if (jobsState.data.isEmpty()) {
                    EmptyStateBox(
                        title = "No open venture postings yet",
                        tip = "Post an opening for Madison County Mini Resort or a local WoeCo venture.",
                    )
                } else {
                    jobsState.data.forEach { job ->
                        WoeSectionCard(highlightGold = job.pinnedSponsor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Filled.Work, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                                    Text(job.jobType.uppercase(), style = MaterialTheme.typography.labelSmall, color = GoldBright)
                                }
                                if (job.pinnedSponsor) {
                                    Surface(
                                        color = AmberNotice,
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Text(
                                            text = "AD · PINNED LISTING",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = NavyAbyss,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            Text(job.title, style = MaterialTheme.typography.titleLarge, color = WhitePure)
                            Text(
                                text = "${job.ventureName} · ${job.location} · ${job.compensation}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateLight,
                            )
                            Button(
                                onClick = { applyingToJob = job },
                                modifier = Modifier.testTag("apply_job_${job.id}"),
                            ) {
                                Text("Apply Now")
                            }
                        }
                    }
                }
            }
        }

        val apps = (myApplicationsState as? UiState.Success)?.data.orEmpty()
        if (apps.isNotEmpty()) {
            WoeSectionCard {
                Text("MY SUBMITTED APPLICATIONS (PRIVATE)", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                apps.forEach { app ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.jobTitle, style = MaterialTheme.typography.titleMedium, color = WhitePure)
                            Text(app.ventureName, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                        }
                        Text(app.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = EmeraldWin)
                    }
                }
            }
        }
    }

    if (showPostDialog) {
        PostJobDialog(
            onDismiss = { showPostDialog = false },
            onSubmit = { title, venture, loc, comp, type, pinned ->
                onCreateJob(title, venture, loc, comp, type, pinned)
                showPostDialog = false
            },
        )
    }

    applyingToJob?.let { targetJob ->
        ApplyJobDialog(
            job = targetJob,
            defaultName = defaultApplicantName,
            onDismiss = { applyingToJob = null },
            onSubmit = { name, contact, skills ->
                onApplyJob(targetJob, name, contact, skills)
                applyingToJob = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoneyPoolSectionScreen(
    currentUserId: String,
    defaultMemberName: String,
    teamsState: UiState<List<PoolTeam>>,
    checkinsState: UiState<List<PoolCheckin>>,
    onCreateMoneyPool: (String, String, String, Long, String, Long, Long) -> Unit,
    onLogCheckin: (PoolTeam, String, Long, String?) -> Unit,
) {
    var showLaunchDialog by remember { mutableStateOf(false) }
    var checkinTargetTeam by remember { mutableStateOf<PoolTeam?>(null) }
    var selectedRunFilter by remember { mutableStateOf("All") }
    val runFilters = listOf("All", "30-Day Run", "60-Day Run", "90-Day Run")

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(
                    badge = "SECTION 04 · 30 / 60 / 90-DAY SAVING RUNS",
                    title = "Money Pool Game",
                    subtitle = "Save together in 30, 60, or 90-day squads for a real member goal. Log daily check-ins, build streaks, and hit the target.",
                )
            }
            Button(
                onClick = { showLaunchDialog = true },
                modifier = Modifier.testTag("launch_money_pool_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("New Run")
            }
        }

        WoeSectionCard(highlightGold = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricPill("Sprint 1", "30 Days", modifier = Modifier.weight(1f))
                MetricPill("Sprint 2", "60 Days", modifier = Modifier.weight(1f))
                MetricPill("Sprint 3", "90 Days", accent = EmeraldWin, modifier = Modifier.weight(1f))
            }
            Text(
                text = "Friendly accountability game: squads coordinate savings offline or via Cash App \$gtuclean, then log each milestone check-in here for +10 streak points.",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateLight,
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            runFilters.forEach { filter ->
                FilterChip(
                    selected = selectedRunFilter == filter,
                    onClick = { selectedRunFilter = filter },
                    label = { Text(filter) },
                    modifier = Modifier.testTag("pool_filter_${filter.lowercase().replace(" ", "_")}"),
                )
            }
        }

        when (teamsState) {
            UiState.Loading -> LoadingStateBox("Money Pool squads")
            is UiState.Error -> ErrorStateBox(teamsState.message)
            is UiState.Success -> {
                val filtered = teamsState.data.filter { team ->
                    selectedRunFilter == "All" || "${team.runDays}-Day Run" == selectedRunFilter || team.poolCategory == selectedRunFilter
                }
                if (filtered.isEmpty()) {
                    EmptyStateBox(
                        title = "Start the first 30, 60, or 90-day Money Pool",
                        tip = "Tap New Run to pick a run length, set a member goal, and rally your squad.",
                    )
                } else {
                    filtered.forEachIndexed { idx, team ->
                        val goal = team.goalAmountUsd.coerceAtLeast(1L)
                        val progress = (team.savedAmountUsd.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
                        val dailyPace = (goal / team.runDays.coerceAtLeast(1L)).coerceAtLeast(1L)
                        val goalReached = team.savedAmountUsd >= goal

                        WoeSectionCard(highlightGold = idx == 0 || goalReached) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        color = if (idx == 0) GoldAntique else NavyAbyss,
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Text(
                                            text = "#${idx + 1}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (idx == 0) NavyAbyss else GoldBright,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                    Column {
                                        Text(team.teamName, style = MaterialTheme.typography.titleLarge, color = WhitePure)
                                        Text(
                                            text = "${team.city} · Capt. ${team.captainName} · ${team.membersCount} savers",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SlateLight,
                                        )
                                    }
                                }
                                Surface(
                                    color = GoldAntique.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.6f)),
                                ) {
                                    Text(
                                        text = "${team.runDays}-DAY RUN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Surface(
                                color = NavyAbyss.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, NavyBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Goal: ${team.goalTitle}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = WhitePure,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (goalReached) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = "Goal reached", tint = EmeraldWin, modifier = Modifier.size(16.dp))
                                                Text("HIT!", style = MaterialTheme.typography.labelSmall, color = EmeraldWin)
                                            }
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress.coerceAtLeast(0.02f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(9.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = if (goalReached) EmeraldWin else GoldAntique,
                                        trackColor = NavyElevated,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${formatUsd(team.savedAmountUsd)} saved of ${formatUsd(team.goalAmountUsd)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (goalReached) EmeraldWin else GoldBright,
                                        )
                                        Text(
                                            text = "~${formatUsd(dailyPace)}/day pace",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted,
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${team.streakDays} streak", style = MaterialTheme.typography.labelMedium, color = WhitePure)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Savings, contentDescription = null, tint = EmeraldWin, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${team.points} pts", style = MaterialTheme.typography.labelMedium, color = EmeraldWin)
                                    }
                                    if (team.userId == currentUserId) {
                                        Text("YOUR SQUAD", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                                    }
                                }
                                Button(
                                    onClick = { checkinTargetTeam = team },
                                    modifier = Modifier.testTag("checkin_pool_${team.id}"),
                                ) {
                                    Text("+ Save Check-In")
                                }
                            }
                        }
                    }
                }
            }
        }

        WoeSectionCard {
            Text("RECENT MONEY POOL CHECK-INS", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            when (checkinsState) {
                UiState.Loading -> LoadingStateBox("check-in feed")
                is UiState.Error -> ErrorStateBox(checkinsState.message)
                is UiState.Success -> {
                    if (checkinsState.data.isEmpty()) {
                        Text(
                            text = "No savings check-ins logged yet. Tap + Save Check-In on any squad run to post progress.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                        )
                    } else {
                        checkinsState.data.take(10).forEach { checkin ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${checkin.memberName} saved with ${checkin.teamName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WhitePure,
                                    )
                                    if (!checkin.note.isNullOrBlank()) {
                                        Text(checkin.note, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                                    }
                                }
                                Text(
                                    text = "+${formatUsd(checkin.amountUsd)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldWin,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLaunchDialog) {
        LaunchMoneyPoolDialog(
            defaultCaptain = defaultMemberName,
            onDismiss = { showLaunchDialog = false },
            onSubmit = { name, captain, city, runDays, goalTitle, goalAmount, members ->
                onCreateMoneyPool(name, captain, city, runDays, goalTitle, goalAmount, members)
                showLaunchDialog = false
            },
        )
    }

    checkinTargetTeam?.let { targetTeam ->
        LogMoneyPoolCheckinDialog(
            team = targetTeam,
            defaultMemberName = defaultMemberName,
            onDismiss = { checkinTargetTeam = null },
            onSubmit = { memberName, amountUsd, note ->
                onLogCheckin(targetTeam, memberName, amountUsd, note)
                checkinTargetTeam = null
            },
        )
    }
}

@Composable
fun WishListSectionScreen(
    defaultRequesterName: String,
    wishState: UiState<List<WishListItem>>,
    onSubmitWish: (String, String, String, Long, String?) -> Unit,
) {
    var showWishDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(
                    badge = "SECTION 05 · FREE ENTRY COMMUNITY GRANT",
                    title = "Monthly Wish List",
                    subtitle = "100% free entry. Lists strictly capped at \$100. 1,000 community winners drawn monthly.",
                )
            }
            Button(
                onClick = { showWishDialog = true },
                modifier = Modifier.testTag("submit_wish_button"),
            ) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Enter")
            }
        }

        WoeSectionCard(highlightGold = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricPill("Entry Fee", "FREE ($0)", accent = EmeraldWin, modifier = Modifier.weight(1f))
                MetricPill("Item Cap", "\$100 MAX", modifier = Modifier.weight(1f))
                MetricPill("Monthly Winners", "1,000", modifier = Modifier.weight(1f))
            }
        }

        when (wishState) {
            UiState.Loading -> LoadingStateBox("Wish List entries")
            is UiState.Error -> ErrorStateBox(wishState.message)
            is UiState.Success -> {
                if (wishState.data.isEmpty()) {
                    EmptyStateBox(
                        title = "Submit a free Wish List item (up to \$100)",
                        tip = "Essentials, tools, education, or family support — capped at \$100 so more families win.",
                    )
                } else {
                    wishState.data.forEach { wish ->
                        WoeSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(wish.itemTitle, style = MaterialTheme.typography.titleLarge, color = WhitePure)
                                    Text(
                                        text = "${wish.requesterName} · ${wish.category}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateLight,
                                    )
                                }
                                Surface(
                                    color = GoldAntique.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GoldAntique),
                                ) {
                                    Text(
                                        text = "\$${wish.amountUsd}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldBright,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                            if (!wish.story.isNullOrBlank()) {
                                Text(wish.story, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWishDialog) {
        SubmitWishDialog(
            defaultRequester = defaultRequesterName,
            onDismiss = { showWishDialog = false },
            onSubmit = { requester, title, cat, amount, story ->
                onSubmitWish(requester, title, cat, amount, story)
                showWishDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillBuilderSectionScreen(
    currentUserId: String,
    defaultMemberName: String,
    profilesState: UiState<List<SkillProfile>>,
    onCreateProfile: (String, String, String, List<String>) -> Unit,
    onEndorseProfile: (String, Long) -> Unit,
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(
                    badge = "SECTION 06 · MEMBER PORTFOLIOS",
                    title = "Skill Builder",
                    subtitle = "Skills Learned showcase, mastery levels, and peer endorsements for CWP venture staffing.",
                )
            }
            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("add_skill_profile_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Portfolio")
            }
        }

        when (profilesState) {
            UiState.Loading -> LoadingStateBox("Skill Builder portfolios")
            is UiState.Error -> ErrorStateBox(profilesState.message)
            is UiState.Success -> {
                if (profilesState.data.isEmpty()) {
                    EmptyStateBox(
                        title = "Showcase your Skills Learned",
                        tip = "Publish your trade, tech, hospitality, or operations skills so WoeCo ventures can crew you up.",
                    )
                } else {
                    profilesState.data.forEach { profile ->
                        WoeSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(profile.memberName, style = MaterialTheme.typography.titleLarge, color = WhitePure)
                                    Text(profile.headline, style = MaterialTheme.typography.bodyMedium, color = SlateLight)
                                }
                                Surface(
                                    color = GoldAntique.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, GoldAntique),
                                ) {
                                    Text(
                                        text = profile.level.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                profile.skills.forEach { skill ->
                                    Surface(
                                        color = NavyAbyss,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, NavyBorder),
                                    ) {
                                        Text(
                                            text = skill,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WhitePure,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${profile.endorsementsCount} peer endorsements",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldWin,
                                )
                                if (profile.userId != currentUserId) {
                                    OutlinedButton(
                                        onClick = { onEndorseProfile(profile.id, profile.endorsementsCount) },
                                        modifier = Modifier.testTag("endorse_skill_${profile.id}"),
                                    ) {
                                        Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Endorse (+1)")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateSkillProfileDialog(
            defaultName = defaultMemberName,
            onDismiss = { showCreateDialog = false },
            onSubmit = { name, headline, level, skills ->
                onCreateProfile(name, headline, level, skills)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun PostJobDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, Boolean) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var venture by remember { mutableStateOf("Madison County Mini Resort") }
    var location by remember { mutableStateOf("Madison County, MO") }
    var compensation by remember { mutableStateOf("$25/hr") }
    var jobType by remember { mutableStateOf("Full-Time") }
    var pinnedSponsor by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Post Venture Opening", color = WhitePure) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Role Title") })
                OutlinedTextField(value = venture, onValueChange = { venture = it }, label = { Text("Venture Name") })
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") })
                OutlinedTextField(value = compensation, onValueChange = { compensation = it }, label = { Text("Pay / Compensation") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Full-Time", "Part-Time", "Apprentice").forEach { t ->
                        FilterChip(selected = jobType == t, onClick = { jobType = t }, label = { Text(t) })
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { pinnedSponsor = !pinnedSponsor },
                ) {
                    Checkbox(checked = pinnedSponsor, onCheckedChange = { pinnedSponsor = it })
                    Text("Pinned Sponsor Listing (\$25 · Labeled as AD)", color = SlateLight)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, venture, location, compensation, jobType, pinnedSponsor) },
                enabled = title.trim().length >= 2 && venture.trim().length >= 2,
            ) {
                Text("Post Opening")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun ApplyJobDialog(
    job: JobListing,
    defaultName: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
) {
    var applicantName by remember { mutableStateOf(defaultName) }
    var contact by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Apply: ${job.title}", color = WhitePure) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Stored privately under your account.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                OutlinedTextField(value = applicantName, onValueChange = { applicantName = it }, label = { Text("Your Name") })
                OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Phone or Email") })
                OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Relevant Skills & Experience") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(applicantName, contact, skills) },
                enabled = contact.trim().length >= 2 && skills.trim().length >= 2,
            ) {
                Text("Submit Application")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun LaunchMoneyPoolDialog(
    defaultCaptain: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Long, String, Long, Long) -> Unit,
) {
    var teamName by remember { mutableStateOf("") }
    var captain by remember { mutableStateOf(defaultCaptain) }
    var city by remember { mutableStateOf("Columbus, OH") }
    var runDays by remember { mutableLongStateOf(30L) }
    var goalTitle by remember { mutableStateOf("") }
    var goalAmountText by remember { mutableStateOf("300") }
    var membersText by remember { mutableStateOf("4") }
    val parsedGoalAmount = goalAmountText.toLongOrNull() ?: 0L
    val validGoalAmount = parsedGoalAmount in 10L..25_000L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Launch Money Pool Run", color = WhitePure) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Run Length", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CwpReferenceCatalog.moneyPoolRuns.forEach { days ->
                        FilterChip(
                            selected = runDays == days,
                            onClick = { runDays = days },
                            label = { Text("${days}d") },
                        )
                    }
                }
                OutlinedTextField(value = goalTitle, onValueChange = { goalTitle = it }, label = { Text("Member Goal (e.g. Tool Kit)") })
                OutlinedTextField(
                    value = goalAmountText,
                    onValueChange = { goalAmountText = it },
                    label = { Text("Goal Amount USD (\$10 - \$25,000)") },
                    isError = goalAmountText.isNotEmpty() && !validGoalAmount,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(value = teamName, onValueChange = { teamName = it }, label = { Text("Squad Name") })
                OutlinedTextField(value = captain, onValueChange = { captain = it }, label = { Text("Captain Name") })
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City / Chapter") })
                OutlinedTextField(
                    value = membersText,
                    onValueChange = { membersText = it },
                    label = { Text("Savers (1-50)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = (membersText.toLongOrNull() ?: 4L).coerceIn(1L, 50L)
                    onSubmit(teamName, captain, city, runDays, goalTitle, parsedGoalAmount, count)
                },
                enabled = teamName.trim().length >= 2 &&
                    city.trim().length >= 2 &&
                    goalTitle.trim().length >= 2 &&
                    validGoalAmount,
            ) {
                Text("Launch Run")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun LogMoneyPoolCheckinDialog(
    team: PoolTeam,
    defaultMemberName: String,
    onDismiss: () -> Unit,
    onSubmit: (String, Long, String?) -> Unit,
) {
    var memberName by remember { mutableStateOf(defaultMemberName) }
    var amountText by remember { mutableStateOf("25") }
    var note by remember { mutableStateOf("") }
    val parsedAmount = amountText.toLongOrNull() ?: 0L
    val validAmount = parsedAmount in 1L..500L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Save Check-In: ${team.teamName}", color = WhitePure) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Goal: ${team.goalTitle} (${team.runDays}-Day Run)", style = MaterialTheme.typography.bodyMedium, color = GoldBright)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5L, 10L, 25L, 50L).forEach { preset ->
                        FilterChip(
                            selected = parsedAmount == preset,
                            onClick = { amountText = preset.toString() },
                            label = { Text("\$$preset") },
                        )
                    }
                }
                OutlinedTextField(value = memberName, onValueChange = { memberName = it }, label = { Text("Your Name") })
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Saved Amount USD (\$1 - \$500)") },
                    isError = amountText.isNotEmpty() && !validAmount,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Milestone Note (Optional)") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(memberName, parsedAmount, note) },
                enabled = validAmount,
            ) {
                Text("Log +10 Pts")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun SubmitWishDialog(
    defaultRequester: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Long, String?) -> Unit,
) {
    var requester by remember { mutableStateOf(defaultRequester) }
    var itemTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Essentials") }
    var amountText by remember { mutableStateOf("75") }
    var story by remember { mutableStateOf("") }
    val parsedAmount = amountText.toLongOrNull() ?: 0L
    val validAmount = parsedAmount in 1L..CwpReferenceCatalog.WISH_LIST_CAP_USD

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Free Wish List Entry (<= \$100)", color = WhitePure) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = requester, onValueChange = { requester = it }, label = { Text("First Name / Initial") })
                OutlinedTextField(value = itemTitle, onValueChange = { itemTitle = it }, label = { Text("Needed Item") })
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount USD (Max \$100)") },
                    isError = amountText.isNotEmpty() && !validAmount,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Essentials", "Tools & Gear", "Education").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(value = story, onValueChange = { story = it }, label = { Text("Why it helps (Optional)") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(requester, itemTitle, category, parsedAmount, story) },
                enabled = itemTitle.trim().length >= 2 && validAmount,
            ) {
                Text("Submit Free Entry")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun CreateSkillProfileDialog(
    defaultName: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, List<String>) -> Unit,
) {
    var name by remember { mutableStateOf(defaultName) }
    var headline by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("Builder") }
    var skillsCsv by remember { mutableStateOf("Solar Setup, Carpentry, Logistics") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Publish Skill Portfolio", color = WhitePure) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Member Name") })
                OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Trade / Specialty Headline") })
                OutlinedTextField(value = skillsCsv, onValueChange = { skillsCsv = it }, label = { Text("Skills Learned (comma-separated)") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Apprentice", "Builder", "Lead", "Master").forEach { l ->
                        FilterChip(selected = level == l, onClick = { level = l }, label = { Text(l) })
                    }
                }
            }
        },
        confirmButton = {
            val skills = skillsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            Button(
                onClick = { onSubmit(name, headline, level, skills) },
                enabled = headline.trim().length >= 2 && skills.isNotEmpty(),
            ) {
                Text("Publish Portfolio")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
