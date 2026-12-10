# Speed Net

Arabic RTL native Android application for internet subscriber and network management.

## Product sections
The full approved section map and implementation sequence are documented in [docs/APP_SECTIONS.md](docs/APP_SECTIONS.md).

Main areas: Dashboard, Subscribers, Plans & Subscriptions, Collections & Balances, Income & Expenses, Network Devices, Internet Control, Reports, Users & Permissions, Backup & Settings.

## Current implemented scope
- Native Android application shell.
- Navy and gold RTL interface.
- Local subscriber list: add and delete.
- Subscriber data persists locally on the device using SharedPreferences.
- Minimum Android SDK: 23.

## Build
The GitHub Actions workflow at `.github/workflows/android-build.yml` is configured to build a debug APK and upload it as an artifact. A successful run and APK have not yet been verified.

## Not implemented or verified yet
- MikroTik API connection and RouterOS v6/v7 compatibility.
- PC bridge/service integration.
- Subscriber plans, billing, balances, expenses and reports.
- Backup/restore and secure production authentication.
- Release signing and physical-device testing.

Do not treat this starter build as a production release.