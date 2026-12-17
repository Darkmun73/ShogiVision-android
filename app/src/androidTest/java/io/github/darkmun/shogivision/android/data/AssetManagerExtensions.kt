package io.github.darkmun.shogivision.android.data

import android.content.res.AssetManager

fun AssetManager.readBytes(assetName: String): ByteArray {
    open(assetName).use { stream ->
        return stream.readBytes()
    }
}