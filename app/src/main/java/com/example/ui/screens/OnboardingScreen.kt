package com.example.ui.screens

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.core.BanglaUtils
import com.example.core.BangladeshDistricts
import com.example.data.local.PondProfile
import com.example.domain.FarmingSystem
import com.example.domain.RecommenderInput
import com.example.domain.SmartPondRecommender
import com.example.domain.WaterType
import com.example.ui.AuthUiState
import com.example.ui.components.AlertBanner
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.theme.SafeGreen

@Composable
fun OnboardingScreen(
    authState: AuthUiState,
    hasExistingPondForUser: Boolean,
    onContinueGuest: (onReady: () -> Unit) -> Unit,
    onGoogleSignIn: (idToken: String, displayName: String, email: String, onReady: () -> Unit) -> Unit,
    onGoogleError: (messageBn: String) -> Unit,
    onSignIn: (email: String, pass: String, onReady: () -> Unit) -> Unit,
    onSignUp: (name: String, email: String, pass: String, onReady: () -> Unit) -> Unit,
    onClearAuthError: () -> Unit,
    onCompletePondSetup: (PondProfile) -> Unit
) {
    // Step 0 = Welcome & Auth Choice, Step 1 = Two-Path Pond Wizard
    var step by remember(hasExistingPondForUser) {
        mutableIntStateOf(if (hasExistingPondForUser) 1 else 0)
    }
    var showAccountForm by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (step == 0) {
                WelcomeAuthStep(
                    authState = authState,
                    showAccountForm = showAccountForm,
                    onToggleAccountForm = {
                        onClearAuthError()
                        showAccountForm = it
                    },
                    onContinueGuest = { onContinueGuest { step = 1 } },
                    onGoogleSignIn = { idToken, name, email ->
                        onGoogleSignIn(idToken, name, email) { step = 1 }
                    },
                    onGoogleError = onGoogleError,
                    onSignIn = { email, pass -> onSignIn(email, pass) { step = 1 } },
                    onSignUp = { name, email, pass -> onSignUp(name, email, pass) { step = 1 } }
                )
            } else {
                TwoPathPondWizard(
                    titleBn = "আপনার প্রথম পুকুর যুক্ত করুন",
                    onBack = { step = 0 },
                    onComplete = onCompletePondSetup
                )
            }
        }
    }
}

/**
 * Full-screen dialog wrapper to add a new pond with its own farming system from Home Dashboard.
 */
@Composable
fun AddPondWizardDialog(
    onDismiss: () -> Unit,
    onSavePond: (PondProfile) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            TwoPathPondWizard(
                titleBn = "নতুন পুকুর যুক্ত করুন",
                onBack = onDismiss,
                onComplete = { pond ->
                    onSavePond(pond)
                    onDismiss()
                }
            )
        }
    }
}

private fun Context.findActivity(): ComponentActivity? {
    var cur: Context? = this
    while (cur is ContextWrapper) {
        if (cur is ComponentActivity) return cur
        cur = cur.baseContext
    }
    return null
}

