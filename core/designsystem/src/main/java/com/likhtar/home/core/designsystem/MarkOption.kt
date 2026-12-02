package com.likhtar.home.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text

/** Пункт меню довгого OK («Позначити», група ТВ Ефіру, пристрій Смарт дому): знак, назва й підказка. */
class MarkOptionSpec(val icon: MarkIcon?, val label: String, val hint: String, val onClick: () -> Unit)

@Composable
fun MarkOption(o: MarkOptionSpec, modifier: Modifier) {
    FocusableSurface(
        onClick = o.onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(LikhtarDimens.CornerMedium),
        background = LikhtarColors.Glass,
        focusedBackground = LikhtarColors.GlassActive,
        focusedScale = 1f,
    ) { focused ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            if (o.icon != null) {
                MarkGlyph(o.icon, if (focused) LikhtarColors.LanternAmberDeep else LikhtarColors.LanternAmber, size = 26.dp)
                Spacer(Modifier.width(16.dp))
            }
            Column {
                Text(
                    text = o.label,
                    style = LikhtarType.Label,
                    color = if (focused) LikhtarColors.OnGlassActive else LikhtarColors.TextPrimary,
                )
                Text(
                    text = o.hint,
                    style = LikhtarType.HintText.copy(fontWeight = FontWeight.Medium),
                    color = if (focused) LikhtarColors.OnGlassActive else LikhtarColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
