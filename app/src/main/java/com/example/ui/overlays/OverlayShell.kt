package com.example.ui.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.History
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import com.example.R
import com.example.audio.HapticType
import com.example.audio.SoundEffect
import com.example.data.AnimeAtmosphere
import com.example.data.CalculatorPreferences
import com.example.data.local.CalculationHistoryEntity
import com.example.ui.CalculatorUiState
import com.example.ui.OverlayType
import com.example.ui.animation.springBounceClickable
import com.example.ui.components.CalcKeyCategory
import com.example.ui.components.TactileCalcKey
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.LocalAnimeAtmosphere
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.SpaceGroteskFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GlassBottomSheetOverlay(
    visible: Boolean,
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalAetherPalette.current
    val atmosphere = LocalAnimeAtmosphere.current
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    val isSystemHud = atmosphere == AnimeAtmosphere.SHADOW_MONARCH || atmosphere == AnimeAtmosphere.CYBER_MECHA
    val hudHeaderTag = when (atmosphere) {
        AnimeAtmosphere.SHADOW_MONARCH -> "[ SYSTEM WINDOW ]"
        AnimeAtmosphere.BREATHING_ARTS -> "[ BREATHING FORM ]"
        AnimeAtmosphere.CRIMSON_RIPCORD -> "[ DEVIL CONTRACT ]"
        AnimeAtmosphere.ZERO_RETURN -> "[ RETURN POINT ]"
        AnimeAtmosphere.CYBER_MECHA -> "[ TERMINAL HUD ]"
        else -> null
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
        exit = fadeOut(spring(stiffness = Spring.StiffnessMedium))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.64f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            var dragOffset by remember { mutableFloatStateOf(0f) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .animateEnterExit(
                        enter = slideInVertically(
                            spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow)
                        ) { it },
                        exit = slideOutVertically { it }
                    )
                    .shadow(24.dp, RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(Color(0xF6111420))
                    .border(
                        width = if (isSystemHud) 1.4.dp else 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                palette.accent.copy(alpha = 0.55f),
                                palette.ambientGlowSecondary.copy(alpha = 0.40f),
                                palette.accent.copy(alpha = 0.55f)
                            )
                        ),
                        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (dragOffset > 110f) onDismiss()
                                dragOffset = 0f
                            },
                            onVerticalDrag = { _, delta ->
                                if (delta > 0) dragOffset += delta
                            }
                        )
                    }
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Drag handle pill (tinted with active anime accent)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(46.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.52f))
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (hudHeaderTag != null) {
                            Text(
                                text = hudHeaderTag,
                                color = palette.accent,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp
                            )
                        }
                        Text(
                            text = title,
                            color = Color(0xFFF8FAFC),
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                color = Color(0xFF94A3B8),
                                fontFamily = OutfitFamily,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        headerAction?.invoke()
                        Box(
                            modifier = Modifier
                                .testTag("overlay_close_btn")
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.09f))
                                .springBounceClickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_overlay),
                                tint = Color(0xFFE2E8F0),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                content()
            }
        }
    }
}

