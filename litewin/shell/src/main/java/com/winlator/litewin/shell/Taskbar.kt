package com.winlator.litewin.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Taskbar(state: ShellState, onRunningClick: (AppEntry) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(48.dp).background(LiteColors.Taskbar)) {
        // centered cluster, like Windows 11
        Row(
            Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskbarButton("⊞", highlighted = state.startOpen) { state.toggleStart() }
            TaskbarButton("🗂", highlighted = state.explorerOpen) {
                state.explorerOpen = !state.explorerOpen
                state.closeMenus()
            }
            state.running.forEach { app ->
                TaskbarButton(app.title.take(1).uppercase(), highlighted = true) { onRunningClick(app) }
            }
        }
        Clock(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp))
    }
}

@Composable
private fun TaskbarButton(label: String, highlighted: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp)
            .background(if (highlighted) LiteColors.TaskbarHover else LiteColors.Taskbar)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = LiteColors.Text, fontSize = 18.sp) }
}

/** Ticks once a minute. This is the only thing in the shell that changes by itself. */
@Composable
private fun Clock(modifier: Modifier) {
    val now by produceState(Date()) {
        while (true) { value = Date(); delay(60_000) }
    }
    Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
        color = LiteColors.Text, fontSize = 13.sp, modifier = modifier)
}
