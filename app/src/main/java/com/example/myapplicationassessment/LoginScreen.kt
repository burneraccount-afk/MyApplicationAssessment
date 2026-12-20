package com.example.myapplicationassessment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private val CopperOrange = Color(0xFFB85C24)
private val NormalBorderColor = Color(0xFF334155)
private val NormalLabelColor = Color(0xFF475569)
private val DarkNavyBlue = Color(0xFF102A45)
private val WarningAmber = Color(0xFFC84B00)

private val ShieldShape = GenericShape { size, _ ->
    val width = size.width
    val height = size.height
    val radius = 16f

    moveTo(0f, radius)
    quadraticTo(0f, 0f, radius, 0f)
    lineTo(width - radius, 0f)
    quadraticTo(width, 0f, width, radius)
    lineTo(width, height * 0.72f)
    quadraticTo(width, height, width * 0.5f, height)
    quadraticTo(0f, height, 0f, height * 0.72f)
    close()
}

@Composable
fun StaffordshireShieldLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 120.dp, height = 135.dp)
            .clip(ShieldShape)
            .background(DarkNavyBlue)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Staffordshire",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
            Text(
                text = "University",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToActivateAccount: () -> Unit = {},
    viewModel: LoginViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val state = viewModel.uiState.value
    val isErrorState = state.hasError

    val activeBorderColor = if (isErrorState) CopperOrange else NormalBorderColor
    val activeLabelColor = if (isErrorState) CopperOrange else NormalLabelColor

    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotUserIdInput by remember { mutableStateOf("") }
    var forgotNewPasswordInput by remember { mutableStateOf("") }
    var forgotConfirmPasswordInput by remember { mutableStateOf("") }
    var forgotIsPasswordVisible by remember { mutableStateOf(false) }
    var forgotErrorMessage by remember { mutableStateOf<String?>(null) }
    var forgotSuccessMessage by remember { mutableStateOf<String?>(null) }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showForgotPasswordDialog = false
                forgotErrorMessage = null
                forgotSuccessMessage = null
            },
            title = { Text("Reset Password (Forgot Password)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter your registered User ID / Email and create a new password.")

                    OutlinedTextField(
                        value = forgotUserIdInput,
                        onValueChange = {
                            forgotUserIdInput = it
                            forgotErrorMessage = null
                            forgotSuccessMessage = null
                        },
                        label = { Text("User ID or Email (e.g. s0123456)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = forgotNewPasswordInput,
                        onValueChange = {
                            forgotNewPasswordInput = it
                            forgotErrorMessage = null
                        },
                        label = { Text("New Password") },
                        trailingIcon = {
                            IconButton(onClick = { forgotIsPasswordVisible = !forgotIsPasswordVisible }) {
                                Icon(
                                    imageVector = if (forgotIsPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        visualTransformation = if (forgotIsPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = forgotConfirmPasswordInput,
                        onValueChange = {
                            forgotConfirmPasswordInput = it
                            forgotErrorMessage = null
                        },
                        label = { Text("Confirm New Password") },
                        visualTransformation = if (forgotIsPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (forgotErrorMessage != null) {
                        Text(
                            text = forgotErrorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (forgotSuccessMessage != null) {
                        Text(
                            text = forgotSuccessMessage!!,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val query = forgotUserIdInput.trim()
                        if (query.isBlank()) {
                            forgotErrorMessage = "Please enter your User ID or Email."
                        } else {
                            val targetUser = com.example.myapplicationassessment.repository.UniversityRepository.findUserByIdOrEmail(query)
                            if (targetUser == null) {
                                forgotErrorMessage = "Account '$query' not found. Please verify your User ID."
                            } else if (forgotNewPasswordInput.length < 6) {
                                forgotErrorMessage = "Password must be at least 6 characters long."
                            } else if (forgotNewPasswordInput != forgotConfirmPasswordInput) {
                                forgotErrorMessage = "Passwords do not match."
                            } else {
                                forgotErrorMessage = null
                                targetUser.isActivated = true
                                com.example.myapplicationassessment.repository.UniversityRepository.updateUserPassword(targetUser.userID, forgotNewPasswordInput, context)
                                forgotSuccessMessage = "Password reset successfully for ${targetUser.fullName}! You can now sign in with your new password."
                            }
                        }
                    }
                ) {
                    Text("Reset Password")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showForgotPasswordDialog = false
                        forgotErrorMessage = null
                        forgotSuccessMessage = null
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBFBFD))
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Shield Logo Header
        StaffordshireShieldLogo()

        Spacer(modifier = Modifier.height(20.dp))

        // Headline Title
        Text(
            text = "Sign In to Your Account",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp
            ),
            color = Color(0xFF222222)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // University Username Field
        OutlinedTextField(
            value = state.username,
            onValueChange = { viewModel.onUsernameChange(it) },
            label = { Text("University Username") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = Color(0xFF555555)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF222222),
                unfocusedTextColor = Color(0xFF222222),
                focusedBorderColor = activeBorderColor,
                unfocusedBorderColor = activeBorderColor,
                focusedLabelColor = activeLabelColor,
                unfocusedLabelColor = activeLabelColor
            ),
            shape = RoundedCornerShape(8.dp)
        )

        // Helper text below username (Only shown when there's an error)
        if (state.usernameError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.usernameError,
                color = CopperOrange,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Password Field
        OutlinedTextField(
            value = state.password,
            onValueChange = { viewModel.onPasswordChange(it) },
            label = { Text("Password") },
            placeholder = { Text("Password", color = Color(0xFF94A3B8)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = Color(0xFF555555)
                )
            },
            trailingIcon = {
                IconButton(onClick = { viewModel.togglePasswordVisibility() }) {
                    Icon(
                        imageVector = if (state.isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = "Toggle password visibility",
                        tint = Color(0xFF555555)
                    )
                }
            },
            visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF222222),
                unfocusedTextColor = Color(0xFF222222),
                focusedBorderColor = activeBorderColor,
                unfocusedBorderColor = activeBorderColor,
                focusedLabelColor = activeLabelColor,
                unfocusedLabelColor = activeLabelColor
            ),
            shape = RoundedCornerShape(8.dp)
        )

        // Forgot Password link (Shown in normal state below password)
        if (!isErrorState) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(onClick = { showForgotPasswordDialog = true }) {
                    Text(
                        text = "Forgot Password?",
                        color = DarkNavyBlue,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Error Alert Card (Shown only in error state)
        if (state.errorMessage != null) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier
                            .size(36.dp)
                            .padding(end = 12.dp)
                    )
                    Text(
                        text = state.errorMessage,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF222222),
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Sign In Button
        Button(
            onClick = { viewModel.onLoginClick(onLoginSuccess) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkNavyBlue,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Sign In",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Activate Account Link Footer
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "New user? ",
                fontSize = 14.sp,
                color = Color(0xFF333333)
            )
            Text(
                text = "Activate Account",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkNavyBlue,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable {
                    onNavigateToActivateAccount()
                }
            )
        }
    }
}
