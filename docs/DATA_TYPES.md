# Data Types (`tauqeet-kmp` 0.4.0)

## `TauqeetResult<out T>` & `TauqeetErrorInfo`

```kotlin
public data class TauqeetErrorInfo(
    public val code: String,
    public val message: String
)

public data class TauqeetResult<out T>(
    public val ok: Boolean,
    public val value: T? = null,
    public val error: TauqeetErrorInfo? = null
)
```

Helpers: `isError()`, `getOrNull()`, `errorOrNull()`.

## `PrayerTimesOptions`

Options object for `calculatePrayerTimes`:
- `lat: Double`, `lng: Double`, `date: String` (`"YYYY-MM-DD"`) — required
- `method: String = "KARACHI"`, `madhab: String = "HANAFI"`, `highLatitudeRule: String = "MIDDLE_OF_NIGHT"`
- `timezoneOffset: Double = 0.0`, `elevationMeters: Double = 0.0`, `temperatureC: Double = 10.0`, `pressureMbar: Double = 1010.0`
- `roundingStrategy: String = "FIQH_IHTIYAT"`

## `PrayerTimesData`

- `fajr`, `sunrise`, `dhahwaKubra`, `dhuhr`, `asr`, `maghrib`, `isha`: `Double?` (ms since midnight in requested `timezoneOffset`)
- `status`: `String` (`"SUCCESS"`, `"CONTINUOUS_TWILIGHT"`, `"POLAR_DAY"`, `"POLAR_NIGHT"`, `"REGIONAL_FALLBACK"`, `"FAILED"`)
- `method`, `madhab`, `highLatitudeRule`: `String`

*(Note: `PrayerTimesResult` and `PrayerStatus` are `internal` in 0.4.0.)*

## `QiblaOptions` & `QiblaData`

- `QiblaOptions(lat: Double, lng: Double)`
- `QiblaData(bearing: Double?, distanceKm: Double)`
