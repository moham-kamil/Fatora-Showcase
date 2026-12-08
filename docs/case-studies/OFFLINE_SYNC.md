# Keeping financial work durable across devices

## User problem

An invoice and its payments must remain available at the workshop even when connectivity drops. The same records can be used on two devices. A retry after a lost response must preserve the original operation and avoid losing a later edit.

## Local commit and replication

Room stores invoices, ordered lines, independent ledger entries, recovery snapshots and pending operations. Issuance validates the invoice, increments a local sequence under an allocated installation prefix, records an initial deposit when present, and queues the change in the same transaction. The cloud reservation associates each replicated invoice number with one invoice. Exact decimal and minor-unit arithmetic keeps a fraction such as 0.001 LYD visible end to end.

When an authorized worker reconnects, it pulls ordered changes, then pushes pending operations with their existing keys. A Firestore transaction writes the canonical record, receipt and sequence. A second pull after successful pushes catches subsequent events. A retry can find the original receipt even if the first acknowledgement never reached the device.

## Conflict and recovery

The app retains unresolved edits for owner review. Independent payment records can be merged subject to ledger constraints. Reversals preserve the underlying entries. A changed restored database must reconcile with cloud history before sending old pending writes. A malformed contiguous inbound record can be quarantined with its checkpoint while unrelated changes continue. A gap in sequence stops the pass because later events may depend on the missing change.

The trade-off is additional state and operational care around checkpoints, receipts and backups. It avoids an app-wide last-write-wins strategy for financial records. New offline invoice numbers require prior installation registration.

**Evidence.** `SyncEngineTest` simulates loss of acknowledgement across restart, concurrent edits, payment conflicts, and inbound isolation. Numbering and rules tests cover unique reservations and old client boundaries. `BackupTest` covers restored history and incompatible generations. [Room save transaction](../../code-samples/SaveInvoice.kt) · [Synchronization loop](../../code-samples/SyncEngine.kt)
