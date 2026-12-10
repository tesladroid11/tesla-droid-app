# TeslaDroid

<p align="center">
  <img src="docs/assets/logo_minimal_titanium.png" alt="TeslaDroid Logo" width="100" height="100">
  <br>
  <b>Mirror Android apps to your Tesla infotainment center screen with low latency & bi-directional multi-touch.</b>
</p>

<p align="center">
  <a href="https://github.com/tesladroid11/tesla-droid-app/releases/latest"><img src="https://img.shields.io/github/v/release/tesladroid11/tesla-droid-app?color=00f0ff&label=release&logo=github" alt="Latest Release"></a>
  <a href="https://github.com/tesladroid11/tesla-droid-app/releases"><img src="https://img.shields.io/github/downloads/tesladroid11/tesla-droid-app/total.svg?color=22c55e&logo=android&label=downloads" alt="Downloads"></a>
  <a href="https://www.patreon.com/cw/TeslaDroidApp"><img src="https://img.shields.io/badge/Sponsor-Patreon-ff424d.svg?logo=patreon" alt="Sponsor on Patreon"></a>
  <a href="https://android.com"><img src="https://img.shields.io/badge/Platform-Android%2010%2B-green.svg" alt="Platform"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache%202.0-blue.svg" alt="License"></a>
  <a href="https://github.com/tesladroid11/tesla-droid-app/stargazers"><img src="https://img.shields.io/github/stars/tesladroid11/tesla-droid-app?style=social" alt="Stars"></a>
</p>

<p align="center">
  <a href="https://tesla-droid.app"><b>🌐 Official Website</b></a> •
  <a href="https://github.com/tesladroid11/tesla-droid-app/releases/download/v2.0.0/TeslaDroid-v2.0.0.apk"><b>📥 Direct APK Download</b></a> •
  <a href="https://www.patreon.com/cw/TeslaDroidApp"><b>❤️ Support on Patreon</b></a> •
  <a href="#-quick-start-guide"><b>🚀 Quick Start</b></a> •
  <a href="#-support--donations"><b>💰 Crypto Wallets</b></a>
</p>

---

