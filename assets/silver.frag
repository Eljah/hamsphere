#ifdef GL_ES
precision highp float;
#endif
varying vec2 uv;
void main(){
    vec2 dist=min(uv,1.-uv);
    float edge=min(dist.x,dist.y);
    float bevel=1.-smoothstep(.002,.011,edge);
    float line=1.-smoothstep(.0005,.0016,abs(edge-.015));
    float glint=1.-smoothstep(.002,.023,abs(uv.x-uv.y*.53-.71));
    gl_FragColor=vec4(.73,.92,1.,.044+.22*bevel+.26*line+.064*glint);
}
