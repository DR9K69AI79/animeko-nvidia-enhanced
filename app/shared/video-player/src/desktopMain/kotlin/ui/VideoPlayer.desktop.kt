/*
 * Copyright (C) 2024 OpenAni and contributors.
 *
 * 此源代码的使用受 GNU AFFERO GENERAL PUBLIC LICENSE version 3 许可证的约束, 可以在以下链接找到该许可证.
 * Use of this source code is governed by the GNU AGPLv3 license, which can be found at the following link.
 *
 * https://github.com/open-ani/ani/blob/main/LICENSE
 */

package me.him188.ani.app.videoplayer.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import com.sun.jna.Native
import org.openani.mediamp.InternalMediampApi
import org.openani.mediamp.MediampPlayer
import org.openani.mediamp.mpv.MpvMediampPlayer
import org.openani.mediamp.vlc.VlcMediampPlayer
import org.openani.mediamp.vlc.compose.VlcMediampPlayerSurface
import java.awt.Canvas
import java.awt.Color

@Composable
actual fun VideoPlayer(
    player: MediampPlayer,
    modifier: Modifier,
) {
    when (player) {
        is MpvMediampPlayer -> MpvPlayerSurface(player, modifier)
        is VlcMediampPlayer -> VlcMediampPlayerSurface(player, modifier = modifier)
        else -> error("Unsupported player type: ${player::class}")
    }
}

@OptIn(InternalMediampApi::class)
@Composable
private fun MpvPlayerSurface(
    player: MpvMediampPlayer,
    modifier: Modifier = Modifier,
) {
    val canvas = remember { Canvas().apply { background = Color.BLACK } }

    DisposableEffect(player, canvas) {
        onDispose {
            player.detachRenderSurface()
        }
    }

    SwingPanel(
        factory = {
            canvas.apply {
                addNotify()
                val hwnd = Native.getComponentID(this)
                player.attachRenderSurface(hwnd)
            }
        },
        modifier = modifier.fillMaxSize(),
    )
}
