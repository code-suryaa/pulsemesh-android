# PulseMesh — Offline Emergency Mesh & SOS

**When the network goes silent, the mesh speaks.**

PulseMesh is an offline-first Android app that lets people exchange and relay emergency messages with **no internet and no cellular signal** — built for **Aarambh 2.0 (IET Techsphere), Problem Statement 03: Digital Survivor**.

**Repository:** [github.com/code-suryaa/pulsemesh-android](https://github.com/code-suryaa/pulsemesh-android)

---

## How a message travels

```
  Phone A (victim)                Phone B (relay)                Phone C (relay)
  ┌─────────────┐    Bluetooth    ┌─────────────┐    Bluetooth    ┌─────────────┐
  │  SOS + GPS  │ ──────────────▶ │  forwards   │ ──────────────▶ │  forwards   │
  │  TTL 5      │   Wi-Fi Direct  │  TTL 4      │   Wi-Fi Direct  │  TTL 3      │
  └─────────────┘                 └──────┬──────┘                 └─────────────┘
                                         │
                              B has cellular signal
                                         │
                                         ▼
                              ┌─────────────────────┐
                              │  Edge SMS to A's    │
                              │  family number      │
                              └─────────────────────┘
```

No tower. No server. No internet. Just phones, talking to phones — and one of them reaching the family.

## The Problem

In disasters — earthquakes, floods, fires — mobile networks are often the first thing to fail. Calls don't connect, messages don't send, and people are left isolated exactly when they need help most. PulseMesh keeps emergency communication alive by turning nearby phones into a mesh network that works entirely offline.

## How It Works

1. **Connect** — Phones discover each other over Bluetooth + Wi-Fi Direct using Google Nearby Connections (`P2P_CLUSTER`). No internet, no SIM, no server.
2. **Send** — A user sends a chat message or holds the SOS button for 1.5 seconds. Every message becomes a packet with a unique ID, a time-to-live (TTL) and the sender's GPS location.
3. **Relay** — Every phone that receives a packet forwards it to its own peers. TTL decreases at each hop, duplicates are dropped by packet ID, and packets never go back to their sender — so messages hop across the mesh until they reach everyone in range.
4. **Edge SMS** — If any phone in the mesh has cellular signal, it relays the SOS by SMS to the victim's emergency number. That number travels inside the SOS packet itself, so the SMS always reaches the victim's family — never the relay phone's contacts. Relays coordinate with each other so the family gets one SMS instead of one from every phone, and the victim's own phone sends it directly when it has signal.
5. **Stay alive** — A foreground service keeps the mesh running when the app is in the background or the screen is locked, so help keeps flowing while the phone stays in a pocket.

## What Makes PulseMesh Different

- **Edge SMS, not just mesh chat.** Most offline-mesh ideas stop at phone-to-phone messages. PulseMesh closes the loop — when any phone in the mesh finds signal, the victim's family gets an SMS. The mechanism is built in, not a future plan.
- **It works today, on real phones.** No mockups, no concept slides. The app runs in Airplane Mode, with real GPS, real SOS and real chat.
- **Honest scope.** No encryption, no database, no features that don't exist yet. Everything listed below is in the app.

## Features

- **Offline mesh networking** — Nearby Connections P2P cluster, multi-hop relay with TTL and dedup
- **SOS with categories** — Medical, Fire, Earthquake, Custom, plus a distinct alarm tone and vibration
- **Hold-to-SOS** — 1.5 s hold prevents accidental triggers; 10 s rate limit prevents spam
- **I'm Safe** — one tap tells everyone in the mesh you're OK, shown as a green SAFE message
- **Offline first-aid steps** — per-category guidance (Medical, Fire, Earthquake, Custom) in the SOS tab, available with no internet
- **Edge SMS bridge** — automatic SMS relay to the victim's family number when any mesh phone has signal, with duplicate protection
- **Offline GPS** — SOS messages carry real GPS coordinates, with cached-location fallback and honest no-fix status
- **Mesh chat** — group messaging with delivery status and hop count on every message
- **Mesh radar** — live view of the nodes in your mesh
- **Alarm & mute** — looping alarm tone and vibration until muted, in-app mute and volume-button mute
- **System notifications** — chat and SOS alerts even when the app is in the background or the screen is locked
- **Guest login** — name, blood group and emergency number, stored only on the device. No account, no OTP, no server
- **Clear Chat** — permanently clears history on the device
- **Liquid-glass UI** — modern glassmorphism design with swipe navigation between Mesh, Chat, SOS and Radar

## How to Use

### Setup (2 minutes)

1. Install the APK on each Android phone.
2. Turn on Bluetooth, Wi-Fi and Location, and allow all permissions.
3. Open the app, enter a name, blood group and a family emergency number, then tap **Initialize Offline Cluster**.

### In an emergency

1. Open the **SOS** tab, pick a category (Medical / Fire / Earthquake / Custom).
2. **Hold the SOS button for 1.5 seconds.** The SOS goes out across the mesh with your live GPS location.
3. If any phone in the mesh has signal, your family gets an SMS automatically.
4. Need first-aid guidance? The SOS tab shows offline steps for your category.

### Everyday use

- **Mesh tab** — see live nodes, GPS status and Edge SMS controls.
- **Chat tab** — message everyone in the mesh, offline. Tap **I'm Safe** to tell everyone you're OK.
- **Radar tab** — see the nodes around you.

> Tip: for the mesh to form, keep Bluetooth, Wi-Fi and Location on. Airplane Mode works too — just keep Bluetooth and Wi-Fi on inside it.

## Tech Stack

- **Language:** Kotlin, Jetpack Compose
- **Mesh:** Google Nearby Connections 19.3.0 (`P2P_CLUSTER`)
- **Storage:** SharedPreferences + Gson (lightweight, no database setup)
- **Location:** Android GPS with cached fallback
- **Background:** Foreground service (`START_STICKY`)

## Project Structure

```
app/src/main/java/com/example/pulsemesh_android/
├── ui/        # Frontend — screens, glass design, navigation
├── mesh/      # Backend — Nearby mesh engine, packet relay, Edge SMS logic
├── model/     # Data — MeshPacket (the message format), user profile
├── data/      # Storage — on-device save/load
├── hardware/  # Device features — alarm, vibration, GPS, SMS, notifications
└── service/   # Background — foreground service that keeps the mesh alive
```

## Team — Neural Nexus

Deen Dayal Upadhyaya Gorakhpur University

- **Adarsh Singh** — Team Leader
- **Surya Pratap Singh** — Android App Developer (built the PulseMesh app)
- **Ayush Tripathi** — Android App Developer
- **Afeefa Zareen Khan** — UI/UX & Presentation
- **Harsh Mani** — Frontend Support

*Built for Aarambh 2.0 · IET Techsphere · Problem Statement 03: Digital Survivor*
