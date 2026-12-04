package com.example.soulspaceapp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.soulspaceapp.viewmodel.UserViewModel

private data class MoodOption(
    val label: String,
    val emoji: String,
    val reminder: String,
    val reasons: List<String>
)

private data class RecentMoodDay(
    val day: String,
    val emoji: String
)

@Composable
fun MoodScreen(
    navController: NavHostController,
    viewModel: UserViewModel
) {
    val savedMood by viewModel.mood.collectAsState()

    val moodOptions = remember {
        listOf(
            MoodOption(
                label = "Happy",
                emoji = "😊",
                reminder = "Enjoy this moment. You deserve every little bit of happiness.",
                reasons = listOf(
                    "Something good happened today.",
                    "I spent time with people I care about.",
                    "I accomplished a small win.",
                    "It's just how I feel."
                )
            ),
            MoodOption(
                label = "Calm",
                emoji = "🌿",
                reminder = "Stay anchored in this quiet peace. You are right where you need to be.",
                reasons = listOf(
                    "My day feels peaceful and unhurried.",
                    "I took time to rest or breathe.",
                    "Things are finally settling down.",
                    "It's just how I feel."
                )
            ),
            MoodOption(
                label = "Anxious",
                emoji = "⛈️",
                reminder = "You do not have to solve everything at once. Take one slow breath at a time.",
                reasons = listOf(
                    "I'm worried about upcoming tasks or school/work.",
                    "I've been overthinking something.",
                    "Something unexpected caught me off guard.",
                    "I'm not really sure."
                )
            ),
            MoodOption(
                label = "Sad",
                emoji = "💧",
                reminder = "It is okay to feel heavy today. Be gentle with yourself and let it pass at its own pace.",
                reasons = listOf(
                    "Something disappointing happened today.",
                    "I miss someone or something.",
                    "I've been carrying a lot quietly.",
                    "It's just how I feel."
                )
            ),
            MoodOption(
                label = "Tired",
                emoji = "🌙",
                reminder = "Rest is not a reward; it is care for your mind and body. Give yourself permission to slow down.",
                reasons = listOf(
                    "I didn't get enough sleep or rest.",
                    "Mental or emotional stress drained me.",
                    "I've had a long, busy day.",
                    "It's just how I feel."
                )
            ),
            MoodOption(
                label = "Angry",
                emoji = "🔥",
                reminder = "Your frustration is a signal, not a flaw. Pause before reacting and protect your peace.",
                reasons = listOf(
                    "Someone crossed a boundary or let me down.",
                    "Things aren't going the way I planned.",
                    "I feel unheard or frustrated.",
                    "I'm not really sure."
                )
            ),
            MoodOption(
                label = "Loved",
                emoji = "🥰",
                reminder = "Hold onto that warmth. You are worthy of kindness, care, and belonging.",
                reasons = listOf(
                    "Someone showed me kindness or support.",
                    "I felt appreciated today.",
                    "I'm feeling grateful for my circle.",
                    "It's just how I feel."
                )
            ),
            MoodOption(
                label = "Confused",
                emoji = "😕",
                reminder = "Clarity comes with patience. You do not need all the answers right this second.",
                reasons = listOf(
                    "I'm torn between two choices.",
                    "I don't have clear information yet.",
                    "My thoughts feel mixed up today.",
                    "I'm not really sure."
                )
            ),
            MoodOption(
                label = "Lonely",
                emoji = "🥺",
                reminder = "Even when things feel quiet or distant, you are still cared for and never truly alone.",
                reasons = listOf(
                    "I feel disconnected from others today.",
                    "I'm spending too much time isolated.",
                    "No one seems to understand right now.",
                    "It's just how I feel."
                )
            )
        )
    }

    val recentMoods = remember {
        listOf(
            RecentMoodDay("Mon", "😊"),
            RecentMoodDay("Tue", "🌿"),
            RecentMoodDay("Wed", "💧"),
            RecentMoodDay("Thu", "🥰"),
            RecentMoodDay("Fri", "🌙")
        )
    }

    var selectedMoodName by remember(savedMood) {
        mutableStateOf(savedMood.ifBlank { "Happy" })
    }
    var selectedReason by remember { mutableStateOf<String?>(null) }
    var extraNote by remember { mutableStateOf("") }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val activeMood = moodOptions.find { it.label.equals(selectedMoodName, ignoreCase = true) }
        ?: moodOptions.first()

    val pageTopBg = Color(0xFFF9F3FC)
    val pageBottomBg = Color(0xFFFFEEF5)
    val cardBg = Color(0xFFFFFBFD)
    val selectedCardBg = Color(0xFFE7F3FE)
    val selectedBorderColor = Color(0xFF7EC4F6)
    val reminderBg = Color(0xFFEAF4FE)
    val saveGreen = Color(0xFF139A43)
    val textDark = Color(0xFF2D2532)
    val textMuted = Color(0xFF6E6575)
    val borderLight = Color(0xFFE8E2EC)
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            BAR(navController = navController)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(pageTopBg, pageBottomBg)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = innerPadding.calculateTopPadding() + 16.dp,
                        bottom = innerPadding.calculateBottomPadding() + 20.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Screen Title: My Mood
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "My Mood",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = textDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Check in with how you're feeling right now",
                        fontSize = 13.sp,
                        color = textMuted,
                        textAlign = TextAlign.Center
                    )
                }

                // Top Mood Selection Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderLight),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Choose your mood",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Select the feeling that best describes you today.",
                            fontSize = 13.sp,
                            color = textMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        moodOptions.chunked(3).forEachIndexed { rowIndex, rowItems ->
                            if (rowIndex > 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { option ->
                                    val isSelected = option.label.equals(activeMood.label, ignoreCase = true)
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(78.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                selectedMoodName = option.label
                                                selectedReason = null
                                                statusBanner = null
                                                viewModel.selectMood(option.label)
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) selectedCardBg else Color.White,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) selectedBorderColor else borderLight
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 6.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = option.emoji,
                                                fontSize = 20.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = option.label,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = textDark,
                                                maxLines = 1
                                            )
                                            if (isSelected) {
                                                Text(
                                                    text = "Selected ✓",
                                                    fontSize = 10.sp,
                                                    color = textMuted,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Follow-Up Reflection & Save Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderLight),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "You selected ${activeMood.emoji} ${activeMood.label}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Would you like to tell us more about it?",
                            fontSize = 13.sp,
                            color = textMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "What's making you feel this way?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        activeMood.reasons.forEach { reason ->
                            val isChosen = selectedReason == reason
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedReason = reason }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isChosen,
                                    onClick = { selectedReason = reason },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = saveGreen,
                                        unselectedColor = Color(0xFF9C94A3)
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = reason,
                                    fontSize = 14.sp,
                                    color = textDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = borderLight, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Want to share more? (Optional)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = extraNote,
                            onValueChange = { extraNote = it },
                            placeholder = {
                                Text(
                                    text = "Write something about your mood...",
                                    fontSize = 13.sp,
                                    color = Color(0xFF9C94A3)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = selectedBorderColor,
                                unfocusedBorderColor = borderLight,
                                focusedTextColor = textDark,
                                unfocusedTextColor = textDark
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Reminder Banner
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = reminderBg
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "A little reminder for you ♡",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = activeMood.reminder,
                                    fontSize = 13.sp,
                                    color = textDark.copy(alpha = 0.85f),
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                viewModel.selectMood(activeMood.label)
                                val reasonSummary = selectedReason?.let { " • $it" } ?: ""
                                statusBanner = "Saved ${activeMood.label}$reasonSummary ♡"
                                extraNote = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = saveGreen,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = "Save My Mood ♡",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (statusBanner != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = statusBanner ?: "",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = saveGreen
                            )
                        }
                    }
                }

                // Recent Moods Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderLight),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your Recent Moods 🌸",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textDark
                            )
                            Text(
                                text = "View all →",
                                fontSize = 12.sp,
                                color = textMuted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { navController.navigate("history") }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "A little look at your recent check-ins.",
                            fontSize = 12.sp,
                            color = textMuted
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            recentMoods.forEach { item ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF4ECFA)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.emoji,
                                            fontSize = 17.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.day,
                                        fontSize = 11.sp,
                                        color = textMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Illustrative entries – your app should show actual saved moods.",
                            fontSize = 11.sp,
                            fontStyle = FontStyle.Italic,
                            color = Color(0xFF9C94A3)
                        )
                    }
                }

                // Bottom-Right Go Back Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color(0xFFD5CCE0)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.8f),
                            contentColor = textDark
                        )
                    ) {
                        Text(
                            text = "Go Back",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}