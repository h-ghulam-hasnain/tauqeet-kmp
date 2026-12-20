# Mathematical & Platform Limitations (`tauqeet-kmp`)

This document outlines the known mathematical, physical, and platform-level boundaries of `tauqeet-kmp`.

## 1. Temporal & Numerical Precision
- **Millisecond Epoch Output**: Output timestamps are represented as `Long` milliseconds since the Unix epoch. This is more than sufficient for civil and liturgical timing, though sub-millisecond precision is intentionally truncated.
- **Cross-Platform Trigonometry**: `kotlin.math.sin`, `kotlin.math.cos`, and `kotlin.math.atan2` delegate to each target's underlying math library (`glibc` on Linux, Darwin `libm` on Apple, V8/Wasm on JS). This can produce microscopic sub-nanosecond ULP (Units in the Last Place) differences across platforms.

## 2. Astronomical & Atmospheric Assumptions
- **Standard Atmospheric Refraction**: Bennett's Refraction Formula assumes standard sea-level atmospheric conditions unless temperature/pressure adjustments are explicitly provided. Local weather inversions, humidity extremes, or horizon obstructions (mountains, buildings) are not modeled.
- **$\Delta T$ Approximation**: Historical and far-future $\Delta T$ (TT − UT1) values rely on polynomial approximations, which naturally diverge slightly from observed IERS Earth-rotation irregularities over centuries.

## 3. High-Latitude & Polar Regions
- **Twilight & Polar Extremes**: Above roughly $\pm 48.5^\circ$ latitude, twilight depressions (e.g., $-18^\circ$ for Fajr/Isha) may not be reached during summer months. Above the Arctic/Antarctic Circles ($\pm 66.5^\circ$), the Sun may not rise or set at all (`POLAR_DAY` / `POLAR_NIGHT`).
- **Fallback Rules**: In these cases, `tauqeet-kmp` applies the configured `HighLatitudeRule` (`MIDDLE_OF_THE_NIGHT`, `SEVENTH_OF_THE_NIGHT`, `TWILIGHT_ANGLE`) and reports the fallback in `resolutionInfo` and `flags`.

## 4. Geodetic Edge Cases (Qibla)
- **At the Kaaba / Antipode**: Standing directly at the Kaaba coordinates or its exact antipode makes geodesic bearing mathematically undefined; `Qibla` handles these gracefully without crashing or returning `NaN`.
