package com.heyyo.swing

import com.heyyo.swing.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Vec3Test {
    @Test fun normalizeProducesUnitLength() {
        val v = Vec3(3f, 4f, 0f).normalize()
        assertEquals(1f, v.length(), 1e-5f)
        assertEquals(0.6f, v.x, 1e-5f)
        assertEquals(0.8f, v.y, 1e-5f)
    }

    @Test fun normalizeZeroVectorStaysFinite() {
        val v = Vec3().normalize()
        assertEquals(0f, v.length(), 0f)
        assertTrue(v.x.isFinite() && v.y.isFinite() && v.z.isFinite())
    }

    @Test fun normalizeTinyVectorDoesNotAmplifyNoise() {
        val v = Vec3(1e-10f, 0f, 0f).normalize()
        assertEquals(1e-10f, v.x, 0f)
    }

    @Test fun subtractDoesNotMutateInputs() {
        val a = Vec3(4f, 5f, 6f)
        val b = Vec3(1f, 2f, 3f)
        val result = Vec3.subtract(a, b)
        assertEquals(Vec3(4f, 5f, 6f), a)
        assertEquals(Vec3(1f, 2f, 3f), b)
        assertEquals(Vec3(3f, 3f, 3f), result)
    }
}
