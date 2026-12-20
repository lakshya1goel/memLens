# MemLens: project guide

MemLens is a Kotlin learning project for observing memory use over time. It has two parts: a sample **Android app** with an in-app dashboard that reports its own process, and a **Compose Multiplatform desktop companion** that streams a connected device's readings over USB (`adb`) and shows them in the same dashboard. The Android side measures itself from the inside; MemLens does not inspect arbitrary third-party apps.

> A memory reading is a measurement, not a diagnosis. A high reading or a rising line alone does not prove a memory leak.

## What the dashboard looks like

The current screen has four summary cards, a live history graph, monitoring controls, and an allocation lab. The graph draws Java/Kotlin heap used as a solid line and total PSS as a dashed line. Its vertical scale grows with the readings; its horizontal scale follows sample timestamps.

![MemLens dashboard in the Android emulator](assets/memlens-dashboard.png)

*Dashboard screenshot from the Android emulator. Values are examples from that run and will vary between runs and devices.*

## The measurements, in plain English

The cards report byte counts formatted as MiB (mebibytes, 1 MiB = 1,048,576 bytes).

| Dashboard label | Source | Meaning | How to read it |
|---|---|---|---|
| **Heap Used** | `Runtime.totalMemory() - Runtime.freeMemory()` | Java/Kotlin managed heap space currently counted as used. | Includes objects that may be unreachable but have not yet been collected. It can fall after garbage collection; it is not a count of live objects. |
| **Heap Allocated** | `Runtime.totalMemory()` | Managed heap currently committed to the runtime. | This is heap capacity currently available to the runtime to use, not the total size of the objects in the app. It can grow or shrink independently of used heap. |
| **Heap Maximum** | `Runtime.maxMemory()` | Runtime's maximum managed-heap size for this process. | This is a runtime limit, not a promise that the device has that much free physical RAM. |
| **Total PSS** | `Debug.getMemoryInfo(...).totalPss` | Proportional Set Size for the app process, converted from KiB to bytes. | A broader process-memory estimate than the managed heap. Shared RAM pages are apportioned between processes. It can reflect managed, native, and other process memory; it is not a second heap size or a device-wide RAM total. |

**Why Heap Used and PSS differ:** heap used only describes the managed Java/Kotlin heap. PSS looks at the process's memory footprint more broadly, including memory outside that heap. They use different accounting rules, so their values need not move together.

## How a reading gets to the screen

```mermaid
flowchart LR
    Runtime[Android Runtime and Debug APIs] --> Monitor[AndroidMemoryMonitor]
    Monitor --> Snapshot[MemorySnapshot]
    Snapshot --> Repository[AndroidMemoryRepository]
    Repository --> Recorder[MemorySnapshotRecorder: latest 120]
    Repository --> UseCase[ObserveMemoryHistoryUseCase]
    UseCase --> VM[MemoryDashboardViewModel]
    VM --> State[MemoryDashboardUiState]
    State --> UI[Compose cards and graph]
```

1. `AndroidMemoryMonitor` takes one snapshot from Android's runtime and process-memory APIs.
2. `AndroidMemoryRepository` repeats that capture at the configured interval (currently one second). Its flow runs on `Dispatchers.Default`, away from the UI thread.
3. The repository records each snapshot in `MemorySnapshotRecorder`. The recorder is a thread-safe, bounded queue; the oldest reading is removed when a new one arrives beyond the configured limit (currently 120).
4. The domain use case exposes the history stream to the dashboard ViewModel.
5. The ViewModel turns each history update into `MemoryDashboardUiState`; Compose observes that state and redraws the cards and graph.
6. When the screen stops, the ViewModel cancels collection. Returning to the screen starts sampling again. Pause/Resume offers the same control manually; Retry restarts after a reported sampling error.

The 120 samples are held in memory, not saved to disk. At one sample per second, the chart shows roughly the latest two minutes while sampling continuously.

## Project map

| Module / files | Responsibility |
|---|---|
| `memlens-core` | `MemorySnapshot` (one reading) and `MemoryConfig` (sample interval and history limit). Kotlin Multiplatform. |
| `memlens-domain` | Repository contract and use cases. Kotlin Multiplatform. |
| `memlens-recorder` | Bounded, synchronized in-memory snapshot history. Kotlin Multiplatform. |
| `memlens-protocol` | Shared newline-delimited JSON wire format for the device↔desktop socket. Kotlin Multiplatform. |
| `memlens-monitor` | Android-specific collection and the repository flow, plus the debug-only `MemLensServer` that streams snapshots over a localhost socket. |
| `memlens-dashboard` | Compose metric cards and graph, UI state, ViewModel, and Hilt wiring. |
| `memlens-storage` | Snapshot persistence building blocks. |
| `memlens-desktop` | Compose Multiplatform desktop app: sources sidebar, live `SocketSnapshotSource`, the `adb` bridge, and native packaging. |
| `app` | The runnable Android sample, application entry point, and the learning-only allocation lab. |

