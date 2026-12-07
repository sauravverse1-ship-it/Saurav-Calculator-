package com.example.ui.modes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HapticType
import com.example.audio.SoundEffect
import com.example.data.CalculatorPreferences
import com.example.domain.math.BitwiseOp
import com.example.domain.math.DateCalculatorEngine
import com.example.domain.math.NumberBase
import com.example.domain.math.NumberFormatter
import com.example.domain.math.PercentageEngine
import com.example.domain.math.PercentageTool
import com.example.domain.math.ProgrammerEngine
import com.example.domain.math.SimpleDate
import com.example.domain.math.UnitCategory
import com.example.domain.math.UnitConverterEngine
import com.example.domain.math.WordSize
import com.example.ui.animation.springBounceClickable
import com.example.ui.components.CalcKeyCategory
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.displayFontFamily
import java.math.BigDecimal

// ==========================================
// 1. PROGRAMMER MODE (HEX / DEC / OCT / BIN)
// ==========================================

@Composable
fun ProgrammerModeView(
    prefs: CalculatorPreferences,
    onFeedback: (SoundEffect, HapticType) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    var currentValue by remember { mutableLongStateOf(0L) }
    var pendingOperand by remember { mutableStateOf<Long?>(null) }
    var pendingOp by remember { mutableStateOf<BitwiseOp?>(null) }
    var startFresh by remember { mutableStateOf(false) }
    var activeBase by remember { mutableStateOf(NumberBase.DEC) }
    var wordSize by remember { mutableStateOf(WordSize.DWORD) }
    var showBitGrid by remember { mutableStateOf(false) }

    fun pushDigit(digitChar: Char) {
        val digitVal = digitChar.digitToInt(16)
        if (digitVal >= activeBase.radix) return
        onFeedback(SoundEffect.DIGIT_TAP, HapticType.LIGHT)
        val base = if (startFresh) 0L else currentValue
        startFresh = false
        val next = base * activeBase.radix.toLong() + digitVal.toLong()
        currentValue = ProgrammerEngine.maskValue(next, wordSize)
    }

    fun selectOp(op: BitwiseOp) {
        onFeedback(SoundEffect.OPERATOR, HapticType.MEDIUM)
        if (pendingOperand != null && pendingOp != null && !startFresh) {
            val res = ProgrammerEngine.applyOp(pendingOperand!!, currentValue, pendingOp!!, wordSize)
            if (res != null) {
                currentValue = res
                pendingOperand = res
            }
        } else {
            pendingOperand = currentValue
        }
        pendingOp = op
        startFresh = true
    }

    fun evaluate() {
        val a = pendingOperand ?: return
        val op = pendingOp ?: return
        val res = ProgrammerEngine.applyOp(a, currentValue, op, wordSize)
        if (res == null) {
            onFeedback(SoundEffect.ERROR, HapticType.ERROR)
        } else {
            onFeedback(SoundEffect.EQUALS, HapticType.CONFIRM)
            currentValue = res
            pendingOperand = null
            pendingOp = null
            startFresh = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Word Size & Bit Toggle Bar
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            WordSize.entries.forEach { ws ->
                val selected = ws == wordSize
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) palette.accent else palette.surfaceGlass.copy(alpha = 0.7f))
                        .springBounceClickable(intensity = prefs.animationIntensity) {
                            onFeedback(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT)
                            wordSize = ws
                            currentValue = ProgrammerEngine.maskValue(currentValue, ws)
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ws.label, color = if (selected) palette.equalsContent else palette.textPrimary, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (showBitGrid) palette.accent else palette.surfaceGlass.copy(alpha = 0.7f))
                    .springBounceClickable(intensity = prefs.animationIntensity) {
                        onFeedback(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT)
                        showBitGrid = !showBitGrid
                    }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("BITS", color = if (showBitGrid) palette.equalsContent else palette.textPrimary, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        // Primary Readout Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.55f else 0.84f))
                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (pendingOperand != null && pendingOp != null) {
                Text(
                    text = "${ProgrammerEngine.formatInBase(pendingOperand!!, activeBase, wordSize)} ${pendingOp!!.symbol}",
                    color = palette.accent,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ProgrammerEngine.formatInBase(currentValue, activeBase, wordSize),
                    color = palette.textPrimary,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).testTag("prog_main_display")
                )
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy",
                    tint = palette.accent,
                    modifier = Modifier
                        .size(20.dp)
                        .springBounceClickable(intensity = prefs.animationIntensity) {
                            onCopy(ProgrammerEngine.formatInBase(currentValue, activeBase, wordSize))
                        }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Simultaneous HEX / DEC / OCT / BIN rows
            NumberBase.entries.forEach { base ->
                val selected = base == activeBase
                Row(
                    modifier = Modifier
                        .testTag("prog_base_${base.label.lowercase()}")
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) palette.accent.copy(alpha = 0.20f) else Color.Transparent)
                        .springBounceClickable(intensity = prefs.animationIntensity) {
                            onFeedback(SoundEffect.NAVIGATION, HapticType.LIGHT)
                            activeBase = base
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = base.label,
                        color = if (selected) palette.accent else palette.textSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = ProgrammerEngine.formatInBase(currentValue, base, wordSize),
                        color = palette.textPrimary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Interactive 16-bit Flip Grid when toggled
        if (showBitGrid) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceGlass.copy(alpha = 0.78f))
                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("TAP BITS TO TOGGLE (LOWER 16 BITS)", color = palette.textSecondary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                for (row in 0..1) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (col in 0..7) {
                            val bitIdx = (1 - row) * 8 + (7 - col)
                            val isOn = ((currentValue ushr bitIdx) and 1L) == 1L
                            val enabled = bitIdx < wordSize.bits
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isOn) palette.accent else Color.White.copy(alpha = 0.06f))
                                    .springBounceClickable(enabled = enabled, intensity = prefs.animationIntensity) {
                                        onFeedback(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT)
                                        currentValue = ProgrammerEngine.toggleBit(currentValue, bitIdx, wordSize)
                                    }
                                    .padding(vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(if (isOn) "1" else "0", color = if (isOn) palette.equalsContent else palette.textPrimary, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("$bitIdx", color = if (isOn) palette.equalsContent.copy(alpha = 0.7f) else palette.textSecondary, fontFamily = JetBrainsMonoFamily, fontSize = 8.sp)
                            }
                        }
                    }
                }
            }
        }

        // Bitwise Ops Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(BitwiseOp.AND, BitwiseOp.OR, BitwiseOp.XOR, BitwiseOp.LSH, BitwiseOp.RSH).forEach { op ->
                ProgKey(op.symbol, isAccent = pendingOp == op, modifier = Modifier.weight(1f)) { selectOp(op) }
            }
            ProgKey("NOT", isAccent = false, modifier = Modifier.weight(1f)) {
                onFeedback(SoundEffect.OPERATOR, HapticType.MEDIUM)
                currentValue = ProgrammerEngine.bitwiseNot(currentValue, wordSize)
            }
        }

        // Hex Row A - F
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf('A', 'B', 'C', 'D', 'E', 'F').forEach { hexChar ->
                val enabled = activeBase == NumberBase.HEX
                ProgKey(hexChar.toString(), enabled = enabled, modifier = Modifier.weight(1f)) { pushDigit(hexChar) }
            }
        }

        // Numeric + Arithmetic Grid
        val rows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "−"),
            listOf("C", "0", "⌫", "+")
        )
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    val digitChar = key.singleOrNull()
                    val isDigit = digitChar != null && digitChar.isDigit()
                    val enabled = if (isDigit) digitChar.digitToInt() < activeBase.radix else true
                    ProgKey(
                        label = key,
                        enabled = enabled,
                        isAccent = key in setOf("÷", "×", "−", "+"),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        when (key) {
                            "C" -> {
                                onFeedback(SoundEffect.CLEAR_DELETE, HapticType.MEDIUM)
                                currentValue = 0L; pendingOperand = null; pendingOp = null; startFresh = false
                            }
                            "⌫" -> {
                                onFeedback(SoundEffect.CLEAR_DELETE, HapticType.LIGHT)
                                currentValue = ProgrammerEngine.maskValue(currentValue / activeBase.radix.toLong(), wordSize)
                            }
                            "+" -> selectOp(BitwiseOp.ADD)
                            "−" -> selectOp(BitwiseOp.SUB)
                            "×" -> selectOp(BitwiseOp.MUL)
                            "÷" -> selectOp(BitwiseOp.DIV)
                            else -> if (digitChar != null) pushDigit(digitChar)
                        }
                    }
                }
            }
        }

        // Full-width Equals
        Box(
            modifier = Modifier
                .testTag("prog_equals_btn")
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(palette.accent)
                .springBounceClickable(
                    intensity = prefs.animationIntensity,
                    category = CalcKeyCategory.EQUALS
                ) { evaluate() },
            contentAlignment = Alignment.Center
        ) {
            Text("=", color = palette.equalsContent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun ProgKey(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isAccent: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalAetherPalette.current
    val bg = when {
        !enabled -> palette.surfaceGlass.copy(alpha = 0.25f)
        isAccent -> palette.accent.copy(alpha = 0.22f)
        else -> palette.keyDigitBg
    }
    val fg = when {
        !enabled -> palette.textSecondary.copy(alpha = 0.35f)
        isAccent -> palette.accent
        else -> palette.keyDigitContent
    }
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(bg)
            .border(1.dp, if (isAccent && enabled) palette.accent.copy(alpha = 0.5f) else palette.surfaceBorder, RoundedCornerShape(13.dp))
            .springBounceClickable(
                enabled = enabled,
                category = if (isAccent) CalcKeyCategory.OPERATOR else CalcKeyCategory.DIGIT,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = fg, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

// ==========================================
// 2. PERCENTAGE CALCULATOR MODE
// ==========================================

@Composable
fun PercentageModeView(
    prefs: CalculatorPreferences,
    onFeedback: (SoundEffect, HapticType) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    var selectedTool by remember { mutableStateOf(PercentageTool.PERCENT_OF) }
    var inputA by remember { mutableStateOf("15") }
    var inputB by remember { mutableStateOf("240") }
    var isIncrease by remember { mutableStateOf(true) }

    val valA = inputA.toDoubleOrNull() ?: 0.0
    val valB = inputB.toDoubleOrNull() ?: 0.0

    val resultText = remember(selectedTool, valA, valB, isIncrease, prefs.groupingStyle) {
        val raw: Double? = when (selectedTool) {
            PercentageTool.PERCENT_OF -> PercentageEngine.percentOf(valA, valB)
            PercentageTool.WHAT_PERCENT -> PercentageEngine.whatPercent(valA, valB)
            PercentageTool.PERCENT_CHANGE -> PercentageEngine.percentChange(valA, valB)
            PercentageTool.DISCOUNT_TIP -> if (isIncrease) PercentageEngine.applyIncrease(valA, valB) else PercentageEngine.applyDecrease(valA, valB)
        }
        if (raw == null || raw.isNaN() || raw.isInfinite()) {
            "—"
        } else {
            val formatted = NumberFormatter.formatResult(BigDecimal(raw.toString()), prefs.groupingStyle, decimalPrecision = 4)
                .let { if (it.contains('.')) it.trimEnd('0').trimEnd('.') else it }
            when (selectedTool) {
                PercentageTool.WHAT_PERCENT -> "$formatted%"
                PercentageTool.PERCENT_CHANGE -> "${if (raw > 0) "+" else ""}$formatted%"
                else -> formatted
            }
        }
    }

    val (labelA, labelB) = when (selectedTool) {
        PercentageTool.PERCENT_OF -> "Percentage (%)" to "Base Value"
        PercentageTool.WHAT_PERCENT -> "Part Value (X)" to "Total Value (Y)"
        PercentageTool.PERCENT_CHANGE -> "Initial Value" to "New Value"
        PercentageTool.DISCOUNT_TIP -> "Base Amount" to "Adjustment (%)"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tool Selector Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PercentageTool.entries.forEach { tool ->
                val selected = tool == selectedTool
                Box(
                    modifier = Modifier
                        .testTag("pct_tool_${tool.name.lowercase()}")
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) palette.accent else palette.surfaceGlass.copy(alpha = 0.72f))
                        .border(1.dp, if (selected) palette.accent else palette.surfaceBorder, RoundedCornerShape(14.dp))
                        .springBounceClickable(intensity = prefs.animationIntensity) {
                            onFeedback(SoundEffect.NAVIGATION, HapticType.LIGHT)
                            selectedTool = tool
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(tool.title, color = if (selected) palette.equalsContent else palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Hero Result Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.6f else 0.85f))
                .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                .springBounceClickable(intensity = prefs.animationIntensity) { onCopy(resultText) }
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(selectedTool.subtitle.uppercase(), color = palette.textSecondary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = resultText,
                color = palette.textPrimary,
                fontFamily = displayFontFamily(prefs.displayFont),
                fontWeight = FontWeight.Bold,
                fontSize = 54.sp,
                modifier = Modifier.testTag("pct_result_text")
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = palette.accent, modifier = Modifier.size(14.dp))
                Text("Tap to copy result", color = palette.accent, fontFamily = OutfitFamily, fontSize = 12.sp)
            }
        }

        if (selectedTool == PercentageTool.DISCOUNT_TIP) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isIncrease) palette.accent else palette.surfaceGlass.copy(alpha = 0.7f))
                        .springBounceClickable(intensity = prefs.animationIntensity) { onFeedback(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT); isIncrease = true }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+ Increase / Tip", color = if (isIncrease) palette.equalsContent else palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (!isIncrease) palette.accent else palette.surfaceGlass.copy(alpha = 0.7f))
                        .springBounceClickable(intensity = prefs.animationIntensity) { onFeedback(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT); isIncrease = false }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("− Decrease / Discount", color = if (!isIncrease) palette.equalsContent else palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        ModeNumberField(label = labelA, value = inputA, onValueChange = { inputA = it })
        ModeNumberField(label = labelB, value = inputB, onValueChange = { inputB = it })
    }
}

// ==========================================
// 3. UNIT CONVERTER MODE
// ==========================================

@Composable
fun UnitConverterModeView(
    prefs: CalculatorPreferences,
    onFeedback: (SoundEffect, HapticType) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    val units = UnitConverterEngine.unitsByCategory[category].orEmpty()
    var fromIndex by remember(category) { mutableIntStateOf(0) }
    var toIndex by remember(category) { mutableIntStateOf(if (units.size > 1) 1 else 0) }
    var inputStr by remember { mutableStateOf("100") }

    val fromUnit = units.getOrElse(fromIndex) { units.first() }
    val toUnit = units.getOrElse(toIndex) { units.last() }
    val numericIn = inputStr.toDoubleOrNull() ?: 0.0
    val converted = UnitConverterEngine.convert(numericIn, fromUnit, toUnit, category)
    val formattedOut = remember(converted, prefs.groupingStyle) {
        if (converted.isNaN() || converted.isInfinite()) "—"
        else NumberFormatter.formatResult(BigDecimal(converted.toString()), prefs.groupingStyle, decimalPrecision = -1)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Category Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitCategory.entries.forEach { cat ->
                val selected = cat == category
                Box(
                    modifier = Modifier
                        .testTag("unit_cat_${cat.name.lowercase()}")
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (selected) palette.accent else palette.surfaceGlass.copy(alpha = 0.72f))
                        .border(1.dp, if (selected) palette.accent else palette.surfaceBorder, RoundedCornerShape(13.dp))
                        .springBounceClickable(intensity = prefs.animationIntensity) {
                            onFeedback(SoundEffect.NAVIGATION, HapticType.LIGHT)
                            category = cat
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(cat.title, color = if (selected) palette.equalsContent else palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // FROM card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.55f else 0.84f))
                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("FROM · ${fromUnit.name.uppercase()}", color = palette.textSecondary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            ModeNumberField(label = "Enter value (${fromUnit.symbol})", value = inputStr, onValueChange = { inputStr = it })
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                units.forEachIndexed { idx, u ->
                    val sel = idx == fromIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) palette.accent else Color.White.copy(alpha = 0.08f))
                            .springBounceClickable(intensity = prefs.animationIntensity) { onFeedback(SoundEffect.DIGIT_TAP, HapticType.LIGHT); fromIndex = idx }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(u.symbol, color = if (sel) palette.equalsContent else palette.textPrimary, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Swap Button
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .testTag("unit_swap_btn")
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
                    .springBounceClickable(intensity = prefs.animationIntensity) {
                        onFeedback(SoundEffect.TOGGLE_SWITCH, HapticType.MEDIUM)
                        val tmp = fromIndex; fromIndex = toIndex; toIndex = tmp
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SwapVert, contentDescription = "Swap units", tint = palette.equalsContent, modifier = Modifier.size(24.dp))
            }
        }

        // TO card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.6f else 0.88f))
                .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .springBounceClickable(intensity = prefs.animationIntensity) { onCopy("$formattedOut ${toUnit.symbol}") }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TO · ${toUnit.name.uppercase()}", color = palette.accent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy converted value", tint = palette.accent, modifier = Modifier.size(16.dp))
            }
            Text(
                text = "$formattedOut ${toUnit.symbol}",
                color = palette.textPrimary,
                fontFamily = displayFontFamily(prefs.displayFont),
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("unit_result_text")
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                units.forEachIndexed { idx, u ->
                    val sel = idx == toIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) palette.accent else Color.White.copy(alpha = 0.08f))
                            .springBounceClickable(intensity = prefs.animationIntensity) { onFeedback(SoundEffect.DIGIT_TAP, HapticType.LIGHT); toIndex = idx }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(u.symbol, color = if (sel) palette.equalsContent else palette.textPrimary, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. DATE & TIME CALCULATOR MODE
// ==========================================

@Composable
fun DateTimeModeView(
    prefs: CalculatorPreferences,
    onFeedback: (SoundEffect, HapticType) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    val today = remember { SimpleDate.today() }
    var isDifferenceTab by remember { mutableStateOf(true) }

    var startDate by remember { mutableStateOf(today) }
    var endDate by remember { mutableStateOf(DateCalculatorEngine.shiftDate(today, years = 0, months = 3, weeks = 0, days = 15, add = true)) }

    var addMode by remember { mutableStateOf(true) }
    var deltaYears by remember { mutableIntStateOf(0) }
    var deltaMonths by remember { mutableIntStateOf(1) }
    var deltaWeeks by remember { mutableIntStateOf(2) }
    var deltaDays by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sub-mode switcher
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDifferenceTab) palette.accent else palette.surfaceGlass.copy(alpha = 0.72f))
                    .springBounceClickable(intensity = prefs.animationIntensity) { onFeedback(SoundEffect.NAVIGATION, HapticType.LIGHT); isDifferenceTab = true }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Date Difference", color = if (isDifferenceTab) palette.equalsContent else palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (!isDifferenceTab) palette.accent else palette.surfaceGlass.copy(alpha = 0.72f))
                    .springBounceClickable(intensity = prefs.animationIntensity) { onFeedback(SoundEffect.NAVIGATION, HapticType.LIGHT); isDifferenceTab = false }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Add / Subtract", color = if (!isDifferenceTab) palette.equalsContent else palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        if (isDifferenceTab) {
            val diff = DateCalculatorEngine.difference(startDate, endDate)
            val summary = "${diff.years}y ${diff.months}m ${diff.days}d"

            // Result Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.58f else 0.86f))
                    .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .springBounceClickable(intensity = prefs.animationIntensity) { onCopy("$summary (${diff.totalDays} days)") }
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ELAPSED DURATION", color = palette.accent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.2.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = summary,
                    color = palette.textPrimary,
                    fontFamily = displayFontFamily(prefs.displayFont),
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    modifier = Modifier.testTag("date_diff_result")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${diff.totalDays} days · ${diff.totalWeeks}w ${diff.remainingDaysAfterWeeks}d · ${diff.totalHours} hrs",
                    color = palette.textSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp
                )
            }

            DateStepperCard("START DATE", startDate, onChange = { startDate = it }, onToday = { startDate = today }, onFeedback = onFeedback)
            DateStepperCard("END DATE", endDate, onChange = { endDate = it }, onToday = { endDate = today }, onFeedback = onFeedback)
        } else {
            val targetDate = DateCalculatorEngine.shiftDate(startDate, deltaYears, deltaMonths, deltaWeeks, deltaDays, addMode)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.58f else 0.86f))
                    .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .springBounceClickable(intensity = prefs.animationIntensity) { onCopy(targetDate.formatted()) }
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("RESULTING DATE", color = palette.accent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.2.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = targetDate.formatted(),
                    color = palette.textPrimary,
                    fontFamily = displayFontFamily(prefs.displayFont),
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp
                )
            }

            DateStepperCard("BASE DATE", startDate, onChange = { startDate = it }, onToday = { startDate = today }, onFeedback = onFeedback)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (addMode) palette.accent else palette.surfaceGlass.copy(alpha = 0.7f))
                        .springBounceClickable(intensity = prefs.animationIntensity) { onFeedback(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT); addMode = true }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+ Add", color = if (addMode) palette.equalsContent else palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (!addMode) palette.accent else palette.surfaceGlass.copy(alpha = 0.7f))
                        .springBounceClickable(intensity = prefs.animationIntensity) { onFeedback(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT); addMode = false }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("− Subtract", color = if (!addMode) palette.equalsContent else palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IntStepperChip("Years", deltaYears, { deltaYears = it.coerceIn(0, 99) }, onFeedback, Modifier.weight(1f))
                IntStepperChip("Months", deltaMonths, { deltaMonths = it.coerceIn(0, 99) }, onFeedback, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IntStepperChip("Weeks", deltaWeeks, { deltaWeeks = it.coerceIn(0, 99) }, onFeedback, Modifier.weight(1f))
                IntStepperChip("Days", deltaDays, { deltaDays = it.coerceIn(0, 365) }, onFeedback, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DateStepperCard(
    title: String,
    date: SimpleDate,
    onChange: (SimpleDate) -> Unit,
    onToday: () -> Unit,
    onFeedback: (SoundEffect, HapticType) -> Unit
) {
    val palette = LocalAetherPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.52f else 0.78f))
            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("$title · ${date.formatted()}", color = palette.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
                text = "Today",
                color = palette.accent,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.accent.copy(alpha = 0.16f))
                    .springBounceClickable { onFeedback(SoundEffect.DIGIT_TAP, HapticType.LIGHT); onToday() }
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IntStepperChip(
                label = "Year",
                value = date.year,
                onChange = { y ->
                    val clampedY = y.coerceIn(1900, 2200)
                    val maxD = SimpleDate.daysInMonth(clampedY, date.month)
                    onChange(date.copy(year = clampedY, day = date.day.coerceAtMost(maxD)))
                },
                onFeedback = onFeedback,
                modifier = Modifier.weight(1.1f)
            )
            IntStepperChip(
                label = "Month",
                value = date.month,
                onChange = { m ->
                    val clampedM = m.coerceIn(1, 12)
                    val maxD = SimpleDate.daysInMonth(date.year, clampedM)
                    onChange(date.copy(month = clampedM, day = date.day.coerceAtMost(maxD)))
                },
                onFeedback = onFeedback,
                modifier = Modifier.weight(1f)
            )
            IntStepperChip(
                label = "Day",
                value = date.day,
                onChange = { d ->
                    val maxD = SimpleDate.daysInMonth(date.year, date.month)
                    onChange(date.copy(day = d.coerceIn(1, maxD)))
                },
                onFeedback = onFeedback,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun IntStepperChip(
    label: String,
    value: Int,
    onChange: (Int) -> Unit,
    onFeedback: (SoundEffect, HapticType) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = if (palette.isLight) 0.25f else 0.06f))
            .padding(vertical = 7.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = palette.textSecondary, fontFamily = OutfitFamily, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Decrease $label",
                tint = palette.accent,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .springBounceClickable { onFeedback(SoundEffect.DIGIT_TAP, HapticType.LIGHT); onChange(value - 1) }
            )
            Text(value.toString(), color = palette.textPrimary, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Increase $label",
                tint = palette.accent,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .springBounceClickable { onFeedback(SoundEffect.DIGIT_TAP, HapticType.LIGHT); onChange(value + 1) }
            )
        }
    }
}

@Composable
private fun ModeNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val palette = LocalAetherPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            if (raw.all { it.isDigit() || it == '.' || it == '-' }) onValueChange(raw)
        },
        label = { Text(label, color = palette.textSecondary, fontFamily = OutfitFamily, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.accent,
            unfocusedBorderColor = palette.surfaceBorder,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
