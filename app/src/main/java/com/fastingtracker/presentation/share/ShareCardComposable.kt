package com.fastingtracker.presentation.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.core.graphics.scale
import com.fastingtracker.R
import com.fastingtracker.domain.model.ShareCardAspectRatio
import com.fastingtracker.domain.model.ShareCardOptions
import com.fastingtracker.domain.model.ShareCardPayload
import com.fastingtracker.domain.model.ShareCardTheme
import com.fastingtracker.presentation.components.FastingVisuals
import com.fastingtracker.ui.theme.LocalFastingColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class ShareCardPalette(
    val background: Color,
    val ambientGlow: Color,
    val surfaceCard: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val cardBorder: Color,
    val fastPrimary: Color,
    val fastGradientEnd: Color,
    val fastSoftBg: Color,
    val milestoneGold: Color,
    val milestoneGoldSoftBg: Color,
    val ringTrack: Color,
    val heatmap0: Color,
    val heatmap1: Color,
    val heatmap2: Color,
    val heatmap3: Color,
    val heatmap2Text: Color
) {
    fun heatmapColor(hours: Double): Color = when {
        hours >= 16.0 -> heatmap3
        hours >= 12.0 -> heatmap2
        hours > 0.0 -> heatmap1
        else -> heatmap0
    }

    fun heatmapTextColor(hours: Double): Color = when {
        hours >= 16.0 -> Color.White
        hours >= 12.0 -> heatmap2Text
        hours > 0.0 -> textPrimary
        else -> textSecondary.copy(alpha = 0.75f)
    }

    companion object {
        fun forTheme(theme: ShareCardTheme): ShareCardPalette = when (theme) {
            ShareCardTheme.WARM_PAPER -> ShareCardPalette(
                background = Color(0xFFFAF8F5),
                ambientGlow = Color(0x1CF2A65A),
                surfaceCard = Color(0xFFFFFFFF),
                textPrimary = Color(0xFF1F1D1A),
                textSecondary = Color(0xFF706B63),
                cardBorder = Color(0x141F1D1A),
                fastPrimary = Color(0xFFE06D3B),
                fastGradientEnd = Color(0xFFF2A65A),
                fastSoftBg = Color(0x1FE06D3B),
                milestoneGold = Color(0xFFC88A2B),
                milestoneGoldSoftBg = Color(0x24C88A2B),
                ringTrack = Color(0xFFEAE4DA),
                heatmap0 = Color(0xFFEFEAE1),
                heatmap1 = Color(0xFFF6D5B8),
                heatmap2 = Color(0xFFEDA36C),
                heatmap3 = Color(0xFFDC6A38),
                heatmap2Text = Color(0xFF1F1D1A)
            )
            ShareCardTheme.DEEP_CHARCOAL -> ShareCardPalette(
                background = Color(0xFF131211),
                ambientGlow = Color(0x17EC7D4B),
                surfaceCard = Color(0xFF1D1C1A),
                textPrimary = Color(0xFFF2EFEA),
                textSecondary = Color(0xFF9E988E),
                cardBorder = Color(0x17F2EFEA),
                fastPrimary = Color(0xFFEC7D4B),
                fastGradientEnd = Color(0xFFF5B46E),
                fastSoftBg = Color(0x29EC7D4B),
                milestoneGold = Color(0xFFE3AA4F),
                milestoneGoldSoftBg = Color(0x2EE3AA4F),
                ringTrack = Color(0xFF2B2825),
                heatmap0 = Color(0xFF262421),
                heatmap1 = Color(0xFF5A3A28),
                heatmap2 = Color(0xFFA25731),
                heatmap3 = Color(0xFFE67947),
                heatmap2Text = Color(0xFFF2EFEA)
            )
        }
    }
}

private val TabularNumStyle = ComposeTextStyle(fontFeatureSettings = "tnum")

@Composable
fun defaultShareCardTheme(): ShareCardTheme =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
        ShareCardTheme.DEEP_CHARCOAL
    } else {
        ShareCardTheme.WARM_PAPER
    }

@Composable
private fun currentAppLocale(): Locale =
    LocalConfiguration.current.locales.get(0) ?: Locale.getDefault()

/**
 * Native Peek-style Context Dialog triggered by 0.5s long-press on eligible cards/ring/rows
 * (`SPEC.md §3.8` Direction A). Mirrors iOS `.contextMenu(menuItems:preview:)`: shows the
 * 3:4 card preview with 1-tap `Share Now` and `Customize Card…` (plus optional Edit/Delete).
 */
