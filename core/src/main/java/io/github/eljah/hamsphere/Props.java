package io.github.eljah.hamsphere;

import static io.github.eljah.hamsphere.Geo.*;
import static com.badlogic.gdx.math.MathUtils.*;

/** Props are authored at the same scale as the simulation, including the moving floor of the wagon. */
final class Props {
    static final int gold=METAL|0xfec859,red=0xd53729,blue=0x2886b4,oak=WOOD|0xb97442, dark=WOOD|0x623926,white=0xffeed5,black=0x272630,steel=METAL|0x8492a1;
    static void place(Geo g,float x,float y,float z,float yaw){g.push();g.move(x,y,z);g.ry(yaw);}
    static void fixed(Geo g,int room){
        if(room==0){
            place(g,1.22f,0,-1.21f,0);
            g.detail(32);g.cyl(0,.017f,0,.322f,.023f,CLOTH|0x16565d);
            g.cyl(0,.033f,0,.291f,.012f,CLOTH|0xd7974c);g.cyl(0,.042f,0,.276f,.012f,CLOTH|0x238584);g.pop();
        }else if(room==1){
            place(g,0,.039f,1.15f,0);g.rx(10.11f);
            for(int i=0;i<18;i++)g.box(0,0,-i*.18f,.56f,.032f,.072f,oak);
            for(int i=-1;i<=1;i+=2){
                g.box(.195f*i,.028f,-1.52f,.026f,.035f,3.22f,steel);
                for(int j=2;j<17;j+=2){
                    float h=.032f*j;
                    g.box(.195f*i,-h*.5f-.012f,-.18f*j,.063f,h,.07f,dark);
                }
            }
            g.pop();
            g.box(0,.30f,-2.05f,1.1f,.60f,.45f,oak);
            place(g,0,.29f,-2.63f,0);g.rx(-21.43f);g.box(0,0,0,1.08f,.04f,1.705f,oak);
            for(int i=-1;i<=1;i+=2)g.box(i*.50f,.055f,0,.049f,.134f,1.71f,red);
            g.pop();
        }else if(room==2){
            g.rod(-.43f,.118f,.16f,.43f,.118f,.16f,.115f,dark);
            g.rod(-.431f,.118f,.16f,-.444f,.118f,.16f,.092f,oak);
            g.box(.91f,.765f,-.22f,1.41f,.064f,.59f,0x418495|CLOTH);
            for(int i=-1;i<=1;i+=2){
                g.rod(.62f,.014f,-.22f+i*.21f,1.36f,.75f,-.22f+i*.21f,.028f,steel);
                g.rod(.62f,.75f,-.22f+i*.21f,1.36f,.014f,-.22f+i*.21f,.028f,steel);
            }
            g.box(0,.014f,-1.98f,2.39f,.026f,1.31f,CLOTH|0x418495);
            for(int j=-1;j<=1;j+=2)g.box(0,.029f,-1.98f+j*.56f,2.39f,.006f,.04f,CLOTH|white);
        }else if(room==3){
            g.cyl(1.15f,.031f,-.32f,.232f,.06f,dark);g.cyl(1.15f,.354f,-.32f,.034f,.68f,gold);
            g.rod(.88f,.69f,-.32f,1.42f,.69f,-.32f,.028f,oak);
            for(int i=-1;i<=1;i+=2){
                g.cyl(i*.19f,.040f,.13f,.147f,.056f,gold);g.cyl(i*.19f,.081f,.13f,.134f,.036f,i==1?red:blue);
            }
        }else{
            g.box(0,1.02f,-3.18f,3.42f,2.02f,1.08f,dark);
            for(int j=0;j<4;j++){
                float x=(j-1.5f)*.84f;
                g.box(x,1.04f,-2.62f,.822f,1.92f,.056f,oak);
                for(int i=-1;i<=1;i+=2){
                    g.box(x+.344f*i,1.05f,-2.58f,.043f,1.74f,.048f,dark);
                    g.box(x,1.05f+.84f*i,-2.58f,.70f,.047f,.048f,dark);
                }
                g.ell(x+(j%2==0?.29f:-.29f),1,-2.525f,.031f,.085f,.04f,gold);
            }
            g.box(0,2.024f,-3.16f,3.53f,.072f,1.166f,dark);
            g.rod(.84f,2.55f,-3,.84f,2.55f,-2.14f,.04f,steel);
            g.rod(.84f,2.05f,-2.94f,.84f,2.55f,-2.94f,.04f,steel);
            g.rod(.74f,2.55f,-2.14f,.94f,2.55f,-2.14f,.093f,gold);
            g.box(-1.28f,.067f,3.628f,.37f,.134f,.04f,0x201722);
            g.ell(-1.28f,.122f,3.628f,.185f,.132f,.024f,0x201722);
            for(int i=0;i<5;i++)g.ell(-1.54f+i*.061f,.016f,3.02f+i*.095f,.022f,.016f,.032f,gold);
        }
        g.detail(12);
    }
    static void moving(Geo g,Quest s){
        float time=s.clock,t=s.t,bob=.023f*sin(time*3.4f);int stage=s.stage;
        if(s.room<4){
            place(g,-.5f,0,-3.735f,s.door*98);
            g.box(.50f,1.076f,0,1,2.15f,.068f,WOOD|0x905036);
            for(int i=0;i<2;i++){
                float h=.57f+i*1.02f;
                g.box(.50f,h,.04f,.76f,.855f,.026f,dark);
                g.box(.50f,h,.061f,.69f,.774f,.024f,WOOD|0xab7045);
            }
            g.ell(.891f,1.031f,.082f,.062f,.062f,.062f,gold);g.pop();
        }
        if(s.room==0){
            place(g,s.petX,.013f,s.petZ,s.petYaw*radiansToDegrees);Animals.dog(g,time,s.petSpeed);g.pop();
            place(g,s.toyX,.123f+(stage==1?.16f*Math.abs(sin(t*8))*Math.max(0,1-t*.68f):stage>1?.038f:0),s.toyZ,24);
            g.rx((s.toyZ-1.89f)*520);g.rz(-23);g.detail(28);g.ell(0,0,0,.11f,.11f,.11f,0xf12b22);
            g.cyl(0,0,0,.1105f,.018f,white);g.cyl(0,.002f,0,.112f,.006f,gold);g.detail(12);g.pop();
            if(stage==2){place(g,1.22f,.405f+bob,-1.21f,time*100);key(g);g.pop();}
        }else if(s.room==1){
            place(g,s.petX,.015f,s.petZ,s.petYaw*radiansToDegrees);Animals.rabbit(g,time,s.petSpeed);g.pop();
            if(stage==0){
                place(g,-1.23f,.133f+bob,1.69f,time*60);g.rz(48);g.cone(0,0,0,.007f,.057f,.21f,0xff6a14);
                for(int j=-1;j<=1;j++)g.rod(0,.096f,0,j*.041f,.192f,0,.014f,0x578834);g.pop();
            }
            float u=s.train();
            place(g,0,.087f+.533f*u,1.15f-2.99f*u,0);
            g.rx(10.11f);
            g.box(0,-.012f,0,.50f,.046f,.56f,blue);
            for(int i=-1;i<=1;i+=2){
                g.box(i*.24f,.063f,0,.029f,.155f,.56f,blue);
                for(int j=0;j<4;j++){
                    float z=.17f-.29f*j;
                    g.rod(i*.19f,-.023f,z,i*.268f,-.023f,z,.064f,black);
                    g.rod(i*.264f,-.023f,z,i*.279f,-.023f,z,.043f,red);
                }
            }
            g.box(0,.03f,-.578f,.466f,.064f,.552f,red);
            g.rod(0,.156f,-.444f,0,.156f,-.844f,.132f,0x23585c);
            g.box(0,.179f,-.405f,.342f,.278f,.16f,red);
            g.box(0,.329f,-.405f,.39f,.046f,.236f,black);
            g.cyl(0,.295f,-.751f,.048f,.186f,black);g.cyl(0,.386f,-.751f,.067f,.036f,gold);
            g.box(0,.19f,-.313f,.214f,.152f,.025f,0xffbd69|GLOW);g.pop();
            if(stage<4){place(g,0,.901f+bob,-1.84f,0);bow(g);g.pop();}
        }else if(s.room==2){
            place(g,0,.255f,.16f,0);g.rx(stage==0?15:stage==1?15-40*Quest.smooth((t-1.18f)/.14f):-17);
            g.box(0,0,0,.55f,.043f,1.59f,oak);g.box(0,.023f,.52f,.47f,.007f,.29f,red);g.pop();
            float f=stage<1?0:stage>1?1:Quest.smooth((t-.91f)/.41f);
            place(g,.277f-f*.27f,.803f-f*.74f,-.317f,0);g.rz(f*17);
            g.box(0,.025f,0,.284f,.052f,.177f,steel);g.box(0,.089f,0,.246f,.088f,.152f,white);
            g.rod(-.084f,.11f,0,-.048f,.193f,0,.021f,blue);g.rod(-.048f,.193f,0,.089f,.19f,0,.024f,blue);
            g.rod(.089f,.19f,0,.089f,.11f,0,.021f,blue);g.pop();
            place(g,.79f,.80f,-.2f,-103);Animals.cat(g,time,0,stage==1?Quest.smooth((t-.48f)/.5f):0);g.pop();
            if(stage==1){place(g,.09f,.57f,.36f,40*sin(t*14));bow(g);g.pop();}
            if(stage==3){place(g,-.84f,.184f+bob,-2.17f,time*90);bell(g);g.pop();}
        }else if(s.room==3){
            float f=stage==2?Quest.smooth(t/1.65f):stage>2?1:0;
            place(g,1.15f-2.27f*f,.717f+.44f*sin(f*PI)-.69f*f,-.32f-1.41f*f,-48+f*81);
            Animals.parrot(g,time,stage==2?Quest.smooth(f/.06f)*(1-Quest.smooth((f-.84f)/.16f)):0);g.pop();
            if(stage==1){place(g,0,.159f+bob,.16f,time*90);bell(g);g.pop();}
            if(stage==2){place(g,1.15f-2.09f*f,.796f-.59f*f+bob,-.32f-1.23f*f,time*56);feather(g);g.pop();}
        }else{
            float y=s.lift()*2.01f;
            if(stage<3){
                g.cyl(.84f,.032f+y,-2.14f,.365f,.055f,oak);
                for(int i=-1;i<=1;i+=2){
                    g.rod(.84f+i*.33f,y+.042f,-2.14f,.84f,2.55f,-2.14f,.008f,dark);
                    g.box(.84f+i*.31f,.105f+y,-2.14f,.041f,.156f,.42f,oak);
                }
                g.rod(.84f,2.55f,-2.14f,1.24f,2.55f,-2.14f,.011f,dark);
                g.rod(1.24f,2.55f,-2.14f,1.24f,.29f,-1.74f,.011f,dark);
                if(stage>=1){place(g,1.24f,.272f+bob,-1.74f,78*sin(t*8));feather(g);g.pop();}
            }
            place(g,s.petX,.01f,s.petZ,stage==1?27:s.petYaw*radiansToDegrees);Animals.cat(g,time,s.petSpeed,stage==1?.56f+.44f*sin(9*t):0);g.pop();
            if(s.free){
                for(int i=-1;i<=1;i+=2){
                    place(g,s.toyX+i*.28f,.032f,s.toyZ-.25f,i*16);
                    for(int j=0;j<16;j++){
                        float a=j*PI/16,b=(j+1)*PI/16;
                        g.rod(.145f*cos(a),.145f*sin(a),0,.145f*cos(b),.145f*sin(b),0,.007f,0x92c5c9);
                    }
                    g.pop();
                }
            }
        }
    }
    static void key(Geo g){
        for(int i=-1;i<=1;i+=2){
            g.ell(i*.043f,.068f,0,.054f,.053f,.017f,gold);
            g.ell(i*.047f,.071f,0,.026f,.025f,.019f,dark);
        }
        g.box(0,-.035f,0,.032f,.17f,.034f,gold);g.box(.024f,-.102f,0,.059f,.038f,.035f,gold);
    }
    static void bow(Geo g){
        for(int i=-1;i<=1;i+=2){
            g.ell(.05f*i,0,0,.057f,.039f,.022f,red);g.rod(0,0,0,.044f*i,-.105f,0,.014f,red);
        }
        g.ell(0,0,0,.028f,.026f,.026f,gold);
    }
    static void bell(Geo g){
        g.cone(0,0,0,.086f,.034f,.126f,gold);g.ell(0,-.067f,0,.024f,.025f,.024f,dark);
        g.cyl(0,-.061f,0,.092f,.016f,gold);g.ell(0,.07f,0,.025f,.022f,.025f,gold);
    }
    static void feather(Geo g){
        g.rz(-28);g.ell(0,0,0,.047f,.134f,.012f,0x12afb6);
        g.box(0,-.018f,.012f,.008f,.23f,.006f,white);g.ell(0,.081f,0,.031f,.06f,.016f,red);
    }
}
