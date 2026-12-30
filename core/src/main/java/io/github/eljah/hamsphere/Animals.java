package io.github.eljah.hamsphere;

/**
 * Small articulated animal models. Local measurements are in millimetres,
 * with the floor under the ribcage at the origin. Animals face +Z.
 * All poses are functions of game time, so both VR eyes see the same pose.
 */
public final class Animals {
    private Animals() {}
    private static final int F = Geo.FUR;
    private static final int CREAM = F | 0xffedcd, WHITE = F | 0xfff8e8;
    private static final int INK = 0x21171c, LIGHT = 0xfffefa | Geo.GLOW;
    private static final int GINGER = F | 0xde762c, GOLD = F | 0xf69c43, STRIPE = F | 0x983c1b;
    private static final int CHESTNUT = F | 0x723222, TAN = F | 0xc8642c, UMBER = F | 0x422023;

    private static float sin(float x) { return (float)Math.sin(x); }
    private static float cos(float x) { return (float)Math.cos(x); }
    private static float pos(float x) { return Math.max(0,x); }

    private static void begin(Geo g) {
        g.push();
        g.scale(.001f,.001f,.001f);
        g.detail(8);
    }
    private static void end(Geo g) { g.detail(12); g.pop(); }

    // Align the model's local +Y axis with the long axis of a limb.
    private static float axis(Geo g, float x,float y,float z, float xx,float yy,float zz) {
        g.push();
        g.move((x+xx)*.5f,(y+yy)*.5f,(z+zz)*.5f);
        float a=xx-x,b=yy-y,c=zz-z;
        g.ry(57.29578f*(float)Math.atan2(a,c));
        g.rx(57.29578f*(float)Math.atan2(Math.sqrt(a*a+c*c),b));
        return (float)Math.sqrt(a*a+b*b+c*c);
    }
    private static void limb(Geo g, float x,float y,float z,float r,
                             float xx,float yy,float zz,float rr,int color) {
        float h=axis(g,x,y,z,xx,yy,zz);
        g.cone(0,0,0,r,rr,h,color);
        g.pop();
    }
    private static void oval(Geo g, float x,float y,float z, float xx,float yy,float zz,
                             float rx,float rz,int color) {
        float h=axis(g,x,y,z,xx,yy,zz);
        g.ell(0,0,0,rx,h*.5f,rz,color);
        g.pop();
    }

    // The tiny secondary reflection stays on the same side in both eyes.
    private static void eye(Geo g,float x,float y,float z,float yaw,float size,
                            float open,int iris,float pupil) {
        g.push();
        g.move(x,y,z);
        g.ry(yaw);
        g.scale(size,size*open,size);
        g.detail(10);
        g.ell(0,0,0,20,21,11,INK);
        g.ell(0,-.5f,2,17.8f,18.5f,11,iris);
        g.ell(0,0,8,pupil,16,6.2f,0x100e14);
        g.detail(6);
        g.ell(-5,7,13.1f,4.7f,4.8f,2.6f,LIGHT);
        g.ell(5,-5.5f,13.5f,1.9f,1.8f,1.4f,LIGHT);
        g.detail(8);
        g.pop();
    }
    private static float blink(float time) {
        float t=time%4.7f;
        return Math.min(1,.07f+Math.min(Math.abs(t-2.8f),Math.abs(t-3.12f)*1.15f)*12);
    }

