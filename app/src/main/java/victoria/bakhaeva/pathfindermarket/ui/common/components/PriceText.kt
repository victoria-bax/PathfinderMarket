package victoria.bakhaeva.pathfindermarket.ui.common.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import victoria.bakhaeva.pathfindermarket.ui.theme.Gold
import victoria.bakhaeva.pathfindermarket.ui.theme.PreviewDark
import victoria.bakhaeva.pathfindermarket.ui.theme.PreviewLight

data class PriceTextState(
    val label: String,
    val value: String,
    val labelStyle: TextStyle = TextStyle.Default,
    val valueStyle: TextStyle = TextStyle.Default,
)

@Composable
internal fun PriceText(state: PriceTextState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = state.label, style = state.labelStyle)
        Text(text = state.value, style = state.valueStyle, color = Gold)
    }
}

@Preview
@Composable
private fun PreviewPriceTextDark() {
    PreviewDark {
        PriceText(
            PriceTextState(
                label = "Базовая цена: ",
                value = "15 зм",
                labelStyle = MaterialTheme.typography.bodyMedium,
                valueStyle = MaterialTheme.typography.titleMedium,
            )
        )
    }
}

@Preview
@Composable
private fun PreviewPriceTextLight() {
    PreviewLight {
        PriceText(
            PriceTextState(
                label = "Базовая цена: ",
                value = "15 зм",
                labelStyle = MaterialTheme.typography.bodyMedium,
                valueStyle = MaterialTheme.typography.titleMedium,
            )
        )
    }
}
