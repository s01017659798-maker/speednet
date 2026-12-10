# Speed Net

Arabic RTL Android starter project for subscriber management.

## Current implemented scope
- Native Android application shell.
- Navy and gold RTL interface.
- Local subscriber list: add and delete.
- Subscriber data persists locally on the device using SharedPreferences.
- Minimum Android SDK: 23.

## Build
The GitHub Actions workflow at `.github/workflows/android-build.yml` builds a debug APK and uploads it as an artifact.

## Not implemented or verified yet
- MikroTik API connection and RouterOS v6/v7 compatibility.
- PC bridge/service integration.
- Subscriber plans, billing, balances, expenses and reports.
- Backup/restore and secure production authentication.
- Release signing and physical-device testing.

Do not treat this starter build as a production release.