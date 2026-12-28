package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ProgressRepository
import com.example.ui.DontClickScreen
import com.example.ui.DontClickViewModel
import com.example.ui.theme.DontClickTheme
import com.example.util.FeedbackHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = ProgressRepository(applicationContext)
        val feedbackHelper = FeedbackHelper(applicationContext)

        setContent {
            DontClickTheme {
                val vm: DontClickViewModel = viewModel(
                    factory = DontClickViewModel.Factory(repository, feedbackHelper)
                )
                DontClickScreen(viewModel = vm)
            }
        }
    }
}
