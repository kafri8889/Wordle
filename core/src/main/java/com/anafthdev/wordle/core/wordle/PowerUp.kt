package com.anafthdev.wordle.core.wordle

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anafthdev.wordle.core.R
import com.anafthdev.wordle.core.theme.WordleTheme

private class BadgeAmountPreviewParameterProvider: PreviewParameterProvider<Int> {
    override val values: Sequence<Int>
        get() = sequenceOf(0, 99, 100)
}

private class PowerUpPreviewParameterProvider: PreviewParameterProvider<PowerUp> {
    override val values: Sequence<PowerUp>
        get() = PowerUp.entries.asSequence()
}

@Composable
@Preview
private fun PowerUpBadgePreview(
    @PreviewParameter(provider = BadgeAmountPreviewParameterProvider::class) amount: Int,
) {
    WordleTheme {
        PowerUpBadge(
            amount = amount
        )
    }
}

@Composable
@Preview
private fun PowerUpItemPreview(
    @PreviewParameter(provider = PowerUpPreviewParameterProvider::class) powerUp: PowerUp
) {
    WordleTheme {
        PowerUpItem(
            powerUp = powerUp
        )
    }
}

@Composable
@Preview
private fun WordlePowerUpPreview() {
    WordleTheme {
        WordlePowerUp(
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}

@Composable
fun WordlePowerUp(
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        for (powerUp in PowerUp.entries) {
            key(powerUp) {
                PowerUpItem(
                    powerUp = powerUp,
                    modifier = Modifier
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
fun PowerUpItem(
    powerUp: PowerUp,
    modifier: Modifier = Modifier,
    amount: Int = 0,
    onClick: () -> Unit = {}
) {
    BoxWithConstraints(
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .clickable { onClick() }
                .padding(4.dp)
                .width(maxWidth)
        ) {
            Icon(
                painter = painterResource(powerUp.iconRes),
                tint = powerUp.color,
                contentDescription = null
            )

            BasicText(
                text  = powerUp.title,
                maxLines = 1,
                color =  { Color.White },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                autoSize = TextAutoSize.StepBased(
                    maxFontSize = MaterialTheme.typography.labelSmall.fontSize,
                    minFontSize = 8.sp
                ),
            )
        }

        PowerUpBadge(
            amount = amount,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(
                    x = 0.dp,
                    y = -(8.dp)
                )
        )
    }
}

@Composable
private fun PowerUpBadge(
    amount: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = WordleTheme.colorScheme.badgeColor,
    contentColor: Color = WordleTheme.colorScheme.onBadgeColor
) {

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(24.dp, 24.dp)
            .clip(CircleShape)
            .background(containerColor)
    ) {
        Text(
            text = buildAnnotatedString {
                append(
                    if (amount > 99) "99+" else amount.toString()
                )
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier
                .padding(4.dp)
        )
    }
}

enum class PowerUp {
    Reveal,
    Highlight,
    ExtraRow,
    TimeFreeze;

    val iconRes: Int
        get() = when (this) {
            Reveal -> R.drawable.ic_power_up_reveal
            Highlight -> R.drawable.ic_power_up_highlight
            ExtraRow -> R.drawable.ic_power_up_extra_row
            TimeFreeze -> R.drawable.ic_power_up_time_freeze
        }

    val titleRes: Int
        get() = when (this) {
            Reveal -> R.string.power_up_title_reveal_letter
            Highlight -> R.string.power_up_title_highlight_letter
            ExtraRow -> R.string.power_up_title_extra_row
            TimeFreeze -> R.string.power_up_title_time_freeze
        }

    val descRes: Int
        get() = when (this) {
            Reveal -> R.string.power_up_desc_reveal_letter
            Highlight -> R.string.power_up_desc_highlight_letter
            ExtraRow -> R.string.power_up_desc_extra_row
            TimeFreeze -> R.string.power_up_desc_time_freeze
        }

    val title: String
        @Composable
        get() = stringResource(titleRes)

    val desc: String
        @Composable
        get() = stringResource(descRes)

    val color: Color
        get() = when (this) {
            Reveal -> Color(0xfff6f6f6)
            Highlight -> Color(0xffdfab0e)
            ExtraRow -> Color(0xff60a5fa)
            TimeFreeze -> Color(0xfff87170)
        }

}
