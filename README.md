# `tauqeet-kmp`

High-precision Islamic prayer times and Qibla direction library for Kotlin Multiplatform (JVM, Android, iOS, macOS, Linux, Windows, JS, and Wasm), powered by the **VSOP87D** solar ephemeris and **WGS-84 Vincenty** geodesics.

## Quick Start

`tauqeet-kmp` 0.4.0 provides the **same** options-based API in both Kotlin and JavaScript/TypeScript.

### Kotlin

```kotlin
import com.tauqeet.library.*

val r = calculatePrayerTimes(
    PrayerTimesOptions(lat = 24.86, lng = 67.0, date = "2026-01-15")
)
if (r.ok) {
    println("Fajr: ${r.value?.fajr?.formatTime("HH:mm")}")
}
```

### JavaScript / TypeScript

```ts
import { calculatePrayerTimes } from "@h-ghulam-hasnain/tauqeet-kmp";

const r = calculatePrayerTimes({ lat: 24.86, lng: 67.0, date: "2026-01-15" });
if (r.ok) {
    console.log("Fajr (ms):", r.value.fajr);
}
```

## Qibla Direction

```kotlin
// Kotlin
val q = qiblaDirection(QiblaOptions(lat = 24.86, lng = 67.0))
if (q.ok) println("Bearing: ${q.value?.bearing}°, Distance: ${q.value?.distanceKm} km")
```

```ts
// JavaScript / TypeScript
import { qiblaDirection } from "@h-ghulam-hasnain/tauqeet-kmp";

const q = qiblaDirection({ lat: 24.86, lng: 67.0 });
if (q.ok) console.log("Bearing:", q.value.bearing, "Distance (km):", q.value.distanceKm);
```

## Calculation Methods & Formatting

- Pass method names as strings in both languages: `"KARACHI"` (default), `"MWL"`, `"ISNA"`, `"EGYPT"`, `"MAKKAH"`, `"UMM_AL_QURA"`, `"TEHRAN"`, `"JAFARI"`, etc. See [CALCULATION_METHODS.md](docs/CALCULATION_METHODS.md) for the full list.
- In Kotlin, you can format any `Double` millisecond timestamp with `Double.formatTime("HH:mm")` or `Double.formatTime("HH:mm:ss.SSS")`. In JS, `value.fajr` is a plain `number` (milliseconds since midnight in the requested `timezoneOffset`).

## Migrating from 0.3.0

`0.4.0` is a breaking release that unifies the Kotlin and JS APIs around top-level options-based functions (`calculatePrayerTimes`, `qiblaDirection`) and `TauqeetResult<T>`. See the **Migration from 0.3.0** section in [CHANGELOG.md](CHANGELOG.md).

## Documentation

- [API Reference](docs/API.md)
- [Examples](docs/EXAMPLES.md)
- [Calculation Methods](docs/CALCULATION_METHODS.md)
- [Data Types](docs/DATA_TYPES.md)
- [Qibla](docs/QIBLA.md)
- [Prayer Times](docs/PRAYER_TIMES.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)
