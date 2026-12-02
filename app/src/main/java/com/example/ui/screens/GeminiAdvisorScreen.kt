package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CwpReferenceCatalog
import com.example.data.GeminiChatTurn
import com.example.data.GeminiRequestState
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.ErrorStateBox
import com.example.ui.components.MetricPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.WoeSectionCard
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.SlateLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WhitePure

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiAdvisorScreen(
    currentUserName: String,
    liveSeatsCount: Int,
    activePoolSquadsCount: Int,
    rankTitle: String,
    history: List<GeminiChatTurn>,
    requestState: GeminiRequestState,
    onSendPrompt: (String, Boolean) -> Unit,
    onRetryLast: () -> Unit,
    onClearChat: () -> Unit,
) {
    var draftPrompt by remember { mutableStateOf("") }
    var shareLiveContext by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val isBusy = requestState is GeminiRequestState.Loading || requestState is GeminiRequestState.Streaming

    LaunchedEffect(history.size, requestState) {
        val totalItems = history.size + if (requestState !is GeminiRequestState.Idle) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            badge = "SECTION 13 · GEMINI AI CO-PILOT",
            title = "WoeCo Strategy Co-Pilot",
            subtitle = "Ask Gemini for 30/60/90 Money Pool plans, Venture #1 breakdowns, Investor Kit pitches, and outreach scripts.",
        )

        WoeSectionCard(highlightGold = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        color = GoldAntique.copy(alpha = 0.2f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.6f)),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Gemini AI icon",
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Gemini 3.8 Flash · Charter Grounded",
                            style = MaterialTheme.typography.titleMedium,
                            color = WhitePure,
                        )
                        Text(
                            text = "Secured via Firebase App Check",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldWin,
                        )
                    }
                }
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("gemini_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Clear Gemini conversation",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricPill(label = "Seats", value = "$liveSeatsCount / 10k", modifier = Modifier.weight(1f))
                MetricPill(label = "Pools", value = "$activePoolSquadsCount squads", modifier = Modifier.weight(1f))
                MetricPill(label = "Rank", value = rankTitle, accent = EmeraldWin, modifier = Modifier.weight(1f))
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = shareLiveContext,
                    onClick = { shareLiveContext = !shareLiveContext },
                    label = {
                        Text(
                            if (shareLiveContext) "Live CWP Context: ON" else "Live CWP Context: OFF"
                        )
                    },
                    modifier = Modifier.testTag("gemini_context_toggle"),
                )
            }
        }

        WoeSectionCard {
            Text(
                text = "QUICK STRATEGY PROMPTS",
                style = MaterialTheme.typography.labelSmall,
                color = GoldBright,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CwpReferenceCatalog.geminiQuickPrompts.forEachIndexed { index, (label, promptText) ->
                    Surface(
                        onClick = {
                            if (!isBusy) {
                                onSendPrompt(promptText, shareLiveContext)
                            }
                        },
                        enabled = !isBusy,
                        color = NavyAbyss,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("gemini_quick_prompt_$index"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = WhitePure,
                            )
                        }
                    }
                }
            }
        }

        WoeSectionCard {
            if (history.isEmpty() && requestState is GeminiRequestState.Idle) {
                EmptyStateBox(
                    title = "Ready to strategize with $currentUserName",
                    tip = "Tap a quick prompt chip above or ask anything about WoeCo's 40/25/15/10/5/5 split, Money Pool runs, or Venture #1.",
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(history, key = { it.id }) { turn ->
                        GeminiBubble(
                            senderLabel = if (turn.isUser) currentUserName else "Gemini Co-Pilot",
                            body = turn.text,
                            isUser = turn.isUser,
                            isStreaming = false,
                        )
                    }
                    when (requestState) {
                        is GeminiRequestState.Loading -> {
                            item(key = "gemini_loading_indicator") {
                                GeminiThinkingBubble()
                            }
                        }
                        is GeminiRequestState.Streaming -> {
                            item(key = "gemini_streaming_bubble") {
                                GeminiBubble(
                                    senderLabel = "Gemini Co-Pilot · Streaming",
                                    body = requestState.partialText,
                                    isUser = false,
                                    isStreaming = true,
                                )
                            }
                        }
                        else -> Unit
                    }
                }
            }

            if (requestState is GeminiRequestState.Error) {
                ErrorStateBox(requestState.message)
                OutlinedButton(
                    onClick = onRetryLast,
                    shape = CircleShape,
                    modifier = Modifier.testTag("gemini_retry_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Retry Gemini prompt",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Retry Last Request")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draftPrompt,
                    onValueChange = { draftPrompt = it.take(1000) },
                    label = { Text("Ask CWP Gemini Co-Pilot…") },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gemini_prompt_input"),
                    maxLines = 3,
                )
                Button(
                    onClick = {
                        val trimmed = draftPrompt.trim()
                        if (trimmed.isNotEmpty() && !isBusy) {
                            onSendPrompt(trimmed, shareLiveContext)
                            draftPrompt = ""
                        }
                    },
                    enabled = draftPrompt.trim().isNotEmpty() && !isBusy,
                    shape = CircleShape,
                    modifier = Modifier.testTag("gemini_send_button"),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = NavyAbyss,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send prompt to Gemini",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GeminiBubble(
    senderLabel: String,
    body: String,
    isUser: Boolean,
    isStreaming: Boolean,
) {
    val bubbleShape = RoundedCornerShape(
        topStart = 22.dp,
        topEnd = 22.dp,
        bottomStart = if (isUser) 22.dp else 6.dp,
        bottomEnd = if (isUser) 6.dp else 22.dp,
    )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Surface(
            color = if (isUser) GoldAntique.copy(alpha = 0.22f) else NavyAbyss,
            shape = bubbleShape,
            border = BorderStroke(
                width = 1.dp,
                color = when {
                    isUser -> GoldAntique.copy(alpha = 0.72f)
                    isStreaming -> EmeraldWin.copy(alpha = 0.75f)
                    else -> NavyBorder
                },
            ),
            modifier = Modifier.widthIn(max = 520.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (!isUser) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = if (isStreaming) EmeraldWin else GoldBright,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = senderLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = when {
                            isUser -> GoldBright
                            isStreaming -> EmeraldWin
                            else -> SlateLight
                        },
                    )
                }
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WhitePure,
                )
            }
        }
    }
}

@Composable
private fun GeminiThinkingBubble() {
    Surface(
        color = NavyAbyss,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 22.dp, bottomStart = 6.dp),
        border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = GoldBright,
                strokeWidth = 2.dp,
            )
            Text(
                text = "Consulting Gemini 3.8 Flash…",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateMuted,
            )
        }
    }
}
