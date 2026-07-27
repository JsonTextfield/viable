package com.jsontextfield.viable.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jsontextfield.viable.ui.model.Alert

@Composable
fun AlertListItem(
    alert: Alert,
    modifier: Modifier = Modifier,
) {
    SelectionContainer {
        Column(
            modifier = modifier.padding(
                start = WindowInsets.safeDrawing.asPaddingValues()
                    .calculateStartPadding(LayoutDirection.Ltr),
            ), verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = alert.header?.getValue().orEmpty(),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            )
            Text(
                text = alert.description?.getValue().orEmpty(),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            )
        }
    }
}