#ifdef GL_ES
precision highp float;
#endif
varying vec3 P,N,S;
varying vec4 C;
uniform vec3 u_eye, u_pet, u_toy;
uniform sampler2D u_depth;
uniform sampler2D u_noise;
uniform float u_flash, u_hands;
#ifdef MIRROR_PASS
uniform vec4 u_player;
#endif
float noise(vec2 v){return texture2D(u_noise,v/128.).r;}
float compareZ(vec2 off){
 vec2 d=texture2D(u_depth,S.xy+off/1536.).rg;
 return smoothstep(-.00015,.00015,d.x+d.y/255.-S.z+.00085);
}
float wood(vec2 uv){
 float n=noise(uv*vec2(2.,14.))-.5;
 float rings=sin(uv.y*502.+3.*n+1.45*sin(37.*uv.y+uv.x*4.));
 return .975+.095*n+.025*rings+.155*(noise(uv*vec2(8.,274.))-.5);
}
void main(){
#ifdef MIRROR_PASS
 if(P.x>=u_player.w)discard;
#endif
 vec3 n=normalize(N),v=normalize(u_eye-P);
 if(dot(n,v)<0.)n=-n;
 vec3 base=C.rgb;
 float mat=floor(C.a*255./8.+.5)-1.;
 vec3 an=abs(n);
 vec2 uv=an.y>.64?P.xz:(an.x>.71?P.zy:P.xy);
 float shiny=.025;
 if(mat==7.){
   vec2 f=P.xz*vec2(.96,7.);
   float row=floor(f.y);
   f.x+=fract(row*.618);
   float id=noise(floor(f)+.5);
   vec2 a=abs(fract(f)-.5);
   float crack=min((.5-a.x),(.5-a.y)/7.);
   base*=wood(P.xz+id*27.)*(.84+.26*id)*(.57+.43*smoothstep(.00025,.00195,crack));
   shiny=.12;
 }else if(mat==1.)base*=wood(uv);
 else if(mat==2.){
   base*=.925+.14*noise(uv*390.)+.035*sin(uv.y*925.)*sin(uv.x*1120.);
 }else if(mat==3.)shiny=.7;
 else if(mat==4.){gl_FragColor=vec4(base*1.13,1.);return;}
 else if(mat==5.){
   vec2 o=abs(fract(uv*vec2(4.,2.8))-.5);
   float band=abs(o.x+o.y-.41);
   base*=.965+.048*noise(uv*175.)-.07*(1.-smoothstep(.005,.021,band))-.1*(1.-smoothstep(.0,.075,length(o)));
 }else if(mat==6.){
   vec2 a=abs(fract(uv*4.)-.5);base*=.98-.18*smoothstep(.486,.498,max(a.x,a.y));shiny=.2;
 }else if(mat==8.){
   base*=.905+.17*noise(uv*vec2(1100.,243.))+.10*pow(1.-max(0.,dot(n,v)),2.);
 }
 vec3 l=normalize(vec3(-5.,3.65,-2.));
 float shade=.25*(compareZ(vec2(.5,.5))+compareZ(vec2(.5,-.5))+compareZ(vec2(-.5,.5))+compareZ(vec2(-.5,-.5)));
 float diff=max(dot(n,l),0.);
 float hemi=.53+.18*n.y-.085*n.x;
 float ao=.80+.2*smoothstep(.0,.37,P.y);
 if(an.y>.7&&P.y<.05)ao=.78+.22*smoothstep(.0,.65,min(3.25-abs(P.x),3.75-abs(P.z)));
 vec3 light=vec3(1.07,1.035,1.02)*hemi*ao;
 light+=vec3(.36,.263,.165)*max(dot(n,normalize(vec3(.1,2.56,0.)-P)),0.)/(1.+.11*dot(P.xz,P.xz));
 light+=vec3(.90,.79,.58)*diff*shade;
 light+=vec3(.10,.13,.18)*max(0.,-n.x);
 vec3 col=base*light;
 col+=vec3(1.,.86,.65)*shiny*pow(max(dot(n,normalize(l+v)),0.),26.)*(.4+.85*shade);
 if(mat==3.)col+=shiny*vec3(.38,.36,.3)*pow(1.-max(0.,dot(n,v)),2.);
 if(P.y<.06){
#ifdef MIRROR_PASS
    vec2 ham=(P.xz-u_player.xz)*vec2(8.,9.);
    col*=1.-.59*exp(-dot(ham,ham))*clamp(1.25-2.*u_player.y,0.,1.);
#endif
    vec2 r=(P.xz-u_pet.xz)*vec2(5.7,3.95);
    col*=1.-.49*exp(-dot(r,r))*clamp(1.-u_pet.y,0.,1.);
    vec2 foot=(P.xz-u_toy.xz)*vec2(8.,9.);
    col*=1.-.72*exp(-dot(foot,foot));
    vec2 softShadow=foot-vec2(.79,.29);
    col*=1.-.34*exp(-dot(softShadow,softShadow)*.66);
 }
 if(u_hands>.5)col=base*(.88+.3*diff+.12*n.y);
 col=mix(col,vec3(1.,.854,.65),.026*length(P-u_eye));
 col=clamp((col-.43)*1.11+.43,0.,1.);
 gl_FragColor=vec4(mix(col,vec3(1.,.90,.73),u_flash),1.);
}