    /** Ginger tabby. The right foreleg can reach out independently of the walk. */
    public static void cat(Geo g,float time,float walk,float swipe) {
        begin(g);
        float phase=time*8.2f;
        float breathe=2.2f*sin(time*3),bob=breathe+4*walk*sin(2*phase)-11*swipe;
        g.push();
        g.move(0,bob,0);
        g.detail(16);
        g.ell(0,191,-20,82,80,185,GINGER);
        g.detail(12);
        g.ell(0,192,-135,83,88,84,GINGER);
        g.ell(0,157,-9,72,54,149,CREAM);
        g.ell(0,191,100+16*swipe,77,89,85,GINGER);
        oval(g,0,139,91+11*swipe,0,316,186+32*swipe,67,65,GOLD);
        oval(g,0,116,125+10*swipe,0,291,203+34*swipe,57,47,CREAM);
        g.detail(7);
        // Banded, slightly hooked tail.
        float tailX=0,tailY=207,tailZ=-180;
        for(int i=1;i<=15;i++) {
            float u=i/15f;
            float xx=82*u*sin(time*2-2.3f*u), yy=205+67*u*u+25*u*sin(time*3-u*3);
            float zz=-180-318*u+23*u*u;
            int color=i==15?CREAM:(i%3==1?STRIPE:GINGER);
            float r=24-4*u;
            g.rod(tailX,tailY,tailZ,xx,yy,zz,r,color);
            g.ell(xx,yy,zz,r,r,r,color);
            tailX=xx;tailY=yy;tailZ=zz;
        }
        for(int s=-1;s<=1;s+=2) {
            // Broken mackerel markings wrap over the back, ending in points.
            for(int k=0;k<6;k++) {
                float at=-109+k*34;
                float f=(float)Math.sqrt(1-(at+20)*(at+20)/34225);
                float lastX=0,lastY=191+76*f,lastZ=at,r=9;
                for(int j=1;j<=4;j++) {
                    float a=j*(k%2==0?.44f:.345f);
                    float xx=s*81*f*sin(a), yy=191+78*f*cos(a);
                    float zz=at-10*sin(2*a);
                    float rr=10-j*1.9f;
                    limb(g,lastX,lastY,lastZ,r,xx,yy,zz,rr,STRIPE);
                    lastX=xx;lastY=yy;lastZ=zz;r=rr;
                }
            }
        }
        g.pop();

        for(int s=-1;s<=1;s+=2) {
            float step=walk*s*sin(phase);
            float raise=walk*pos(s*cos(phase));
            // The hock trails the knee, then swings ahead as the foot leaves the floor.
            float x=s*51,fy=16+25*raise,fz=-115+68*step;
            float knee= -82+26*step, hock= -158+36*step;
            g.detail(8);
            oval(g,x,252+bob,-147,x,72+fy,knee,46,61,GINGER);
            limb(g,x,130+bob,knee,39,x,fy+44,hock,20,GOLD);
            g.ell(x,fy+44,hock,21,21,21,GOLD);
            limb(g,x,fy+44,hock,20,x,fy,fz,18,CREAM);
            foot(g,x,fy,fz+7,CREAM);
            for(int i=0;i<2;i++) {
                g.push();
                g.move(x+s*42,184+bob-i*29,-123+i*15);
                g.rx(19);
                g.ell(0,0,0,5.5f,7,33-i*4,STRIPE);
                g.pop();
            }
            // Opposite diagonal phase for the forefeet. Keep toes planted on stance.
            float attack=s>0?swipe:0;
            fy=16+18*walk*pos(-s*cos(phase))+attack*139;
            fz=126-65*step*(1-attack)+attack*251;
            float elbow=83-21*step+attack*165;
            float shoulder=106+45*attack;
            g.detail(8);
            g.ell(x,193+bob,106+30*attack,31,45,49,GINGER);
            limb(g,x,208+bob,shoulder,33,x,119,elbow,25,GINGER);
            g.ell(x,119,elbow,25,26,25,GINGER);
            float wy=fy+(119-fy)*.32f,wz=fz+(elbow-fz)*.32f;
            limb(g,x,119,elbow,25,x,wy,wz,18,GOLD);
            limb(g,x,wy,wz,18,x,fy,fz,18,CREAM);
            foot(g,x,fy,fz+6,CREAM);
        }

        // A look down towards a rolling sphere, with a small, asymmetric ear twitch.
        g.push();
        g.move(0,278+bob,190+34*swipe);
        g.ry(8*sin(time*1.64f));
        g.rz(4*sin(time*2.03f)+9*swipe);
        g.rx(6+4*sin(time*2.75f)+7*swipe);
        g.detail(14);
        g.ell(0,0,0,92,76,76,GOLD);
        g.detail(8);
        g.ell(0,-27,28,80,46,48,CREAM);
        g.ell(0,-50,53,41,23,28,WHITE);
        g.ell(0,-30,72,26,20,16,INK);
        for(int s=-1;s<=1;s+=2) {
            g.push();
            g.move(s*56,46,-9);
            g.rz(-s*(15+12*pos(sin(5*time+s)*10-9)));
            // Soft triangular ears with a dark rim and rose-coloured pinna.
            g.scale(1,1,.61f);
            g.cone(0,24,0,39,4,67,STRIPE);
            g.ell(0,55,0,5,6,6,STRIPE);
            g.cone(0,20,9,36,3,61,GINGER);
            g.cone(0,21,18,25,1,46,0xe78673|F);
            g.pop();

            eye(g,s*38,9,65,s*19,1,blink(time),0x88bd70,9.6f);
            g.detail(9);
            g.ell(s*22,-25,72,28,23,23,WHITE);
            g.detail(6);
            for(int i=0;i<3;i++) {
                float wy=-18-6*i,wz=89-3*i;
                g.ell(s*(29+i*4),wy,wz,1.7f,1.7f,2.3f,0xa56f51);
                float y=wy+7-i*8;
                g.rod(s*(32+i*4),wy,wz,s*77,y,97,.91f,WHITE);
                limb(g,s*77,y,97,.9f,s*(122-i*6),y-i*11,90,.24f,WHITE);
            }
            // Tapered forehead and cheek markings.
            limb(g,s*17,70,16,10,s*9,26,73,1.5f,STRIPE);
            limb(g,s*45,58,18,9,s*32,35,64,2,STRIPE);
            for(int i=0;i<2;i++) {
                limb(g,s*90,9-i*21,0,7,s*(59+i*3),-14-i*12,59-i*8,1,STRIPE);
            }
            limb(g,s*14,-12,91,3,0,-21,95,3,0x692938);
        }
        g.detail(8);
        g.ell(0,-12,93,13,7,5,0xc76565);
        g.ell(-4,-10,97,3,1.5f,1,0xffb9af);
        g.pop();
        end(g);
    }

