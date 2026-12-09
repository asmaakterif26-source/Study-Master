package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.notifications.ReminderNotificationHelper
import com.example.ui.StudyMasterApp
import com.example.ui.viewmodel.StudyMasterViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderNotificationHelper.ensureChannel(this)
        setContent {
            val vm: StudyMasterViewModel = viewModel()
            StudyMasterApp(viewModel = vm)
        }
    }
}
