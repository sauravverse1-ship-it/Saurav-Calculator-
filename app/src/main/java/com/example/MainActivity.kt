package com.example

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.HapticType
import com.example.audio.SoundEffect
import com.example.data.CalculatorMode
import com.example.ui.CalculatorViewModel
import com.example.ui.OverlayType
import com.example.ui.animation.LocalAnimationIntensity
import com.example.ui.components.AetherTopBar
import com.example.ui.components.AmbientCalculatorBackground
import com.example.ui.components.AnimatedCalculatorDisplay
import com.example.ui.components.AnimatedToastOverlay
import com.example.ui.components.AnimeActionOverlay
import com.example.ui.components.QuickAccessFloatingToolbar
import com.example.ui.components.ScientificCalculatorKeypad
import com.example.ui.components.StandardCalculatorKeypad
import com.example.ui.modes.DateTimeModeView
import com.example.ui.modes.PercentageModeView
import com.example.ui.modes.ProgrammerModeView
import com.example.ui.modes.UnitConverterModeView
import com.example.ui.overlays.CalculationDetailsPopup
import com.example.ui.overlays.CalculationHistorySheet
import com.example.ui.overlays.CustomizationStudioOverlay
import com.example.ui.overlays.FloatingSettingsOverlay
import com.example.ui.overlays.HapticSettingsOverlay
import com.example.ui.overlays.InteractiveHelpOverlay
import com.example.ui.overlays.KeyboardShortcutsOverlay
import com.example.ui.overlays.MemoryFunctionsOverlay
import com.example.ui.overlays.NumberFormattingOverlay
import com.example.ui.overlays.ScientificFunctionsOverlay
import com.example.ui.overlays.SoundControlOverlay
import com.example.ui.overlays.ThemeCustomizationOverlay
import com.example.ui.theme.AetherTheme
import com.example.ui.theme.LocalAetherPalette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AetherCalculatorApp()
        }
    }
}

