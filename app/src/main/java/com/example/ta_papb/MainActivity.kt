package com.example.ta_papb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ta_papb.navigation.NavGraph

import com.example.ta_papb.ui.theme.TA_PAPBTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TA_PAPBTheme {
                NavGraph()
            }
        }
    }
}
