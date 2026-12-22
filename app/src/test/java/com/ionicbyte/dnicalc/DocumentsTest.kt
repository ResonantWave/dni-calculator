package com.ionicbyte.dnicalc

import org.junit.Assert.*
import org.junit.Test

class DocumentsTest {
    @Test fun allRemainders() {
        "TRWAGMYFPDXBNJZSQVHLCKE".forEachIndexed { index, letter ->
            val body = index.toString().padStart(8, '0')
            assertEquals(body + letter, Documents.calculate(body))
        }
    }

    @Test fun formattedInput() {
        assertEquals("12345678Z", Documents.calculate("12.345.678"))
        assertEquals(Check(Kind.DNI, true), Documents.check(" 12.345.678-z "))
        assertEquals(Check(Kind.DNI, false), Documents.check("12345678A"))
        assertEquals("00000000T", Documents.calculate("00000000"))
    }

    @Test fun foreigners() {
        for (value in listOf("X1234567L", "Y1234567X", "Z1234567R")) {
            assertEquals(value, Documents.calculate(value.dropLast(1).lowercase()))
            assertEquals(Check(Kind.NIE, true), Documents.check(value))
        }
        assertEquals(Check(Kind.NIE, false), Documents.check("X1234567F"))
    }

    @Test fun companies() {
        for (id in listOf("A58818501", "B12345674", "P1234567D", "C12345674", "C1234567D", "Q0000000J"))
            assertEquals(id, Check(Kind.ENTITY, true), Documents.check(id))
        for (id in listOf("A58818502", "B1234567D", "P12345674", "Q0000000A"))
            assertEquals(id, Check(Kind.ENTITY, false), Documents.check(id))
    }

    @Test fun malformed() {
        for (value in listOf("", " ", "1234567", "1234567890", "12+345678", "O1234567D", "X1234X67L", "ß1234567")) {
            assertNull(Documents.calculate(value))
            assertNull(Documents.check(value))
        }
    }

    @Test fun editingInvalidatesResults() {
        val model = DocumentModel()
        model.edit("12345678")
        model.calculate()
        assertEquals("12345678Z", model.screen.value.result)
        model.edit("12345677")
        assertNull(model.screen.value.result)
        model.mode(true)
        assertEquals("", model.screen.value.body)
    }
}
