# Tembeza Chap Chap — Operations, User & Codemagic APK Manual

**Tagline:** *Your Ride. Your Shopping. Your Delivery. All in One.*  
**Package / Application ID:** `com.aistudio.tembezachapchap.kewmpx`  
**Default Operations Phone:** `+254724017554`  
**Default Support / Demo Email:** `gimaniart@gmail.com`  
**Verified Admin Google Accounts:** `agootooz@gmail.com`, `gimaniart@gmail.com`

---

## 1. How the App Works (General Overview)

Tembeza Chap Chap is a multi-role Kenyan super-app built with **Kotlin + Jetpack Compose + Material 3**, backed by **Firebase Authentication (Google Sign-In)**, **Cloud Firestore** (database ID `ai-studio-android-tembezac-1901b454-77fa-4aac-93c4-9db425287196`), and **Firebase AI Logic** (Gemini concierge & shopping list parser).

### User Roles
1. **Customer** (default for every signed-in account):
   - **Home**: Quick-access tiles for Rides, Food, Grocery & Personal Shopper, Parcel Delivery, and B2B Courier, plus active promos, nearby merchants, and AI Concierge.
   - **Ride-Hailing**: Request **Boda Boda** (motorcycle) or **Taxi / Car** rides with live KES fare estimation from dynamic pricing rules, scheduled pickup option, and cancellation.
   - **Multi-Restaurant Food**: Browse approved restaurants and meals, add items from multiple kitchens into one cart, and automatically split checkout into separate tracked restaurant orders with delivery OTP codes.
   - **Grocery & Personal Shopper**: Shop supermarket catalogs (Naivas, Quickmart, Organic Grocer) with promo code discounts, or type free-form shopping notes and let the AI assistant parse them into structured items and a budget cap.
   - **Parcel Delivery**: Send documents, electronics, groceries, or fragile packages across Nairobi with urgency tiers, weight calculation, and recipient OTP verification.
   - **B2B Courier Logistics**: Multi-stop business dispatch with tracking numbers (`TCC-XXXXXX`) and billing mode selection.
   - **Orders Hub**: Unified tracker for rides, food orders, grocery orders, personal shopper budget approvals, parcels, and courier shipments.
   - **Activity & Support**: Real-time notifications, in-app support ticket submission, and the AI Concierge sheet.
   - **Wallet & Payments**: KES wallet balance, payment ledger, M-Pesa phone defaults (`+254724017554`), and active promo codes. (Note: M-Pesa Daraja STK Push remains marked `initiated_awaiting_callback` until verified by a backend webhook.)
   - **Profile & Role Switcher**: Edit name, phone, city, preferred language (English/Swahili), switch active role, request account deletion (Kenya DPA 2019), or open Rider Console, Merchant Portal, or Admin Panel.
2. **Rider / Driver Console**:
   - Submit onboarding KYC (National ID, licence, insurance, vehicle plate/model, next of kin, M-Pesa number).
   - Toggle **Online / Offline** availability.
   - Accept and progress ride requests, ready food deliveries, and parcel jobs.
   - Request M-Pesa B2C earnings withdrawals for admin finance approval.
3. **Merchant Portal**:
   - Register a restaurant, supermarket, or grocery store.
   - Add catalog products/meals with stock and KES pricing.
   - Accept and update incoming customer orders (prep time & status).
4. **Admin Control Center**:
   - Unlocked **only** when signed in with a verified Google account matching `agootooz@gmail.com` or `gimaniart@gmail.com` (`email_verified == true`).
   - Enforced both in the app UI and strictly on the server via `firestore.rules`.

---

## 2. Demo Data Included (One-Tap Firestore Seeder)

Sign in with `gimaniart@gmail.com` or `agootooz@gmail.com`, open **Profile → Admin Control Center → Overview**, and tap **Seed Full Demo Data into Firestore**.

All demo records are written directly into Cloud Firestore using `+254724017554` and `gimaniart@gmail.com`:

