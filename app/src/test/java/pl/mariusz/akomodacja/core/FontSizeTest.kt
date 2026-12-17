package pl.mariusz.akomodacja.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FontSizeTest {
    @Test fun `steps by half a point`() {
        assertEquals("6 pt", FontSize.Default.label)
        assertEquals("6,5 pt", FontSize.Default.larger().label)
        assertEquals("5,5 pt", FontSize.Default.smaller().label)
    }

    @Test fun `stays between 3 and 14 points`() {
        val smallest = FontSize.of(0)
        assertEquals("3 pt", smallest.label)
        assertFalse(smallest.canShrink)
        assertEquals(smallest, smallest.smaller())

        val largest = FontSize.of(100)
        assertEquals("14 pt", largest.label)
        assertFalse(largest.canGrow)
        assertEquals(largest, largest.larger())
    }

    @Test fun `72 points make one inch`() {
        assertEquals(400f / 12, FontSize.Default.toPixels(400f), 0.001f)
    }

    @Test fun `an implausible reported density is ignored`() {
        assertEquals(403f, trustedDpi(403f, 440), 0f)
        assertEquals(440f, trustedDpi(160f, 440), 0f)
        assertEquals(440f, trustedDpi(0f, 440), 0f)
    }
}
