package com.smartdialer.app

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.smartdialer.app.data.model.CallStatus
import com.smartdialer.app.data.repository.AppSettingsPreferences
import com.smartdialer.app.data.repository.AppUpdateNotifier
import com.smartdialer.app.data.repository.CallLogRepository
import com.smartdialer.app.data.repository.ContactsRepository
import com.smartdialer.app.data.repository.IpCallPreferences
import com.smartdialer.app.data.repository.SimRepository
import com.smartdialer.app.telecom.CallManager
import com.smartdialer.app.ui.calls.CallsScreen
import com.smartdialer.app.ui.calls.CallsViewModel
import com.smartdialer.app.ui.components.MainTab
import com.smartdialer.app.ui.components.TopHeader
import com.smartdialer.app.ui.components.TopTabBar
import com.smartdialer.app.ui.contacts.ContactsScreen
import com.smartdialer.app.ui.contacts.ContactsViewModel
import com.smartdialer.app.ui.dialer.DialerScreen
import com.smartdialer.app.ui.dialer.DialerViewModel
import com.smartdialer.app.ui.dialogs.AppUpdateDialog
import com.smartdialer.app.ui.dialogs.PostCallSummaryDialog
import com.smartdialer.app.ui.more.MoreScreen
import com.smartdialer.app.ui.theme.BgLight
import com.smartdialer.app.ui.theme.LocalAppTheme
import com.smartdialer.app.ui.theme.SmartDialerTheme
import com.smartdialer.app.utils.BiometricLockHelper

class MainActivity : ComponentActivity() {

    private lateinit var contactsRepository: ContactsRepository
    private lateinit var callLogRepository: CallLogRepository
    private lateinit var simRepository: SimRepository
    private lateinit var ipPreferences: IpCallPreferences
    private lateinit var appSettings: AppSettingsPreferences