- **4 Dynamic Pricing Rules:** `boda_ride`, `car_ride`, `parcel_boda`, `courier_logistics`.
- **5 Boda Boda Motorcycle Riders** (4 approved, 1 pending KYC review so you can test approving/suspending).
- **3 Taxi Drivers** (sedan/hatchback fleet across Nairobi zones).
- **4 Restaurants (16 meals):** Nyama Mama Express, Kilimanjaro Jamia Kitchen, Mama Oliech Kitchen, Java House Express.
- **3 Supermarkets & Groceries (16 items):** Naivas Fresh Market, Quickmart Kilimani, Kileleshwa Organic Grocer.
- **2 Sample Ride Requests:** 1 Boda Boda ride + 1 Taxi ride.
- **1 Sample Food Order:** Linked to Nyama Mama Express with OTP.
- **3 Sample Parcel Deliveries:** Documents, electronics/fragile, and express parcel using `+254724017554`.
- **1 B2B Courier Shipment:** `TCC-202601`.
- **1 Sample Support Ticket:** Contact `gimaniart@gmail.com` / `+254724017554`.
- **3 Promotion Codes:** `KARIBU200`, `BODA50`, `NAIVAS150`.
- **Audit Log Entry:** `seed_full_demo_data` recorded automatically in `audit_logs`.

Re-tapping the seed button safely updates the same deterministic `demo_*` document IDs without creating duplicates.

---

## 3. Admin Panel Operations Manual (All 9 Tabs)

Open **Profile tab → Admin Control Center** to manage the entire platform:

1. **Overview**:
   - View live KPIs: Total Users, Riders, Stores, Orders, Boda count, Taxi count, Open Tickets, and Pending Payouts.
   - Run **Seed Full Demo Data into Firestore**.
   - Review the **Recent Immutable Audit Logs** (every admin action is logged with actor email, target path, and summary).
2. **Users**:
   - View all registered customer/partner accounts.
   - **Activate / Suspend** accounts.
   - Grant **`+Rider`** or **`+Merchant`** roles directly to any user.
3. **Riders & Taxi**:
   - Split clearly into **Boda Boda Motorcycle Riders** and **Taxi & Van Drivers**.
   - **Approve / Suspend** KYC applications.
   - **Call** the rider directly via the device dialer (`+254724017554` for demo riders).
   - Toggle **Online / Offline** dispatch availability with the switch.
4. **Stores**:
   - Manage all restaurants, supermarkets, and organic grocers.
   - **Approve / Suspend** merchants and toggle **Open / Closed** status live.
5. **Orders**:
   - Unified live dispatch console for:
     - **Rides:** Match → Start → Complete / Cancel.
     - **Food Orders:** Preparing → Assign → Delivered / Cancel.
     - **Parcel Deliveries:** Approve → Assign → Picked Up → Delivered.
     - **Courier Shipments:** Assign → In Transit → Delivered / Cancel.
6. **Finance**:
   - **Payments & M-Pesa Ledger:** Mark records **Verified** (only after confirming real M-Pesa receipt/callback) or **Refund**.
   - **Rider Withdrawal Requests:** **Approve**, **Disburse**, or **Reject** B2C payout requests.
7. **Pricing & Promos**:
   - Edit **Base KES**, **Per Km KES**, **Minimum KES**, **Peak Multiplier**, and **Platform Commission %** per service (`boda_ride`, `car_ride`, `parcel_boda`, `courier_logistics`).
   - Publish new promo codes and toggle existing promo codes active/inactive with the switch.
8. **Support**:
   - Review customer/rider support tickets and mark **In Review**, **Resolve**, or **Escalate**.
