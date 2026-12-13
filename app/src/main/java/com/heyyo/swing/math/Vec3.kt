package com.heyyo.swing.math

import kotlin.math.sqrt

/**
 * Mutable 3D vector. Components use metres for positions and unitless values for directions.
 * Mutating methods return this instance to allow allocation-free physics code.
 */
data class Vec3(var x: Float = 0f, var y: Float = 0f, var z: Float = 0f) {
    fun set(a: Float, b: Float, c: Float): Vec3 { x = a; y = b; z = c; return this }
    fun set(v: Vec3): Vec3 = set(v.x, v.y, v.z)
    fun add(v: Vec3): Vec3 { x += v.x; y += v.y; z += v.z; return this }
    fun subtract(v: Vec3): Vec3 { x -= v.x; y -= v.y; z -= v.z; return this }
    fun scale(s: Float): Vec3 { x *= s; y *= s; z *= s; return this }
    fun dot(v: Vec3): Float = x * v.x + y * v.y + z * v.z
    fun lengthSquared(): Float = dot(this)
    fun length(): Float = sqrt(lengthSquared())

    /** Normalizes in place. A near-zero vector remains zero and never produces NaN. */
    fun normalize(epsilon: Float = 1e-8f): Vec3 {
        val len2 = lengthSquared()
        if (len2 > epsilon * epsilon) scale(1f / sqrt(len2))
        return this
    }

    fun copyVec(): Vec3 = Vec3(x, y, z)

    companion object {
        fun subtract(a: Vec3, b: Vec3): Vec3 = Vec3(a.x - b.x, a.y - b.y, a.z - b.z)
    }
}
