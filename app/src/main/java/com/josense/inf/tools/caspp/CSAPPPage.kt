package com.josense.inf.tools.caspp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CSAPPPage() {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            WordSizeInfo()
            HorizontalDivider()
        }
    }
}