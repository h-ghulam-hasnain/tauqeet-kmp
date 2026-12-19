# Tauqeet KMP

> High-precision Islamic prayer times & Qibla calculation for **Kotlin Multiplatform** — pure Kotlin, zero platform-specific hacks, 1:1 mathematical parity with the original tauqeet-js engine.

[![Maven Central](https://img.shields.io/maven-central/v/io.github.h-ghulam-hasnain/tauqeet-kmp.svg)](https://central.sonatype.com/artifact/io.github.h-ghulam-hasnain/tauqeet-kmp)
[![npm version](https://img.shields.io/npm/v/tauqeet-kmp.svg)](https://www.npmjs.com/package/tauqeet-kmp)
[![CI](https://github.com/h-ghulam-hasnain/tauqeet-kmp/actions/workflows/build.yml/badge.svg)](https://github.com/h-ghulam-hasnain/tauqeet-kmp/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Kotlin](https://img.shields.io/badge/kotlin-2.0.0-blue.svg)](https://kotlinlang.org)

## Table of Contents
- [Features](#features)
- [Installation](#installation)
- [Unified API – PrayerRequest DSL](#unified-api--prayerrequest-dsl)
- [Supported Platforms](#supported-platforms)
- [Supported Calculation Methods](#supported-calculation-methods)
- [Testing & Quality Assurance](#testing--quality-assurance)
- [Documentation](#documentation)
- [License](#license)

A high-precision Islamic prayer times and Qibla calculation library for Kotlin Multiplatform (Android, iOS, JVM, JS).
Ported from the robust [tauqeet-js](https://github.com/tauqeet/tauqeet-js) library, maintaining 1:1 mathematical precision based on VSOP87 algorithms.

## Features
- **Highly Accurate**: Based on exact solar positions rather than rough approximations.
- **Cross-Platform**: Supports Android, iOS, Web (Node.js/Browser), and desktop JVM apps.
- **Customizable**: Multiple built-in Islamic methods and Madhab configurations.
- **Strict Mathematical Parity**: 100% numerical parity with `tauqeet-js`.
- **Geodesic Qibla Engine**: Computes exact WGS-84 distances and precise bearings, complete with mathematically robust antipodal fallbacks.

## High Latitudes & Extreme Scenarios

`tauqeet-kmp` is designed to be mathematically rigorous. Rather than relying on arbitrary approximations (such as faking Asr times with hardcoded fallbacks), the engine natively propagates clean `Long?` (nullable) values when an astronomical event mathematically does not occur (e.g., during Polar Night or the Midnight Sun).
- **Graceful Degradation**: If the sun never reaches the required twilight angle, `null` is returned instead of an invalid time.
- **UI Context**: The `metadata.isPolarDay` and `metadata.isPolarNight` boolean flags explicitly inform the UI layer when the engine has entered a non-convergent state, allowing developers to safely degrade the interface or warn the user.

## Dual-Tier Metadata System

The library exposes metadata in two tiers to support both simple UIs and deep astronomical debugging without sacrificing performance:

1. **Simple UI Metadata (`PrayerTimesMetadata`)**: 
   Attached by default to `PrayerTimesResult.metadata`. It features zero-overhead fields indicating the configuration parameters applied (`method`, `madhab`, `highLatitudeRule`) and extreme state flags (`isPolarDay`, `isPolarNight`).
   
2. **Advanced Astronomical Metadata (`AstronomicalMetadata`)**:
   An opt-in mapping of the exact internal solar mechanics generated during the iterative hour-angle calculations. When `includeAdvancedMetadata = true` is passed to the engine, it populates `astronomicalMetadata` with granular, per-event data classes (`TwilightMetadata`, `SunriseSunsetMetadata`, `DhahwaKubraMetadata`, `DhuhrMetadata`, `AsrMetadata`). 
   To maintain physical precision, fields use explicit unit suffixes:
   - `_deg` (Degrees)
   - `_min` (Minutes of time)
   - `_arcmin` (Arcminutes)
   - `elevationMeters` (Meters)

## Installation

### Kotlin Multiplatform / Android / JVM / iOS (Gradle)
Add the Maven Central repository and the dependency to your `build.gradle.kts`:

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.h-ghulam-hasnain:tauqeet-kmp:0.3.0")
}
```

### JavaScript / Node.js / Web (npm)
Install the package via npm:

```bash
npm install @h-ghulam-hasnain/tauqeet-kmp@0.3.0
```

```javascript
const { calculatePrayerTimes, qiblaBearing } =
  require("@h-ghulam-hasnain/tauqeet-kmp").com.tauqeet.library;

// method is the CalculationMethod enum ordinal (default 5 = KARACHI):
// 0=MWL, 1=ISNA, 2=EGYPT, 3=MAKKAH, 4=UMM_AL_QURA, 5=KARACHI, 6=TEHRAN,
// 7=JAFARI, 8=GULF, 9=DUBAI, 10=KUWAIT, 11=QATAR, 12=SINGAPORE, 13=JAKIM,
// 14=KEMENAG, 15=FRANCE, 16=FRANCE_12, 17=FRANCE_15, 18=FRANCE_18,
// 19=TURKEY, 20=UK_UNIFIED, 21=NORTH_AFRICA, 22=RUSSIA, 23=ALGERIA
const times = await calculatePrayerTimes(24.8607, 67.0011, "2026-01-15", 5);
const qibla = qiblaBearing(24.8607, 67.0011);
```

### iOS (CocoaPods)
If using CocoaPods, include the shared framework in your Podfile (assuming integration via KMP plugin).

## Supported Platforms

| Platform | Status | Artifact |
|----------|--------|----------|
| **JVM** (desktop, server) | ✅ Fully supported | `tauqeet-kmp-jvm` |
| **Android** | ✅ Fully supported | `tauqeet-kmp-jvm` (via Gradle) |
| **JavaScript** (browser + Node.js) | ✅ Fully supported | `tauqeet-kmp` (npm) |
| **iOS** (arm64, x64, simulator) | ✅ Fully supported | `tauqeet-kmp-iosarm64`, `tauqeet-kmp-iosx64`, `tauqeet-kmp-iossimulatorarm64` |
| **WASM** | 🚧 Planned for 0.4.0 | — |

## Unified API – PrayerRequest DSL

For cleaner call sites and safer request construction, use the unified DSL request object:

```kotlin
import com.tauqeet.library.Tauqeet
import com.tauqeet.library.prayers.prayerRequest
import com.tauqeet.library.prayers.CalculationMethod

val tauqeet = Tauqeet(method = CalculationMethod.MWL)

val times = tauqeet.computePrayerTimes(
    prayerRequest {
        latitude = 51.5072
        longitude = -0.1276
        date = com.tauqeet.library.DateComponents(2026, 7, 23)
        timeZoneOffset = 1.0
        includeAdvancedMetadata = true
        calculation {
            method = CalculationMethod.MWL
            highLatitudeRule = com.tauqeet.library.prayers.HighLatitudeRule.MIDDLE_OF_NIGHT
        }
    }
)
```

The older flat overloads are still supported, but the request DSL is the preferred public entry point.

## Usage Example

```kotlin
import com.tauqeet.library.Tauqeet
import com.tauqeet.library.prayers.CalculationMethod
import com.tauqeet.library.prayers.Madhab
import com.tauqeet.library.toTimeString

fun main() {
    val tauqeet = Tauqeet(
        method = CalculationMethod.MWL,
        madhab = Madhab.SHAFI
    )

    // Compute for London, UK (UTC+1 in summer)
    // We explicitly enable `includeAdvancedMetadata` for astronomical logs
    val times = tauqeet.computePrayerTimes(
        prayerRequest {
            latitude = 51.5072
            longitude = -0.1276
            date = com.tauqeet.library.DateComponents(2026, 7, 23)
            timeZoneOffset = 1.0
            includeAdvancedMetadata = true
        }
    )

    println("Fajr: ${times.fajr?.toTimeString() ?: "N/A"}")
    println("Sunrise: ${times.sunrise?.toTimeString() ?: "N/A"}")
    println("Dhahwa Kubra: ${times.dhahwaKubra?.toTimeString() ?: "N/A"}")
    println("Dhuhr: ${times.dhuhr?.toTimeString() ?: "N/A"}")
    println("Asr: ${times.asr?.toTimeString() ?: "N/A"}")
    println("Maghrib: ${times.maghrib?.toTimeString() ?: "N/A"}")
    println("Isha: ${times.isha?.toTimeString() ?: "N/A"}")

    // The raw times are returned as nullable Long (milliseconds since midnight)
    println("Raw Sunrise ms: ${times.sunrise}")

    // Simple UI Metadata details
    println("Method Used: ${times.metadata?.method}")
    println("High Lat Rule: ${times.metadata?.highLatitudeRule}")
    println("Is Polar Day: ${times.metadata?.isPolarDay}")

    // Advanced Astronomical Metadata (safely access event-specific mechanics)
    times.astronomicalMetadata?.fajr?.let { fajrMeta ->
        println("\nFajr Calculation Status: ${fajrMeta.status}")
        println("Solar Declination: ${fajrMeta.DEC_deg}°")
        println("Equation of Time: ${fajrMeta.EOT_min} mins")
    }

    // Qibla Direction (Bearing & Distance)
    val qibla = tauqeet.qiblaDirection(51.5072, -0.1276)
    println("\nQibla Bearing: ${qibla?.bearing} degrees")
    println("Distance to Mecca: ${qibla?.distanceKm} km")
}
```

## Safe API and Modern Kotlin Features

`tauqeet-kmp` provides a `SafeResult` wrapper and Kotlin top-level helpers to avoid `try/catch` boilerplate, similar to modern JavaScript patterns. It also provides built-in overloads for `kotlinx-datetime`.

### 1. `getPrayerTimesSafe` & `SafeResult`
Instead of catching `TauqeetException` on invalid inputs (like invalid coordinates), use the safe API and `when` pattern matching:

```kotlin
import com.tauqeet.library.getPrayerTimesSafe
import com.tauqeet.library.SafeResult

val result = getPrayerTimesSafe {
    latitude = 24.8607
    longitude = 67.0011
    date = com.tauqeet.library.DateComponents(2026, 4, 27)
}

when (result) {
    is SafeResult.Success -> {
        println("Fajr is at: ${result.data.fajr}")
    }
    is SafeResult.Failure -> {
        // e.g., result.errorCode == TauqeetErrorCode.INVALID_LATITUDE
        println("Error [${result.errorCode}]: ${result.message}")
    }
}
```

### 2. `kotlinx-datetime` Integration
If you are using `org.jetbrains.kotlinx:kotlinx-datetime`, you can seamlessly pass `LocalDate` or `Instant` without manually extracting `year`, `month`, and `day`:

```kotlin
import com.tauqeet.library.Tauqeet
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

val tauqeet = Tauqeet()
val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

// Pass LocalDate directly
val times = tauqeet.computePrayerTimes(
    date = today,
    lat = 24.8607,
    lng = 67.0011,
    timezoneOffset = 5.0
)
```

## Supported Calculation Methods
- `MWL` (Muslim World League)
- `ISNA` (Islamic Society of North America)
- `EGYPT` (Egyptian General Authority of Survey)
- `MAKKAH` / `UMM_AL_QURA` (Umm al-Qura University)
- `KARACHI` (University of Islamic Sciences, Karachi)
- `TEHRAN` (Institute of Geophysics, University of Tehran)
- `JAFARI` (Shia Ithna Ashari)
- `ALGERIA` (18° Fajr, 12° Isha)
- And more (`GULF`, `DUBAI`, `KUWAIT`, `QATAR`, `SINGAPORE`, `JAKIM`, `KEMENAG`, `FRANCE`, `FRANCE_12`, `FRANCE_15`, `FRANCE_18`, `TURKEY`, `UK_UNIFIED`, `NORTH_AFRICA`, `RUSSIA`)
- **`CUSTOM`**: You can pass your own `CalculationMethodParameters` to `computePrayerTimes` or `Tauqeet` instance for custom angles.
- **Auto-resolution by country**: Use `CountryMethodResolver.resolve(countryCode)` (e.g., `"PK"` → `KARACHI`, `"SA"` → `UMM_AL_QURA`).

## Supported Madhabs
The library supports all classical schools of thought. `SHAFI` mathematically encompasses `MALIKI`, `HANBALI`, and `JAAFARI` (shadow factor 1), while `HANAFI` uses shadow factor 2. For convenience, aliases (`MALIKI`, `HANBALI`, `JAAFARI`) are included in the enum.

## Documentation

- **API reference (KDoc/Dokka):** `tauqeet-kmp-0.3.0-javadoc.jar` on [Maven Central](https://repo1.maven.org/maven2/io/github/h-ghulam-hasnain/tauqeet-kmp/0.3.0/)
- **Android Studio / IntelliJ:** inline KDoc appears automatically in autocomplete after adding the dependency
- **JS API:** `tauqeet-kmp-shared.d.ts` provides full TypeScript types after `npm install @h-ghulam-hasnain/tauqeet-kmp@0.3.0`

## Testing & Quality Assurance

`tauqeet-kmp` maintains **100% mathematical parity** with the original TypeScript `tauqeet-js` suite.

The test suite explicitly uses property-based testing and strict invariant checks across diverse global conditions, including:
- **Chronological Stability**: Continuous invariant loops asserting `Fajr < Sunrise < Dhuhr < Asr < Maghrib < Isha` even across chaotic midnight boundaries.
- **Polar Resilience**: Extensive high-latitude testing using multiple strategies (e.g. `MIDDLE_OF_NIGHT`, `SEVENTH_OF_NIGHT`) above the Arctic Circle (e.g. Tromsø) during the midnight sun.
- **Precision Validation**: Tested continuously against known values from classical texts like Meeus (VSOP87 periodic accuracy, strictly positive $\Delta T$ values bounds, and precise Qibla bearing normalization).

All tests run continuously against both native JVM configurations and Javascript environments on CI to assure behavioral unity across target ecosystems.
