package com.heyyo.swing.math
import kotlin.math.sqrt
data class Vec3(var x:Float=0f,var y:Float=0f,var z:Float=0f){
 fun set(a:Float,b:Float,c:Float):Vec3{x=a;y=b;z=c;return this}
 fun set(v:Vec3)=set(v.x,v.y,v.z)
 fun add(v:Vec3):Vec3{x+=v.x;y+=v.y;z+=v.z;return this}
 fun scale(s:Float):Vec3{x*=s;y*=s;z*=s;return this}
 fun dot(v:Vec3)=x*v.x+y*v.y+z*v.z
 fun length()=sqrt(dot(this))
 fun copyVec()=Vec3(x,y,z)
 companion object{fun subtract(a:Vec3,b:Vec3)=Vec3(a.x-b.x,a.y-b.y,a.z-b.z)}
}