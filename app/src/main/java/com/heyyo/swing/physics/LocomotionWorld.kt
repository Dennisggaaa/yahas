package com.heyyo.swing.physics
import com.heyyo.swing.input.InputSnapshot
import com.heyyo.swing.math.Vec3
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
data class HandState(val position:Vec3=Vec3(),val target:Vec3=Vec3(),val previous:Vec3=Vec3(),var contact:Boolean=false)
class LocomotionWorld{
 val position=Vec3(0f,1.2f,0f);val velocity=Vec3();val left=HandState();val right=HandState()
 var yaw=0f;var pitch=0f
 init{reset()}
 fun reset(){position.set(0f,1.2f,0f);velocity.set(0f,0f,0f);left.position.set(-.3f,1f,-.4f);right.position.set(.3f,1f,-.4f);left.target.set(left.position);right.target.set(right.position);left.contact=false;right.contact=false}
 fun fixedUpdate(dt:Float,i:InputSnapshot){
  yaw=i.yaw;pitch=i.pitch.coerceIn(-1.45f,1.45f)
  hand(left,i.leftX,i.leftY,i.leftActive,-.22f);hand(right,i.rightX,i.rightY,i.rightActive,.22f)
  val count=(if(left.contact)1 else 0)+(if(right.contact)1 else 0)
  if(count>0){val d=Vec3();if(left.contact)d.add(Vec3.subtract(left.previous,left.target));if(right.contact)d.add(Vec3.subtract(right.previous,right.target));position.add(d.scale(1f/count));velocity.set(0f,0f,0f)}
  else{velocity.y-=PhysicsConfig.GRAVITY*dt;velocity.scale(max(0f,1f-PhysicsConfig.AIR_DRAG*dt));val v=velocity.length();if(v>PhysicsConfig.MAX_SPEED)velocity.scale(PhysicsConfig.MAX_SPEED/v);position.add(velocity.copyVec().scale(dt))}
  val floor=PhysicsConfig.BODY_HEIGHT*.5f;if(position.y<floor){position.y=floor;if(velocity.y<0f)velocity.y=0f}
 }
 private fun hand(h:HandState,nx:Float,ny:Float,active:Boolean,sx:Float){
  h.previous.set(h.target);val r=min(1f,sqrt(nx*nx+ny*ny));val f=sqrt(max(0f,1f-r*r));val reach=PhysicsConfig.REST_REACH+(PhysicsConfig.MAX_ARM_LENGTH-PhysicsConfig.REST_REACH)*r
  val x=if(active)nx else 0f;val y=if(active)ny else 0f;val z=if(active)-f else -1f;val len=sqrt(x*x+y*y+z*z).coerceAtLeast(1e-6f)
  val lx=x/len*reach;val ly=y/len*reach;val lz=z/len*reach;val c=kotlin.math.cos(yaw);val s=kotlin.math.sin(yaw);val sy=position.y+PhysicsConfig.HEAD_OFFSET_Y-.22f
  h.target.set(position.x+sx+lx*c+lz*s,sy+ly,position.z-lx*s+lz*c)
  val arm=Vec3.subtract(h.target,Vec3(position.x+sx,sy,position.z));val length=arm.length()
  if(length>PhysicsConfig.MAX_ARM_LENGTH){arm.scale(PhysicsConfig.MAX_ARM_LENGTH/length);h.target.set(position.x+sx+arm.x,sy+arm.y,position.z+arm.z)}
  // Prototype approximation only: full swept collision queries remain a required milestone.
  h.contact=active&&h.target.y<=PhysicsConfig.HAND_RADIUS
  if(h.contact)h.position.set(h.target.x,PhysicsConfig.HAND_RADIUS,h.target.z)else h.position.set(h.target)
 }
}