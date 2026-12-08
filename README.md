# Fatora
**Offline-first invoicing for a family workshop in Libya.**

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7353BA) ![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-24685A) ![Room](https://img.shields.io/badge/Storage-Room-52616B)

I built Fatora for my father’s curtains and upholstery business. Customer notebooks and scattered records made it difficult to connect an invoice to its deposit, payments, and outstanding balance. The business now uses Fatora for those day-to-day workflows. The owner verified the production 1.0.0 update on both business devices.

### Three engineering decisions

| User need | Implementation |
|---|---|
| Keep working when connectivity drops | Save invoices, ledger changes and pending synchronization in Room. Retry the same operation after reconnection and surface conflicts for review. |
| Enter orders with less typing | Send optional Libyan Arabic audio to Gemini through Firebase AI Logic. Interpret the structured response as edits to the current draft and validate money and line references locally. |
| Read and print invoices comfortably | Adapt the Arabic RTL interface to phone and tablet layouts. Offer PDF pinch-to-zoom, visible zoom controls and a stable A5 export for Android and supported USB printers. |

Other workflows include draft autosave and recovery, customer and service suggestions, deposits and payment reversals, QR invoice lookup, encrypted backups, and optional device locking.

## Product preview

Fatora’s Compose screens rendered on the JVM with Robolectric and fictional workshop records.

<img src="assets/screenshots/tablet-invoice-editor.png" width="840" alt="Arabic RTL tablet invoice editor. The wide layout puts the customer and line items next to a summary of the total, paid amount, and balance.">

*Tablet editor for a partially paid invoice. The microphone in the customer panel is the entry point for optional voice editing.*

| Invoice history | Draft editor | Payments and deposits |
| --- | --- | --- |
| <img src="assets/screenshots/phone-invoice-history.png" width="250" alt="Arabic phone invoice history with paid, draft and partially paid fictional invoices."> | <img src="assets/screenshots/phone-draft-editor.png" width="250" alt="Arabic phone draft editor with a fictional customer, line items and invoice actions."> | <img src="assets/screenshots/phone-payments-dark.png" width="250" alt="Arabic payments screen in dark mode with a fictional deposit, installment and outstanding balance."> |

<img src="assets/screenshots/tablet-outstanding-dark.png" width="840" alt="Dark-mode Arabic tablet layout showing outstanding balances alongside details for a selected invoice.">

*Outstanding balances in the dark tablet layout.*

[Rendered A5 invoice detail](assets/demo/invoice-output-detail.png) · [Capture and privacy notes](docs/SHARING_REVIEW.md)

## Architecture and delivery

```mermaid
flowchart LR
    UI["Compose · Material 3"] --> VM["ViewModel · editor state and reactive history"]
    VM --> Repo["Invoice and payment repositories"]
    Repo --> DB[("Room · invoices, ledger, outbox")]
    DB <-->|"WorkManager · ordered sync"| Cloud["Firebase Auth · Firestore"]
    UI --> Voice["Voice capture · Firebase AI Logic"]
    Voice --> Patch["Structured response · local validation"]
    Patch --> VM
```

- **Android stack** · Kotlin, Compose, Material 3, ViewModel, StateFlow, coroutines, Room, and WorkManager.
- **Cloud services** · Firebase Authentication, Firestore, App Check, Remote Config, and Firebase AI Logic.
- **Verification and release** · JUnit, Robolectric, Android PDF instrumentation, an isolated Firestore emulator, Gradle and GitHub Actions. Fatora Test uses separate credentials and signing. Production preparation is unsigned; the owner signs locally and approves private publication. The updater verifies the downloaded APK before Android installation.

Explore the [architecture and failure paths](docs/ARCHITECTURE.md) or the [implementation evidence](docs/EVIDENCE.md).

## Read the code

| Excerpt | What to review |
|---|---|
| [Reactive invoice history](code-samples/HistoryFlow.kt) and [repository aggregation](code-samples/InvoiceHistoryQuery.kt) | Latest-query handling, lifecycle-bound collection, failure state, and cancellable background calculations |
| [Save and issue transaction](code-samples/SaveInvoice.kt) | Room transaction, stale-revision checks, local numbering and an idempotent initial deposit |
| [Synchronization engine](code-samples/SyncEngine.kt) | Restore reconciliation, bounded batches, record-level conflict handling, and sequence-gap protection |
| [Voice validation](code-samples/VoiceValidation.kt) | Bounded JSON parsing and protection against applying an outdated result |
| [Compose PDF zoom](code-samples/ZoomableInvoicePage.kt) | Saved gesture state, bounded panning, and rendering away from the UI thread |
| [Runnable Kotlin sample](code-samples/zoom-math/) · [CI verification excerpt](code-samples/AndroidChecks.yml.txt) | Five executable geometry checks and the Android test, lint, and build steps |

[Sample provenance and dependencies](code-samples/README.md)

## Engineering case studies

- [Voice editing in Libyan Arabic](docs/case-studies/AI_VOICE_EDITOR.md)
- [Offline synchronization and financial consistency](docs/case-studies/OFFLINE_SYNC.md)
- [Accessibility and device form factors](docs/case-studies/ACCESSIBILITY_AND_UX.md)
- [Testing and private release engineering](docs/case-studies/TESTING_AND_CI.md)

Fatora is a privately operated application. This independent showcase contains selected excerpts and fictional evidence. The complete application, deployment configuration, and release artifacts remain private. [Sharing and attribution](NOTICE.md)
