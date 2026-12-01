package com.example.projekt_testowanie_oprogramowania

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test

class PeopleFlowTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun recordCanBeAddedReadAfterRelaunchAndDeleted() {
        val lastName = "Testowa-${System.nanoTime()}"
        val name = "Anna $lastName"
        val fields = mapOf(
            "FirstName" to "Anna",
            "LastName" to lastName,
            "BirthDate" to "29.02.2000",
            "Phone" to "+48 555 123 456",
            "Email" to "anna.testowa@example.com",
            "Address" to "ul. Przykładowa 12, Kraków",
        )

        ActivityScenario.launch(MainActivity::class.java).use {
            click("Wyświetl listę danych")
            awaitText("Lista osób")
            compose.onNodeWithContentDescription("Wróć").performClick()
            click("Usuń osobę")
            compose.onNodeWithContentDescription("Wróć").assertIsDisplayed()
            pressBack()
            click("Dodaj osobę")
            awaitText("Zapisz osobę")
            compose.onNodeWithText("Zapisz osobę").performScrollTo().performClick()
            awaitText("Wpisz imię.")
            fields.forEach { (tag, value) ->
                compose.onNodeWithTag(tag).performScrollTo().performTextInput(value)
            }
            compose.onNodeWithText("Zapisz osobę").performScrollTo().performClick()
            awaitText(name)
            fields.values.drop(2).forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            click("Lista")
            awaitText(name)
            fields.values.drop(2).forEach { compose.onNodeWithText(it).assertIsDisplayed() }
            click("Usuń")
            awaitText(name)
            clickDeleteRecord(name)
            awaitText("Usunąć osobę?")
            click("Anuluj")
            compose.onNodeWithText(name).assertIsDisplayed()
            clickDeleteRecord(name)
            compose.onNode(hasText("Usuń osobę") and hasClickAction()).performClick()
            awaitText("Dane osoby zostały usunięte.")
            click("Lista")
            compose.onNodeWithText(name).assertDoesNotExist()
            click("Dodaj")
            awaitText("Zapisz osobę")
        }
    }

    private fun clickDeleteRecord(name: String) {
        val record = hasTestTag("person-card") and hasAnyDescendant(hasText(name))
        compose.onNode(
            hasTestTag("delete-record") and hasAnyAncestor(record),
        ).performClick()
    }

    private fun click(text: String) {
        compose.onNodeWithText(text).performClick()
    }

    private fun awaitText(text: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
