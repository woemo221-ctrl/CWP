package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AwardDefinition
import com.example.data.AwardProgressItem
import com.example.data.CwpReferenceCatalog
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.WoeSectionCard
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.SlateLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WhitePure

private val BronzeTierColor = Color(0xFFCD7F32)
private val SilverTierColor = Color(0xFFD8DEE9)
private val DiamondTierColor = Color(0xFF67E8F9)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AwardsSectionScreen(
    isWide: Boolean,
    currentUserName: String,
    awards: List<AwardProgressItem>,
    onClaimAward: (AwardDefinition) -> Unit,
    onClaimAllReady: (List<AwardProgressItem>) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Ready", "Earned", "Capital", "Money Pool", "Community")

    val claimedCount = awards.count { it.claimed }
    val unlockedCount = awards.count { it.unlocked }
    val readyAwards = awards.filter { it.readyToClaim }
    val earnedXp = awards.filter { it.claimed }.sumOf { it.definition.xp }
    val pendingXp = readyAwards.sumOf { it.definition.xp }
    val rankInfo = CwpReferenceCatalog.rankForXp(earnedXp)

    val xpTargetFraction = (rankInfo.currentXp.toFloat() / rankInfo.nextThresholdXp.coerceAtLeast(1L).toFloat())
        .coerceIn(0.04f, 1f)
    val animatedXpProgress by animateFloatAsState(
        targetValue = xpTargetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "xp_rank_progress",
    )

    val filteredAwards = remember(awards, selectedFilter) {
        when (selectedFilter) {
            "Ready" -> awards.filter { it.readyToClaim }
            "Earned" -> awards.filter { it.claimed }
            "Capital", "Money Pool", "Community" -> awards.filter { it.definition.category == selectedFilter }
            else -> awards
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            badge = "SECTION 12 · PROGRESS BADGES & AWARDS",
            title = "Badges & Awards",
            subtitle = "Earn milestones as you claim founding seats, complete 30/60/90-day Money Pool runs, build skills, and rally the community.",
        )

        WoeSectionCard(highlightGold = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(GoldBright.copy(alpha = 0.35f), NavyAbyss),
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            color = GoldAntique,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = "Member rank emblem",
                                    tint = NavyAbyss,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "LVL ${rankInfo.levelNumber} · ${rankInfo.title.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                        )
                        Text(
                            text = currentUserName,
                            style = MaterialTheme.typography.titleLarge,
                            color = WhitePure,
                        )
                        Text(
                            text = rankInfo.nextTitle?.let {
                                "${rankInfo.currentXp} / ${rankInfo.nextThresholdXp} XP to $it"
                            } ?: "${rankInfo.currentXp} XP · Top Rank Achieved",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateLight,
                        )
                    }
                }

                if (readyAwards.isNotEmpty()) {
                    Button(
                        onClick = { onClaimAllReady(awards) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("claim_all_awards_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Claim +${pendingXp} XP")
                    }
                }
            }

            LinearProgressIndicator(
                progress = { animatedXpProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape),
                color = GoldAntique,
                trackColor = NavyAbyss,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricPill(label = "Claimed", value = "$claimedCount / ${awards.size}", modifier = Modifier.weight(1f))
                MetricPill(
                    label = "Ready",
                    value = "${readyAwards.size} ready",
                    accent = if (readyAwards.isNotEmpty()) EmeraldWin else SlateLight,
                    modifier = Modifier.weight(1f),
                )
                MetricPill(label = "Unlocked", value = "$unlockedCount / ${awards.size}", accent = GoldBright, modifier = Modifier.weight(1f))
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            filters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    shape = RoundedCornerShape(50),
                    label = {
                        val badgeSuffix = if (filter == "Ready" && readyAwards.isNotEmpty()) " (${readyAwards.size})" else ""
                        Text("$filter$badgeSuffix")
                    },
                    modifier = Modifier.testTag("award_filter_${filter.lowercase().replace(" ", "_")}"),
                )
            }
        }

        if (filteredAwards.isEmpty()) {
            EmptyStateBox(
                title = "No badges in this filter yet",
                tip = "Switch back to All or keep building pledges, Money Pool check-ins, and skills to unlock new awards.",
            )
        } else if (isWide) {
            val chunked = filteredAwards.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                chunked.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        pair.forEach { item ->
                            AwardBadgeCard(
                                item = item,
                                onClaim = { onClaimAward(item.definition) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                filteredAwards.forEach { item ->
                    AwardBadgeCard(
                        item = item,
                        onClaim = { onClaimAward(item.definition) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AwardBadgeCard(
    item: AwardProgressItem,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val def = item.definition
    val tierColor = when (def.tier) {
        "Diamond" -> DiamondTierColor
        "Gold" -> GoldBright
        "Silver" -> SilverTierColor
        else -> BronzeTierColor
    }
    val animatedProgress by animateFloatAsState(
        targetValue = item.progressFraction.coerceAtLeast(0.04f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "award_progress_${def.id}",
    )

    WoeSectionCard(
        modifier = modifier.testTag("award_card_${def.id}"),
        highlightGold = item.claimed || item.readyToClaim,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.unlocked) tierColor.copy(alpha = 0.22f) else NavyAbyss
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = if (item.unlocked) tierColor else NavyElevated,
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, if (item.unlocked) WhitePure.copy(alpha = 0.5f) else NavyBorder),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = iconForAward(def.id),
                            contentDescription = def.title,
                            tint = if (item.unlocked) NavyAbyss else SlateMuted,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = tierColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, tierColor.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = "${def.tier.uppercase()} · +${def.xp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = tierColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = def.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted,
                    )
                }

                Text(
                    text = def.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WhitePure,
                )
                Text(
                    text = def.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateLight,
                )
            }
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = when {
                item.claimed -> EmeraldWin
                item.readyToClaim -> GoldBright
                else -> NavyBorder
            },
            trackColor = NavyAbyss,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Progress: ${item.current} / ${def.target}",
                style = MaterialTheme.typography.labelMedium,
                color = if (item.unlocked) EmeraldWin else SlateMuted,
            )

            when {
                item.claimed -> {
                    Surface(
                        color = EmeraldWin.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, EmeraldWin.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Award claimed", tint = EmeraldWin, modifier = Modifier.size(16.dp))
                            Text("CLAIMED", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldWin)
                        }
                    }
                }

                item.readyToClaim -> {
                    Button(
                        onClick = onClaim,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("claim_award_${def.id}"),
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Claim +${def.xp} XP")
                    }
                }

                else -> {
                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, NavyBorder),
                    ) {
                        Text(
                            text = "IN PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun iconForAward(awardId: String): ImageVector = when (awardId) {
    "founding_seat" -> Icons.Filled.Bolt
    "activated_builder" -> Icons.Filled.Verified
    "pool_captain" -> Icons.Filled.Savings
    "steady_saver" -> Icons.Filled.TrendingUp
    "streak_keeper" -> Icons.Filled.LocalFireDepartment
    "goal_finisher" -> Icons.Filled.EmojiEvents
    "venture_architect" -> Icons.Filled.Landscape
    "skill_certified" -> Icons.Filled.Construction
    "town_hall_voice" -> Icons.Filled.Forum
    "outreach_advocate" -> Icons.Filled.MilitaryTech
    else -> Icons.Filled.WorkspacePremium
}