9. **Config**:
   - Shows active operations phone (`+254724017554`), support email (`gimaniart@gmail.com`), and verified admin accounts.
   - Tracks external provider onboarding readiness (M-Pesa Daraja, Google Maps, SMS/Africa's Talking, FCM, App Check).

### Security & Google Sign-In Rules
- Never share signing keys, passwords, or `.env` secrets in git or chat.
- Authentication uses **Google Sign-In via Android Credential Manager** only (no anonymous login, no insecure password storage in Firestore).
- All Firestore admin writes require `email_verified == true` for `agootooz@gmail.com` or `gimaniart@gmail.com`.

---

## 4. Files Required to Build APK on Codemagic.io

To build an installable APK on [codemagic.io](https://codemagic.io/), push your full exported project (ZIP from AI Studio → GitHub repository) containing these files at the **repository root**:

| Path | Required | Purpose |
| :--- | :---: | :--- |
| `codemagic.yaml` | Yes | Defines `android-debug-apk` and `android-release-apk-aab` workflows |
| `gradlew` | Yes | Gradle wrapper launcher script |
| `gradle/` (`wrapper/` + `libs.versions.toml`) | Yes | Gradle wrapper JAR, properties & dependency version catalog |
| `build.gradle.kts` | Yes | Root Gradle configuration |
| `settings.gradle.kts` | Yes | Project name & module includes |
| `gradle.properties` | Yes | JVM & AndroidX build flags |
| `.env.example` | Yes | Safe placeholder template copied to `.env` during CI build |
| `app/build.gradle.kts` | Yes | App module config, dependencies & signing config |
| `app/proguard-rules.pro` | Yes | ProGuard rules for release builds |
| `app/google-services.json` | Yes | Firebase config for `com.aistudio.tembezachapchap.kewmpx` |
| `app/src/` | Yes | All Kotlin code, Compose UI, manifest, fonts, icons & resources |
| `debug.keystore.base64` *(or `DEBUG_KEYSTORE_BASE64` env var)* | Recommended | Preserves the registered SHA-1 so Google Sign-In works in the built APK |

> **Do NOT commit** private release upload keystores (`.jks`), `.env` with real API keys, or `local.properties`.

### Step-by-Step Codemagic Build Instructions
1. Export this project from AI Studio (Settings → Export ZIP or Push to GitHub).
2. In GitHub, confirm `codemagic.yaml`, `gradlew`, `gradle/`, `app/google-services.json`, and `app/src/` are at the repository root.
3. Log in to [codemagic.io](https://codemagic.io/), click **Add application**, and connect your GitHub repository.
4. Select **codemagic.yaml** configuration.
5. **For a Debug APK (`android-debug-apk`):**
   - Optional (recommended for working Google Sign-In): Add environment variable `DEBUG_KEYSTORE_BASE64` containing the contents of `debug.keystore.base64` (or keep `debug.keystore.base64` in your private repo).
   - Start build → download `app/build/outputs/apk/debug/app-debug.apk`.
6. **For a Release APK & AAB (`android-release-apk-aab`):**
   - In Codemagic → **Environment variables**, add secret values:
     - `KEYSTORE_BASE64` (base64 of your upload keystore whose key alias is `upload`)
     - `STORE_PASSWORD`
     - `KEY_PASSWORD`
   - Start build → download `.apk` and `.aab` artifacts.
7. **Firebase SHA-1 Check (Critical for Google Sign-In):**
   - The Codemagic build log prints `=== APK Signing Certificate Fingerprints ===` with `SHA1:` and `SHA256:`.
   - If the printed SHA-1 differs from the one already registered in Firebase Console (`57:C9:D0:C2:FF:ED:CF:4B:6A:10:8A:8C:87:CD:CC:3F:8A:B5:85:3A`), add the printed SHA-1 and SHA-256 under **Firebase Console → Project Settings → Your Android App (`com.aistudio.tembezachapchap.kewmpx`) → Add fingerprint**, then download the updated `app/google-services.json` and commit it.
   - If Google Sign-In fails on device, the app's sign-in error banner displays the installed APK's exact **SHA-1 / SHA-256** with one-tap **Copy** buttons.
