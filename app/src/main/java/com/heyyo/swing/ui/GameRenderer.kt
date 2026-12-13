package com.heyyo.swing.ui
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import com.heyyo.swing.input.InputSnapshot
import com.heyyo.swing.physics.LocomotionWorld
import com.heyyo.swing.physics.PhysicsConfig
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
class GameRenderer(private val input:AtomicReference<InputSnapshot>):GLSurfaceView.Renderer{
 private val world=LocomotionWorld();private var last=0L;private var acc=0f;private var program=0;private lateinit var vertices:java.nio.FloatBuffer
 override fun onSurfaceCreated(gl:GL10?,config:EGLConfig?){
  GLES30.glClearColor(.10f,.12f,.17f,1f)
  val v=shader(GLES30.GL_VERTEX_SHADER,"#version 300 es\nlayout(location=0) in vec3 p;void main(){gl_Position=vec4(p,1.0);}")
  val f=shader(GLES30.GL_FRAGMENT_SHADER,"#version 300 es\nprecision mediump float;out vec4 c;void main(){c=vec4(.98,.62,.18,1.0);}")
  program=GLES30.glCreateProgram();GLES30.glAttachShader(program,v);GLES30.glAttachShader(program,f);GLES30.glLinkProgram(program)
  val a=floatArrayOf(-.15f,-.12f,0f,.15f,-.12f,0f,0f,.15f,0f);vertices=ByteBuffer.allocateDirect(a.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply{put(a);position(0)}
 }
 private fun shader(type:Int,src:String):Int{val s=GLES30.glCreateShader(type);GLES30.glShaderSource(s,src);GLES30.glCompileShader(s);val ok=IntArray(1);GLES30.glGetShaderiv(s,GLES30.GL_COMPILE_STATUS,ok,0);check(ok[0]==GLES30.GL_TRUE){GLES30.glGetShaderInfoLog(s)};return s}
 override fun onSurfaceChanged(gl:GL10?,w:Int,h:Int){GLES30.glViewport(0,0,w,h)}
 override fun onDrawFrame(gl:GL10?){val now=System.nanoTime();if(last==0L)last=now;acc+=((now-last)/1e9f).coerceIn(0f,PhysicsConfig.MAX_FRAME_DT);last=now;val i=input.get();var steps=0;while(acc>=PhysicsConfig.FIXED_DT&&steps<PhysicsConfig.MAX_STEPS){world.fixedUpdate(PhysicsConfig.FIXED_DT,i);acc-=PhysicsConfig.FIXED_DT;steps++};if(steps==PhysicsConfig.MAX_STEPS)acc=0f
  GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT);GLES30.glUseProgram(program);vertices.position(0);GLES30.glEnableVertexAttribArray(0);GLES30.glVertexAttribPointer(0,3,GLES30.GL_FLOAT,false,0,vertices);GLES30.glDrawArrays(GLES30.GL_TRIANGLES,0,3);GLES30.glDisableVertexAttribArray(0)
 }
}