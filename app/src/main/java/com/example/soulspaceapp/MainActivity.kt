package com.example.soulspaceapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.soulspaceapp.navigation.AppNavigation
import com.example.soulspaceapp.ui.theme.SoulSpaceAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SoulSpaceAppTheme {
                AppNavigation()
            }
        }
    }
}