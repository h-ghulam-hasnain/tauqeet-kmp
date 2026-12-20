# API Reference (`tauqeet-kmp` 0.4.0)

## Unified Result Envelope

All top-level functions return `TauqeetResult<T>` and never throw.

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

public fun <T> TauqeetResult<T>.isError(): Boolean = !ok
public fun <T> TauqeetResult<T>.getOrNull(): T? = if (ok) value else null
public fun <T> TauqeetResult<T>.errorOrNull(): TauqeetErrorInfo? = error
```

`TauqeetErrorInfo.code` is the `TauqeetErrorCode.name` string (e.g., `"INVALID_DATE"`, `"INVALID_METHOD"`, `"INVALID_LATITUDE"`, `"INVALID_LONGITUDE"`).

---

## Prayer Times

### `calculatePrayerTimes(options: PrayerTimesOptions): TauqeetResult<PrayerTimesData>`

Calculates Islamic prayer times for the given `options`.

| Field | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `lat` | `Double` | *(required)* | Observer latitude (−90.0 to 90.0) |
| `lng` | `Double` | *(required)* | Observer longitude (−180.0 to 180.0) |
| `date` | `String` | *(required)* | ISO 8601 date (`"YYYY-MM-DD"`) |
| `method` | `String` | `"KARACHI"` | `CalculationMethod` name |
| `madhab` | `String` | `"HANAFI"` | `Madhab` name (`"SHAFI"`, `"HANAFI"`, `"MALIKI"`, `"HANBALI"`, `"JAAFARI"`) |
| `highLatitudeRule` | `String` | `"MIDDLE_OF_NIGHT"` | `HighLatitudeRule` name (`"MIDDLE_OF_NIGHT"`, `"SEVENTH_OF_NIGHT"`, `"TWILIGHT_ANGLE"`) |
| `timezoneOffset` | `Double` | `0.0` | Hours offset from UTC (−12.0 to +14.0) |
| `elevationMeters` | `Double` | `0.0` | Observer elevation in meters |
| `temperatureC` | `Double` | `10.0` | Ambient temperature in Celsius |
| `pressureMbar` | `Double` | `1010.0` | Atmospheric pressure in millibars |
| `roundingStrategy` | `String` | `"FIQH_IHTIYAT"` | `RoundingStrategy` name (`"FIQH_IHTIYAT"`, `"NEAREST"`, `"NONE"`) |

### Kotlin-Only Overload

```kotlin
public fun calculatePrayerTimes(
    lat: Double,
    lng: Double,
    date: LocalDate,
    method: CalculationMethod = CalculationMethod.KARACHI,
    madhab: Madhab = Madhab.HANAFI
): TauqeetResult<PrayerTimesData>
```

### `PrayerTimesData`

| Field | Type | Description |
| :--- | :--- | :--- |
| `fajr`, `sunrise`, `dhahwaKubra`, `dhuhr`, `asr`, `maghrib`, `isha` | `Double?` | Milliseconds since midnight in the requested `timezoneOffset` (`null` if event does not occur) |
| `status` | `String` | `"SUCCESS"`, `"CONTINUOUS_TWILIGHT"`, `"POLAR_DAY"`, `"POLAR_NIGHT"`, `"REGIONAL_FALLBACK"`, or `"FAILED"` |
| `method` | `String` | Resolved calculation method name |
| `madhab` | `String` | Resolved madhab name |
| `highLatitudeRule` | `String` | Resolved high-latitude rule name |

---

## Qibla Direction

### `qiblaDirection(options: QiblaOptions): TauqeetResult<QiblaData>`

```kotlin
public data class QiblaOptions(public val lat: Double, public val lng: Double)
public data class QiblaData(public val bearing: Double?, public val distanceKm: Double)
```

---

## Formatting (Kotlin)

```kotlin
public fun Double.formatTime(pattern: String = "HH:mm:ss.SSS"): String
public fun Long.formatTime(pattern: String = "HH:mm"): String
```

Supported patterns: `"12h"` / `"hh:mm a"`, `"hh:mm:ss a"`, `"24h"` / `"hh:mm"`, `"hh:mm:ss"`, `"hh:mm:ss.sss"`.

---

## JavaScript / TypeScript Surface (`.d.ts`)

```ts
export interface JsPrayerTimesOptions {
    readonly lat: number;
    readonly lng: number;
    readonly date: string;
    readonly method?: string | null;
    readonly madhab?: string | null;
    readonly highLatitudeRule?: string | null;
    readonly timezoneOffset?: number | null;
    readonly elevationMeters?: number | null;
    readonly temperatureC?: number | null;
    readonly pressureMbar?: number | null;
    readonly roundingStrategy?: string | null;
}

export interface JsQiblaOptions {
    readonly lat: number;
    readonly lng: number;
}

export function calculatePrayerTimes(options: JsPrayerTimesOptions): TauqeetResult<PrayerTimesData>;
export function qiblaDirection(options: JsQiblaOptions): TauqeetResult<QiblaData>;
```
