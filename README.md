# PulseMesh — Offline-first Emergency Mesh & SOS

**Aarambh 2.0 (IET Techsphere) — Problem Statement 03: Digital Survivor**
Exchange, relay and deliver critical emergency messages with **0 KB internet / no cellular signal**.

Team Neural Nexus (Hackathons), Deen Dayal Upadhyaya Gorakhpur University.
Team Leader: Surya Pratap Singh · Teammates: Ayush, Adarsh, Afeefa, Harsh Mani.

## What works today (verified, 2 Dec 2026)

- **2-phone test PASSED in Airplane Mode:** `Peers: 1` on both phones, chat and SOS exchanged both ways.
  - Phone A `PM-DC9A08`, Phone B `PM-1FA7A7`
- **Mesh:** Nearby Connections `P2P_CLUSTER`, TTL relay (SOS TTL=5, chat TTL=3), dedup by packet ID, no relay back to sender.
- **SOS:** Medical / Fire / Earthquake / Custom categories exist in code, per-category vibration + alarm tone, in-APK mute. (Note: the current test UI shows only the Medical SOS button; Fire / Earthquake / Custom buttons are a Phase 4 UI item.)
- **Offline GPS:** last-known fix first, single GPS update with 10 s timeout, cached-location fallback.
- **Edge SMS:** a phone with signal relays an SOS by SMS to the *relay phone's* saved emergency number — only when it has cellular signal. The victim's emergency number is not in the SOS packet yet, so the SMS does not go to the victim's family (known gap, Phase 4/5 fix). Edge SMS is untested so far — both test phones were in Airplane Mode.
- **Store-and-forward:** last 5 stored SOS packets are re-sent when a new peer connects (no expiry yet — a stale SOS can re-alert a new peer).

## What is NOT built yet — do not claim it

AES-256-GCM, Ed25519 signing, Room/SQLite store-and-forward and a foreground service are in the pitch deck but **not in the code yet**.

## How to test (2 phones)

1. Install the APK on 2 real Android phones (Nearby does not work emulator-to-emulator).
2. Airplane Mode ON, then Bluetooth, Wi-Fi and Location ON. Allow all permissions.
3. Expect `Peers: 1` within 5–10 seconds.
4. Send Test Chat one way, Test SOS the other way.
5. Edge SMS test: turn Airplane Mode OFF on one phone only, save an emergency number on that phone, enable Edge SMS, then send SOS from the offline phone.

## Stack

Kotlin + Jetpack Compose, Android Studio, Nearby Connections 19.3.0, Gson 2.11.0, SharedPreferences + Gson for local store (no Room/KSP).

## Phases

- Phase 1 — Dependencies, permissions, models, LocalStore ✅
- Phase 2 — Offline P2P mesh engine ✅ (commit `9bc4005`)
- Phase 3 — Alert engine, in-APK mute, offline GPS, Edge SMS ✅ (commit `3563e7f`)
- Phase 4 — Custom professional UI (next)
- Phase 5 — 3-phone multi-hop test + final APK

Finale: 10 Dec 2026 · Registration: 3 Dec 2026 · Shortlist: 5 Dec 2026
