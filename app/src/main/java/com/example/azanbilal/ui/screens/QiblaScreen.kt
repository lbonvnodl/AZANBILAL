package com.example.azanbilal.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.batoulapps.adhan.Coordinates
import com.example.azanbilal.R
import com.example.azanbilal.ui.QiblaViewModel
import com.example.azanbilal.ui.theme.GoldMain
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    viewModel: QiblaViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    coordinates: Coordinates? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // مؤقت بصري للتأكد من نجاح التنقل
        Text(
            text = "QIBLA SCREEN",
            fontSize = 40.sp,
            color = Color.Red,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 20.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "اتجاة القبلة",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(30.dp))

            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                // Compass logic (kept as is)
                CompassBase()
                QiblaArrow(rotation = state.rotationAngle)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // تأكيد استخدام أيقونة Explore بنمط Filled حصراً
            Icon(
                imageVector = Icons.Filled.Explore,
                contentDescription = "Qibla",
                modifier = Modifier.size(48.dp),
                tint = Color.Black
            )
        }
    }
}

@Composable
fun CompassBase() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(color = Color.Black, style = Stroke(width = 4.dp.toPx()))
    }
}

@Composable
fun QiblaArrow(rotation: Float) {
    Box(modifier = Modifier.rotate(rotation)) {
        // تأكيد استخدام أيقونة سهم بنمط Filled حصراً
        Icon(
            imageVector = Icons.Filled.ArrowUpward, 
            contentDescription = null, 
            modifier = Modifier.size(100.dp), 
            tint = Color.Red
        )
    }
}
