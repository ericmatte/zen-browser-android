package app.zen.android.ui

import app.zen.android.browser.Updates
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zen.android.browser.ActivityBridge

class MainActivity : ComponentActivity(), ActivityBridge {
    private val vm: BrowserViewModel by viewModels()

    private var permissionResult: ((Boolean) -> Unit)? = null
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        permissionResult?.invoke(granted.isNotEmpty() && granted.values.all { it })
        permissionResult = null
    }

    private var singleFileResult: ((List<Uri>) -> Unit)? = null
    private val singleFileLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        singleFileResult?.invoke(listOfNotNull(uri))
        singleFileResult = null
    }
    private val multiFileLauncher = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        singleFileResult?.invoke(uris)
        singleFileResult = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !vm.ready }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        window.isNavigationBarContrastEnforced = false
        vm.requests.bridge = this
        if (savedInstanceState == null) handle(intent)
        setContent {
            val prefs by vm.settings.state.collectAsStateWithLifecycle()
            val dark = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            } || vm.privateMode
            val spaceAccent = vm.space(vm.activeSpace)?.theme.accent()
            ZenTheme(dark = dark, accent = spaceAccent ?: systemAccent()) {
                val haptics = LocalHapticFeedback.current
                CompositionLocalProvider(LocalHapticFeedback provides if (prefs.haptics) haptics else NoHaptics) {
                    BrowserScreen(vm, dark)
                    // Sign-in runs in the browser screen's sheet; the welcome screen steps aside meanwhile.
                    if (vm.showWelcome && vm.loginSession == null) WelcomeScreen(vm, dark)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        if (intent?.action == ACTION_NEW_PRIVATE_TAB) {
            vm.requestPrivateBrowsing()
            return
        }
        // Obtainium does the updating; without it, Settings → Updates explains how to set it up.
        if (intent?.action == ACTION_UPDATES) {
            if (!Updates.openObtainium(this)) vm.showSettings = true
            return
        }
        val text = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.dataString
            Intent.ACTION_WEB_SEARCH -> intent.getStringExtra("query")
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            else -> null
        }
        if (!text.isNullOrBlank()) vm.openIncoming(text)
    }

    override fun onStart() {
        super.onStart()
        vm.onAppReturned()
        vm.startSyncLoop()
        vm.checkForUpdates()
    }

    override fun onStop() {
        vm.stopSyncLoop()
        vm.saveLastSeen()
        super.onStop()
    }

    override fun requestPermissions(permissions: Array<String>, result: (Boolean) -> Unit) {
        // A page that asks again before the first answer would otherwise leave the first request waiting forever.
        permissionResult?.invoke(false)
        permissionResult = result
        permissionLauncher.launch(permissions)
    }

    override fun pickFiles(mimeTypes: Array<String>, multiple: Boolean, result: (List<Uri>) -> Unit) {
        singleFileResult?.invoke(emptyList())
        singleFileResult = result
        if (multiple) multiFileLauncher.launch(mimeTypes) else singleFileLauncher.launch(mimeTypes)
    }
}

const val ACTION_NEW_PRIVATE_TAB = "app.zen.android.action.NEW_PRIVATE_TAB"
const val ACTION_UPDATES = "app.zen.android.action.UPDATES"
