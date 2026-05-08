package com.jeff.eduguide.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jeff.eduguide.ai.ChatViewModel
import com.jeff.eduguide.ai.ChatMessage
import com.jeff.eduguide.navigation.Screen
import com.jeff.eduguide.ui.theme.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.navigation.NavController
import com.halilibo.richtext.ui.material3.RichText
import com.halilibo.richtext.markdown.Markdown
import com.halilibo.richtext.ui.RichTextScope


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    navController: NavController,
    programmeName: String? = null,
    institutionName: String? = null,
    clusterGroup: String? = null,
    minimumRequirements: String? = null,
    viewModel: ChatViewModel = hiltViewModel()
) {
    var inputText by remember { mutableStateOf("") }
    val messages = viewModel.messages
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val listState = rememberLazyListState()

    // Auto-scroll to bottom when new message arrives
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    // Display errors if they occur
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(
                message = it,
                duration = SnackbarDuration.Long
            )
            viewModel.clearError()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = Color(0xFFF5F0E8),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ChatTopBar(
                onReset = { viewModel.clearConversation() }
            )
        },
        bottomBar = {
            ChatInputBar(
                inputText = inputText,
                onInputChange = { inputText = it },
                onSend = {
                    viewModel.sendMessage(inputText)
                    inputText = ""
                },
                isLoading = isLoading,
                modifier = Modifier
            )
        },
        contentWindowInsets = WindowInsets(0)
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (messages.isEmpty() && !isLoading) {
                ChatEmptyState(
                    onSuggestionClick = { 
                        inputText = it
                    },
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        ChatBubble(message = message)
                    }

                    // Show live typewriter bubble while streaming
                    if (viewModel.isStreaming) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.widthIn(max = 300.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "UniGuide AI",
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF2D6A4F),
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                                        color = Color(0xFFFFFFFF),
                                        shadowElevation = 2.dp,
                                        border = BorderStroke(width = 1.dp, color = Color(0xFFE0D9CC))
                                    ) {
                                        RichText(
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Markdown(viewModel.streamingText + "▌")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Show loading dots while waiting for API response
                    if (viewModel.isLoading) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(
                                    text = "AI is thinking...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF7A7A7A),
                                    modifier = Modifier.align(Alignment.CenterStart)
                                )
                            }
                        }
                    }
                }

            }
        }
    }
}

@Composable
fun ChatTopBar(
    onReset: () -> Unit
) {
    // DeepGreen header — matches HomeScreen, ExploreScreen style
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF1A3C2E), // DeepGreen
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .statusBarsPadding() // Respects the clock/battery status bar at top
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Title + live indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "AI Guide",
                    fontFamily = DmSerifDisplay,
                    fontSize = 22.sp,
                    color = Color.White
                )
                // Pulsing live dot
                PulsingDot()
            }

            // Reset button
            IconButton(
                onClick = onReset,
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = Color.White.copy(alpha = 0.15f),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "New conversation",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Message usage counter removed as it is not part of the new simplified integration
    }
}

@Composable
fun PulsingDot() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )
    Box(
        modifier = Modifier
            .size(8.dp)
            .background(
                color = Color(0xFF4CAF50).copy(alpha = alpha),
                shape = CircleShape
            )
    )
}

@Composable
fun ChatInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFFF5F0E8),
        shadowElevation = 8.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "Type your response…",
                        fontFamily = PlusJakartaSans,
                        fontSize = 14.sp,
                        color = Color(0xFF7A7A7A)
                    )
                },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF1A3C2E),
                    unfocusedBorderColor = Color(0xFFE0D9CC),
                    focusedContainerColor = Color(0xFFFFFFFF),
                    unfocusedContainerColor = Color(0xFFFFFFFF),
                    cursorColor = Color(0xFF1A3C2E)
                ),
                textStyle = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontSize = 15.sp,
                    color = Color(0xFF0D0D0D)
                ),
                maxLines = 4,
                singleLine = false,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default
                )
            )

            val canSend = inputText.isNotBlank() && !isLoading
            val buttonColor by animateColorAsState(
                targetValue = if (canSend) Color(0xFF1A3C2E) else Color(0xFFB7DFC9),
                label = "send_btn_color"
            )

            IconButton(
                onClick = { if (canSend) onSend() },
                modifier = Modifier
                    .size(50.dp)
                    .background(color = buttonColor, shape = CircleShape),
                enabled = canSend
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isAi = message.role == "assistant"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End
    ) {
        if (isAi) {
            Column(
                modifier = Modifier.widthIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "UniGuide AI",
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2D6A4F),
                    modifier = Modifier.padding(start = 4.dp)
                )

                Surface(
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                    color = Color(0xFFFFFFFF),
                    shadowElevation = 2.dp,
                    border = BorderStroke(width = 1.dp, color = Color(0xFFE0D9CC))
                ) {
                    Row {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(Color(0xFF1A3C2E))
                        )
                        RichText(
                            modifier = Modifier.padding(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
                        ) {
                            Markdown(message.content)
                        }

                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.widthIn(max = 280.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "You",
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF7A7A7A),
                    modifier = Modifier.padding(end = 4.dp)
                )

                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                    color = Color(0xFF1A3C2E)
                ) {
                    Text(
                        text = message.content,
                        fontFamily = PlusJakartaSans,
                        fontSize = 15.sp,
                        color = Color.White,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TypingIndicatorBubble() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = Color(0xFFFFFFFF),
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, Color(0xFFE0D9CC))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val offsetY by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = -6f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(400, delayMillis = index * 120, easing = EaseInOut),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_$index"
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .offset(y = offsetY.dp)
                            .background(color = Color(0xFF2D6A4F), shape = CircleShape)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatEmptyState(
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(80.dp).background(color = Color(0xFFB7DFC9), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Outlined.Psychology, contentDescription = null, tint = Color(0xFF1A3C2E), modifier = Modifier.size(40.dp))
        }

        Text(text = "Ask me anything", fontFamily = DmSerifDisplay, fontSize = 22.sp, color = Color(0xFF1A3C2E))

        Text(
            text = "I can help you find the right course, understand cut-off trends, compute your cluster weight, or compare universities.",
            fontFamily = PlusJakartaSans,
            fontSize = 14.sp,
            color = Color(0xFF7A7A7A),
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        val suggestions = listOf("What course suits a B+ grade?", "Compare UoN vs JKUAT", "What is cluster weight?", "Best engineering courses")

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            suggestions.forEach { suggestion ->
                SuggestionChip(
                    onClick = { onSuggestionClick(suggestion) },
                    label = { Text(text = suggestion, fontFamily = PlusJakartaSans, fontSize = 12.sp) },
                    colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFFFFFFFF), labelColor = Color(0xFF1A3C2E)),
                    border = BorderStroke(1.dp, Color(0xFFE0D9CC))
                )
            }
        }
    }
}

