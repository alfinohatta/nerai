package com.nera.nerai.data.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.nera.nerai.data.repository.ResearchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ResearchWorker(
    private val context: Context,
    private val researchRepository: ResearchRepository = ResearchRepository()
) {

    private val CHANNEL_ID = "nera_research_channel"
    private val NOTIFICATION_ID = 1001

    suspend fun executeBackgroundResearch(
        title: String,
        question: String,
        category: String,
        region: String
    ) = withContext(Dispatchers.IO) {
        showNotification("NERA Background Research Started", "Executing multi-step investigation for $title...")

        // Step 1: Create session
        val sessionResult = researchRepository.createResearchSession(title, question, category, region)
        val session = sessionResult.getOrNull()

        if (session != null) {
            // Step 2: Trigger Agent Run
            researchRepository.startAgentRun(session.uuid)
            showNotification("NERA Research Complete", "Report ready for '$title'. Tap to view findings.")
        } else {
            showNotification("NERA Research Failed", "Could not complete background research for $title.")
        }
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun showNotification(title: String, content: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "NERA Autonomous Research Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for background AI research execution"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                notificationManager.notify(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {}
    }
}
