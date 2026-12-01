package com.example.projekt_testowanie_oprogramowania

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projekt_testowanie_oprogramowania.ui.theme.Projekt_Testowanie_OprogramowaniaTheme

class MainActivity : ComponentActivity() {
    private val people by viewModels<PeopleViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Projekt_Testowanie_OprogramowaniaTheme {
                PeopleApp(people)
            }
        }
    }
}

internal enum class Screen(val title: String, val tab: String, val mark: Mark) {
    Home("Kartoteka", "", Mark.Book),
    Add("Dodaj osobę", "Dodaj", Mark.Add),
    List("Lista osób", "Lista", Mark.List),
    Delete("Usuń osobę", "Usuń", Mark.Delete),
}

private val destinations = listOf(Screen.Add, Screen.List, Screen.Delete)

@Composable
private fun PeopleApp(people: PeopleViewModel) {
    val state by people.state.collectAsState()
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    val snackbar = remember { SnackbarHostState() }
    val goHome = { screen = Screen.Home }

    BackHandler(enabled = screen != Screen.Home, onBack = goHome)
    LaunchedEffect(state.notice) {
        val notice = state.notice ?: return@LaunchedEffect
        if (notice == Notice.Saved && screen == Screen.Add) screen = Screen.List
        snackbar.showSnackbar(notice.message)
        people.dismissNotice()
    }

    Scaffold(
        topBar = { PeopleTopBar(screen, goHome) },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                destinations.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == screen,
                        onClick = { screen = destination },
                        icon = { LineIcon(destination.mark) },
                        label = { Text(destination.tab) },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val records = state.records
            when {
                screen == Screen.Home -> HomeScreen(records) { screen = it }
                records == null -> DatabaseStatus(state.busy, people::reload)
                screen == Screen.Add -> AddScreen(state.busy, people::save)
                screen == Screen.List -> ListScreen(records) { screen = Screen.Add }
                screen == Screen.Delete -> DeleteScreen(records, state.busy, people::delete)
            }
        }
    }
}

@Composable
private fun PeopleTopBar(screen: Screen, onBack: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 60.dp)
                .padding(start = if (screen == Screen.Home) 22.dp else 8.dp, end = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (screen == Screen.Home) {
                IconTile(Mark.Book, compact = true)
            } else {
                IconButton(onClick = onBack) { LineIcon(Mark.Back, label = "Wróć") }
            }
            Text(screen.title, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun DatabaseStatus(busy: Boolean, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (busy) {
            CircularProgressIndicator()
        } else {
            Text("Nie udało się odczytać danych.")
            Button(onClick = onRetry) { Text("Spróbuj ponownie") }
        }
    }
}
