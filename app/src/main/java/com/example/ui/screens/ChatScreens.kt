package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CommunityMessage
import com.example.data.CwpReferenceCatalog
import com.example.data.MemberDirectoryEntry
import com.example.data.PrivateMessage
import com.example.data.PrivateThread
import com.example.data.UiState
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.ErrorStateBox
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.SectionHeader
import com.example.ui.components.WoeSectionCard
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
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

private enum class ChatMode {
    COMMUNITY,
    PRIVATE,
}

@Composable
fun ChatSectionScreen(
    isWide: Boolean,
    currentUserId: String,
    currentUserName: String,
    memberDirectoryState: UiState<List<MemberDirectoryEntry>>,
    communityMessagesState: UiState<List<CommunityMessage>>,
    privateThreadsState: UiState<List<PrivateThread>>,
    selectedThreadId: String?,
    activePrivateMessagesState: UiState<List<PrivateMessage>>,
    onSendCommunityMessage: (String, String) -> Unit,
    onOpenPrivateChatWith: (MemberDirectoryEntry) -> Unit,
    onSelectThread: (String?) -> Unit,
    onSendPrivateMessage: (PrivateThread, String) -> Unit,
) {
    var mode by remember { mutableStateOf(ChatMode.COMMUNITY) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            badge = "SECTION 11 · COMMUNITY & PRIVATE CHAT",
            title = "Member Comms Hub",
            subtitle = "Coordinate Money Pools, Ventures, and Skills in open town-hall channels — or message members privately 1:1.",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ChatModeTab(
                title = "Community Chat",
                icon = Icons.Filled.Forum,
                selected = mode == ChatMode.COMMUNITY,
                onClick = { mode = ChatMode.COMMUNITY },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_mode_community"),
            )
            ChatModeTab(
                title = "Private 1:1 Chat",
                icon = Icons.Filled.Lock,
                selected = mode == ChatMode.PRIVATE,
                onClick = { mode = ChatMode.PRIVATE },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_mode_private"),
            )
        }

        when (mode) {
            ChatMode.COMMUNITY -> CommunityChatPane(
                currentUserId = currentUserId,
                currentUserName = currentUserName,
                messagesState = communityMessagesState,
                onSendMessage = onSendCommunityMessage,
            )

            ChatMode.PRIVATE -> PrivateChatPane(
                isWide = isWide,
                currentUserId = currentUserId,
                memberDirectoryState = memberDirectoryState,
                privateThreadsState = privateThreadsState,
                selectedThreadId = selectedThreadId,
                activePrivateMessagesState = activePrivateMessagesState,
                onOpenPrivateChatWith = onOpenPrivateChatWith,
                onSelectThread = onSelectThread,
                onSendPrivateMessage = onSendPrivateMessage,
            )
        }
    }
}

