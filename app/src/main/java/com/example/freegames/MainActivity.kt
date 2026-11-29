package com.example.freegames

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ProjectBriefScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectBriefScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "FreeGames",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Каталог безкоштовних free-to-play ігор із фільтрацією за платформою й жанром, переглядом системних вимог та власним списком обраного.",
            style = MaterialTheme.typography.bodyLarge
        )

        BriefSectionCard(
            title = "Екрани застосунку",
            items = listOf(
                "1. Каталог — список ігор із фільтрами за платформою та жанром",
                "2. Деталі гри — опис, обкладинка та системні вимоги",
                "3. Обране — власний список збережених ігор",
                "4. Налаштування — вибір платформи за замовчуванням (PC / Browser)"
            )
        )

        BriefSectionCard(
            title = "Джерело даних і локальне збереження",
            items = listOf(
                "API: FreeToGame (freetogame.com/api), без API-ключа",
                "Ліміт запитів: до 10 запитів/сек",
                "Поле зображення: thumbnail",
                "Локально на пристрої: платформа за замовчуванням та список обраного"
            )
        )
    }
}

@Composable
private fun BriefSectionCard(
    title: String,
    items: List<String>
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { item ->
                Text(
                    text = "• $item",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProjectBriefPreview() {
    MaterialTheme {
        ProjectBriefScreen()
    }
}