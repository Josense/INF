package com.josense.inf.topic.audiovideo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import java.util.Locale

internal fun audioTime(ms: Long): String =
    String.format(Locale.ROOT, "%02d:%02d.%d", ms / 60_000, ms / 1000 % 60, ms / 100 % 10)

@Composable
internal fun AudioPanel(
    status: String,
    time: String,
    active: Boolean,
    icon: ImageVector,
    action: String,
    onClick: () -> Unit,
    details: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(status, style = MaterialTheme.typography.titleMedium)
                Text(time, style = MaterialTheme.typography.displaySmall)
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = if (active) ButtonDefaults.filledTonalButtonColors() else ButtonDefaults.buttonColors(),
                ) {
                    Icon(if (active) Icons.TwoTone.Stop else icon, null)
                    Spacer(Modifier.width(8.dp))
                    Text(action)
                }
            }
        }
        details()
    }
}
