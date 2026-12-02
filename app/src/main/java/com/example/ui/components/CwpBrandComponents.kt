package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CwpReferenceCatalog
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.SlateLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WhitePure
import java.text.NumberFormat
import java.util.Locale

fun formatUsd(amount: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    return formatter.format(amount)
}

@Composable
fun WoeSectionCard(
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val bubbleShape = RoundedCornerShape(26.dp)
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (highlightGold) NavyElevated else NavyCard,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (highlightGold) 8.dp else 4.dp,
        ),
        border = BorderStroke(
            width = if (highlightGold) 1.35.dp else 1.dp,
            color = if (highlightGold) GoldAntique.copy(alpha = 0.65f) else NavyBorder.copy(alpha = 0.85f),
        ),
        shape = bubbleShape,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = if (highlightGold) {
                            listOf(GoldAntique.copy(alpha = 0.08f), Color.Transparent)
                        } else {
                            listOf(WhitePure.copy(alpha = 0.04f), Color.Transparent)
                        },
                    )
                ),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
                content = content,
            )
        }
    }
}

@Composable
fun SectionHeader(
    badge: String,
    title: String,
    subtitle: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            color = GoldAntique.copy(alpha = 0.16f),
            shape = CircleShape,
            border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = WhitePure,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SlateLight,
        )
    }
}

@Composable
fun HonestyDisclosureBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AmberNotice.copy(alpha = 0.12f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, AmberNotice.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = AmberNotice.copy(alpha = 0.2f),
                shape = CircleShape,
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Transparency notice",
                        tint = AmberNotice,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = stringResource(R.string.cwp_honesty_disclosure),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = WhitePure,
            )
        }
    }
}

@Composable
fun FoundingSeatsCountdownCard(
    claimedSeats: Int,
    monthlyRunRateUsd: Long,
) {
    val maxSeats = CwpReferenceCatalog.MAX_FOUNDING_SEATS
    val remaining = (maxSeats - claimedSeats).coerceAtLeast(0)
    val rawProgress = (claimedSeats.toFloat() / maxSeats.toFloat()).coerceIn(0f, 1f).coerceAtLeast(0.025f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "founding_seats_progress",
    )

    WoeSectionCard(highlightGold = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FOUNDING SEATS COUNTDOWN",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                )
                Text(
                    text = "$remaining seats remaining",
                    style = MaterialTheme.typography.displayMedium,
                    color = WhitePure,
                )
            }
            Surface(
                color = NavyAbyss,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.5f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text("LIVE LEDGER", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                    Text(
                        text = "$claimedSeats / 10,000",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright,
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape),
            color = GoldAntique,
            trackColor = NavyAbyss,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricPill(label = "Live Monthly", value = formatUsd(monthlyRunRateUsd), modifier = Modifier.weight(1f))
            MetricPill(label = "Goal / Month", value = "$1,000,000", modifier = Modifier.weight(1f))
            MetricPill(label = "Goal / Year", value = "$12,000,000", modifier = Modifier.weight(1f))
        }

        Text(
            text = "\"${stringResource(R.string.cwp_manager_line)}\"",
            style = MaterialTheme.typography.labelLarge,
            color = GoldBright,
        )
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    accent: Color = GoldBright,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = NavyAbyss.copy(alpha = 0.72f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, NavyBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
            Text(text = value, style = MaterialTheme.typography.labelMedium, color = accent)
        }
    }
}

@Composable
fun LoadingStateBox(label: String) {
    WoeSectionCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GoldAntique, strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Syncing $label…", style = MaterialTheme.typography.bodyMedium, color = SlateLight)
        }
    }
}

@Composable
fun ErrorStateBox(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CoralAlert.copy(alpha = 0.14f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Filled.ErrorOutline, contentDescription = "Error", tint = CoralAlert)
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = WhitePure)
        }
    }
}

@Composable
fun EmptyStateBox(title: String, tip: String) {
    WoeSectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                color = GoldAntique.copy(alpha = 0.14f),
                shape = CircleShape,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = GoldAntique,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = WhitePure)
                Text(text = tip, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
            }
        }
    }
}
