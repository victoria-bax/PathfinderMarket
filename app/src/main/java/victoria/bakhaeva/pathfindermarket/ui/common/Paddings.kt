package victoria.bakhaeva.pathfindermarket.ui.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Padding {
    val smallDp: Dp = 8.dp
    val mediumDp: Dp = 16.dp

    val small = PaddingValues(smallDp)
    val medium = PaddingValues(mediumDp)
    val smallHorizontal = PaddingValues(horizontal = smallDp)
    val smallVertical = PaddingValues(vertical = smallDp)
    val mediumHorizontal = PaddingValues(horizontal = mediumDp)
    val mediumVertical = PaddingValues(vertical = mediumDp)
}