package dev.pivisolutions.dictus.ime.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.pivisolutions.dictus.ime.R
import dev.pivisolutions.dictus.ime.haptics.HapticHelper

@Composable
internal fun CursorNavigationButtons(onMoveCursor: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.Absolute.spacedBy(4.dp)) {
        CursorNavigationButton(R.drawable.ic_arrow_left, R.string.ime_cursor_left) { onMoveCursor(-1) }
        CursorNavigationButton(R.drawable.ic_arrow_right, R.string.ime_cursor_right) { onMoveCursor(1) }
    }
}

@Composable
private fun CursorNavigationButton(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val accent = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 48.dp)
            .clickable(role = Role.Button) {
                HapticHelper.performKeyHaptic(view)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = stringResource(label),
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
