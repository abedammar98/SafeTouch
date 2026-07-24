package com.yazan.safetouch

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.yazan.safetouch.model.UserProfile
import com.yazan.safetouch.navigation.SafeTouchScreen
import com.yazan.safetouch.ui.screens.AuthScreen
import com.yazan.safetouch.ui.screens.BraceletSetupScreen
import com.yazan.safetouch.ui.screens.DashboardScreen
import com.yazan.safetouch.ui.screens.SafeTouchWelcomeScreen
import kotlinx.coroutines.launch

private const val FIRESTORE_PROFILE_LOG_TAG =
    "SafeTouchProfile"

@Composable
fun SafeTouchApp() {
    val context = LocalContext.current

    val defaultWebClientId =
        stringResource(
            id = R.string.default_web_client_id
        )

    val coroutineScope = rememberCoroutineScope()

    val firebaseAuth = remember {
        FirebaseAuth.getInstance()
    }

    val firebaseFirestore = remember {
        FirebaseFirestore.getInstance()
    }

    val credentialManager = remember(context) {
        CredentialManager.create(context)
    }

    var currentScreen by rememberSaveable {
        mutableStateOf(
            if (firebaseAuth.currentUser != null) {
                SafeTouchScreen.BRACELET_SETUP
            } else {
                SafeTouchScreen.WELCOME
            }
        )
    }

    var isAuthLoading by rememberSaveable {
        mutableStateOf(false)
    }

    var authErrorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var loadedUserProfile by remember {
        mutableStateOf<UserProfile?>(null)
    }

    val createEmailAccount: (
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ) -> Unit = {
            firstName,
            lastName,
            email,
            password ->

        val cleanFirstName =
            firstName.trim()

        val cleanLastName =
            lastName.trim()

        val displayName =
            listOf(
                cleanFirstName,
                cleanLastName
            )
                .filter { namePart ->
                    namePart.isNotBlank()
                }
                .joinToString(
                    separator = " "
                )

        authErrorMessage = null
        isAuthLoading = true

        firebaseAuth
            .createUserWithEmailAndPassword(
                email,
                password
            )
            .addOnCompleteListener { accountTask ->
                if (!accountTask.isSuccessful) {
                    isAuthLoading = false

                    authErrorMessage =
                        buildAuthenticationErrorMessage(
                            exception =
                                accountTask.exception
                        )

                    return@addOnCompleteListener
                }

                val firebaseUser =
                    firebaseAuth.currentUser

                if (firebaseUser == null) {
                    isAuthLoading = false

                    authErrorMessage =
                        "Your account was created, but the user profile could not be loaded."

                    return@addOnCompleteListener
                }

                val profileUpdates =
                    UserProfileChangeRequest
                        .Builder()
                        .setDisplayName(
                            displayName
                        )
                        .build()

                firebaseUser
                    .updateProfile(
                        profileUpdates
                    )
                    .addOnCompleteListener { profileTask ->
                        isAuthLoading = false

                        if (profileTask.isSuccessful) {
                            saveAuthenticatedUserProfile(
                                firebaseUser =
                                    firebaseUser,
                                firebaseFirestore =
                                    firebaseFirestore,
                                firstName =
                                    cleanFirstName,
                                lastName =
                                    cleanLastName,
                                onSuccess = { savedProfile ->
                                    loadedUserProfile =
                                        savedProfile
                                }
                            )

                            authErrorMessage = null

                            currentScreen =
                                SafeTouchScreen.BRACELET_SETUP
                        } else {
                            authErrorMessage =
                                buildAuthenticationErrorMessage(
                                    exception =
                                        profileTask.exception
                                )
                        }
                    }
            }
    }

    LaunchedEffect(Unit) {
        firebaseAuth.currentUser?.let { firebaseUser ->
            loadOrCreateAuthenticatedUserProfile(
                firebaseUser =
                    firebaseUser,
                firebaseFirestore =
                    firebaseFirestore,
                onProfileLoaded = { userProfile ->
                    loadedUserProfile =
                        userProfile
                }
            )
        }
    }

    when (currentScreen) {
        SafeTouchScreen.WELCOME -> {
            SafeTouchWelcomeScreen(
                onGetStarted = {
                    authErrorMessage = null

                    currentScreen =
                        SafeTouchScreen.AUTH
                }
            )
        }

        SafeTouchScreen.AUTH -> {
            AuthScreen(
                onBack = {
                    authErrorMessage = null
                    isAuthLoading = false

                    currentScreen =
                        SafeTouchScreen.WELCOME
                },
                onContinueAsGuest = {
                    firebaseAuth.signOut()

                    loadedUserProfile = null
                    authErrorMessage = null
                    isAuthLoading = false

                    currentScreen =
                        SafeTouchScreen.BRACELET_SETUP
                },
                onSignIn = { email, password ->
                    authErrorMessage = null
                    isAuthLoading = true

                    firebaseAuth
                        .signInWithEmailAndPassword(
                            email,
                            password
                        )
                        .addOnCompleteListener { task ->
                            isAuthLoading = false

                            if (task.isSuccessful) {
                                firebaseAuth
                                    .currentUser
                                    ?.let { firebaseUser ->
                                        loadOrCreateAuthenticatedUserProfile(
                                            firebaseUser =
                                                firebaseUser,
                                            firebaseFirestore =
                                                firebaseFirestore,
                                            onProfileLoaded = { userProfile ->
                                                loadedUserProfile =
                                                    userProfile
                                            }
                                        )
                                    }

                                authErrorMessage = null

                                currentScreen =
                                    SafeTouchScreen.BRACELET_SETUP
                            } else {
                                authErrorMessage =
                                    buildAuthenticationErrorMessage(
                                        exception =
                                            task.exception
                                    )
                            }
                        }
                },
                onCreateAccount = { email, password ->
                    createEmailAccount(
                        "",
                        "",
                        email,
                        password
                    )
                },
                onCreateAccountWithProfile = {
                        firstName,
                        lastName,
                        email,
                        password ->

                    createEmailAccount(
                        firstName,
                        lastName,
                        email,
                        password
                    )
                },
                onGoogleSignIn = {
                    authErrorMessage = null
                    isAuthLoading = true

                    coroutineScope.launch {
                        try {
                            val googleIdOption =
                                GetGoogleIdOption
                                    .Builder()
                                    .setServerClientId(
                                        defaultWebClientId
                                    )
                                    .setFilterByAuthorizedAccounts(
                                        false
                                    )
                                    .build()

                            val credentialRequest =
                                GetCredentialRequest
                                    .Builder()
                                    .addCredentialOption(
                                        googleIdOption
                                    )
                                    .build()

                            val credentialResponse =
                                credentialManager
                                    .getCredential(
                                        context = context,
                                        request =
                                            credentialRequest
                                    )

                            val returnedCredential =
                                credentialResponse.credential

                            if (
                                returnedCredential
                                        is CustomCredential &&
                                returnedCredential.type ==
                                GoogleIdTokenCredential
                                    .TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                            ) {
                                val googleCredential =
                                    GoogleIdTokenCredential
                                        .createFrom(
                                            returnedCredential.data
                                        )

                                val firebaseCredential =
                                    GoogleAuthProvider
                                        .getCredential(
                                            googleCredential
                                                .idToken,
                                            null
                                        )

                                firebaseAuth
                                    .signInWithCredential(
                                        firebaseCredential
                                    )
                                    .addOnCompleteListener { task ->
                                        isAuthLoading = false

                                        if (task.isSuccessful) {
                                            firebaseAuth
                                                .currentUser
                                                ?.let { firebaseUser ->
                                                    loadOrCreateAuthenticatedUserProfile(
                                                        firebaseUser =
                                                            firebaseUser,
                                                        firebaseFirestore =
                                                            firebaseFirestore,
                                                        onProfileLoaded = { userProfile ->
                                                            loadedUserProfile =
                                                                userProfile
                                                        }
                                                    )
                                                }

                                            authErrorMessage = null

                                            currentScreen =
                                                SafeTouchScreen
                                                    .BRACELET_SETUP
                                        } else {
                                            authErrorMessage =
                                                buildAuthenticationErrorMessage(
                                                    exception =
                                                        task.exception
                                                )
                                        }
                                    }
                            } else {
                                isAuthLoading = false

                                authErrorMessage =
                                    "Google returned an unsupported credential."
                            }
                        } catch (
                            exception: GetCredentialException
                        ) {
                            isAuthLoading = false

                            authErrorMessage =
                                buildGoogleSignInErrorMessage(
                                    exception
                                )
                        } catch (
                            exception: Exception
                        ) {
                            isAuthLoading = false

                            authErrorMessage =
                                buildGoogleSignInErrorMessage(
                                    exception
                                )
                        }
                    }
                },
                isLoading = isAuthLoading,
                errorMessage = authErrorMessage
            )
        }

        SafeTouchScreen.BRACELET_SETUP -> {
            BraceletSetupScreen(
                onBack = {
                    currentScreen =
                        SafeTouchScreen.AUTH
                },
                onContinueToDashboard = {
                    currentScreen =
                        SafeTouchScreen.DASHBOARD
                }
            )
        }

        SafeTouchScreen.DASHBOARD -> {
            val firebaseUser =
                firebaseAuth.currentUser

            val isGuest =
                firebaseUser == null

            val firebaseProviderName =
                firebaseUser
                    ?.providerData
                    ?.map { userInfo ->
                        userInfo.providerId
                    }
                    ?.let { providerIds ->
                        resolveAuthenticationProvider(
                            providerIds
                        )
                    }

            DashboardScreen(
                isGuest = isGuest,
                displayName =
                    loadedUserProfile
                        ?.displayName
                        ?.takeIf { displayName ->
                            displayName.isNotBlank()
                        }
                        ?: firebaseUser?.displayName,
                email =
                    loadedUserProfile
                        ?.email
                        ?.takeIf { email ->
                            email.isNotBlank()
                        }
                        ?: firebaseUser?.email,
                providerName =
                    loadedUserProfile
                        ?.providerName
                        ?.takeIf { provider ->
                            provider.isNotBlank()
                        }
                        ?: firebaseProviderName,
                accountStatus =
                    if (isGuest) {
                        "Guest mode"
                    } else {
                        "Signed in"
                    },
                onSignOut = {
                    firebaseAuth.signOut()

                    loadedUserProfile = null
                    authErrorMessage = null
                    isAuthLoading = false

                    currentScreen =
                        SafeTouchScreen.AUTH
                }
            )
        }
    }
}