@Composable
private fun ChatModeTab(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) GoldAntique else NavyCard,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (selected) GoldBright else NavyBorder),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) NavyAbyss else GoldBright,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) NavyAbyss else WhitePure,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CommunityChatPane(
    currentUserId: String,
    currentUserName: String,
    messagesState: UiState<List<CommunityMessage>>,
    onSendMessage: (String, String) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var composeChannel by remember { mutableStateOf("General") }
    var draftBody by remember { mutableStateOf("") }
    val filterOptions = listOf("All") + CwpReferenceCatalog.chatChannels
    val listState = rememberLazyListState()

    val filteredMessages = remember(messagesState, selectedFilter) {
        val all = (messagesState as? UiState.Success)?.data.orEmpty()
        if (selectedFilter == "All") all else all.filter { it.channel == selectedFilter }
    }

    LaunchedEffect(filteredMessages.size) {
        if (filteredMessages.isNotEmpty()) {
            listState.animateScrollToItem(filteredMessages.lastIndex)
        }
    }

    WoeSectionCard(highlightGold = true) {
        Text("CHANNELS", style = MaterialTheme.typography.labelSmall, color = GoldBright)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            filterOptions.forEach { channel ->
                FilterChip(
                    selected = selectedFilter == channel,
                    onClick = {
                        selectedFilter = channel
                        if (channel != "All") composeChannel = channel
                    },
                    label = { Text(channel) },
                    modifier = Modifier.testTag("chat_channel_${channel.lowercase().replace(" ", "_")}"),
                )
            }
        }
    }

    WoeSectionCard {
        when (messagesState) {
            UiState.Loading -> LoadingStateBox("community chat")
            is UiState.Error -> ErrorStateBox(messagesState.message)
            is UiState.Success -> {
                if (filteredMessages.isEmpty()) {
                    EmptyStateBox(
                        title = "Start the conversation in #$composeChannel",
                        tip = "Share Money Pool accountability wins, venture ideas, or trade offers with the WoeCo community.",
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                    ) {
                        items(filteredMessages, key = { it.id }) { msg ->
                            ChatBubble(
                                senderLabel = "${msg.senderName} · #${msg.channel}",
                                body = msg.body,
                                timestamp = msg.createdAt,
                                isMine = msg.userId == currentUserId,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = "Posting as $currentUserName to #$composeChannel",
            style = MaterialTheme.typography.labelSmall,
            color = SlateMuted,
        )
        if (selectedFilter == "All") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CwpReferenceCatalog.chatChannels) { ch ->
                    FilterChip(
                        selected = composeChannel == ch,
                        onClick = { composeChannel = ch },
                        label = { Text("#$ch") },
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draftBody,
                onValueChange = { draftBody = it.take(500) },
                label = { Text("Message #$composeChannel") },
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("community_chat_input"),
                maxLines = 3,
            )
            Button(
                onClick = {
                    val trimmed = draftBody.trim()
                    if (trimmed.isNotEmpty()) {
                        onSendMessage(composeChannel, trimmed)
                        draftBody = ""
                    }
                },
                enabled = draftBody.trim().isNotEmpty(),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("send_community_message_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send community message")
            }
        }
    }
}

@Composable
private fun PrivateChatPane(
    isWide: Boolean,
    currentUserId: String,
    memberDirectoryState: UiState<List<MemberDirectoryEntry>>,
    privateThreadsState: UiState<List<PrivateThread>>,
    selectedThreadId: String?,
    activePrivateMessagesState: UiState<List<PrivateMessage>>,
    onOpenPrivateChatWith: (MemberDirectoryEntry) -> Unit,
    onSelectThread: (String?) -> Unit,
    onSendPrivateMessage: (PrivateThread, String) -> Unit,
) {
    val threads = (privateThreadsState as? UiState.Success)?.data.orEmpty()
    val selectedThread = threads.firstOrNull { it.id == selectedThreadId }

    Surface(
        color = EmeraldWin.copy(alpha = 0.1f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, EmeraldWin.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Filled.Lock, contentDescription = "Private encryption notice", tint = EmeraldWin, modifier = Modifier.size(18.dp))
            Text(
                text = "Private 1:1 conversations are locked strictly to you and your chosen member.",
                style = MaterialTheme.typography.bodyMedium,
                color = WhitePure,
            )
        }
    }

    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(0.42f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                MemberDirectoryAndThreadsCard(
                    currentUserId = currentUserId,
                    memberDirectoryState = memberDirectoryState,
                    privateThreadsState = privateThreadsState,
                    selectedThreadId = selectedThreadId,
                    onOpenPrivateChatWith = onOpenPrivateChatWith,
                    onSelectThread = onSelectThread,
                )
            }
            Column(
                modifier = Modifier.weight(0.58f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (selectedThread == null) {
                    EmptyStateBox(
                        title = "Select a member or conversation",
                        tip = "Tap any member in the directory to open a private 1:1 thread.",
                    )
                } else {
                    ActivePrivateConversationCard(
                        showBackButton = false,
                        currentUserId = currentUserId,
                        thread = selectedThread,
                        messagesState = activePrivateMessagesState,
                        onBack = { onSelectThread(null) },
                        onSendMessage = { body -> onSendPrivateMessage(selectedThread, body) },
                    )
                }
            }
        }
    } else {
        if (selectedThread == null) {
            MemberDirectoryAndThreadsCard(
                currentUserId = currentUserId,
                memberDirectoryState = memberDirectoryState,
                privateThreadsState = privateThreadsState,
                selectedThreadId = selectedThreadId,
                onOpenPrivateChatWith = onOpenPrivateChatWith,
                onSelectThread = onSelectThread,
            )
        } else {
            ActivePrivateConversationCard(
                showBackButton = true,
                currentUserId = currentUserId,
                thread = selectedThread,
                messagesState = activePrivateMessagesState,
                onBack = { onSelectThread(null) },
                onSendMessage = { body -> onSendPrivateMessage(selectedThread, body) },
            )
        }
    }
}

@Composable
private fun MemberDirectoryAndThreadsCard(
    currentUserId: String,
    memberDirectoryState: UiState<List<MemberDirectoryEntry>>,
    privateThreadsState: UiState<List<PrivateThread>>,
    selectedThreadId: String?,
    onOpenPrivateChatWith: (MemberDirectoryEntry) -> Unit,
    onSelectThread: (String?) -> Unit,
) {
    WoeSectionCard {
        Text("START A 1:1 CHAT · MEMBER DIRECTORY", style = MaterialTheme.typography.labelSmall, color = GoldBright)
        when (memberDirectoryState) {
            UiState.Loading -> LoadingStateBox("member directory")
            is UiState.Error -> ErrorStateBox(memberDirectoryState.message)
            is UiState.Success -> {
                if (memberDirectoryState.data.isEmpty()) {
                    Text(
                        text = "Other signed-in WoeCo members will appear here as soon as they join.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(memberDirectoryState.data, key = { it.id }) { member ->
                            Surface(
                                color = NavyAbyss,
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.dp, GoldAntique.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { onOpenPrivateChatWith(member) }
                                    .testTag("dm_member_${member.userId}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                    Column {
                                        Text(member.displayName, style = MaterialTheme.typography.labelMedium, color = WhitePure)
                                        Text("Tap to DM", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    WoeSectionCard {
        Text("YOUR PRIVATE THREADS", style = MaterialTheme.typography.labelSmall, color = GoldBright)
        when (privateThreadsState) {
            UiState.Loading -> LoadingStateBox("private threads")
            is UiState.Error -> ErrorStateBox(privateThreadsState.message)
            is UiState.Success -> {
                if (privateThreadsState.data.isEmpty()) {
                    EmptyStateBox(
                        title = "No private threads yet",
                        tip = "Pick a member from the directory above to open a private 1:1 conversation.",
                    )
                } else {
                    privateThreadsState.data.forEach { thread ->
                        val partnerName = partnerLabelFor(thread, currentUserId)
                        val selected = thread.id == selectedThreadId
                        Surface(
                            color = if (selected) NavyElevated else NavyAbyss,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, if (selected) GoldBright else NavyBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onSelectThread(thread.id) }
                                .testTag("private_thread_${thread.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(partnerName, style = MaterialTheme.typography.titleMedium, color = WhitePure)
                                    Text(
                                        text = thread.lastMessage.ifBlank { "Tap to view messages" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = EmeraldWin, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivePrivateConversationCard(
    showBackButton: Boolean,
    currentUserId: String,
    thread: PrivateThread,
    messagesState: UiState<List<PrivateMessage>>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
) {
    val partnerName = partnerLabelFor(thread, currentUserId)
    var draftBody by remember(thread.id) { mutableStateOf("") }
    val listState = rememberLazyListState()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    WoeSectionCard(highlightGold = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("private_chat_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to threads", tint = GoldBright)
                    }
                }
                Column {
                    Text(partnerName, style = MaterialTheme.typography.titleLarge, color = WhitePure)
                    Text("Private 1:1 Direct Message", style = MaterialTheme.typography.labelSmall, color = EmeraldWin)
                }
            }
            if (showBackButton) {
                TextButton(onClick = onBack) {
                    Text("Threads")
                }
            }
        }

        when (messagesState) {
            UiState.Loading -> LoadingStateBox("private messages")
            is UiState.Error -> ErrorStateBox(messagesState.message)
            is UiState.Success -> {
                if (messages.isEmpty()) {
                    EmptyStateBox(
                        title = "Say hello to $partnerName",
                        tip = "Messages sent here are strictly private between you and $partnerName.",
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            ChatBubble(
                                senderLabel = msg.senderName,
                                body = msg.body,
                                timestamp = msg.createdAt,
                                isMine = msg.senderId == currentUserId,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draftBody,
                onValueChange = { draftBody = it.take(500) },
                label = { Text("Message $partnerName") },
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("private_chat_input"),
                maxLines = 3,
            )
            Button(
                onClick = {
                    val trimmed = draftBody.trim()
                    if (trimmed.isNotEmpty()) {
                        onSendMessage(trimmed)
                        draftBody = ""
                    }
                },
                enabled = draftBody.trim().isNotEmpty(),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("send_private_message_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send private message")
            }
        }
    }
}

@Composable
private fun ChatBubble(
    senderLabel: String,
    body: String,
    timestamp: Timestamp?,
    isMine: Boolean,
) {
    val timeText = remember(timestamp) {
        timestamp?.toDate()?.let { date ->
            SimpleDateFormat("MMM d, h:mm a", Locale.US).format(date)
        } ?: "Sending..."
    }
    val bubbleShape = RoundedCornerShape(
        topStart = 22.dp,
        topEnd = 22.dp,
        bottomStart = if (isMine) 22.dp else 6.dp,
        bottomEnd = if (isMine) 6.dp else 22.dp,
    )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Surface(
            color = if (isMine) GoldAntique.copy(alpha = 0.22f) else NavyAbyss,
            shape = bubbleShape,
            border = BorderStroke(1.dp, if (isMine) GoldAntique.copy(alpha = 0.7f) else NavyBorder),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "$senderLabel · $timeText",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMine) GoldBright else SlateMuted,
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WhitePure,
                )
            }
        }
    }
}

private fun partnerLabelFor(thread: PrivateThread, currentUserId: String): String {
    val otherIndex = thread.participantUids.indexOfFirst { it != currentUserId }
    return if (otherIndex >= 0 && otherIndex < thread.participantLabels.size) {
        thread.participantLabels[otherIndex]
    } else {
        thread.participantLabels.firstOrNull() ?: "WoeCo Member"
    }
}
