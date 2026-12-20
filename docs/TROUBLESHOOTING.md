# Troubleshooting (`tauqeet-kmp` 0.4.0)

All top-level functions (`calculatePrayerTimes`, `qiblaDirection`) return `TauqeetResult<T>` and **never throw**.

Check `result.ok`:
- If `result.ok == false`, inspect `result.error?.code` and `result.error?.message`.
- Common `TauqeetErrorInfo.code` values:
  - `INVALID_DATE`: `date` is not a valid ISO `YYYY-MM-DD` string.
  - `INVALID_METHOD`: `method` does not match a known `CalculationMethod` name.
  - `INVALID_MADHAB`: `madhab` does not match a known `Madhab` name.
  - `INVALID_HIGH_LATITUDE_RULE`: `highLatitudeRule` does not match a known `HighLatitudeRule` name.
  - `INVALID_ROUNDING_STRATEGY`: `roundingStrategy` does not match a known `RoundingStrategy` name.
  - `INVALID_LATITUDE` / `INVALID_LONGITUDE`: coordinates out of `[-90, 90]` / `[-180, 180]`.
  - `INVALID_TIMEZONE_OFFSET`: `timezoneOffset` out of `[-12.0, 14.0]`.
