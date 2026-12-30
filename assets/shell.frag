#ifdef GL_ES
precision highp float;
#endif
varying vec2 v_ndc;
uniform mat4 u_ray;
uniform mat4 u_ball;
uniform float u_free;
float stripe(float a,float w){return 1.-smoothstep(w,w+.002,abs(a));}
void main(){
 vec3 ray=normalize((u_ray*vec4(v_ndc,1.,1.)).xyz);
 vec3 q=mat3(u_ball)*ray;
 float rad=length(v_ndc*vec2(.85,1.));
 float edge=smoothstep(.59,1.34,rad);
 float band=abs(q.x)-.653;
 float seam=stripe(band,.006)+stripe(band-.022,.002);
 float hatch=stripe(q.y-.521,.004)+.73*stripe(q.y-.54,.003);
 float rib=stripe(band+.009,.004)+stripe(q.y-.514,.003);
 float angle=atan(q.z,q.y)*3.81971863;
 float vent=length(vec2((abs(q.x)-.726)*1.6,(fract(angle)-.5)*.122));
 float slot=stripe(vent-.019,.0028)*.7;
 float wide=smoothstep(.48,.97,abs(q.x));
 float gloss=.20*pow(max(0.,dot(ray,normalize(vec3(-.86,.64,-.67)))),48.);
 gloss+=.13*pow(max(0.,dot(ray,normalize(vec3(.76,.51,-.76)))),85.);
 float glare=gloss+.19*seam+.158*hatch+.32*slot+.05*wide;
 float dark=.175*rib+.14*edge;
 if(u_free>.5){gl_FragColor=vec4(.09,.05,.06,.085*edge);return;}
 vec3 col=mix(vec3(.065,.145,.18),vec3(.85,.97,1.),glare/(glare+dark+.001));
 gl_FragColor=vec4(col,clamp(.022+dark+glare,0.,.46));
}
