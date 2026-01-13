package com.example.azanbilal.ui.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.azanbilal.R
import com.example.azanbilal.navigation.NavRoute
import kotlin.time.Duration

@Composable
fun HomeScreen(
    state: HomeUiState,
    onNavigate: (NavRoute) -> Unit,
    onRetry: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.gold_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (state) {
                    HomeUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                    is HomeUiState.Error -> {
                        HomeErrorView(message = state.message, onRetry = onRetry)
                    }
                    is HomeUiState.Ready -> {
                        HomeReadyContent(state, onNavigate)
                    }
                }
            }

            val screenHeight = LocalConfiguration.current.screenHeightDp.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(screenHeight * 0.25f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.kabba),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
private fun HomeReadyContent(
    state: HomeUiState.Ready,
    onNavigate: (NavRoute) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(16.dp))
        TopSection(state)
        HeroPrayerSection(state)
        PrayerTimesBar(state.prayers)
        Spacer(modifier = Modifier.height(24.dp))
        ActionsGrid(onNavigate)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun TopSection(state: HomeUiState.Ready) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(text = state.city, color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(text = state.country, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = state.dayName, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = state.gregorianDate, color = Color.White, fontSize = 13.sp)
            Text(text = state.hijriDate, color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun HeroPrayerSection(state: HomeUiState.Ready) {
    Column(modifier = Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "صلاة ${state.nextPrayerName}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = formatDurationFull(state.timeLeft), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        val clockSize = minOf(LocalConfiguration.current.screenWidthDp.dp.value * 0.22f, 75f).sp
        Text(text = state.prayers.find { it.isNext }?.time ?: "--:--", fontSize = clockSize, color = Color.White, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun PrayerTimesBar(prayers: List<PrayerUiModel>) {
    Surface(modifier = Modifier.fillMaxWidth().height(80.dp), color = Color.Black.copy(alpha = 0.45f), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            prayers.forEach { prayer -> PrayerItemSmall(prayer) }
        }
    }
}

@Composable
private fun PrayerItemSmall(prayer: PrayerUiModel) {
    Column(modifier = Modifier.width(55.dp).padding(vertical = 4.dp).then(if (prayer.isNext) Modifier.border(1.dp, Color(0xFFD4AF37), RoundedCornerShape(8.dp)) else Modifier), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = prayer.name, fontSize = 10.sp, color = if (prayer.isNext) Color(0xFFD4AF37) else Color.White.copy(alpha = 0.8f))
        Text(text = prayer.time, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ActionsGrid(onNavigate: (NavRoute) -> Unit) {
    val items = listOf(
        Pair("القبلة", Icons.Default.Explore to NavRoute.Qibla),
        Pair("تقويم هجري", Icons.Default.DateRange to NavRoute.Calendar),
        Pair("دعاء", Icons.Default.BackHand to NavRoute.Dua),
        Pair("تسبيح", Icons.Default.FilterVintage to NavRoute.Tasbih), // Linked to Tasbih
        Pair("أوقات الأذان", Icons.Default.NotificationsActive to NavRoute.Home),
        Pair("الإعدادات", Icons.Default.Settings to NavRoute.Settings)
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { i -> Box(Modifier.weight(1f)) { ActionCard(items[i].first, items[i].second.first, { onNavigate(items[i].second.second) }) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { i -> Box(Modifier.weight(1f)) { ActionCard(items[i+3].first, items[i+3].second.first, { onNavigate(items[i+3].second.second) }) } }
        }
    }
}

@Composable
private fun ActionCard(label: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().wrapContentHeight().clickable { onClick() }, color = Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.Black, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HomeErrorView(message: String, onRetry: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = message, color = Color.White)
        Button(onClick = onRetry) { Text("إعادة") }
    }
}

private fun formatDurationFull(duration: Duration): String {
    duration.toComponents { hours, minutes, seconds, _ -> return String.format("%02d:%02d:%02d", hours, minutes, seconds) }
}