    private static void foot(Geo g,float x,float y,float z,int coat) {
        g.detail(7);
        g.ell(x,y,z,23,16,26,coat);
        g.detail(6);
        for(int i=-1;i<=1;i++) {
            g.ell(x+13*i,y-3,z+21-3*Math.abs(i),10,12,14,coat);
        }
    }

    /** Short-legged puppy with a loose collar, brass tag and pendulous ears. */
    public static void dog(Geo g,float time,float walk) {
        begin(g);
        float phase=time*12, bob=walk*5*sin(2*phase)+2*sin(4*time);
        g.push();
        g.move(0,bob,0);
        g.detail(12);
        g.ell(0,121,-21,65,62,180,CHESTNUT);
        g.ell(0,128,-126,67,66,79,CHESTNUT);
        g.ell(0,115,95,66,75,80,CHESTNUT);
        g.ell(0,87,97,53,47,80,TAN);
        oval(g,0,68,92,0,233,167,57,56,CHESTNUT);
        oval(g,0,77,126,0,212,190,44,36,TAN);
        g.detail(8);
        // Wag from the base, with the tip lagging behind.
        float x=0,y=137,z=-182;
        for(int i=1;i<=7;i++) {
            float u=i/7f;
            float angle=sin(time*10.8f-u)*.87f;
            float xx=x+sin(angle)*23,yy=y+8+11*u,zz=z-cos(angle)*23;
            limb(g,x,y,z,11-i,xx,yy,zz,10-i,i==7?TAN:CHESTNUT);
            g.ell(xx,yy,zz,10-i,10-i,10-i,CHESTNUT);
            x=xx;y=yy;z=zz;
        }
        g.push();
        g.move(0,148,131);
        g.rx(24);
        g.detail(14);
        g.cyl(0,0,0,63,20,0x138b91|Geo.CLOTH);
        g.cyl(0,-8,0,64,2.5f,0x74dad2|Geo.CLOTH);
        g.pop();
        g.push();
        g.move(0,115,190);
        g.rz(12*sin(phase));
        g.rod(0,0,0,0,-11,3,3,0xd0883e|Geo.METAL);
        g.rx(90);
        g.cyl(0,4,17,12,4,0xf7c75b|Geo.METAL);
        g.pop();
        g.pop();

        for(int s=-1;s<=1;s+=2) {
            for(int k=-1;k<=1;k+=2) {
                float step=walk*s*k*sin(phase);
                x=s*42;
                float fy=14+walk*pos(s*k*cos(phase))*24;
                float fz=k*121+step*42;
                float knee=k*92+step*19;
                g.detail(8);
                oval(g,x,166+bob,k*111,x,24,knee,31,k>0?34:48,CHESTNUT);
                limb(g,x,61,knee,21,x,fy,fz,16,TAN);
                g.push();
                g.move(x,fy,fz);
                g.scale(.83f,.88f,.89f);
                foot(g,0,0,0,TAN);
                g.pop();
            }
        }

        g.push();
        g.move(0,205+bob,169);
        g.ry(12*sin(time*1.3f));
        g.rz(12*sin(time*1.57f+.6f));
        g.rx(9+3*sin(time*2.4f));
        g.detail(14);
        g.ell(0,0,0,66,64,67,CHESTNUT);
        g.detail(12);
        g.ell(0,-26,53,44,32,59,TAN);
        g.ell(0,-40,71,40,17,46,INK);
        g.ell(0,-52,63,34,16,43,TAN);
        g.detail(8);
        // Panting tongue and centre crease.
        g.push();
        g.move(0,-40,95);
        g.rx(23+6*sin(time*11));
        g.ell(0,-4,18,19,6,24,0xd5606d);
        g.rod(0,-.7f,14,0,-1.7f,34,1,0x9a384c);
        g.pop();
        for(int s=-1;s<=1;s+=2) {
            g.push();
            g.move(s*55,27,-9);
            g.rz(s*(10+7*sin(4*time+s)+walk*9*cos(phase)));
            g.rx(4+walk*12*sin(phase));
            oval(g,0,11,0,s*7,-100,0,19,41,UMBER);
            g.ell(s*6,-73,4,20,36,42,UMBER);
            g.pop();
            oval(g,s*18,30,50,s*46,33,31,9,9,TAN);
            eye(g,s*30,9,54,s*16,.77f,blink(time+.5f),0xbd8137,13.2f);
            g.ell(s*16,-30,91,23,17,25,TAN);
            g.detail(5);
            for(int i=0;i<3;i++) {
                g.ell(s*(15+i*5),-29-i*3,116-i*2,1.7f,1.7f,1.5f,UMBER);
            }
        }
        g.detail(10);
        g.ell(0,-14,111,25,17,16,INK);
        g.detail(7);
        g.ell(-6,-6,124,7,3,1.5f,0x9d7972);
        for(int s=-1;s<=1;s+=2)g.ell(11*s,-17,124,6,4.5f,3.5f,0x100d0d);
        g.pop();
        end(g);
    }

