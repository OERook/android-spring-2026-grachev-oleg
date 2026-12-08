package ru.itis.android.watertrackerglance

import android.content.Context
import android.R.drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle

private val COMPACT_SIZE = DpSize(110.dp, 110.dp)
private val WIDE_SIZE = DpSize(240.dp, 110.dp)

private val TextPrimary = Color(0xFFE8EAED)
private val TextSecondary = Color(0xFF9AA0A6)
private val AccentGreen = Color(0xFF3DDC84)
private val ProgressTrack = Color(0x1AE8EAED)
private val ButtonTextDark = Color(0xFF0B1013)

private fun ColorProvider(color: Color) =
    androidx.glance.color.ColorProvider(day = color, night = color)

class WaterWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WaterWidget()
}

class WaterWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, WIDE_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialWater = WaterStorage.getWater(context)

        provideContent {
            val waterMl by WaterStorage.waterFlow(context)
                .collectAsState(initial = initialWater)

            WaterWidgetContent(waterMl = waterMl)
        }
    }
}

@Composable
private fun WaterWidgetContent(waterMl: Int) {
    val size = LocalSize.current
    val isWide = size.width >= WIDE_SIZE.width

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(ImageProvider(R.drawable.widget_card_bg))
            .clickable(actionStartActivity<MainActivity>())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isWide) {
            WideContent(waterMl)
        } else {
            CompactContent(waterMl)
        }
    }
}

@Composable
private fun CompactContent(waterMl: Int) {
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                provider = ImageProvider(R.drawable.ic_water_drop),
                contentDescription = "Вода",
                colorFilter = ColorFilter.tint(ColorProvider(AccentGreen)),
                modifier = GlanceModifier.size(14.dp)
            )
            Spacer(modifier = GlanceModifier.width(4.dp))
            Text(
                text = "Вода",
                style = TextStyle(
                    color = ColorProvider(TextPrimary),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        Text(
            text = "$waterMl",
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(TextPrimary),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Box(
            modifier = GlanceModifier
                .background(AccentGreen)
                .cornerRadius(99.dp)
                .clickable(actionRunCallback<AddWaterAction>())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+${WaterStorage.STEP_ML}",
                style = TextStyle(
                    color = ColorProvider(ButtonTextDark),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            )
        }
    }
}

@Composable
private fun WideContent(waterMl: Int) {
    val progress = (waterMl.toFloat() / WaterStorage.DAILY_GOAL_ML).coerceIn(0f, 1f)

    // Строка 1: иконка + заголовок + деликатный сброс
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_water_drop),
            contentDescription = "Вода",
            colorFilter = ColorFilter.tint(ColorProvider(AccentGreen)),
            modifier = GlanceModifier.size(15.dp)
        )
        Spacer(modifier = GlanceModifier.width(6.dp))
        Text(
            text = "Вода",
            style = TextStyle(
                color = ColorProvider(TextPrimary),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        )
        Spacer(modifier = GlanceModifier.defaultWeight())
        Text(
            text = "Сброс",
            modifier = GlanceModifier
                .clickable(actionRunCallback<ResetWaterAction>())
                .padding(horizontal = 4.dp, vertical = 2.dp),
            style = TextStyle(
                color = ColorProvider(TextSecondary),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        )
    }

    Spacer(modifier = GlanceModifier.height(6.dp))

    // Строка 2: крупная цифра + цель слева, круглая кнопка +250 справа
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "$waterMl",
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(TextPrimary),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            )
            Text(
                text = " / ${WaterStorage.DAILY_GOAL_ML} мл",
                maxLines = 1,
                modifier = GlanceModifier.padding(bottom = 4.dp),
                style = TextStyle(
                    color = ColorProvider(TextSecondary),
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            )
        }

        Spacer(modifier = GlanceModifier.defaultWeight())

        Box(
            modifier = GlanceModifier
                .size(48.dp)
                .background(ImageProvider(R.drawable.widget_circle_btn_bg))
                .clickable(actionRunCallback<AddWaterAction>()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+${WaterStorage.STEP_ML}",
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(ButtonTextDark),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            )
        }
    }

    Spacer(modifier = GlanceModifier.height(10.dp))

    // Строка 3: полоса прогресса
    LinearProgressIndicator(
        progress = progress,
        modifier = GlanceModifier
            .fillMaxWidth()
            .height(7.dp)
            .cornerRadius(99.dp),
        color = ColorProvider(AccentGreen),
        backgroundColor = ColorProvider(ProgressTrack)
    )
}

class AddWaterAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        WaterStorage.addWater(context)
    }
}

class ResetWaterAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        WaterStorage.reset(context)
    }
}