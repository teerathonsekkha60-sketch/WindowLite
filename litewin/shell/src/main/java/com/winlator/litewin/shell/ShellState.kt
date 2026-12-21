package com.winlator.litewin.shell

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class AppEntry(val id: String, val title: String, val exePath: String)

class ShellState(pinned: List<AppEntry>) {
    var startOpen by mutableStateOf(false)
    var explorerOpen by mutableStateOf(false)
    val pinned = mutableStateListOf<AppEntry>().also { it.addAll(pinned) }
    val running = mutableStateListOf<AppEntry>()

    fun toggleStart() { startOpen = !startOpen }
    fun closeMenus() { startOpen = false }
}