> [!TIP]
> **TeslaDroid is 100% Free & Open-Source with Zero Monetization.**  
> No subscriptions, no ads, no telemetry. If TeslaDroid elevates your drive, please consider **[★ Starring the Repository](https://github.com/tesladroid11/tesla-droid-app/stargazers)** and **[Supporting on Patreon](https://www.patreon.com/cw/TeslaDroidApp)** to help fund test hardware and reverse-engineering against new Tesla firmware releases!

---

**TeslaDroid** is an advanced, standalone Android vehicle integration and display streaming solution engineered specifically for Tesla infotainment screens. Utilizing Tesla's built-in Chromium browser, TeslaDroid delivers a high-definition, ultra-low-latency feed of Android apps with full bi-directional multi-touch support, uncompressed audio streaming, intelligent network automations, advanced cyber-navigation protection, and multimodal voice assistance.

---

## 🚗 Supported Vehicles

| Model | Compatibility | Notes |
| :--- | :--- | :--- |
| **Tesla Model 3** | ✅ Fully Supported | All years (Intel Atom & AMD Ryzen) |
| **Tesla Model Y** | ✅ Fully Supported | All years (Intel Atom & AMD Ryzen) |
| **Tesla Model S** | ✅ Fully Supported | MCU2 (2018+) & MCU3 (Plaid) |
| **Tesla Model X** | ✅ Fully Supported | MCU2 (2018+) & MCU3 (Plaid) |
| **Tesla Cybertruck** | ✅ Fully Supported | Fullscreen touch & audio |

---

## ⚡ Key Features

### 🚀 Autonomous ADB Engine (No Shizuku Required!)
- **Embedded ADB TLS Client**: Native implementation (`io.github.muntashirakon.adb`) running directly inside TeslaDroid.
- **mDNS Auto-Pairing**: Automatically detects Android's Wireless Debugging pairing dialog.
- **Notification Shade PIN Input**: Enter the 6-digit pairing code directly from your notification bar without switching apps.
- **Self-Elevated Shell Daemon**: Spawns a background `teslamirror_svc` daemon with `shell` privileges (UID 2000) for touch injection and virtual display creation.

### 🎮 Ultra Low-Latency Display Engine
- **Hardware-Accelerated Encoding**: Native `MediaCodec` pipeline leveraging H.264 and HEVC (H.265) hardware encoders.
- **Bi-Directional Touch Input**: Direct touch and multi-touch gesture injection.
- **Adaptive Bitrate & Frame Rate**: Dynamic video stream configurations from 4 Mbps up to 20 Mbps, supporting 20, 30, 40, and 60 FPS refresh rates.
- **Display Density Tuning**: Custom virtual display DPI scaling (160 to 400 DPI) for optimal app layout and interface sharpness on Tesla's center touchscreen.

### 🚘 Intelligent Driving Automations
- **Dual Connection Triggers**:
  - **Bluetooth Trigger**: Automatically launches the stream upon connecting to your Tesla's Bluetooth and gracefully shuts down after 30 seconds of disconnection.
  - **Wi-Fi Trigger**: Automatically activates when connecting to a designated Wi-Fi network (such as a secondary hotspot or in-vehicle router).
- **Automated Mobile Hotspot**: Automatically activates your phone's Wi-Fi hotspot upon session launch and turns it off when streaming terminates.
- **OLED Battery & Thermal Saver**: Independent screen dimming overlay allows the phone's physical display to stay dark while streaming continuously to the vehicle.

### 🔊 Studio Audio & Sound Synthesizer
- **Dual Audio Architecture**:
  - **Direct Tesla Bluetooth**: Zero-delay high-fidelity sound directly routed through the car's Bluetooth audio channel.
  - **Web Audio (PCM / Opus)**: Stream uncompressed 16-bit PCM audio or bandwidth-efficient Opus audio directly inside the Tesla browser session.
- **Engine Sound Synthesizer**: Speed-synchronized simulated vehicle acoustic effects (Synth, V8, Spaceship).

### 🛰️ GPS Shield (Anti-Jamming & Spoofing Protection)
- **Advanced Navigation Cybersecurity**: Safeguards navigation applications (Waze, Google Maps) against satellite signal anomalies, electronic jamming, and GPS spoofing attacks.
- **Dynamic Fused Fallback**: Continuously monitors satellite signal integrity. When anomalies, spoofed coordinate jumps, or RF interference are detected, the system immediately transitions navigation apps to fused cellular network and Wi-Fi positioning.

### 🤖 Multimodal AI In-Cabin Assistant
- Direct integration with Google Gemini live multimodal voice assistants.
- Hands-free wake word activation ("Hey Tesla") with animated edge glow visual effects.
- Built-in localized voice prompt packs (Ukrainian, English, German, French, Spanish).

---

## 🏗️ Architecture Overview

```mermaid
graph LR
    subgraph Android Device
        TD[TeslaDroid App] --> ComposeUI[Material 3 Dashboard]
        TD --> EmbeddedADB[Embedded Wireless ADB Engine]
        EmbeddedADB --> AppProcessDaemon[Privileged svc Daemon UID 2000]
        TD --> MediaCodec[MediaCodec Hardware Pipeline]
        TD --> CIOServer[Local CIO Web Server :8443]
        TD --> HotspotMgr[Hotspot & Trigger Manager]
    end

    subgraph Tesla Infotainment
        Browser[Tesla Chromium Browser] --> Canvas[Low-Latency HTML5 Canvas / WebSockets]
        Browser --> WebAudio[Web Audio / Media API]
    end

    CIOServer -- HTTPS / WSS Stream --> Browser
    Browser -- Touch Events --> CIOServer --> AppProcessDaemon
```

---

## 🚀 Quick Start Guide

### Prerequisites
1. An Android phone running **Android 11 (API 30)** or newer (recommended for Wireless Debugging).
2. Tesla vehicle running firmware with Chromium-based browser support.

### Setup Instructions

1. **Autonomous 1-Click ADB Pairing (One-time setup)**:
   - In TeslaDroid, open **Readiness Checklist** and tap **Pair**.
   - TeslaDroid will automatically open **Developer Options → Wireless Debugging**.
   - Tap **Pair device with pairing code**.
   - Pull down your Android notification shade, type the **6-digit pairing PIN** into TeslaDroid's notification, and hit Enter.
   - *Done! Shizuku is completely optional and no longer required.*

2. **Network Connection**:
   - Turn on your phone's Wi-Fi hotspot (WPA2 personal recommended).
   - In your Tesla, connect the vehicle Wi-Fi to your phone's hotspot and check **Remain connected in Drive**.

3. **Open the Vehicle Browser**:
   - Launch the browser on your Tesla center screen.
   - Enter the short URL displayed on TeslaDroid (`car.tesla-droid.app/xxxxxx`).
   - Bookmark the page in your car's browser for instant future access.

4. **Enjoy Seamless Mirroring**:
   - Touch input, audio, and navigation mirror directly with full responsiveness.

---

## 🛠️ Building from Source

TeslaDroid is built using modern Android Gradle build tools.

```bash
# Clone the repository
git clone https://github.com/tesladroid11/tesla-droid-app.git
cd tesla-droid-app

# Build, align & sign debug APK
.\build_tesladroid.ps1 assembleDebug      # Windows (PowerShell)
./build_tesladroid.sh assembleDebug       # macOS / Linux (needs JDK 17+ and the Android SDK)
```

The resulting signed APK will be located at:
`app/build/outputs/apk/debug/TeslaDroid_aligned_signed.apk`

Install it on a phone connected over USB or wireless debugging:

```bash
adb install -r app/build/outputs/apk/debug/TeslaDroid_aligned_signed.apk
```
