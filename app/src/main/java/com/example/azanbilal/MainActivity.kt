package com.example.azanbilal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.azanbilal.navigation.AppNavGraph
import com.example.azanbilal.ui.components.AppBackground
import com.example.azanbilal.ui.theme.AZANBILALTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AZANBILALTheme {
                AppBackground {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    AppNavGraph(navController = navController)
}