@Composable
private fun WelcomeAuthStep(
    authState: AuthUiState,
    showAccountForm: Boolean,
    onToggleAccountForm: (Boolean) -> Unit,
    onContinueGuest: () -> Unit,
    onGoogleSignIn: (idToken: String, displayName: String, email: String) -> Unit,
    onGoogleError: (messageBn: String) -> Unit,
    onSignIn: (email: String, pass: String) -> Unit,
    onSignUp: (name: String, email: String, pass: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSignUp by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var googleLaunching by remember { mutableStateOf(false) }
    var googleVerifying by remember { mutableStateOf(false) }

    val startGoogleSignIn: () -> Unit = {
        val activity = context.findActivity()
        val serverClientId = runCatching {
            context.getString(R.string.default_web_client_id)
        }.getOrDefault("")

        if (activity == null) {
            onGoogleError("Google লগইন চালু করা যায়নি। আবার চেষ্টা করুন।")
        } else if (serverClientId.isBlank()) {
            onGoogleError("Google লগইন কনফিগারেশন পাওয়া যায়নি। আপাতত 'অফলাইনে শুরু করুন (Guest)' বেছে নিন।")
        } else {
            googleLaunching = true
            googleVerifying = false
            scope.launch {
                try {
                    val credentialManager = CredentialManager.create(activity)
                    val googleOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleOption)
                        .build()
                    val result = credentialManager.getCredential(
                        request = request,
                        context = activity
                    )
                    val cred = result.credential
                    if (cred is CustomCredential &&
                        cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                    ) {
                        val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                        googleVerifying = true
                        onGoogleSignIn(
                            googleCred.idToken,
                            googleCred.displayName.orEmpty(),
                            googleCred.id
                        )
                    } else {
                        onGoogleError("Google অ্যাকাউন্ট থেকে সঠিক তথ্য পাওয়া যায়নি। আবার চেষ্টা করুন।")
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: GetCredentialCancellationException) {
                    // User dismissed Google account picker — stay calm with no error banner
                } catch (_: NoCredentialException) {
                    onGoogleError("এই ফোনে কোনো Google (Gmail) অ্যাকাউন্ট যুক্ত নেই। ইমেইল বা অফলাইন (Guest) মোডে শুরু করুন।")
                } catch (_: GoogleIdTokenParsingException) {
                    onGoogleError("Google সাইন-ইন টোকেন যাচাই করা যায়নি। আবার চেষ্টা করুন।")
                } catch (_: GetCredentialException) {
                    onGoogleError("Google লগইন সম্পন্ন হয়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন অথবা অফলাইনে শুরু করুন।")
                } catch (_: Exception) {
                    onGoogleError("Google লগইন চালু করতে সমস্যা হয়েছে। আবার চেষ্টা করুন অথবা অফলাইনে শুরু করুন।")
                } finally {
                    googleLaunching = false
                }
            }
        }
    }

    val isBusy = authState is AuthUiState.Loading || googleLaunching
    val isGoogleBusy = googleLaunching || (googleVerifying && authState is AuthUiState.Loading)

    BackHandler(enabled = showAccountForm) {
        onToggleAccountForm(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncDrawableBanner(
                resId = R.drawable.img_pond_hero,
                contentDescription = "পুকুরবন্ধু স্বাগতম ছবি",
                aspectRatio = 16f / 9f
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC062B1D))
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "পুকুরবন্ধু",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "বাংলাদেশের সব ধরনের মাছ ও চিংড়ি চাষির সার্বজনীন অফলাইন সহকারী",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE6F9EE)
                )
            }
        }

        if (!showAccountForm) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "অফলাইনেও চলে, ইন্টারনেট ফিরলে সিঙ্ক হয়",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "• অ্যাকাউন্ট না থাকলে আপনার সব তথ্য ফোনের লোকাল স্টোরেজে নিরাপদ থাকবে।\n• Google বা ইমেইল দিয়ে লগইন করলে অফলাইনে লেখা তথ্যও ইন্টারনেট ফিরলেই স্বয়ংক্রিয়ভাবে ক্লাউডে সিঙ্ক হবে।\n• চুন, লবণ, অক্সিজেন ও SOS ডোজ ইন্টারনেট ছাড়াই ১০০% চলবে।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (authState is AuthUiState.Error) {
                AlertBanner(
                    title = "লগইন সম্পন্ন হয়নি",
                    message = authState.messageBn,
                    severity = "WARNING"
                )
            }

            // Continue with Google button
            Surface(
                onClick = startGoogleSignIn,
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_google_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isGoogleBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Google অ্যাকাউন্ট যাচাই হচ্ছে...",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF4285F4).copy(alpha = 0.12f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "G",
                                    color = Color(0xFF4285F4),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Google-এর সাথে চালিয়ে যান",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { onToggleAccountForm(true) },
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_account_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "ইমেইল দিয়ে লগইন / সাইন-আপ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = "অথবা",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            Button(
                onClick = onContinueGuest,
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_guest_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.CloudOff, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "অফলাইনে শুরু করুন (Guest)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onToggleAccountForm(false) }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান")
                        }
                        Text(
                            text = if (isSignUp) "নতুন অ্যাকাউন্ট তৈরি করুন" else "অ্যাকাউন্টে লগইন করুন",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isSignUp,
                            onClick = { isSignUp = false },
                            label = { Text("লগইন") }
                        )
                        FilterChip(
                            selected = isSignUp,
                            onClick = { isSignUp = true },
                            label = { Text("সাইন-আপ") }
                        )
                    }

                    if (isSignUp) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("আপনার নাম") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("ইমেইল ঠিকানা") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (authState is AuthUiState.Error) {
                        AlertBanner(
                            title = "লগইন সম্পন্ন হয়নি",
                            message = authState.messageBn,
                            severity = "EMERGENCY"
                        )
                    }

                    Button(
                        onClick = {
                            if (isSignUp) onSignUp(name, email, password)
                            else onSignIn(email, password)
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (authState is AuthUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(if (isSignUp) "সাইন-আপ করুন" else "লগইন করুন")
                        }
                    }

                    OutlinedButton(
                        onClick = startGoogleSignIn,
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isGoogleBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Google অ্যাকাউন্ট যাচাই হচ্ছে...")
                        } else {
                            Text("Google-এর সাথে চালিয়ে যান")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TwoPathPondWizard(
    titleBn: String,
    onBack: () -> Unit,
    onComplete: (PondProfile) -> Unit
) {
    // null = path choice, "NEW" = Path A Smart Recommender, "EXISTING" = Path B Active Farm Takeover
    var chosenPath by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    var pondName by remember { mutableStateOf("") }
    var areaText by remember { mutableStateOf("") }
    var depthText by remember { mutableStateOf("") }
    var districtId by remember { mutableStateOf("") }
    var districtMenuOpen by remember { mutableStateOf(false) }
    var waterType by remember { mutableStateOf(WaterType.FRESH) }
    var sunlightHours by remember { mutableIntStateOf(7) }
    var electricityAvailable by remember { mutableStateOf(false) }
    var hasRoadAccess by remember { mutableStateOf(true) }
    var budgetText by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<String?>(null) }
    var selectedSystem by remember { mutableStateOf(FarmingSystem.INTEGRATED_ZERO_WASTE) }
    var duckEnabled by remember { mutableStateOf(true) }

    // Path B (Existing Farm Takeover) fields
    var currentSpecies by remember { mutableStateOf("") }
    var fishAgeText by remember { mutableStateOf("2") }
    var avgWeightText by remember { mutableStateOf("150") }
    var dailyFeedText by remember { mutableStateOf("") }
    var currentFeedType by remember { mutableStateOf("ভাসমান ফিড") }
    var currentWaterCondition by remember { mutableStateOf("স্বাভাবিক সবুজ") }
    var salinityText by remember { mutableStateOf("0") }
    var showRecommendations by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedPhotoUri = uri.toString()
        }
    }

    val selectedDistrictLabel = districtId.takeIf { it.isNotBlank() }?.let {
        val d = BangladeshDistricts.findById(it)
        "${d.nameBn} (${d.divisionBn})"
    } ?: ""

    BackHandler {
        if (chosenPath != null) {
            chosenPath = null
            showRecommendations = false
            validationError = null
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                if (chosenPath != null) {
                    chosenPath = null
                    showRecommendations = false
                    validationError = null
                } else {
                    onBack()
                }
            }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পিছনে যান")
            }
            Column {
                Text(
                    text = titleBn,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when (chosenPath) {
                        "NEW" -> "নতুন চাষ শুরু — স্মার্ট পদ্ধতি বাছাই"
                        "EXISTING" -> "চলমান খামার যুক্ত — সক্রিয় ব্যবস্থাপনা"
                        else -> "আপনার বর্তমান অবস্থা অনুযায়ী পথ বেছে নিন"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (chosenPath == null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        chosenPath = "NEW"
                        showRecommendations = false
                    }
                    .testTag("path_new_farmer_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "নতুন চাষ শুরু করব",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "আপনার পুকুরের মাপ, পানি ও বাজেট দিলে অ্যাপ সেরা ২টি চাষ পদ্ধতি (লাভ, ঝুঁকি ও পুঁজিসহ) সাজেস্ট করবে।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        chosenPath = "EXISTING"
                    }
                    .testTag("path_existing_farm_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Water, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "আমার অলরেডি খামার/পুকুর আছে",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = "প্রস্তুতির ধাপ বাদ দিয়ে সরাসরি আজকের ফিড সংশোধন, FCR, চুন/খোলস বদলের সূচি ও আহরণের সময় জানুন।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            return@Column
        }

        // Common Pond Photo & Basic Info
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .clickable {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center
        ) {
            if (selectedPhotoUri != null) {
                AsyncImage(
                    model = Uri.parse(selectedPhotoUri),
                    contentDescription = "পুকুরের নির্বাচিত ছবি",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("পুকুরের ছবি যুক্ত করুন (ঐচ্ছিক)", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        OutlinedTextField(
            value = pondName,
            onValueChange = { pondName = it; validationError = null },
            label = { Text("পুকুর/ঘেরের নাম *") },
            placeholder = { Text("যেমন: উত্তরপাড়ার পুকুর") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_pond_name_input")
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = areaText,
                onValueChange = { areaText = it; validationError = null },
                label = { Text("আয়তন (শতাংশ) *") },
                placeholder = { Text("যেমন: ২০") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_pond_area_input")
            )
            OutlinedTextField(
                value = depthText,
                onValueChange = { depthText = it; validationError = null },
                label = { Text("গভীরতা (ফুট) *") },
                placeholder = { Text("যেমন: ৪.৫") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_pond_depth_input")
            )
        }

        ExposedDropdownMenuBox(
            expanded = districtMenuOpen,
            onExpandedChange = { districtMenuOpen = it }
        ) {
            OutlinedTextField(
                value = selectedDistrictLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text("জেলা নির্বাচন করুন *") },
                placeholder = { Text("৬৪ জেলার তালিকা থেকে বাছুন") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtMenuOpen) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("onboarding_district_dropdown")
            )
            ExposedDropdownMenu(
                expanded = districtMenuOpen,
                onDismissRequest = { districtMenuOpen = false }
            ) {
                BangladeshDistricts.all.forEach { d ->
                    DropdownMenuItem(
                        text = { Text("${d.nameBn} (${d.divisionBn})") },
                        onClick = {
                            districtId = d.id
                            districtMenuOpen = false
                            validationError = null
                        }
                    )
                }
            }
        }

        Text("পানির ধরন নির্বাচন করুন:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WaterType.entries.forEach { wt ->
                FilterChip(
                    selected = waterType == wt,
                    onClick = { waterType = wt },
                    label = { Text(wt.labelBn) }
                )
            }
        }

        if (chosenPath == "NEW") {
            // Path A: Smart Pond Recommender
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it },
                        label = { Text("আনুমানিক বাজেট (টাকা ৳)") },
                        placeholder = { Text("যেমন: 50000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("পুকুরপাড়ে বিদ্যুৎ সংযোগ আছে?", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("এয়ারেটর চালানোর জন্য প্রয়োজন", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = electricityAvailable, onCheckedChange = { electricityAvailable = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("গাড়ি ঢোকার রাস্তা আছে?", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("না থাকলে ছোট লটে পরিবহন হিসাব পাবেন", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = hasRoadAccess, onCheckedChange = { hasRoadAccess = it })
                    }
                    Text("দৈনিক রোদ পড়ার সময়: ${BanglaUtils.toBn(sunlightHours)} ঘণ্টা", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = sunlightHours.toFloat(),
                        onValueChange = { sunlightHours = it.toInt() },
                        valueRange = 2f..10f,
                        steps = 7
                    )
                }
            }

            Button(
                onClick = {
                    val area = areaText.trim().toDoubleOrNull()
                    val depth = depthText.trim().toDoubleOrNull()
                    when {
                        pondName.isBlank() -> validationError = "দয়া করে পুকুরের নাম লিখুন।"
                        area == null || area <= 0.0 -> validationError = "পুকুরের সঠিক আয়তন (শতাংশ) লিখুন।"
                        depth == null || depth < 1.0 || depth > 20.0 -> validationError = "গড় গভীরতা ১–২০ ফুটের মধ্যে লিখুন।"
                        districtId.isBlank() -> validationError = "জেলা নির্বাচন করুন।"
                        else -> {
                            validationError = null
                            showRecommendations = true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("find_best_systems_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("আমার পুকুরের জন্য সেরা পদ্ধতি খুঁজুন")
            }

            if (showRecommendations) {
                val area = areaText.toDoubleOrNull() ?: 20.0
                val depth = depthText.toDoubleOrNull() ?: 4.5
                val budget = budgetText.toDoubleOrNull() ?: 0.0
                val topTwo = SmartPondRecommender.recommendTopTwo(
                    RecommenderInput(
                        areaDecimal = area,
                        depthFeet = depth,
                        waterType = waterType,
                        sunlightHours = sunlightHours,
                        electricityAvailable = electricityAvailable,
                        hasRoadAccess = hasRoadAccess,
                        budgetBdt = budget
                    )
                )

                Text(
                    text = "আপনার পুকুরের জন্য সেরা ২টি পদ্ধতি (অফলাইন বিশ্লেষণ):",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                topTwo.forEachIndexed { idx, rec ->
                    val sys = rec.system
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(if (idx == 0) 2.dp else 1.dp, if (idx == 0) SafeGreen else MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${if (idx == 0) "★ সেরা ম্যাচ" else "বিকল্প পছন্দ"} • ${sys.shortTitleBn}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (idx == 0) SafeGreen else MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Text(
                                        text = "${BanglaUtils.toBn(rec.matchScore)}% ম্যাচ",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(sys.subtitleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("সম্ভাব্য লাভ (ROI): ${sys.estimatedRoiBn}", style = MaterialTheme.typography.labelMedium, color = SafeGreen)
                                Text("ঝুঁকি: ${sys.riskLevelBn}", style = MaterialTheme.typography.labelMedium)
                            }
                            Text(
                                "আনুমানিক পুঁজি: ${BanglaUtils.formatCurrency(rec.expectedInvestmentBdt)} • সময়: ${BanglaUtils.toBn(sys.harvestMonthsMin)}–${BanglaUtils.toBn(sys.harvestMonthsMax)} মাস",
                                style = MaterialTheme.typography.bodySmall
                            )
                            rec.reasonsBn.forEach { reason ->
                                Text("• $reason", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    onComplete(
                                        PondProfile(
                                            name = pondName.trim(),
                                            areaDecimal = area,
                                            avgDepthFeet = depth,
                                            districtId = districtId,
                                            duckEnabled = sys.hasDucks,
                                            startDateMillis = System.currentTimeMillis(),
                                            hasRoadAccess = hasRoadAccess,
                                            sunlightHours = sunlightHours,
                                            photoUri = selectedPhotoUri,
                                            farmingSystem = sys.code,
                                            waterType = waterType.code,
                                            electricityAvailable = electricityAvailable,
                                            budgetBdt = budget,
                                            isActiveFarmTakeover = false
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("এই পদ্ধতিটি সিলেক্ট করুন")
                            }
                        }
                    }
                }

                Text("অথবা নিজেই যেকোনো পদ্ধতি বেছে নিন:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FarmingSystem.entries.forEach { sys ->
                        FilterChip(
                            selected = selectedSystem == sys,
                            onClick = {
                                selectedSystem = sys
                                duckEnabled = sys.hasDucks
                            },
                            label = { Text(sys.shortTitleBn) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        onComplete(
                            PondProfile(
                                name = pondName.trim(),
                                areaDecimal = area,
                                avgDepthFeet = depth,
                                districtId = districtId,
                                duckEnabled = selectedSystem.hasDucks && duckEnabled,
                                startDateMillis = System.currentTimeMillis(),
                                hasRoadAccess = hasRoadAccess,
                                sunlightHours = sunlightHours,
                                photoUri = selectedPhotoUri,
                                farmingSystem = selectedSystem.code,
                                waterType = waterType.code,
                                electricityAvailable = electricityAvailable,
                                budgetBdt = budget,
                                isActiveFarmTakeover = false
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${selectedSystem.shortTitleBn} দিয়ে শুরু করুন")
                }
            }
        } else {
            // Path B: Existing Farm Takeover Mode
            AlertBanner(
                title = "সক্রিয় ব্যবস্থাপনা মোড (Active Farm Takeover)",
                message = "পুকুর প্রস্তুতির ধাপ বাদ দিয়ে সরাসরি আজকের ফিড সংশোধন, FCR, চুন/খোলস বদলের সূচি ও আহরণের সময় দেখানো হবে।",
                severity = "INFO"
            )

            Text("বর্তমান চাষ পদ্ধতি বেছে নিন:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FarmingSystem.entries.forEach { sys ->
                    FilterChip(
                        selected = selectedSystem == sys,
                        onClick = {
                            selectedSystem = sys
                            duckEnabled = sys.hasDucks
                        },
                        label = { Text(sys.shortTitleBn) }
                    )
                }
            }

            if (selectedSystem.hasDucks) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("বর্তমানে পুকুরে হাঁস রাখা আছে?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = duckEnabled, onCheckedChange = { duckEnabled = it })
                }
            }

            OutlinedTextField(
                value = currentSpecies,
                onValueChange = { currentSpecies = it },
                label = { Text("বর্তমান মাছের প্রজাতি") },
                placeholder = { Text(selectedSystem.defaultSpeciesBn) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fishAgeText,
                    onValueChange = { fishAgeText = it },
                    label = { Text("মাছের বয়স (মাস)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = avgWeightText,
                    onValueChange = { avgWeightText = it },
                    label = { Text("বর্তমান গড় ওজন (গ্রাম)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dailyFeedText,
                    onValueChange = { dailyFeedText = it },
                    label = { Text("দৈনিক ফিড (কেজি)") },
                    placeholder = { Text("যেমন: 4.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = currentFeedType,
                    onValueChange = { currentFeedType = it },
                    label = { Text("খাবারের ধরন") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = currentWaterCondition,
                onValueChange = { currentWaterCondition = it },
                label = { Text("বর্তমান পানির অবস্থা (যেমন: হালকা সবুজ / ঘোলা / গন্ধযুক্ত)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (selectedSystem.needsSalinityMolting || waterType != WaterType.FRESH) {
                OutlinedTextField(
                    value = salinityText,
                    onValueChange = { salinityText = it },
                    label = { Text("পানির লবণাক্ততা (ppt)") },
                    placeholder = { Text("গলদা ০–৫, বাগদা ১০–২৫") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    val area = areaText.trim().toDoubleOrNull()
                    val depth = depthText.trim().toDoubleOrNull()
                    when {
                        pondName.isBlank() -> validationError = "দয়া করে পুকুরের নাম লিখুন।"
                        area == null || area <= 0.0 -> validationError = "সঠিক আয়তন (শতাংশ) লিখুন।"
                        depth == null || depth < 1.0 || depth > 20.0 -> validationError = "গড় গভীরতা ১–২০ ফুটের মধ্যে লিখুন।"
                        districtId.isBlank() -> validationError = "জেলা নির্বাচন করুন।"
                        else -> onComplete(
                            PondProfile(
                                name = pondName.trim(),
                                areaDecimal = area,
                                avgDepthFeet = depth,
                                districtId = districtId,
                                duckEnabled = selectedSystem.hasDucks && duckEnabled,
                                startDateMillis = System.currentTimeMillis(),
                                hasRoadAccess = hasRoadAccess,
                                sunlightHours = sunlightHours,
                                photoUri = selectedPhotoUri,
                                farmingSystem = selectedSystem.code,
                                waterType = waterType.code,
                                electricityAvailable = electricityAvailable,
                                budgetBdt = budgetText.toDoubleOrNull() ?: 0.0,
                                isActiveFarmTakeover = true,
                                fishAgeMonths = fishAgeText.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                                currentSpeciesBn = currentSpecies.trim().ifBlank { selectedSystem.defaultSpeciesBn },
                                currentAvgWeightG = avgWeightText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                                currentDailyFeedKg = dailyFeedText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                                currentFeedTypeBn = currentFeedType.trim(),
                                currentWaterConditionBn = currentWaterCondition.trim(),
                                salinityPpt = salinityText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_takeover_finish_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("সক্রিয় ব্যবস্থাপনা শুরু করুন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        validationError?.let {
            AlertBanner(message = it, severity = "EMERGENCY")
        }
        Spacer(Modifier.height(20.dp))
    }
}