private fun loadOrCreateAuthenticatedUserProfile(
    firebaseUser: FirebaseUser,
    firebaseFirestore: FirebaseFirestore,
    onProfileLoaded: (UserProfile) -> Unit
) {
    firebaseFirestore
        .collection("users")
        .document(firebaseUser.uid)
        .get()
        .addOnSuccessListener { documentSnapshot ->
            val savedProfile =
                documentSnapshot.toObject(
                    UserProfile::class.java
                )

            if (
                documentSnapshot.exists() &&
                savedProfile != null
            ) {
                onProfileLoaded(
                    savedProfile
                )
            } else {
                saveAuthenticatedUserProfile(
                    firebaseUser =
                        firebaseUser,
                    firebaseFirestore =
                        firebaseFirestore,
                    onSuccess =
                        onProfileLoaded
                )
            }
        }
        .addOnFailureListener { exception ->
            Log.e(
                FIRESTORE_PROFILE_LOG_TAG,
                "Failed to load SafeTouch user profile.",
                exception
            )
        }
}

private fun saveAuthenticatedUserProfile(
    firebaseUser: FirebaseUser,
    firebaseFirestore: FirebaseFirestore,
    firstName: String? = null,
    lastName: String? = null,
    onSuccess: ((UserProfile) -> Unit)? = null
) {
    val providerIds =
        firebaseUser
            .providerData
            .map { userInfo ->
                userInfo.providerId
            }

    val derivedNameParts =
        splitDisplayName(
            firebaseUser.displayName
        )

    val resolvedFirstName =
        firstName
            ?.trim()
            ?.takeIf { value ->
                value.isNotBlank()
            }
            ?: derivedNameParts.first

    val resolvedLastName =
        lastName
            ?.trim()
            ?.takeIf { value ->
                value.isNotBlank()
            }
            ?: derivedNameParts.second

    val resolvedDisplayName =
        firebaseUser
            .displayName
            ?.trim()
            ?.takeIf { value ->
                value.isNotBlank()
            }
            ?: listOf(
                resolvedFirstName,
                resolvedLastName
            )
                .filter { value ->
                    value.isNotBlank()
                }
                .joinToString(
                    separator = " "
                )

    val userProfile =
        UserProfile(
            userId =
                firebaseUser.uid,
            firstName =
                resolvedFirstName,
            lastName =
                resolvedLastName,
            displayName =
                resolvedDisplayName,
            email =
                firebaseUser.email.orEmpty(),
            providerName =
                resolveAuthenticationProvider(
                    providerIds
                )
        )

    firebaseFirestore
        .collection("users")
        .document(firebaseUser.uid)
        .set(
            userProfile,
            SetOptions.merge()
        )
        .addOnSuccessListener {
            onSuccess?.invoke(
                userProfile
            )
        }
        .addOnFailureListener { exception ->
            Log.e(
                FIRESTORE_PROFILE_LOG_TAG,
                "Failed to save SafeTouch user profile.",
                exception
            )
        }
}