    // Native ActivityResultLauncher for RoleManager & Default Dialer request
    private val defaultDialerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        // Default dialer request completed
    }

    private val triggerUpdateDialogFlow = kotlinx.coroutines.flow.MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Same edge-to-edge behaviour on Android 8 → 15+ (Android 15 enforces it anyway).
        // SmartDialerTheme then re-tints the bars to match the selected skin.
        try { enableEdgeToEdge() } catch (_: Throwable) { }
        super.onCreate(savedInstanceState)

        contactsRepository = ContactsRepository(applicationContext)
        callLogRepository = CallLogRepository(applicationContext)
        simRepository = SimRepository(applicationContext)
        ipPreferences = IpCallPreferences(applicationContext)
        appSettings = AppSettingsPreferences(applicationContext)

        if (ipPreferences.isConfigured) {
            com.smartdialer.app.telecom.SipEngine.startListening(this)
        }

        // Initialize App Update Notification Channel & Check in Background
        AppUpdateNotifier.ensureChannel(this)
        AppUpdateNotifier.checkAndNotify(this)

        if (intent.getBooleanExtra(AppUpdateNotifier.EXTRA_OPEN_UPDATE_DIALOG, false)) {
            triggerUpdateDialogFlow.value = true
        }

        val initialNumber = extractDialNumber(intent)
        val initialTab = extractInitialTab(intent)

        // If launched with ACTION_CALL (from system dialer chooser or third-party app)
        if (intent.action == Intent.ACTION_CALL && !initialNumber.isNullOrBlank()) {
            if (intent.data?.scheme == "sip") {
                CallManager.initiateIpCall(this, initialNumber)
            } else {
                CallManager.initiateCall(this, initialNumber)
            }
        }

        setContent {
            val currentTheme by AppSettingsPreferences.themeFlow.collectAsState()
            SmartDialerTheme(themeId = currentTheme) {
                MainContent(
                    initialNumber = initialNumber,
                    initialTab = initialTab,
                    onRequestDefaultDialer = { triggerDefaultDialerRequest() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val currentCall = CallManager.currentCallState.value
        if (currentCall.status != CallStatus.IDLE && currentCall.status != CallStatus.DISCONNECTED) {
            CallManager.launchCallActivity(this)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(AppUpdateNotifier.EXTRA_OPEN_UPDATE_DIALOG, false)) {
            triggerUpdateDialogFlow.value = true
        }
        val number = extractDialNumber(intent)
        if (intent.action == Intent.ACTION_CALL && !number.isNullOrBlank()) {
            if (intent.data?.scheme == "sip") {
                CallManager.initiateIpCall(this, number)
            } else {
                CallManager.initiateCall(this, number)
            }
        }
    }

    private fun extractDialNumber(intent: Intent?): String? {
        val uri: Uri? = intent?.data
        if (uri == null) return null
        return when (uri.scheme) {
            "tel" -> uri.schemeSpecificPart
            "sip" -> {
                val part = uri.schemeSpecificPart
                if (part.contains("@")) part.substringBefore("@") else part
            }
            else -> null
        }
    }

    private fun extractInitialTab(intent: Intent?): MainTab {
        if (intent == null) return MainTab.DIALER
        return when {
            intent.type == "vnd.android.cursor.dir/calls" -> MainTab.CALLS
            intent.type == "vnd.android.cursor.dir/contact" || intent.type == "vnd.android.cursor.dir/person" -> MainTab.CONTACTS
            else -> MainTab.DIALER
        }
    }

    fun triggerDefaultDialerRequest() {
        // Attempt 1: RoleManager for Android 10+ (Q / 14 / 15 / 16 / 17)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val roleManager = getSystemService(Context.ROLE_SERVICE) as? RoleManager
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                    defaultDialerLauncher.launch(intent)
                    return
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Attempt 2: TelecomManager ACTION_CHANGE_DEFAULT_DIALER
        try {
            @Suppress("DEPRECATION")
            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
            }
            defaultDialerLauncher.launch(intent)
            return
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Attempt 3: Direct to Android Default Apps Settings (MIUI, HyperOS, Samsung One UI, Oppo, Vivo)
        try {
            val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            return
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Attempt 4: App Details Settings
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
    @Composable
    private fun MainContent(
        initialNumber: String?,
        initialTab: MainTab,
        onRequestDefaultDialer: () -> Unit
    ) {
        var selectedTab by remember { mutableStateOf(initialTab) }

        val triggerUpdateDialog by triggerUpdateDialogFlow.collectAsState()
        var showUpdateDialog by remember { mutableStateOf(false) }

        val requiresAppLock = remember { appSettings.appLockEnabled }
        var isUnlocked by remember { mutableStateOf(!requiresAppLock) }
        var lockErrorText by remember { mutableStateOf<String?>(null) }

        fun requestBiometricUnlock() {
            BiometricLockHelper.authenticate(
                context = this@MainActivity,
                onSuccess = {
                    isUnlocked = true
                    lockErrorText = null
                },
                onError = { err ->
                    lockErrorText = err
                }
            )
        }

        LaunchedEffect(requiresAppLock) {
            if (requiresAppLock && !isUnlocked) {
                requestBiometricUnlock()
            }
        }

        val endedSummary by CallManager.lastEndedCall.collectAsState()
        val activeCallState by CallManager.currentCallState.collectAsState()

        LaunchedEffect(triggerUpdateDialog) {
            if (triggerUpdateDialog) {
                showUpdateDialog = true
                triggerUpdateDialogFlow.value = false
            }
        }

        if (showUpdateDialog) {
            AppUpdateDialog(
                onDismiss = { showUpdateDialog = false }
            )
        }

        if (isUnlocked && endedSummary != null &&
            (activeCallState.status == CallStatus.IDLE || activeCallState.status == CallStatus.DISCONNECTED) &&
            !com.smartdialer.app.ui.call.CallActivity.isCallActivityVisible
        ) {
            PostCallSummaryDialog(
                summary = endedSummary!!,
                onDismiss = { CallManager.dismissPostCallSummary() }
            )
        }

        val dialerViewModel = remember {
            DialerViewModel(contactsRepository, simRepository, ipPreferences)
        }
        val callsViewModel = remember {
            CallsViewModel(callLogRepository, applicationContext)
        }
        val missedCallCount by callsViewModel.missedCallCount.collectAsState()

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.READ_CALL_LOG)
                == PackageManager.PERMISSION_GRANTED
            ) {
                callsViewModel.loadCallLogs()
            }
        }
        val contactsViewModel = remember {
            ContactsViewModel(contactsRepository)
        }

        LaunchedEffect(initialNumber) {
            if (!initialNumber.isNullOrBlank()) {
                dialerViewModel.setNumber(initialNumber)
                selectedTab = MainTab.DIALER
            }
        }

        // Permissions Launcher on startup
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            if (permissions[Manifest.permission.READ_CONTACTS] == true) {
                contactsViewModel.loadContacts()
            }
            if (permissions[Manifest.permission.READ_CALL_LOG] == true) {
                callsViewModel.loadCallLogs()
            }
            dialerViewModel.loadSims()
        }

        LaunchedEffect(Unit) {
            val permissionsList = mutableListOf(
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.WRITE_CONTACTS,
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.WRITE_CALL_LOG,
                Manifest.permission.RECORD_AUDIO
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                permissionsList.add(Manifest.permission.BLUETOOTH_CONNECT)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionsList.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            val missing = permissionsList.filter {
                ContextCompat.checkSelfPermission(applicationContext, it) != PackageManager.PERMISSION_GRANTED
            }
            if (missing.isNotEmpty()) {
                permissionLauncher.launch(missing.toTypedArray())
            }
        }

        val theme = LocalAppTheme.current

        if (!isUnlocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(theme.backgroundGradient))
                    .systemBarsPadding()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Locked",
                        tint = theme.primary,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Smart Dialer Locked",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lockErrorText ?: "Authenticate with biometrics or screen lock",
                        fontSize = 13.sp,
                        color = theme.textMuted
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { requestBiometricUnlock() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primary)
                    ) {
                        Text("Unlock Smart Dialer", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            return
        }

        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(theme.topBarBg)
                        .statusBarsPadding()
                ) {
                    TopHeader(
                        onCrownClick = { /* VIP / Crown info */ },
                        onSettingsClick = { selectedTab = MainTab.MORE },
                        onDefaultDialerClick = onRequestDefaultDialer
                    )
                    TopTabBar(
                        selectedTab = selectedTab,
                        missedCallBadge = missedCallCount,
                        onTabSelected = { tab ->
                            selectedTab = tab
                            if (tab == MainTab.CALLS) {
                                callsViewModel.clearMissedBadge()
                            }
                        }
                    )
                }
            },
            containerColor = theme.background
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .imePadding()
                    .background(Brush.verticalGradient(theme.backgroundGradient))
            ) {
                when (selectedTab) {
                    MainTab.DIALER -> DialerScreen(viewModel = dialerViewModel)
                    MainTab.CALLS -> CallsScreen(viewModel = callsViewModel)
                    MainTab.CONTACTS -> ContactsScreen(viewModel = contactsViewModel)
                    MainTab.MORE -> MoreScreen(
                        ipPreferences = ipPreferences,
                        simRepository = simRepository,
                        appSettings = appSettings,
                        contactsRepository = contactsRepository,
                        onRequestDefaultDialer = onRequestDefaultDialer
                    )
                }
            }
        }
    }
}
