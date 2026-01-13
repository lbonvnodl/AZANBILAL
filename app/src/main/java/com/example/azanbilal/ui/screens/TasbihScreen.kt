package com.example.azanbilal.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.azanbilal.data.tasbih.Dhikr
import com.example.azanbilal.data.tasbih.TasbihDataStore
import com.example.azanbilal.ui.tasbih.TasbihViewModel
import com.example.azanbilal.ui.tasbih.TasbihUiState
import com.example.azanbilal.ui.components.AppBackground
import com.example.azanbilal.ui.components.TasbihBeadsRing

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: TasbihViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TasbihViewModel(TasbihDataStore(context)) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var shimmerKey by remember { mutableIntStateOf(0) }

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "المسبحة الإلكترونية",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            DhikrSelector(
                uiState = uiState,
                onSelect = { viewModel.onSelectDhikr(it) }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // الحاوية المركزية - الخرز ثابت والنبض ملغي
            Box(
                modifier = Modifier
                    .size(320.dp)
                    .clickable {
                        shimmerKey += 1
                        viewModel.onIncrement()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                contentAlignment = Alignment.Center
            ) {
                TasbihBeadsRing(
                    modifier = Modifier.matchParentSize(),
                    beads = 33,
                    progress = uiState.count,
                    shimmerKey = shimmerKey
                )

                // اللؤلؤة المركزية - ثابتة ووقورة
                Surface(
                    modifier = Modifier
                        .size(190.dp)
                        .shadow(15.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black),
                    shape = CircleShape,
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF4A4A52), // لمعة اللؤلؤة
                                        Color(0xFF0B0B0E), // جسم اللؤلؤة
                                        Color.Black        // الظلال
                                    ),
                                    center = Offset(80f, 80f)
                                )
                            )
                            .combinedClickable(
                                onClick = {
                                    shimmerKey += 1
                                    viewModel.onIncrement()
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                onLongClick = {
                                    viewModel.onResetCurrent()
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.count.toString(),
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // زر الزيادة (+) التقليدي
            Button(
                onClick = { 
                    shimmerKey += 1
                    viewModel.onIncrement()
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text("+", fontSize = 36.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.clickable { viewModel.onResetCurrent() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "إعادة تعيين",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Text(
                text = "اضغط مطولاً على الرقم لإعادة التصفير",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DhikrSelector(
    uiState: TasbihUiState,
    onSelect: (Dhikr) -> Unit
) {
    var sheetOpen by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(6.dp, RoundedCornerShape(999.dp))
            .clickable { sheetOpen = true },
        shape = RoundedCornerShape(999.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF4A4A4A), // لمعة Onyx
                            Color(0xFF1A1A1A), 
                            Color.Black
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "الذكر: ${dhikrLabel(uiState.selectedDhikr)}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "تغيير", 
                style = MaterialTheme.typography.labelLarge, 
                color = Color.White
            )
            Icon(
                Icons.Default.KeyboardArrowDown, 
                contentDescription = null, 
                tint = Color.White
            )
        }
    }

    if (sheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            containerColor = Color.White
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    text = "اختر الذكر",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )

                Dhikr.entries.forEach { dhikr ->
                    val count = uiState.counts[dhikr] ?: 0
                    ListItem(
                        headlineContent = { Text(dhikrLabel(dhikr)) },
                        supportingContent = { Text("العدد: $count") },
                        trailingContent = {
                            if (dhikr == uiState.selectedDhikr) Text("✅")
                        },
                        modifier = Modifier.clickable {
                            onSelect(dhikr)
                            sheetOpen = false
                        }
                    )
                }
            }
        }
    }
}

private fun dhikrLabel(d: Dhikr): String = when (d) {
    Dhikr.SUBHANALLAH -> "سبحان الله"
    Dhikr.ALHAMDULILLAH -> "الحمد لله"
    Dhikr.ALLAHUAKBAR -> "الله أكبر"
    Dhikr.ASTAGHFIRULLAH -> "استغفر الله"
    Dhikr.SALAT_ALA_NABI -> "اللهم صل وسلم على سيدنا محمد"
}
