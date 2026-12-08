# Testing and delivering a private Android app

## Test boundaries

| Layer | Representative check |
|---|---|
| Kotlin/JUnit | Exact decimal amounts, rejection of ambiguous model operations, bounded retry policy and zoom geometry |
| Robolectric and Room | Issuance and deposit atomicity, migration and recovery, simulated multi-device changes and payment conflicts |
| Android instrumentation | A5 PDF pages, Arabic output and QR decoding from rendered documents |
| Firestore emulator | Authorization, write invariants, numbering reservations and the separation of inactive data |
| Owner acceptance | In-app installation on both production devices, live voice usability, and HP printer reconnection and consecutive jobs |

The automated voice suite uses test provider responses. Physical printer transfer, provider behavior, device installation and accessibility interaction have distinct verification paths. Historical audit records explicitly separate passed, blocked and unperformed checks.

## Build and release

Gradle builds production and sandbox flavors. Package identities, cloud projects, signing, credentials and data are separated. GitHub Actions tests both variants, lints and builds their APKs, checks native encoder streams against source references, and verifies alignment. Test builds use Firebase App Distribution for authorized testers.

The release tool follows a tested source revision to an unsigned artifact. The owner signs locally, confirms a private GitHub release, then verifies a download through an authenticated Cloudflare Worker. The client verifies identity, version, signer and digest. A separate approval announces the verified update in Remote Config. The release journal enables interrupted preparation or publication to resume without replacing already published assets.

**Outcome.** The owner confirmed 1.0.0 was installed successfully from the in-app updater on both production devices. The dedicated test flavor let corrections be accepted separately from commercial data. [CI excerpt](../../code-samples/AndroidChecks.yml.txt) · [Evidence index](../EVIDENCE.md)
