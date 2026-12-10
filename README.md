# Speed Net

Arabic RTL native Android service-business management application for internet subscriptions, network work, maintenance, installations, technicians, appointments and accounting.

## Product sections
See [docs/APP_SECTIONS.md](docs/APP_SECTIONS.md) for the full product map and delivery sequence.

Main areas: Dashboard, Customers, Internet Subscriptions, Maintenance & Installations (CCTV cameras, satellite dishes/receivers, screens, networks), Appointments & Reminders, Technicians, Work Orders & Quotes, Inventory, Invoices & Collections, Income & Expenses, Network Devices & MikroTik, Reports, Roles, Backup & Settings.

## Current implemented scope
- Native Android application shell.
- Navy and gold RTL interface.
- Local subscriber list: add and delete.
- Subscriber data persists locally on the device using SharedPreferences.
- Minimum Android SDK: 23.

## Build
The GitHub Actions workflow at `.github/workflows/android-build.yml` is configured to build a debug APK and upload it as an artifact. A successful run and APK have not yet been verified.

## Not implemented or verified yet
- Maintenance/installation work orders, appointment notifications, technician assignment and inventory.
- Invoices, full accounting, backup/restore and production authentication.
- MikroTik API connection and RouterOS v6/v7 compatibility or PC bridge service.
- Release signing and physical-device testing.

Do not treat this starter build as a production release.