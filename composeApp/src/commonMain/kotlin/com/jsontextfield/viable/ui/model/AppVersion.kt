package com.jsontextfield.viable.ui.model

import androidx.compose.runtime.Composable

data class AppVersion(
    val versionName: String,
    val buildNumber: String,
)

@Composable
expect fun rememberAppVersion(): AppVersion
