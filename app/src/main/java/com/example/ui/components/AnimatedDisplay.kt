package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.R
import com.example.data.AnimationIntensity
import com.example.data.AnimeAtmosphere
import com.example.data.CalculatorPreferences
import com.example.data.DisplayFontStyle
import com.example.ui.CalculatorUiState
import com.example.ui.animation.springBounceClickable
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.LocalAnimeAtmosphere
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.displayFontFamily
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnimatedCalculatorDisplay(
    state: CalculatorUiState,
    prefs: CalculatorPreferences,
    hasMemory: Boolean,
    onCopyResult: () -> Unit,
    onOpenDetails: () -> Unit,
    onOpenMemory: () -> Unit,
    onDismissCopyHint: () -> Unit,
    onSwipeBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    val atmosphere = LocalAnimeAtmosphere.current
    val displayFont = displayFontFamily(prefs.displayFont)

    // Result reveal Sakuga hitstop + elastic zoom-slam animation
    val revealScale = remember { Animatable(1f) }
    LaunchedEffect(state.resultRevealNonce) {
        if (state.resultRevealNonce > 0) {
            val isSakuga = prefs.animationIntensity == AnimationIntensity.ANIME_OVERDRIVE
            revealScale.snapTo(if (isSakuga) 0.87f else 0.92f)
            if (isSakuga) {
                // Brief anime hitstop frame before explosive rebound
                delay(24L)
            }
            revealScale.animateTo(
                targetValue = if (isSakuga) 1.075f else 1.045f,
                animationSpec = spring(
                    dampingRatio = if (isSakuga) 0.42f else Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            revealScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    // Error horizontal shake animation (drives chromatic split glitch below)
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.errorShakeNonce) {
        if (state.errorShakeNonce > 0) {
            for (target in listOf(26f, -24f, 16f, -12f, 6f, 0f)) {
                shakeOffset.animateTo(target, spring(dampingRatio = 0.65f, stiffness = 3600f))
            }
        }
    }

    // Clear sweep alpha pulse
    val clearPulse = remember { Animatable(1f) }
    LaunchedEffect(state.clearSweepNonce) {
        if (state.clearSweepNonce > 0) {
            clearPulse.snapTo(0.45f)
            clearPulse.animateTo(1f, spring(stiffness = Spring.StiffnessMedium))
        }
    }

    var dragAccum by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onDragEnd = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                        if (dragAccum < -72f) {
                            dragAccum = 0f
                            onSwipeBackspace()
                        }
                    }
                )
            }
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Active Indicators Row (Memory badge + RAD/DEG indicator + Details trigger)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = hasMemory,
                    enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .testTag("memory_indicator_pill")
                            .clip(RoundedCornerShape(50))
                            .background(palette.accent.copy(alpha = 0.16f))
                            .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .springBounceClickable(intensity = prefs.animationIntensity, onClick = onOpenMemory)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Memory,
                            contentDescription = stringResource(R.string.cd_memory_panel),
                            tint = palette.accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "M",
                            color = palette.accent,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Text(
                    text = if (prefs.useRadians) "RAD" else "DEG",
                    color = palette.textSecondary.copy(alpha = 0.70f),
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )

                // Kinetic Anime Combo Meter Pill (appears at 3+ rapid taps)
                AnimatedVisibility(
                    visible = state.comboCount >= 3,
                    enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    val isOverdrive = state.comboCount >= 8
                    val comboColor = if (isOverdrive) palette.ambientGlowSecondary else palette.accent
                    Box(
                        modifier = Modifier
                            .testTag("anime_combo_pill")
                            .clip(RoundedCornerShape(50))
                            .background(comboColor.copy(alpha = 0.16f))
                            .border(0.8.dp, comboColor.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isOverdrive) "${state.comboCount}× SAKUGA" else "${state.comboCount}× COMBO",
                            color = comboColor,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.9.sp
                        )
                    }
                }
            }

            // Minimal Ghost Calculation Details trigger
            AnimatedVisibility(
                visible = state.displayValue != "0" && state.errorMessage == null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Row(
                    modifier = Modifier
                        .testTag("calc_details_chip")
                        .clip(RoundedCornerShape(50))
                        .springBounceClickable(intensity = prefs.animationIntensity, onClick = onOpenDetails)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = stringResource(R.string.cd_details_popup),
                        tint = palette.accent.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Inspect",
                        color = palette.textSecondary.copy(alpha = 0.85f),
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Solved Expression Header (e.g., "12,626 × 9,595 =")
        AnimatedVisibility(
            visible = state.solvedExpression.isNotBlank(),
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                slideInVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) { -it / 2 },
            exit = fadeOut(spring(stiffness = Spring.StiffnessHigh)) + slideOutVertically { -it / 2 }
        ) {
            val styledExpr = remember(state.solvedExpression, palette.textPrimary, palette.expressionOperator) {
                buildColorizedExpression("${state.solvedExpression} =", palette.textPrimary, palette.expressionOperator)
            }
            val solvedSize = if (prefs.displayFont == DisplayFontStyle.POSTER_CONDENSED) 36.sp else 26.sp
            val solvedSpacing = if (prefs.displayFont == DisplayFontStyle.POSTER_CONDENSED) 1.8.sp else 0.5.sp
            Box(
                modifier = Modifier
                    .testTag("solved_expression_text")
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = styledExpr,
                    fontFamily = displayFont,
                    fontSize = solvedSize,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = solvedSpacing,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        drawStyle = Stroke(width = 1.8f, join = StrokeJoin.Round)
                    )
                )
                Text(
                    text = styledExpr,
                    fontFamily = displayFont,
                    fontSize = solvedSize,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = solvedSpacing,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Primary Oversized Animated Display Value
        val displayText = state.displayValue
        val baseFontSize = remember(displayText.length, prefs.displayFont) {
            val isCondensed = prefs.displayFont == DisplayFontStyle.POSTER_CONDENSED
            when {
                displayText.length <= 7 -> if (isCondensed) 96f else 72f
                displayText.length <= 10 -> if (isCondensed) 80f else 58f
                displayText.length <= 13 -> if (isCondensed) 64f else 47f
                displayText.length <= 17 -> if (isCondensed) 52f else 38f
                else -> if (isCondensed) 42f else 32f
            }
        }
        val animatedFontSize by animateFloatAsState(
            targetValue = baseFontSize,
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
            label = "displayFontSize"
        )

        val hScroll = rememberScrollState()
        LaunchedEffect(displayText) {
            hScroll.animateScrollTo(hScroll.maxValue)
        }

        val showHudBrackets = atmosphere == AnimeAtmosphere.SHADOW_MONARCH || atmosphere == AnimeAtmosphere.CYBER_MECHA
        val glitchShift = shakeOffset.value

        Box(
            modifier = Modifier
                .testTag("calculator_display_result")
                .fillMaxWidth()
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .scale(revealScale.value * clearPulse.value)
                .clip(RoundedCornerShape(24.dp))
                .drawBehind {
                    if (showHudBrackets) {
                        val bLen = 12.dp.toPx()
                        val pad = 4.dp.toPx()
                        val stroke = 1.2.dp.toPx()
                        val c = palette.accent.copy(alpha = 0.30f)
                        // Subtle ultra-fine RPG System corner brackets around the display readout
                        drawLine(c, Offset(pad, pad), Offset(pad + bLen, pad), stroke, StrokeCap.Round)
                        drawLine(c, Offset(pad, pad), Offset(pad, pad + bLen), stroke, StrokeCap.Round)
                        drawLine(c, Offset(size.width - pad, pad), Offset(size.width - pad - bLen, pad), stroke, StrokeCap.Round)
                        drawLine(c, Offset(size.width - pad, pad), Offset(size.width - pad, pad + bLen), stroke, StrokeCap.Round)
                        drawLine(c, Offset(pad, size.height - pad), Offset(pad + bLen, size.height - pad), stroke, StrokeCap.Round)
                        drawLine(c, Offset(pad, size.height - pad), Offset(pad, size.height - pad - bLen), stroke, StrokeCap.Round)
                        drawLine(c, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - bLen, size.height - pad), stroke, StrokeCap.Round)
                        drawLine(c, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - bLen), stroke, StrokeCap.Round)
                    }
                }
                .combinedClickable(
                    onClick = {
                        if (state.displayValue != "0" && state.errorMessage == null) {
                            onOpenDetails()
                        }
                    },
                    onLongClick = onCopyResult
                )
                .padding(vertical = 10.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (state.justEvaluated && displayText.length <= 18) {
                // Rolling per-character odometer display for solved results
                Row(
                    modifier = Modifier.horizontalScroll(hScroll),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val chars = displayText.toList()
                    chars.forEachIndexed { index, ch ->
                        val fromRightKey = chars.size - index
                        key(fromRightKey) {
                            AnimatedContent(
                                targetState = ch,
                                transitionSpec = {
                                    (slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) { h -> h / 2 } + fadeIn(spring(stiffness = Spring.StiffnessMedium))) togetherWith
                                        (slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { h -> -h / 2 } +
                                            fadeOut(spring(stiffness = Spring.StiffnessHigh)))
                                },
                                label = "digitRoll_$fromRightKey"
                            ) { charValue ->
                                PosterShadowedCharacter(
                                    text = charValue.toString(),
                                    fontSizeSp = animatedFontSize,
                                    fontFamily = displayFont,
                                    isOperator = charValue in setOf('+', '−', '×', '÷', '^', '='),
                                    posterShadowEnabled = prefs.posterShadowEnabled
                                )
                            }
                        }
                    }
                }
            } else {
                // Smooth scrollable colorized expression while typing
                val styledInput = remember(displayText, palette.textPrimary, palette.expressionOperator) {
                    buildColorizedExpression(displayText, palette.textPrimary, palette.expressionOperator)
                }
                val boldStrokePx = (animatedFontSize * 0.042f).coerceIn(1.8f, 4.0f)
                val inputSpacing = if (prefs.displayFont == DisplayFontStyle.POSTER_CONDENSED) 2.2.sp else 0.2.sp
                Box(
                    modifier = Modifier.horizontalScroll(hScroll),
                    contentAlignment = Alignment.Center
                ) {
                    // Anime chromatic aberration split ghosts during error shake
                    if (abs(glitchShift) > 0.6f) {
                        val splitPx = (glitchShift * 0.28f).roundToInt()
                        Text(
                            text = displayText,
                            fontFamily = displayFont,
                            fontSize = animatedFontSize.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF00E5FF).copy(alpha = 0.55f),
                            maxLines = 1,
                            softWrap = false,
                            letterSpacing = inputSpacing,
                            modifier = Modifier.offset { IntOffset(-splitPx, -2) }
                        )
                        Text(
                            text = displayText,
                            fontFamily = displayFont,
                            fontSize = animatedFontSize.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFF2A85).copy(alpha = 0.55f),
                            maxLines = 1,
                            softWrap = false,
                            letterSpacing = inputSpacing,
                            modifier = Modifier.offset { IntOffset(splitPx, 2) }
                        )
                    }
                    if (prefs.posterShadowEnabled) {
                        Text(
                            text = displayText,
                            fontFamily = displayFont,
                            fontSize = animatedFontSize.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.posterShadow.copy(alpha = if (palette.isLight) 0.36f else 0.68f),
                            maxLines = 1,
                            softWrap = false,
                            letterSpacing = inputSpacing,
                            style = TextStyle(
                                drawStyle = Stroke(width = boldStrokePx, join = StrokeJoin.Round)
                            ),
                            modifier = Modifier.offset(x = 3.dp, y = 4.dp)
                        )
                        Text(
                            text = displayText,
                            fontFamily = displayFont,
                            fontSize = animatedFontSize.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.posterShadow.copy(alpha = if (palette.isLight) 0.36f else 0.68f),
                            maxLines = 1,
                            softWrap = false,
                            letterSpacing = inputSpacing,
                            modifier = Modifier.offset(x = 3.dp, y = 4.dp)
                        )
                    }
                    // Subtle matching-color stroke pass for crisp extra-bold calculation numerals
                    Text(
                        text = styledInput,
                        fontFamily = displayFont,
                        fontSize = animatedFontSize.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        letterSpacing = inputSpacing,
                        style = TextStyle(
                            drawStyle = Stroke(width = boldStrokePx, join = StrokeJoin.Round)
                        )
                    )
                    Text(
                        text = styledInput,
                        fontFamily = displayFont,
                        fontSize = animatedFontSize.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        letterSpacing = inputSpacing,
                        style = TextStyle(
                            shadow = if (prefs.posterShadowEnabled && !palette.isLight) {
                                Shadow(
                                    color = palette.accent.copy(alpha = 0.28f),
                                    offset = Offset(0f, 0f),
                                    blurRadius = 18f
                                )
                            } else null
                        )
                    )
                }
            }
        }

        // Live Real-time Preview or Animated Error Pill
        AnimatedVisibility(
            visible = state.errorMessage != null,
            enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut() + scaleOut()
        ) {
            Row(
                modifier = Modifier
                    .testTag("error_banner")
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.errorColor.copy(alpha = 0.16f))
                    .border(1.dp, palette.errorColor.copy(alpha = 0.5f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = palette.errorColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = state.errorMessage.orEmpty(),
                    color = palette.errorColor,
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        AnimatedVisibility(
            visible = state.errorMessage == null && state.livePreview.isNotBlank() && !state.justEvaluated,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                slideInVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) { it / 2 },
            exit = fadeOut(spring(stiffness = Spring.StiffnessHigh))
        ) {
            Text(
                text = "= ${state.livePreview}",
                color = palette.textSecondary,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .testTag("live_preview_text")
                    .padding(top = 4.dp)
            )
        }

        // Signature Floating Pill Hint ("Hold the answer to copy it ×") inspired by attached reference
        AnimatedVisibility(
            visible = prefs.showCopyHint && state.justEvaluated && state.errorMessage == null,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) + scaleOut()
        ) {
            Row(
                modifier = Modifier
                    .testTag("copy_hint_pill")
                    .padding(top = 12.dp)
                    .shadow(10.dp, RoundedCornerShape(50), spotColor = Color.Black.copy(alpha = 0.35f))
                    .clip(RoundedCornerShape(50))
                    .background(palette.toastBg)
                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(50))
                    .springBounceClickable(intensity = prefs.animationIntensity, onClick = onCopyResult)
                    .padding(start = 18.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.hint_hold_to_copy),
                    color = palette.toastContent,
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .springBounceClickable(intensity = prefs.animationIntensity, onClick = onDismissCopyHint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_overlay),
                        tint = palette.toastContent.copy(alpha = 0.72f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PosterShadowedCharacter(
    text: String,
    fontSizeSp: Float,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    isOperator: Boolean,
    posterShadowEnabled: Boolean
) {
    val palette = LocalAetherPalette.current
    val fgColor = if (isOperator) palette.expressionOperator else palette.textPrimary
    val boldStrokePx = (fontSizeSp * 0.042f).coerceIn(1.8f, 4.0f)

    Box(contentAlignment = Alignment.Center) {
        if (posterShadowEnabled) {
            Text(
                text = text,
                fontFamily = fontFamily,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.posterShadow.copy(alpha = if (palette.isLight) 0.36f else 0.75f),
                letterSpacing = 1.6.sp,
                style = TextStyle(
                    drawStyle = Stroke(width = boldStrokePx, join = StrokeJoin.Round)
                ),
                modifier = Modifier.offset(x = 3.dp, y = 4.dp)
            )
            Text(
                text = text,
                fontFamily = fontFamily,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.posterShadow.copy(alpha = if (palette.isLight) 0.36f else 0.75f),
                letterSpacing = 1.6.sp,
                modifier = Modifier.offset(x = 3.dp, y = 4.dp)
            )
        }
        Text(
            text = text,
            fontFamily = fontFamily,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fgColor,
            letterSpacing = 1.6.sp,
            style = TextStyle(
                drawStyle = Stroke(width = boldStrokePx, join = StrokeJoin.Round)
            )
        )
        Text(
            text = text,
            fontFamily = fontFamily,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fgColor,
            letterSpacing = 1.6.sp,
            style = TextStyle(
                shadow = if (posterShadowEnabled && !palette.isLight) {
                    Shadow(
                        color = palette.accent.copy(alpha = 0.28f),
                        offset = Offset.Zero,
                        blurRadius = 20f
                    )
                } else null
            )
        )
    }
}

private fun buildColorizedExpression(
    expr: String,
    primaryColor: Color,
    operatorColor: Color
) = buildAnnotatedString {
    val ops = setOf('+', '−', '-', '×', '*', '÷', '/', '^', '=', '%', '!')
    expr.forEach { ch ->
        if (ch in ops) {
            withStyle(SpanStyle(color = operatorColor, fontWeight = FontWeight.ExtraBold)) {
                append(if (ch == '×' || ch == '÷' || ch == '+' || ch == '−' || ch == '=') " $ch " else "$ch")
            }
        } else {
            withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.ExtraBold)) {
                append(ch)
            }
        }
    }
}
