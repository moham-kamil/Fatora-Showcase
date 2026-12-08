# Editing an invoice by voice

## User problem

The workshop owner preferred to describe an order aloud instead of repeatedly typing Arabic descriptions, quantities, and prices. I introduced an optional voice action inside the invoice editor so the same workflow could create a draft or revise one line in an existing invoice.

## How it works

1. Android captures bounded microphone audio after permission and consent. Capture serializes WAV and rejects unusable input such as silence.
2. Firebase AI Logic passes the audio to Gemini with a compact schema and context containing scoped line references, approved workshop terms, and indicators for missing fields. The context builder filters arbitrary invoice descriptions and excludes saved personal information and existing prices.
3. The response is an operation list. Local code enforces JSON syntax, depth and shape limits, validates allowed operations, resolves unique line targets and checks exact decimal quantity, price and deposit rules. Ambiguous targets remain unchanged.
4. The ViewModel discards results tied to a replaced draft or stale stored revision. Accepted edits modify the working copy. Issuance and official payment changes remain explicit.

The user can correct one item without replacing the invoice. For example, a spoken adjustment to the installation line can update that line while preserving an unrelated curtain item. Issued invoices block voice deposit edits; the payment workflow remains separate.

## Reliability and trade-offs

Early experiments explored on-device recognition. The shipped integration uses cloud audio understanding and a local transaction boundary. Production feedback exposed structured-schema size limits and provider overload. The client uses compact response profiles, reserves time for later attempts, and caches some provider cooldown decisions. Account-wide failures stop fallback rather than spending quota across models.

Speech interpretation remains probabilistic and depends on network and provider availability. The service receives raw audio for the request; users should keep personal or confidential information out of unpaid-service recordings. Manual invoices and calculations remain available offline.

**Evidence.** `VoiceInterpretationTest` covers consecutive edits, ambiguity, private context, currency checks and model failures. `VoiceReliabilityTest` exercises schema fallback and bounded budgets with a test provider. Owner checks of Libyan Arabic ran separately on a real device; these are qualitative observations. [Validation excerpt](../../code-samples/VoiceValidation.kt)