@Composable
fun ShareCardPeekDialog(
    payload: ShareCardPayload,
    initialTheme: ShareCardTheme = defaultShareCardTheme(),
    onDismiss: () -> Unit,
    onCustomize: (ShareCardPayload) -> Unit,
    onEditRecord: (() -> Unit)? = null,
    onDeleteRecord: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    val options = remember(initialTheme) { ShareCardOptions(theme = initialTheme) }
    var isExporting by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(296.dp)
                    .clickable(enabled = false) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Scaled 3:4 Card Peek Preview (recorded into GraphicsLayer at canonical resolution for 1-tap Share Now)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                ) {
                    ShareCardScaledBox(
                        payload = payload,
                        options = options,
                        captureLayer = graphicsLayer,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Native-feeling Context Menu Sheet
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, LocalFastingColors.current.cardBorder),
                    shadowElevation = 10.dp
                ) {
                    Column {
                        PeekMenuRow(
                            label = stringResource(R.string.share_now),
                            icon = Icons.Rounded.Share,
                            tint = MaterialTheme.colorScheme.primary,
                            enabled = !isExporting,
                            onClick = {
                                if (isExporting) return@PeekMenuRow
                                isExporting = true
                                scope.launch {
                                    val bitmap = runCatching {
                                        graphicsLayer.toImageBitmap().asAndroidBitmap()
                                    }.getOrNull()
                                    if (bitmap != null) {
                                        shareBitmapViaChooser(context, bitmap, options.aspectRatio)
                                    }
                                    isExporting = false
                                    onDismiss()
                                }
                            }
                        )
                        HorizontalDivider(color = LocalFastingColors.current.cardBorder)
                        PeekMenuRow(
                            label = stringResource(R.string.share_customize_card),
                            icon = Icons.Rounded.Tune,
                            tint = MaterialTheme.colorScheme.onSurface,
                            onClick = {
                                onDismiss()
                                onCustomize(payload)
                            }
                        )
                        if (onEditRecord != null) {
                            HorizontalDivider(color = LocalFastingColors.current.cardBorder)
                            PeekMenuRow(
                                label = stringResource(R.string.share_edit_record),
                                icon = Icons.Rounded.Edit,
                                tint = MaterialTheme.colorScheme.onSurface,
                                onClick = {
                                    onDismiss()
                                    onEditRecord()
                                }
                            )
                        }
                        if (onDeleteRecord != null) {
                            HorizontalDivider(color = LocalFastingColors.current.cardBorder)
                            PeekMenuRow(
                                label = stringResource(R.string.share_delete_record),
                                icon = Icons.Rounded.DeleteOutline,
                                tint = MaterialTheme.colorScheme.error,
                                onClick = {
                                    onDismiss()
                                    onDeleteRecord()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeekMenuRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = tint
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Minimal Share Card Preview BottomSheet (`SPEC.md §3.8`):
 * - Header: Done | Share Card | 3:4 / 9:16 segmented pill
 * - Live scaled card preview recorded via `rememberGraphicsLayer()`
 * - 2 equal-width Theme Swatches (Warm Paper / Deep Charcoal)
 * - Equal-width dynamic Privacy Chips (Times/DateRange/Month, Streak, Mood & Notes)
 * - Single native Share CTA (stays open after sharing; zero storage/media permissions)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardPreviewSheet(
    payload: ShareCardPayload,
    initialTheme: ShareCardTheme = defaultShareCardTheme(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fastingColors = LocalFastingColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val graphicsLayer = rememberGraphicsLayer()

    var options by remember(payload, initialTheme) {
        mutableStateOf(ShareCardOptions(theme = initialTheme))
    }
    var isSharing by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Done | Share Card | 3:4 / 9:16
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.done),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = stringResource(R.string.share_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, fastingColors.cardBorder)
                ) {
                    Row(modifier = Modifier.padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        ShareCardAspectRatio.entries.forEach { ratio ->
                            val selected = options.aspectRatio == ratio
                            Surface(
                                onClick = { options = options.copy(aspectRatio = ratio) },
                                shape = CircleShape,
                                color = if (selected) fastingColors.fastSoftBg else Color.Transparent
                            ) {
                                Text(
                                    text = ratio.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Live Card Preview Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(352.dp),
                contentAlignment = Alignment.Center
            ) {
                val ratioFloat = options.aspectRatio.logicalWidthDp.toFloat() / options.aspectRatio.logicalHeightDp.toFloat()
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(ratioFloat)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, fastingColors.cardBorder, RoundedCornerShape(22.dp))
                ) {
                    ShareCardScaledBox(
                        payload = payload,
                        options = options,
                        captureLayer = graphicsLayer,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // 2 Equal-Width Theme Swatches
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemeSwatchButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.share_theme_warm_paper),
                    swatchColor = Color(0xFFFAF8F5),
                    selected = options.theme == ShareCardTheme.WARM_PAPER,
                    onClick = { options = options.copy(theme = ShareCardTheme.WARM_PAPER) }
                )
                ThemeSwatchButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.share_theme_deep_charcoal),
                    swatchColor = Color(0xFF131211),
                    selected = options.theme == ShareCardTheme.DEEP_CHARCOAL,
                    onClick = { options = options.copy(theme = ShareCardTheme.DEEP_CHARCOAL) }
                )
            }

            // Equal-Width Dynamic Privacy Chips
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    text = stringResource(R.string.share_section_display),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                val timeChipLabel = when (payload) {
                    is ShareCardPayload.InProgress, is ShareCardPayload.Completed ->
                        stringResource(R.string.share_chip_times)
                    is ShareCardPayload.Weekly ->
                        stringResource(R.string.share_chip_date_range)
                    is ShareCardPayload.MonthlyHeatmap ->
                        stringResource(R.string.share_chip_month)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrivacyChip(
                        modifier = Modifier.weight(1f),
                        label = timeChipLabel,
                        checked = options.showTimeInfo,
                        onClick = { options = options.copy(showTimeInfo = !options.showTimeInfo) }
                    )
                    if (payload.supportsStreakToggle) {
                        PrivacyChip(
                            modifier = Modifier.weight(1f),
                            label = stringResource(R.string.share_chip_streak),
                            checked = options.showStreak,
                            onClick = { options = options.copy(showStreak = !options.showStreak) }
                        )
                    }
                    if (payload.supportsMoodAndNotesToggle) {
                        PrivacyChip(
                            modifier = Modifier.weight(1f),
                            label = stringResource(R.string.share_chip_mood_notes),
                            checked = options.showMoodAndNotes,
                            onClick = { options = options.copy(showMoodAndNotes = !options.showMoodAndNotes) }
                        )
                    }
                }
            }

            // Single Native Share CTA (stays open after sharing)
            Button(
                onClick = {
                    if (isSharing) return@Button
                    isSharing = true
                    scope.launch {
                        val bitmap = runCatching {
                            graphicsLayer.toImageBitmap().asAndroidBitmap()
                        }.getOrNull()
                        if (bitmap != null) {
                            shareBitmapViaChooser(context, bitmap, options.aspectRatio)
                        }
                        isSharing = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.share_card_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ThemeSwatchButton(
    modifier: Modifier = Modifier,
    label: String,
    swatchColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else fastingColors.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(1.dp, fastingColors.cardBorder, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PrivacyChip(
    modifier: Modifier = Modifier,
    label: String,
    checked: Boolean,
    onClick: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (checked) fastingColors.eatSoftBg else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f) else fastingColors.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (checked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (checked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Scales the canonical logical `360×480` or `360×640` Organic Minimal card cleanly into
 * any preview/capture container while preserving exact typography proportions.
 * When `captureLayer` is provided, records the unscaled canonical card so exported PNGs
 * are full-resolution and free of preview-container rounded-corner clipping.
 */
@Composable
private fun ShareCardScaledBox(
    payload: ShareCardPayload,
    options: ShareCardOptions,
    modifier: Modifier = Modifier,
    captureLayer: GraphicsLayer? = null
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val logicalW = options.aspectRatio.logicalWidthDp.dp
        val logicalH = options.aspectRatio.logicalHeightDp.dp
        val scale = minOf(maxWidth / logicalW, maxHeight / logicalH)

        Box(
            modifier = Modifier
                .requiredSize(logicalW, logicalH)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .drawWithContent {
                    if (captureLayer != null) {
                        captureLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(captureLayer)
                    } else {
                        drawContent()
                    }
                }
        ) {
            ShareCardCanvas(payload = payload, rawOptions = options)
        }
    }
}

@Composable
private fun ShareCardCanvas(
    payload: ShareCardPayload,
    rawOptions: ShareCardOptions
) {
    val options = payload.effectiveOptions(rawOptions)
    val palette = remember(options.theme) { ShareCardPalette.forTheme(options.theme) }
    val isStory = options.aspectRatio == ShareCardAspectRatio.STORY_9X16

    Box(
        modifier = Modifier
            .requiredSize(options.aspectRatio.logicalWidthDp.dp, options.aspectRatio.logicalHeightDp.dp)
            .background(palette.background)
    ) {
        // Subtle Organic Minimal top radial glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(palette.ambientGlow, Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.14f),
                    radius = size.width * 0.72f
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 24.dp,
                    vertical = if (isStory) 30.dp else 22.dp
                ),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ShareCardTopBar(payload = payload, options = options, palette = palette)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when (payload) {
                    is ShareCardPayload.InProgress -> InProgressCardBody(payload, options, palette, isStory)
                    is ShareCardPayload.Completed -> CompletedCardBody(payload, options, palette, isStory)
                    is ShareCardPayload.Weekly -> WeeklyCardBody(payload, options, palette, isStory)
                    is ShareCardPayload.MonthlyHeatmap -> MonthlyHeatmapCardBody(payload, options, palette, isStory)
                }
            }

            ShareCardFooter(palette = palette)
        }
    }
}

@Composable
private fun ShareCardTopBar(
    payload: ShareCardPayload,
    options: ShareCardOptions,
    palette: ShareCardPalette
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (payload) {
            is ShareCardPayload.InProgress -> {
                CardNeutralPill(
                    text = "${payload.planName} · ${stringResource(R.string.share_in_progress_pill)}",
                    palette = palette
                )
                if (options.showStreak) {
                    CardStreakPill(payload.streakCount, palette)
                } else if (options.showTimeInfo) {
                    val locale = currentAppLocale()
                    Text(
                        text = formatShortLocalizedDate(
                            payload.capturedAt.atZone(ZoneId.systemDefault()).toLocalDate(),
                            locale
                        ),
                        style = TabularNumStyle,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary
                    )
                }
            }
            is ShareCardPayload.Completed -> {
                CardNeutralPill(text = payload.planName, palette = palette)
                if (payload.goalReached) {
                    Surface(shape = CircleShape, color = palette.milestoneGoldSoftBg) {
                        Text(
                            text = stringResource(R.string.completion_goal_reached),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.milestoneGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                } else {
                    CardNeutralPill(text = stringResource(R.string.completion_title), palette = palette)
                }
            }
            is ShareCardPayload.Weekly -> {
                if (options.showTimeInfo) {
                    CardNeutralPill(text = stringResource(R.string.share_last_7_days_pill), palette = palette)
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                if (options.showStreak) {
                    CardStreakPill(payload.streakCount, palette)
                }
            }
            is ShareCardPayload.MonthlyHeatmap -> {
                if (options.showTimeInfo) {
                    CardNeutralPill(text = stringResource(R.string.monthly_heatmap), palette = palette)
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                if (options.showStreak) {
                    CardStreakPill(payload.streakCount, palette)
                }
            }
        }
    }
}

@Composable
private fun InProgressCardBody(
    data: ShareCardPayload.InProgress,
    options: ShareCardOptions,
    palette: ShareCardPalette,
    isStory: Boolean
) {
    val ringDiameter = if (isStory) 222.dp else 196.dp
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val zone = ZoneId.systemDefault()
    val startClock = data.startTime.atZone(zone).format(timeFormatter)
    val targetClock = data.targetEndTime.atZone(zone).format(timeFormatter)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isStory) 20.dp else 14.dp)
    ) {
        // Phase Pill
        Surface(
            shape = CircleShape,
            color = if (data.isGoalReached) palette.milestoneGoldSoftBg else palette.fastSoftBg
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(
                        if (data.isGoalReached) R.drawable.ic_ft_goal_reached
                        else FastingVisuals.phaseIconRes(data.subPhase)
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = if (data.isGoalReached) palette.milestoneGold else palette.fastPrimary
                )
                Text(
                    text = stringResource(FastingVisuals.phaseTitleRes(data.subPhase)),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (data.isGoalReached) palette.milestoneGold else palette.fastPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Static 360° Progress Ring + Milestone Nodes
        ShareStaticRing(
            data = data,
            diameter = ringDiameter,
            palette = palette
        )

        if (options.showTimeInfo) {
            if (isStory) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShareStatBox(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.started_at_label),
                        value = startClock,
                        palette = palette
                    )
                    ShareStatBox(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.target_end_label),
                        value = targetClock,
                        palette = palette
                    )
                }
            } else {
                Text(
                    text = "${stringResource(R.string.started_at_label)} $startClock · ${stringResource(R.string.target_end_label)} $targetClock",
                    style = TabularNumStyle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ShareStaticRing(
    data: ShareCardPayload.InProgress,
    diameter: Dp,
    palette: ShareCardPalette
) {
    val nodeSize = 24.dp
    val strokeWidth = 14.dp
    val targetHours = maxOf(data.planFastingHours, 1)
    val milestones = remember(targetHours) {
        FastingVisuals.RING_MILESTONES.filter { it.hours <= targetHours }
    }

    Box(
        modifier = Modifier.size(diameter + nodeSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(diameter)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = palette.ringTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (data.progressFraction > 0.001f) {
                val colors = if (data.isGoalReached) {
                    listOf(palette.fastPrimary, palette.milestoneGold, palette.fastGradientEnd)
                } else {
                    listOf(palette.fastPrimary, palette.fastGradientEnd, palette.fastPrimary)
                }
                rotate(degrees = -90f) {
                    drawArc(
                        brush = Brush.sweepGradient(colors),
                        startAngle = 0f,
                        sweepAngle = 360f * data.progressFraction,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
        }

        // Circumference milestone nodes (mirrors HomeScreen 360° targetHours layout)
        val radiusDp = (diameter - strokeWidth).value / 2f
        milestones.forEach { ms ->
            val isGoalNode = ms.hours == targetHours
            val angleDeg = if (isGoalNode) {
                -90.0
            } else {
                val fraction = (ms.hours.toFloat() / targetHours.toFloat()).coerceIn(0.06f, 0.94f)
                fraction * 360.0 - 90.0
            }
            val angleRad = Math.toRadians(angleDeg)
            val xDp = (radiusDp * cos(angleRad)).toFloat()
            val yDp = (radiusDp * sin(angleRad)).toFloat()
            val unlocked = data.elapsedSeconds >= ms.hours * 3600L

            Box(
                modifier = Modifier
                    .offset { IntOffset(xDp.dp.roundToPx(), yDp.dp.roundToPx()) }
                    .size(nodeSize + 5.dp)
                    .clip(CircleShape)
                    .background(palette.background),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(nodeSize)
                        .clip(CircleShape)
                        .background(
                            when {
                                unlocked && isGoalNode && data.isGoalReached -> palette.milestoneGold
                                unlocked -> palette.fastPrimary
                                else -> palette.surfaceCard
                            }
                        )
                        .then(
                            if (!unlocked) Modifier.border(1.dp, palette.cardBorder, CircleShape)
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(
                            if (isGoalNode && data.isGoalReached) R.drawable.ic_ft_goal_reached else ms.iconRes
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = if (unlocked) Color.White else palette.textSecondary.copy(alpha = 0.75f)
                    )
                }
            }
        }

        // Center Elapsed Readout
        Column(
            modifier = Modifier.width(diameter - strokeWidth * 2.8f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.elapsed_label),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textSecondary
            )
            Text(
                text = formatCompactHM(data.elapsedSeconds),
                style = TabularNumStyle,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = if (data.isGoalReached) palette.milestoneGold else palette.textPrimary,
                maxLines = 1
            )
            if (data.isGoalReached) {
                Surface(shape = CircleShape, color = palette.milestoneGoldSoftBg) {
                    Text(
                        text = stringResource(R.string.goal_reached_badge, formatCompactHM(data.overtimeSeconds)),
                        style = TabularNumStyle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.milestoneGold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.share_progress_of_plan, data.progressPercent, data.planName),
                    style = TabularNumStyle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompletedCardBody(
    data: ShareCardPayload.Completed,
    options: ShareCardOptions,
    palette: ShareCardPalette,
    isStory: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isStory) 16.dp else 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (data.goalReached) palette.milestoneGoldSoftBg else palette.fastSoftBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(
                    if (data.goalReached) R.drawable.ic_ft_goal_reached
                    else FastingVisuals.phaseIconRes(data.highestPhase)
                ),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = if (data.goalReached) palette.milestoneGold else palette.fastPrimary
            )
        }

        Text(
            text = stringResource(
                if (data.goalReached) R.string.share_goal_complete_title else R.string.share_early_complete_title
            ),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = formatCompactHM(data.durationSeconds),
            style = TabularNumStyle,
            fontSize = if (isStory) 46.sp else 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (data.goalReached) palette.milestoneGold else palette.fastPrimary
        )

        if (options.showTimeInfo) {
            val locale = currentAppLocale()
            Text(
                text = formatLocalizedSpan(data.startTime, data.endTime, locale),
                style = TabularNumStyle,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textSecondary
            )
        }

        if (options.showStreak) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShareStatBox(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.completion_highest_phase),
                    value = stringResource(FastingVisuals.phaseTitleRes(data.highestPhase)),
                    iconRes = FastingVisuals.phaseIconRes(data.highestPhase),
                    palette = palette
                )
                ShareStatBox(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.completion_streak),
                    value = stringResource(R.string.streak_days_short, data.streakCount),
                    iconRes = R.drawable.ic_ft_phase_fat_burning,
                    palette = palette
                )
            }
        } else {
            ShareStatBox(
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(R.string.completion_highest_phase),
                value = stringResource(FastingVisuals.phaseTitleRes(data.highestPhase)),
                iconRes = FastingVisuals.phaseIconRes(data.highestPhase),
                centered = true,
                palette = palette
            )
        }

        if (options.showMoodAndNotes && data.supportsMoodAndNotesToggle) {
            val moodOpt = FastingVisuals.moodOption(data.mood)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceCard,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (moodOpt != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = painterResource(moodOpt.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = palette.fastPrimary
                            )
                            Text(
                                text = stringResource(moodOpt.labelRes),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                        }
                    }
                    data.displayNotes?.let { note ->
                        Text(
                            text = note,
                            fontSize = 11.5.sp,
                            color = palette.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyCardBody(
    data: ShareCardPayload.Weekly,
    options: ShareCardOptions,
    palette: ShareCardPalette,
    isStory: Boolean
) {
    val ceiling = maxOf(data.yAxisCeiling, 24.0)
    val chartHeight = if (isStory) 182.dp else 148.dp
    val headroom = 15.dp
    val plotHeight = chartHeight - headroom
    val locale = currentAppLocale()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (isStory) 16.dp else 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val headline = if (options.showTimeInfo && data.startDate != null && data.endDate != null) {
                    "${formatShortLocalizedDate(data.startDate!!, locale)} – ${formatShortLocalizedDate(data.endDate!!, locale)}"
                } else {
                    stringResource(R.string.share_last_7_days_pill)
                }
                Text(
                    text = headline,
                    style = TabularNumStyle,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.share_total_hours_subtitle, data.totalHours.roundToInt()),
                    style = TabularNumStyle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textSecondary
                )
            }
            Surface(shape = CircleShape, color = palette.fastSoftBg) {
                Text(
                    text = "16h",
                    style = TabularNumStyle,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.fastPrimary,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        // Bar Chart Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceCard,
            border = BorderStroke(1.dp, palette.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chartHeight)
                ) {
                    // Gridlines & right-aligned Y-axis ticks
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 28.dp)
                    ) {
                        val headroomPx = headroom.toPx()
                        val plotPx = size.height - headroomPx
                        val yTop = headroomPx
                        val y16 = headroomPx + plotPx * (1f - (16.0 / ceiling).toFloat().coerceIn(0f, 1f))
                        val y12 = headroomPx + plotPx * (1f - (12.0 / ceiling).toFloat().coerceIn(0f, 1f))
                        val yBottom = size.height - 0.5f

                        drawLine(palette.cardBorder, Offset(0f, yTop), Offset(size.width, yTop), strokeWidth = 1.dp.toPx())
                        drawLine(
                            color = palette.textSecondary.copy(alpha = 0.5f),
                            start = Offset(0f, y16),
                            end = Offset(size.width, y16),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                        drawLine(palette.cardBorder, Offset(0f, y12), Offset(size.width, y12), strokeWidth = 1.dp.toPx())
                        drawLine(palette.cardBorder, Offset(0f, yBottom), Offset(size.width, yBottom), strokeWidth = 1.dp.toPx())
                    }

                    // Right-aligned ticks
                    val y16Frac = (1f - (16.0 / ceiling).toFloat().coerceIn(0f, 1f))
                    val y12Frac = (1f - (12.0 / ceiling).toFloat().coerceIn(0f, 1f))
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "${ceiling.roundToInt()}h",
                            style = TabularNumStyle,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(y = headroom - 6.dp)
                        )
                        Text(
                            text = "16h",
                            style = TabularNumStyle,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.fastPrimary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(y = headroom + plotHeight * y16Frac - 6.dp)
                        )
                        Text(
                            text = "12h",
                            style = TabularNumStyle,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(y = headroom + plotHeight * y12Frac - 6.dp)
                        )
                        Text(
                            text = "0h",
                            style = TabularNumStyle,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }

                    // 7 Bars
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = 28.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        data.days.forEach { day ->
                            val ratio = (day.totalHours / ceiling).toFloat().coerceIn(0f, 1f)
                            val barHeight = if (day.totalHours > 0.0) maxOf(6.dp, plotHeight * ratio) else 4.dp
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                if (day.totalHours > 0.0) {
                                    Text(
                                        text = "${day.totalHours.roundToInt()}",
                                        style = TabularNumStyle,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                        .background(
                                            when {
                                                day.totalHours <= 0.0 -> palette.ringTrack
                                                day.totalHours >= 16.0 -> palette.fastPrimary
                                                else -> palette.fastGradientEnd
                                            }
                                        )
                                )
                            }
                        }
                    }
                }

                // Weekday Labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    data.days.forEach { day ->
                        Text(
                            text = day.date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShareStatBox(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.share_stat_goal_days),
                value = "${data.goalDaysCount} / 7",
                palette = palette
            )
            ShareStatBox(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.average_fast),
                value = String.format(Locale.US, "%.1fh", data.averageHours),
                palette = palette
            )
            ShareStatBox(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.longest_fast),
                value = String.format(Locale.US, "%.1fh", data.longestHours),
                palette = palette
            )
        }
    }
}

@Composable
private fun MonthlyHeatmapCardBody(
    data: ShareCardPayload.MonthlyHeatmap,
    options: ShareCardOptions,
    palette: ShareCardPalette,
    isStory: Boolean
) {
    val today = remember { LocalDate.now() }
    val locale = currentAppLocale()
    val daysInMonth = data.month.lengthOfMonth()
    val firstDayOffset = data.month.atDay(1).dayOfWeek.value - 1 // Mon = 0
    val rows = (firstDayOffset + daysInMonth + 6) / 7
    val cellHeight = if (isStory) 32.dp else 28.dp
    val weekdayLabels = listOf(
        R.string.weekday_mon, R.string.weekday_tue, R.string.weekday_wed,
        R.string.weekday_thu, R.string.weekday_fri, R.string.weekday_sat, R.string.weekday_sun
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (isStory) 16.dp else 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (options.showTimeInfo) formatLocalizedMonthTitle(data.month, locale) else stringResource(R.string.monthly_heatmap),
                    style = TabularNumStyle,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.share_total_hours_subtitle, data.totalHours.roundToInt()),
                    style = TabularNumStyle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textSecondary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(stringResource(R.string.heatmap_legend_min), style = TabularNumStyle, fontSize = 9.sp, color = palette.textSecondary)
                listOf(palette.heatmap0, palette.heatmap1, palette.heatmap2, palette.heatmap3).forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(2.5.dp))
                            .background(c)
                    )
                }
                Text(stringResource(R.string.heatmap_legend_max), style = TabularNumStyle, fontSize = 9.sp, color = palette.textSecondary)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceCard,
            border = BorderStroke(1.dp, palette.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    weekdayLabels.forEach { res ->
                        Text(
                            text = stringResource(res),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (c in 0 until 7) {
                            val dayNum = r * 7 + c - firstDayOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val date = data.month.atDay(dayNum)
                                val isFuture = date.isAfter(today)
                                val hrs = data.dailyHours[date] ?: 0.0
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(cellHeight)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (isFuture) palette.heatmap0.copy(alpha = 0.45f) else palette.heatmapColor(hrs)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = TabularNumStyle,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isFuture) palette.textSecondary.copy(alpha = 0.35f) else palette.heatmapTextColor(hrs)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(cellHeight))
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShareStatBox(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.share_month_fasts_label),
                value = "${data.completedCount}",
                palette = palette
            )
            ShareStatBox(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.average_fast),
                value = String.format(Locale.US, "%.1fh", data.averageHours),
                palette = palette
            )
            ShareStatBox(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.longest_fast),
                value = String.format(Locale.US, "%.1fh", data.longestHours),
                palette = palette
            )
        }
    }
}

