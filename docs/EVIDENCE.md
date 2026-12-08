# Implementation evidence

This index maps portfolio claims to implementation and verification. Production filenames are included as identifiers. Selected sanitized excerpts are linked where available.

| Claim | Implementation evidence | Verification boundary |
|---|---|---|
| Kotlin Android, Compose and Material 3 | Android Gradle dependencies, Compose activity workspaces, themes and editor | Source inspected. The [Compose excerpt](../code-samples/ZoomableInvoicePage.kt) shows the production preview path. |
| ViewModel state, coroutines and reactive history | `InvoiceViewModel.kt` uses Compose state for editing and StateFlow for the search-backed result. `InvoiceRepository.kt` maps Room data on a background dispatcher. | [ViewModel](../code-samples/HistoryFlow.kt) and [repository](../code-samples/InvoiceHistoryQuery.kt) excerpts. |
| Durable drafts, exact LYD arithmetic, issuance and payments | Room schema, invoice repository, numbering, and payment ledger. | [Save excerpt](../code-samples/SaveInvoice.kt), `PaymentRepositoryTest`, `InvoiceLifecycleTest`, and the [synthetic PDF crop](../assets/demo/invoice-output-detail.png). |
| Authorized offline synchronization and recovery | Firebase Auth, Firestore transactions, WorkManager worker, Room outbox and checkpoint, restore checks and quarantine. | [Sync excerpt](../code-samples/SyncEngine.kt), `SyncEngineTest`, `BackupTest`, and isolated rules suites. |
| Libyan Arabic voice editing with structured output and bounded recovery | Capture, Firebase AI Logic adapter, model policy, strict patch parser and ViewModel comparison. | [Validation excerpt](../code-samples/VoiceValidation.kt), `VoiceInterpretationTest`, `VoiceReliabilityTest`, and qualitative owner feedback on a physical device. |
| A5 PDFs, QR, Android printing and supported USB | PDF layout and media box, preview and delivery, QR lookup, USB profiles and native encoding path. | Synthetic Android PDF/QR instrumentation and owner HP LaserJet P1102 acceptance are separate observations. |
| Responsive Arabic RTL UX and PDF magnification | Compose layout variants, direction utilities, native keyboard interactions, zoom state and off-thread bitmap rendering. | [Zoom excerpt](../code-samples/ZoomableInvoicePage.kt), [executable geometry checks](../code-samples/zoom-math/), historical reconfiguration checks and owner feedback. |
| Automated CI and controlled production deployment | Gradle flavors, Actions test/build workflow, local signing pipeline and Android updater. | [Verification steps](../code-samples/AndroidChecks.yml.txt) and successful owner installation of 1.0.0 on both production devices. |
| Backup and security controls | Bounded authenticated backup format, generation/owner checks, device lock, variant configuration checks and verified APK delivery. | `BackupTest`, `DeviceLockTest`, `EnvironmentIsolationTest`, `ProductionUpdateTest`, and the owner’s isolated backup restoration check. |

## Development milestones

The project progressed from local invoices and a payment ledger to A5 output, ordered offline synchronization and recovery. Later milestones added smarter form entry, local locking, verified direct USB printing, and cloud voice editing after on-device experiments. User feedback drove zoom and configuration-state refinements. The private launch followed an audit and corrective milestone addressing exact displayed balances, backup limits, sync isolation, and update recovery.

Historical test results and reported owner acceptance support the deployment claims. They do not represent a new full Android or live-provider test run for this showcase. The current showcase verification covers the runnable Kotlin geometry sample, the committed content, and the explanatory diagrams.
