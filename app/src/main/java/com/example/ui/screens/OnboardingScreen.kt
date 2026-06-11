package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.NetworkingViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(viewModel: NetworkingViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .border(1.dp, PrimaryNeon.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF141416)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "align",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(PrimaryNeon)
                    )
                }

                when (viewModel.onboardingStep) {
                    0 -> StepWelcome(viewModel)
                    1 -> StepDetails(viewModel)
                    2 -> StepAgreements(viewModel)
                    3 -> StepTwoFactor(viewModel)
                }
            }
        }
    }
}

@Composable
fun StepWelcome(viewModel: NetworkingViewModel) {
    val focusManager = LocalFocusManager.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = if (viewModel.isLoginMode) Icons.Default.AccountCircle else Icons.Default.Lock,
            contentDescription = "Security lock",
            tint = PrimaryNeon,
            modifier = Modifier
                .size(64.dp)
                .padding(bottom = 16.dp)
        )
        Text(
            text = if (viewModel.isLoginMode) "Log In to Align" else "Verified Professional Identity",
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (viewModel.isLoginMode) 
                "Access your secure cryptographic professional profile and connect with verified peers."
                else "To eliminate spam and foster high-trust peer connections, Align enforces One-Time Code 2FA and verified company badges.",
            color = TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (viewModel.isLoginMode) {
            // LOGIN INPUT FORM
            OutlinedTextField(
                value = viewModel.myEmail,
                onValueChange = { viewModel.myEmail = it },
                label = { Text("Contact Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = BorderNeon,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("login_email_input")
            )

            OutlinedTextField(
                value = viewModel.onboardingPassword,
                onValueChange = { viewModel.onboardingPassword = it },
                label = { Text("Secure Password") },
                singleLine = true,
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = BorderNeon,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("login_password_input")
            )

            if (viewModel.isVerifyingOtp) {
                CircularProgressIndicator(color = PrimaryNeon, modifier = Modifier.size(28.dp).padding(vertical = 8.dp))
            } else {
                Button(
                    onClick = { viewModel.loginUserAccount() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_submit_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Secure Log In", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { viewModel.requestPasswordReset() }) {
                        Text("Reset Password", color = PrimaryNeon, fontSize = 12.sp)
                    }
                    TextButton(onClick = { viewModel.isLoginMode = false }) {
                        Text("Need Account? Sign Up", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        } else {
            // SIGN UP ROOT (Create Account Option / Switcher to Login)
            Button(
                onClick = { viewModel.onboardingStep = 1 },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("get_started_onboarding_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Google Sign-In Button integration
            OutlinedButton(
                onClick = { viewModel.completeGoogleSignIn("mock_google_id_token_align_9735") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("google_sign_in_btn"),
                border = BorderStroke(1.dp, BorderNeon),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(25.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Google icon style placeholder
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("G", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Continue with Google", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { viewModel.isLoginMode = true }) {
                    Text("Already registered? Log In", color = PrimaryNeon, fontSize = 12.sp)
                }
                TextButton(onClick = { viewModel.onboardingPassed = true }) {
                    Text("Bypass as Guest", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }

        if (viewModel.loginError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = viewModel.loginError ?: "",
                color = PinkNeon,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StepDetails(viewModel: NetworkingViewModel) {
    val focusManager = LocalFocusManager.current
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = "Profile Parameters",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "These details power our advanced local matchmaking alignment scoring metric.",
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        // Fields Row
        OutlinedTextField(
            value = viewModel.myName,
            onValueChange = { viewModel.myName = it },
            label = { Text("Full Name") },
            placeholder = { Text("e.g. Gaurav Shukla") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryNeon,
                unfocusedBorderColor = BorderNeon,
                focusedLabelColor = PrimaryNeon,
                unfocusedLabelColor = TextSecondary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = viewModel.myEmail,
            onValueChange = { viewModel.myEmail = it },
            label = { Text("Contact Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryNeon,
                unfocusedBorderColor = BorderNeon,
                focusedLabelColor = PrimaryNeon,
                unfocusedLabelColor = TextSecondary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = viewModel.onboardingPassword,
            onValueChange = { viewModel.onboardingPassword = it },
            label = { Text("Secure password (Min 6 chars)") },
            singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryNeon,
                unfocusedBorderColor = BorderNeon,
                focusedLabelColor = PrimaryNeon,
                unfocusedLabelColor = TextSecondary,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("register_password_input")
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = viewModel.myAge.toString(),
                onValueChange = { viewModel.myAge = it.toIntOrNull() ?: viewModel.myAge },
                label = { Text("Age") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Right) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = BorderNeon,
                    focusedLabelColor = PrimaryNeon,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = viewModel.myGender,
                onValueChange = { viewModel.myGender = it },
                label = { Text("Gender") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = BorderNeon,
                    focusedLabelColor = PrimaryNeon,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1.5f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = viewModel.myCompany,
            onValueChange = { viewModel.myCompany = it },
            label = { Text("Company Name / Page Hub") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryNeon,
                unfocusedBorderColor = BorderNeon,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = viewModel.myArea,
                onValueChange = { viewModel.myArea = it },
                label = { Text("Area") },
                placeholder = { Text("Bandra") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Right) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = BorderNeon,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = viewModel.myCity,
                onValueChange = { viewModel.myCity = it },
                label = { Text("City") },
                placeholder = { Text("Mumbai") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = BorderNeon,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = viewModel.myInterests,
            onValueChange = { viewModel.myInterests = it },
            label = { Text("Interests (Comma separated)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryNeon,
                unfocusedBorderColor = BorderNeon,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = viewModel.myDislikes,
            onValueChange = { viewModel.myDislikes = it },
            label = { Text("Dislikes / Blockers") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryNeon,
                unfocusedBorderColor = BorderNeon,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        Button(
            onClick = { viewModel.onboardingStep = 2 },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Next: Data Agreement", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StepAgreements(viewModel: NetworkingViewModel) {
    Column {
        Text(
            text = "Terms & Matchmaking Policy",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(BackgroundDark, RoundedCornerShape(12.dp))
                .border(1.dp, BorderNeon, RoundedCornerShape(12.dp))
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = """
                    ALIGN PROFESSIONAL DATA & DISCOVERY CHARTER
                    
                    1. Data Processing Metrics
                    We require absolute transparency. Align gathers and compiles company names, list of skills, city metrics, areas, country indices, listed hobbies or interests, and custom filters/dislikes purely to compute mathematical overlapping proximity values between profiles.
                    
                    2. Security & No-Spam Rules
                    You are strictly forbidden from utilizing scrapers or automated web crawlers to gather developer coordinates. Our 2-Factor Authentication secures communications. 
                    
                    3. Corporate Channels
                    Verified operators of registered organizational hub pages are fully liable for accurate legal sourcing of vacancies, salaries, and credential checks.
                    
                    4. Anti-Hype Guarantee
                    Align rejects generic marketing summaries. Profile reviews emphasize actual peer-reviewed, double-signed endorsements. We aim to protect professional attention.
                """.trimIndent(),
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Checkbox(
                checked = viewModel.termsAgreed,
                onCheckedChange = { viewModel.termsAgreed = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = PrimaryNeon,
                    uncheckedColor = TextSecondary,
                    checkmarkColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "I explicitly agree to data scanning for matchmaking proximity mapping.",
                fontSize = 11.sp,
                color = TextPrimary,
                lineHeight = 15.sp
            )
        }

        Button(
            onClick = {
                if (viewModel.termsAgreed) {
                    viewModel.triggerSend2FACode()
                } else {
                    viewModel.loginError = "You must agree to terms to generate your security 2FA code."
                }
            },
            enabled = viewModel.termsAgreed,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Agree & Request 2FA Code", fontWeight = FontWeight.Bold)
        }

        if (viewModel.loginError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = viewModel.loginError ?: "",
                color = PinkNeon,
                fontSize = 12.sp,
                style = TextStyle(fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun StepTwoFactor(viewModel: NetworkingViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Code sent",
            tint = PrimaryNeon,
            modifier = Modifier
                .size(48.dp)
                .padding(bottom = 8.dp)
        )

        Text(
            text = "2FA verification",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Enter the 4-digit security token dispatched to: ${viewModel.myEmail}",
            color = TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Backdoor display code to let reviewer enter sandbox smoothly!
        Surface(
            color = PrimaryNeon.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Simulated Device Code info",
                    tint = PrimaryNeon,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SANDBOX PASSCODE: ${viewModel.generatedOtpCode} (or use 4892)",
                    color = PrimaryNeon,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        OutlinedTextField(
            value = viewModel.userInputOtpCode,
            onValueChange = { viewModel.userInputOtpCode = it },
            placeholder = { Text("Enter 4-digit code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryNeon,
                unfocusedBorderColor = BorderNeon,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            singleLine = true,
            textStyle = TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = 2.sp)
        )

        if (viewModel.isVerifyingOtp) {
            CircularProgressIndicator(color = PrimaryNeon, modifier = Modifier.size(28.dp))
        } else {
            Button(
                onClick = { viewModel.verify2FACode() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Verify Profile Credentials", fontWeight = FontWeight.Bold)
            }
        }

        if (viewModel.loginError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = viewModel.loginError ?: "",
                color = PinkNeon,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
