package io.github.darkmun.shogivision.android

import android.app.Application
import org.opencv.android.OpenCVLoader

class ShogiVisionApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        check(OpenCVLoader.initLocal()) { "OpenCV initialization failed!" }
    }
}