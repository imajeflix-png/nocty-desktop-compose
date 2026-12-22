package platform

import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef
import com.sun.jna.platform.win32.WinUser
import java.awt.Component
import java.awt.Window

object Win32WindowHelper {
    private val isWindows: Boolean =
        System.getProperty("os.name").orEmpty().contains("Windows", ignoreCase = true)

    private const val GWL_EXSTYLE = -20
    private const val WS_EX_LAYERED = 0x00080000
    private const val WS_EX_TRANSPARENT = 0x00000020
    private const val WS_EX_TOOLWINDOW = 0x00000080
    private const val SWP_NOMOVE = 0x0002
    private const val SWP_NOSIZE = 0x0001
    private const val SWP_NOACTIVATE = 0x0010

    private fun hwnd(window: Window): WinDef.HWND? {
        if (!isWindows) return null
        val owner = window as? java.awt.Window ?: return null
        val pointer = Native.getWindowPointer(owner) ?: return null
        return WinDef.HWND(pointer)
    }

    fun setClickThrough(window: Window, enabled: Boolean): Boolean {
        if (!isWindows) return false
        val handle = hwnd(window) ?: return false
        val current = User32.INSTANCE.GetWindowLong(handle, GWL_EXSTYLE)
        val target = if (enabled) {
            current or WS_EX_LAYERED or WS_EX_TRANSPARENT or WS_EX_TOOLWINDOW
        } else {
            (current and WS_EX_TRANSPARENT.inv()) and WS_EX_TOOLWINDOW.inv()
        }
        User32.INSTANCE.SetWindowLong(handle, GWL_EXSTYLE, target)
        return true
    }

    fun setAlwaysOnTop(window: Window, enabled: Boolean): Boolean {
        if (!isWindows) return false
        val handle = hwnd(window) ?: return false
        val topMost = Pointer.createConstant(-1)
        val noTopMost = Pointer.createConstant(-2)
        val insertAfter = WinDef.HWND(if (enabled) topMost else noTopMost)
        return User32.INSTANCE.SetWindowPos(
            handle,
            insertAfter,
            0,
            0,
            0,
            0,
            SWP_NOMOVE or SWP_NOSIZE or SWP_NOACTIVATE
        )
    }

    fun resolveHwnd(window: Window): Pointer? =
        if (isWindows) Native.getWindowPointer(window) else null
}
