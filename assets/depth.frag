#ifdef GL_ES
precision highp float;
#endif
varying vec4 C;
varying vec3 P;
void main(){
 if(abs(C.a*255.0-40.0)<2.0 || P.x< -3.8)discard;
 float d=gl_FragCoord.z;
 gl_FragColor=vec4(floor(d*255.0)/255.0,fract(d*255.0),0.,1.);
}