private fun splitDisplayName(
    displayName: String?
): Pair<String, String> {
    val nameParts =
        displayName
            ?.trim()
            ?.split(
                Regex("\\s+")
            )
            ?.filter { namePart ->
                namePart.isNotBlank()
            }
            .orEmpty()

    if (nameParts.isEmpty()) {
        return "" to ""
    }

    val firstName =
        nameParts.first()

    val lastName =
        nameParts
            .drop(1)
            .joinToString(
                separator = " "
            )

    return firstName to lastName
}

private fun resolveAuthenticationProvider(
    providerIds: List<String>
): String {
    return when {
        GoogleAuthProvider.PROVIDER_ID in
                providerIds -> {
            "Google"
        }

        EmailAuthProvider.PROVIDER_ID in
                providerIds -> {
            "Email and password"
        }

        else -> {
            "Firebase"
        }
    }
}

private fun buildAuthenticationErrorMessage(
    exception: Exception?
): String {
    val firebaseMessage =
        exception
            ?.localizedMessage
            ?.trim()

    return if (firebaseMessage.isNullOrBlank()) {
        "Authentication failed. Please check your details and try again."
    } else {
        firebaseMessage
    }
}

private fun buildGoogleSignInErrorMessage(
    exception: Exception
): String {
    val errorMessage =
        exception
            .localizedMessage
            ?.trim()

    return if (errorMessage.isNullOrBlank()) {
        "Google sign-in was cancelled or could not be completed."
    } else {
        errorMessage
    }
}