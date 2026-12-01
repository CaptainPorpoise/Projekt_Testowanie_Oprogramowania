package com.example.projekt_testowanie_oprogramowania

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Locale

private val screenPadding = PaddingValues(start = 22.dp, top = 14.dp, end = 22.dp, bottom = 28.dp)

@Composable
internal fun HomeScreen(records: List<Person>?, onNavigate: (Screen) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(screenPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(
                    "Dane osobowe",
                    fontFamily = FontFamily.Serif,
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    modifier = Modifier.semantics { heading() },
                )
                Text("Przechowuj i przeglądaj dane osób na tym urządzeniu.")
                records?.let { Text(recordCount(it.size), style = MaterialTheme.typography.labelLarge) }
            }
        }
        HomeAction(Screen.Add, "Dodaj osobę", "Zapisz dane nowej osoby.", onNavigate)
        HomeAction(Screen.List, "Wyświetl listę danych", "Przejrzyj zapisane osoby.", onNavigate)
        HomeAction(Screen.Delete, "Usuń osobę", "Wybierz rekord do usunięcia.", onNavigate)
    }
}

@Composable
private fun HomeAction(screen: Screen, title: String, subtitle: String, onNavigate: (Screen) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = { onNavigate(screen) },
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            Modifier.heightIn(min = 77.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(screen.mark, destructive = screen == Screen.Delete)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            LineIcon(Mark.Forward, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
internal fun AddScreen(busy: Boolean, onSave: (PersonFields) -> Unit) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val fields = PersonFields(firstName, lastName, birthDate, phone, email, address).trimmed()
    val errors = if (submitted) fields.errors() else emptyMap()
    val context = LocalContext.current

    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(screenPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Wszystkie pola są wymagane.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        PersonInput(Field.FirstName, "Imię", firstName, { firstName = it }, errors, nameKeyboard)
        PersonInput(Field.LastName, "Nazwisko", lastName, { lastName = it }, errors, nameKeyboard)
        PersonInput(
            Field.BirthDate, "Data urodzenia", birthDate, { birthDate = it }, errors,
            placeholder = "dd.mm.rrrr",
            trailingIcon = {
                IconButton(onClick = {
                    val today = Calendar.getInstance()
                    val selected = parseBirthDate(birthDate)?.takeUnless { it.after(today) } ?: today
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            birthDate = String.format(Locale.ROOT, "%02d.%02d.%04d", day, month + 1, year)
                        },
                        selected.get(Calendar.YEAR),
                        selected.get(Calendar.MONTH),
                        selected.get(Calendar.DAY_OF_MONTH),
                    ).apply {
                        datePicker.maxDate = today.timeInMillis
                        show()
                    }
                }) { LineIcon(Mark.Calendar, label = "Wybierz datę z kalendarza") }
            },
        )
        PersonInput(
            Field.Phone, "Numer telefonu", phone, { phone = it }, errors,
            KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
        )
        PersonInput(
            Field.Email, "E-mail", email, { email = it }, errors,
            KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        PersonInput(
            Field.Address, "Adres", address, { address = it }, errors,
            KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            multiline = true,
        )
        Button(
            onClick = {
                submitted = true
                if (fields.errors().isEmpty()) onSave(fields)
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(top = 2.dp),
        ) {
            Text(if (busy) "Zapisywanie…" else "Zapisz osobę")
        }
    }
}

private val nameKeyboard = KeyboardOptions(
    capitalization = KeyboardCapitalization.Words,
    imeAction = ImeAction.Next,
)

@Composable
private fun PersonInput(
    field: Field,
    label: String,
    value: String,
    onChange: (String) -> Unit,
    errors: Map<Field, String>,
    keyboard: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
    placeholder: String? = null,
    multiline: Boolean = false,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val error = errors[field]
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = placeholder?.let { hint -> { Text(hint) } },
        supportingText = error?.let { message -> { Text(message) } },
        trailingIcon = trailingIcon,
        isError = error != null,
        keyboardOptions = keyboard,
        singleLine = !multiline,
        minLines = if (multiline) 2 else 1,
        maxLines = if (multiline) 4 else 1,
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier.fillMaxWidth().testTag(field.name),
    )
}

@Composable
internal fun ListScreen(records: List<Person>, onAdd: () -> Unit) {
    if (records.isEmpty()) {
        EmptyScreen(Mark.List, "Brak zapisanych osób", "Dodaj pierwszą osobę do kartoteki.", onAdd)
        return
    }
    PeopleList(records, recordCount(records.size)) { person ->
        PersonCard(person, fullDetails = true)
    }
}

@Composable
internal fun DeleteScreen(records: List<Person>, busy: Boolean, onDelete: (Long) -> Unit) {
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    if (records.isEmpty()) {
        EmptyScreen(Mark.Delete, "Brak osób do usunięcia", "Zapisane osoby pojawią się w tym miejscu.")
        return
    }
    PeopleList(records, "Wybierz osobę, której dane chcesz usunąć.") { person ->
        PersonCard(person, fullDetails = false) {
            TextButton(
                onClick = { selectedId = person.id },
                enabled = !busy,
                modifier = Modifier.testTag("delete-record"),
            ) {
                Text("Usuń", color = if (busy) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
            }
        }
    }
    val selected = records.firstOrNull { it.id == selectedId } ?: return
    AlertDialog(
        onDismissRequest = { selectedId = null },
        title = { Text("Usunąć osobę?") },
        text = { Text("Dane osoby ${selected.name} zostaną trwale usunięte z kartoteki.") },
        confirmButton = {
            TextButton(onClick = {
                selectedId = null
                onDelete(selected.id)
            }) {
                Text("Usuń osobę", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = { selectedId = null }) { Text("Anuluj") } },
    )
}

@Composable
private fun PeopleList(records: List<Person>, subtitle: String, card: @Composable (Person) -> Unit) {
    LazyColumn(
        Modifier.widthIn(max = 680.dp).fillMaxSize(),
        contentPadding = screenPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(records, key = { it.id }) { card(it) }
    }
}

@Composable
private fun PersonCard(person: Person, fullDetails: Boolean, action: (@Composable () -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val fields = person.fields
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("person-card"),
        color = colors.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconTile(Mark.Person)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        person.name, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (!fullDetails) {
                        Text(fields.email, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text(fields.phone, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                action?.invoke()
            }
            if (fullDetails) {
                HorizontalDivider(color = colors.outlineVariant)
                Detail("Data urodzenia", fields.birthDate)
                Detail("Numer telefonu", fields.phone)
                Detail("E-mail", fields.email)
                Detail("Adres", fields.address)
            }
        }
    }
}

@Composable
private fun Detail(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun EmptyScreen(mark: Mark, title: String, body: String, onAdd: (() -> Unit)? = null) {
    Box(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(screenPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        val colors = MaterialTheme.colorScheme
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Column(
                Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                IconTile(mark, destructive = mark == Mark.Delete)
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Text(body, color = colors.onSurfaceVariant)
                if (onAdd != null) Button(onClick = onAdd) { Text("Dodaj osobę") }
            }
        }
    }
}

private fun recordCount(count: Int): String = when {
    count == 1 -> "1 zapisana osoba"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "$count zapisane osoby"
    else -> "$count zapisanych osób"
}
