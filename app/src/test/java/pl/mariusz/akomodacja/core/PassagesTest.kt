package pl.mariusz.akomodacja.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PassagesTest {
    @Test fun `there are twenty different passages of about three lines`() {
        assertEquals(20, Passages.distinctBy { it.text }.size)
        Passages.forEach { assertTrue(it.reference, it.text.length in 100..200) }
    }
}
