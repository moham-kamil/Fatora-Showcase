# Architecture

Fatora is a Kotlin Android app organized around Compose screens, an invoice ViewModel, feature repositories, a Room database, and focused adapters for cloud services and Android platform APIs. The diagrams show responsibilities and data flow. Several edges, such as voice recording and PDF rendering, run outside the repository path.

## Application boundaries

```mermaid
flowchart TB
    Activity["Android activity · session and workspace"] --> UI["Compose screens"]
    UI --> VM["Invoice ViewModel"]
    VM --> Data["Invoice, payment and recovery repositories"]
    Data --> Room[("Room")]
    Room <-->|"WorkManager and sync engine"| Firestore["Authorized Firestore"]
    UI --> Output["PDF preview, export, QR and print"]
    UI --> Voice["Voice capture and interpretation"]
    VM --> Output
    UI --> Backup["Encrypted backup and restore"]
    Backup <--> Room
```

Room supplies locally available invoice and ledger state. Cloud and platform operations have separate entry points. For example, app lock protects access to the UI, while Firebase authorization governs network operations. The app keeps production and testing packages, Firebase projects, credentials, and signing identities separate.

## Compose and state

```mermaid
flowchart LR
    Form["Compose editor fields"] --> Action["User intent"]
    Action --> VM["ViewModel · working copy"]
    VM --> Form
    VM --> Recovery["Autosave and recovery"]
    VM --> Save["Explicit save or issue"]
    Query["History search input"] --> Flow["MutableStateFlow · term and retry counter"]
    Flow --> Latest["Latest query · brief delay for nonblank input"]
    Latest --> History["Room-backed repository · cancellable mapping"]
    History --> UI["StateFlow · loading, records or failure"]
```

The working copy and transient UI flags use Compose snapshot state. The invoice history uses a `StateFlow` scoped to the ViewModel, with collection controlled by subscribers. A new search cancels the prior query, and retry changes the query token even when the search text stays the same. Background mapping checks for cancellation while calculating ledger summaries. Issued edits stay separate from the canonical invoice until confirmed.

## Local and cloud data

```mermaid
flowchart LR
    Edit["Edit, issue or record payment"] --> Local["Room transaction"]
    Local --> Invoice[("Invoice, items and ledger")]
    Local --> Outbox[("Durable pending operation")]
    Outbox --> Worker["Authenticated background worker"]
    Worker --> Tx["Firestore transaction"]
    Tx --> Remote[("Current record, operation receipt and sequence head")]
    Remote --> Pull["Page ordered changes"]
    Pull --> Local
```

Money uses exact decimal arithmetic and integer minor units where modeled. Numbering binds a persistent installation prefix to a local counter; a cloud reservation prevents a replicated number from binding to another invoice. Payment reversals preserve the original entry. A deposit recorded while editing becomes a payment only through first issuance.

## Offline synchronization

```mermaid
sequenceDiagram
    participant U as User
    participant R as Room
    participant W as WorkManager worker
    participant F as Firestore
    U->>R: Save record and queue operation atomically
    Note over R,W: Offline work remains durable
    W->>F: Pull changes after local checkpoint
    F-->>W: Ordered page
    W->>R: Ingest validated records and update checkpoint
    W->>F: Push pending operations with their existing keys
    F-->>W: Receipt or conflict
    W->>R: Acknowledge or retain for review
    W->>F: Pull again after successful pushes
```

Foreground lifecycle signals and scheduled work request synchronization. The worker serializes passes and retries eligible transient failures. The engine uses limited batches, treats an operation receipt as the acknowledgement, and retains conflicting work. A recovered backup reconciles against cloud history before queued work can upload. This approach preserves offline availability but makes conflict handling and generation boundaries explicit parts of the product.

## Voice request lifecycle

```mermaid
sequenceDiagram
    participant U as User
    participant C as Android capture
    participant G as Firebase AI Logic and Gemini
    participant P as Local parser and validator
    participant E as Editor working copy
    U->>C: Record after consent and permission
    C->>G: Bounded WAV and reduced editor context
    G-->>P: Structured operation response
    P->>P: Check syntax, fields, references and amounts
    P->>E: Candidate patch
    E->>E: Recheck editor snapshot and stored revision
    E-->>U: Show edits for normal review and save
```

A validated policy governs supported models, time budgets, cooldowns, and structured response profiles. The provider receives raw audio, generic workshop labels, temporary references, and missing-field signals. Stored customer records, current prices, and arbitrary descriptions stay local. Voice needs connectivity. Manual editing remains available offline.

## Failure paths

```mermaid
flowchart TD
    Work["Sync pass or voice request"] --> Problem{"Failure"}
    Problem -->|"Transient sync error"| Retry["WorkManager retry with pending operation retained"]
    Problem -->|"Conflict or rejected outgoing record"| Review["Keep local state and expose review"]
    Problem -->|"Invalid contiguous incoming record"| Hold["Quarantine record and advance checkpoint"]
    Problem -->|"Missing sequence or failed restore check"| Stop["Stop advancement and retain evidence"]
    Problem -->|"Eligible provider failure"| Fallback["Try bounded model or schema fallback"]
    Problem -->|"Global error or stale voice result"| Manual["Keep editor available for manual input"]
```

The application favors preserving work over silently accepting a conflicting financial or AI-generated result. An authenticated update follows the same principle: verify the expected file size, SHA-256, package, version and signing certificate before invoking Android’s installer. [Implementation evidence](EVIDENCE.md)
