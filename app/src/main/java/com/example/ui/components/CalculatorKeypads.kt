package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CalculatorPreferences
import com.example.ui.CalculatorUiState
import com.example.ui.animation.springBounceClickable
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun StandardCalculatorKeypad(
    state: CalculatorUiState,
    prefs: CalculatorPreferences,
    hasMemory: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    onSmartParen: () -> Unit,
    onOpenScientificOverlay: () -> Unit,
    onOpenMemoryOverlay: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenShortcuts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    val activeTrailOp = state.expression.lastOrNull()?.toString().orEmpty()
    val keySpacing = 10.dp
    val rowHeight = 66.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(keySpacing)
    ) {
        // Minimal Ghost Instrument Strip (fx, M, (), Studio, Keys)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            UtilityMiniChip(
                label = "fx",
                icon = Icons.Rounded.Functions,
                highlighted = false,
                onClick = onOpenScientificOverlay,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chip_scientific_drawer")
            )
            UtilityMiniChip(
                label = if (hasMemory) "M•" else "Mem",
                icon = Icons.Rounded.Memory,
                highlighted = hasMemory,
                onClick = onOpenMemoryOverlay,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chip_memory_panel")
            )
            UtilityMiniChip(
                label = "( )",
                icon = null,
                highlighted = false,
                onClick = onSmartParen,
                modifier = Modifier
                    .weight(0.9f)
                    .testTag("chip_smart_paren")
            )
            UtilityMiniChip(
                label = "Studio",
                icon = Icons.Rounded.Palette,
                highlighted = false,
                onClick = onOpenStudio,
                modifier = Modifier
                    .weight(1.1f)
                    .testTag("chip_studio")
            )
            UtilityMiniChip(
                label = "Keys",
                icon = Icons.Rounded.Keyboard,
                highlighted = false,
                onClick = onOpenShortcuts,
                modifier = Modifier
                    .weight(0.95f)
                    .testTag("chip_shortcuts")
            )
        }

        // Ultra-thin modern hairline divider separating calculation stage from keypad
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp)
                .height(0.8.dp)
                .background(palette.surfaceBorder.copy(alpha = if (palette.isLight) 0.55f else 0.45f))
        )

        // Row 1: C  %  ⌫  ÷
        KeypadRow(rowHeight, keySpacing) {
            TactileCalcKey(
                label = if (state.expression.isEmpty()) "AC" else "C",
                category = CalcKeyCategory.FUNCTION,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                onClick = onClear,
                testTagId = "key_clear",
                modifier = Modifier.weight(1f)
            )
            TactileCalcKey(
                label = "%",
                category = CalcKeyCategory.FUNCTION,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                onClick = onPercent,
                testTagId = "key_percent",
                modifier = Modifier.weight(1f)
            )
            TactileCalcKey(
                label = "⌫",
                icon = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                category = CalcKeyCategory.FUNCTION,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                onClick = onBackspace,
                testTagId = "key_backspace",
                modifier = Modifier.weight(1f)
            )
            TactileCalcKey(
                label = "÷",
                category = CalcKeyCategory.OPERATOR,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                isActiveHighlight = activeTrailOp == "÷",
                onClick = { onOperator("÷") },
                testTagId = "key_divide",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: 7  8  9  ×
        KeypadRow(rowHeight, keySpacing) {
            listOf("7", "8", "9").forEach { d ->
                TactileCalcKey(
                    label = d,
                    category = CalcKeyCategory.DIGIT,
                    shapeStyle = prefs.buttonShape,
                    animationIntensity = prefs.animationIntensity,
                    displayFontStyle = prefs.displayFont,
                    onClick = { onDigit(d) },
                    testTagId = "key_$d",
                    modifier = Modifier.weight(1f)
                )
            }
            TactileCalcKey(
                label = "×",
                category = CalcKeyCategory.OPERATOR,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                isActiveHighlight = activeTrailOp == "×",
                onClick = { onOperator("×") },
                testTagId = "key_multiply",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: 4  5  6  −
        KeypadRow(rowHeight, keySpacing) {
            listOf("4", "5", "6").forEach { d ->
                TactileCalcKey(
                    label = d,
                    category = CalcKeyCategory.DIGIT,
                    shapeStyle = prefs.buttonShape,
                    animationIntensity = prefs.animationIntensity,
                    displayFontStyle = prefs.displayFont,
                    onClick = { onDigit(d) },
                    testTagId = "key_$d",
                    modifier = Modifier.weight(1f)
                )
            }
            TactileCalcKey(
                label = "−",
                category = CalcKeyCategory.OPERATOR,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                isActiveHighlight = activeTrailOp == "−",
                onClick = { onOperator("−") },
                testTagId = "key_subtract",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 4: 1  2  3  +
        KeypadRow(rowHeight, keySpacing) {
            listOf("1", "2", "3").forEach { d ->
                TactileCalcKey(
                    label = d,
                    category = CalcKeyCategory.DIGIT,
                    shapeStyle = prefs.buttonShape,
                    animationIntensity = prefs.animationIntensity,
                    displayFontStyle = prefs.displayFont,
                    onClick = { onDigit(d) },
                    testTagId = "key_$d",
                    modifier = Modifier.weight(1f)
                )
            }
            TactileCalcKey(
                label = "+",
                category = CalcKeyCategory.OPERATOR,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                isActiveHighlight = activeTrailOp == "+",
                onClick = { onOperator("+") },
                testTagId = "key_add",
                modifier = Modifier.weight(1f)
            )
        }

        // Row 5: 0  .  +/-  =
        KeypadRow(rowHeight, keySpacing) {
            TactileCalcKey(
                label = "0",
                category = CalcKeyCategory.DIGIT,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                onClick = { onDigit("0") },
                testTagId = "key_0",
                modifier = Modifier.weight(1f)
            )
            TactileCalcKey(
                label = ".",
                category = CalcKeyCategory.DIGIT,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                onClick = onDecimal,
                testTagId = "key_decimal",
                modifier = Modifier.weight(1f)
            )
            TactileCalcKey(
                label = "+/−",
                category = CalcKeyCategory.FUNCTION,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                onClick = onToggleSign,
                testTagId = "key_sign",
                modifier = Modifier.weight(1f)
            )
            TactileCalcKey(
                label = "=",
                category = CalcKeyCategory.EQUALS,
                shapeStyle = prefs.buttonShape,
                animationIntensity = prefs.animationIntensity,
                displayFontStyle = prefs.displayFont,
                onClick = onEquals,
                testTagId = "key_equals",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ScientificCalculatorKeypad(
    state: CalculatorUiState,
    prefs: CalculatorPreferences,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    onSciFunction: (String) -> Unit,
    onExplicitParen: (String) -> Unit,
    onToggleInverse: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTrailOp = state.expression.lastOrNull()?.toString().orEmpty()
    val inv = state.isInverseTrig
    val sciHeight = 46.dp
    val mainHeight = 54.dp
    val gap = 7.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Scientific Row 1
        KeypadRow(sciHeight, gap) {
            SciKey("2nd", prefs, isActive = inv, onClick = onToggleInverse, modifier = Modifier.weight(1f))
            SciKey(if (prefs.useRadians) "RAD" else "DEG", prefs, isActive = prefs.useRadians, onClick = onToggleAngleUnit, modifier = Modifier.weight(1f))
            SciKey(if (inv) "sin⁻¹" else "sin", prefs, onClick = { onSciFunction(if (inv) "asin" else "sin") }, modifier = Modifier.weight(1f))
            SciKey(if (inv) "cos⁻¹" else "cos", prefs, onClick = { onSciFunction(if (inv) "acos" else "cos") }, modifier = Modifier.weight(1f))
            SciKey(if (inv) "tan⁻¹" else "tan", prefs, onClick = { onSciFunction(if (inv) "atan" else "tan") }, modifier = Modifier.weight(1f))
        }

        // Scientific Row 2
        KeypadRow(sciHeight, gap) {
            SciKey(if (inv) "10ˣ" else "log", prefs, onClick = { onSciFunction(if (inv) "10^" else "log") }, modifier = Modifier.weight(1f))
            SciKey(if (inv) "eˣ" else "ln", prefs, onClick = { onSciFunction(if (inv) "exp" else "ln") }, modifier = Modifier.weight(1f))
            SciKey("(", prefs, onClick = { onExplicitParen("(") }, modifier = Modifier.weight(1f))
            SciKey(")", prefs, onClick = { onExplicitParen(")") }, modifier = Modifier.weight(1f))
            SciKey("n!", prefs, onClick = { onSciFunction("!") }, modifier = Modifier.weight(1f))
        }

        // Scientific Row 3
        KeypadRow(sciHeight, gap) {
            SciKey(if (inv) "x³" else "x²", prefs, onClick = { onSciFunction(if (inv) "³" else "²") }, modifier = Modifier.weight(1f))
            SciKey("xʸ", prefs, onClick = { onOperator("^") }, modifier = Modifier.weight(1f))
            SciKey(if (inv) "∛" else "√", prefs, onClick = { onSciFunction(if (inv) "cbrt" else "sqrt") }, modifier = Modifier.weight(1f))
            SciKey("π", prefs, onClick = { onSciFunction("π") }, modifier = Modifier.weight(1f))
            SciKey("e", prefs, onClick = { onSciFunction("e") }, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Main 4x5 Scientific-density keypad
        KeypadRow(mainHeight, gap) {
            TactileCalcKey(if (state.expression.isEmpty()) "AC" else "C", CalcKeyCategory.FUNCTION, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, onClear, fontSize = 20.sp, modifier = Modifier.weight(1f))
            TactileCalcKey("%", CalcKeyCategory.FUNCTION, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, onPercent, fontSize = 21.sp, modifier = Modifier.weight(1f))
            TactileCalcKey("⌫", CalcKeyCategory.FUNCTION, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, onBackspace, icon = Icons.AutoMirrored.Rounded.Backspace, contentDescription = stringResource(R.string.cd_backspace), modifier = Modifier.weight(1f))
            TactileCalcKey("÷", CalcKeyCategory.OPERATOR, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, { onOperator("÷") }, isActiveHighlight = activeTrailOp == "÷", fontSize = 24.sp, modifier = Modifier.weight(1f))
        }
        KeypadRow(mainHeight, gap) {
            listOf("7", "8", "9").forEach { d ->
                TactileCalcKey(d, CalcKeyCategory.DIGIT, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, { onDigit(d) }, fontSize = 24.sp, modifier = Modifier.weight(1f))
            }
            TactileCalcKey("×", CalcKeyCategory.OPERATOR, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, { onOperator("×") }, isActiveHighlight = activeTrailOp == "×", fontSize = 24.sp, modifier = Modifier.weight(1f))
        }
        KeypadRow(mainHeight, gap) {
            listOf("4", "5", "6").forEach { d ->
                TactileCalcKey(d, CalcKeyCategory.DIGIT, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, { onDigit(d) }, fontSize = 24.sp, modifier = Modifier.weight(1f))
            }
            TactileCalcKey("−", CalcKeyCategory.OPERATOR, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, { onOperator("−") }, isActiveHighlight = activeTrailOp == "−", fontSize = 24.sp, modifier = Modifier.weight(1f))
        }
        KeypadRow(mainHeight, gap) {
            listOf("1", "2", "3").forEach { d ->
                TactileCalcKey(d, CalcKeyCategory.DIGIT, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, { onDigit(d) }, fontSize = 24.sp, modifier = Modifier.weight(1f))
            }
            TactileCalcKey("+", CalcKeyCategory.OPERATOR, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, { onOperator("+") }, isActiveHighlight = activeTrailOp == "+", fontSize = 24.sp, modifier = Modifier.weight(1f))
        }
        KeypadRow(mainHeight, gap) {
            TactileCalcKey("0", CalcKeyCategory.DIGIT, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, { onDigit("0") }, fontSize = 24.sp, modifier = Modifier.weight(1f))
            TactileCalcKey(".", CalcKeyCategory.DIGIT, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, onDecimal, fontSize = 24.sp, modifier = Modifier.weight(1f))
            TactileCalcKey("+/−", CalcKeyCategory.FUNCTION, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, onToggleSign, fontSize = 18.sp, modifier = Modifier.weight(1f))
            TactileCalcKey("=", CalcKeyCategory.EQUALS, prefs.buttonShape, prefs.animationIntensity, prefs.displayFont, onEquals, fontSize = 26.sp, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SciKey(
    label: String,
    prefs: CalculatorPreferences,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    TactileCalcKey(
        label = label,
        category = CalcKeyCategory.SCIENTIFIC,
        shapeStyle = prefs.buttonShape,
        animationIntensity = prefs.animationIntensity,
        displayFontStyle = prefs.displayFont,
        isActiveHighlight = isActive,
        onClick = onClick,
        fontSize = 14.sp,
        testTagId = "sci_$label",
        modifier = modifier
    )
}

@Composable
private fun KeypadRow(
    height: Dp,
    spacing: Dp,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun UtilityMiniChip(
    label: String,
    icon: ImageVector?,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    val fg = if (highlighted) palette.accent else palette.textSecondary.copy(alpha = 0.88f)

    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlighted) palette.accent.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
            .springBounceClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                color = fg,
                fontFamily = SpaceGroteskFamily,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 0.3.sp,
                maxLines = 1
            )
        }
    }
}
