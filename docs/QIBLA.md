# Qibla Direction (`tauqeet-kmp` 0.4.0)

`qiblaDirection` computes the initial geodesic bearing (degrees clockwise from True North) and distance in kilometers to the Kaaba in Makkah using the WGS-84 Vincenty inverse formula (with spherical trigonometry fallback).

## Kotlin

```kotlin
import com.tauqeet.library.*

val res = qiblaDirection(QiblaOptions(lat = 24.86, lng = 67.0))
if (res.ok) {
    println("Bearing: ${res.value?.bearing}°, Distance: ${res.value?.distanceKm} km")
}
```

## JavaScript / TypeScript

```ts
import { qiblaDirection } from "@h-ghulam-hasnain/tauqeet-kmp";

const res = qiblaDirection({ lat: 24.86, lng: 67.0 });
if (res.ok) {
    console.log("Bearing:", res.value.bearing, "Distance (km):", res.value.distanceKm);
}
```

Standing directly at the Kaaba returns `bearing = null` and `distanceKm = 0.0` with `ok = true`.
