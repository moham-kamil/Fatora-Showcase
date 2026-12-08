# Making invoices easier to read and enter

## The feedback that shaped the product

My father had difficulty reading invoice details at the default PDF size and wanted to spend less time typing. These were separate problems. The PDF needed to remain suitable for A5 export and printing, while the preview needed magnification and the editor needed faster input.

## Interaction decisions

- **PDF reading.** The Compose preview supports pinch, double tap, zoom buttons and fit-to-page. Zoom is clamped between 100% and 400%. Saved scale and normalized pan fractions retain meaningful state during reconfiguration. Bitmap rendering runs off the UI thread and resolution updates are delayed until a zoom level settles.
- **Arabic RTL.** Arabic remains the primary interface. Numeric and mixed-direction text is isolated where needed, and the native Android keyboard remains available for Arabic and decimal input.
- **Different screen sizes.** The phone layout uses compact navigation, and the wider layout uses a rail and makes more room for the workspace. Editor and preview state are retained across supported configuration changes.
- **Less typing.** Quick-service suggestions, local customer matches and optional Libyan Arabic voice edits reduce repeated entry. Manual editing remains available and users confirm financial mutations through the existing workflow.

Zoom depends on bitmap resolution and memory, so the preview bounds both. Visible zoom controls provide alternatives to pinch. These decisions were shaped by owner feedback and checks on the app; the portfolio makes no independent accessibility certification claim.

**Evidence.** `InvoicePreviewZoom`, the lifecycle test for zoom bounds and reset, Compose navigation, and recorded owner acceptance. [Compose excerpt](../../code-samples/ZoomableInvoicePage.kt) · [Runnable geometry checks](../../code-samples/zoom-math/)
