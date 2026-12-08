# Public sharing review

The project is a new Git repository containing only the curated showcase. The private application remains a separate project.

| Area | Reviewed decision |
|---|---|
| Code | First-party excerpts were compared with the relevant implementation units. Package declarations, production configuration, deployable Firebase rules, and complete deployment jobs were excluded. The only runnable sample is isolated JVM math. |
| Media | Compose screenshots were rendered with Robolectric native graphics and fictional Room records in a disposable, offline build. Workshop branding and generated payment record IDs were removed from the screenshots. The separate rendered PDF crop shows a fictional item and totals. Published PNG metadata was stripped. |
| Credentials and identifiers | Reviewed text, code, and the staged file list for credentials, production identifiers and deployment details. No APKs, account files, native driver code, font files, or private build artifacts are included. |
| Provenance | The project begins with its own commit. Evidence uses implementation filenames and test names without copying private Git history, audit logs, or private repository links. |
| Rights and approval | No open-source grant is applied to the private app or these excerpts. Images contain no original workshop logo, embedded font file, or customer data. The owner authorized this public showcase. |

[Attribution and usage](../NOTICE.md) · [Evidence index](EVIDENCE.md)

## Screenshot provenance

The screenshot harness opened Fatora’s Android activity using Robolectric 4.15.1 and its native Android 14 graphics backend. A disposable copy supplied offline Room fixtures and deterministic entry routes; the application’s Compose views, Arabic RTL direction, colors, typography and responsive layouts rendered the screens. The microphone control is visible in the editors. The images show the idle microphone control. They do not show recording or live Gemini output. The PDF viewer did not complete generation in this JVM run; the separate Android test PDF detail is included as output evidence.
