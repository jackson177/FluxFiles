package com.flux.files

import android.app.Application
import com.flux.files.data.FileRepo

class FluxFilesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FileRepo.init(this)
    }
}
