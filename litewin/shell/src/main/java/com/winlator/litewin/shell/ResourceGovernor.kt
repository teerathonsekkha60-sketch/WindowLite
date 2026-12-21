package com.winlator.litewin.shell

import android.os.Build
import android.os.Process
import android.view.Surface
import android.view.SurfaceHolder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Whatever draws the X server output (SurfaceView in Winlator). */
interface FrameTarget {
    fun setFixedSize(width: Int, height: Int)
    /** null = no cap (game running). Android treats this as a hint to the display, not a hard cap. */
    fun setFrameRate(fps: Float?)
}

class SurfaceFrameTarget(private val holder: SurfaceHolder) : FrameTarget {
    override fun setFixedSize(width: Int, height: Int) = holder.setFixedSize(width, height) // GPU upscales for free

    override fun setFrameRate(fps: Float?) {
        if (Build.VERSION.SDK_INT >= 30) {
            holder.surface.setFrameRate(fps ?: 0f, Surface.FRAME_RATE_COMPATIBILITY_DEFAULT)
        }
    }
}

class ResourceGovernor(
    private val target: FrameTarget,
    private val desktopWidth: Int,
    private val desktopHeight: Int,
    private val desktopFps: Float = 30f,
) {
    private val _desktopActive = MutableStateFlow(true)
    /** The shell composes nothing while this is false, so Compose stops drawing entirely. */
    val desktopActive: StateFlow<Boolean> = _desktopActive

    private val frozen = mutableSetOf<Int>()

    fun enterDesktopMode() {
        target.setFixedSize(desktopWidth, desktopHeight)
        target.setFrameRate(desktopFps)
        _desktopActive.value = true
    }

    /**
     * @param desktopHelperPids helper processes that only serve the desktop (e.g. explorer.exe if you still run it).
     * Never pass the game's pid or the wineserver of the prefix the game runs in.
     */
    fun onAppLaunched(gameWidth: Int, gameHeight: Int, desktopHelperPids: Collection<Int> = emptyList()) {
        _desktopActive.value = false
        target.setFixedSize(gameWidth, gameHeight)
        target.setFrameRate(null)
        for (pid in desktopHelperPids) {
            Process.sendSignal(pid, SIGSTOP)
            frozen += pid
        }
    }

    fun onAppExited() {
        for (pid in frozen) Process.sendSignal(pid, SIGCONT)
        frozen.clear()
        enterDesktopMode()
    }

    private companion object {
        const val SIGSTOP = 19 // Linux arm64
        const val SIGCONT = 18
    }
}
