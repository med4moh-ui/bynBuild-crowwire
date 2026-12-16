package com.crowwire.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.crowwire.ui.theme.CrowWireColors

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CrowWireColors.Cyan500,
            contentColor = CrowWireColors.Navy950,
            disabledContainerColor = CrowWireColors.Navy700
        )
    ) { Text(text) }
}

@Composable
fun CrowChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (selected) CrowWireColors.Cyan400 else CrowWireColors.Navy700),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CrowWireColors.Cyan500.copy(alpha = 0.18f),
            selectedLabelColor = CrowWireColors.Cyan400,
            containerColor = CrowWireColors.Navy850,
            labelColor = CrowWireColors.TextSecondary
        )
    )
}

@Composable
fun ChipRow(items: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            CrowChip(text = item, selected = selected == item, onClick = { onSelect(item) }, modifier = Modifier.padding(0.dp))
        }
    }
}
