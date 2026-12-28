# Tembeza Chap Chap

**Your Ride. Your Shopping. Your Delivery. All in One.**

A multi-role Kenyan Android super-app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Firebase Authentication (Google Sign-In)**, **Cloud Firestore**, and **Firebase AI Logic**.

- **Application ID:** `com.aistudio.tembezachapchap.kewmpx`
- **Operations Phone:** `+254724017554`
- **Support Email:** `gimaniart@gmail.com`

## Features
- **Customer Super-App:** Boda Boda & Taxi Ride-Hailing, Multi-Restaurant Food Marketplace, Supermarket & AI Personal Shopper, OTP Parcel Delivery, B2B Courier Logistics, Unified Orders Hub, Activity/Support & AI Concierge, and M-Pesa Wallet Ledger.
- **Rider / Driver Console:** Onboarding KYC, online/offline dispatch toggle, job acceptance (rides, food, parcels), and M-Pesa B2C withdrawal requests.
- **Merchant Portal:** Store registration, catalog management, and order preparation workflow.
- **9-Tab Admin Control Center:** Overview (KPIs, one-tap Kenyan demo data seeder & immutable audit logs), Users, Riders & Taxi, Stores, Orders, Finance, Pricing & Promos, Support, and Config.

## Documentation
See [`TEMBEZA_CHAP_CHAP_MANUAL.md`](./TEMBEZA_CHAP_CHAP_MANUAL.md) for the full user guide, Admin Panel operations manual, demo data details, and Codemagic APK/AAB setup guide.

## Building APKs
This repository is pre-configured for both:
- **Codemagic.io:** [`codemagic.yaml`](./codemagic.yaml) (`android-debug-apk` and `android-release-apk-aab` workflows)
- **GitHub Actions:** [`.github/workflows/main.yml`](./.github/workflows/main.yml) (automatic debug APK build on push to `main`)

> **Important:** Keep your GitHub repository **Private** if `debug.keystore.base64` is committed, or remove it from git and supply its contents via the `DEBUG_KEYSTORE_BASE64` secret in GitHub Actions / Codemagic.
