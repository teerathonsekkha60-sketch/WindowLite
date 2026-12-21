package com.winlator.litewin.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shown/hidden with a plain `if` — no AnimatedVisibility, so open/close is instant (0 ms). */
@Composable
fun StartMenu(state: ShellState, onLaunch: (AppEntry) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.width(360.dp).height(440.dp).background(LiteColors.Menu).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Pinned", color = LiteColors.Text, fontSize = 14.sp)
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.pinned, key = { it.id }) { app ->
                Box(
                    Modifier.height(72.dp).background(LiteColors.MenuTile)
                        .clickable { state.closeMenus(); onLaunch(app) },
                    contentAlignment = Alignment.Center,
                ) { Text(app.title, color = LiteColors.Text, fontSize = 11.sp, maxLines = 2) }
            }
        }
        Text(
            "Run .exe…",
            color = LiteColors.Accent, fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth().clickable { state.closeMenus(); state.explorerOpen = true }.padding(8.dp),
        )
    }
}
