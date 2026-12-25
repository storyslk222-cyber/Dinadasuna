# Privacy Policy — දිනදසුන (Dinadasuna V1.0)

**Effective Date:** December 24, 2026  
**Application:** දිනදසුන — Dinadasuna (`lk.dinadasuna.calendar`)

## 1. Local-First Privacy Architecture
Dinadasuna is engineered to operate **100% offline** for all core features. Personal events, birthdays, anniversaries, appointments, tasks, notes, and app preferences are stored exclusively on your Android device using **Room Database** and **Jetpack DataStore**.

## 2. Data We Do Not Collect
- No user accounts or sign-in are required.
- No personal calendar entries, notes, or photographs are uploaded to external servers.
- No analytics SDKs, behavioral tracking, or advertising networks are included in V1.0.
- No location tracking, contact list scraping, or calendar syncing without explicit future user consent.

## 3. Permissions Used
Dinadasuna requests only minimal permissions strictly required for user-selected features:
- `POST_NOTIFICATIONS` (Android 13+): Requested only when you opt in to receive event, birthday, anniversary, Poya, or Sri Lankan holiday reminders.
- `RECEIVE_BOOT_COMPLETED`: Used solely to restore your locally scheduled reminders after your phone restarts.

## 4. Local Backup & Restore
When you choose **Export Local Backup** or **Restore from Backup**, Dinadasuna uses Android's Storage Access Framework (`CreateDocument` / `OpenDocument`) to save or read a local JSON file solely at the location you select.

## 5. Future Play Billing Readiness
Google Play Billing architecture is prepared for future optional Premium features. No live payments, subscriptions, or advertisements are active in Dinadasuna V1.0.
