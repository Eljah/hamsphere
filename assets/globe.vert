attribute vec3 a_position;
uniform mat4 u_mvp;
varying vec3 P;
void main(){
    P=a_position;
    gl_Position=u_mvp*vec4(P,1.);
}
