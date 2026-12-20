# Examples (`tauqeet-kmp` 0.4.0)

## 1. Basic Prayer Times (Kotlin & JS)

### Kotlin
```kotlin
import com.tauqeet.library.*

val res = calculatePrayerTimes(
    PrayerTimesOptions(lat = 24.86, lng = 67.0, date = "2026-01-15")
)
if (res.ok) {
    val data = res.value!!
    println("Fajr: ${data.fajr?.formatTime("HH:mm")}")
    println("Dhuhr: ${data.dhuhr?.formatTime("HH:mm")}")
    println("Maghrib: ${data.maghrib?.formatTime("HH:mm")}")
} else {
    println("Error [${res.error?.code}]: ${res.error?.message}")
}
```

### JavaScript / TypeScript
```ts
import { calculatePrayerTimes } from "@h-ghulam-hasnain/tauqeet-kmp";

const res = calculatePrayerTimes({ lat: 24.86, lng: 67.0, date: "2026-01-15" });
if (res.ok) {
    console.log("Fajr (ms):", res.value.fajr);
    console.log("Dhuhr (ms):", res.value.dhuhr);
    console.log("Maghrib (ms):", res.value.maghrib);
} else {
    console.error(`Error [${res.error?.code}]: ${res.error?.message}`);
}
```

---

## 2. Custom Method, Madhab & Timezone

### Kotlin
```kotlin
val res = calculatePrayerTimes(
    PrayerTimesOptions(
        lat = 51.5074,
        lng = -0.1278,
        date = "2026-06-21",
        method = "UK_UNIFIED",
        madhab = "SHAFI",
        highLatitudeRule = "SEVENTH_OF_NIGHT",
        timezoneOffset = 1.0
    )
)
```

### JavaScript / TypeScript
```ts
const res = calculatePrayerTimes({
    lat: 51.5074,
    lng: -0.1278,
    date: "2026-06-21",
    method: "UK_UNIFIED",
    madhab: "SHAFI",
    highLatitudeRule: "SEVENTH_OF_NIGHT",
    timezoneOffset: 1.0
});
```

---

## 3. Kotlin `LocalDate` + Enum Overload

```kotlin
import com.tauqeet.library.*
import com.tauqeet.library.prayers.CalculationMethod
import com.tauqeet.library.prayers.Madhab
import kotlinx.datetime.LocalDate

val res = calculatePrayerTimes(
    lat = 21.4225,
    lng = 39.8262,
    date = LocalDate(2026, 1, 15),
    method = CalculationMethod.UMM_AL_QURA,
    madhab = Madhab.SHAFI
)
```

---

## 4. Finding the Next Prayer (Kotlin)

```kotlin
fun nextPrayerName(data: PrayerTimesData, nowMs: Double): Pair<String, Double>? {
    val schedule = listOf(
        "Fajr" to data.fajr,
        "Sunrise" to data.sunrise,
        "Dhuhr" to data.dhuhr,
        "Asr" to data.asr,
        "Maghrib" to data.maghrib,
        "Isha" to data.isha
    )
    return schedule
        .mapNotNull { (name, t) -> t?.let { name to it } }
        .firstOrNull { (_, t) -> t > nowMs }
}
```

---

## 5. Qibla Direction (Kotlin & JS)

### Kotlin
```kotlin
val q = qiblaDirection(QiblaOptions(lat = 24.86, lng = 67.0))
if (q.ok) {
    println("Bearing: ${q.value?.bearing}°, Distance: ${q.value?.distanceKm} km")
}
```

### JavaScript / TypeScript
```ts
import { qiblaDirection } from "@h-ghulam-hasnain/tauqeet-kmp";

const q = qiblaDirection({ lat: 24.86, lng: 67.0 });
if (q.ok) {
    console.log("Bearing:", q.value.bearing, "Distance (km):", q.value.distanceKm);
}
```
