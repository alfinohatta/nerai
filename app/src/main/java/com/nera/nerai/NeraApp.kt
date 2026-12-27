package com.nera.nerai

import android.app.Application
import io.sentry.android.core.SentryAndroid

class NeraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Sentry for AI Agent Tracing & Observability
        try {
            SentryAndroid.init(this) { options ->
                options.dsn = "https://6cfcfb7a56e8d3f2c0f20122fd52bc88@o4512573307289600.ingest.us.sentry.io/4512595020546048"
                options.tracesSampleRate = 1.0
                options.isDebug = false
                options.environment = "development"
            }
        } catch (_: Throwable) {
            // Fallback
        }
    }
}
