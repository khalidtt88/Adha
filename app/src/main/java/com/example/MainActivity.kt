package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.AdhkarDatabase
import com.example.data.AdhkarPreferences
import com.example.data.AdhkarRepository
import com.example.ui.AdhkarScreen
import com.example.ui.AdhkarViewModel
import com.example.ui.theme.DailyAdhkarTheme

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        val db = AdhkarDatabase.getInstance(applicationContext)
        val prefs = AdhkarPreferences(applicationContext)
        AdhkarRepository(db.adhkarDao(), prefs)
    }

    private val viewModel: AdhkarViewModel by viewModels {
        AdhkarViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DailyAdhkarTheme {
                AdhkarScreen(viewModel = viewModel)
            }
        }
    }
}
