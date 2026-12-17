package com.example.game.engine3d

import android.opengl.Matrix
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object Math3D {
    fun setIdentity(m: FloatArray) = Matrix.setIdentityM(m, 0)

    fun multiplyMM(out: FloatArray, a: FloatArray, b: FloatArray) =
        Matrix.multiplyMM(out, 0, a, 0, b, 0)

    fun translate(m: FloatArray, x: Float, y: Float, z: Float) =
        Matrix.translateM(m, 0, x, y, z)

    fun rotate(m: FloatArray, deg: Float, x: Float, y: Float, z: Float) {
        if (deg != 0f) Matrix.rotateM(m, 0, deg, x, y, z)
    }

    fun scale(m: FloatArray, x: Float, y: Float, z: Float) =
        Matrix.scaleM(m, 0, x, y, z)

    fun perspective(m: FloatArray, fovY: Float, aspect: Float, near: Float, far: Float) =
        Matrix.perspectiveM(m, 0, fovY, aspect, near, far)

    fun lookAt(
        m: FloatArray,
        eyeX: Float, eyeY: Float, eyeZ: Float,
        centerX: Float, centerY: Float, centerZ: Float,
        upX: Float = 0f, upY: Float = 1f, upZ: Float = 0f
    ) = Matrix.setLookAtM(m, 0, eyeX, eyeY, eyeZ, centerX, centerY, centerZ, upX, upY, upZ)

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)

    fun lerpAngleDeg(a: Float, b: Float, t: Float): Float {
        var diff = ((b - a + 180f) % 360f)
        if (diff < 0f) diff += 360f
        diff -= 180f
        return a + diff * t.coerceIn(0f, 1f)
    }

    fun distXZ(ax: Float, az: Float, bx: Float, bz: Float): Float {
        val dx = bx - ax
        val dz = bz - az
        return sqrt(dx * dx + dz * dz)
    }

    fun angleDegTo(ax: Float, az: Float, bx: Float, bz: Float): Float {
        return Math.toDegrees(kotlin.math.atan2((bx - ax).toDouble(), (bz - az).toDouble())).toFloat()
    }

    fun sinDeg(deg: Float): Float = sin(Math.toRadians(deg.toDouble())).toFloat()
    fun cosDeg(deg: Float): Float = cos(Math.toRadians(deg.toDouble())).toFloat()

    fun hexToRgba(hex: Long, alphaOverride: Float? = null): FloatArray {
        val a = alphaOverride ?: (((hex shr 24) and 0xFF) / 255f).let { if (it <= 0f) 1f else it }
        val r = ((hex shr 16) and 0xFF) / 255f
        val g = ((hex shr 8) and 0xFF) / 255f
        val b = (hex and 0xFF) / 255f
        return floatArrayOf(r, g, b, a)
    }
}
