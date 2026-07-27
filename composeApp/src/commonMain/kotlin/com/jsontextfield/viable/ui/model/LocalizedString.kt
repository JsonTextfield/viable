package com.jsontextfield.viable.ui.model

import androidx.compose.ui.text.intl.Locale

data class LocalizedString(
    val en: String? = null,
    val fr: String? = null,
) {
    fun getValue(): String = if (Locale.current.language.contains("fr")) fr ?: en ?: "" else en ?: ""
}
