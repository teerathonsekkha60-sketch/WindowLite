package com.winlator.litewin.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Whole desktop. While a game runs, governor.desktopActive is false and this composes NOTHING,
 * so there is no layout, no draw and no clock timer — that is the "Auto-Suspend Desktop".
 *
 * Put this in a ComposeView stacked above the X server SurfaceView, and make the ComposeView
 * GONE (not just empty) while a game runs.
 */
@Composable
fun LiteShell(
    state: ShellState,
    governor: ResourceGovernor,
    onLaunch: (AppEntry) -> Unit,
    onRunningClick: (AppEntry) -> Unit,
    explorer: @Composable () -> Unit = {},
) {
    val active by governor.desktopActive.collectAsState()
    if (!active) return

    Box(Modifier.fillMaxSize().background(LiteColors.Wallpaper).clickable { state.closeMenus() }) {
        if (state.explorerOpen) explorer()
        if (state.startOpen) {
            StartMenu(state, onLaunch, Modifier.align(Alignment.BottomCenter).padding(bottom = 56.dp))
        }
        Taskbar(state, onRunningClick, Modifier.align(Alignment.BottomCenter))
    }
}
