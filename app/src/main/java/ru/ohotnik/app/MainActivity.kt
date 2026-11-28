package ru.ohotnik.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF111827)
private val Green = Color(0xFF16A36A)
private val Muted = Color(0xFF667085)

data class Deal(
    val name: String, val source: String, val price: String,
    val market: String, val saving: String, val note: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Green)) { OhotnikApp() } }
    }
}

@Composable
fun OhotnikApp() {
    var tab by remember { mutableIntStateOf(0) }
    var alerts by remember { mutableStateOf(true) }
    var minSaving by remember { mutableIntStateOf(5000) }
    var selected by remember { mutableStateOf("Все площадки") }
    val deals = listOf(
        Deal("Смартфон — демонстрационный пример", "Ozon", "5 000 ₽", "50 000 ₽", "45 000 ₽",
            "Это тестовая карточка, не реальное предложение и не подтверждённая скидка."),
        Deal("Наушники — демонстрационный пример", "Wildberries", "1 490 ₽", "2 990 ₽", "1 500 ₽",
            "Это тестовая карточка, не реальное предложение и не подтверждённая скидка."),
        Deal("Игровая приставка — демонстрационный пример", "Авито", "12 000 ₽", "22 000 ₽", "10 000 ₽",
            "Это тестовая карточка, не реальное предложение и не подтверждённая скидка.")
    )
    Scaffold(bottomBar = {
        NavigationBar {
            NavigationBarItem(tab == 0, { tab = 0 }, icon = { Icon(Icons.Default.Whatshot, null) }, label = { Text("Находки") })
            NavigationBarItem(tab == 1, { tab = 1 }, icon = { Icon(Icons.Default.Tune, null) }, label = { Text("Фильтры") })
            NavigationBarItem(tab == 2, { tab = 2 }, icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Сигналы") })
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().background(Color(0xFFF6F8FA)).padding(padding)) {
            Row(Modifier.fillMaxWidth().background(Ink).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ОХОТНИК", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("Поиск настоящих ценовых аномалий", color = Color(0xFFB8C2D1), fontSize = 12.sp)
                }
                Text("◉", color = Color(0xFF56D69A), fontSize = 32.sp)
            }
            when (tab) {
                0 -> {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Лента находок", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Surface(color = Color(0xFFE4F7ED), shape = RoundedCornerShape(20.dp)) {
                                Text("ПРОТОТИП", color = Green, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Демонстрационные данные. Реальные скидки пока не сканируются.", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Все площадки", "WB", "Ozon", "Авито").forEach { s ->
                                FilterChip(selected == s, { selected = s }, label = { Text(s) })
                            }
                        }
                    }
                    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(deals.filter { selected == "Все площадки" || it.source == selected || (selected == "WB" && it.source == "Wildberries") }) { DealCard(it) }
                    }
                }
                1 -> Column(Modifier.padding(18.dp)) {
                    Text("Фильтры поиска", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("Площадки", fontWeight = FontWeight.SemiBold)
                    listOf("Wildberries", "Ozon", "Авито").forEach { Text("✓  $it", Modifier.padding(vertical = 5.dp)) }
                    Spacer(Modifier.height(16.dp))
                    Text("Ценовые категории", fontWeight = FontWeight.SemiBold)
                    listOf("Недорогие · 100–500 ₽", "Средние · 1 000–5 000 ₽", "Хорошие · 5 000–10 000 ₽", "Дорогие · 10 000–100 000 ₽", "Премиум · от 100 000 ₽").forEach {
                        ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 4.dp)) { Text(it, Modifier.padding(14.dp)) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Порог экстренного сигнала: $minSaving ₽")
                    Slider(minSaving.toFloat(), { minSaving = it.toInt() }, valueRange = 1000f..50000f, steps = 48)
                }
                else -> Column(Modifier.padding(18.dp)) {
                    Text("Экстренные уведомления", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Включить сигналы", fontWeight = FontWeight.SemiBold)
                            Text("При экономии от $minSaving ₽", color = Muted, fontSize = 12.sp)
                        }
                        Switch(alerts, { alerts = it })
                    }
                    Text("Android может ограничивать звук режимом «Не беспокоить», беззвучным режимом и настройками уведомлений.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Text("Состояние проекта", fontWeight = FontWeight.Bold)
                    Text("Интерфейс приложения. Подключение реальных каталогов, история цен, проверка отзывов и подлинности, P2P-поиск и настоящие уведомления ещё не реализованы.", color = Muted)
                }
            }
        }
    }
}

@Composable
fun DealCard(deal: Deal) {
    ElevatedCard(shape = RoundedCornerShape(18.dp), colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text(deal.name, fontWeight = FontWeight.Bold)
            Text(deal.source, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(deal.price, color = Green, fontSize = 26.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("Сравнение: ${deal.market}", color = Muted, fontSize = 11.sp)
                    Text("Разница: ${deal.saving}", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(deal.note, color = Muted, fontSize = 11.sp)
        }
    }
}
