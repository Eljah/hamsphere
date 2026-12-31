#ifdef GL_ES
precision highp float;
#endif
varying vec2 v_uv;
varying vec3 v_p,v_n;
uniform vec3 u_eye;
uniform sampler2D u_coat;
void main(){
    vec3 n=normalize(v_n),v=normalize(u_eye-v_p);
    vec3 fur=texture2D(u_coat,v_uv).rgb;
    vec3 l=normalize(vec3(.46,.74,-.52));
    float rim=pow(1.-clamp(dot(n,v),0.,1.),3.);
    float key=max(dot(n,l),0.);
    float gloss=1.-smoothstep(.06,.26,max(fur.r,fur.g));
    vec3 col=fur*(vec3(.83,.82,.82)+.12*n.y+vec3(.31,.27,.22)*key);
    col+=vec3(.21,.16,.09)*rim*(1.-gloss);
    col+=gloss*.84*pow(max(0.,dot(n,normalize(v+l))),70.);
    gl_FragColor=vec4(col,1.);
}
