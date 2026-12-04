package com.example.soulspaceapp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.soulspaceapp.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth

private data class ComfortChoiceItem(
    val emoji: String,
    val title: String,
    val promptText: String
)

private data class ComfortCategory(
    val id: String,
    val label: String,
    val emoji: String,
    val reminder: String,
    val rounds: List<List<ComfortChoiceItem>>
)

@Composable
fun DashboardScreen(
    navController: NavHostController,
    viewModel: UserViewModel
) {
    val currentUsername by viewModel.currentUsername.collectAsState()
    val usrList by viewModel.usrList.collectAsState()
    val showQuoteDialog by viewModel.showQuoteDialog.collectAsState()
    val currentQuote by viewModel.currentQuote.collectAsState()
    val statusMessage by viewModel.message.collectAsState()

    val cleanIdentifier = currentUsername.trim()
    val currentUser = if (cleanIdentifier.isNotBlank()) {
        usrList.find { record ->
            record.username.equals(cleanIdentifier, ignoreCase = true) ||
                    record.profile.gender.equals(cleanIdentifier, ignoreCase = true)
        }
    } else {
        null
    }
    val displayName = currentUser?.profile?.firstName?.takeIf { it.isNotBlank() }
        ?: currentUser?.username?.takeIf { it.isNotBlank() }
        ?: cleanIdentifier.substringBefore("@").takeIf { it.isNotBlank() }
        ?: "Friend"

    val deepPurplishDark = Color(0xFF3D314A)
    val textDark = Color(0xFF2D2432)
    val mutedText = Color(0xFF75687A)
    val accentRose = Color(0xFFD67294)
    val softCardTint = Color(0xFFF6ECF8)
    val scrollState = rememberScrollState()

    val categories = remember {
        listOf(
            ComfortCategory(
                id = "comfort",
                label = "Comfort",
                emoji = "🫂",
                reminder = "You deserve the same kindness you give to others.",
                rounds = listOf(
                    listOf(
                        ComfortChoiceItem("🧸", "Cozy Hug", "What is one comforting thing you need to hear right now?"),
                        ComfortChoiceItem("🍵", "Warm Tea", "Pause and notice a small comfort around you today."),
                        ComfortChoiceItem("🤍", "Soft Grace", "Where in your body are you holding tension right now?"),
                        ComfortChoiceItem("🌙", "Slow Rest", "What can wait until tomorrow so you can breathe?")
                    ),
                    listOf(
                        ComfortChoiceItem("🌸", "Gentle Care", "How would you comfort a close friend feeling this way?"),
                        ComfortChoiceItem("🛋️", "Safe Space", "What helps you feel safe and grounded on heavy days?"),
                        ComfortChoiceItem("🌷", "Kind Note", "Write one gentle reminder to keep in mind today."),
                        ComfortChoiceItem("🕊️", "Ease Load", "What worry are you ready to set down for a moment?")
                    )
                )
            ),
            ComfortCategory(
                id = "peace",
                label = "Peace",
                emoji = "🌿",
                reminder = "Quietness inside is still possible even on loud days.",
                rounds = listOf(
                    listOf(
                        ComfortChoiceItem("🌬️", "Calm Breath", "Take 3 slow breaths and write how your mind feels after."),
                        ComfortChoiceItem("🍃", "Quiet Mind", "What helps bring quiet back into a busy day?"),
                        ComfortChoiceItem("🏞️", "Stillness", "Picture a peaceful place—what does it feel like?"),
                        ComfortChoiceItem("⚖️", "Inner Calm", "What is one small boundary that protects your peace?")
                    ),
                    listOf(
                        ComfortChoiceItem("💧", "Clear Air", "What thought is crowding your headspace the most?"),
                        ComfortChoiceItem("🌅", "Soft Dawn", "What simple moment today gave you a quiet pause?"),
                        ComfortChoiceItem("🕯️", "Unwind", "How can you make the rest of today feel lighter?"),
                        ComfortChoiceItem("🪷", "Centered", "What anchors you when everything feels rushed?")
                    )
                )
            ),
            ComfortCategory(
                id = "happiness",
                label = "Happiness",
                emoji = "🩷",
                reminder = "Small moments of warmth still count, even quiet ones.",
                rounds = listOf(
                    listOf(
                        ComfortChoiceItem("✨", "Tiny Win", "What is one tiny good thing that happened today?"),
                        ComfortChoiceItem("🎵", "Happy Tune", "Which song or sound always lifts your spirits?"),
                        ComfortChoiceItem("💌", "Sweet Note", "Who are you grateful for today, and why?"),
                        ComfortChoiceItem("🍓", "Little Joy", "What simple treat or activity makes you smile?")
                    ),
                    listOf(
                        ComfortChoiceItem("☀️", "Warmth", "What made you smile even a little bit recently?"),
                        ComfortChoiceItem("📸", "Good Memory", "What happy memory feels good to revisit today?"),
                        ComfortChoiceItem("🎉", "Proud Step", "What are you proud of pushing through lately?"),
                        ComfortChoiceItem("🌈", "Bright Spark", "What is one small thing you look forward to next?")
                    )
                )
            ),
            ComfortCategory(
                id = "expression",
                label = "Expression",
                emoji = "💭",
                reminder = "Your thoughts do not have to be polished to be valid.",
                rounds = listOf(
                    listOf(
                        ComfortChoiceItem("🗣️", "Speak Out", "What is one thing you wish you could tell someone right now?"),
                        ComfortChoiceItem("🌦️", "Sky Mood", "If your feelings today were weather, what would it be?"),
                        ComfortChoiceItem("📝", "True Line", "Finish this sentence: Right now, I really feel..."),
                        ComfortChoiceItem("🎯", "Heart Focus", "What is taking up most of your thoughts today?")
                    ),
                    listOf(
                        ComfortChoiceItem("🧭", "Need More", "What do you need more of for the rest of today?"),
                        ComfortChoiceItem("🛑", "Need Less", "What do you need less of right now?"),
                        ComfortChoiceItem("💫", "Inner Voice", "What has your inner voice been repeating lately?"),
                        ComfortChoiceItem("🌱", "Honest Talk", "What is the most honest thing on your mind?")
                    )
                )
            )
        )
    }

    var activeCategory by remember { mutableStateOf<ComfortCategory?>(null) }
    var roundIndex by remember { mutableStateOf(0) }
    var pickedChoiceTitle by remember { mutableStateOf<String?>(null) }
    var activeQuestion by remember {
        mutableStateOf("What is one thing you wish you could tell someone right now?")
    }
    var reflectionText by remember { mutableStateOf("") }
    var savedBannerText by remember { mutableStateOf<String?>(null) }

    val morphedChoices: List<ComfortChoiceItem>? = activeCategory?.let { category ->
        category.rounds[roundIndex % category.rounds.size]
    }

    if (showQuoteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissQuoteDialog() },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = {
                Text(
                    text = "Daily SoulSpace Reflection",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = deepPurplishDark
                )
            },
            text = {
                Text(
                    text = currentQuote,
                    fontSize = 15.sp,
                    fontStyle = FontStyle.Italic,
                    color = textDark.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissQuoteDialog() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentRose,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Thank you",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        )
    }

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
                        colors = listOf(
                            Color(0xFFFFF8FB),
                            Color(0xFFF9EFFC),
                            Color(0xFFF4ECF8)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(scrollState)
                    .padding(
                        top = 16.dp,
                        start = 20.dp,
                        end = 20.dp,
                        bottom = innerPadding.calculateBottomPadding() + 24.dp
                    ),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome back, $displayName ♡",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "A little space just for you.",
                            fontSize = 14.sp,
                            color = mutedText
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = {
                            FirebaseAuth.getInstance().signOut()
                            viewModel.logout()
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFC70039)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ExitToApp,
                            contentDescription = "Log Out",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Log Out", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = softCardTint),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "DAILY INSPIRATION ✨",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = accentRose
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You are stronger than you think, and it's okay to have difficult days.",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = textDark,
                            lineHeight = 22.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Choose Your Comfort ☁️",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )

                    if (activeCategory != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    roundIndex += 1
                                    pickedChoiceTitle = null
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "New Choices",
                                    tint = accentRose,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "New Choices",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accentRose
                                )
                            }

                            TextButton(
                                onClick = {
                                    activeCategory = null
                                    pickedChoiceTitle = null
                                    roundIndex = 0
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "Reset",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = mutedText
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Strictly 4 boxes: when picked, those 4 boxes change to new emojis and options
                if (morphedChoices == null) {
                    val rows = categories.chunked(2)
                    rows.forEachIndexed { rowIndex, rowCategories ->
                        if (rowIndex > 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowCategories.forEach { category ->
                                Card(
                                    onClick = {
                                        activeCategory = category
                                        roundIndex = 0
                                        pickedChoiceTitle = null
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(92.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = softCardTint),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = category.emoji,
                                            fontSize = 22.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = category.label,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = textDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val choiceRows = morphedChoices.chunked(2)
                    choiceRows.forEachIndexed { rowIndex, rowItems ->
                        if (rowIndex > 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { choice ->
                                val isPicked = pickedChoiceTitle == choice.title
                                Card(
                                    onClick = {
                                        pickedChoiceTitle = choice.title
                                        activeQuestion = choice.promptText
                                        savedBannerText = null
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(92.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isPicked) Color(0xFFEDE0F3) else softCardTint
                                    ),
                                    border = if (isPicked) {
                                        BorderStroke(1.5.dp, accentRose)
                                    } else {
                                        null
                                    },
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = choice.emoji,
                                            fontSize = 22.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = choice.title,
                                            fontSize = 14.sp,
                                            fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                                            color = textDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = softCardTint),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "🌷 Gentle Reminder",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeCategory?.reminder
                                ?: "You deserve the same kindness you give to others.",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = textDark,
                            lineHeight = 21.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "A little reminder just for you.",
                            fontSize = 12.sp,
                            color = mutedText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = softCardTint),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "💭 Question of the Day",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeQuestion,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = textDark,
                            lineHeight = 21.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = reflectionText,
                            onValueChange = {
                                reflectionText = it
                                savedBannerText = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Write your answer here...",
                                    fontSize = 13.sp,
                                    color = mutedText.copy(alpha = 0.7f)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = accentRose,
                                unfocusedBorderColor = Color(0xFFE5DCE9),
                                focusedTextColor = textDark,
                                unfocusedTextColor = textDark
                            ),
                            minLines = 2,
                            maxLines = 4
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (reflectionText.isNotBlank()) {
                                    viewModel.onRantChange(reflectionText.trim())
                                    viewModel.saveRant()
                                    savedBannerText = "Reflection saved to your journal ♡"
                                } else {
                                    savedBannerText = "Write a thought before saving."
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentRose,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = "Save My Reflection",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val feedbackText = savedBannerText ?: statusMessage.takeIf { it.isNotBlank() }
                        if (feedbackText != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = feedbackText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = deepPurplishDark
                            )
                        }
                    }
                }
            }
        }
    }
}