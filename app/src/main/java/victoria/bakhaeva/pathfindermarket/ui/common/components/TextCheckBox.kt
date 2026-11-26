package victoria.bakhaeva.pathfindermarket.ui.common.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import victoria.bakhaeva.pathfindermarket.ui.common.Padding
import victoria.bakhaeva.pathfindermarket.ui.theme.PreviewDark
import victoria.bakhaeva.pathfindermarket.ui.theme.PreviewLight
import victoria.bakhaeva.pathfindermarket.ui.theme.Typography

@Composable
internal fun TextCheckBox(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .clickable { onCheckedChange(!isChecked) }
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Padding.smallDp)
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = null,
            enabled = enabled,
        )
        Text(
            text = text,
            style = Typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Preview
@Composable
private fun PreviewTextCheckBoxDark() {
    PreviewDark {
        TextCheckBox(isChecked = true, onCheckedChange = {}, text = "Мастерское оружие")
    }
}

@Preview
@Composable
private fun PreviewTextCheckBoxLight() {
    PreviewLight {
        TextCheckBox(isChecked = false, onCheckedChange = {}, text = "Мастерское оружие")
    }
}
