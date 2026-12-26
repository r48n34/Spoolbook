package com.spoolbook.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.spoolbook.app.R
import com.spoolbook.app.domain.WidgetSpool
import com.spoolbook.app.domain.WidgetSummary
import com.spoolbook.app.domain.formatStockPercent
import com.spoolbook.app.domain.parseHexColor

class CompactInventoryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactInventoryWidget()
}

/**
 * Smaller 2 x 1 home-screen widget focused on the single most urgent active
 * spool, omitting the title header so text and the quick-log button fit cleanly
 * inside tight launcher cells.
 */
class CompactInventoryWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode =
        SizeMode.Responsive(
            setOf(
                DpSize(110.dp, 40.dp),
                DpSize(180.dp, 56.dp),
            ),
        )

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        provideSpoolbookWidgetContent(context) { summary, palette ->
            CompactStripContent(summary = summary, palette = palette)
        }
    }
}

internal data class CompactStripSpec(
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val swatchGap: Dp,
    val nameFontSizeSp: Float,
    val metaFontSizeSp: Float,
    val buttonSize: Dp,
    val touchWidth: Dp,
    val showPercent: Boolean,
)

internal fun compactStripSpecFor(widthDp: Float): CompactStripSpec =
    if (widthDp < 145f) {
        CompactStripSpec(
            horizontalPadding = 8.dp,
            verticalPadding = 4.dp,
            swatchGap = 6.dp,
            nameFontSizeSp = 11f,
            metaFontSizeSp = 10f,
            buttonSize = 24.dp,
            touchWidth = 30.dp,
            showPercent = false,
        )
    } else {
        CompactStripSpec(
            horizontalPadding = 12.dp,
            verticalPadding = 6.dp,
            swatchGap = 8.dp,
            nameFontSizeSp = 12f,
            metaFontSizeSp = 10f,
            buttonSize = 28.dp,
            touchWidth = 36.dp,
            showPercent = true,
        )
    }

@Composable
private fun CompactStripContent(
    summary: WidgetSummary,
    palette: WidgetPalette,
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val spec = compactStripSpecFor(size.width.value)
    val first = summary.spools.firstOrNull()

    Box(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .glacierGlass(compact = true, palette = palette),
        contentAlignment = Alignment.Center,
    ) {
        if (first == null) {
            Column(
                modifier =
                    GlanceModifier
                        .fillMaxSize()
                        .clickable(openInventoryAction(context))
                        .semantics { contentDescription = context.getString(R.string.widget_open_inventory_empty) }
                        .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.widget_no_active),
                    style =
                        TextStyle(
                            color = ColorProvider(palette.ink),
                            fontSize = spec.nameFontSizeSp.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    maxLines = 1,
                )
                Text(
                    text = context.getString(R.string.widget_tap_add),
                    style =
                        TextStyle(
                            color = ColorProvider(palette.accent),
                            fontSize = spec.metaFontSizeSp.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    maxLines = 1,
                )
            }
        } else {
            CompactSpoolRow(
                spool = first,
                spec = spec,
                palette = palette,
            )
        }
    }
}

@Composable
private fun CompactSpoolRow(
    spool: WidgetSpool,
    spec: CompactStripSpec,
    palette: WidgetPalette,
) {
    val context = LocalContext.current
    val metaColor = if (spool.lowStock) palette.warning else palette.muted
    val parsedArgb = parseHexColor(spool.colorHex)
    val swatchColor = parsedArgb?.let { Color(it) } ?: palette.line
    val showRim = parsedArgb != null && needsSwatchRim(parsedArgb)
    val metaText =
        if (spec.showPercent) {
            "${formatWidgetGrams(spool.remainingG)} · ${formatStockPercent(spool.percent)}"
        } else {
            formatWidgetGrams(spool.remainingG)
        }

    Row(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier =
                GlanceModifier
                    .defaultWeight()
                    .clickable(openSpoolAction(context, spool.id))
                    .semantics {
                        contentDescription =
                            context.getString(
                                if (spool.lowStock) {
                                    R.string.widget_open_spool_low_description
                                } else {
                                    R.string.widget_open_spool_description
                                },
                                spool.name,
                                formatWidgetGrams(spool.remainingG),
                                formatStockPercent(spool.percent),
                            )
                    }.padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SwatchDot(color = swatchColor, showRim = showRim, palette = palette)
            Spacer(modifier = GlanceModifier.width(spec.swatchGap))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = spool.name,
                    style =
                        TextStyle(
                            color = ColorProvider(palette.ink),
                            fontSize = spec.nameFontSizeSp.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    maxLines = 1,
                )
                Text(
                    text = metaText,
                    style =
                        TextStyle(
                            color = ColorProvider(metaColor),
                            fontSize = spec.metaFontSizeSp.sp,
                        ),
                    maxLines = 1,
                )
            }
        }
        Box(
            modifier =
                GlanceModifier
                    .width(spec.touchWidth)
                    .height(spec.buttonSize + 8.dp)
                    .clickable(logSpoolAction(context, spool.id))
                    .semantics { contentDescription = context.getString(R.string.widget_log_print_description, spool.name) },
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier =
                    GlanceModifier
                        .width(spec.buttonSize)
                        .height(spec.buttonSize)
                        .cobaltGlass(palette),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+",
                    style =
                        TextStyle(
                            color = ColorProvider(palette.onAccent),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    maxLines = 1,
                )
            }
        }
    }
}
