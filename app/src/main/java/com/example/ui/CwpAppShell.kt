package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CwpReferenceCatalog
import com.example.data.CwpSection
import com.example.data.UiState
import com.example.ui.screens.AwardsSectionScreen
import com.example.ui.screens.ChatSectionScreen
import com.example.ui.screens.DonatePaySectionScreen
import com.example.ui.screens.FunnelSectionScreen
import com.example.ui.screens.GeminiAdvisorScreen
import com.example.ui.screens.InvestorKitSectionScreen
import com.example.ui.screens.JobsSectionScreen
import com.example.ui.screens.MoneyPoolSectionScreen
import com.example.ui.screens.PledgeSectionScreen
import com.example.ui.screens.SkillBuilderSectionScreen
import com.example.ui.screens.SponsorsSectionScreen
import com.example.ui.screens.VenturesSectionScreen
import com.example.ui.screens.WishListSectionScreen
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavySurface
import com.example.ui.theme.SlateLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WhitePure

private fun sectionIcon(section: CwpSection): ImageVector = when (section) {
    CwpSection.PLEDGE -> Icons.Filled.Bolt
    CwpSection.VENTURES -> Icons.Filled.Landscape
    CwpSection.JOBS -> Icons.Filled.Work
    CwpSection.MONEY_POOL -> Icons.Filled.Savings
    CwpSection.WISH_LIST -> Icons.Filled.CardGiftcard
    CwpSection.SKILL_BUILDER -> Icons.Filled.Construction
    CwpSection.DONATE_PAY -> Icons.Filled.Payments
    CwpSection.SPONSORS -> Icons.Filled.Handshake
    CwpSection.FUNNEL -> Icons.Filled.FilterAlt
    CwpSection.INVESTOR_KIT -> Icons.Filled.Analytics
    CwpSection.CHAT -> Icons.Filled.Forum
    CwpSection.AWARDS -> Icons.Filled.WorkspacePremium
    CwpSection.GEMINI_AI -> Icons.Filled.AutoAwesome
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CwpAppShell(
    viewModel: CwpViewModel,
    onSignOut: () -> Unit,
) {
    val selectedSection by viewModel.selectedSection.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val publicPledges by viewModel.publicPledges.collectAsStateWithLifecycle()
    val myPledges by viewModel.myPledges.collectAsStateWithLifecycle()
    val proposals by viewModel.ventureProposals.collectAsStateWithLifecycle()
    val jobs by viewModel.jobListings.collectAsStateWithLifecycle()
    val myApps by viewModel.myJobApplications.collectAsStateWithLifecycle()
    val poolTeams by viewModel.poolTeams.collectAsStateWithLifecycle()
    val poolCheckins by viewModel.poolCheckins.collectAsStateWithLifecycle()
    val wishItems by viewModel.wishItems.collectAsStateWithLifecycle()
    val skillProfiles by viewModel.skillProfiles.collectAsStateWithLifecycle()
    val sponsors by viewModel.sponsors.collectAsStateWithLifecycle()
    val funnelLeads by viewModel.funnelLeads.collectAsStateWithLifecycle()
    val paymentIntents by viewModel.paymentIntents.collectAsStateWithLifecycle()
    val memberDirectory by viewModel.memberDirectory.collectAsStateWithLifecycle()
    val communityMessages by viewModel.communityMessages.collectAsStateWithLifecycle()
    val privateThreads by viewModel.privateThreads.collectAsStateWithLifecycle()
    val selectedPrivateThreadId by viewModel.selectedPrivateThreadId.collectAsStateWithLifecycle()
    val activePrivateMessages by viewModel.activePrivateMessages.collectAsStateWithLifecycle()
    val awardProgress by viewModel.awardProgress.collectAsStateWithLifecycle()
    val geminiHistory by viewModel.geminiHistory.collectAsStateWithLifecycle()
    val geminiRequestState by viewModel.geminiRequestState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = selectedSection != CwpSection.PLEDGE || selectedPrivateThreadId != null) {
        if (selectedSection == CwpSection.CHAT && selectedPrivateThreadId != null) {
            viewModel.selectPrivateThread(null)
        } else {
            viewModel.selectSection(CwpSection.PLEDGE)
        }
    }

    val liveSeatsCount = (publicPledges as? UiState.Success)?.data?.size ?: 0
    val claimedAwardsCount = awardProgress.count { it.claimed }
    val readyAwardsCount = awardProgress.count { it.readyToClaim }
    val earnedXp = awardProgress.filter { it.claimed }.sumOf { it.definition.xp }
    val memberRank = CwpReferenceCatalog.rankForXp(earnedXp)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyAbyss, NavyDeep))),
    ) {
        val isPhone = maxWidth < 600.dp
        val isDesktopSidebar = maxWidth >= 900.dp
        val isWideContent = maxWidth >= 720.dp

        Scaffold(
            containerColor = NavyDeep,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!isDesktopSidebar) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NavyAbyss,
                            titleContentColor = WhitePure,
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_cwp_launcher_fg),
                                    contentDescription = "CWP emblem",
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop,
                                )
                                Column {
                                    Text(
                                        text = "COLLECTIVE WEALTH",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "A WOECO INITIATIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted,
                                    )
                                }
                            }
                        },
                        actions = {
                            Surface(
                                color = if (selectedSection == CwpSection.GEMINI_AI) GoldAntique else GoldAntique.copy(alpha = 0.16f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .clickable { viewModel.selectSection(CwpSection.GEMINI_AI) }
                                    .testTag("topbar_gemini_pill"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = "Open Gemini AI Co-Pilot",
                                        tint = if (selectedSection == CwpSection.GEMINI_AI) NavyAbyss else GoldBright,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "AI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedSection == CwpSection.GEMINI_AI) NavyAbyss else GoldBright,
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = if (readyAwardsCount > 0) EmeraldWin.copy(alpha = 0.2f) else GoldAntique.copy(alpha = 0.16f),
                                shape = CircleShape,
                                border = BorderStroke(
                                    1.dp,
                                    if (readyAwardsCount > 0) EmeraldWin.copy(alpha = 0.65f) else GoldAntique.copy(alpha = 0.45f),
                                ),
                                modifier = Modifier
                                    .clickable { viewModel.selectSection(CwpSection.AWARDS) }
                                    .testTag("topbar_awards_pill"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = "Awards progress",
                                        tint = if (readyAwardsCount > 0) EmeraldWin else GoldBright,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = if (readyAwardsCount > 0) "$readyAwardsCount!" else "$claimedAwardsCount/${awardProgress.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (readyAwardsCount > 0) EmeraldWin else GoldBright,
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = GoldAntique.copy(alpha = 0.16f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.45f)),
                            ) {
                                Text(
                                    text = "$liveSeatsCount/10k",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("sign_out_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Sign out",
                                    tint = SlateLight,
                                )
                            }
                        },
                    )
                }
            },
            bottomBar = {
                if (isPhone) {
                    val primaryTabs = listOf(
                        CwpSection.PLEDGE,
                        CwpSection.VENTURES,
                        CwpSection.MONEY_POOL,
                        CwpSection.CHAT,
                        CwpSection.AWARDS,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = NavyAbyss.copy(alpha = 0.96f),
                            tonalElevation = 8.dp,
                            shadowElevation = 10.dp,
                            border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            NavigationBar(
                                containerColor = NavyAbyss.copy(alpha = 0f),
                                contentColor = WhitePure,
                                windowInsets = WindowInsets(0, 0, 0, 0),
                            ) {
                                primaryTabs.forEach { section ->
                                    val selected = selectedSection == section
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectSection(section) },
                                        icon = {
                                            Icon(
                                                imageVector = sectionIcon(section),
                                                contentDescription = section.shortTitle,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = section.shortTitle,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NavyAbyss,
                                            selectedTextColor = GoldBright,
                                            indicatorColor = GoldAntique,
                                            unselectedIconColor = SlateMuted,
                                            unselectedTextColor = SlateMuted,
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${section.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isDesktopSidebar) {
                    CwpDesktopSidebar(
                        selectedSection = selectedSection,
                        liveSeatsCount = liveSeatsCount,
                        claimedAwardsCount = claimedAwardsCount,
                        totalAwardsCount = awardProgress.size,
                        rankTitle = memberRank.title,
                        currentUserName = viewModel.currentUserName,
                        onSelectSection = viewModel::selectSection,
                        onSignOut = onSignOut,
                    )
                } else if (!isPhone) {
                    NavigationRail(
                        containerColor = NavyAbyss,
                        contentColor = WhitePure,
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        CwpSection.entries.forEach { section ->
                            NavigationRailItem(
                                selected = selectedSection == section,
                                onClick = { viewModel.selectSection(section) },
                                icon = { Icon(sectionIcon(section), contentDescription = section.label) },
                                label = { Text(section.shortTitle, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NavyAbyss,
                                    selectedTextColor = GoldBright,
                                    indicatorColor = GoldAntique,
                                    unselectedIconColor = SlateMuted,
                                    unselectedTextColor = SlateMuted,
                                ),
                                modifier = Modifier.testTag("rail_nav_${section.name.lowercase()}"),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    if (isPhone) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NavySurface)
                                .padding(vertical = 8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(CwpSection.entries, key = { it.name }) { section ->
                                val selected = section == selectedSection
                                val pillBg by animateColorAsState(
                                    targetValue = if (selected) GoldAntique else NavyCard,
                                    animationSpec = tween(200),
                                    label = "pill_bg_${section.name}",
                                )
                                Surface(
                                    color = pillBg,
                                    shape = CircleShape,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) GoldBright else NavyBorder,
                                    ),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { viewModel.selectSection(section) }
                                        .testTag("tab_pill_${section.name.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = sectionIcon(section),
                                            contentDescription = null,
                                            tint = if (selected) NavyAbyss else GoldBright,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = section.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            ),
                                            color = if (selected) NavyAbyss else WhitePure,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 980.dp)
                                .fillMaxWidth()
                                .padding(horizontal = if (isPhone) 16.dp else 28.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            AnimatedContent(
                                targetState = selectedSection,
                                transitionSpec = {
                                    (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 28 })
                                        .togetherWith(fadeOut(tween(150)))
                                },
                                label = "cwp_section_transition",
                            ) { section ->
                                when (section) {
                                    CwpSection.PLEDGE -> PledgeSectionScreen(
                                        isWide = isWideContent,
                                        currentUserId = viewModel.currentUserId,
                                        defaultDisplayName = viewModel.currentUserName,
                                        publicPledgesState = publicPledges,
                                        myPledgesState = myPledges,
                                        onCreatePledge = viewModel::createPledge,
                                        onActivatePledge = viewModel::activatePledge,
                                    )
                                    CwpSection.VENTURES -> VenturesSectionScreen(
                                        isWide = isWideContent,
                                        currentUserId = viewModel.currentUserId,
                                        defaultProposerName = viewModel.currentUserName,
                                        proposalsState = proposals,
                                        onCreateProposal = viewModel::createVentureProposal,
                                        onEndorseProposal = viewModel::endorseVentureProposal,
                                    )
                                    CwpSection.JOBS -> JobsSectionScreen(
                                        defaultApplicantName = viewModel.currentUserName,
                                        jobsState = jobs,
                                        myApplicationsState = myApps,
                                        onCreateJob = viewModel::createJobListing,
                                        onApplyJob = { job, name, contact, skills ->
                                            viewModel.submitJobApplication(
                                                jobId = job.id,
                                                jobTitle = job.title,
                                                ventureName = job.ventureName,
                                                applicantName = name,
                                                contactHandle = contact,
                                                skillsSummary = skills,
                                            )
                                        },
                                    )
                                    CwpSection.MONEY_POOL -> MoneyPoolSectionScreen(
                                        currentUserId = viewModel.currentUserId,
                                        defaultMemberName = viewModel.currentUserName,
                                        teamsState = poolTeams,
                                        checkinsState = poolCheckins,
                                        onCreateMoneyPool = viewModel::createMoneyPoolRun,
                                        onLogCheckin = viewModel::logMoneyPoolCheckin,
                                    )
                                    CwpSection.WISH_LIST -> WishListSectionScreen(
                                        defaultRequesterName = viewModel.currentUserName,
                                        wishState = wishItems,
                                        onSubmitWish = viewModel::submitWishItem,
                                    )
                                    CwpSection.SKILL_BUILDER -> SkillBuilderSectionScreen(
                                        currentUserId = viewModel.currentUserId,
                                        defaultMemberName = viewModel.currentUserName,
                                        profilesState = skillProfiles,
                                        onCreateProfile = viewModel::createSkillProfile,
                                        onEndorseProfile = viewModel::endorseSkillProfile,
                                    )
                                    CwpSection.DONATE_PAY -> DonatePaySectionScreen(
                                        paymentIntentsState = paymentIntents,
                                        onRoutePayment = viewModel::logPaymentRouteIntent,
                                        onCopiedNotice = viewModel::showStatus,
                                    )
                                    CwpSection.SPONSORS -> SponsorsSectionScreen(
                                        sponsorsState = sponsors,
                                        onCreateSponsor = viewModel::createSponsorEntry,
                                    )
                                    CwpSection.FUNNEL -> FunnelSectionScreen(
                                        leadsState = funnelLeads,
                                        onCaptureLead = viewModel::captureFunnelLead,
                                        onAdvanceStage = viewModel::advanceFunnelLeadStage,
                                    )
                                    CwpSection.INVESTOR_KIT -> InvestorKitSectionScreen(
                                        publicPledgesState = publicPledges,
                                        onCopiedNotice = viewModel::showStatus,
                                    )
                                    CwpSection.CHAT -> ChatSectionScreen(
                                        isWide = isWideContent,
                                        currentUserId = viewModel.currentUserId,
                                        currentUserName = viewModel.currentUserName,
                                        memberDirectoryState = memberDirectory,
                                        communityMessagesState = communityMessages,
                                        privateThreadsState = privateThreads,
                                        selectedThreadId = selectedPrivateThreadId,
                                        activePrivateMessagesState = activePrivateMessages,
                                        onSendCommunityMessage = viewModel::sendCommunityMessage,
                                        onOpenPrivateChatWith = viewModel::openPrivateChatWith,
                                        onSelectThread = viewModel::selectPrivateThread,
                                        onSendPrivateMessage = viewModel::sendPrivateMessage,
                                    )
                                    CwpSection.AWARDS -> AwardsSectionScreen(
                                        isWide = isWideContent,
                                        currentUserName = viewModel.currentUserName,
                                        awards = awardProgress,
                                        onClaimAward = viewModel::claimAward,
                                        onClaimAllReady = viewModel::claimAllReadyAwards,
                                    )
                                    CwpSection.GEMINI_AI -> GeminiAdvisorScreen(
                                        currentUserName = viewModel.currentUserName,
                                        liveSeatsCount = liveSeatsCount,
                                        activePoolSquadsCount = (poolTeams as? UiState.Success)?.data?.size ?: 0,
                                        rankTitle = memberRank.title,
                                        history = geminiHistory,
                                        requestState = geminiRequestState,
                                        onSendPrompt = viewModel::sendGeminiPrompt,
                                        onRetryLast = viewModel::retryLastGeminiPrompt,
                                        onClearChat = viewModel::clearGeminiChat,
                                    )
                                }
                            }

                            HorizontalDivider(color = NavyBorder)
                            WoeContactFooter()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CwpDesktopSidebar(
    selectedSection: CwpSection,
    liveSeatsCount: Int,
    claimedAwardsCount: Int,
    totalAwardsCount: Int,
    rankTitle: String,
    currentUserName: String,
    onSelectSection: (CwpSection) -> Unit,
    onSignOut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(264.dp)
            .fillMaxHeight()
            .background(NavyAbyss)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_cwp_launcher_fg),
                contentDescription = "CWP emblem",
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
            Column {
                Text("COLLECTIVE WEALTH", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                Text("A WOECO INITIATIVE", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
            }
        }

        Surface(
            color = NavyElevated,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("FOUNDING SEATS · $rankTitle.uppercase()", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                Text("$liveSeatsCount / 10,000 seats", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                Text("Awards: $claimedAwardsCount / $totalAwardsCount badges", style = MaterialTheme.typography.labelSmall, color = EmeraldWin)
                Text("Signed in: $currentUserName", style = MaterialTheme.typography.labelSmall, color = SlateLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(4.dp))

        CwpSection.entries.forEach { section ->
            val selected = section == selectedSection
            Surface(
                color = if (selected) GoldAntique else NavyCard.copy(alpha = 0.45f),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, if (selected) GoldBright else NavyBorder.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onSelectSection(section) }
                    .testTag("sidebar_nav_${section.name.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = sectionIcon(section),
                        contentDescription = null,
                        tint = if (selected) NavyAbyss else GoldBright,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) NavyAbyss else WhitePure,
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Surface(
            color = NavyCard,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onSignOut)
                .testTag("desktop_sign_out_button"),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = SlateLight, modifier = Modifier.size(18.dp))
                Text("Sign Out", style = MaterialTheme.typography.labelLarge, color = WhitePure)
            }
        }
    }
}

@Composable
private fun WoeContactFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "${stringResource(R.string.cwp_full_title)} · ${stringResource(R.string.cwp_initiative_subtitle)}",
            style = MaterialTheme.typography.labelSmall,
            color = GoldBright,
        )
        Text(
            text = "${stringResource(R.string.cwp_contact_email)} · ${stringResource(R.string.cwp_contact_phone)} · ${stringResource(R.string.cwp_contact_city)} · Cash App ${stringResource(R.string.cwp_cashapp_handle)}",
            style = MaterialTheme.typography.labelSmall,
            color = SlateMuted,
        )
        Text(
            text = stringResource(R.string.cwp_honesty_disclosure),
            style = MaterialTheme.typography.labelSmall,
            color = SlateLight,
        )
    }
}
