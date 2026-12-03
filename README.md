# PulseMesh — Offline-first Emergency Mesh & SOS

**Aarambh 2.0 (IET Techsphere) — Problem Statement 03: Digital Survivor**
Exchange, relay and deliver critical emergency messages with **0 KB internet / no cellular signal**.

Team Neural Nexus (Hackathons), Deen Dayal Upadhyaya Gorakhpur University.
Team Leader: Surya Pratap Singh · Teammates: Ayush, Adarsh, Afeefa, Harsh Mani.

## What works today (verified)

- **2-phone test PASSED in Airplane Mode (2 Dec and 3 Dec 2026):** `Peers: 1` on both phones, chat and SOS exchanged both ways.
  - 2 Dec: Phone A `PM-DC9A08`, Phone B `PM-1FA7A7`
  - 3 Dec, new Glass UI: Surya `PM-12ED2E`, Ankush — chat and Medical / Fire / Custom SOS both ways
- **Real GPS on real phones (3 Dec 2026):** Surya SOS Loc `26.7455366, 83.653275`; Ankush SOS Loc `26.74591426, 83.65318537` (Gorakhpur). SOS status is honest — it says "NO GPS" when there is no fix.
- **Mesh:** Nearby Connections `P2P_CLUSTER`, TTL relay (SOS TTL=5, chat TTL=3), dedup by packet ID, no relay back to sender.
- **SOS:** Medical / Fire / Earthquake / Custom categories, per-category vibration + alarm tone, per-category evacuation guidance, in-APK mute, volume-button mute, 10-second SOS rate limit.
- **Alarm:** looping alarm tone + repeating vibration until muted (one-shot 2-second tone fixed in Phase 4).
- **Guest Login:** name, blood group, and the victim's emergency number, saved on-device only. No server, no OTP.
- **Offline GPS:** last-known fix first, single GPS update with 10 s timeout, cached-location fallback. GPS card on the Mesh screen shows the last fix.
- **Edge SMS:** a phone with signal relays an SOS by SMS to the *victim's* emergency number — that number travels inside the SOS packet (`MeshPacket.emergencyNumber`). The relay phone's own saved number is only a fallback. Edge SMS has an ON/OFF toggle (saved on-device, default ON) and a Send Test SMS button. **Not yet validly tested** — both test phones were in Airplane Mode, so no SMS could go.
- **Foreground service:** `MeshForegroundService` (START_STICKY, "PulseMesh mesh active" notification) keeps the mesh alive when the app is backgrounded or the screen locks. **Not yet tested on a real phone.** If the app is swiped away completely, the mesh still stops.
- **Chat:** group chat with bubbles, auto-scroll to the latest message, and Clear Chat that permanently filters cleared history (not just the on-screen list).
- **UI:** fully English, Glass UI, Mesh / Chat / SOS / Radar tabs, scrollable screens for smaller phones.
- **Store-and-forward:** last 5 stored SOS packets are re-sent when a new peer connects (no expiry yet — a stale SOS can re-alert a new peer).

## What is NOT built yet — do not claim it

AES-256-GCM, Ed25519 signing, and Room/SQLite store-and-forward are in the pitch deck but **not in the code yet**. Radar shows mesh nodes only — Nearby provides no direction or distance, so no bearing or distance is shown. Survival Tools (Morse Strobe, 3kHz Whistle, BT Share APK) are shown as not wired yet.

## How to test (2 phones)

1. Install the APK on 2 real Android phones (Nearby does not work emulator-to-emulator).
2. Airplane Mode ON, then Bluetooth, Wi-Fi and Location ON. Allow all permissions.
3. Expect `Peers: 1` within 5–10 seconds.
4. Send chat one way, SOS (any category) the other way.
5. Edge SMS test: turn Airplane Mode OFF on one phone only (the relay), enable Edge SMS on it, then send SOS from the offline phone — the SMS goes to the victim's emergency number from the victim's Guest Login, not the relay phone's number. Use Send Test SMS first to check the path.
6. Background test: press Home, lock the screen, wait 2 minutes, then send a chat from the other phone — the "PulseMesh mesh active" notification should be present and the message should arrive. Do not swipe the app away.

## Stack

Kotlin + Jetpack Compose, Android Studio, Nearby Connections 19.3.0, Gson 2.11.0, SharedPreferences + Gson for local store (no Room/KSP).

## Phases

- Phase 1 — Dependencies, permissions, models, LocalStore ✅
- Phase 2 — Offline P2P mesh engine ✅ (commit `9bc4005`)
- Phase 3 — Alert engine, in-APK mute, offline GPS, Edge SMS ✅ (commit `3563e7f`)
- Phase 4 — Custom professional Glass UI, foreground service, Edge SMS toggle, GPS card, English UI ✅ (commit `49be949`, 3 Dec 2026)
- Phase 5 — 3-phone multi-hop test + final APK (in progress)

Finale: 10 Dec 2026 · Registration: 3 Dec 2026 (done) · Shortlist: 5 Dec 2026
