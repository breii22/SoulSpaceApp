package com.example.soulspaceapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.soulspaceapp.viewmodel.UserViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: UserViewModel
) {
    val usrListState by viewModel.usrList.collectAsState()
    val currentUsername by viewModel.currentUsername.collectAsState()

    val cleanIdentifier = currentUsername.trim()
    val currentUser = usrListState.find { record ->
        record.username.equals(cleanIdentifier, ignoreCase = true) ||
                record.profile?.gender.equals(cleanIdentifier, ignoreCase = true)
    }

    val displayName = currentUser?.profile?.firstName?.takeIf { it.isNotBlank() }
        ?: currentUser?.username?.takeIf { it.isNotBlank() }
        ?: cleanIdentifier.substringBefore("@").takeIf { it.isNotBlank() }
        ?: "Friend"

    val primaryPink = Color(0xFFD87093)
    val textDark = Color(0xFF4A3B45)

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
                            Color(0xFFFFEEF2),
                            Color(0xFFF3E8FF)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = 32.dp,
                        start = 32.dp,
                        end = 32.dp,
                        bottom = innerPadding.calculateBottomPadding() + 32.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "SoulSpace",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Welcome, $displayName!\nThis is your personal safe space. Take a deep breath, reflect, and unwind.",
                    fontSize = 15.sp,
                    color = textDark.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        navController.navigate("dashboard") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryPink,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Start Your Journey",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}