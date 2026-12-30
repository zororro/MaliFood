package com.malifood.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.malifood.app.core.navigation.MaliFoodNavigation
import com.malifood.app.core.theme.MaliFoodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaliFoodTheme {
                MaliFoodNavigation()
            }
        }
    }
}
