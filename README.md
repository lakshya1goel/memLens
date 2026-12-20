# MemLens

**A live memory profiler for Android — an in-app dashboard plus a cross-platform desktop companion that streams a device's memory over USB.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-4285F4?logo=jetpackcompose&logoColor=white)
![Platforms](https://img.shields.io/badge/desktop-macOS%20%7C%20Linux%20%7C%20Windows-2A3042)

MemLens watches how an app's memory changes while it runs. An Android app measures
its own process from the inside; a Compose Multiplatform desktop app displays those
readings live over a USB (`adb`) connection, reusing the same dashboard UI.

![MemLens desktop dashboard](docs/assets/desktop-dashboard.png)

*Desktop companion streaming a connected device. Readings shown are examples.*

> A memory reading is a measurement, not a diagnosis. A high reading or a rising
> line alone does not prove a memory leak.

## Features

- **Live memory readings** — Java/Kotlin heap (used, allocated, max) and total PSS, sampled on an interval.
- **History graph** — heap drawn as a solid line, PSS as a dashed line, over a bounded rolling window.
- **In-app Android dashboard** — metric cards, graph, pause/resume, and an allocation lab for experimenting.
- **Desktop companion** — a Compose Multiplatform app (macOS, Linux, Windows) that shows a connected device's memory live.
- **USB transport** — newline-delimited JSON over `adb forward`; zero network setup, debug builds only, nothing exposed on the network.
- **Sources sidebar** — switch between a connected **Android device** and the **desktop process itself**; Flutter and iOS are reserved for later.
- **Native installers + CI** — `.deb`, `.rpm`, `.msi`, and `.dmg` built by a GitHub Actions matrix.

## How it works

The Android process measures itself and streams readings to the desktop, which
feeds them through the same recorder, view model, and chart used in the app.

```
Android app (debug only)          USB cable (adb forward)        Desktop app (Compose MP)
  MemLens.observeSnapshots()                                       SocketSnapshotSource
        |                                                                |
        v                        newline-delimited JSON                 v
  MemLensServer  --- socket --->  127.0.0.1:6842  ----------------->  Recorder -> ViewModel
  (localhost TCP)                                                       |
                                                                        v
                                                                Same dashboard + chart
```

The dependency-free modules (`core`, `recorder`, `domain`, `protocol`) are Kotlin
Multiplatform, shared between the Android app and the desktop app.

## Project structure

| Module | Responsibility |
|---|---|
| `memlens-core` | `MemorySnapshot` (one reading) and `MemoryConfig` (sample interval, history limit). KMP. |
| `memlens-domain` | Repository contract and use cases. KMP. |
| `memlens-recorder` | Bounded, thread-safe in-memory snapshot history. KMP. |
| `memlens-protocol` | Shared wire format (JSON lines) for the device↔desktop socket. KMP. |
| `memlens-monitor` | Android memory collection and the repository flow, plus the debug-only `MemLensServer`. |
| `memlens-dashboard` | Compose metric cards, graph, UI state, ViewModel, and Hilt wiring. |
| `memlens-storage` | Snapshot persistence building blocks. |
| `memlens-desktop` | Compose Multiplatform desktop app: sources sidebar, live `SocketSnapshotSource`, `adb` bridge, packaging. |
| `app` | The runnable Android sample app, entry point, and allocation lab. |

## Getting started

Requires JDK 17+ and the Android SDK (`ANDROID_HOME`).

### Android app

Open the project in Android Studio, pick the `app` configuration and a device or
emulator, and run. Or build the debug APK:

```sh
./gradlew :app:assembleDebug
```

### Desktop companion

1. Install and launch the **debug** Android app on a device connected over USB
   (the debug server only runs in debug builds).
2. Run the desktop app:

   ```sh
   ./gradlew :memlens-desktop:run
   ```

The desktop app resolves `adb`, forwards port `6842`, and streams the device's
memory into the dashboard. Use the sidebar to switch to **This process** to profile
the desktop JVM itself instead.

> On some Linux/Wayland setups you may need software rendering:
> `./gradlew :memlens-desktop:run -Dskiko.renderApi=SOFTWARE`

### Native installers

Build an installer for the current OS (`.deb`/`.rpm` on Linux, `.msi` on Windows,
`.dmg` on macOS):

```sh
./gradlew :memlens-desktop:packageDistributionForCurrentOS
```

CI builds all four formats on a GitHub Actions matrix; push a `v*` tag to produce a release set.

## The measurements, in plain English

Values are byte counts shown as MiB (1 MiB = 1,048,576 bytes).

| Label | Source | Meaning |
|---|---|---|
| **Heap Used** | `Runtime.totalMemory() - Runtime.freeMemory()` | Managed heap currently counted as used (may include not-yet-collected objects). |
| **Heap Allocated** | `Runtime.totalMemory()` | Managed heap currently committed to the runtime. |
| **Heap Maximum** | `Runtime.maxMemory()` | The runtime's maximum managed-heap size for the process. |
| **Total PSS** | `Debug.getMemoryInfo(...).totalPss` | A broader process-memory estimate, with shared pages apportioned between processes. |

Heap used describes only the managed Java/Kotlin heap; PSS looks at the whole
process footprint. They use different accounting rules, so they need not move together.

## Documentation

- [Project guide](docs/PROJECT_GUIDE.md) — modules, data flow, measurement terms, and the allocation lab.
- [Desktop roadmap](docs/DESKTOP_ROADMAP.md) — the phased design of the desktop companion.

## Status

MemLens is a learning project for understanding memory behavior over time. It
reports measurements to help investigation; it is not an automated leak detector.
Planned next steps include Wi-Fi (WebSocket) transport behind the same source
interface, saved desktop sessions with export, and Flutter/iOS sources.