@Composable
fun GlassDialogOverlay(
    visible: Boolean,
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalAetherPalette.current
    val atmosphere = LocalAnimeAtmosphere.current
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    val isSystemHud = atmosphere == AnimeAtmosphere.SHADOW_MONARCH || atmosphere == AnimeAtmosphere.CYBER_MECHA
    val hudHeaderTag = when (atmosphere) {
        AnimeAtmosphere.SHADOW_MONARCH -> "[ SYSTEM NOTICE ]"
        AnimeAtmosphere.BREATHING_ARTS -> "[ BREATHING ARTS ]"
        AnimeAtmosphere.CRIMSON_RIPCORD -> "[ PUBLIC SAFETY HUD ]"
        AnimeAtmosphere.ZERO_RETURN -> "[ CHECKPOINT ]"
        else -> null
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
        exit = fadeOut(spring(stiffness = Spring.StiffnessMedium))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .animateEnterExit(
                        enter = scaleIn(
                            spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
                            initialScale = 0.85f
                        ) + fadeIn(),
                        exit = scaleOut(targetScale = 0.92f) + fadeOut()
                    )
                    .shadow(26.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xF7111420))
                    .border(
                        width = if (isSystemHud) 1.5.dp else 1.1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                palette.accent.copy(alpha = 0.62f),
                                palette.ambientGlowSecondary.copy(alpha = 0.42f)
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .drawBehind {
                        if (isSystemHud) {
                            val b = 16.dp.toPx()
                            val p = 8.dp.toPx()
                            val s = 2.dp.toPx()
                            val c = palette.accent.copy(alpha = 0.72f)
                            drawLine(c, Offset(p, p), Offset(p + b, p), s, StrokeCap.Round)
                            drawLine(c, Offset(p, p), Offset(p, p + b), s, StrokeCap.Round)
                            drawLine(c, Offset(size.width - p, p), Offset(size.width - p - b, p), s, StrokeCap.Round)
                            drawLine(c, Offset(size.width - p, p), Offset(size.width - p, p + b), s, StrokeCap.Round)
                            drawLine(c, Offset(p, size.height - p), Offset(p + b, size.height - p), s, StrokeCap.Round)
                            drawLine(c, Offset(p, size.height - p), Offset(p, size.height - p - b), s, StrokeCap.Round)
                            drawLine(c, Offset(size.width - p, size.height - p), Offset(size.width - p - b, size.height - p), s, StrokeCap.Round)
                            drawLine(c, Offset(size.width - p, size.height - p), Offset(size.width - p, size.height - p - b), s, StrokeCap.Round)
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (hudHeaderTag != null) {
                            Text(
                                text = hudHeaderTag,
                                color = palette.accent,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp
                            )
                        }
                        Text(
                            text = title,
                            color = Color(0xFFF8FAFC),
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                color = Color(0xFF94A3B8),
                                fontFamily = OutfitFamily,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .testTag("dialog_close_btn")
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.09f))
                            .springBounceClickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_overlay),
                            tint = Color(0xFFE2E8F0),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                content()
            }
        }
    }
}

/**
 * Overlay #1: Floating Settings Overlay
 */
@Composable
fun FloatingSettingsOverlay(
    visible: Boolean,
    prefs: CalculatorPreferences,
    onDismiss: () -> Unit,
    onOpenOverlay: (OverlayType) -> Unit,
    onCopyDeveloperEmail: (String) -> Unit,
    onUpdatePrefs: (SoundEffect, HapticType, (CalculatorPreferences) -> CalculatorPreferences) -> Unit
) {
    val palette = LocalAetherPalette.current
    GlassDialogOverlay(
        visible = visible,
        title = "Control Center",
        subtitle = "Themes, sound engine, haptics & formatting",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Featured Customization Studio Launcher
            Row(
                modifier = Modifier
                    .testTag("open_studio_card")
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.accent.copy(alpha = 0.18f))
                    .border(1.dp, palette.accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .springBounceClickable { onOpenOverlay(OverlayType.CUSTOMIZATION_STUDIO) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(palette.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.equalsContent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Customization Studio",
                        color = Color(0xFFF8FAFC),
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Live preview for themes, fonts, shapes & motion",
                        color = Color(0xFFCBD5E1),
                        fontFamily = OutfitFamily,
                        fontSize = 12.sp
                    )
                }
            }

            // Grid of 6 Specialized Panel Launchers
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsTile("Themes", prefs.themeId.displayName, Icons.Rounded.Palette, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.THEME_PANEL)
                }
                SettingsTile("Sound", prefs.soundProfile.displayName, Icons.AutoMirrored.Rounded.VolumeUp, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.SOUND_PANEL)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsTile("Haptics", prefs.hapticIntensity.displayName, Icons.Rounded.Vibration, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.HAPTIC_PANEL)
                }
                SettingsTile("Format", prefs.groupingStyle.displayName, Icons.Rounded.FormatListNumbered, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.FORMATTING_PANEL)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsTile("Memory", "Slots & MR", Icons.Rounded.Memory, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.MEMORY_PANEL)
                }
                SettingsTile("Shortcuts", "Keyboard", Icons.Rounded.Keyboard, Modifier.weight(1f)) {
                    onOpenOverlay(OverlayType.KEYBOARD_SHORTCUTS)
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Quick Live Switches
            SettingsSwitchRow(
                label = "Sound Effects",
                checked = prefs.soundEnabled,
                onCheckedChange = { v -> onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(soundEnabled = v) } }
            )
            SettingsSwitchRow(
                label = "Haptic Feedback",
                checked = prefs.hapticEnabled,
                onCheckedChange = { v -> onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(hapticEnabled = v) } }
            )
            SettingsSwitchRow(
                label = "Ambient Anime FX & Particles",
                checked = prefs.backgroundEffectsEnabled,
                onCheckedChange = { v -> onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(backgroundEffectsEnabled = v) } }
            )
            SettingsSwitchRow(
                label = "Sakuga Impact Flashes",
                subtitle = "Brief manga impact flash on Equals",
                checked = prefs.impactFlashEnabled,
                onCheckedChange = { v -> onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(impactFlashEnabled = v) } }
            )
            SettingsSwitchRow(
                label = "3D Display Shadow",
                checked = prefs.posterShadowEnabled,
                onCheckedChange = { v -> onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(posterShadowEnabled = v) } }
            )

            // Interactive Guide launcher
            Row(
                modifier = Modifier
                    .testTag("open_help_btn")
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .springBounceClickable { onOpenOverlay(OverlayType.HELP_TUTORIAL) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                Text(
                    text = "Interactive Gestures & Tutorial",
                    color = Color(0xFFE2E8F0),
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
            }

            // Developer Details Section
            DeveloperDetailsCard(onCopyEmail = onCopyDeveloperEmail)
        }
    }
}

