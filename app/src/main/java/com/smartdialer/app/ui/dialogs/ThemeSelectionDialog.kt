package com.smartdialer.app.ui.dialogs

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.smartdialer.app.data.repository.AppSettingsPreferences
import com.smartdialer.app.ui.theme.AppThemePalette
import com.smartdialer.app.ui.theme.AppThemeRegistry
import com.smartdialer.app.ui.theme.LocalAppTheme
import com.smartdialer.app.ui.theme.ThemeCategory
import com.smartdialer.app.ui.theme.animatePalette
import com.smartdialer.app.ui.theme.rememberResolvedPalette

private enum class ThemeFilter(val label: String) { ALL("All"), DARK("Dark"), LIGHT("Light"), DYNAMIC("Dynamic") }

@Composable
fun ThemeSelectionDialog(
    appSettings: AppSettingsPreferences,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val view = LocalView.current
    val context = LocalContext.current
    val activeTheme = LocalAppTheme.current

    var selectedTheme by remember { mutableStateOf(appSettings.callerTheme) }
    var filter by remember { mutableStateOf(ThemeFilter.ALL) }

    // Live preview uses the real resolved colors (Material You / Follow-system included)
    val previewPalette = animatePalette(rememberResolvedPalette(selectedTheme))

    val visibleThemes = AppThemeRegistry.all.filter {
        when (filter) {
            ThemeFilter.ALL -> true
            ThemeFilter.DARK -> it.category == ThemeCategory.DARK
            ThemeFilter.LIGHT -> it.category == ThemeCategory.LIGHT
            ThemeFilter.DYNAMIC -> it.category == ThemeCategory.DYNAMIC
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = activeTheme.cardBackground),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ---------- Header ----------
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(listOf(activeTheme.primary, activeTheme.secondaryAccent))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Theme Studio", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = activeTheme.textPrimary)
                        Text(
                            "${AppThemeRegistry.all.size} skins • live preview",
                            fontSize = 12.sp,
                            color = activeTheme.textMuted
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ---------- Live preview (dialer + caller screen) ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniDialerPreview(previewPalette, Modifier.weight(1f))
                    MiniCallerPreview(previewPalette, Modifier.weight(1f))
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = previewPalette.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = activeTheme.textPrimary
                )
                Text(
                    text = AppThemeRegistry.getPalette(selectedTheme).description,
                    fontSize = 12.sp,
                    color = activeTheme.textMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(14.dp))

                // ---------- Filter chips ----------
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeFilter.values().forEach { f ->
                        val isOn = f == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isOn) activeTheme.primary else activeTheme.surface)
                                .border(1.dp, if (isOn) activeTheme.primary else activeTheme.divider, RoundedCornerShape(50))
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    filter = f
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                f.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isOn) activeTheme.onPrimary else activeTheme.textSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ---------- Theme grid (2 columns, no nested lazy layout) ----------
                visibleThemes.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { palette ->
                            val supported = AppThemeRegistry.isSupported(palette)
                            ThemeCard(
                                palette = palette,
                                isSelected = palette.id == selectedTheme,
                                supported = supported,
                                activeTheme = activeTheme,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (supported) {
                                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                        selectedTheme = palette.id
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "${palette.name} needs Android 12 or newer",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(18.dp))

                // ---------- Actions ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = activeTheme.surface)
                    ) {
                        Text("Cancel", color = activeTheme.textPrimary, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            appSettings.callerTheme = selectedTheme
                            onSaved()
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = previewPalette.primary)
                    ) {
                        Text("Apply Theme", color = previewPalette.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeCard(
    palette: AppThemePalette,
    isSelected: Boolean,
    supported: Boolean,
    activeTheme: AppThemePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.97f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "themeCardScale"
    )
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .scale(scale)
            .alpha(if (supported) 1f else 0.5f)
            .clip(shape)
            .background(if (isSelected) activeTheme.primaryUltraLight else activeTheme.surface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                brush = if (isSelected) {
                    Brush.linearGradient(listOf(palette.primary, palette.secondaryAccent))
                } else {
                    Brush.linearGradient(listOf(activeTheme.divider, activeTheme.divider))
                },
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        // Swatch
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.7f)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(palette.callerScreenGradient))
        ) {
            // Background band
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.horizontalGradient(palette.backgroundGradient))
            )
            // Accent dots
            Row(
                modifier = Modifier
                    .align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf(palette.primary, palette.secondaryAccent, palette.callButtonColor).forEach { c ->
                    Box(
                        Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    )
                }
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(palette.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = palette.onPrimary, modifier = Modifier.size(13.dp))
                }
            }
            if (!supported) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Not supported",
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(7.dp))
        Text(
            text = palette.name,
            fontSize = 12.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = activeTheme.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        val badge = palette.badge
        if (badge != null) {
            Spacer(Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(palette.primary.copy(alpha = 0.18f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (activeTheme.isDark) palette.primaryLight else palette.primary
                )
            }
        }
    }
}

/** Tiny phone mock-up of the main dialer with the candidate palette. */
@Composable
private fun MiniDialerPreview(p: AppThemePalette, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .aspectRatio(0.56f)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(p.backgroundGradient))
            .border(1.dp, p.divider, RoundedCornerShape(18.dp))
    ) {
        // Top bar
        Box(
            Modifier
                .fillMaxWidth()
                .background(p.topBarBg)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Column {
                Box(Modifier.width(46.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(p.textPrimary))
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.width(22.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(p.primary))
                    Box(Modifier.width(18.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(p.textMuted))
                    Box(Modifier.width(20.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(p.textMuted))
                }
            }
        }
        Spacer(Modifier.weight(1f))
        // Number display
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .width(64.dp)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(p.textPrimary.copy(alpha = 0.85f))
        )
        Spacer(Modifier.height(10.dp))
        // Keypad 3x4
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(4) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    repeat(3) {
                        Box(
                            Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(p.dialpadButtonBg)
                                .border(0.5.dp, p.divider, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.size(4.dp).clip(CircleShape).background(p.dialpadText))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .size(24.dp)
                .clip(CircleShape)
                .background(p.callButtonColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(10.dp).background(p.bottomBarBg))
    }
}

/** Tiny animated mock-up of the incoming-call screen. */
@Composable
private fun MiniCallerPreview(p: AppThemePalette, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "miniCaller")
    val ring by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "ring"
    )
    val shift by transition.animateFloat(
        initialValue = -200f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(tween(4000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "shift"
    )
    val bg = if (p.animatedCallerBackground) {
        Brush.verticalGradient(
            colors = p.callerScreenGradient + p.callerScreenGradient.first(),
            startY = shift,
            endY = shift + 700f
        )
    } else {
        Brush.verticalGradient(p.callerScreenGradient)
    }

    Box(
        modifier = modifier
            .aspectRatio(0.56f)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(1.dp, p.callerAccent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size((40 + 22 * ring).dp)
                        .clip(CircleShape)
                        .border(1.5.dp, p.callerAccent.copy(alpha = (1f - ring) * 0.7f), CircleShape)
                )
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(p.callerAccent, p.primaryLight))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.width(58.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.White))
            Spacer(Modifier.height(5.dp))
            Box(Modifier.width(38.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.55f)))
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(p.callerButtonBg))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                Box(
                    Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFEF4444)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
                Box(
                    Modifier.size(24.dp).clip(CircleShape).background(p.callButtonColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}
