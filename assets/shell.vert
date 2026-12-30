attribute vec2 a_position;
varying vec2 v_ndc;
void main(){v_ndc=a_position;gl_Position=vec4(a_position,0.,1.);}
