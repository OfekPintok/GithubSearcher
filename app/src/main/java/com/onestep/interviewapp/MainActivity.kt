package com.onestep.interviewapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.onestep.interviewapp.ui.navigation.NavGraph
import com.onestep.interviewapp.ui.theme.InterviewAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InterviewAppTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}