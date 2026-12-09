# 🚀 Jio STB Universal Unlock & Learning Hub

[![Android TV](https://img.shields.io/badge/Android_TV-9%20%7C%2010%20%7C%2011-3DDC84?logo=android&logoColor=white)](#)
[![Models](https://img.shields.io/badge/Models-JMSB200Av2%20%7C%20JMSC200A%20%7C%20JMSD200A-blue)](#supported-stb-models)
[![Beginner Friendly](https://img.shields.io/badge/Guide-Step--by--Step%20Beginner%20Friendly-brightgreen)](#new-to-this-start-here)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> **Turn your locked Reliance Jio Set-Top Box into a clean, ad-free, high-performance Android TV — explained step by step so even a complete beginner can follow along safely.**

<p align="center">
  <img src="assets/tv_screenshot.png" alt="Projectivy Launcher on Jio STB" width="900">
</p>

<p align="center">
  <b>Clean Home Screen (Projectivy Launcher) • 500+ Free Live TV Channels • Dolby Atmos • Google Play Apps via Aurora Store</b>
</p>

---

## 🎯 Supported STB Models

Find the **Model Number** printed on the sticker underneath your Jio Set-Top Box, then open your model's folder:

| Model | SoC / Hardware | Android Version | Key Capabilities | Guide |
| :--- | :--- | :--- | :--- | :--- |
| **JMSB200Av2** | Amlogic Quad-Core (8 GB eMMC) | Android 11 | TR-069 ADB unlock, Projectivy Launcher, Aurora Store, Dolby Atmos, Debloat | 👉 [**Open JMSB200Av2 Guide**](models/JMSB200Av2/README.md) |
| **JMSC200A** | Amlogic Cortex-A55 (SDMC `4KOTTSTB`) | Android 11 (TeleOS) | TR-069 provisioning, Widevine L1 4K HDR preserved, Auto-debloater, Projectivy | 👉 [**Open JMSC200A Guide**](models/JMSC200A/README.md) |
| **JMSD200A** | Amlogic Cortex-A55 (32 GB eMMC, 21 GB free) | Android 11 (TeleOS) | 20-min watchdog fix, Stock TV Settings, Dolby MS12 Bitstream, Debian 13 Linux, 2x Speed | 👉 [**Open JMSD200A Guide**](models/JMSD200A/README.md) |

---

## 🎓 New to This? Start Here

Never used ADB or terminal commands before? **No problem.** Follow these 3 short lessons in order before touching your STB:

1. 📖 [**Lesson 1: The Basics (No Coding Needed)**](guides/01-beginner-basics.md)
   *Learn what ADB, TR-069, and debloating mean in plain English, plus how to find your STB model and IP address.*
2. 💻 [**Lesson 2: How to Run Commands & Scripts**](guides/02-how-to-run-scripts.md)
   *Step-by-step setup for Windows (1-click tool included), Linux/macOS, or an Android phone.*
3. 📺 [**Lesson 3: Watch 500+ Free Live TV Channels (No JioFiber Lock)**](guides/03-free-live-tv-iptv.md)
   *Set up FreeView-IPTV with TiviMate and public M3U playlists that work on any internet connection.*
4. 🛠️ [**Lesson 4: Troubleshooting & Safe Recovery**](guides/04-troubleshooting.md)
   *Stuck on an error, HOME button not working, or want to restore a removed app? Fix it here.*

---

## 📸 What Your TV Looks Like After Unlocking

<table align="center" width="100%">
  <tr>
    <td align="center" width="50%">
      <b>📺 Custom Apps & Sideloaded Tools</b><br><br>
      <img src="assets/installed_apps_screenshot.png" alt="Installed Apps Grid" width="100%">
    </td>
    <td align="center" width="50%">
      <b>🛒 Aurora Store (Google Play Apps Without GMS)</b><br><br>
      <img src="assets/aurora_store_screenshot.png" alt="Aurora Store on Jio STB" width="100%">
    </td>
  </tr>
</table>

---

## 📂 Repository Structure

```text
jio-stb-unlock-hub/
├── README.md                    # You are here (Model picker & learning hub)
├── guides/                      # Step-by-step beginner lessons & troubleshooting
│   ├── 01-beginner-basics.md
│   ├── 02-how-to-run-scripts.md
│   ├── 03-free-live-tv-iptv.md
│   └── 04-troubleshooting.md
├── models/                      # Everything categorized by STB model
│   ├── JMSB200Av2/              # Model JMSB200Av2 guide & screenshots
│   ├── JMSC200A/                # Model JMSC200A guide, scripts & package lists
│   └── JMSD200A/                # Model JMSD200A deep guide & all-in-one script
├── tools/
│   ├── windows/                 # 1-Click Windows unlocker (.bat & .ps1)
│   └── web/                     # Interactive Web Dashboard & Architecture viewer
├── scripts/                     # Shared automation & debloat scripts
├── playlists/                   # Curated FreeView-IPTV M3U channel lists
└── assets/                      # Screenshots & visual media
```

---

## ⚡ Quick Tools (For Windows & Web Users)

* **Windows 1-Click Unlocker:** Double-click [`tools/windows/Jio_STB_ADB_Unlocker.bat`](tools/windows/Jio_STB_ADB_Unlocker.bat) (powered by [`Jio_STB_ADB_Unlocker.ps1`](tools/windows/Jio_STB_ADB_Unlocker.ps1)) to automate GenieACS monitoring and ADB connection.
* **Interactive Web Dashboard:** Open [`tools/web/jio_stb_adb_unlocker.html`](tools/web/jio_stb_adb_unlocker.html) or [`tools/web/jio_stb_interactive_architecture.html`](tools/web/jio_stb_interactive_architecture.html) in your browser to explore controls and STB architecture visually.

---

## ⚠️ Safety & Disclaimer

* **Non-Destructive:** All guides in this hub use user-space `adb` commands (`pm uninstall --user 0`, `settings put`, `am start`) — **do not flash generic custom ROMs**, as that can hard-brick the device or permanently destroy Widevine L1 (4K Netflix/Prime) keys.
* **Educational Use:** This repository is for educational, interoperability, and hardware recovery research. All trademarks belong to their respective owners.
* **License:** [MIT License](LICENSE)


## 📱 Jio App Installer (Android)

A phone-first Android app is available in [`android-app/`](android-app/README.md). It can test an authorized ADB-over-Wi-Fi connection, select an APK from the phone, install it on the Jio Box, list third-party packages, and uninstall apps. A GitHub Actions workflow is included to build a debug APK artifact. See the app README for prerequisites and limitations.
