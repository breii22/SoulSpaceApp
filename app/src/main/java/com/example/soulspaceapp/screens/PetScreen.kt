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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.soulspaceapp.viewmodel.UserViewModel

private data class JokeItem(
    val setup: String,
    val answer: String
)

@Composable
fun PetScreen(
    navController: NavHostController,
    viewModel: UserViewModel
) {
    val savedCatName by viewModel.catName.collectAsState()
    val savedDogName by viewModel.dogName.collectAsState()
    val petMessage by viewModel.petMessage.collectAsState()
    val savedRant by viewModel.rant.collectAsState()

    var selectedPetType by remember { mutableStateOf<String?>(null) }
    var isRenaming by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }

    var talkInput by remember { mutableStateOf("") }
    var talkCount by remember { mutableIntStateOf(0) }
    var interactionBonus by remember { mutableIntStateOf(0) }
    var customPetReply by remember { mutableStateOf<String?>(null) }
    var activeJoke by remember { mutableStateOf<JokeItem?>(null) }
    var jokeAnswerRevealed by remember { mutableStateOf(false) }
    var awaitingLaughFeedback by remember { mutableStateOf(false) }

    val activeSavedName = when (selectedPetType) {
        "Cat" -> savedCatName
        "Dog" -> savedDogName
        else -> ""
    }
    val hasNamedPet = activeSavedName.isNotBlank() && !isRenaming

    val rantBonus = if (savedRant.isNotBlank()) 15 else 0
    val bondProgress = (10 + (talkCount * 15) + rantBonus + interactionBonus).coerceIn(10, 100)

    val bgTop = Color(0xFFFDF4F7)
    val bgBottom = Color(0xFFF5ECFA)
    val cardWhite = Color(0xFFFFFFFF)
    val lavenderBtn = Color(0xFFCBB6DC)
    val roseBtn = Color(0xFFD57A98)
    val darkPlumBtn = Color(0xFF473742)
    val inputSurface = Color(0xFFFDF7F8)
    val textDark = Color(0xFF3E313A)
    val textMuted = Color(0xFF7D7079)
    val scrollState = rememberScrollState()

    val petEmoji = if (selectedPetType == "Dog") "🐶" else "🐱"
    val displayName = activeSavedName.ifBlank { selectedPetType ?: "Pet" }

    val petJokes = remember(displayName) {
        listOf(
            JokeItem(
                setup = "$displayName chimes in: Cashier says 'Enjoy your meal!' and I immediately reply...",
                answer = "'You too!' ...Time to pack my bags and move to another country."
            ),
            JokeItem(
                setup = "$displayName chimes in: I closed 37 browser tabs because I was finally done working...",
                answer = "...and then immediately forgot why I closed them in the first place."
            ),
            JokeItem(
                setup = "$displayName chimes in: Why did I open the fridge three times in five minutes?",
                answer = "Hoping snacks would magically respawn while my back was turned."
            ),
            JokeItem(
                setup = "$displayName chimes in: My brain at 11:30 PM when I'm trying to sleep...",
                answer = "'Hey, remember that slightly awkward thing you said back in 2018?'"
            ),
            JokeItem(
                setup = "$displayName chimes in: 'I'll go to bed early tonight,' I said confidently...",
                answer = "...four hours and two random side quests ago."
            ),
            JokeItem(
                setup = "$displayName chimes in: What happens when you type 'Are you awake?' at 2:00 AM?",
                answer = "Your phone asks if you're sure you want to send that to yourself."
            ),
            JokeItem(
                setup = "$displayName chimes in: Why did the Wi-Fi stop working right before the important moment?",
                answer = "Because it wanted to test my patience level first."
            ),
            JokeItem(
                setup = "$displayName chimes in: What's my favorite workout routine?",
                answer = "Jumping to conclusions and carrying emotional baggage."
            )
        )
    }

    val comfortReplies = remember(selectedPetType, displayName) {
        if (selectedPetType == "Dog") {
            listOf(
                "$displayName rests its head on your lap: I'm listening, take your time.",
                "$displayName wags tail softly: You don't have to carry all of that alone.",
                "$displayName gives a warm nudge: I'm proud of you for letting it out."
            )
        } else {
            listOf(
                "$displayName curls up beside you and purrs: You're safe here with me.",
                "$displayName leans softly against your hand: Let it all out, I'm right here.",
                "$displayName purrs gently: Take a deep breath—you're doing the best you can."
            )
        }
    }

    val laughYesReplies = remember(selectedPetType, displayName) {
        if (selectedPetType == "Dog") {
            listOf(
                "$displayName wags tail fast: Yay! Hearing you laugh makes my whole day!",
                "$displayName jumps happily: Best comedy duo ever!"
            )
        } else {
            listOf(
                "$displayName purrs louder: I love seeing you smile.",
                "$displayName blinks happily: Glad I could brighten your mood a little."
            )
        }
    }

    val laughNoReplies = remember(selectedPetType, displayName) {
        if (selectedPetType == "Dog") {
            listOf(
                "$displayName droops ears playfully: Tough crowd! Want another joke or a cozy hug?",
                "$displayName tilts head: Okay, I'll retire from stand-up—I'm just here if you want to talk."
            )
        } else {
            listOf(
                "$displayName swishes tail gently: Fair enough! I'll keep my day job as your listener.",
                "$displayName curls closer: No worries at all—tap Comfort Me if you'd rather just chill."
            )
        }
    }

    fun startNewJoke() {
        val candidates = if (petJokes.size > 1) {
            petJokes.filter { it != activeJoke }
        } else {
            petJokes
        }
        customPetReply = null
        activeJoke = candidates.random()
        jokeAnswerRevealed = false
        awaitingLaughFeedback = false
        interactionBonus = (interactionBonus + 5).coerceAtMost(20)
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
                        colors = listOf(bgTop, bgBottom)
                    )
                )
                .padding(
                    top = innerPadding.calculateTopPadding() + 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when {
                    selectedPetType == null -> {
                        Text(
                            text = "Choose Your Pet",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Pick what kind of pet you want first",
                            fontSize = 13.sp,
                            color = textMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            listOf("Cat" to "🐱", "Dog" to "🐶").forEach { (type, emoji) ->
                                val savedForThisPet = if (type == "Cat") savedCatName else savedDogName
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(155.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .clickable {
                                            selectedPetType = type
                                            isRenaming = false
                                            nameInput = savedForThisPet
                                            nameError = null
                                            customPetReply = null
                                            activeJoke = null
                                            jokeAnswerRevealed = false
                                            awaitingLaughFeedback = false
                                        },
                                    shape = RoundedCornerShape(22.dp),
                                    color = cardWhite,
                                    border = BorderStroke(1.5.dp, Color(0xFFEDE2E8)),
                                    shadowElevation = 2.dp
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(text = emoji, fontSize = 46.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = type,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textDark
                                        )
                                        if (savedForThisPet.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = savedForThisPet,
                                                fontSize = 12.sp,
                                                color = roseBtn,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    !hasNamedPet -> {
                        Text(
                            text = "Name Your $selectedPetType",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "This name will only be saved for your $selectedPetType",
                            fontSize = 13.sp,
                            color = textMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = cardWhite,
                            shadowElevation = 3.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = petEmoji, fontSize = 54.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Your $selectedPetType is ready!",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textDark
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = {
                                        nameInput = it
                                        nameError = null
                                    },
                                    placeholder = {
                                        Text(
                                            text = "Enter $selectedPetType name...",
                                            fontSize = 14.sp,
                                            color = textMuted
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = inputSurface,
                                        unfocusedContainerColor = inputSurface,
                                        focusedBorderColor = roseBtn,
                                        unfocusedBorderColor = Color(0xFFEDE2E8),
                                        focusedTextColor = textDark,
                                        unfocusedTextColor = textDark
                                    )
                                )

                                if (nameError != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = nameError ?: "",
                                        fontSize = 12.sp,
                                        color = Color(0xFFC70039)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        val cleaned = nameInput.trim()
                                        if (cleaned.isNotBlank()) {
                                            if (selectedPetType == "Cat") {
                                                viewModel.setCatName(cleaned)
                                            } else {
                                                viewModel.setDogName(cleaned)
                                            }
                                            isRenaming = false
                                        } else {
                                            nameError = "Please enter a name for your $selectedPetType"
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = darkPlumBtn,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "Save $selectedPetType Name",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                TextButton(
                                    onClick = {
                                        selectedPetType = null
                                        isRenaming = false
                                    }
                                ) {
                                    Text(
                                        text = "Change Pet (Cat / Dog)",
                                        fontSize = 12.sp,
                                        color = textMuted
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Pet Companion",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your $selectedPetType emotional support buddy",
                            fontSize = 13.sp,
                            color = textMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = cardWhite,
                            shadowElevation = 3.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(text = petEmoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = displayName,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textDark
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                val currentJoke = activeJoke
                                if (currentJoke != null && customPetReply == null) {
                                    Text(
                                        text = currentJoke.setup,
                                        fontSize = 14.sp,
                                        color = textDark.copy(alpha = 0.88f),
                                        textAlign = TextAlign.Center,
                                        lineHeight = 20.sp
                                    )

                                    if (!jokeAnswerRevealed) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                jokeAnswerRevealed = true
                                                awaitingLaughFeedback = true
                                            },
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = darkPlumBtn,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = "Show Answer",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = currentJoke.answer,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = roseBtn,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 20.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        text = customPetReply
                                            ?: petMessage.ifBlank {
                                                if (selectedPetType == "Dog") {
                                                    "$displayName wags tail happily: Tell me about your day!"
                                                } else {
                                                    "$displayName purrs softly: I'm here whenever you want to talk."
                                                }
                                            },
                                        fontSize = 14.sp,
                                        color = textDark.copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center,
                                        lineHeight = 20.sp
                                    )
                                }

                                if (awaitingLaughFeedback) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFFFFF2F7),
                                        border = BorderStroke(1.dp, Color(0xFFF3D5E1))
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "$petEmoji $displayName asks: Did that joke make you laugh?",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = textDark,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        awaitingLaughFeedback = false
                                                        activeJoke = null
                                                        jokeAnswerRevealed = false
                                                        customPetReply = laughYesReplies.random()
                                                        interactionBonus = (interactionBonus + 5).coerceAtMost(20)
                                                    },
                                                    shape = CircleShape,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = roseBtn,
                                                        contentColor = Color.White
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = "Yes",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        awaitingLaughFeedback = false
                                                        activeJoke = null
                                                        jokeAnswerRevealed = false
                                                        customPetReply = laughNoReplies.random()
                                                    },
                                                    shape = CircleShape,
                                                    border = BorderStroke(1.dp, Color(0xFFD5CCE0)),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = Color.White,
                                                        contentColor = textDark
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = "No",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Bond (grows as you talk/rant)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = textMuted
                                    )
                                    Text(
                                        text = "$bondProgress%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = roseBtn
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { bondProgress / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = roseBtn,
                                    trackColor = Color(0xFFF3E6EC)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    customPetReply = null
                                    activeJoke = null
                                    jokeAnswerRevealed = false
                                    awaitingLaughFeedback = false
                                    viewModel.getComfortMessage(displayName)
                                    interactionBonus = (interactionBonus + 5).coerceAtMost(20)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = lavenderBtn,
                                    contentColor = textDark
                                )
                            ) {
                                Text(
                                    text = "Comfort Me",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = { startNewJoke() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = roseBtn,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = "Tell a Joke",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = talkInput,
                            onValueChange = { talkInput = it },
                            placeholder = {
                                Text(
                                    text = "Talk or rant to $displayName...",
                                    fontSize = 14.sp,
                                    color = textMuted
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = inputSurface,
                                unfocusedContainerColor = inputSurface,
                                focusedBorderColor = roseBtn,
                                unfocusedBorderColor = Color(0xFFEDE2E8),
                                focusedTextColor = textDark,
                                unfocusedTextColor = textDark
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                if (talkInput.isNotBlank()) {
                                    talkCount += 1
                                    talkInput = ""
                                    activeJoke = null
                                    jokeAnswerRevealed = false
                                    awaitingLaughFeedback = false
                                    customPetReply = comfortReplies.random()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = darkPlumBtn,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Share with $displayName",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    nameInput = activeSavedName
                                    isRenaming = true
                                }
                            ) {
                                Text(
                                    text = "Rename $selectedPetType",
                                    fontSize = 12.sp,
                                    color = textMuted
                                )
                            }
                            TextButton(
                                onClick = {
                                    selectedPetType = null
                                    isRenaming = false
                                    customPetReply = null
                                    activeJoke = null
                                    jokeAnswerRevealed = false
                                    awaitingLaughFeedback = false
                                }
                            ) {
                                Text(
                                    text = "Switch Cat / Dog",
                                    fontSize = 12.sp,
                                    color = textMuted
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color(0xFFDCD2E2)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = cardWhite.copy(alpha = 0.75f),
                            contentColor = textDark
                        )
                    ) {
                        Text(
                            text = "Go Back",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}