@Composable
private fun ShareCardFooter(palette: ShareCardPalette) {
    Column {
        HorizontalDivider(color = palette.cardBorder)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DualRhythmBrandMark()
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary.copy(alpha = 0.82f)
            )
        }
    }
}

@Composable
private fun DualRhythmBrandMark() {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(4.5.dp))
            .background(Color(0xFF1C1A18)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.30f
            val stroke = Stroke(width = size.minDimension * 0.13f, cap = StrokeCap.Round)
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            drawArc(
                brush = Brush.linearGradient(listOf(Color(0xFFEC7D4B), Color(0xFFF5B46E))),
                startAngle = -90f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = Color(0xFF69A086),
                startAngle = 185f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
        }
    }
}

@Composable
private fun CardNeutralPill(text: String, palette: ShareCardPalette) {
    Surface(
        shape = CircleShape,
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Text(
            text = text,
            style = TabularNumStyle,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun CardStreakPill(streak: Int, palette: ShareCardPalette) {
    Surface(
        shape = CircleShape,
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ft_phase_fat_burning),
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = palette.fastPrimary
            )
            Text(
                text = stringResource(R.string.streak_days_short, streak),
                style = TabularNumStyle,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary
            )
        }
    }
}

@Composable
private fun ShareStatBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    iconRes: Int? = null,
    centered: Boolean = false,
    palette: ShareCardPalette
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (iconRes != null) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = palette.fastPrimary
                    )
                }
                Text(
                    text = value,
                    style = TabularNumStyle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun formatCompactHM(totalSeconds: Long): String {
    val totalMinutes = (totalSeconds.coerceAtLeast(0L)) / 60L
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
        hours > 0 -> "${hours}h"
        else -> "${minutes}m"
    }
}

