package com.tauqeet.library.internal

import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

internal fun sind(x: Double): Double {
    return sin(degreesToRadians(x))
}

internal fun cosd(x: Double): Double {
    return cos(degreesToRadians(x))
}

internal fun tand(x: Double): Double {
    return tan(degreesToRadians(x))
}

internal fun asind(x: Double): Double {
    return radiansToDegrees(asin(x.coerceIn(-1.0, 1.0)))
}

internal fun acosd(x: Double): Double {
    return radiansToDegrees(acos(x.coerceIn(-1.0, 1.0)))
}

internal fun atand(x: Double): Double {
    return radiansToDegrees(atan(x))
}

internal fun atand2(x: Double, y: Double): Double {
    return radiansToDegrees(atan2(x, y))
}

internal fun ahavd(x: Double): Double {
    return radiansToDegrees(2.0 * asin(sqrt(x.coerceIn(0.0, 1.0))))
}
