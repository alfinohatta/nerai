package com.nera.nerai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.navigation.compose.rememberNavController
import com.nera.nerai.ui.navigation.NeraNavHost
import com.nera.nerai.ui.theme.NeraTheme
import com.nera.nerai.ui.viewmodel.AuthViewModel
import com.nera.nerai.ui.viewmodel.ReportViewModel
import com.nera.nerai.ui.viewmodel.ResearchViewModel
import com.nera.nerai.ui.viewmodel.SentryTraceViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val researchViewModel: ResearchViewModel by viewModels()
    private val reportViewModel: ReportViewModel by viewModels()
    private val sentryTraceViewModel: SentryTraceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NeraTheme {
                val navController = rememberNavController()
                NeraNavHost(
                    navController = navController,
                    authViewModel = authViewModel,
                    researchViewModel = researchViewModel,
                    reportViewModel = reportViewModel,
                    sentryTraceViewModel = sentryTraceViewModel
                )
            }
        }
    }
}
