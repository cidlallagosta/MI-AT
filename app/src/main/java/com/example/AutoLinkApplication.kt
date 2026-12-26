package com.example

import android.app.Application
import com.example.autofix.CrashRecoveryManager

class AutoLinkApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashRecoveryManager.installGlobalHandler(this)
        CrashRecoveryManager.recordProcessStart(this)
        CrashRecoveryManager.enqueueUploadWorker(this)
    }
}
