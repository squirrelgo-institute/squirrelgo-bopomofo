package com.squirelworks.lsd.kana

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class ThemeColorsTest {
    private fun luminance(argb: Int): Double {
        val r = (argb shr 16) and 0xff
        val g = (argb shr 8) and 0xff
        val b = argb and 0xff
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    @OptIn(ExperimentalTestApi::class)
    private fun render(dark: Boolean): IntArray {
        val scripts = parseKanaScripts(File("../../build/generated-bopomofo/bopomofo.json").readText())
        lateinit var pixels: IntArray
        runComposeUiTest {
            setContent { KanaApp(title = "SquirrelGo Bopomofo", scripts = scripts, strokes = emptyMap(), dark = dark) }
            waitForIdle()
            val img = onRoot().captureToImage()
            pixels = IntArray(img.width * img.height)
            img.readPixels(pixels)
        }
        return pixels
    }

    private fun dominant(pixels: IntArray): Int =
        pixels.toList().groupingBy { it }.eachCount().maxByOrNull { it.value }!!.key

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun lightModePaintsALightBackgroundBehindDarkText() {
        val pixels = render(dark = false)
        val bg = dominant(pixels)
        assertTrue((bg ushr 24) == 0xff, "background must be opaque, was %08x".format(bg))
        assertTrue(bg == lightColorScheme().background.toArgb(), "light background expected, was %08x".format(bg))
        val text = pixels.filter { it != bg && (it ushr 24) > 0x80 }
        assertTrue(text.isNotEmpty(), "expected text pixels")
        assertTrue(text.all { luminance(it) < luminance(bg) }, "light mode text must be darker than the background")
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun darkModePaintsADarkBackgroundBehindLightText() {
        val pixels = render(dark = true)
        val bg = dominant(pixels)
        assertTrue(bg == darkColorScheme().background.toArgb(), "dark background expected, was %08x".format(bg))
        val text = pixels.filter { it != bg && (it ushr 24) > 0x80 }
        assertTrue(text.isNotEmpty(), "expected text pixels")
        assertTrue(text.all { luminance(it) > luminance(bg) }, "dark mode text must be lighter than the background")
    }

}
