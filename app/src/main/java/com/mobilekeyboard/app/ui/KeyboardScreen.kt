package com.mobilekeyboard.app.ui

import android.os.SystemClock
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mobilekeyboard.app.keys.Key
import com.mobilekeyboard.app.keys.KeyRepeater
import com.mobilekeyboard.app.keys.KeyStroke
import com.mobilekeyboard.app.keys.KeyboardLayout
import com.mobilekeyboard.app.keys.Page
import com.mobilekeyboard.app.keys.ShiftMode
import com.mobilekeyboard.app.keys.ShiftState

@Composable
fun KeyboardScreen(
    laptopName: String,
    connected: Boolean,
    onSend: (KeyStroke) -> Unit,
    onBack: () -> Unit,
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    val repeater = remember { KeyRepeater(scope) }
    val shift = remember { ShiftState() }
    var shiftMode by remember { mutableStateOf(ShiftMode.OFF) }
    var page by remember { mutableStateOf(Page.LETTERS) }

    LaunchedEffect(connected) {
        if (!connected) repeater.release()
    }

    fun onKeyDown(key: Key) {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        when (key) {
            Key.Shift -> {
                shift.onShiftTap(SystemClock.uptimeMillis())
                shiftMode = shift.mode
            }
            Key.ToSymbols -> page = Page.SYMBOLS
            Key.ToLetters -> page = Page.LETTERS
            else -> {
                val shiftActive = shift.consumeForKey()
                shiftMode = shift.mode
                val stroke = KeyboardLayout.strokeFor(key, shiftActive) ?: return
                repeater.press { onSend(stroke) }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("Back") }
            Column(Modifier.padding(start = 8.dp)) {
                Text(laptopName, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (connected) "Connected" else "Not connected",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Column(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val shiftActive = shiftMode != ShiftMode.OFF
            for (row in KeyboardLayout.rows(page)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (key in row) {
                        KeyButton(
                            label = KeyboardLayout.label(key, shiftActive),
                            look = lookFor(key, shiftMode),
                            enabled = connected,
                            modifier = Modifier.weight(key.weight),
                            onDown = { onKeyDown(key) },
                            onUp = { repeater.release() },
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

private enum class KeyLook { NORMAL, SHIFT_ONE_SHOT, SHIFT_LOCKED }

private fun lookFor(key: Key, shiftMode: ShiftMode): KeyLook = when {
    key != Key.Shift -> KeyLook.NORMAL
    shiftMode == ShiftMode.ONE_SHOT -> KeyLook.SHIFT_ONE_SHOT
    shiftMode == ShiftMode.LOCKED -> KeyLook.SHIFT_LOCKED
    else -> KeyLook.NORMAL
}

@Composable
private fun KeyButton(
    label: String,
    look: KeyLook,
    enabled: Boolean,
    modifier: Modifier,
    onDown: () -> Unit,
    onUp: () -> Unit,
) {
    val currentOnDown by rememberUpdatedState(onDown)
    val currentOnUp by rememberUpdatedState(onUp)
    val colors = MaterialTheme.colorScheme
    val background = when {
        !enabled -> Color(0xFFDDDDDD)
        look == KeyLook.SHIFT_ONE_SHOT -> colors.secondaryContainer
        look == KeyLook.SHIFT_LOCKED -> colors.primary
        else -> colors.surfaceVariant
    }
    val textColor = when {
        !enabled -> Color(0xFF9E9E9E)
        look == KeyLook.SHIFT_ONE_SHOT -> colors.onSecondaryContainer
        look == KeyLook.SHIFT_LOCKED -> colors.onPrimary
        else -> colors.onSurfaceVariant
    }
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = {
                            currentOnDown()
                            try {
                                tryAwaitRelease()
                            } finally {
                                currentOnUp()
                            }
                        },
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (look == KeyLook.SHIFT_LOCKED) "⇪ $label" else label,
            color = textColor,
            fontSize = 18.sp,
            fontWeight = if (look == KeyLook.NORMAL) FontWeight.Normal else FontWeight.Bold,
        )
    }
}
