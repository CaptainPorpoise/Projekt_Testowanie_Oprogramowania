package com.example.projekt_testowanie_oprogramowania

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonFieldsTest {
    private val example = PersonFields(
        "Łucja", "Nowak-Kowalska", "29.02.2000",
        "+48 555 123 456", "test@example.com", "ul. Przykładowa 1\n30-001 Kraków",
    )

    @Test
    fun acceptsLeapDayAndInternationalPhone() {
        assertTrue(example.errors().isEmpty())
    }

    @Test
    fun rejectsInvalidAndFutureBirthDates() {
        for (date in listOf("29.02.1900", "31.04.2000", "01.01.0000", "1.01.2000", "01.01.9999")) {
            assertEquals(date, setOf(Field.BirthDate), example.copy(birthDate = date).errors().keys)
        }
    }

    @Test
    fun flagsEmptyAndMalformedFieldsTogether() {
        val fields = example.copy(firstName = "  ", phone = "12", email = "test@", address = "")
        assertEquals(
            setOf(Field.FirstName, Field.Phone, Field.Email, Field.Address),
            fields.trimmed().errors().keys,
        )
    }
}
