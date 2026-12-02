package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timeline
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CwpReferenceCatalog
import com.example.data.FunnelLead
import com.example.data.PaymentIntentRecord
import com.example.data.PledgeEntry
import com.example.data.SponsorEntry
import com.example.data.SponsorRateTier
import com.example.data.UiState
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.ErrorStateBox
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

@Composable
fun DonatePaySectionScreen(
    paymentIntentsState: UiState<List<PaymentIntentRecord>>,
    onRoutePayment: (Long, String, Boolean) -> Unit,
    onCopiedNotice: (String) -> Unit,
) {
    val context = LocalContext.current
    var amountText by remember { mutableStateOf("100") }
    var purpose by remember { mutableStateOf("Founding Seat Monthly Contribution") }
    var riskAccepted by remember { mutableStateOf(false) }
    val parsedAmount = amountText.toLongOrNull() ?: 0L
    val cashAppUrl = stringResource(R.string.cwp_cashapp_url)
    val cashAppHandle = stringResource(R.string.cwp_cashapp_handle)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            badge = "SECTION 07 · TRANSPARENT ROUTING",
            title = "Donate / Pay via Cash App",
            subtitle = "Routes directly to WoeCo's official handle $cashAppHandle only after explicit risk acknowledgment.",
        )

        HonestyDisclosureBanner()

        WoeSectionCard(highlightGold = true) {
            Text("SELECT AMOUNT & PURPOSE", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CwpReferenceCatalog.pledgeLadder.forEach { preset ->
                    FilterChip(
                        selected = parsedAmount == preset,
                        onClick = { amountText = preset.toString() },
                        label = { Text("\$$preset") },
                    )
                }
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Contribution Amount (USD)") },
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("donate_amount_input"),
            )
            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = { Text("Purpose / Memo") },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("donate_purpose_input"),
            )

            Surface(
                color = NavyAbyss,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (riskAccepted) EmeraldWin else GoldAntique.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { riskAccepted = !riskAccepted },
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Checkbox(
                        checked = riskAccepted,
                        onCheckedChange = { riskAccepted = it },
                        modifier = Modifier.testTag("risk_acknowledgment_checkbox"),
                    )
                    Text(
                        text = "I acknowledge that WoeCo is a for-profit business, not a 501(c)(3), gifts are not tax-deductible, and all venture capital carries risk.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WhitePure,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        onRoutePayment(parsedAmount, purpose, riskAccepted)
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Cash App Handle", cashAppHandle))
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(cashAppUrl)))
                        }
                    },
                    enabled = riskAccepted && parsedAmount > 0L,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("route_cashapp_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Route to Cash App $cashAppHandle")
                }
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Cash App Handle", cashAppHandle))
                        onCopiedNotice("Copied $cashAppHandle to clipboard.")
                    },
                    modifier = Modifier.height(50.dp).testTag("copy_cashapp_button"),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy handle")
                }
            }
        }

        val intents = (paymentIntentsState as? UiState.Success)?.data.orEmpty()
        if (intents.isNotEmpty()) {
            WoeSectionCard {
                Text("RISK-ACKNOWLEDGED ROUTE LOG (PRIVATE)", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                intents.take(10).forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("${item.purpose} -> ${item.destinationHandle}", style = MaterialTheme.typography.bodyMedium, color = SlateLight, modifier = Modifier.weight(1f))
                        Text(formatUsd(item.amountUsd), style = MaterialTheme.typography.labelMedium, color = GoldBright)
                    }
                }
            }
        }
    }
}

