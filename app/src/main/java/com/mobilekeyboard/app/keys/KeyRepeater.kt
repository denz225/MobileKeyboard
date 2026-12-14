package com.mobilekeyboard.app.keys

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Sends a key once on press, then repeatedly every [intervalMs] after
 * [initialDelayMs] until released.
 */
class KeyRepeater(
    private val scope: CoroutineScope,
    private val initialDelayMs: Long = 500L,
    private val intervalMs: Long = 50L,
) {
    private var job: Job? = null

    fun press(send: () -> Unit) {
        job?.cancel()
        send()
        job = scope.launch {
            delay(initialDelayMs)
            while (isActive) {
                send()
                delay(intervalMs)
            }
        }
    }

    fun release() {
        job?.cancel()
        job = null
    }
}
