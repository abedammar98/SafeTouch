package com.yazan.safetouch.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.ui.components.SafeTouchBackButton
import com.yazan.safetouch.ui.components.SafeTouchBackground
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue

private enum class AuthMode {
    SIGN_IN,
    CREATE_ACCOUNT
}

@Composable
fun AuthScreen(
    onBack: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onSignIn: (
        email: String,
        password: String
    ) -> Unit,
    onCreateAccount: (
        email: String,
        password: String
    ) -> Unit,
    modifier: Modifier = Modifier,
    onGoogleSignIn: () -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onCreateAccountWithProfile: (
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ) -> Unit = { _, _, email, password ->
        onCreateAccount(
            email,
            password
        )
    }
) {
    var authMode by rememberSaveable {
        mutableStateOf(AuthMode.SIGN_IN)
    }

    var firstName by rememberSaveable {
        mutableStateOf("")
    }

    var lastName by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by rememberSaveable {
        mutableStateOf("")
    }

    var confirmPassword by rememberSaveable {
        mutableStateOf("")
    }

    var showPassword by rememberSaveable {
        mutableStateOf(false)
    }

    var localErrorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val visibleErrorMessage =
        localErrorMessage ?: errorMessage

    val authTextFieldColors =
        OutlinedTextFieldDefaults.colors(
            focusedTextColor =
                SafeTouchDarkText,
            unfocusedTextColor =
                SafeTouchDarkText,
            disabledTextColor =
                SafeTouchDarkText.copy(
                    alpha = 0.70f
                ),
            focusedContainerColor =
                Color.White,
            unfocusedContainerColor =
                Color.White,
            disabledContainerColor =
                Color.White,
            cursorColor =
                SafeTouchDeepBlue,
            focusedBorderColor =
                SafeTouchBlue,
            unfocusedBorderColor =
                SafeTouchBlue.copy(
                    alpha = 0.25f
                ),
            disabledBorderColor =
                SafeTouchBlue.copy(
                    alpha = 0.15f
                ),
            focusedPlaceholderColor =
                SafeTouchBodyText,
            unfocusedPlaceholderColor =
                SafeTouchBodyText,
            disabledPlaceholderColor =
                SafeTouchBodyText.copy(
                    alpha = 0.60f
                )
        )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(
                state = rememberScrollState()
            )
            .padding(
                horizontal = 20.dp,
                vertical = 20.dp
            )
    ) {
        SafeTouchBackButton(
            onClick = onBack
        )

        Spacer(
            modifier = Modifier.height(22.dp)
        )

        Text(
            text =
                if (authMode == AuthMode.SIGN_IN) {
                    "Welcome back"
                } else {
                    "Create your account"
                },
            color = SafeTouchDeepBlue,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text =
                if (authMode == AuthMode.SIGN_IN) {
                    "Sign in to keep your SafeTouch profile and reminders connected."
                } else {
                    "Create an account to save your profile and reminders securely."
                },
            color = SafeTouchBodyText,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        AuthModeSelector(
            selectedMode = authMode,
            onModeSelected = { selectedMode ->
                authMode = selectedMode
                localErrorMessage = null
            }
        )

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                if (authMode == AuthMode.CREATE_ACCOUNT) {
                    Text(
                        text = "First name",
                        color = SafeTouchDarkText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { newFirstName ->
                            firstName = newFirstName
                            localErrorMessage = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Enter your first name"
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = authTextFieldColors
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "Last name",
                        color = SafeTouchDarkText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { newLastName ->
                            lastName = newLastName
                            localErrorMessage = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Enter your last name"
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = authTextFieldColors
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                }

                Text(
                    text = "Email address",
                    color = SafeTouchDarkText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { newEmail ->
                        email = newEmail
                        localErrorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "name@example.com"
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = authTextFieldColors
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "Password",
                    color = SafeTouchDarkText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { newPassword ->
                        password = newPassword
                        localErrorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    singleLine = true,
                    visualTransformation =
                        if (showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                    placeholder = {
                        Text(
                            text = "Enter your password"
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = authTextFieldColors
                )

                TextButton(
                    onClick = {
                        showPassword = !showPassword
                    },
                    enabled = !isLoading
                ) {
                    Text(
                        text =
                            if (showPassword) {
                                "Hide password"
                            } else {
                                "Show password"
                            },
                        color = SafeTouchBlue
                    )
                }

                if (authMode == AuthMode.CREATE_ACCOUNT) {
                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Confirm password",
                        color = SafeTouchDarkText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { newPassword ->
                            confirmPassword = newPassword
                            localErrorMessage = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        singleLine = true,
                        visualTransformation =
                            if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                        placeholder = {
                            Text(
                                text = "Enter your password again"
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = authTextFieldColors
                    )
                }

                if (!visibleErrorMessage.isNullOrBlank()) {
                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = visibleErrorMessage,
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFB3261E),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Button(
                    onClick = {
                        val cleanFirstName =
                            firstName.trim()

                        val cleanLastName =
                            lastName.trim()

                        val cleanEmail =
                            email.trim()

                        localErrorMessage =
                            validateAuthInput(
                                authMode = authMode,
                                firstName =
                                    cleanFirstName,
                                lastName =
                                    cleanLastName,
                                email = cleanEmail,
                                password = password,
                                confirmPassword =
                                    confirmPassword
                            )

                        if (localErrorMessage == null) {
                            if (
                                authMode ==
                                AuthMode.SIGN_IN
                            ) {
                                onSignIn(
                                    cleanEmail,
                                    password
                                )
                            } else {
                                onCreateAccountWithProfile(
                                    cleanFirstName,
                                    cleanLastName,
                                    cleanEmail,
                                    password
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            SafeTouchBlue,
                        contentColor =
                            Color.White
                    )
                ) {
                    Text(
                        text =
                            when {
                                isLoading -> {
                                    "Please wait..."
                                }

                                authMode ==
                                        AuthMode.SIGN_IN -> {
                                    "Sign in"
                                }

                                else -> {
                                    "Create account"
                                }
                            },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.Center
        ) {
            Text(
                text =
                    if (authMode == AuthMode.SIGN_IN) {
                        "New to SafeTouch?"
                    } else {
                        "Already have an account?"
                    },
                color = SafeTouchBodyText,
                fontSize = 14.sp
            )

            TextButton(
                onClick = {
                    authMode =
                        if (
                            authMode ==
                            AuthMode.SIGN_IN
                        ) {
                            AuthMode.CREATE_ACCOUNT
                        } else {
                            AuthMode.SIGN_IN
                        }

                    localErrorMessage = null
                },
                enabled = !isLoading
            ) {
                Text(
                    text =
                        if (
                            authMode ==
                            AuthMode.SIGN_IN
                        ) {
                            "Create account"
                        } else {
                            "Sign in"
                        },
                    color = SafeTouchBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.Center
        ) {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth(0.34f),
                color =
                    SafeTouchBlue.copy(
                        alpha = 0.12f
                    )
            )

            Text(
                text = "  or  ",
                color = SafeTouchBodyText,
                fontSize = 13.sp
            )

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth(0.52f),
                color =
                    SafeTouchBlue.copy(
                        alpha = 0.12f
                    )
            )
        }

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        OutlinedButton(
            onClick = {
                localErrorMessage = null
                onGoogleSignIn()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !isLoading,
            shape = RoundedCornerShape(17.dp)
        ) {
            Text(
                text = "Continue with Google",
                color = SafeTouchDeepBlue,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        OutlinedButton(
            onClick = onContinueAsGuest,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            enabled = !isLoading,
            shape = RoundedCornerShape(17.dp)
        ) {
            Text(
                text = "Continue as guest",
                color = SafeTouchDeepBlue,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Text(
            text = "Guest data remains local until you sign in.",
            modifier = Modifier.fillMaxWidth(),
            color = SafeTouchBodyText,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )
    }
}

@Composable
private fun AuthModeSelector(
    selectedMode: AuthMode,
    onModeSelected: (AuthMode) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {
        AuthModeButton(
            text = "Sign in",
            selected =
                selectedMode ==
                        AuthMode.SIGN_IN,
            onClick = {
                onModeSelected(
                    AuthMode.SIGN_IN
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        AuthModeButton(
            text = "Create account",
            selected =
                selectedMode ==
                        AuthMode.CREATE_ACCOUNT,
            onClick = {
                onModeSelected(
                    AuthMode.CREATE_ACCOUNT
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun AuthModeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SafeTouchDeepBlue,
                contentColor = Color.White
            )
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(15.dp)
        ) {
            Text(
                text = text,
                color = SafeTouchDeepBlue,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun validateAuthInput(
    authMode: AuthMode,
    firstName: String,
    lastName: String,
    email: String,
    password: String,
    confirmPassword: String
): String? {
    if (
        authMode == AuthMode.CREATE_ACCOUNT &&
        firstName.isBlank()
    ) {
        return "Enter your first name."
    }

    if (
        authMode == AuthMode.CREATE_ACCOUNT &&
        lastName.isBlank()
    ) {
        return "Enter your last name."
    }

    if (email.isBlank()) {
        return "Enter your email address."
    }

    if (!email.contains("@")) {
        return "Enter a valid email address."
    }

    if (password.isBlank()) {
        return "Enter your password."
    }

    if (password.length < 6) {
        return "Password must contain at least 6 characters."
    }

    if (
        authMode == AuthMode.CREATE_ACCOUNT &&
        password != confirmPassword
    ) {
        return "Passwords do not match."
    }

    return null
}

@Preview(
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun AuthScreenPreview() {
    SafeTouchBackground {
        AuthScreen(
            onBack = {},
            onContinueAsGuest = {},
            onSignIn = { _, _ -> },
            onCreateAccount = { _, _ -> },
            onGoogleSignIn = {}
        )
    }
}