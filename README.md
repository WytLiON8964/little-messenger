# Little Messenger v1.4-dev

New: authenticated exact username/UUID directory, automatic public identity publication on login, multiple pinned contacts, QR display and camera scanning, conversation list with local message counts. Existing v1.3 trusted contact migrates on opening the list. QR contains public identity only. Compare fingerprints independently; key changes are blocked. Directory names are not cryptographic proof. QR is not server-bound: only scan contacts on the same server. Contact metadata is stored in private preferences, message history remains encrypted. Polling and retries run only in the selected chat; no background notifications. Directory publication is automatic and exposes public identity to authenticated exact-match searches. No forward secrecy or production audit.

Build with Gradle 8.9 / JDK 17 / SDK 35: `gradle assembleDebug`. Update the server before signing in. Two accounts must sign in to publish identities. Test search, QR, fingerprint comparison, multiple chats and offline delivery.

# Little Messenger 1.2-dev
Android account authentication prototype, not a production messenger. Manual encryption lab; no live relay yet.

## Android
Open project in Code On The Go. JDK 17, SDK 35, Gradle 8.9, AGP 8.7.3. Run `gradle assembleDebug`. APK expected at app/build/outputs/apk/debug/app-debug.apk. Enter the HTTPS origin of your own account server. Create an account, sign out, then sign in with the same username on the same installation. No password or recovery mechanism. Uninstalling or losing the key may permanently lose access. Tokens are held in memory and expire on the server after one hour; the preview UI does not automatically refresh or expire its display. Six themes retained.

## Server
From server/ on a trusted computer with Python 3.10+:
```
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
waitress-serve --listen=127.0.0.1:8080 server:app
```
Configure a reverse proxy with a valid HTTPS certificate forwarding to 127.0.0.1:8080. Never expose the plain HTTP backend. Use a dedicated test hostname and restrict access to trusted testers. SQLite stores account public keys, usernames, UUIDs, challenges and hashed session tokens. Back up the database securely. Before public deployment add rate limiting, monitoring, dependency locking, recovery/key rotation, privacy review and independent security testing. No hosting is provisioned. Android compilation and server runtime tests have not been performed in this environment.

## v1.2 encryption lab
This version adds a manual, one-contact encryption test using Google Tink Android 1.15.0, ECIES P-256/HKDF/AES-GCM hybrid encryption and Android Keystore ECDSA sender signatures. It is not Signal Protocol and does not provide forward secrecy, post-compromise security or replay detection. The public identity is exchanged manually, not fetched from the account server. Verify the complete fingerprint independently before saving a contact. A changed identity is rejected until the user explicitly removes the old pin. Private encryption keysets are managed by Tink AndroidKeysetManager with a Keystore master key; its platform fallback behavior must be reviewed before production. No message relay or plaintext database is added.

Two-device test (after building and setting up HTTPS account server): register distinct accounts, open Encryption lab, exchange public identities, compare fingerprints via a trusted channel, save each contact, encrypt a message and transfer only the copied ciphertext to the other device. Paste and decrypt. Repeat in reverse. Modify ciphertext or signature and verify rejection; try another recipient and verify rejection; try replacing a pinned identity and verify rejection. Restart and sign in to verify identity persistence. Replaying an unchanged valid envelope is currently possible. Do not use real sensitive messages. No Android build or device tests were possible here. Dependency resolution and API compatibility must be verified in Gradle. The v1.1 server remains unchanged.

## v1.3 relay prototype
Run the existing server behind a trusted HTTPS reverse proxy (same origin on both phones). Install requirements and run `gunicorn --bind 127.0.0.1:8000 server:app` from server/. Build Android with `gradle assembleDebug`. Register two accounts, exchange public identities in Encryption lab and independently compare fingerprints on both phones. Save each other's identity, then open Private chat on both. Send a test message; close recipient chat, send another, reopen recipient chat and verify delivery. Pending messages are retried when chat is open; accepted means server acceptance, not recipient delivery. Receiver acknowledges after encrypted local history is committed. No background push, only one saved contact, no forward secrecy, no production audit. Server sees sender/recipient IDs and timing; mailbox metadata persists. Invalid envelopes can block a queue; no production abuse controls. Do not use sensitive data. Server and Android runtime not tested in build environment. Python syntax checked only.

# v1.5 staging
Messaging is disabled. See V1.5-SECURITY.md for current limitations and integration plan; earlier instructions describe legacy versions.

## v1.5.2
See V1.5.2.md for the current staging status and tests.

## v1.5.3
See V1.5.3.md for partial protocol-store experiment and limitations. Messaging remains disabled.

## v1.5.4 staging
Adds explicit verified identity pinning and fail-closed trust lookup to the experimental adapter. Unknown identities are not trusted; changed pins are rejected. The pinning method is not wired to QR verification. The adapter still lacks saveIdentity and other required protocol operations, and getIdentity record construction must be validated against the pinned library. No ratchet or APK is claimed. Messaging remains disabled. CI now runs Android instrumentation on an emulator and publishes test reports. Run the workflow from the extracted little-messenger repository root.

## v1.5.5
See V1.5.5-CLOUD.md for cloud build instructions. Messaging remains disabled.
