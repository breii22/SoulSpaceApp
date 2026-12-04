package com.example.soulspaceapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.soulspaceapp.viewmodel.UserViewModel

@Composable
fun HistoryScreen(
    navController: NavHostController,
    viewModel: UserViewModel
) {
    val rantHistory by viewModel.rantHistory.collectAsState()
    val usrList by viewModel.usrList.collectAsState()
    val currentUsername by viewModel.currentUsername.collectAsState()

    val currentUser = usrList.find { it.username.equals(currentUsername, ignoreCase = true) }
        ?: usrList.lastOrNull()

    val separator = "\n<<<RANT_SEP>>>\n"
    val orderedRants = remember(rantHistory, currentUser?.rant) {
        val fromRecord = currentUser?.rant.orEmpty()
            .takeIf { it.isNotBlank() }
            ?.let { raw ->
                if (raw.contains(separator)) {
                    raw.split(separator).map { it.trim() }.filter { it.isNotEmpty() }
                } else {
                    listOf(raw.trim())
                }
            }
            .orEmpty()

        if (fromRecord.size >= rantHistory.size) fromRecord else rantHistory
    }

    val deepPurplishDark = Color(0xFF3D314A)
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
                        colors = listOf(Color(0xFFF8F0FC), Color(0xFFE8F1F5))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(
                        top = innerPadding.calculateTopPadding() + 20.dp,
                        start = 20.dp,
                        end = 20.dp,
                        bottom = innerPadding.calculateBottomPadding() + 24.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Rant History Logs",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = deepPurplishDark
                )
                Text(
                    text = "Your saved thoughts and reflections",
                    fontSize = 13.sp,
                    color = deepPurplishDark.copy(alpha = 0.6f)
                )

                if (orderedRants.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "Saved Rants:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = deepPurplishDark
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No rants saved yet.",
                                fontSize = 14.sp,
                                color = deepPurplishDark.copy(alpha = 0.8f)
                            )
                        }
                    }
                } else {
                    orderedRants.forEachIndexed { index, singleRant ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "Rant #${index + 1}:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = deepPurplishDark
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = singleRant,
                                    fontSize = 14.sp,
                                    color = deepPurplishDark.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = deepPurplishDark
                        )
                    ) {
                        Text(text = "Go Back", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}