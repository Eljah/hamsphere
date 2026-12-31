#ifdef GL_ES
precision highp float;
#endif
uniform vec3 u_eye;
uniform mat4 u_ball;
varying vec3 P;
float stripe(float a,float w){return 1.-smoothstep(w,w+.008,abs(a));}
void main(){
    vec3 n=normalize(P),v=normalize(u_eye-P);
    float face=dot(n,v);
    if(face<0.)discard;
    vec3 q=mat3(u_ball)*n;
    float seam=abs(q.x)-.653;
    float rim=pow(1.-min(1.,face),2.4);
    float slots=length(vec2((abs(q.x)-.726)*1.6,(fract(atan(q.z,q.y)*3.81971863)-.5)*.122));
    float dark=.25*stripe(seam+.014,.006)+.22*stripe(q.y-.51,.004)+.23*stripe(slots-.019,.004);
    float rib=.45*stripe(seam,.007)+.29*stripe(seam-.025,.003)+.22*stripe(q.y-.521,.005);
    vec3 r=reflect(-v,n);
    float window=smoothstep(.46,.54,r.y)*(1.-smoothstep(.76,.82,r.y))
                 *smoothstep(.42,.47,abs(r.z))*(1.-smoothstep(.73,.79,abs(r.z)))*step(.0,r.x);
    float light=.032+.85*rim+rib+.32*window+.49*pow(max(0.,dot(r,normalize(vec3(-.5,.78,-.42)))),44.);
    gl_FragColor=vec4(mix(vec3(.10,.25,.30),vec3(.83,.95,1.),light/(dark+light)),min(.91,dark+light));
}
