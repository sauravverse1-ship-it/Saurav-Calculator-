package com.example.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MemorySlot
import com.example.domain.math.NumberFormatter
import com.example.ui.CalculatorUiState
import com.example.ui.animation.springBounceClickable
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.SpaceGroteskFamily
import java.math.BigDecimal

/**
 * Overlay #8: Memory Functions Panel
 */
@Composable
fun MemoryFunctionsOverlay(
    visible: Boolean,
    primaryMemory: String?,
    memorySlots: List<MemorySlot>,
    onDismiss: () -> Unit,
    onMC: () -> Unit,
    onMR: () -> Unit,
    onMPlus: () -> Unit,
    onMMinus: () -> Unit,
    onMS: () -> Unit,
    onSaveNamedSlot: (String) -> Unit,
    onRecallSlot: (String) -> Unit,
    onDeleteSlot: (String) -> Unit
) {
    val palette = LocalAetherPalette.current
    var newSlotLabel by remember { mutableStateOf("") }

    GlassBottomSheetOverlay(
        visible = visible,
        title = "Memory Vault",
        subtitle = "Primary register & named persistent slots",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 480.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Primary M Register Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Text("PRIMARY MEMORY (M)", color = palette.accent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.2.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = primaryMemory ?: "Empty",
                    color = Color(0xFFF8FAFC),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MemActionBtn("MC", Modifier.weight(1f), enabled = primaryMemory != null, onClick = onMC)
                    MemActionBtn("MR", Modifier.weight(1f), enabled = primaryMemory != null, onClick = onMR)
                    MemActionBtn("M+", Modifier.weight(1f), onClick = onMPlus)
                    MemActionBtn("M−", Modifier.weight(1f), onClick = onMMinus)
                    MemActionBtn("MS", Modifier.weight(1f), isPrimary = true, onClick = onMS)
                }
            }

            // Save current result into a named slot
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newSlotLabel,
                    onValueChange = { newSlotLabel = it },
                    placeholder = { Text("Label (e.g. Tax Rate, Budget)…", color = Color(0xFF64748B), fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                        focusedTextColor = Color(0xFFF8FAFC),
                        unfocusedTextColor = Color(0xFFF8FAFC)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .testTag("save_named_memory_btn")
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accent)
                        .springBounceClickable {
                            onSaveNamedSlot(newSlotLabel)
                            newSlotLabel = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Save named memory", tint = palette.equalsContent, modifier = Modifier.size(22.dp))
                }
            }

            if (memorySlots.isNotEmpty()) {
                Text("NAMED SLOTS", color = Color(0xFF94A3B8), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.2.sp)
                memorySlots.forEach { slot ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .springBounceClickable { onRecallSlot(slot.value) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(slot.label, color = Color(0xFF94A3B8), fontFamily = OutfitFamily, fontSize = 12.sp)
                            Text(slot.value, color = Color(0xFFF8FAFC), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete slot",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier
                                .size(20.dp)
                                .springBounceClickable { onDeleteSlot(slot.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemActionBtn(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalAetherPalette.current
    val bg = when {
        !enabled -> Color.White.copy(alpha = 0.04f)
        isPrimary -> palette.accent
        else -> Color.White.copy(alpha = 0.12f)
    }
    val fg = when {
        !enabled -> Color(0xFF475569)
        isPrimary -> palette.equalsContent
        else -> Color(0xFFF8FAFC)
    }
    Box(
        modifier = modifier
            .testTag("mem_$label")
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .springBounceClickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = fg, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

/**
 * Overlay #9: Keyboard Shortcuts Overlay
 */
@Composable
fun KeyboardShortcutsOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val shortcuts = remember {
        listOf(
            "0 – 9  &  ." to "Enter digits and decimal point",
            "+  −  *  /" to "Basic arithmetic operators",
            "Enter  or  =" to "Evaluate calculation",
            "Backspace" to "Delete last character or function",
            "Esc  or  C" to "Clear current expression",
            "%  &  ^" to "Percentage and power exponent",
            "(  and  )" to "Insert grouping parentheses",
            "Ctrl + C" to "Copy displayed result to clipboard",
            "Ctrl + V" to "Paste expression from clipboard"
        )
    }
    GlassDialogOverlay(
        visible = visible,
        title = "Keyboard Shortcuts",
        subtitle = "Full hardware keyboard support active",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shortcuts.forEach { (keys, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = desc,
                        color = Color(0xFFCBD5E1),
                        fontFamily = OutfitFamily,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = keys,
                            color = Color(0xFFF8FAFC),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Overlay #10: Calculation Details Popup
 */
@Composable
fun CalculationDetailsPopup(
    visible: Boolean,
    state: CalculatorUiState,
    onDismiss: () -> Unit,
    onCopyText: (String) -> Unit,
    onPasteFromClipboard: () -> Unit
) {
    val palette = LocalAetherPalette.current
    val rawVal = state.rawResult
    val fullPrecision = NumberFormatter.formatPlainNumber(rawVal)
    val sciNotation = NumberFormatter.formatScientificOnly(rawVal)
    val fraction = NumberFormatter.toFractionString(rawVal.toDouble())
    val isWhole = rawVal.stripTrailingZeros().scale() <= 0 &&
        rawVal.abs() <= BigDecimal(Long.MAX_VALUE)
    val intVal = if (isWhole) runCatching { rawVal.longValueExact() }.getOrNull() else null

    GlassDialogOverlay(
        visible = visible,
        title = "Calculation Inspector",
        subtitle = if (state.solvedExpression.isNotBlank()) state.solvedExpression else "Current value breakdown",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DetailCopyRow("Formatted Result", state.displayValue, onCopy = { onCopyText(state.displayValue) })
            DetailCopyRow("Full Precision", fullPrecision, onCopy = { onCopyText(fullPrecision) })
            DetailCopyRow("Scientific Notation", sciNotation, onCopy = { onCopyText(sciNotation) })
            if (fraction != null) {
                DetailCopyRow("Fraction Approx.", fraction, onCopy = { onCopyText(fraction) })
            }
            if (intVal != null) {
                val hexStr = "0x${java.lang.Long.toHexString(intVal).uppercase()}"
                val binStr = java.lang.Long.toBinaryString(intVal)
                DetailCopyRow("Hexadecimal", hexStr, onCopy = { onCopyText(hexStr) })
                if (binStr.length <= 32) {
                    DetailCopyRow("Binary", binStr, onCopy = { onCopyText(binStr) })
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .testTag("details_copy_all_btn")
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accent)
                        .springBounceClickable { onCopyText(state.displayValue); onDismiss() }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = palette.equalsContent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Copy", color = palette.equalsContent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Row(
                    modifier = Modifier
                        .testTag("details_paste_btn")
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .springBounceClickable { onPasteFromClipboard(); onDismiss() }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = Color(0xFFF8FAFC), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Paste", color = Color(0xFFF8FAFC), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun DetailCopyRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    val palette = LocalAetherPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .springBounceClickable(onClick = onCopy)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = Color(0xFF94A3B8), fontFamily = OutfitFamily, fontSize = 11.sp)
            Text(value, color = Color(0xFFF8FAFC), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy $label", tint = palette.accent, modifier = Modifier.size(18.dp))
    }
}

/**
 * Overlay #14: Interactive Help / Gesture Tutorial Overlay
 */
@Composable
fun InteractiveHelpOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val palette = LocalAetherPalette.current
    val steps = remember {
        listOf(
            Triple("Hold Answer to Copy", "Long-press anywhere on the oversized result display to instantly copy the answer with a harmonic bell and haptic confirmation.", "Tap & hold result"),
            Triple("Swipe Left to Delete", "Swipe left across the calculation display to smoothly backspace digits without reaching for the keypad.", "Swipe ← on display"),
            Triple("Tap Result to Inspect", "Tap the display or the Inspect chip to view full decimal precision, scientific notation, fraction approximations, and hex/binary.", "Tap display"),
            Triple("Layered Instrument Overlays", "Tap the top Mode pill for Standard, Scientific, Programmer, Percentage, Unit Converter, and Date tools—or tap fx for quick scientific functions.", "Top pill & fx chip"),
            Triple("Live Customization Studio", "Open the Customization Studio from Control Center to switch between Obsidian Pulse, Solar Poster, custom fonts, shapes, and 4 synthesized sound profiles with a live interactive preview.", "Sliders → Studio")
        )
    }
    var page by remember { mutableIntStateOf(0) }

    GlassDialogOverlay(
        visible = visible,
        title = "Interactive Guide",
        subtitle = "Step ${page + 1} of ${steps.size}",
        onDismiss = onDismiss
    ) {
        val (title, body, badge) = steps[page]
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.accent.copy(alpha = 0.13f))
                    .border(1.dp, palette.accent.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                    Text(badge.uppercase(), color = palette.accent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(title, color = Color(0xFFF8FAFC), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(body, color = Color(0xFFCBD5E1), fontFamily = OutfitFamily, fontSize = 14.sp, lineHeight = 20.sp)
            }

            // Progress dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (idx == page) 10.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (idx == page) palette.accent else Color.White.copy(alpha = 0.24f))
                            .springBounceClickable { page = idx }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .springBounceClickable {
                            if (page > 0) page-- else onDismiss()
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (page > 0) "Previous" else "Close", color = Color(0xFFE2E8F0), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .testTag("help_next_btn")
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accent)
                        .springBounceClickable {
                            if (page < steps.lastIndex) page++ else onDismiss()
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (page < steps.lastIndex) "Next Tip" else "Got It", color = palette.equalsContent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
