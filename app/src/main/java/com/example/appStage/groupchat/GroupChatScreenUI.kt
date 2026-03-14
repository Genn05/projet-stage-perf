package com.example.appStage.groupchat




import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupChatScreenUI(
    groupName: String,
    messages: List<GroupMessage>,
    currentUserId: String,
    inputText: String,
    listState: LazyListState,
    onBackClick: () -> Unit,
    onInfoClick: () -> Unit,
    onInputChange: (String) -> Unit,
    onSendMessage: () -> Unit
) {
    val dark = Color(0xFF1E1E1E)
    val darkGray = Color(0xFF2C2C2C)
    val accent = Color.Cyan

    Surface(modifier = Modifier.fillMaxSize(), color = dark) {
        Column(modifier = Modifier.fillMaxSize()) {

            /* ----------- TOP BAR ----------- */
            TopAppBar(
                title = { Text(groupName, color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = accent)
                    }
                },
                actions = {
                    IconButton(onClick = onInfoClick) {
                        Icon(Icons.Default.Info, null, tint = accent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = darkGray)
            )

            /* ----------- MESSAGE LIST ----------- */
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(messages) { msg ->
                    MessageBubble(
                        message = msg,
                        isMe = msg.senderId == currentUserId
                    )
                }
            }

            /* ----------- INPUT AREA ----------- */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(darkGray)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Message...", color = Color.Gray) },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = accent,
                        focusedContainerColor = dark,
                        unfocusedContainerColor = dark
                    ),
                    shape = RoundedCornerShape(24.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    modifier = Modifier
                        .size(48.dp)
                        .background(accent, CircleShape),
                    onClick = onSendMessage
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.Black)
                }
            }
        }
    }
}

@Composable
fun MessageBubble(message: GroupMessage, isMe: Boolean) {
    val bg = if (isMe) Color.Cyan else Color(0xFF2C2C2C)
    val textColor = if (isMe) Color.Black else Color.White
    val align = if (isMe) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        if (!isMe) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!message.senderAvatarUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = message.senderAvatarUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.Gray, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(message.senderName, fontSize = 12.sp, color = Color.Cyan)
            }
            Spacer(modifier = Modifier.height(2.dp))
        }

        Surface(
            color = bg,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(message.text, color = textColor)
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                    fontSize = 10.sp,
                    color = textColor.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}