@Composable
private fun DeveloperDetailsCard(
    onCopyEmail: (String) -> Unit
) {
    val palette = LocalAetherPalette.current
    val context = LocalContext.current
    val devEmail = stringResource(R.string.dev_email)
    val devInstagram = stringResource(R.string.dev_instagram)
    val devInstagramUrl = stringResource(R.string.dev_instagram_url)

    Column(
        modifier = Modifier
            .testTag("developer_details_card")
            .fillMaxWidth()
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, palette.accent.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dev_section_title),
                color = palette.accent,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(palette.accent.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.dev_version),
                    color = palette.accent,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(palette.accent, palette.ambientGlowSecondary))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SV",
                    color = palette.equalsContent,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.dev_name),
                    color = Color(0xFFF8FAFC),
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = stringResource(R.string.dev_role),
                    color = Color(0xFF94A3B8),
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp
                )
            }
        }

        // Interactive Contact & Copy Email Row
        Row(
            modifier = Modifier
                .testTag("dev_email_row")
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(0.8.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(12.dp))
                .springBounceClickable { onCopyEmail(devEmail) }
                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MailOutline,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = devEmail,
                    color = Color(0xFFE2E8F0),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .testTag("dev_copy_email_btn")
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.07f))
                        .springBounceClickable { onCopyEmail(devEmail) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_dev_email),
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .testTag("dev_mailto_btn")
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.18f))
                        .springBounceClickable {
                            val mailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$devEmail"))
                            val launched = runCatching { context.startActivity(mailIntent) }.isSuccess
                            if (!launched) onCopyEmail(devEmail)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MailOutline,
                        contentDescription = stringResource(R.string.cd_email_developer),
                        tint = palette.accent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Interactive Instagram Profile Row
        Row(
            modifier = Modifier
                .testTag("dev_instagram_row")
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(0.8.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(12.dp))
                .springBounceClickable {
                    val igIntent = Intent(Intent.ACTION_VIEW, Uri.parse(devInstagramUrl))
                    val launched = runCatching { context.startActivity(igIntent) }.isSuccess
                    if (!launched) onCopyEmail(devInstagram)
                }
                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AlternateEmail,
                    contentDescription = null,
                    tint = palette.ambientGlowSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Column {
                    Text(
                        text = "Instagram",
                        color = Color(0xFF94A3B8),
                        fontFamily = OutfitFamily,
                        fontSize = 10.sp
                    )
                    Text(
                        text = devInstagram,
                        color = Color(0xFFE2E8F0),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .testTag("dev_copy_instagram_btn")
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.07f))
                        .springBounceClickable { onCopyEmail(devInstagram) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_dev_instagram),
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .testTag("dev_open_instagram_btn")
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(palette.ambientGlowSecondary.copy(alpha = 0.18f))
                        .springBounceClickable {
                            val igIntent = Intent(Intent.ACTION_VIEW, Uri.parse(devInstagramUrl))
                            val launched = runCatching { context.startActivity(igIntent) }.isSuccess
                            if (!launched) onCopyEmail(devInstagram)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = stringResource(R.string.cd_open_dev_instagram),
                        tint = palette.ambientGlowSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsTile(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalAetherPalette.current
    Column(
        modifier = modifier
            .testTag("settings_tile_${title.lowercase()}")
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
            .springBounceClickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Icon(icon, contentDescription = title, tint = palette.accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, color = Color(0xFFF8FAFC), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text(value, color = Color(0xFF94A3B8), fontFamily = OutfitFamily, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null
) {
    val palette = LocalAetherPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .springBounceClickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = Color(0xFFF1F5F9), fontFamily = OutfitFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            if (subtitle != null) {
                Text(subtitle, color = Color(0xFF94A3B8), fontFamily = OutfitFamily, fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.equalsContent,
                checkedTrackColor = palette.accent
            )
        )
    }
}

/**
 * Overlay #2: Calculation History Bottom Sheet
 */
@Composable
fun CalculationHistorySheet(
    visible: Boolean,
    history: List<CalculationHistoryEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onReuseExpression: (CalculationHistoryEntity) -> Unit,
    onReuseResult: (CalculationHistoryEntity) -> Unit,
    onCopyResult: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit
) {
    val palette = LocalAetherPalette.current
    val filtered = remember(history, searchQuery) {
        if (searchQuery.isBlank()) history
        else history.filter {
            it.expression.contains(searchQuery, ignoreCase = true) ||
                it.result.contains(searchQuery, ignoreCase = true)
        }
    }
    val timeFormatter = remember { SimpleDateFormat("HH:mm · MMM d", Locale.getDefault()) }

    GlassBottomSheetOverlay(
        visible = visible,
        title = "History",
        subtitle = "${history.size} saved calculations",
        onDismiss = onDismiss,
        headerAction = {
            if (history.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .testTag("history_clear_all_btn")
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.errorColor.copy(alpha = 0.16f))
                        .springBounceClickable(onClick = onClearAll)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = palette.errorColor, modifier = Modifier.size(15.dp))
                        Text("Clear", color = palette.errorColor, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }
            }
        }
    ) {
        if (history.isNotEmpty()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search expressions or results…", color = Color(0xFF64748B), fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                    focusedTextColor = Color(0xFFF8FAFC),
                    unfocusedTextColor = Color(0xFFF8FAFC)
                ),
                modifier = Modifier
                    .testTag("history_search_input")
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = palette.accent, modifier = Modifier.size(30.dp))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.empty_history_title),
                    color = Color(0xFFF8FAFC),
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.empty_history_subtitle),
                    color = Color(0xFF94A3B8),
                    fontFamily = OutfitFamily,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Column(
                        modifier = Modifier
                            .testTag("history_item_${item.id}")
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp))
                            .springBounceClickable { onReuseResult(item) }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = timeFormatter.format(Date(item.timestamp)),
                                color = Color(0xFF64748B),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Edit expr",
                                    color = palette.accent,
                                    fontFamily = SpaceGroteskFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.accent.copy(alpha = 0.14f))
                                        .springBounceClickable { onReuseExpression(item) }
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_result),
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .springBounceClickable { onCopyResult(item.result) }
                                )
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete history entry",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .springBounceClickable { onDeleteItem(item.id) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${item.expression} =",
                            color = Color(0xFF94A3B8),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.result,
                            color = Color(0xFFF8FAFC),
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Overlay #3: Scientific Functions Overlay (slides smoothly over Standard Mode)
 */
