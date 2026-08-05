package com.jsontextfield.viable.network

actual suspend fun isAdEnabled(featureFlagApi: FeatureFlagApi): Boolean {
    return featureFlagApi.getFeatureFlags().firstOrNull {
        it.app == APP_NAME && it.name == "ads" && it.platform == "android"
    }?.enabled == true
}