    /** Rabbit with a compressed push-off, airborne tuck and forefeet-first landing. */
    public static void rabbit(Geo g,float time,float walk) {
        begin(g);
        int back=0xa89888|F, warm=0xc8bba6|F;
        float phase=time*10;
        float lift=walk*pos(sin(phase)),tuck=walk*cos(phase);
        float y=43*lift, pulse=2*sin(time*5);
        g.move(0,y,0);
        g.detail(12);
        g.ell(0,104+pulse,-31,78,87,112,back);
        g.ell(0,99+pulse,38,66,82,69,warm);
        g.ell(0,80+pulse,67,53,67,46,WHITE);
        g.ell(0,97,-145,36,35,41,WHITE);
        for(int s=-1;s<=1;s+=2) {
            g.detail(9);
            g.ell(s*50,72,-47,40,64,73,back);
            g.ell(s*56,16,-27-48*tuck,22,16,53,WHITE);
            g.ell(s*38,53,65-14*tuck,22,50,25,warm);
            g.ell(s*38,14,83-31*tuck,20,14,31,WHITE);
            g.detail(6);
            for(int i=-1;i<=1;i++) {
                g.ell(s*38+10*i,10,107-31*tuck,8,9,11,WHITE);
            }
        }
        g.push();
        g.move(0,155+pulse,92);
        g.ry(14*sin(1.8f*time));
        g.rx(6+8*tuck+3*sin(4*time));
        g.detail(12);
        g.ell(0,0,0,71,65,66,warm);
        g.ell(0,-26,28,60,37,43,WHITE);
        for(int s=-1;s<=1;s+=2) {
            g.push();
            g.move(s*27,39,-16);
            g.rz(-s*(12+6*sin(3*time+s)));
            g.rx(-14-27*lift+8*sin(4*time+s));
            g.ry(s*18+14*sin(time*2+s));
            g.detail(10);
            g.ell(0,62,0,22,73,14,back);
            g.ell(0,63,5.5f,19,71,11,WHITE);
            g.ell(0,60,11,13.6f,60,7,0xe99599|F);
            g.pop();
            eye(g,s*46,4,44,s*39,.76f,blink(time+1.4f),0x815034,14.5f);
            g.ell(s*14,-27,57,18,15,18,WHITE);
            g.detail(6);
            for(int i=0;i<3;i++) {
                limb(g,s*22,-24-i*4,69,.85f,s*(85-i*4),-13-i*12,72,.3f,WHITE);
            }
            g.box(s*4.5f,-42,66,8,11,5,WHITE);
        }
        g.detail(8);
        g.ell(0,-19+2*sin(time*18),74+sin(time*18),10,6,6,0xd88083);
        g.pop();
        end(g);
    }

