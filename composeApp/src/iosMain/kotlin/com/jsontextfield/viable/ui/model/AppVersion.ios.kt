package com.jsontextfield.viable.ui.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSBundle

@Composable
actual fun rememberAppVersion(): AppVersion {
    return remember {
        val info = NSBundle.mainBundle.infoDictionary
        AppVersion(
            versionName = (info?.get("CFBundleShortVersionString") as? String).orEmpty(),
            buildNumber = (info?.get("CFBundleVersion") as? String).orEmpty(),
        )
    }
}