@Composable
fun ScientificFunctionsOverlay(
    visible: Boolean,
    state: CalculatorUiState,
    prefs: CalculatorPreferences,
    onDismiss: () -> Unit,
    onSciFunction: (String) -> Unit,
    onOperator: (String) -> Unit,
    onExplicitParen: (String) -> Unit,
    onToggleInverse: () -> Unit,
    onToggleAngleUnit: () -> Unit
) {
    val inv = state.isInverseTrig
    GlassBottomSheetOverlay(
        visible = visible,
        title = "Scientific Instrument",
        subtitle = "Tap any function to insert into your expression",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OverlaySciButton("2nd", prefs, isActive = inv, modifier = Modifier.weight(1f)) { onToggleInverse() }
                OverlaySciButton(if (prefs.useRadians) "RAD" else "DEG", prefs, isActive = prefs.useRadians, modifier = Modifier.weight(1f)) { onToggleAngleUnit() }
                OverlaySciButton("(", prefs, modifier = Modifier.weight(1f)) { onExplicitParen("(") }
                OverlaySciButton(")", prefs, modifier = Modifier.weight(1f)) { onExplicitParen(")") }
            }
            Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OverlaySciButton(if (inv) "sin⁻¹" else "sin", prefs, modifier = Modifier.weight(1f)) { onSciFunction(if (inv) "asin" else "sin"); onDismiss() }
                OverlaySciButton(if (inv) "cos⁻¹" else "cos", prefs, modifier = Modifier.weight(1f)) { onSciFunction(if (inv) "acos" else "cos"); onDismiss() }
                OverlaySciButton(if (inv) "tan⁻¹" else "tan", prefs, modifier = Modifier.weight(1f)) { onSciFunction(if (inv) "atan" else "tan"); onDismiss() }
                OverlaySciButton("sinh", prefs, modifier = Modifier.weight(1f)) { onSciFunction("sinh"); onDismiss() }
            }
            Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OverlaySciButton("log", prefs, modifier = Modifier.weight(1f)) { onSciFunction("log"); onDismiss() }
                OverlaySciButton("ln", prefs, modifier = Modifier.weight(1f)) { onSciFunction("ln"); onDismiss() }
                OverlaySciButton("√", prefs, modifier = Modifier.weight(1f)) { onSciFunction("sqrt"); onDismiss() }
                OverlaySciButton("∛", prefs, modifier = Modifier.weight(1f)) { onSciFunction("cbrt"); onDismiss() }
            }
            Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OverlaySciButton("x²", prefs, modifier = Modifier.weight(1f)) { onSciFunction("²"); onDismiss() }
                OverlaySciButton("x³", prefs, modifier = Modifier.weight(1f)) { onSciFunction("³"); onDismiss() }
                OverlaySciButton("xʸ", prefs, modifier = Modifier.weight(1f)) { onOperator("^"); onDismiss() }
                OverlaySciButton("n!", prefs, modifier = Modifier.weight(1f)) { onSciFunction("!"); onDismiss() }
            }
            Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OverlaySciButton("π", prefs, modifier = Modifier.weight(1f)) { onSciFunction("π"); onDismiss() }
                OverlaySciButton("e", prefs, modifier = Modifier.weight(1f)) { onSciFunction("e"); onDismiss() }
                OverlaySciButton("1/x", prefs, modifier = Modifier.weight(1f)) { onSciFunction("⁻¹"); onDismiss() }
                OverlaySciButton("|x|", prefs, modifier = Modifier.weight(1f)) { onSciFunction("abs"); onDismiss() }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun OverlaySciButton(
    label: String,
    prefs: CalculatorPreferences,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    TactileCalcKey(
        label = label,
        category = CalcKeyCategory.SCIENTIFIC,
        shapeStyle = prefs.buttonShape,
        animationIntensity = prefs.animationIntensity,
        displayFontStyle = prefs.displayFont,
        isActiveHighlight = isActive,
        onClick = onClick,
        fontSize = 15.sp,
        testTagId = "overlay_sci_$label",
        modifier = modifier
    )
}
