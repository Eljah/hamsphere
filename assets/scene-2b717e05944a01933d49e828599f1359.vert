attribute vec3 a_position;
attribute vec3 a_normal;
attribute vec4 a_color;
uniform mat4 u_mvp;
uniform mat4 u_sun;
varying vec3 P,N,S;
varying vec4 C;
void main(){
 P=a_position; N=a_normal; C=a_color;
 S=(u_sun*vec4(P,1.0)).xyz*.5+.5;
 gl_Position=u_mvp*vec4(P,1.0);
}
