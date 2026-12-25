package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLaunchResult
import com.example.ui.DesktopViewModel
import com.example.ui.screens.DesktopModeScreen
import com.example.ui.screens.PhoneModeScreen
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.Win11DesktopTheme
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_EXIT_PC_MODE = "extra_exit_pc_mode"
    }

    private val viewModel: DesktopViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // Notification permission result is optional; PC Mode works regardless.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleExitIntent(intent)

        setContent {
            Win11DesktopTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val explorerState by viewModel.explorerState.collectAsStateWithLifecycle()
                val recycleEntries by viewModel.recycleBinEntries.collectAsStateWithLifecycle()

                // Real orientation & immersive bar switching between PC Mode and Phone Mode
                LaunchedEffect(state.isPcMode, state.rotationLocked, state.isPrefsLoaded) {
                    if (!state.isPrefsLoaded) return@LaunchedEffect
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    if (state.isPcMode) {
                        requestNotificationPermissionIfNeeded()
                        requestedOrientation = if (state.rotationLocked) {
                            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        }
                        controller.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        controller.hide(WindowInsetsCompat.Type.statusBars())
                    } else {
                        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        controller.show(WindowInsetsCompat.Type.statusBars())
                        controller.isAppearanceLightStatusBars = false
                        controller.isAppearanceLightNavigationBars = false
                    }
                }

                Crossfade(
                    targetState = state.isPcMode,
                    animationSpec = tween(durationMillis = 220),
                    label = "mode_switch",
                ) { pcMode ->
                    if (pcMode) {
                        DesktopModeScreen(
                            state = state,
                            explorerState = explorerState,
                            recycleEntries = recycleEntries,
                            viewModel = viewModel,
                        )
                    } else {
                        PhoneModeScreen(
                            state = state,
                            onTogglePcMode = viewModel::setPcMode,
                            onOpenPermissionSettings = viewModel::openPermissionSettings,
                            onRefreshPermissions = viewModel::refreshPermissions,
                            onOpenDeveloperOptions = viewModel::openDeveloperOptions,
                            onLaunchApp = viewModel::launchInstalledApp,
                        )
                    }
                }

                // Honest External App Launch Feedback Dialog (available in both Phone & PC Mode)
                when (val feedback = state.launchFeedback) {
                    is AppLaunchResult.Launched -> if (feedback.showGuidance) {
                        AlertDialog(
                            onDismissRequest = viewModel::dismissLaunchFeedback,
                            containerColor = WinSurfaceElevated,
                            title = {
                                Text(
                                    text = "${feedback.modeUsed} Info",
                                    color = WinTextPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            },
                            text = {
                                Text(
                                    text = feedback.noteBn,
                                    color = WinTextSecondary,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    viewModel.dismissLaunchFeedback()
                                    viewModel.openDeveloperOptions()
                                }) {
                                    Text("Developer Options", color = WinAccentCyan)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = viewModel::dismissLaunchFeedback) {
                                    Text("OK", color = WinTextPrimary)
                                }
                            },
                        )
                    }
                    is AppLaunchResult.Failed -> {
                        AlertDialog(
                            onDismissRequest = viewModel::dismissLaunchFeedback,
                            containerColor = WinSurfaceElevated,
                            title = { Text("Cannot Launch App", color = WinTextPrimary) },
                            text = {
                                Text(
                                    text = feedback.reasonBn,
                                    color = WinTextSecondary,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = viewModel::dismissLaunchFeedback) {
                                    Text("OK", color = WinAccentCyan)
                                }
                            },
                        )
                    }
                    null -> Unit
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleExitIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeRefresh()
    }

    private fun handleExitIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_EXIT_PC_MODE, false) == true) {
            intent.removeExtra(EXTRA_EXIT_PC_MODE)
            viewModel.setPcMode(false)
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
