# Prayer Times (`tauqeet-kmp` 0.4.0)

`calculatePrayerTimes` computes Islamic prayer times using the **VSOP87D** solar ephemeris, **Bennett's** atmospheric refraction, and iterative hour-angle root-finding.

## Kotlin

```kotlin
import com.tauqeet.library.*

val res = calculatePrayerTimes(
    PrayerTimesOptions(
        lat = 24.86,
        lng = 67.0,
        date = "2026-01-15",
        method = "KARACHI",
        madhab = "HANAFI",
        timezoneOffset = 5.0
    )
)
if (res.ok) {
    println("Fajr: ${res.value?.fajr?.formatTime("HH:mm")}")
}
```

## JavaScript / TypeScript

```ts
import { calculatePrayerTimes } from "@h-ghulam-hasnain/tauqeet-kmp";

const res = calculatePrayerTimes({
    lat: 24.86,
    lng: 67.0,
    date: "2026-01-15",
    method: "KARACHI",
    madhab: "HANAFI",
    timezoneOffset: 5.0
});
if (res.ok) {
    console.log("Fajr (ms):", res.value.fajr);
}
```
