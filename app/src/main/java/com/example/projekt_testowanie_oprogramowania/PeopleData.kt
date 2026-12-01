package com.example.projekt_testowanie_oprogramowania

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.util.Calendar
import java.util.GregorianCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class PersonFields(
    val firstName: String,
    val lastName: String,
    val birthDate: String,
    val phone: String,
    val email: String,
    val address: String,
) {
    fun trimmed() = PersonFields(
        firstName.trim(), lastName.trim(), birthDate.trim(),
        phone.trim(), email.trim(), address.trim(),
    )

    fun errors(): Map<Field, String> = buildMap {
        if (firstName.isBlank()) put(Field.FirstName, "Wpisz imię.")
        if (lastName.isBlank()) put(Field.LastName, "Wpisz nazwisko.")
        val date = parseBirthDate(birthDate)
        if (date == null || date.after(Calendar.getInstance())) {
            put(Field.BirthDate, "Wpisz poprawną datę dzisiejszą lub wcześniejszą.")
        }
        if (!phone.matches(phonePattern) || phone.count { it in '0'..'9' } !in 7..15) {
            put(Field.Phone, "Wpisz numer zawierający od 7 do 15 cyfr.")
        }
        if (!email.matches(emailPattern)) put(Field.Email, "Wpisz poprawny adres e-mail.")
        if (address.isBlank()) put(Field.Address, "Wpisz adres.")
    }

    private companion object {
        val phonePattern = Regex("""\+?[0-9() .-]+""")
        val emailPattern = Regex("""[^\s@]+@[^\s@.]+(?:\.[^\s@.]+)+""")
    }
}

internal enum class Field { FirstName, LastName, BirthDate, Phone, Email, Address }

private val datePattern = Regex("""([0-9]{2})\.([0-9]{2})\.([0-9]{4})""")

internal fun parseBirthDate(value: String): Calendar? {
    val parts = datePattern.matchEntire(value)?.groupValues ?: return null
    val day = parts[1].toInt()
    val month = parts[2].toInt() - 1
    val year = parts[3].toInt()
    return try {
        GregorianCalendar().apply {
            gregorianChange = java.util.Date(Long.MIN_VALUE)
            isLenient = false
            clear()
            set(year, month, day)
            timeInMillis
        }
    } catch (_: IllegalArgumentException) {
        null
    }
}

internal data class Person(val id: Long, val fields: PersonFields) {
    val name get() = "${fields.firstName} ${fields.lastName}"
}

private class PeopleDatabase(context: Context) : SQLiteOpenHelper(context, "people.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE people (
                id INTEGER PRIMARY KEY,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                birth_date TEXT NOT NULL,
                phone TEXT NOT NULL,
                email TEXT NOT NULL,
                address TEXT NOT NULL
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun all(): List<Person> = readableDatabase.query(
        "people",
        arrayOf("id", "first_name", "last_name", "birth_date", "phone", "email", "address"),
        null, null, null, null, "id DESC",
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    Person(
                        cursor.getLong(0),
                        PersonFields(
                            cursor.getString(1), cursor.getString(2), cursor.getString(3),
                            cursor.getString(4), cursor.getString(5), cursor.getString(6),
                        ),
                    ),
                )
            }
        }
    }

    fun insert(fields: PersonFields): Person {
        val values = ContentValues().apply {
            put("first_name", fields.firstName)
            put("last_name", fields.lastName)
            put("birth_date", fields.birthDate)
            put("phone", fields.phone)
            put("email", fields.email)
            put("address", fields.address)
        }
        return Person(writableDatabase.insertOrThrow("people", null, values), fields)
    }

    fun delete(id: Long) {
        writableDatabase.delete("people", "id = ?", arrayOf(id.toString()))
    }
}

internal data class PeopleState(
    val records: List<Person>? = null,
    val busy: Boolean = false,
    val notice: Notice? = null,
)

internal enum class Notice(val message: String) {
    Saved("Dane osoby zostały zapisane."),
    Deleted("Dane osoby zostały usunięte."),
    LoadFailed("Nie udało się odczytać danych."),
    SaveFailed("Nie udało się zapisać danych."),
    DeleteFailed("Nie udało się usunąć danych."),
}

internal class PeopleViewModel(application: Application) : AndroidViewModel(application) {
    private val currentState = MutableStateFlow(PeopleState())
    val state = currentState.asStateFlow()

    init {
        reload()
    }

    fun reload() = runOperation(Notice.LoadFailed) { it.all() }

    fun save(fields: PersonFields) {
        val records = currentState.value.records ?: return
        if (fields.errors().isNotEmpty()) return
        runOperation(Notice.SaveFailed, Notice.Saved) { listOf(it.insert(fields)) + records }
    }

    fun delete(id: Long) {
        val records = currentState.value.records ?: return
        runOperation(Notice.DeleteFailed, Notice.Deleted) {
            it.delete(id)
            records.filterNot { person -> person.id == id }
        }
    }

    fun dismissNotice() {
        currentState.update { it.copy(notice = null) }
    }

    private fun runOperation(
        failure: Notice,
        success: Notice? = null,
        operation: (PeopleDatabase) -> List<Person>,
    ) {
        if (currentState.value.busy) return
        currentState.update { it.copy(busy = true, notice = null) }
        viewModelScope.launch {
            try {
                val records = withContext(Dispatchers.IO) {
                    PeopleDatabase(getApplication()).use(operation)
                }
                currentState.value = PeopleState(records = records, notice = success)
            } catch (_: SQLiteException) {
                currentState.update { it.copy(busy = false, notice = failure) }
            }
        }
    }
}
