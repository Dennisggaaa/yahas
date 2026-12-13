package com.heyyo.swing
import com.heyyo.swing.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Test
class Vec3Test{@Test fun normalize(){val v=Vec3(3f,4f,0f);v.normalize();assertEquals(1f,v.length(),1e-5f)}}