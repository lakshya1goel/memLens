# MemLens Desktop (companion app) — Roadmap

Goal: a Compose Multiplatform desktop app (macOS, Linux, Windows) that displays
the live memory readings of a connected Android app running MemLens. The Android
process measures itself from the inside and streams its readings to the desktop,
which reuses the existing dashboard UI.

## Architecture

```
Android app (debug only)            USB cable (adb forward)       Desktop app (Compose MP)
  MemLens.observeSnapshots()                                        SocketSnapshotSource
        |                                                                 |
        v                           newline-delimited JSON               v
  MemLensServer  --- socket --->  127.0.0.1:6842  ------------------>  Recorder -> ViewModel
  (localhost TCP)                                                        |
                                                                         v
                                                                 Same dashboard + chart
```

New pieces: an Android-side `MemLensServer`, a desktop-side `SocketSnapshotSource`,
and a shared `memlens-protocol` wire format. Everything else (core, recorder,
domain, dashboard UI, ViewModel, chart, export) is reused.

Transport decision: USB / adb forward (robust, zero network setup, debug-only,
nothing exposed on the network). Wi-Fi WebSocket is a later option behind the same
`SnapshotSource` interface.

## Phases

### Phase 0 — KMP foundation
Convert the dependency-free modules to Kotlin Multiplatform without changing behavior.
- `memlens-core`, `memlens-recorder`, `memlens-domain`: Android library -> Kotlin
  Multiplatform with `androidTarget()` + `jvm("desktop")`; Kotlin moves to `commonMain`.
- Android app stays wired to the same modules.
- Done when: the existing Android app builds, installs, and all current tests pass.

### Phase 1 — Desktop skeleton (runnable)
- New `:memlens-desktop` Compose Multiplatform app (`./gradlew run`).
- Dashboard screen + chart + `MemoryDashboardViewModel` move into a shared Compose-MP
  module; drop Hilt (Koin or a plain factory); use multiplatform `lifecycle-viewmodel`.
- `DesktopMemoryMonitor` (`Runtime` + `OperatingSystemMXBean`) as the data source.
- Done when: `./gradlew run` opens the dark dashboard on Linux showing the desktop
  app's own live memory.

### Phase 2 — Shared protocol + Android server
- Extract `memlens-protocol` (commonMain): the `@Serializable` wire format.
- `MemLensServer` on Android (debug-only): localhost TCP socket, subscribes to
  `MemLens.observeSnapshots()`, writes newline-delimited JSON.
- Done when: `adb forward tcp:6842 tcp:6842` + a test client prints live JSON snapshots.

### Phase 3 — Desktop live client (the companion)
- `SocketSnapshotSource`: connect -> parse NDJSON -> `MemorySnapshot` -> recorder -> dashboard.
- adb-forward glue: auto-run it, resolve `adb`/`adb.exe` from `ANDROID_HOME`/PATH;
  connection state in the UI; device picker if several are attached.
- Done when: the desktop app shows the real Android app's live heap/PSS over USB.

### Phase 4 — Packaging for all three
- `nativeDistributions { targetFormats(Deb, Rpm, Msi, Dmg) }` + icon, name, version.
- GitHub Actions CI matrix (ubuntu/windows/macos) running
  `packageDistributionForCurrentOS` -> three installers as artifacts; Linux built locally.
- Done when: `.deb`/AppImage (local) + `.msi` and `.dmg` (CI) produced from one tag.

### Phase 5 — Polish (optional)
- Wi-Fi WebSocket transport behind the same `SnapshotSource`.
- Save/open/export sessions on desktop (reuse `memlens-storage`).
- Multi-device, auto-reconnect, settings panel.

## Notes

- Cross-OS app code is a single JVM desktop target; Linux and Windows add no app code.
- Native installers are built per-OS (jpackage is host-only); a CI matrix covers Mac/Windows.
- `commonMain` cannot use `java.*`; time/UUID in the shared types need a multiplatform
  approach (expect/actual, kotlin.uuid.Uuid, or an intermediate JVM source set).
