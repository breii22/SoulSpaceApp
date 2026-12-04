package com.example.soulspaceapp.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.soulspaceapp.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecRegistrationScreen(
    navController: NavHostController,
    userViewModel: UserViewModel,
    email: String = "",
    password: String = ""
) {
    val context = LocalContext.current

    var usernameInput by remember { mutableStateOf("") }
    var firstNameInput by remember { mutableStateOf("") }
    var middleNameInput by remember { mutableStateOf("") }
    var ageInput by remember { mutableStateOf("") }
    var birthdayInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val primaryPink = Color(0xFFD87093)
    val textDark = Color(0xFF4A3B45)
    val inputBg = Color(0xFFFFF5F7)
    val scrollState = rememberScrollState()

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
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Profile Details",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textDark
            )
            Text(
                text = if (email.isNotBlank()) "Completing profile for $email" else "Add your personal details for your profile",
                fontSize = 13.sp,
                color = textDark.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = {
                            usernameInput = it
                            errorMessage = ""
                        },
                        placeholder = { Text("Username", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = CircleShape,
                        colors = regFieldColors(inputBg, primaryPink, textDark)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = firstNameInput,
                        onValueChange = {
                            firstNameInput = it
                            errorMessage = ""
                        },
                        placeholder = { Text("First Name", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = CircleShape,
                        colors = regFieldColors(inputBg, primaryPink, textDark)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = middleNameInput,
                        onValueChange = {
                            middleNameInput = it
                            errorMessage = ""
                        },
                        placeholder = { Text("Middle Name", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = CircleShape,
                        colors = regFieldColors(inputBg, primaryPink, textDark)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = ageInput,
                        onValueChange = {
                            ageInput = it
                            errorMessage = ""
                        },
                        placeholder = { Text("Age", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = CircleShape,
                        colors = regFieldColors(inputBg, primaryPink, textDark)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = birthdayInput,
                        onValueChange = {
                            birthdayInput = it
                            errorMessage = ""
                        },
                        placeholder = { Text("Birthday", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = CircleShape,
                        colors = regFieldColors(inputBg, primaryPink, textDark)
                    )

                    if (errorMessage.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = errorMessage, color = Color(0xFFC70039), fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val cleanUsername = usernameInput.trim()
                            val cleanFirstName = firstNameInput.trim()
                            val cleanMiddleName = middleNameInput.trim()
                            val cleanAge = ageInput.trim()
                            val cleanBirthday = birthdayInput.trim()

                            if (cleanUsername.isBlank() || cleanFirstName.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Please enter Username and First Name",
                                    Toast.LENGTH_SHORT
                                ).show()
                                errorMessage = "Please enter Username and First Name"
                            } else {
                                userViewModel.insertUser(
                                    username = cleanUsername,
                                    password = password,
                                    email = email,
                                    firstName = cleanFirstName,
                                    middleName = cleanMiddleName,
                                    lastName = cleanBirthday,
                                    age = cleanAge
                                )
                                Toast.makeText(
                                    context,
                                    "Registration complete!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate("login") {
                                    popUpTo("register") { inclusive = true }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryPink,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Save & Register", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = { navController.popBackStack() },
                            shape = CircleShape,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = textDark
                            )
                        ) {
                            Text(text = "Go Back", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}