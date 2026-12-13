package com.heyyo.swing.ui

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import com.heyyo.swing.input.InputSnapshot
import com.heyyo.swing.physics.LocomotionWorld
import com.heyyo.swing.physics.PhysicsConfig
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Procedural GLES 3 renderer for the HeyYo Swing training arena.
 * All geometry is generated locally; no network or third-party assets are required.
 */
class GameRenderer(private val input: AtomicReference<InputSnapshot>) : GLSurfaceView.Renderer {
    private val world = LocomotionWorld()
    private var lastFrame = 0L
    private var accumulator = 0f
    private var program = 0
    private var mvpLocation = 0
    private lateinit var mesh: FloatBuffer
    private var vertexCount = 0
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val vp = FloatArray(16)
    private val mvp = FloatArray(16)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.035f, 0.055f, 0.085f, 1f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glCullFace(GLES30.GL_BACK)
        val vertex = shader(GLES30.GL_VERTEX_SHADER, """
            #version 300 es
            layout(location=0) in vec3 aPosition;
            layout(location=1) in vec3 aColor;
            uniform mat4 uMvp;
            out vec3 vColor;
            void main(){ gl_Position=uMvp*vec4(aPosition,1.0); vColor=aColor; }
        """.trimIndent())
        val fragment = shader(GLES30.GL_FRAGMENT_SHADER, """
            #version 300 es
            precision mediump float;
            in vec3 vColor;
            out vec4 fragColor;
            void main(){ fragColor=vec4(vColor,1.0); }
        """.trimIndent())
        program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, vertex)
        GLES30.glAttachShader(program, fragment)
        GLES30.glBindAttribLocation(program, 0, "aPosition")
        GLES30.glBindAttribLocation(program, 1, "aColor")
        GLES30.glLinkProgram(program)
        val status = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, status, 0)
        check(status[0] == GLES30.GL_TRUE) { GLES30.glGetProgramInfoLog(program) }
        GLES30.glDeleteShader(vertex)
        GLES30.glDeleteShader(fragment)
        mvpLocation = GLES30.glGetUniformLocation(program, "uMvp")
        buildArena()
    }

    private fun shader(type: Int, source: String): Int {
        val id = GLES30.glCreateShader(type)
        GLES30.glShaderSource(id, source)
        GLES30.glCompileShader(id)
        val status = IntArray(1)
        GLES30.glGetShaderiv(id, GLES30.GL_COMPILE_STATUS, status, 0)
        check(status[0] == GLES30.GL_TRUE) { GLES30.glGetShaderInfoLog(id) }
        return id
    }

    private fun buildArena() {
        val data = ArrayList<Float>(18000)
        fun vertex(x: Float, y: Float, z: Float, c: FloatArray) {
            data.add(x); data.add(y); data.add(z)
            data.add(c[0]); data.add(c[1]); data.add(c[2])
        }
        fun quad(a: FloatArray, b: FloatArray, c: FloatArray, d: FloatArray, color: FloatArray) {
            vertex(a[0],a[1],a[2],color); vertex(b[0],b[1],b[2],color); vertex(c[0],c[1],c[2],color)
            vertex(a[0],a[1],a[2],color); vertex(c[0],c[1],c[2],color); vertex(d[0],d[1],d[2],color)
        }
        fun box(cx: Float, cy: Float, cz: Float, sx: Float, sy: Float, sz: Float, color: FloatArray) {
            val x0=cx-sx/2; val x1=cx+sx/2; val y0=cy-sy/2; val y1=cy+sy/2
            val z0=cz-sz/2; val z1=cz+sz/2
            quad(floatArrayOf(x0,y1,z0),floatArrayOf(x1,y1,z0),floatArrayOf(x1,y1,z1),floatArrayOf(x0,y1,z1),color)
            quad(floatArrayOf(x0,y0,z1),floatArrayOf(x1,y0,z1),floatArrayOf(x1,y0,z0),floatArrayOf(x0,y0,z0),color)
            quad(floatArrayOf(x0,y0,z1),floatArrayOf(x0,y1,z1),floatArrayOf(x0,y1,z0),floatArrayOf(x0,y0,z0),color)
            quad(floatArrayOf(x1,y0,z0),floatArrayOf(x1,y1,z0),floatArrayOf(x1,y1,z1),floatArrayOf(x1,y0,z1),color)
            quad(floatArrayOf(x0,y0,z1),floatArrayOf(x0,y1,z1),floatArrayOf(x1,y1,z1),floatArrayOf(x1,y0,z1),color)
            quad(floatArrayOf(x1,y0,z0),floatArrayOf(x1,y1,z0),floatArrayOf(x0,y1,z0),floatArrayOf(x0,y0,z0),color)
        }
        val floor = floatArrayOf(.12f,.19f,.24f)
        val grid = floatArrayOf(.17f,.27f,.31f)
        val amber = floatArrayOf(.96f,.49f,.16f)
        val teal = floatArrayOf(.12f,.68f,.65f)
        val blue = floatArrayOf(.22f,.39f,.72f)
        box(0f,-.18f,0f,42f,.35f,42f,floor)
        // Large raised platforms form a traversable starter training course.
        box(0f,.45f,-3.2f,4.5f,.55f,2.8f,teal)
        box(-3.1f,1.25f,-5.6f,2.4f,.45f,2.4f,blue)
        box(2.9f,1.65f,-6.5f,2.6f,.45f,2.6f,amber)
        box(0f,2.55f,-9.3f,3.8f,.5f,2.8f,teal)
        box(-5.2f,.85f,-2.0f,1.2f,1.7f,5.2f,blue)
        box(5.2f,1.05f,-3.0f,1.2f,2.1f,5.2f,amber)
        // Low obstacle blocks, stepping stones and a distant landmark tower.
        for (n in 0..5) box(-4.5f+n*1.8f,.32f,-10.5f-(n%2)*1.1f,1.1f,.65f,1.1f,if(n%2==0) amber else teal)
        box(0f,1.8f,-14f,1.8f,3.6f,1.8f,blue)
        box(0f,3.75f,-14f,2.5f,.35f,2.5f,amber)
        val array = data.toFloatArray()
        mesh = ByteBuffer.allocateDirect(array.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        mesh.put(array).position(0)
        vertexCount = array.size / 6
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        perspective(projection, 68f, width.toFloat() / height.coerceAtLeast(1), .05f, 100f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        if (lastFrame == 0L) lastFrame = now
        accumulator += ((now-lastFrame)/1_000_000_000f).coerceIn(0f, PhysicsConfig.MAX_FRAME_DT)
        lastFrame = now
        val snapshot = input.get()
        var steps = 0
        while (accumulator >= PhysicsConfig.FIXED_DT && steps < PhysicsConfig.MAX_STEPS) {
            world.fixedUpdate(PhysicsConfig.FIXED_DT, snapshot)
            accumulator -= PhysicsConfig.FIXED_DT
            steps++
        }
        if (steps == PhysicsConfig.MAX_STEPS) accumulator = 0f

        val yaw = world.yaw
        val pitch = world.pitch
        val eyeX = world.position.x
        val eyeY = world.position.y + .45f
        val eyeZ = world.position.z
        val fx = -sin(yaw) * cos(pitch)
        val fy = sin(pitch)
        val fz = -cos(yaw) * cos(pitch)
        lookAt(view, eyeX, eyeY, eyeZ, eyeX+fx, eyeY+fy, eyeZ+fz, 0f,1f,0f)
        multiply(vp, projection, view)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        GLES30.glUseProgram(program)
        GLES30.glUniformMatrix4fv(mvpLocation, 1, false, vp, 0)
        mesh.position(0)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(0,3,GLES30.GL_FLOAT,false,24,mesh)
        mesh.position(3)
        GLES30.glVertexAttribPointer(1,3,GLES30.GL_FLOAT,false,24,mesh)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,vertexCount)
        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDisableVertexAttribArray(1)
    }

    private fun perspective(out: FloatArray, fov: Float, aspect: Float, near: Float, far: Float) {
        out.fill(0f)
        val f = 1f / tan(Math.toRadians((fov/2).toDouble())).toFloat()
        out[0]=f/aspect; out[5]=f; out[10]=(far+near)/(near-far)
        out[11]=-1f; out[14]=(2f*far*near)/(near-far)
    }

    private fun lookAt(out: FloatArray, ex: Float, ey: Float, ez: Float, cx: Float, cy: Float, cz: Float, ux: Float, uy: Float, uz: Float) {
        var fx=cx-ex; var fy=cy-ey; var fz=cz-ez
        var len=kotlin.math.sqrt(fx*fx+fy*fy+fz*fz).coerceAtLeast(1e-6f); fx/=len; fy/=len; fz/=len
        var sx=fy*uz-fz*uy; var sy=fz*ux-fx*uz; var sz=fx*uy-fy*ux
        len=kotlin.math.sqrt(sx*sx+sy*sy+sz*sz).coerceAtLeast(1e-6f); sx/=len; sy/=len; sz/=len
        val vx=sy*fz-sz*fy; val vy=sz*fx-sx*fz; val vz=sx*fy-sy*fx
        out[0]=sx; out[1]=vx; out[2]=-fx; out[3]=0f
        out[4]=sy; out[5]=vy; out[6]=-fy; out[7]=0f
        out[8]=sz; out[9]=vz; out[10]=-fz; out[11]=0f
        out[12]=-(sx*ex+sy*ey+sz*ez); out[13]=-(vx*ex+vy*ey+vz*ez); out[14]=fx*ex+fy*ey+fz*ez; out[15]=1f
    }

    private fun multiply(out: FloatArray, a: FloatArray, b: FloatArray) {
        for (col in 0..3) for (row in 0..3) {
            out[col*4+row]=a[row]*b[col*4]+a[4+row]*b[col*4+1]+a[8+row]*b[col*4+2]+a[12+row]*b[col*4+3]
        }
    }
}
