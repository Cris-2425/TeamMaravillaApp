package com.example.teammaravillaapp.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ForestPaletteTests {
    private fun contrast(a: Color, b: Color): Float {
        val x = a.luminance(); val y = b.luminance()
        return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
    }
    private fun assertReadable(s: ColorScheme) {
        listOf(s.onBackground to s.background, s.onSurface to s.surface,
            s.onSurfaceVariant to s.surfaceContainer, s.onPrimary to s.primary,
            s.onSecondary to s.secondary, s.onTertiary to s.tertiary,
            s.onError to s.error).forEach { (text, background) ->
            assertTrue("Text contrast must be at least 4.5:1", contrast(text, background) >= 4.5f)
        }
    }
    @Test fun dayUsesApprovedPaletteAndReadableRoles() {
        assertEquals(Color(0xFF176B50), lightScheme.primary)
        assertEquals(Color(0xFFF2F6EF), lightScheme.background)
        assertReadable(lightScheme)
    }
    @Test fun nightUsesApprovedPaletteAndReadableRoles() {
        assertEquals(Color(0xFF8FE3B2), darkScheme.primary)
        assertEquals(Color(0xFF0B211A), darkScheme.background)
        assertReadable(darkScheme)
    }
}
