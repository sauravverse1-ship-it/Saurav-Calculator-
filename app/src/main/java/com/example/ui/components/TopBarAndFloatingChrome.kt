package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CalculatorMode
import com.example.ui.OverlayType
import com.example.ui.ToastMessage
import com.example.ui.animation.springBounceClickable
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun AetherTopBar(
    currentMode: CalculatorMode,
    soundEnabled: Boolean,
    toolbarExpanded: Boolean,
    onHistoryClick: () -> Unit,
    onModePillClick: () -> Unit,
    onSoundToggleClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (toolbarExpanded) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "modeArrow"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Minimal History Clock Button (matching screenshot placement)
        TopBarCircleAction(
            icon = Icons.Rounded.History,
            contentDescription = stringResource(R.string.cd_history),
            onClick = onHistoryClick,
            testTagId = "btn_history"
        )

        // Center: Minimal Mode Switcher Pill (toggles Quick-Access Floating Toolbar)
        Row(
            modifier = Modifier
                .testTag("btn_mode_switcher")
                .clip(RoundedCornerShape(50))
                .background(
                    if (toolbarExpanded) palette.accent.copy(alpha = 0.14f)
                    else palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.22f else 0.34f)
                )
                .border(
                    width = 0.8.dp,
                    color = if (toolbarExpanded) palette.accent.copy(alpha = 0.7f) else palette.surfaceBorder.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(50)
                )
                .springBounceClickable(onClick = onModePillClick)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = modeIcon(currentMode),
                contentDescription = stringResource(R.string.cd_mode_switch),
                tint = palette.accent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = currentMode.displayName,
                color = palette.textPrimary,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                letterSpacing = 0.2.sp
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = palette.textSecondary.copy(alpha = 0.8f),
                modifier = Modifier
                    .size(16.dp)
                    .rotate(arrowRotation)
            )
        }

        // Right: Sound quick-mute + Settings sliders (minimal ghost icons)
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopBarCircleAction(
                icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = stringResource(R.string.cd_sound_toggle),
                tint = if (soundEnabled) palette.textPrimary.copy(alpha = 0.88f) else palette.textSecondary.copy(alpha = 0.55f),
                onClick = onSoundToggleClick,
                testTagId = "btn_sound_quick_toggle"
            )
            TopBarCircleAction(
                icon = Icons.Rounded.Tune,
                contentDescription = stringResource(R.string.cd_settings),
                tint = palette.textPrimary.copy(alpha = 0.88f),
                onClick = onSettingsClick,
                testTagId = "btn_settings"
            )
        }
    }
}

@Composable
private fun TopBarCircleAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTagId: String,
    tint: Color = LocalAetherPalette.current.textPrimary.copy(alpha = 0.88f)
) {
    Box(
        modifier = Modifier
            .testTag(testTagId)
            .size(48.dp)
            .clip(CircleShape)
            .springBounceClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
    }
}

/**
 * Overlay #11: Quick-Access Floating Toolbar
 * Expands from the top mode pill with spring animation for instant Mode & Studio switching.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickAccessFloatingToolbar(
    visible: Boolean,
    currentMode: CalculatorMode,
    onSelectMode: (CalculatorMode) -> Unit,
    onOpenOverlay: (OverlayType) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
            slideInVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) { -it / 2 } +
            scaleIn(initialScale = 0.92f),
        exit = fadeOut() + slideOutVertically { -it / 2 } + scaleOut(targetScale = 0.94f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .testTag("floating_quick_toolbar")
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(18.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.5f))
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surfaceElevated)
                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(24.dp))
                .padding(14.dp)
        ) {
            Text(
                text = "CALCULATOR MODES",
                color = if (palette.isLight) Color(0xFFFFD54F) else palette.textSecondary,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorMode.entries.forEach { mode ->
                    val selected = mode == currentMode
                    val itemTextColor = if (selected) palette.equalsContent else Color(0xFFF8FAFC)
                    Row(
                        modifier = Modifier
                            .testTag("mode_chip_${mode.name.lowercase()}")
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.accent else Color.White.copy(alpha = 0.08f))
                            .border(
                                1.dp,
                                if (selected) palette.accent else Color.White.copy(alpha = 0.12f),
                                RoundedCornerShape(14.dp)
                            )
                            .springBounceClickable { onSelectMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = modeIcon(mode),
                            contentDescription = null,
                            tint = itemTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = mode.displayName,
                            color = itemTextColor,
                            fontFamily = OutfitFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickDockShortcut("Studio", Icons.Rounded.Palette, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.CUSTOMIZATION_STUDIO)
                }
                QuickDockShortcut("Sound", Icons.AutoMirrored.Rounded.VolumeUp, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.SOUND_PANEL)
                }
                QuickDockShortcut("Help", Icons.AutoMirrored.Rounded.HelpOutline, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.HELP_TUTORIAL)
                }
            }
        }
    }
}

@Composable
private fun QuickDockShortcut(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalAetherPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.accent.copy(alpha = 0.16f))
            .border(1.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .springBounceClickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = palette.accent, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.size(5.dp))
        Text(
            text = label,
            color = Color(0xFFF8FAFC),
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
    }
}

/**
 * Overlay #12: Animated Confirmation Toast
 */
@Composable
fun AnimatedToastOverlay(
    toast: ToastMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    AnimatedVisibility(
        visible = toast != null,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
            slideInVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) { -it } +
            scaleIn(initialScale = 0.9f),
        exit = fadeOut() + slideOutVertically { -it } + scaleOut(targetScale = 0.92f),
        modifier = modifier
    ) {
        toast?.let { msg ->
            val iconColor = if (msg.isError) palette.errorColor else palette.accent
            Row(
                modifier = Modifier
                    .testTag("animated_toast")
                    .shadow(14.dp, RoundedCornerShape(50), spotColor = Color.Black.copy(alpha = 0.45f))
                    .clip(RoundedCornerShape(50))
                    .background(palette.toastBg)
                    .border(1.dp, iconColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .springBounceClickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (msg.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = msg.text,
                    color = palette.toastContent,
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
            }
        }
    }
}

fun modeIcon(mode: CalculatorMode): ImageVector = when (mode) {
    CalculatorMode.STANDARD -> Icons.Rounded.Calculate
    CalculatorMode.SCIENTIFIC -> Icons.Rounded.Functions
    CalculatorMode.PROGRAMMER -> Icons.Rounded.Code
    CalculatorMode.PERCENTAGE -> Icons.Rounded.Percent
    CalculatorMode.UNITS -> Icons.Rounded.Straighten
    CalculatorMode.DATE_TIME -> Icons.Rounded.CalendarMonth
}
