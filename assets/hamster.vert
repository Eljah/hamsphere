attribute vec3 a_position;
attribute vec3 a_normal;
attribute vec2 a_texCoord0;
uniform mat4 u_mvp,u_body;
uniform vec3 u_left,u_right;
uniform vec4 u_pose;
varying vec2 v_uv;
varying vec3 v_p,v_n;

mat2 rot(float a){
    float c=cos(a),s=sin(a);
    return mat2(c,s,-s,c);
}

void main(){
    vec3 p=a_position,n=a_normal;
    float side=sign(p.x);
    float head=smoothstep(-.12,.22,p.y);
    // Soft shoulder weights stop at the cheeks, well above the two wrists.
    float wrist=smoothstep(.48,.655,p.z)*(1.-smoothstep(.055,.192,abs(p.y+.23)))
                *smoothstep(.018,.087,abs(p.x))*(1.-smoothstep(.215,.51,abs(p.x)));
    vec3 reach=p.x>0.?u_left:u_right;
    p+=wrist*reach;
    float leg=1.-smoothstep(-.91,-.71,p.y);
    p.z+=leg*side*.075*u_pose.w;
    p.y+=leg*.095*max(0.,side*u_pose.w);
    p.y+=.014*u_pose.z*(1.-leg);
    p.z-=.22;
    // Rotate the head around the neck. A negative X rotation looks upward.
    mat2 nod=rot(-head*(.60*u_pose.x+.024*u_pose.z));
    mat2 lean=rot(head*.57*u_pose.y);
    p.yz=nod*p.yz;
    p.xy=lean*p.xy;
    n.yz=nod*n.yz;
    n.xy=lean*n.xy;
    p.y-=.085;
    v_uv=a_texCoord0;
    v_n=mat3(u_body)*n;
    v_p=(u_body*vec4(p,1.)).xyz;
    gl_Position=u_mvp*vec4(p,1.);
}