    /** Scarlet macaw. A closed wing folds backwards beneath the shoulder. */
    public static void parrot(Geo g,float time,float fly) {
        begin(g);
        int red=0xc72c25|F, scarlet=0xf1452a|F;
        int blue=0x1b4eaa|F, cobalt=0x213772|F, aqua=0x168cbc|F;
        int yellow=0xffbf30|F, toe=0x655154;
        float beat=sin(time*14),d=3*sin(time*3.6f)+fly*6*beat;
        g.detail(10);
        oval(g,0,73,-114,0,291,60,75,79,red);
        oval(g,0,66,-73,0,286,79,68,63,scarlet);
        for(int s=-1;s<=1;s+=2) {
            float f=fly*28;
            g.detail(8);
            oval(g,s*33,143,-21,s*28,41+f,-f,28,29,red);
            g.detail(7);
            limb(g,s*28,85,-9,12,s*28,16+f,-f,9,toe);
            g.ell(s*28,10+f,-f,14,10,18,toe);
            for(int i=-1;i<=1;i++) {
                float x=s*28+i*12;
                limb(g,s*28,12+f,0-f,6,x,6+f,29-f,4,toe);
                limb(g,x,6+f,29-f,4,x,1+f,37-f,1,INK);
            }
            limb(g,s*28,10+f,0-f,6,s*34,5+f,-32-f,2,toe);
            g.detail(8);
            for(int i=0;i<3;i++) {
                oval(g,s*17,148,-64,s*(12+16*i),20+19*i+fly*57,-332+39*i,
                     16,8,i==0?red:(i==1?blue:aqua));
            }

            g.push();
            g.move(s*53,211+d,1);
            g.rz(s*fly*(42*beat+12));
            g.ry(-s*fly*84);
            g.rx(-fly*18);
            g.ell(s*8,-16,-45,30,61,91,red);
            // Primaries, coverts and the overlapping golden shoulder fan.
            for(int i=0;i<7;i++) {
                float span=243+fly*128-14*i;
                float x=s*(27+6*sin(i*.53f));
                float y=-67-i*14;
                float z=39-i*15;
                g.detail(7);
                oval(g,x*.7f,14,z,x+fly*s*i*16,y,z-span,11,21,
                     i<2?cobalt:(i<5?blue:aqua));
                oval(g,x*.89f,23,z,x+s*fly*i*9,y*.73f,z-span*.59f,13,23,yellow);
                oval(g,x*.6f,30,z,x,y*.39f,z-span*.31f,14,25,scarlet);
            }
            g.pop();
        }

        g.push();
        g.move(0,284+d,51);
        g.ry(21*sin(2.2f*time));
        g.rz(10*sin(3.52f*time));
        g.rx(6*sin(3*time));
        g.detail(12);
        g.ell(0,0,0,65,70,64,scarlet);
        for(int s=-1;s<=1;s+=2) {
            g.push();
            g.move(s*43,0,26);
            g.ry(52*s);
            g.ell(0,0,0,39,38,18,WHITE);
            eye(g,0,10,15,0,.69f,blink(time),0xfbc652,10);
            g.detail(5);
            for(int i=0;i<3;i++) {
                g.rod(-18,-10-i*5,16-i,18,-10-i*5,16-i,1.15f,red);
            }
            g.pop();
        }
        g.detail(10);
        float gape=7*pos(sin(time*7));
        g.ell(0,-31-gape,60,28,22,26,INK);
        g.ell(0,1,61,34,29,34,0xffdda3);
        limb(g,0,0,75,24,0,-30,94,9,0xedbf86);
        limb(g,0,-29,93,10,0,-46,84,1,INK);
        for(int s=-1;s<=1;s+=2) g.ell(s*16,15,84,3,3,3,0x5c3a32);
        g.pop();
        end(g);
    }

