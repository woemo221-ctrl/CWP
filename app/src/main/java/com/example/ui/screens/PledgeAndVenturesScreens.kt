package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CwpReferenceCatalog
import com.example.data.PledgeEntry
import com.example.data.UiState
import com.example.data.VentureProposal
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.ErrorStateBox
import com.example.ui.components.FoundingSeatsCountdownCard
import com.example.ui.components.HonestyDisclosureBanner
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.WoeSectionCard
import com.example.ui.components.formatUsd
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.SlateLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WhitePure
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PledgeSectionScreen(
    isWide: Boolean,
    currentUserId: String,
    defaultDisplayName: String,
    publicPledgesState: UiState<List<PledgeEntry>>,
    myPledgesState: UiState<List<PledgeEntry>>,
    onCreatePledge: (String, Long, Long, String?, String) -> Unit,
    onActivatePledge: (String, Long) -> Unit,
) {
    val publicList = (publicPledgesState as? UiState.Success)?.data.orEmpty()
    val myList = (myPledgesState as? UiState.Success)?.data.orEmpty()
    val liveSeatsCount = publicList.size
    val liveMonthlyUsd = publicList.sumOf { it.tierAmount }

    var selectedTier by remember { mutableLongStateOf(100L) }
    var pledgeName by remember(defaultDisplayName) { mutableStateOf(defaultDisplayName) }
    var pledgeNote by remember { mutableStateOf("") }
    var publicVisibility by remember { mutableStateOf(true) }

    var calcMembers by remember { mutableFloatStateOf(2500f) }
    var calcTier by remember { mutableLongStateOf(100L) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            badge = "SECTION 01 · LIVE PLEDGE LEDGER",
            title = "Collective Wealth Pledge",
            subtitle = "10,000 founding seats. \$100/month target = \$1,000,000/month building businesses, buying land, and creating jobs.",
        )

        HonestyDisclosureBanner()

        FoundingSeatsCountdownCard(
            claimedSeats = liveSeatsCount,
            monthlyRunRateUsd = liveMonthlyUsd,
        )

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PledgeLadderCard(
                    modifier = Modifier.weight(1f),
                    selectedTier = selectedTier,
                    onSelectTier = { selectedTier = it },
                    pledgeName = pledgeName,
                    onNameChange = { pledgeName = it },
                    pledgeNote = pledgeNote,
                    onNoteChange = { pledgeNote = it },
                    publicVisibility = publicVisibility,
                    onVisibilityChange = { publicVisibility = it },
                    nextSeatNumber = (liveSeatsCount + 1).coerceIn(1, 10_000).toLong(),
                    onSubmit = {
                        onCreatePledge(
                            pledgeName,
                            selectedTier,
                            (liveSeatsCount + 1).coerceIn(1, 10_000).toLong(),
                            pledgeNote,
                            if (publicVisibility) "public" else "private",
                        )
                        pledgeNote = ""
                    },
                )
                FundCalculatorCard(
                    modifier = Modifier.weight(1f),
                    members = calcMembers,
                    onMembersChange = { calcMembers = it },
                    tier = calcTier,
                    onTierChange = { calcTier = it },
                )
            }
        } else {
            PledgeLadderCard(
                selectedTier = selectedTier,
                onSelectTier = { selectedTier = it },
                pledgeName = pledgeName,
                onNameChange = { pledgeName = it },
                pledgeNote = pledgeNote,
                onNoteChange = { pledgeNote = it },
                publicVisibility = publicVisibility,
                onVisibilityChange = { publicVisibility = it },
                nextSeatNumber = (liveSeatsCount + 1).coerceIn(1, 10_000).toLong(),
                onSubmit = {
                    onCreatePledge(
                        pledgeName,
                        selectedTier,
                        (liveSeatsCount + 1).coerceIn(1, 10_000).toLong(),
                        pledgeNote,
                        if (publicVisibility) "public" else "private",
                    )
                    pledgeNote = ""
                },
            )
            FundCalculatorCard(
                members = calcMembers,
                onMembersChange = { calcMembers = it },
                tier = calcTier,
                onTierChange = { calcTier = it },
            )
        }

        if (myList.isNotEmpty()) {
            WoeSectionCard {
                Text("YOUR PLEDGE LEDGER", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                myList.forEach { pledge ->
                    Surface(
                        color = NavyAbyss.copy(alpha = 0.7f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, NavyBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Seat #${pledge.seatNumber} · \$${pledge.tierAmount}/mo (${pledge.status.uppercase()})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WhitePure,
                                )
                                if (!pledge.note.isNullOrBlank()) {
                                    Text(pledge.note, style = MaterialTheme.typography.bodyMedium, color = SlateLight)
                                }
                            }
                            if (pledge.status == "pledged") {
                                OutlinedButton(
                                    onClick = { onActivatePledge(pledge.id, pledge.tierAmount) },
                                    modifier = Modifier.testTag("activate_pledge_${pledge.id}"),
                                ) {
                                    Text("Activate")
                                }
                            } else {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Activated", tint = EmeraldWin)
                            }
                        }
                    }
                }
            }
        }

        WoeSectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("PUBLIC PLEDGE WALL", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                Text("${publicList.size} entries", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
            }
            when (publicPledgesState) {
                UiState.Loading -> LoadingStateBox("pledge wall")
                is UiState.Error -> ErrorStateBox(publicPledgesState.message)
                is UiState.Success -> {
                    if (publicPledgesState.data.isEmpty()) {
                        EmptyStateBox(
                            title = "Claim Founding Seat #1",
                            tip = "Choose a tier on the Pledge Ladder above to anchor the live public wall.",
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            publicPledgesState.data.take(24).forEach { entry ->
                                Surface(
                                    color = NavyAbyss,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (entry.userId == currentUserId) GoldAntique else NavyBorder,
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Seat #${entry.seatNumber} · \$${entry.tierAmount}/mo",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldBright,
                                        )
                                        Text(
                                            text = entry.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = WhitePure,
                                        )
                                        if (!entry.note.isNullOrBlank()) {
                                            Text(
                                                text = entry.note,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SlateMuted,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PledgeLadderCard(
    selectedTier: Long,
    onSelectTier: (Long) -> Unit,
    pledgeName: String,
    onNameChange: (String) -> Unit,
    pledgeNote: String,
    onNoteChange: (String) -> Unit,
    publicVisibility: Boolean,
    onVisibilityChange: (Boolean) -> Unit,
    nextSeatNumber: Long,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WoeSectionCard(modifier = modifier) {
        Text("PLEDGE LADDER ($10 / $25 / $50 / $100)", style = MaterialTheme.typography.labelSmall, color = GoldBright)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CwpReferenceCatalog.pledgeLadder.forEach { tier ->
                val isSelected = tier == selectedTier
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectTier(tier) }
                        .testTag("pledge_tier_$tier"),
                    color = if (isSelected) GoldAntique else NavyAbyss,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (isSelected) GoldBright else NavyBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "\$$tier",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isSelected) NavyAbyss else WhitePure,
                        )
                        Text(
                            text = "/mo",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) NavyAbyss else SlateMuted,
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = pledgeName,
            onValueChange = onNameChange,
            label = { Text("Display Name on Ledger") },
            shape = RoundedCornerShape(18.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pledge_name_input"),
        )
        OutlinedTextField(
            value = pledgeNote,
            onValueChange = onNoteChange,
            label = { Text("Community Dedication (Optional)") },
            shape = RoundedCornerShape(18.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pledge_note_input"),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onVisibilityChange(!publicVisibility) },
        ) {
            Checkbox(
                checked = publicVisibility,
                onCheckedChange = onVisibilityChange,
                modifier = Modifier.testTag("pledge_public_checkbox"),
            )
            Text("Show my seat on the public Pledge Wall", style = MaterialTheme.typography.bodyMedium, color = SlateLight)
        }

        Button(
            onClick = onSubmit,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("submit_pledge_button"),
        ) {
            Icon(Icons.Filled.Bolt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Lock Seat #$nextSeatNumber at \$$selectedTier/mo")
        }
    }
}

@Composable
private fun FundCalculatorCard(
    members: Float,
    onMembersChange: (Float) -> Unit,
    tier: Long,
    onTierChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val memberCount = members.roundToInt().coerceIn(100, 10_000)
    val monthlyTotal = memberCount.toLong() * tier
    val annualTotal = monthlyTotal * 12L

    WoeSectionCard(modifier = modifier) {
        Text("TRANSPARENT FUND CALCULATOR", style = MaterialTheme.typography.labelSmall, color = GoldBright)
        Text(
            text = "$memberCount members × \$$tier/mo",
            style = MaterialTheme.typography.titleLarge,
            color = WhitePure,
        )
        Slider(
            value = members,
            onValueChange = onMembersChange,
            valueRange = 100f..10_000f,
            colors = SliderDefaults.colors(thumbColor = GoldBright, activeTrackColor = GoldAntique),
            modifier = Modifier.testTag("fund_calc_slider"),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CwpReferenceCatalog.pledgeLadder.forEach { t ->
                FilterChip(
                    selected = tier == t,
                    onClick = { onTierChange(t) },
                    label = { Text("\$$t") },
                    modifier = Modifier.testTag("calc_tier_$t"),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MetricPill(label = "Monthly Pool", value = formatUsd(monthlyTotal), modifier = Modifier.weight(1f))
            MetricPill(label = "Annual Run Rate", value = formatUsd(annualTotal), modifier = Modifier.weight(1f))
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CwpReferenceCatalog.fundSplit.forEach { slice ->
                val sliceUsd = (monthlyTotal * slice.percent) / 100L
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${slice.percent}% ${slice.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateLight,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${formatUsd(sliceUsd)}/mo",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright,
                    )
                }
            }
        }
    }
}

@Composable
fun VenturesSectionScreen(
    isWide: Boolean,
    currentUserId: String,
    defaultProposerName: String,
    proposalsState: UiState<List<VentureProposal>>,
    onCreateProposal: (String, String, String, Double, Long, String, Boolean) -> Unit,
    onEndorseProposal: (String, Long) -> Unit,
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
                    badge = "SECTION 02 · LAND & BUSINESSES",
                    title = "CWP Ventures",
                    subtitle = "Hard assets first. Transparent acquisition targets and community-proposed builds.",
                )
            }
            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("open_propose_venture_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Propose")
            }
        }

        // Featured Venture #1: Madison County, MO
        WoeSectionCard(highlightGold = true) {
            Image(
                painter = painterResource(id = R.drawable.img_madison_resort),
                contentDescription = "Madison County Missouri 28.52-acre log cabin mini resort",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isWide) 250.dp else 190.dp)
                    .clip(RoundedCornerShape(22.dp)),
                contentScale = ContentScale.Crop,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = GoldAntique,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "VENTURE #1 · FEATURED",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NavyAbyss,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "$93,995 TARGET",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldBright,
                )
            }
            Text(
                text = "Madison County, MO — The Log Cabin Mini Resort",
                style = MaterialTheme.typography.displayMedium,
                color = WhitePure,
            )
            Text(
                text = "28.52 acres · Hybrid on/off-grid, self-sustainable, high-tech, nature-aware hospitality & land equity.",
                style = MaterialTheme.typography.bodyLarge,
                color = SlateLight,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricPill(label = "Acreage", value = "28.52 ac", modifier = Modifier.weight(1f))
                MetricPill(label = "Land Price", value = "$93,995", modifier = Modifier.weight(1f))
                MetricPill(label = "940 × $100", value = "100% Funded", accent = EmeraldWin, modifier = Modifier.weight(1f))
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CwpReferenceCatalog.featuredVentureSpecs.forEach { (k, v) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(k, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                        Text(v, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = WhitePure)
                    }
                }
            }
        }

        Text(
            text = "COMMUNITY VENTURE PIPELINE",
            style = MaterialTheme.typography.labelSmall,
            color = GoldBright,
        )

        when (proposalsState) {
            UiState.Loading -> LoadingStateBox("venture proposals")
            is UiState.Error -> ErrorStateBox(proposalsState.message)
            is UiState.Success -> {
                if (proposalsState.data.isEmpty()) {
                    EmptyStateBox(
                        title = "Submit the next land or business proposal",
                        tip = "Tap Propose above to pitch a local venture for community review and endorsements.",
                    )
                } else {
                    proposalsState.data.forEach { proposal ->
                        WoeSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(proposal.title, style = MaterialTheme.typography.titleLarge, color = WhitePure)
                                    Text(
                                        text = "${proposal.location} · ${proposal.acres} acres · ${formatUsd(proposal.estimatedCostUsd)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldBright,
                                    )
                                }
                                if (proposal.offGridHybrid) {
                                    Surface(
                                        color = EmeraldWin.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(Icons.Filled.Eco, contentDescription = null, tint = EmeraldWin, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Hybrid Grid", style = MaterialTheme.typography.labelSmall, color = EmeraldWin)
                                        }
                                    }
                                }
                            }
                            Text(proposal.summary, style = MaterialTheme.typography.bodyMedium, color = SlateLight)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Proposed by ${proposal.proposerName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "${proposal.endorsementsCount} endorsements",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldBright,
                                    )
                                    if (proposal.userId != currentUserId) {
                                        OutlinedButton(
                                            onClick = { onEndorseProposal(proposal.id, proposal.endorsementsCount) },
                                            modifier = Modifier.testTag("endorse_venture_${proposal.id}"),
                                        ) {
                                            Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("+1")
                                        }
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
        ProposeVentureDialog(
            defaultProposer = defaultProposerName,
            onDismiss = { showCreateDialog = false },
            onSubmit = { proposer, title, location, acres, cost, summary, hybrid ->
                onCreateProposal(proposer, title, location, acres, cost, summary, hybrid)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun ProposeVentureDialog(
    defaultProposer: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Double, Long, String, Boolean) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var acresText by remember { mutableStateOf("10") }
    var costText by remember { mutableStateOf("50000") }
    var summary by remember { mutableStateOf("") }
    var offGridHybrid by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Propose Community Venture", color = WhitePure) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Venture Title") })
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("City / County, State") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = acresText,
                        onValueChange = { acresText = it },
                        label = { Text("Acres") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = { Text("Cost USD") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Business / Land Summary") })
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { offGridHybrid = !offGridHybrid },
                ) {
                    Checkbox(checked = offGridHybrid, onCheckedChange = { offGridHybrid = it })
                    Text("Hybrid On/Off-Grid Design", color = SlateLight)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val acres = acresText.toDoubleOrNull()?.takeIf { it > 0 } ?: 1.0
                    val cost = costText.toLongOrNull()?.coerceAtLeast(1000L) ?: 10_000L
                    onSubmit(defaultProposer, title, location, acres, cost, summary, offGridHybrid)
                },
                enabled = title.trim().length >= 2 && location.trim().length >= 2 && summary.trim().length >= 5,
            ) {
                Text("Publish Proposal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
