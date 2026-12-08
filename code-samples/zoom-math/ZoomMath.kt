// Production functions from InvoicePreviewZoom.kt. Isolated from Compose for this example.

internal fun previewZoom(scale: Float) = scale.takeIf(Float::isFinite)?.coerceIn(1f, 4f) ?: 1f
internal fun previewPanLimit(contentPx: Float, viewportPx: Float, zoom: Float) =
    ((contentPx * previewZoom(zoom) - viewportPx) / 2f).coerceAtLeast(0f)
