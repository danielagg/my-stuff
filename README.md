# My Stuff

A dead-simple, 100% local, offline-first Android personal tracker — no cloud, no accounts, no telemetry, no internet permission.

> **Status:** Built & verified locally (Kotlin + Jetpack Compose + Jetpack Glance)

---

## Core Principles

- **100% Local & Offline:** All data lives in a local JSON file in app-private storage. No `INTERNET` permission in the manifest, no backend, no analytics, no telemetry, no accounts.
- **Dead Simple:** Fast to open, fast to check off, zero clutter.
- **Minimalist Dark Aesthetic:** No Material Design bloat. True black background, subtle dark surfaces, crisp typography, and **peach** accents.
- **Android Native:** Kotlin + Jetpack Compose + Jetpack Glance, built locally via Gradle (no paid cloud build services).
- **Calendar Convention:** Weeks start on **Monday**.

---

## Features & App Structure (3 Tabs)

### Tab 1: Daily
- **Groceries (Pinned at Top):** Special daily shopping list pinned above regular daily tasks (in both the app and the widget) without cluttering either screen with individual entries. Tap **"I'm at the store"** to open the shopping checklist popup (even directly over your home screen from the widget) and check off items manually.
- Simple recurring daily checklist (e.g., *"Change cat water"*, *"Weigh yourself"*).
- Resets automatically each day.
- Add, edit, reorder, and delete daily items.

### Tab 2: Months
- Browse every month of any year (Jan–Dec, with quick year switching).
- **Priority = Order:** Tasks are prioritized purely by how you sort them (drag-to-reorder). Top of the list = highest priority.
- **Exact or Vague Deadlines:**
  - *Exact deadline:* Assigned to a specific date (e.g., `2027-03-15`).
  - *Vague deadline:* Assigned to a month only (e.g., *"March 2027"*).
- **Fixed / Recurring Monthly Tasks:** Tasks that automatically repeat every month (e.g., *"Pay phone bill"*).
- **Local Notifications:**
  - *Exact deadline tasks:* Default reminder is **1 week before deadline** (configurable per task, or off).
  - *Vague deadline tasks:* Notifies **every Monday** during that task's month while incomplete (configurable per task, or off).
  - Default notification time: `09:00` local time (adjustable if needed).
  - Scheduled locally via `AlarmManager` / `WorkManager` and restored on device reboot (`BOOT_COMPLETED`).

### Tab 3: Milestones
- Year-level goals with a **progress bar** (e.g., *"Lose 10kg by summer"*, *"Muscular"*, *"Read 12 books"*).
- Dead simple: title, optional target note/date, and quick progress updates (numeric `current / target` with `+` / `-`, or `0–100%` for qualitative goals).

---

## Full-Page Home Screen Widget

Built with **Jetpack Glance**, sized for a full home screen page (resizable) as your *"next, most important"* command center:

1. **Top — Next / Most Important:** Top upcoming & highest-priority monthly tasks with quick check-off.
2. **Middle — Today:** Your daily checklist with quick check-off right from the home screen.
3. **Bottom — Milestones:** Compact progress bars keeping your goals visible at a glance.

Matches the app's **black & peach** minimalist theme.

---

## Design Language

- **Style:** Minimalist, clean, dark-mode-first. Custom Compose primitives (avoiding bulky Material Design chrome, tonal pills, and heavy elevation).
- **Palette (Black & Peach):**
  - Background: `#000000` (pure black)
  - Surface / subtle card: `#111111` – `#181818`
  - Hairline border / divider: `#242424`
  - Primary text: `#F5F2EE` (warm off-white)
  - Secondary / muted text: `#8E8882`
  - Accent (active tab, progress fill, checkboxes, highlights): `#FFB088` (warm peach)

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (Foundation + minimal custom design system)
- **Home Screen Widget:** Jetpack Glance
- **Local Persistence:** Single local JSON store (`kotlinx.serialization` + atomic file writes in `filesDir`), hidden behind per-slice repository interfaces
- **Notifications:** `AlarmManager` + `NotificationManager` + `BroadcastReceiver` (with `RECEIVE_BOOT_COMPLETED` to reschedule after reboot)
- **Permissions:** `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` (no `INTERNET` permission)

---

## Domain Model Overview

