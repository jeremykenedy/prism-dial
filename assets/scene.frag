#define DIGITAL
precision highp float;
varying vec3 pos, n, mat;
varying vec2 screen;
varying float light;
uniform sampler2D dial,studio;
uniform bool bake;
uniform float t, palette, density, stones, brightness;
uniform vec3 hands;
const float tau=6.28318530718;

float bell(float x) {return 1./(1.+x*x);}
float noise(vec2 p){
    vec3 h=fract(p.xyx*.1031);
    h+=dot(h,h.yzx+33.33);
    return fract((h.x+h.y)*h.z);
}
vec3 backdrop(vec2 p,vec3 hue){
    vec2 q=p+vec2(.14*sin(.24*t),.07*cos(.27*t));
    vec3 col=vec3(.009,.017,.027)+hue*.29*bell(2.*(q.y+.37*q.x+.18))*bell(q.x);
    for(int i=0;i<3;i++){
        vec2 a=q*(2.+float(i)*1.45)+float(i)*5.1+t*.017;
        vec2 cell=floor(a);
        float j=noise(cell);
        vec2 d=fract(a)-.5+.36*(vec2(j,noise(cell+1.5))-.5);
        float r=length(d);
        col+=mix(hue,vec3(1.,.64,.34),j)*j*j*(.035+.13*noise(cell+3.))*bell(r*4.8)
            * (1.-smoothstep(.14,.33,r)+.27*bell((r-.188)*30.));
    }
    return col*(1.1-.17*dot(p,p))+.009*(noise(gl_FragCoord.xy)-.5);
}
vec3 steel(vec3 v,vec3 color){
    float x=v.x*.69+v.y*.54+v.z*.17;
    float a=bell((x-.29)*5.)+.36*bell((x+.44)*22.)+.83*bell((x+.7)*9.);
    a+=1.36*bell((x-.47)*55.)+.91*bell((v.x-v.z*.44)*14.);
    return (.085+a)*color+vec3(.07,.11,.15)*max(0.,v.y)+max(a-1.,0.)*.52;
}
#ifndef DIGITAL
vec2 axis(vec2 p,float angle){
    vec2 v=vec2(sin(tau*angle),cos(tau*angle));
    return vec2(dot(p,vec2(v.y,-v.x)),dot(p,v));
}
vec3 hand(vec3 base,vec2 p,float h,float w,vec3 metal){
    float d=max(abs(p.x)-w,max(-p.y-.088,p.y-h+.048+abs(p.x)*1.58));
    vec3 c=mix(base*.35,base,smoothstep(.0,.028,d));
    vec3 body=metal*(.56+.55*smoothstep(-.004,.004,p.x));
    float inset=max(abs(p.x)-w*.47,max(.146-p.y,p.y-h+.108));
    body=mix(body,vec3(.80,1.,.95),1.-smoothstep(-.005,.005,inset));
    return mix(body,c,smoothstep(-.004,.004,d));
}
#endif
vec3 glass(vec2 p, vec3 metal,vec3 hue){
#ifdef DIGITAL
    vec2 uv=p/vec2(.734,.894);
    vec3 col=texture2D(dial,uv*vec2(.5,-.5)+.5).rgb;
    float border=length(max(abs(p)-vec2(.36,.52),0.))-.327;
    float angle=atan(p.x,p.y)/tau-hands.z;
    float d=fract(-angle+.5)-.5;
    float trail=exp(-14.*max(d,0.))*smoothstep(-.002,0.,d);
    col+=(.19+trail*.84)*hue*bell(border*190.)+hue*.45*trail*bell(border*34.);
    col+=vec3(.89,1.,1.)*bell(55.*length(vec2(border,d*5.)));
#else
    vec3 col=texture2D(dial,p*vec2(.6061,-.6061)+.5).rgb;
    float r=length(p);
    col*=.74+.43*bell((p.y+.6*p.x+light)*4.);
    col=hand(col,axis(p,hands.x),.537,.044,metal);
    col=hand(col,axis(p,hands.y),.75,.031,metal);
    vec2 s=axis(p,hands.z);
    float line=max(abs(s.x)-.0055,max(-s.y-.232,s.y-.767));
    float counter=abs(length(s+vec2(0.,.18))-.043)-.008;
    col=mix(vec3(1.,.35,.14),col,smoothstep(-.004,.004,min(line,counter)));
    col=mix(metal*(.74+.44*sin(r*90.)),col,smoothstep(.042,.051,r));
#endif
    float x=p.x*.75+p.y*.55+light*1.84;
    col+=vec3(.78,.88,1.)*(.14*bell((x-.83)*3.3)+.042*bell((x-.95)*36.)+.055*bell((x+.83)*7.));
    return col;
}
void main(){
#ifdef DIGITAL
    vec3 metal=palette<.5?vec3(.60,.73,.87):palette<1.5?vec3(1.,.58,.28):vec3(.82,.90,.97);
    vec3 hue=palette<.5?vec3(.14,.77,.79):palette<1.5?vec3(.93,.22,.12):vec3(.31,.49,1.);
#else
    vec3 metal=palette<.5?vec3(1.,.73,.39):palette<1.5?vec3(.78,.87,1.):vec3(1.,.63,.41);
    vec3 hue=palette<.5?vec3(.02,.58,.47):palette<1.5?vec3(.09,.35,.88):vec3(.71,.34,.14);
#endif
    vec3 col;
    if(bake){
        gl_FragColor=vec4(backdrop(screen*1.14,hue),1.);
        return;
    }
    if(mat.x<-.5){
        vec2 pan=vec2(.125*sin(.21*t),.072*cos(.27*t));
        col=texture2D(studio,.5+(screen+pan)*vec2(.2467,.4386)).rgb;
    }
    else if(mat.x<.5)col=glass(pos.xy,metal,hue);
    else{
        vec3 v=reflect(normalize(vec3(screen*.16,-1.)),normalize(n));
        col=steel(v,metal);
        if(mat.x>1.5 && mat.x<2.5)col*=.51+.12*noise(floor(pos.xz*1800.));
        if(mat.x>3.5)col*=.73+.34*sin(mat.y*tau*39.);
        if(mat.x>2.5 && mat.x<3.5){
            float u=atan(pos.x,pos.y)/tau;
            float s=mat.z;
#ifdef DIGITAL
            float f=u*78.;
#else
            float f=u*60.;
            if(density>.5 && density<1.5)col=steel(v+vec3(.55*sin(f*tau*2.)),metal);
            if(density>1.5){
                col=vec3(.024,.059,.071)+.16*col;
                float h=abs(fract(f+.5)-.5);
                col=mix(col,metal,(1.-smoothstep(.06,.13,h))*smoothstep(.35,.58,s));
            }
#endif
            if(stones>.5){
                vec2 g=vec2(fract(f+.5)-.5,s-.5);
                float radius=length(g);
                float sector=floor(atan(g.y,g.x)*1.27324);
                float seed=noise(vec2(floor(f+.5),sector+step(.23,radius)*11.));
                float flash=bell(12.*sin(8.*seed+light*3.+v.y*2.));
                vec3 facet=mix(vec3(.095,.12,.17),vec3(.86,.95,1.),seed)+flash*vec3(1.7,1.5,1.3);
                col=mix(facet,col,smoothstep(.372,.438,radius))+flash*.22*bell(radius*3.);
            }
        }
    }
    gl_FragColor=vec4(col*brightness,1.);
}