@Composable
fun AetherCalculatorApp(viewModel: CalculatorViewModel = viewModel()) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val primaryMemory by viewModel.primaryMemory.collectAsStateWithLifecycle()
    val memorySlots by viewModel.memorySlots.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val view = LocalView.current

    fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Aether Result", text))
        viewModel.soundManager.play(SoundEffect.COPY_CONFIRM)
        viewModel.hapticEngine.trigger(HapticType.CONFIRM)
        viewModel.showToast("Copied $text")
    }

    fun pasteFromClipboard() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
        if (!clipText.isNullOrBlank()) {
            viewModel.pasteExpression(clipText)
        } else {
            viewModel.showToast("Clipboard is empty", isError = true)
        }
    }

    AetherTheme(
        themeId = prefs.themeId,
        accentOverride = prefs.accentOverride
    ) {
        CompositionLocalProvider(LocalAnimationIntensity provides prefs.animationIntensity) {
        val palette = LocalAetherPalette.current

        // Sync system status bar icon contrast with active theme (dark vs Solar Poster light)
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = palette.isLight
                    isAppearanceLightNavigationBars = palette.isLight
                }
            }
        }

        // Back button closes toolbar or returns to Standard mode when in another mode
        if (state.toolbarExpanded) {
            BackHandler { viewModel.toggleToolbar() }
        } else if (state.mode != CalculatorMode.STANDARD && state.activeOverlay == OverlayType.NONE) {
            BackHandler { viewModel.setMode(CalculatorMode.STANDARD) }
        }

        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) {
            runCatching { focusRequester.requestFocus() }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown || state.activeOverlay != OverlayType.NONE) {
                        return@onPreviewKeyEvent false
                    }
                    when {
                        event.isCtrlPressed && event.key == Key.C -> {
                            copyToClipboard(state.displayValue); true
                        }
                        event.isCtrlPressed && event.key == Key.V -> {
                            pasteFromClipboard(); true
                        }
                        event.key == Key.Zero || event.key == Key.NumPad0 -> { viewModel.onDigit("0"); true }
                        event.key == Key.One || event.key == Key.NumPad1 -> { viewModel.onDigit("1"); true }
                        event.key == Key.Two || event.key == Key.NumPad2 -> { viewModel.onDigit("2"); true }
                        event.key == Key.Three || event.key == Key.NumPad3 -> { viewModel.onDigit("3"); true }
                        event.key == Key.Four || event.key == Key.NumPad4 -> { viewModel.onDigit("4"); true }
                        event.key == Key.Five || event.key == Key.NumPad5 -> {
                            if (event.isShiftPressed && event.key == Key.Five) viewModel.onPercent()
                            else viewModel.onDigit("5")
                            true
                        }
                        event.key == Key.Six || event.key == Key.NumPad6 -> {
                            if (event.isShiftPressed && event.key == Key.Six) viewModel.onOperator("^")
                            else viewModel.onDigit("6")
                            true
                        }
                        event.key == Key.Seven || event.key == Key.NumPad7 -> { viewModel.onDigit("7"); true }
                        event.key == Key.Eight || event.key == Key.NumPad8 -> {
                            if (event.isShiftPressed && event.key == Key.Eight) viewModel.onOperator("×")
                            else viewModel.onDigit("8")
                            true
                        }
                        event.key == Key.Nine || event.key == Key.NumPad9 -> {
                            if (event.isShiftPressed && event.key == Key.Nine) viewModel.onExplicitParen("(")
                            else viewModel.onDigit("9")
                            true
                        }
                        event.key == Key.Period || event.key == Key.NumPadDot -> { viewModel.onDecimal(); true }
                        event.key == Key.Plus || event.key == Key.NumPadAdd -> { viewModel.onOperator("+"); true }
                        event.key == Key.Minus || event.key == Key.NumPadSubtract -> { viewModel.onOperator("−"); true }
                        event.key == Key.Multiply || event.key == Key.NumPadMultiply -> { viewModel.onOperator("×"); true }
                        event.key == Key.Slash || event.key == Key.NumPadDivide -> { viewModel.onOperator("÷"); true }
                        event.key == Key.Equals -> {
                            if (event.isShiftPressed) viewModel.onOperator("+") else viewModel.onEquals()
                            true
                        }
                        event.key == Key.Enter || event.key == Key.NumPadEnter -> { viewModel.onEquals(); true }
                        event.key == Key.Backspace -> { viewModel.onBackspace(); true }
                        event.key == Key.Escape || event.key == Key.C -> { viewModel.onClear(); true }
                        else -> false
                    }
                },
            contentAlignment = Alignment.TopCenter
        ) {
            // 60 FPS Anime Atmospheric Background Canvas
            AmbientCalculatorBackground(
                enabled = prefs.backgroundEffectsEnabled,
                resultPulseNonce = state.resultRevealNonce,
                atmosphere = prefs.themeId.atmosphere,
                comboCount = state.comboCount,
                animationIntensity = prefs.animationIntensity
            )

            // Main Adaptive Content Column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                AetherTopBar(
                    currentMode = state.mode,
                    soundEnabled = prefs.soundEnabled,
                    toolbarExpanded = state.toolbarExpanded,
                    onHistoryClick = { viewModel.openOverlay(OverlayType.HISTORY_SHEET) },
                    onModePillClick = { viewModel.toggleToolbar() },
                    onSoundToggleClick = {
                        val next = !prefs.soundEnabled
                        viewModel.updatePreferences(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) {
                            it.copy(soundEnabled = next)
                        }
                        viewModel.showToast(if (next) "Sound enabled" else "Sound muted")
                    },
                    onSettingsClick = { viewModel.openOverlay(OverlayType.FLOATING_SETTINGS) }
                )

                // Animated Mode Stage with snappy Sakuga spring & subtle zoom
                AnimatedContent(
                    targetState = state.mode,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                            scaleIn(spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow), initialScale = 0.94f) +
                            slideInHorizontally(spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)) { it / 5 }) togetherWith
                            (fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                                scaleOut(targetScale = 0.96f) +
                                slideOutHorizontally { -it / 5 })
                    },
                    modifier = Modifier.weight(1f),
                    label = "modeStage"
                ) { activeMode ->
                    when (activeMode) {
                        CalculatorMode.STANDARD -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                AnimatedCalculatorDisplay(
                                    state = state,
                                    prefs = prefs,
                                    hasMemory = primaryMemory != null || memorySlots.isNotEmpty(),
                                    onCopyResult = { copyToClipboard(state.displayValue) },
                                    onOpenDetails = { viewModel.openOverlay(OverlayType.CALCULATION_DETAILS) },
                                    onOpenMemory = { viewModel.openOverlay(OverlayType.MEMORY_PANEL) },
                                    onDismissCopyHint = { viewModel.dismissCopyHintForever() },
                                    onSwipeBackspace = { viewModel.onBackspace() },
                                    modifier = Modifier.weight(1f)
                                )
                                StandardCalculatorKeypad(
                                    state = state,
                                    prefs = prefs,
                                    hasMemory = primaryMemory != null || memorySlots.isNotEmpty(),
                                    onDigit = viewModel::onDigit,
                                    onDecimal = viewModel::onDecimal,
                                    onOperator = viewModel::onOperator,
                                    onPercent = viewModel::onPercent,
                                    onToggleSign = viewModel::onToggleSign,
                                    onClear = viewModel::onClear,
                                    onBackspace = viewModel::onBackspace,
                                    onEquals = viewModel::onEquals,
                                    onSmartParen = viewModel::onSmartParenthesis,
                                    onOpenScientificOverlay = { viewModel.openOverlay(OverlayType.SCIENTIFIC_DRAWER) },
                                    onOpenMemoryOverlay = { viewModel.openOverlay(OverlayType.MEMORY_PANEL) },
                                    onOpenStudio = { viewModel.openOverlay(OverlayType.CUSTOMIZATION_STUDIO) },
                                    onOpenShortcuts = { viewModel.openOverlay(OverlayType.KEYBOARD_SHORTCUTS) },
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                        }

                        CalculatorMode.SCIENTIFIC -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                AnimatedCalculatorDisplay(
                                    state = state,
                                    prefs = prefs,
                                    hasMemory = primaryMemory != null || memorySlots.isNotEmpty(),
                                    onCopyResult = { copyToClipboard(state.displayValue) },
                                    onOpenDetails = { viewModel.openOverlay(OverlayType.CALCULATION_DETAILS) },
                                    onOpenMemory = { viewModel.openOverlay(OverlayType.MEMORY_PANEL) },
                                    onDismissCopyHint = { viewModel.dismissCopyHintForever() },
                                    onSwipeBackspace = { viewModel.onBackspace() },
                                    modifier = Modifier.weight(1f)
                                )
                                ScientificCalculatorKeypad(
                                    state = state,
                                    prefs = prefs,
                                    onDigit = viewModel::onDigit,
                                    onDecimal = viewModel::onDecimal,
                                    onOperator = viewModel::onOperator,
                                    onPercent = viewModel::onPercent,
                                    onToggleSign = viewModel::onToggleSign,
                                    onClear = viewModel::onClear,
                                    onBackspace = viewModel::onBackspace,
                                    onEquals = viewModel::onEquals,
                                    onSciFunction = viewModel::onScientificFunction,
                                    onExplicitParen = viewModel::onExplicitParen,
                                    onToggleInverse = viewModel::onToggleInverseTrig,
                                    onToggleAngleUnit = viewModel::onToggleAngleUnit,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }
                        }

                        CalculatorMode.PROGRAMMER -> {
                            ProgrammerModeView(
                                prefs = prefs,
                                onFeedback = { sound, haptic ->
                                    viewModel.soundManager.play(sound)
                                    viewModel.hapticEngine.trigger(haptic)
                                },
                                onCopy = ::copyToClipboard
                            )
                        }

                        CalculatorMode.PERCENTAGE -> {
                            PercentageModeView(
                                prefs = prefs,
                                onFeedback = { sound, haptic ->
                                    viewModel.soundManager.play(sound)
                                    viewModel.hapticEngine.trigger(haptic)
                                },
                                onCopy = ::copyToClipboard
                            )
                        }

                        CalculatorMode.UNITS -> {
                            UnitConverterModeView(
                                prefs = prefs,
                                onFeedback = { sound, haptic ->
                                    viewModel.soundManager.play(sound)
                                    viewModel.hapticEngine.trigger(haptic)
                                },
                                onCopy = ::copyToClipboard
                            )
                        }

                        CalculatorMode.DATE_TIME -> {
                            DateTimeModeView(
                                prefs = prefs,
                                onFeedback = { sound, haptic ->
                                    viewModel.soundManager.play(sound)
                                    viewModel.hapticEngine.trigger(haptic)
                                },
                                onCopy = ::copyToClipboard
                            )
                        }
                    }
                }
            }

            // Overlay #11: Quick-Access Floating Toolbar
            QuickAccessFloatingToolbar(
                visible = state.toolbarExpanded,
                currentMode = state.mode,
                onSelectMode = viewModel::setMode,
                onOpenOverlay = viewModel::openOverlay,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .statusBarsPadding()
                    .padding(top = 66.dp)
            )

            // Overlay #1: Floating Settings Control Center
            FloatingSettingsOverlay(
                visible = state.activeOverlay == OverlayType.FLOATING_SETTINGS,
                prefs = prefs,
                onDismiss = viewModel::closeOverlay,
                onOpenOverlay = viewModel::openOverlay,
                onCopyDeveloperEmail = ::copyToClipboard,
                onUpdatePrefs = viewModel::updatePreferences
            )

            // Overlay #2: Calculation History Bottom Sheet
            CalculationHistorySheet(
                visible = state.activeOverlay == OverlayType.HISTORY_SHEET,
                history = history,
                searchQuery = state.historySearchQuery,
                onSearchChange = viewModel::setHistorySearch,
                onDismiss = viewModel::closeOverlay,
                onReuseExpression = { viewModel.reuseHistoryItem(it, useResultOnly = false) },
                onReuseResult = { viewModel.reuseHistoryItem(it, useResultOnly = true) },
                onCopyResult = { copyToClipboard(it) },
                onDeleteItem = viewModel::deleteHistoryItem,
                onClearAll = viewModel::clearAllHistory
            )

            // Overlay #3: Scientific Functions Overlay
            ScientificFunctionsOverlay(
                visible = state.activeOverlay == OverlayType.SCIENTIFIC_DRAWER,
                state = state,
                prefs = prefs,
                onDismiss = viewModel::closeOverlay,
                onSciFunction = viewModel::onScientificFunction,
                onOperator = viewModel::onOperator,
                onExplicitParen = viewModel::onExplicitParen,
                onToggleInverse = viewModel::onToggleInverseTrig,
                onToggleAngleUnit = viewModel::onToggleAngleUnit
            )

            // Overlay #4: Theme Customization Panel
            ThemeCustomizationOverlay(
                visible = state.activeOverlay == OverlayType.THEME_PANEL,
                prefs = prefs,
                onDismiss = viewModel::closeOverlay,
                onUpdatePrefs = viewModel::updatePreferences
            )

            // Overlay #5: Sound Control Panel
            SoundControlOverlay(
                visible = state.activeOverlay == OverlayType.SOUND_PANEL,
                prefs = prefs,
                onDismiss = viewModel::closeOverlay,
                onPreviewProfile = viewModel::previewSoundProfile,
                onUpdatePrefs = viewModel::updatePreferences
            )

            // Overlay #6: Haptic Settings Panel
            HapticSettingsOverlay(
                visible = state.activeOverlay == OverlayType.HAPTIC_PANEL,
                prefs = prefs,
                onDismiss = viewModel::closeOverlay,
                onTestHaptic = viewModel::testHaptic,
                onUpdatePrefs = viewModel::updatePreferences
            )

            // Overlay #7: Number Formatting Panel
            NumberFormattingOverlay(
                visible = state.activeOverlay == OverlayType.FORMATTING_PANEL,
                prefs = prefs,
                onDismiss = viewModel::closeOverlay,
                onUpdatePrefs = viewModel::updatePreferences
            )

            // Overlay #8: Memory Functions Panel
            MemoryFunctionsOverlay(
                visible = state.activeOverlay == OverlayType.MEMORY_PANEL,
                primaryMemory = primaryMemory,
                memorySlots = memorySlots,
                onDismiss = viewModel::closeOverlay,
                onMC = viewModel::memoryClear,
                onMR = { viewModel.memoryRecall() },
                onMPlus = { viewModel.memoryAdd(subtract = false) },
                onMMinus = { viewModel.memoryAdd(subtract = true) },
                onMS = viewModel::memoryStore,
                onSaveNamedSlot = viewModel::saveNamedMemorySlot,
                onRecallSlot = { viewModel.memoryRecall(it) },
                onDeleteSlot = viewModel::deleteMemorySlot
            )

            // Overlay #9: Keyboard Shortcuts Overlay
            KeyboardShortcutsOverlay(
                visible = state.activeOverlay == OverlayType.KEYBOARD_SHORTCUTS,
                onDismiss = viewModel::closeOverlay
            )

            // Overlay #10: Calculation Details Popup
            CalculationDetailsPopup(
                visible = state.activeOverlay == OverlayType.CALCULATION_DETAILS,
                state = state,
                onDismiss = viewModel::closeOverlay,
                onCopyText = ::copyToClipboard,
                onPasteFromClipboard = ::pasteFromClipboard
            )

            // Overlay #13: Full-Screen Customization Studio
            CustomizationStudioOverlay(
                visible = state.activeOverlay == OverlayType.CUSTOMIZATION_STUDIO,
                prefs = prefs,
                onDismiss = viewModel::closeOverlay,
                onPreviewSound = viewModel::previewSoundProfile,
                onTestHaptic = viewModel::testHaptic,
                onUpdatePrefs = viewModel::updatePreferences
            )

            // Overlay #14: Interactive Help / Gesture Tutorial
            InteractiveHelpOverlay(
                visible = state.activeOverlay == OverlayType.HELP_TUTORIAL,
                onDismiss = viewModel::closeOverlay
            )

            // Non-blocking full-screen Sakuga VFX Overlay (Equals Ultimates, Clear wipes, Error glitches, Theme transformation wave)
            if (prefs.backgroundEffectsEnabled) {
                AnimeActionOverlay(
                    resultRevealNonce = state.resultRevealNonce,
                    clearSweepNonce = state.clearSweepNonce,
                    errorShakeNonce = state.errorShakeNonce,
                    themeSwitchNonce = state.themeSwitchNonce,
                    comboCount = state.comboCount,
                    animationIntensity = prefs.animationIntensity,
                    impactFlashEnabled = prefs.impactFlashEnabled,
                    atmosphere = prefs.themeId.atmosphere
                )
            }

            // Overlay #12: Animated Floating Confirmation Toast (always topmost z-index)
            AnimatedToastOverlay(
                toast = state.toast,
                onDismiss = viewModel::dismissToast,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 62.dp)
            )
        }
        }
    }
}