- **DailyTask:** `id`, `title`, `sortOrder`, `completedOnDate` (nullable `LocalDate` — auto-resets when `today != completedOnDate`)
- **MonthlyTask:** `id`, `title`, `month` (`YearMonth`), `deadline` (`Exact(LocalDate)` | `Vague`), `sortOrder` (defines priority), `isCompleted`, `recurrence` (`None` | `Monthly(dayOfMonth?)`), `reminderPolicy` (`Off` | `DaysBefore(days = 7)` | `EveryMonday`)
- **Milestone:** `id`, `title`, `targetLabel` (optional), `progress` (`Count(current, target, unit?)` | `Percent(0..100)`), `sortOrder`

---

## Architecture: DDD & Vertical Slicing

Organized by **feature slices** (subfolders over flat files), with pure-Kotlin domain layers and small, focused files:

```text
app/src/main/java/com/tracker/
├── core/
│   ├── designsystem/
│   │   ├── theme/            # Black & Peach palette, typography, spacing tokens
│   │   └── components/       # Minimal checkbox, progress bar, divider, tab bar
│   ├── storage/              # Atomic local JSON store & serialization
│   ├── time/                 # Clock & Monday-first calendar helpers
│   └── notifications/        # Notification channel, AlarmManager scheduler, BootReceiver
│
├── features/
│   ├── daily/
│   │   ├── domain/           # DailyTask, daily reset policy, DailyRepository
│   │   ├── data/             # JsonDailyRepository
│   │   └── ui/               # DailyScreen, DailyViewModel, DailyTaskRow, AddDailySheet
│   │
│   ├── groceries/
│   │   ├── domain/           # GroceryItem, GroceryRepository, GroceryDependenciesProvider
│   │   ├── data/             # JsonGroceryRepository (newest-first, auto-prunes prior-day bought items)
│   │   └── ui/               # GroceryBannerCard, GroceryStoreDialog, GroceryPopupActivity, ViewModel
│   │
│   ├── monthly/
│   │   ├── domain/           # MonthlyTask, Deadline, Recurrence, ReminderPolicy, MonthlyRepository
│   │   ├── data/             # JsonMonthlyRepository
│   │   ├── notifications/    # Exact (1-week default) & Monday-vague reminder calculator
│   │   └── ui/               # MonthlyScreen, MonthSelector, DraggableTaskList, AddTaskSheet, ViewModel
│   │
│   ├── milestones/
│   │   ├── domain/           # Milestone, MilestoneProgress, MilestoneRepository
│   │   ├── data/             # JsonMilestoneRepository
│   │   └── ui/               # MilestonesScreen, MilestoneRow, AddMilestoneSheet, ViewModel
│   │
│   └── widget/
│       ├── domain/           # WidgetSnapshot aggregator (Upcoming + Daily + Milestones)
│       ├── actions/          # Glance ActionCallbacks (toggle daily / monthly task)
│       └── ui/               # FullPageWidget + UpcomingSection, DailySection, MilestonesSection
│
└── app/
    ├── TrackerApplication.kt # Lightweight manual DI container (no heavy DI framework needed)
    ├── MainActivity.kt
    └── navigation/           # Minimal 3-tab bottom bar & screen host
```

**Conventions:**
- Prefer subfolders per slice/layer over flat file lists.
- Keep every file short, cohesive, and single-purpose.
- Keep `domain/` pure Kotlin (no Android framework imports) so business rules (Monday reminders, daily reset, sorting, recurrence) are trivially unit-testable.
- Manual DI container (`TrackerApplication`) to avoid Hilt/KAPT bloat and keep local Gradle builds fast.

---

## Local Build & Release

Requires JDK 17/21 and Android SDK (API 35) — 100% local, no cloud build services:

```bash
# Run all unit tests
./gradlew testDebugUnitTest

# Build signed release APK (for direct phone install)
./gradlew assembleRelease

# Build signed Android App Bundle (.aab for Google Play Console)
./gradlew bundleRelease

# Install onto a connected Android device via USB debugging
adb install -r app/build/outputs/apk/release/app-release.apk
```

- **Application ID:** `com.danielagg.mystuff`
- **Release Signing:** Configure `keystore.properties` (see `keystore.properties.example`; both `keystore/` and `keystore.properties` are gitignored).
- **Privacy Policy:** Hosted via GitHub Pages from `docs/privacy-policy.html` (`https://danielagg.github.io/my-stuff/privacy-policy.html`).

