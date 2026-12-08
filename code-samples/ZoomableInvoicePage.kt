// Production Compose excerpt from InvoicePreviewZoom.kt. Package declaration omitted.

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.roundToInt

internal fun previewZoom(scale: Float) = scale.takeIf(Float::isFinite)?.coerceIn(1f, 4f) ?: 1f
internal fun previewPanLimit(contentPx: Float, viewportPx: Float, zoom: Float) =
    ((contentPx * previewZoom(zoom) - viewportPx) / 2f).coerceAtLeast(0f)

@Composable
internal fun ZoomableInvoicePage(pdf: InvoicePdfFile, page: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    var xFraction by rememberSaveable { mutableFloatStateOf(0f) }
    var yFraction by rememberSaveable { mutableFloatStateOf(0f) }
    var resolution by remember { mutableIntStateOf(2) }
    LaunchedEffect(ceil(zoom).toInt()) {
        delay(180)
        resolution = ceil(zoom).toInt().coerceIn(2, 4)
    }
    val rendered by key(pdf, page) {
        produceState<Result<android.graphics.Bitmap>?>(null, resolution) {
            value = pdfResult {
                withContext(Dispatchers.IO) { renderInvoicePage(context, pdf, page, resolution) }
            }
        }
    }
    val changeZoom: (Float) -> Unit = { next ->
        zoom = previewZoom(next)
        if (zoom == 1f) {
            xFraction = 0f
            yFraction = 0f
        }
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            SecondaryButton(onClick = { changeZoom(zoom + .5f) }, enabled = zoom < 4f) {
                Text(stringResource(R.string.pdf_zoom_in))
            }
            SecondaryButton(onClick = { changeZoom(zoom - .5f) }, enabled = zoom > 1f) {
                Text(stringResource(R.string.pdf_zoom_out))
            }
            TextButton(onClick = { changeZoom(1f) }, enabled = zoom > 1f) { Text(stringResource(R.string.pdf_zoom_fit)) }
            Text(ltr(stringResource(R.string.pdf_zoom_percent, (zoom * 100).roundToInt())))
        }
        BoxWithConstraints(
            Modifier.fillMaxWidth().weight(1f, fill = true).clipToBounds()
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center,
        ) {
            val ratio = A5_WIDTH_PT / A5_HEIGHT_PT
            val pageWidth = minOf(maxWidth, maxHeight * ratio, 520.dp)
            val pageHeight = pageWidth / ratio
            val density = LocalDensity.current
            val width = with(density) { pageWidth.toPx() }
            val height = with(density) { pageHeight.toPx() }
            val viewWidth = constraints.maxWidth.toFloat()
            val viewHeight = constraints.maxHeight.toFloat()
            fun xLimit(at: Float) = previewPanLimit(width, viewWidth, at)
            fun yLimit(at: Float) = previewPanLimit(height, viewHeight, at)
            val transform = rememberTransformableState { delta, pan, _ ->
                changeZoom(zoom * delta)
                val x = xLimit(zoom)
                val y = yLimit(zoom)
                if (x > 0f) xFraction = (xFraction + pan.x / x).coerceIn(-1f, 1f)
                if (y > 0f) yFraction = (yFraction + pan.y / y).coerceIn(-1f, 1f)
            }
            Box(
                Modifier.fillMaxSize()
                    .transformable(transform, canPan = { zoom > 1f })
                    .pointerInput(Unit) { detectTapGestures(onDoubleTap = { changeZoom(if (zoom > 1f) 1f else 2f) }) },
                contentAlignment = Alignment.Center,
            ) {
                val bitmap = rendered?.getOrNull()
                if (bitmap != null) A5PageImage(bitmap, page, pdf.pageCount,
                    Modifier.width(pageWidth).graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = xFraction * xLimit(zoom)
                        translationY = yFraction * yLimit(zoom)
                    })
                else if (rendered?.isFailure == true) StatePanel(stringResource(R.string.page_failed))
                else CircularProgressIndicator()
            }
        }
    }
}
