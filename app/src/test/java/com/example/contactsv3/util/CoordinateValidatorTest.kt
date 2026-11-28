package com.example.contactsv3.util

import com.example.contactsv3.util.CoordinateValidator.Error
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoordinateValidatorTest {
    @Test fun valide() {
        val r = CoordinateValidator.validate("33.8076", "10,8451")
        assertTrue(r.ok); assertEquals(33.8076, r.latitude!!, 1e-9); assertEquals(10.8451, r.longitude!!, 1e-9)
    }
    @Test fun lesDeuxVidesEstValide() {
        val r = CoordinateValidator.validate("", " ")
        assertTrue(r.ok); assertNull(r.latitude); assertNull(r.longitude)
    }
    @Test fun incomplet() = assertEquals(Error.INCOMPLETE, CoordinateValidator.validate("10", "").error)
    @Test fun nonNumerique() {
        assertEquals(Error.LAT_NOT_NUMBER, CoordinateValidator.validate("abc", "10").error)
        assertEquals(Error.LON_NOT_NUMBER, CoordinateValidator.validate("10", "x1").error)
    }
    @Test fun horsLimites() {
        assertEquals(Error.LAT_RANGE, CoordinateValidator.validate("90.1", "0").error)
        assertEquals(Error.LAT_RANGE, CoordinateValidator.validate("-91", "0").error)
        assertEquals(Error.LON_RANGE, CoordinateValidator.validate("0", "180.5").error)
    }
    @Test fun limitesAcceptees() {
        assertTrue(CoordinateValidator.validate("-90", "180").ok)
        assertTrue(CoordinateValidator.validate("90", "-180").ok)
    }
    @Test fun nanRefuse() = assertFalse(CoordinateValidator.validate("NaN", "0").ok)
    @Test fun isValid() { assertTrue(CoordinateValidator.isValid(1.0, 2.0)); assertFalse(CoordinateValidator.isValid(null, 2.0)) }
}
