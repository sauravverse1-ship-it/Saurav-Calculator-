package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.HapticType
import com.example.audio.SoundEffect
import com.example.audio.SoundManager
import com.example.data.CalcThemeId
import com.example.data.CalculatorMode
import com.example.data.CalculatorPreferences
import com.example.data.SoundProfile
import com.example.data.HapticIntensity
import com.example.data.local.AetherDatabase
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.HistoryRepository
import com.example.data.local.MemorySlot
import com.example.data.local.PreferencesRepository
import com.example.domain.math.MathEngine
import com.example.domain.math.MathResult
import com.example.domain.math.NumberFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.UUID

enum class OverlayType {
    NONE,
    FLOATING_SETTINGS,
    HISTORY_SHEET,
    SCIENTIFIC_DRAWER,
    THEME_PANEL,
    SOUND_PANEL,
    HAPTIC_PANEL,
    FORMATTING_PANEL,
    MEMORY_PANEL,
    KEYBOARD_SHORTCUTS,
    CALCULATION_DETAILS,
    CUSTOMIZATION_STUDIO,
    HELP_TUTORIAL
}

data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val isError: Boolean = false
)

data class CalculatorUiState(
    val mode: CalculatorMode = CalculatorMode.STANDARD,
    val expression: String = "",
    val solvedExpression: String = "",
    val displayValue: String = "0",
    val livePreview: String = "",
    val rawResult: BigDecimal = BigDecimal.ZERO,
    val justEvaluated: Boolean = false,
    val isInverseTrig: Boolean = false,
    val errorMessage: String? = null,
    val errorShakeNonce: Int = 0,
    val resultRevealNonce: Int = 0,
    val clearSweepNonce: Int = 0,
    val themeSwitchNonce: Int = 0,
    val comboCount: Int = 0,
    val activeOverlay: OverlayType = OverlayType.NONE,
    val toolbarExpanded: Boolean = false,
    val toast: ToastMessage? = null,
    val historySearchQuery: String = "",
    val lastKeyPressed: String = ""
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val historyRepo = HistoryRepository(AetherDatabase.getInstance(application).historyDao())

    val soundManager = SoundManager(application)
    val hapticEngine = HapticEngine(application)

    val preferences: StateFlow<CalculatorPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CalculatorPreferences()
    )

    val history: StateFlow<List<CalculationHistoryEntity>> = historyRepo.history.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val primaryMemory: StateFlow<String?> = prefsRepo.memoryPrimaryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val memorySlots: StateFlow<List<MemorySlot>> = prefsRepo.memorySlotsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var comboDecayJob: Job? = null
    private var lastTapMs: Long = 0L
    private var lastObservedThemeId: CalcThemeId? = null

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                soundManager.updatePreferences(prefs)
                hapticEngine.updatePreferences(prefs)
                reformatCurrentDisplay(prefs)
                val prevTheme = lastObservedThemeId
                if (prevTheme != null && prevTheme != prefs.themeId) {
                    _uiState.update { it.copy(themeSwitchNonce = it.themeSwitchNonce + 1) }
                }
                lastObservedThemeId = prefs.themeId
            }
        }
    }

    private fun registerComboHit() {
        val now = System.currentTimeMillis()
        val isStreak = (now - lastTapMs) <= 1250L
        lastTapMs = now
        _uiState.update { state ->
            val nextCombo = if (isStreak) (state.comboCount + 1).coerceAtMost(99) else 1
            state.copy(comboCount = nextCombo)
        }
        comboDecayJob?.cancel()
        comboDecayJob = viewModelScope.launch {
            delay(1900L)
            _uiState.update { it.copy(comboCount = 0) }
        }
    }

    private fun dischargeComboAfterUltimate() {
        comboDecayJob?.cancel()
        comboDecayJob = viewModelScope.launch {
            delay(680L)
            _uiState.update { it.copy(comboCount = 0) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }

    // --- PREFERENCES ---

    fun updatePreferences(
        sound: SoundEffect = SoundEffect.TOGGLE_SWITCH,
        haptic: HapticType = HapticType.LIGHT,
        transform: (CalculatorPreferences) -> CalculatorPreferences
    ) {
        soundManager.play(sound)
        hapticEngine.trigger(haptic)
        viewModelScope.launch {
            prefsRepo.updatePreferences(transform)
        }
    }

    fun previewSoundProfile(profile: SoundProfile) {
        soundManager.play(SoundEffect.EQUALS, profileOverride = profile)
        hapticEngine.trigger(HapticType.MEDIUM)
    }

    fun testHaptic(type: HapticType, intensity: HapticIntensity? = null) {
        hapticEngine.trigger(type, intensityOverride = intensity)
        soundManager.play(
            when (type) {
                HapticType.LIGHT -> SoundEffect.DIGIT_TAP
                HapticType.MEDIUM -> SoundEffect.OPERATOR
                HapticType.CONFIRM -> SoundEffect.COPY_CONFIRM
                HapticType.ERROR -> SoundEffect.ERROR
            }
        )
    }

    fun dismissCopyHintForever() {
        soundManager.play(SoundEffect.TOGGLE_SWITCH)
        hapticEngine.trigger(HapticType.LIGHT)
        viewModelScope.launch {
            prefsRepo.updatePreferences { it.copy(showCopyHint = false) }
        }
    }

    // --- NAVIGATION & OVERLAYS ---

    fun setMode(mode: CalculatorMode) {
        if (_uiState.value.mode == mode) {
            _uiState.update { it.copy(toolbarExpanded = false) }
            return
        }
        soundManager.play(SoundEffect.NAVIGATION)
        hapticEngine.trigger(HapticType.MEDIUM)
        _uiState.update { it.copy(mode = mode, toolbarExpanded = false) }
    }

    fun toggleToolbar() {
        val expanding = !_uiState.value.toolbarExpanded
        soundManager.play(if (expanding) SoundEffect.MODAL_OPEN else SoundEffect.MODAL_CLOSE)
        hapticEngine.trigger(HapticType.LIGHT)
        _uiState.update { it.copy(toolbarExpanded = expanding) }
    }

    fun openOverlay(overlay: OverlayType) {
        if (_uiState.value.activeOverlay == overlay) return
        soundManager.play(SoundEffect.MODAL_OPEN)
        hapticEngine.trigger(HapticType.MEDIUM)
        _uiState.update { it.copy(activeOverlay = overlay, toolbarExpanded = false) }
    }

    fun closeOverlay() {
        if (_uiState.value.activeOverlay == OverlayType.NONE) return
        soundManager.play(SoundEffect.MODAL_CLOSE)
        hapticEngine.trigger(HapticType.LIGHT)
        _uiState.update { it.copy(activeOverlay = OverlayType.NONE) }
    }

    fun showToast(message: String, isError: Boolean = false) {
        toastJob?.cancel()
        _uiState.update { it.copy(toast = ToastMessage(text = message, isError = isError)) }
        toastJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { it.copy(toast = null) }
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        _uiState.update { it.copy(toast = null) }
    }

    // --- CORE CALCULATOR ACTIONS ---

    fun onDigit(digit: String) {
        val pitch = digit.toIntOrNull() ?: 5
        soundManager.play(SoundEffect.DIGIT_TAP, pitchVariant = pitch)
        hapticEngine.trigger(HapticType.LIGHT)
        registerComboHit()

        _uiState.update { state ->
            val nextExpr = if (state.justEvaluated || state.errorMessage != null) {
                digit
            } else if (state.expression == "0") {
                digit
            } else {
                state.expression + digit
            }
            computeLiveState(
                state.copy(
                    expression = nextExpr,
                    solvedExpression = if (state.justEvaluated) "" else state.solvedExpression,
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = digit
                )
            )
        }
    }

    fun onDecimal() {
        soundManager.play(SoundEffect.DIGIT_TAP, pitchVariant = 2)
        hapticEngine.trigger(HapticType.LIGHT)

        _uiState.update { state ->
            val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            // Prevent double decimal in current number segment
            val lastNumber = base.takeLastWhile { it.isDigit() || it == '.' }
            if (lastNumber.contains('.')) return@update state
            val nextExpr = if (base.isEmpty() || !base.last().isDigit()) {
                base + "0."
            } else {
                base + "."
            }
            computeLiveState(
                state.copy(
                    expression = nextExpr,
                    solvedExpression = if (state.justEvaluated) "" else state.solvedExpression,
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = "."
                )
            )
        }
    }

    fun onOperator(op: String) {
        soundManager.play(SoundEffect.OPERATOR)
        hapticEngine.trigger(HapticType.MEDIUM)
        registerComboHit()

        _uiState.update { state ->
            val operators = setOf('+', '−', '×', '÷', '^', '-', '*', '/')
            val base = when {
                state.errorMessage != null -> "0"
                state.justEvaluated -> NumberFormatter.formatPlainNumber(state.rawResult)
                state.expression.isEmpty() -> if (op == "−") "" else "0"
                else -> state.expression
            }

            val nextExpr = if (base.isNotEmpty() && base.last() in operators) {
                if (op == "−" && base.last() in setOf('×', '÷', '^')) {
                    base + op
                } else {
                    base.dropLast(1) + op
                }
            } else {
                base + op
            }

            computeLiveState(
                state.copy(
                    expression = nextExpr,
                    solvedExpression = "",
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = op
                )
            )
        }
    }

    fun onPercent() {
        soundManager.play(SoundEffect.OPERATOR)
        hapticEngine.trigger(HapticType.MEDIUM)

        _uiState.update { state ->
            val base = if (state.justEvaluated) {
                NumberFormatter.formatPlainNumber(state.rawResult)
            } else {
                state.expression
            }
            if (base.isEmpty()) return@update state
            val nextExpr = base + "%"
            computeLiveState(
                state.copy(
                    expression = nextExpr,
                    solvedExpression = "",
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = "%"
                )
            )
        }
    }

    fun onToggleSign() {
        soundManager.play(SoundEffect.OPERATOR)
        hapticEngine.trigger(HapticType.MEDIUM)

        _uiState.update { state ->
            if (state.justEvaluated && state.errorMessage == null) {
                val negated = state.rawResult.negate()
                val prefs = preferences.value
                val formatted = formatWithPrefs(negated, prefs)
                return@update state.copy(
                    rawResult = negated,
                    displayValue = formatted,
                    expression = NumberFormatter.formatPlainNumber(negated),
                    solvedExpression = "",
                    lastKeyPressed = "+/-"
                )
            }
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update computeLiveState(state.copy(expression = "−", lastKeyPressed = "+/-"))
            }
            val nextExpr = if (expr.startsWith("−") || expr.startsWith("-")) {
                expr.drop(1)
            } else if (expr.all { it.isDigit() || it == '.' }) {
                "−$expr"
            } else {
                "−($expr)"
            }
            computeLiveState(
                state.copy(
                    expression = nextExpr,
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = "+/-"
                )
            )
        }
    }

    fun onSmartParenthesis() {
        soundManager.play(SoundEffect.OPERATOR)
        hapticEngine.trigger(HapticType.LIGHT)

        _uiState.update { state ->
            val expr = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            val opens = expr.count { it == '(' }
            val closes = expr.count { it == ')' }
            val last = expr.lastOrNull()
            val insertClose = opens > closes && last != null &&
                (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%')
            val nextExpr = expr + if (insertClose) ")" else "("
            computeLiveState(
                state.copy(
                    expression = nextExpr,
                    solvedExpression = "",
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = "()"
                )
            )
        }
    }

    fun onExplicitParen(paren: String) {
        soundManager.play(SoundEffect.OPERATOR)
        hapticEngine.trigger(HapticType.LIGHT)
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.errorMessage != null) "" else state.expression
            computeLiveState(
                state.copy(
                    expression = base + paren,
                    solvedExpression = "",
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = paren
                )
            )
        }
    }

    fun onScientificFunction(token: String) {
        soundManager.play(SoundEffect.OPERATOR)
        hapticEngine.trigger(HapticType.MEDIUM)
        registerComboHit()

        _uiState.update { state ->
            val base = when {
                state.errorMessage != null -> ""
                state.justEvaluated -> {
                    val ans = NumberFormatter.formatPlainNumber(state.rawResult)
                    when (token) {
                        "²", "³", "!", "^", "⁻¹" -> ans + token
                        "π", "e" -> token
                        else -> "$token($ans)"
                    }
                }
                else -> {
                    when (token) {
                        "²", "³", "!", "^", "⁻¹" -> (if (state.expression.isEmpty()) "0" else state.expression) + token
                        "π", "e" -> state.expression + token
                        else -> state.expression + "$token("
                    }
                }
            }
            computeLiveState(
                state.copy(
                    expression = base,
                    solvedExpression = "",
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = token
                )
            )
        }
    }

    fun onToggleInverseTrig() {
        soundManager.play(SoundEffect.TOGGLE_SWITCH)
        hapticEngine.trigger(HapticType.LIGHT)
        _uiState.update { it.copy(isInverseTrig = !it.isInverseTrig) }
    }

    fun onToggleAngleUnit() {
        val nextRad = !preferences.value.useRadians
        updatePreferences(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) {
            it.copy(useRadians = nextRad)
        }
        // Recalculate live preview for new angle mode
        _uiState.update { computeLiveState(it, useRadiansOverride = nextRad) }
    }

    fun onClear() {
        soundManager.play(SoundEffect.CLEAR_DELETE)
        hapticEngine.trigger(HapticType.MEDIUM)
        comboDecayJob?.cancel()
        _uiState.update { state ->
            state.copy(
                expression = "",
                solvedExpression = "",
                displayValue = "0",
                livePreview = "",
                rawResult = BigDecimal.ZERO,
                justEvaluated = false,
                errorMessage = null,
                comboCount = 0,
                clearSweepNonce = state.clearSweepNonce + 1,
                lastKeyPressed = "C"
            )
        }
    }

    fun onBackspace() {
        soundManager.play(SoundEffect.CLEAR_DELETE)
        hapticEngine.trigger(HapticType.LIGHT)

        _uiState.update { state ->
            if (state.justEvaluated || state.errorMessage != null) {
                return@update state.copy(
                    expression = "",
                    solvedExpression = "",
                    displayValue = "0",
                    livePreview = "",
                    justEvaluated = false,
                    errorMessage = null,
                    lastKeyPressed = "⌫"
                )
            }
            if (state.expression.isEmpty()) return@update state
            // Smart delete trailing function token like "sin(" or "sqrt("
            val funcSuffixes = listOf("asin(", "acos(", "atan(", "sinh(", "cosh(", "tanh(", "sqrt(", "cbrt(", "sin(", "cos(", "tan(", "log(", "abs(", "exp(", "ln(")
            val matchedSuffix = funcSuffixes.firstOrNull { state.expression.endsWith(it) }
            val nextExpr = if (matchedSuffix != null) {
                state.expression.dropLast(matchedSuffix.length)
            } else {
                state.expression.dropLast(1)
            }
            if (nextExpr.isEmpty()) {
                state.copy(
                    expression = "",
                    displayValue = "0",
                    livePreview = "",
                    rawResult = BigDecimal.ZERO,
                    errorMessage = null,
                    lastKeyPressed = "⌫"
                )
            } else {
                computeLiveState(state.copy(expression = nextExpr, errorMessage = null, lastKeyPressed = "⌫"))
            }
        }
    }

    fun onEquals() {
        val state = _uiState.value
        val prefs = preferences.value
        val exprToEval = state.expression.ifBlank {
            if (state.justEvaluated) return else "0"
        }

        when (val result = MathEngine.evaluate(exprToEval, useRadians = prefs.useRadians, autoCloseParens = true)) {
            is MathResult.Success -> {
                soundManager.play(SoundEffect.EQUALS)
                hapticEngine.trigger(HapticType.CONFIRM)

                val formatted = formatWithPrefs(result.value, prefs)
                val rawPlain = NumberFormatter.formatPlainNumber(result.value)
                val prettyExpr = NumberFormatter.formatExpressionForDisplay(exprToEval, prefs.groupingStyle)

                _uiState.update {
                    it.copy(
                        solvedExpression = prettyExpr,
                        expression = rawPlain,
                        displayValue = formatted,
                        livePreview = "",
                        rawResult = result.value,
                        justEvaluated = true,
                        errorMessage = null,
                        resultRevealNonce = it.resultRevealNonce + 1,
                        lastKeyPressed = "="
                    )
                }
                dischargeComboAfterUltimate()

                // Save to local Room history if expression had an operation or function
                val hasOp = exprToEval.any { ch -> ch in setOf('+', '−', '-', '×', '*', '÷', '/', '^', '%', '!', '√', '∛', '(') } ||
                    exprToEval.any { it.isLetter() }
                if (hasOp) {
                    viewModelScope.launch {
                        historyRepo.saveCalculation(
                            expression = prettyExpr,
                            formattedResult = formatted,
                            rawResult = rawPlain,
                            modeName = state.mode.displayName
                        )
                    }
                }
            }

            is MathResult.Error -> {
                soundManager.play(SoundEffect.ERROR)
                hapticEngine.trigger(HapticType.ERROR)
                _uiState.update {
                    it.copy(
                        errorMessage = result.message,
                        errorShakeNonce = it.errorShakeNonce + 1,
                        lastKeyPressed = "="
                    )
                }
                showToast(result.message, isError = true)
            }
        }
    }

    // --- CLIPBOARD & REUSE ---

    fun onCopyResultConfirmed() {
        soundManager.play(SoundEffect.COPY_CONFIRM)
        hapticEngine.trigger(HapticType.CONFIRM)
        showToast("Copied ${_uiState.value.displayValue}")
    }

    fun pasteExpression(rawText: String) {
        val cleaned = rawText.trim().replace(",", "").replace(" ", "")
        if (cleaned.isEmpty()) return
        soundManager.play(SoundEffect.HISTORY_TAP)
        hapticEngine.trigger(HapticType.MEDIUM)
        _uiState.update { state ->
            val nextExpr = if (state.justEvaluated || state.errorMessage != null) cleaned else state.expression + cleaned
            computeLiveState(state.copy(expression = nextExpr, justEvaluated = false, errorMessage = null))
        }
        showToast("Pasted into expression")
    }

    fun reuseHistoryItem(item: CalculationHistoryEntity, useResultOnly: Boolean) {
        soundManager.play(SoundEffect.HISTORY_TAP)
        hapticEngine.trigger(HapticType.MEDIUM)
        val prefs = preferences.value
        val nextText = if (useResultOnly) item.rawResult else item.expression.replace(",", "").replace(" ", "")
        _uiState.update { state ->
            computeLiveState(
                state.copy(
                    expression = nextText,
                    solvedExpression = "",
                    justEvaluated = false,
                    errorMessage = null,
                    activeOverlay = OverlayType.NONE
                ),
                useRadiansOverride = prefs.useRadians
            )
        }
        showToast(if (useResultOnly) "Loaded result ${item.result}" else "Loaded expression")
    }

    fun deleteHistoryItem(id: Long) {
        soundManager.play(SoundEffect.CLEAR_DELETE)
        hapticEngine.trigger(HapticType.LIGHT)
        viewModelScope.launch { historyRepo.deleteItem(id) }
    }

    fun clearAllHistory() {
        soundManager.play(SoundEffect.CLEAR_DELETE)
        hapticEngine.trigger(HapticType.MEDIUM)
        viewModelScope.launch { historyRepo.clearAll() }
        showToast("Calculation history cleared")
    }

    fun setHistorySearch(query: String) {
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    // --- MEMORY OPERATIONS ---

    private fun currentNumericValue(): BigDecimal {
        val state = _uiState.value
        if (state.justEvaluated) return state.rawResult
        val eval = MathEngine.evaluate(state.expression, preferences.value.useRadians, autoCloseParens = true)
        return if (eval is MathResult.Success) eval.value else state.rawResult
    }

    fun memoryClear() {
        soundManager.play(SoundEffect.CLEAR_DELETE)
        hapticEngine.trigger(HapticType.MEDIUM)
        viewModelScope.launch { prefsRepo.savePrimaryMemory(null) }
        showToast("Memory cleared")
    }

    fun memoryStore() {
        val value = currentNumericValue()
        val plain = NumberFormatter.formatPlainNumber(value)
        soundManager.play(SoundEffect.MEMORY_ACTION)
        hapticEngine.trigger(HapticType.CONFIRM)
        viewModelScope.launch { prefsRepo.savePrimaryMemory(plain) }
        showToast("Stored ${formatWithPrefs(value, preferences.value)} in M")
    }

    fun memoryAdd(subtract: Boolean = false) {
        val delta = currentNumericValue()
        val existing = primaryMemory.value?.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val updated = if (subtract) existing.subtract(delta) else existing.add(delta)
        val plain = NumberFormatter.formatPlainNumber(updated)
        soundManager.play(SoundEffect.MEMORY_ACTION)
        hapticEngine.trigger(HapticType.MEDIUM)
        viewModelScope.launch { prefsRepo.savePrimaryMemory(plain) }
        showToast(if (subtract) "M− updated to ${formatWithPrefs(updated, preferences.value)}" else "M+ updated to ${formatWithPrefs(updated, preferences.value)}")
    }

    fun memoryRecall(valueOverride: String? = null) {
        val recalled = valueOverride ?: primaryMemory.value ?: return
        soundManager.play(SoundEffect.HISTORY_TAP)
        hapticEngine.trigger(HapticType.MEDIUM)
        _uiState.update { state ->
            val nextExpr = if (state.justEvaluated || state.expression.isEmpty() || state.errorMessage != null) {
                recalled
            } else {
                state.expression + recalled
            }
            computeLiveState(
                state.copy(
                    expression = nextExpr,
                    solvedExpression = "",
                    justEvaluated = false,
                    errorMessage = null,
                    activeOverlay = OverlayType.NONE
                )
            )
        }
        showToast("Recalled $recalled")
    }

    fun saveNamedMemorySlot(label: String) {
        val value = NumberFormatter.formatPlainNumber(currentNumericValue())
        val cleanLabel = label.trim().ifBlank { "Slot ${memorySlots.value.size + 1}" }
        val newSlot = MemorySlot(id = UUID.randomUUID().toString(), label = cleanLabel, value = value)
        soundManager.play(SoundEffect.MEMORY_ACTION)
        hapticEngine.trigger(HapticType.CONFIRM)
        viewModelScope.launch {
            prefsRepo.saveMemorySlots(listOf(newSlot) + memorySlots.value)
        }
        showToast("Saved \"$cleanLabel\"")
    }

    fun deleteMemorySlot(slotId: String) {
        soundManager.play(SoundEffect.CLEAR_DELETE)
        hapticEngine.trigger(HapticType.LIGHT)
        viewModelScope.launch {
            prefsRepo.saveMemorySlots(memorySlots.value.filterNot { it.id == slotId })
        }
    }

    // --- INTERNAL FORMATTING & LIVE PREVIEW ---

    private fun computeLiveState(
        state: CalculatorUiState,
        useRadiansOverride: Boolean? = null
    ): CalculatorUiState {
        val prefs = preferences.value
        val useRad = useRadiansOverride ?: prefs.useRadians
        val formattedExpr = NumberFormatter.formatExpressionForDisplay(state.expression, prefs.groupingStyle)
        if (state.expression.isBlank()) {
            return state.copy(displayValue = "0", livePreview = "", rawResult = BigDecimal.ZERO)
        }

        // Evaluate live preview only if expression looks evaluable (not ending in dangling operator)
        val trimmedForEval = trimTrailingOperators(state.expression)
        val hasOperators = trimmedForEval.any { it in setOf('+', '−', '-', '×', '*', '÷', '/', '^', '%', '!', '√', '∛', '(') } ||
            trimmedForEval.any { it.isLetter() }

        val previewStr: String
        val rawBd: BigDecimal
        if (trimmedForEval.isNotBlank()) {
            when (val res = MathEngine.evaluate(trimmedForEval, useRadians = useRad, autoCloseParens = true)) {
                is MathResult.Success -> {
                    rawBd = res.value
                    previewStr = if (hasOperators) formatWithPrefs(res.value, prefs) else ""
                }
                is MathResult.Error -> {
                    rawBd = state.rawResult
                    previewStr = ""
                }
            }
        } else {
            rawBd = BigDecimal.ZERO
            previewStr = ""
        }

        return state.copy(
            displayValue = formattedExpr.ifBlank { "0" },
            livePreview = previewStr,
            rawResult = rawBd
        )
    }

    private fun reformatCurrentDisplay(prefs: CalculatorPreferences) {
        _uiState.update { state ->
            if (state.justEvaluated && state.errorMessage == null) {
                state.copy(displayValue = formatWithPrefs(state.rawResult, prefs))
            } else if (state.expression.isNotBlank()) {
                computeLiveState(state, useRadiansOverride = prefs.useRadians)
            } else {
                state
            }
        }
    }

    private fun formatWithPrefs(value: BigDecimal, prefs: CalculatorPreferences): String {
        return NumberFormatter.formatResult(
            value = value,
            groupingStyle = prefs.groupingStyle,
            decimalPrecision = prefs.decimalPrecision,
            forceScientific = prefs.scientificNotation
        )
    }

    private fun trimTrailingOperators(expr: String): String {
        var s = expr
        val ops = setOf('+', '−', '-', '×', '*', '÷', '/', '^', '(')
        while (s.isNotEmpty() && s.last() in ops) {
            s = s.dropLast(1)
        }
        return s
    }
}