    /**
     * Palm against the shell (-Z), dorsal fur towards the camera (+Z).
     * The wrist is the controller pivot. Grip flexes each of the four digits
     * in two joints so that even very short strokes read from inside the ball.
     */
    public static void paw(Geo g,float time,boolean left,float grip) {
        begin(g);
        int side=left?1:-1;
        int pink=0xef9a87|F, peach=0xffb9a4|F, pad=0xd67f79, nail=0xffeed8;
        g.detail(12);
        oval(g,0,-46,17,0,6,0,15,13,0xd4843e|F);
        g.ell(0,-4,1,12,12,10,CREAM);
        g.ell(0,4,0,11.5f,10,7.4f,peach);
        g.ell(0,4,-5,8,7,3,pad);
        g.detail(8);
        for(int i=-3;i<=3;i+=2) {
            float x=side*i*2.95f;
            float length=9-Math.abs(i)*.95f+i*.25f;
            g.push();
            g.move(x,8-Math.abs(i)*.4f,1);
            g.rz(-side*i*(5.5f-4.3f*grip));
            g.rx(10-40*grip+2*sin(4*time+i));
            g.ell(0,length*.42f,0,3.24f,length*.78f,3.65f,pink);
            g.move(0,length,0);
            g.rx(-14-54*grip);
            g.ell(0,length*.47f,0,3.1f,length*.78f,3.3f,peach);
            g.ell(0,length*.62f,-2,2.1f,3,2,pad);
            g.ell(0,length*.92f,1.9f,1.8f,2.6f,1.35f,nail);
            limb(g,0,length+1,2,1.57f,0,length+5,-.5f,.28f,nail);
            g.pop();
        }
        oval(g,side*6,0,-1,side*14,6,-5,3.9f,4.2f,pink);
        // Tufts follow the curvature of the forearm. Keep roots inside the
        // coat even where foreshortening exposes the silhouette of the wrist.
        g.detail(6);
        for(int i=-4;i<=4;i++) {
            float x=i*2.6f;
            float z=13.2f-i*i*.3f;
            float tip=4.2f-1.1f*(i*i%5);
            limb(g,x,-9,z-.7f,2.1f,x*.9f,tip,z-5,.22f,CREAM);
        }
        end(g);
    }
}
