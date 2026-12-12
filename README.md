# 📟 PROXY TERMINAL — Personal Finance, Task Reminder & Encrypted Vault

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Offline--First-FF6B00?style=for-the-badge)
![Security](https://img.shields.io/badge/Encryption-AES--256%20%7C%20SQLCipher-C6FF00?style=for-the-badge)
![UI Style](https://img.shields.io/badge/UI%20Theme-Retro--Tech%20%2F%20Cassette%20Futurism-1C1E24?style=for-the-badge)

**Proxy Terminal** is an all-in-one, 100% offline-first Android application designed for personal financial tracking, anti-forget activity scheduling, and zero-trust credential storage. Built with a distinct **Retro-Tech / Cassette Futurism** visual aesthetic inspired by *Zenless Zone Zero (ZZZ)*.

---

## ✨ Key Features

### 💰 Smart Personal Finance & Auto-Capture
* **Dual-Wallet Tracking:** Real-time net balance calculation separated cleanly between **Cash** and **E-Wallet / M-Banking**.
* **Notification Auto-Capture:** Utilizes Android `NotificationListenerService` locally on-device to detect incoming/outgoing digital wallet notifications, automatically updating balances so you only need to tag the category.
* **Debt & Receivable Ledger:** Track personal liabilities and receivables with due dates and one-tap `[LUNAS]` status archiving.
* **Analytics & Automated Reporting:** Lightweight monthly expense breakdown charts (`MPAndroidChart`), advanced search/filtering, and automatic monthly export to `.xlsx` / `.csv`.

### ⏱️ Anti-Forget Task & Activity Manager
* **Planned vs. Actual Timestamping:** Schedule tasks with exact dates and times; checking off a task captures the exact completion timestamp for post-completion comparison.
* **Local Alarm Reminders:** Uses `AlarmManager` / `WorkManager` for reliable pre-task alerts and debt due-date notifications.

### 🔐 Zero-Trust Encrypted Notes & Credential Vault
* **100% Offline Storage:** Eliminates third-party cloud trust issues—sensitive data never leaves your device.
* **Hardware-Backed Security:** Protected by Android Keystore, **AES-256** database encryption (`SQLCipher`), and dual-gate **Biometric Fingerprint / PIN** authentication.

---

## 🎨 UI/UX Showcase (Figma / Stitch Prototype)
> *Place exported UI mockups inside `docs/ui-mockups/` and link them below.*

| Lock & Dashboard | Finance & Analytics | Anti-Forget Tasks | Encrypted Vault |
| :---: | :---: | :---: | :---: |
| ![Dashboard](docs/ui-mockups/dashboard.png) | ![Finance](docs/ui-mockups/finance.png) | ![Tasks](docs/ui-mockups/tasks.png) | ![Vault](docs/ui-mockups/vault.png) |

---

## 🛠️ Tech Stack & Security Architecture
* **Language & UI:** Kotlin / Java, XML (Custom Retro-Tech Components)
* **Local Database:** Room Persistence Library + SQLCipher (AES-256)
* **Security:** Android Keystore System, `EncryptedSharedPreferences`, `BiometricPrompt`
* **Background & System APIs:** `NotificationListenerService`, `AlarmManager`, `WorkManager`
* **Data Visualization & Export:** `MPAndroidChart`, Apache POI / OpenCSV

---

## 🗺️ Development Roadmap
- [x] **Phase 1:** Feature Brainstorming & Visual Direction (`Proxy Terminal` Theme)
- [x] **Phase 2:** UI/UX Prototyping (Stitch AI & Figma) & Repository Initialization
- [ ] **Phase 3:** Technical Architecture, Database Schema & Security Hardening Design
- [ ] **Phase 4:** Modular Android Studio Implementation
- [ ] **Phase 5:** Daily Usage Testing, Security Audit & Portfolio Documentation