@Composable
fun SponsorsSectionScreen(
    sponsorsState: UiState<List<SponsorEntry>>,
    onCreateSponsor: (String, SponsorRateTier, String) -> Unit,
) {
    var showSponsorDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeader(
                    badge = "SECTION 08 · PUBLISHED RATE CARD",
                    title = "Sponsors & Partners",
                    subtitle = "Transparent sponsorship pricing funding outreach, jobs, and Money Pool sprints.",
                )
            }
            Button(
                onClick = { showSponsorDialog = true },
                modifier = Modifier.testTag("claim_sponsor_button"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Sponsor")
            }
        }

        WoeSectionCard(highlightGold = true) {
            Text("OFFICIAL RATE CARD", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            CwpReferenceCatalog.sponsorRates.forEach { tier ->
                Surface(
                    color = NavyAbyss,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tier.name, style = MaterialTheme.typography.titleMedium, color = WhitePure)
                            Text(tier.placementDetail, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                        }
                        Text(tier.priceLabel, style = MaterialTheme.typography.labelMedium, color = GoldBright)
                    }
                }
            }
        }

        Text("SPONSORS WALL", style = MaterialTheme.typography.labelSmall, color = GoldBright)
        when (sponsorsState) {
            UiState.Loading -> LoadingStateBox("Sponsors Wall")
            is UiState.Error -> ErrorStateBox(sponsorsState.message)
            is UiState.Success -> {
                if (sponsorsState.data.isEmpty()) {
                    EmptyStateBox(
                        title = "Sponsors Wall is open",
                        tip = "Claim a \$50/mo Wall spot, \$150/mo Venture Banner, or \$500 Tournament sponsorship.",
                    )
                } else {
                    sponsorsState.data.forEach { sponsor ->
                        WoeSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(sponsor.sponsorName, style = MaterialTheme.typography.titleLarge, color = WhitePure)
                                Surface(
                                    color = GoldAntique.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text(
                                        text = "${formatUsd(sponsor.monthlyRateUsd)} TIER",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Text(sponsor.tagline, style = MaterialTheme.typography.bodyMedium, color = SlateLight)
                        }
                    }
                }
            }
        }
    }

    if (showSponsorDialog) {
        ClaimSponsorDialog(
            onDismiss = { showSponsorDialog = false },
            onSubmit = { name, tier, tagline ->
                onCreateSponsor(name, tier, tagline)
                showSponsorDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FunnelSectionScreen(
    leadsState: UiState<List<FunnelLead>>,
    onCaptureLead: (String, String, String?, String, String) -> Unit,
    onAdvanceStage: (String, String) -> Unit,
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Columbus, OH") }
    var interest by remember { mutableStateOf("Founding Pledge ($100/mo)") }

    val leads = (leadsState as? UiState.Success)?.data.orEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            badge = "SECTION 09 · OUTREACH ENGINE",
            title = "Lead Capture & Funnel",
            subtitle = "Live outreach pipeline: Captured -> Pledged -> Activated -> Member -> Advocate.",
        )

        WoeSectionCard(highlightGold = true) {
            Text("LIVE PIPELINE STAGES", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CwpReferenceCatalog.funnelStages.forEach { stage ->
                    val count = leads.count { it.stage == stage }
                    MetricPill(label = stage, value = "$count leads")
                }
            }
        }

        WoeSectionCard {
            Text("LEAD CAPTURE DOOR (PRIVATE TO YOUR ACCOUNT)", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth().testTag("lead_name_input"))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth().testTag("lead_email_input"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone (Optional)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = interest, onValueChange = { interest = it }, label = { Text("Interest Area") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onCaptureLead(fullName, email, phone, city, interest)
                    fullName = ""
                    email = ""
                    phone = ""
                },
                enabled = fullName.trim().isNotEmpty() && email.contains("@") && city.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("capture_lead_button"),
            ) {
                Text("Capture Lead into Pipeline")
            }
        }

        when (leadsState) {
            UiState.Loading -> LoadingStateBox("funnel pipeline")
            is UiState.Error -> ErrorStateBox(leadsState.message)
            is UiState.Success -> {
                if (leadsState.data.isEmpty()) {
                    EmptyStateBox(
                        title = "No leads captured yet",
                        tip = "Use the Lead Capture Door above to add outreach contacts and advance them across all 5 pipeline stages.",
                    )
                } else {
                    leadsState.data.forEach { lead ->
                        val currentIndex = CwpReferenceCatalog.funnelStages.indexOf(lead.stage).coerceAtLeast(0)
                        val nextStage = CwpReferenceCatalog.funnelStages.getOrNull(currentIndex + 1)
                        WoeSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lead.fullName, style = MaterialTheme.typography.titleMedium, color = WhitePure)
                                    Text("${lead.city} · ${lead.interestArea}", style = MaterialTheme.typography.bodyMedium, color = SlateLight)
                                    Text(lead.email, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        color = GoldAntique.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Text(
                                            text = lead.stage,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                    if (nextStage != null) {
                                        TextButton(onClick = { onAdvanceStage(lead.id, nextStage) }) {
                                            Text("Move -> $nextStage")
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
fun InvestorKitSectionScreen(
    publicPledgesState: UiState<List<PledgeEntry>>,
    onCopiedNotice: (String) -> Unit,
) {
    val context = LocalContext.current
    val pledges = (publicPledgesState as? UiState.Success)?.data.orEmpty()
    val liveCount = pledges.size
    val liveMonthly = pledges.sumOf { it.tierAmount }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            badge = "SECTION 10 · ANGEL PITCH & CHARTER",
            title = "Investor Kit",
            subtitle = "Everything in the open: live pledge count, 40/25/15/10/5/5 split, 10%-of-profits-only rule, and save-first timeline.",
        )

        WoeSectionCard(highlightGold = true) {
            Text("LIVE ANGEL SNAPSHOT", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricPill("Live Pledges", "$liveCount / 10,000", modifier = Modifier.weight(1f))
                MetricPill("Monthly Committed", formatUsd(liveMonthly), modifier = Modifier.weight(1f))
                MetricPill("Manager Rule", "10% Profits Only", accent = EmeraldWin, modifier = Modifier.weight(1f))
            }
            Text(
                text = "Manager's 10%-of-Profits-Only Rule: \"The manager eats only when the ventures win.\" Zero management fee drawn off gross pledges.",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateLight,
            )
        }

        WoeSectionCard {
            Text("CAPITAL ALLOCATION SPLIT (40 / 25 / 15 / 10 / 5 / 5)", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            CwpReferenceCatalog.fundSplit.forEach { slice ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(slice.label, style = MaterialTheme.typography.titleMedium, color = WhitePure)
                        Text("${slice.percent}%", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                    }
                    LinearProgressIndicator(
                        progress = { slice.percent / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = GoldAntique,
                        trackColor = NavyAbyss,
                    )
                    Text(slice.purpose, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                }
            }
        }

        WoeSectionCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Timeline, contentDescription = null, tint = GoldBright)
                Text("SAVE-FIRST TIMELINE", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            }
            CwpReferenceCatalog.saveFirstTimeline.forEachIndexed { index, milestone ->
                Surface(
                    color = NavyAbyss,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(color = GoldAntique, shape = RoundedCornerShape(50)) {
                            Text(
                                text = "0${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NavyAbyss,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${milestone.dateWindow} — ${milestone.title}", style = MaterialTheme.typography.titleMedium, color = WhitePure)
                            Text(milestone.detail, style = MaterialTheme.typography.bodyMedium, color = SlateLight)
                        }
                    }
                }
            }
        }

        // Sister Build: CWP Beta
        WoeSectionCard(highlightGold = true) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                Text("SISTER BUILD · CWP BETA", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            }
            Text("Invite-Only Crew Edition", style = MaterialTheme.typography.titleLarge, color = WhitePure)
            Text(
                text = "Woe issues one-time invite codes. Members get crewed onto exclusive ventures with missions — separate companion app sharing the same navy & antique gold WoeCo design system.",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateLight,
            )
        }

        // Export / Share One-Page Spec Doc
        WoeSectionCard {
            Text("ONE-PAGE BUILD SPEC", style = MaterialTheme.typography.labelSmall, color = GoldBright)
            Text(
                text = "Share or copy the complete CWP + WoeCo one-page specification sheet for investors, advisors, or sister builders.",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateLight,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("CWP One-Page Spec", CwpReferenceCatalog.onePageSpecSummary))
                        onCopiedNotice("One-page CWP spec copied to clipboard.")
                    },
                    modifier = Modifier.weight(1f).testTag("copy_spec_button"),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy Spec")
                }
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Collective Wealth Project — One-Page Spec")
                            putExtra(Intent.EXTRA_TEXT, CwpReferenceCatalog.onePageSpecSummary)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share CWP Spec"))
                    },
                    modifier = Modifier.weight(1f).testTag("share_spec_button"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Spec")
                }
            }
        }
    }
}

@Composable
private fun ClaimSponsorDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, SponsorRateTier, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf(CwpReferenceCatalog.sponsorRates[1]) }
    var tagline by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        title = { Text("Claim Sponsor Placement", color = WhitePure) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Sponsor / Business Name") })
                OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Community Tagline") })
                Text("Select Rate Card Tier", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                CwpReferenceCatalog.sponsorRates.forEach { tier ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedTier = tier },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilterChip(
                            selected = selectedTier.code == tier.code,
                            onClick = { selectedTier = tier },
                            label = { Text("${tier.name} (${tier.priceLabel})") },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name, selectedTier, tagline) },
                enabled = name.trim().length >= 2 && tagline.trim().length >= 2,
            ) {
                Text("Publish to Wall")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