private fun formatShortLocalizedDate(date: LocalDate, locale: Locale): String {
    val pattern = when (locale.language) {
        "zh", "ja" -> "M月d日"
        "ko" -> "M월 d일"
        "de" -> "d. MMM"
        "es", "fr" -> "d MMM"
        else -> "MMM d"
    }
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}

private fun formatLocalizedSpan(start: Instant, end: Instant, locale: Locale): String {
    val zone = ZoneId.systemDefault()
    val pattern = when (locale.language) {
        "zh", "ja" -> "M月d日 HH:mm"
        "ko" -> "M월 d일 HH:mm"
        "de" -> "d. MMM, HH:mm"
        "es", "fr" -> "d MMM, HH:mm"
        else -> "MMM d, HH:mm"
    }
    val formatter = DateTimeFormatter.ofPattern(pattern, locale)
    return "${start.atZone(zone).format(formatter)} → ${end.atZone(zone).format(formatter)}"
}

private fun formatLocalizedMonthTitle(month: YearMonth, locale: Locale): String {
    val pattern = when (locale.language) {
        "zh" -> "yyyy 年 M 月"
        "ja" -> "yyyy年 M月"
        "ko" -> "yyyy년 M월"
        else -> "MMMM yyyy"
    }
    return month.format(DateTimeFormatter.ofPattern(pattern, locale))
}

/**
 * Exports a rendered Share Card `Bitmap` as a crisp PNG into `cacheDir/shared_cards/`
 * and launches the native Android Share Sheet via `FileProvider` (zero storage/network permissions).
 */
suspend fun shareBitmapViaChooser(
    context: Context,
    bitmap: Bitmap,
    aspectRatio: ShareCardAspectRatio
) {
    val pngFile = withContext(Dispatchers.IO) {
        val targetW = aspectRatio.logicalWidthDp * 3
        val targetH = aspectRatio.logicalHeightDp * 3
        val exportBitmap = if (bitmap.width != targetW || bitmap.height != targetH) {
            bitmap.scale(targetW, targetH)
        } else {
            bitmap
        }
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "fasting_tracker_card_${aspectRatio.name.lowercase(Locale.US)}.png")
        FileOutputStream(file).use { out ->
            exportBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        if (exportBitmap !== bitmap) {
            exportBitmap.recycle()
        }
        file
    }

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        pngFile
    )
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(shareIntent, context.getString(R.string.share_card_title)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}