On Android the dependency direction is: Android APIs → monitor → domain/core data → dashboard UI; Hilt (`MemoryModule`) wires the concrete monitor, repository, recorder, and configuration at startup. The dependency-free modules (`core`, `recorder`, `domain`, `protocol`) are Kotlin Multiplatform, so the desktop app reuses them: it reads snapshots from a `SocketSnapshotSource` over `adb` and feeds the same recorder, view model, and chart.

## The allocation lab

The lab is in the sample app so it demonstrates memory behavior without becoming part of the reusable monitoring code.

- **Allocate 1 MiB** creates and keeps a byte array, touching its bytes so the allocation does real work.
- The lab's total retained memory is capped at the smaller of **16 MiB** or **one-sixteenth of the process heap maximum**. Before allocating, it checks available heap headroom and leaves a reserve.
- **Release all** clears the strong references to those arrays. That makes them eligible for garbage collection; it does **not** force the collector to run immediately.
- Heap Used and PSS may respond at different times. Wait for more samples after allocating or releasing. Resume monitoring if it is paused.

This demo helps illustrate allocation and reachability. It is not itself a leak detector.

## Try it

Open the `memLens` project in Android Studio, select the `app` configuration and an emulator or connected device, then run it. In the app:

1. Let the graph collect several samples.
2. Allocate one or more 1 MiB chunks and watch Heap Used and PSS over the next few samples.
3. Release the arrays and watch what changes. Do not expect an immediate drop.
4. Pause and resume sampling; background and reopen the app to observe lifecycle behavior.

To build from a terminal in the project root, run `./gradlew :app:assembleDebug`. The debug APK is written under `app/build/outputs/apk/debug/`.

## What is built, and what is not

### Implemented

- Android-process memory snapshots for Java/Kotlin heap and total PSS.
- Configurable sampling interval and a bounded, in-memory history.
- Live Android dashboard with metric cards, history graph, pause/resume, and retry.
- Allocation and release experiment in the sample app.
- A Compose Multiplatform desktop companion (macOS, Linux, Windows) that streams a connected device's memory over USB (`adb forward`), with a sources sidebar for switching between the device and the desktop process.
- A shared `memlens-protocol` wire format and the debug-only `MemLensServer` on the Android side.
- Native installers (`.deb`, `.rpm`, `.msi`, `.dmg`) and a GitHub Actions release matrix.
- Unit and Android tests for recorder limits, allocation limits, monitoring lifecycle, and dashboard controls.

### Not implemented yet

- Wi-Fi (WebSocket) transport. The device→desktop link is currently USB/`adb` only.
- Saved desktop sessions, CSV/JSON export, or multi-device comparison.
- Flutter and iOS sources (reserved in the desktop sidebar, not yet implemented).
- Native/graphics memory breakdown as separate dashboard metrics.
- Activity/Fragment retention tracking, heap-dump analysis, or automated leak detection.
- A polished public SDK entry point and published library artifacts.

## Suggested next milestones

1. **Make the Android dashboard and readings easier to interpret:** label the process scope and units consistently, exercise allocation/release on a physical device, and explain that garbage collection timing affects the graph.
2. **Define a Kotlin library API:** make it possible for a host app to configure monitoring and observe snapshots without depending on this sample dashboard.
3. **Broaden measurements carefully:** add native/graphics categories where supported and document API/device differences so unlike measurements are not conflated.
4. **Add lifecycle diagnostics:** observe Activity/Fragment creation and destruction and report suspicious retained instances as investigation leads.
5. **Explore leak detection:** build a controlled leak example and evaluate heap analysis with clear false-positive limits; memory growth by itself is not proof.
6. **Add actionable insights and prepare distribution:** explain trends, document integration, and package the Kotlin library for other apps.

The desktop sender/receiver path is now implemented over USB/`adb` (see the [desktop roadmap](DESKTOP_ROADMAP.md)). Remaining desktop work includes a Wi-Fi (WebSocket) transport behind the same `SnapshotSource` interface, saved sessions with export, and additional Flutter/iOS sources.
