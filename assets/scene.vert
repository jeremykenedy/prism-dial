attribute vec3 point, normal, surface;
uniform vec2 resolution;
uniform float t;
varying highp vec3 pos, n, mat;
varying highp vec2 screen;
varying highp float light;
void main(){
    float aspect=resolution.x/resolution.y;
    float a=.53*sin(.32*t+.76), b=.24*cos(.44*t), c=.105*sin(.48*t-.7);
    mat3 rot=mat3(cos(a),0.,-sin(a),0.,1.,0.,sin(a),0.,cos(a))
            *mat3(1.,0.,0.,0.,cos(b),sin(b),0.,-sin(b),cos(b))
            *mat3(cos(c),sin(c),0.,-sin(c),cos(c),0.,0.,0.,1.);
    vec3 p=rot*point;
    pos=point;
    mat=surface;
    light=a;
    n=rot*normal;
    float w=1.-.135*p.z;
    vec2 center=vec2(max(0.,aspect-1.04)*sin(t*.169-.69),.102*sin(t*.374));
    vec2 xy=p.xy*.738*min(1.,aspect*.91)+center*w;
    if(surface.x<0.){
        xy=point.xy*vec2(aspect,1.);
        w=1.;
        p.z=-1.5;
    }
    screen=xy/w;
    gl_Position=vec4(xy/vec2(aspect,1.),-.45*p.z,w);
}
