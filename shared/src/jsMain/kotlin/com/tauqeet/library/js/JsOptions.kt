package com.tauqeet.library.js

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlinx.js.JsPlainObject

@OptIn(ExperimentalJsExport::class)
@JsExport
@JsPlainObject
public external interface JsPrayerTimesOptions {
    public val lat: Double
    public val lng: Double
    public val date: String
    public val method: String?
    public val madhab: String?
    public val highLatitudeRule: String?
    public val timezoneOffset: Double?
    public val elevationMeters: Double?
    public val temperatureC: Double?
    public val pressureMbar: Double?
    public val roundingStrategy: String?
}

@OptIn(ExperimentalJsExport::class)
@JsExport
@JsPlainObject
public external interface JsQiblaOptions {
    public val lat: Double
    public val lng: Double
}
