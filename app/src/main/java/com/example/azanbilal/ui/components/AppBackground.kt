package com.example.azanbilal.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.azanbilal.R

/**
 * المكون الجذري الوحيد المسؤول عن خلفية التطبيق بالكامل.
 * يمنع استبدال هذه الخلفية أو تكرارها داخل الشاشات.
 */
@Composable
fun AppBackground(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.gold_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // عرض المحتوى فوق الخلفية الموحدة
        content()
    }
}
