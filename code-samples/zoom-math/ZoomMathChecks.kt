// Standalone demonstration checks, adapted from the production JUnit lifecycle test.
fun main() {
    check(previewZoom(5f) == 4f)
    check(previewZoom(.2f) == 1f)
    check(previewZoom(Float.NaN) == 1f)
    check(previewPanLimit(400f, 500f, 1f) == 0f)
    check(previewPanLimit(400f, 500f, 3f) == 350f)
    println("5 zoom and pan checks passed.")
}
