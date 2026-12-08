// Adapted excerpt from VoicePatch.kt and InvoiceViewModel.kt. Selected methods combined; app dependencies omitted.

import android.util.JsonReader
import android.util.JsonToken
import java.io.StringReader
import org.json.JSONObject

internal fun canApplyVoice(current: Invoice?, original: Invoice) = current === original && original.cancelledOn == null && !original.deleted

// Android's JSONObject parser accepts non-JSON syntax. Validate the entire response strictly first.
internal fun strictVoiceJson(text: String, max: Int = 24_000): JSONObject {
    validateVoiceJson(text, max)
    return JSONObject(text)
}

internal fun validateVoiceJson(text: String, max: Int = 24_000) {
    require(text.length in 2..max)
    JsonReader(StringReader(text)).use { reader ->
        fun value(depth: Int) {
            require(depth < 8)
            when (reader.peek()) {
                JsonToken.BEGIN_OBJECT -> {
                    val keys = hashSetOf<String>()
                    reader.beginObject()
                    while (reader.hasNext()) {
                        require(keys.add(reader.nextName()))
                        value(depth + 1)
                    }
                    reader.endObject()
                }
                JsonToken.BEGIN_ARRAY -> {
                    reader.beginArray()
                    while (reader.hasNext()) value(depth + 1)
                    reader.endArray()
                }
                JsonToken.STRING, JsonToken.NUMBER -> reader.nextString()
                JsonToken.BOOLEAN -> reader.nextBoolean()
                JsonToken.NULL -> reader.nextNull()
                else -> error("Invalid JSON value")
            }
        }
        value(0)
        require(reader.peek() == JsonToken.END_DOCUMENT)
    }
}

suspend fun applyVoice(before: Invoice, patch: VoicePatchResult): Boolean {
        if (busy || !canApplyVoice(invoice, before) || patch.invoice == before) return false
        if (before.revision > 0) {
            val official = repository.open(before.id) ?: return false
            if (official.revision != before.revision || official.cancelledOn != null) return false
        }
        if (busy || !canApplyVoice(invoice, before)) return false
        edit(patch.invoice)
        return true
    }
