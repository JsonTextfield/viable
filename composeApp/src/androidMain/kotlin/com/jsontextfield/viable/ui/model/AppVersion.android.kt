package com.jsontextfield.viable.ui.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberAppVersion(): AppVersion {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            AppVersion(
                versionName = packageInfo.versionName.orEmpty(),
                buildNumber = packageInfo.longVersionCode.toString(),
            )
        }.getOrDefault(AppVersion(versionName = "", buildNumber = ""))
    }
}
