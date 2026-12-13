package com.heyyo.swing.ui
import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import com.heyyo.swing.input.InputSnapshot
import java.util.concurrent.atomic.AtomicReference
class GameSurfaceView(context:Context):GLSurfaceView(context){
 private val input=AtomicReference(InputSnapshot());private var left=-1;private var right=-1;private var look=-1
 private var lx=0f;private var ly=0f;private var rx=0f;private var ry=0f;private var yaw=0f;private var pitch=0f;private var px=0f;private var py=0f
 init{setEGLContextClientVersion(3);setRenderer(GameRenderer(input));renderMode=RENDERMODE_CONTINUOUSLY}
 override fun onTouchEvent(e:MotionEvent):Boolean{
  when(e.actionMasked){
   MotionEvent.ACTION_DOWN,MotionEvent.ACTION_POINTER_DOWN->{val n=e.actionIndex;val id=e.getPointerId(n);val x=e.getX(n);when{x<width*.32f&&left<0->left=id;x>width*.68f&&right<0->right=id;look<0->{look=id;px=x;py=e.getY(n)}}}
   MotionEvent.ACTION_MOVE->for(n in 0 until e.pointerCount){val id=e.getPointerId(n);val x=e.getX(n);val y=e.getY(n);if(id==left){lx=((x/width-.16f)/.16f).coerceIn(-1f,1f);ly=((.82f-y/height)/.3f).coerceIn(-1f,1f)};if(id==right){rx=((x/width-.84f)/.16f).coerceIn(-1f,1f);ry=((.82f-y/height)/.3f).coerceIn(-1f,1f)};if(id==look){yaw-=(x-px)*.0035f;pitch=(pitch-(y-py)*.003f).coerceIn(-1.45f,1.45f);px=x;py=y}}
   MotionEvent.ACTION_POINTER_UP,MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL->{val id=if(e.actionMasked==MotionEvent.ACTION_CANCEL)-2 else e.getPointerId(e.actionIndex);if(id==-2||id==left){left=-1;lx=0f;ly=0f};if(id==-2||id==right){right=-1;rx=0f;ry=0f};if(id==-2||id==look)look=-1}
  }
  input.set(InputSnapshot(lx,ly,rx,ry,yaw,pitch,left>=0,right>=0));return true
 }
}