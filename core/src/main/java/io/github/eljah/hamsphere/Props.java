package io.github.eljah.hamsphere;

import static io.github.eljah.hamsphere.Geo.*;
import static io.github.eljah.hamsphere.House.*;
import static com.badlogic.gdx.math.MathUtils.*;

/**
 * The physical surfaces and the objects on them use House coordinates in metres.
 * Only permanent fittings enter the static mesh. Switches, door leaves, the train,
 * and every rolling object are updated from the same state as Physics.
 */
final class Props {
    private static final int BRASS=METAL|0xe5b05c, GOLD=METAL|0xffd776,
        STEEL=METAL|0x81919a, IRON=METAL|0x344454, ENAMEL=0x18575c,
        WALNUT=WOOD|0x6b3926, OAK=WOOD|0xbd7541, BIRCH=WOOD|0xe3af70,
        INK=0x272331, IVORY=0xffefd0, LIT=GLOW|0x83ffd2, LOCKED=0xab4339;
    private static final int[] PALETTE={0xb4513a,0x367888,0xd48d38,0x607253,0x85485b,0x3e567c};
    private static final int[] KEYPAD={0xd9413f,0x347ed4,0xffbc27};
    private static final int[] DIGITS={63,6,91,79,102,109,125};
    private Props(){}

    private static void at(Geo g,float x,float y,float z,float yaw){
        g.push();g.move(x,y,z);if(yaw!=0)g.ry(yaw);
    }
    private static void face(Geo g,float x,float y,float z,float r,float d,int c){
        g.push();g.move(x,y,z);g.rx(90);g.cyl(0,0,0,r,d,c);g.pop();
    }
    /** Seven raised enamel strokes, ordered clockwise from the top, then the crossbar. */
    private static void digit(Geo g,int n,float x,float y,float z,float h,int c){
        int mask=DIGITS[n];
        for(int i=0;i<7;i++){
            if((mask&(1<<i))==0)continue;
            boolean bar=i==0||i==3||i==6;
            float a=bar?0:(i<3?1:-1)*.246f;
            float b=i==6?0:i==0?.45f:i==3?-.45f:i==1||i==5?.225f:-.225f;
            g.box(x+a*h,y+b*h,z,bar?.53f*h:.121f*h,bar?.112f*h:.45f*h,.04f*h,c);
        }
    }

    static void fixed(Geo g,Quest s){
        Area a=s.area;
        g.detail(12);
        for(int i=0;i<a.surfaces.size();i++){
            Surface floor=a.surfaces.get(i);
            if(floor.type==BOARD||floor.type==WEDGE)continue; // Both follow dynamic bodies.
            if(floor.type==WAGON)at(g,0,0,0,0);
            else at(g,floor.x,floor.h,floor.z,0);
            switch(floor.type){
                case INCLINE: incline(g,floor);break;
                case WAGON: track(g);break;
                case CABINET: wardrobe(g,floor);break;
                default: pedestal(g,a,floor,i);
            }
            g.pop();
        }
        for(Piece socket:a.sockets)socket(g,socket);
        if(a.code.length()>0)for(int i=0;i<3;i++){
            at(g,a.keyX[i],0,a.keyZ[i],0);
            g.detail(24);
            g.cyl(0,.009f,0,.221f,.018f,IRON);
            g.cyl(0,.018f,0,.212f,.010f,BRASS);
            g.cyl(0,.022f,0,.193f,.007f,INK);
            g.pop();
        }
        for(int i=0;i<House.CODES.length;i++)if(House.riddleSource(i)==s.room){
            musicBox(g,i);
        }
        if(s.room==26)mouseHole(g);
        g.detail(12);
    }

    static void moving(Geo g,Quest s){
        Area a=s.area;
        g.detail(10);
        if(a.kind==0){
            for(int id=s.room-6;id<s.room;id++){
                int side=House.side(id);
                at(g,side*2.60f,0,House.doorZ(id),-side*90);
                doorway(g,s.status(id)>0,id%7+1,s.house.locks[id]);
                g.pop();
            }
            for(int step=-1;step<=1;step+=2){
                at(g,0,0,-step*10,step==1?0:180);
                doorway(g,s.house.unlocked(s.room+step*7),0,null);
                g.pop();
            }
        }else{
            at(g,0,0,3.75f,180);
            doorway(g,!s.free,0,null);
            g.pop();
            if(a.wagon!=null)train(g,a);
            if(a.pad!=null&&!a.pad.placed)wedgeDock(g,a.pad);
            if(a.board!=null)balanceBoard(g,a.board,a.powered());
            if(a.code.length()>0)for(int i=0;i<3;i++)pad(g,a,i,s.plate==i);
            summit(g,a);
        }
        for(Piece p:a.sockets)if(p.placed){
            g.detail(20);
            g.cyl(p.tx,.036f,p.tz,.189f,.006f,LIT);
            g.cyl(p.tx,.040f,p.tz,.162f,.004f,ENAMEL);
        }
        for(int i=0;i<s.count;i++){
            Piece p=s.active[i];
            if(p.kind==PAD)wedge(g,p,s.held==p);
            else piece(g,p,s.house.areas[p.origin]);
        }
        if(s.held!=null)harness(g,s,s.held);
        at(g,s.petX,s.petY+.008f,s.petZ,s.petYaw*radiansToDegrees);
        switch(s.danger.animal){
            case Dangers.DOG: Animals.dog(g,s.clock,s.petSpeed);break;
            case Dangers.RABBIT: Animals.rabbit(g,s.clock,s.petSpeed);break;
            case Dangers.PARROT: Animals.parrot(g,s.clock,1);break;
            case Dangers.CAT: Animals.cat(g,s.clock,s.petSpeed,s.danger.swipe);break;
        }
        g.pop();
        g.detail(12);
    }

    /**
     * Local +Z faces the room. The hinge is outside the usable 1.22 m aperture.
     * Every opened leaf swings away from the player, never into a crossing path.
     */
    private static void doorway(Geo g,boolean open,int number,Piece lock){
        g.detail(10);
        int color=open?LIT:lock==null?LOCKED:COLORS[lock.kind];
        if(number!=0){
            // The upper sign can be read from the opposite end of the wing.
            g.box(0,2.46f,.052f,.42f,.29f,.06f,WALNUT);
            g.box(0,2.46f,.086f,.366f,.254f,.022f,BRASS);
            g.box(0,2.46f,.101f,.332f,.227f,.015f,ENAMEL);
            digit(g,number,0,2.46f,.115f,.177f,IVORY);
            // Duplicate at eye level to avoid having to look straight up.
            g.box(.735f,.314f,.094f,.19f,.264f,.027f,BRASS);
            g.box(.735f,.314f,.113f,.164f,.236f,.017f,INK);
            digit(g,number,.735f,.314f,.129f,.146f,IVORY);
        }
        g.box(0,.008f,.076f,1.23f,.014f,.12f,OAK);
        g.box(0,.016f,.128f,1.13f,.004f,.015f,color);
        at(g,-.643f,0,-.015f,open?96:0);
        g.box(.643f,1.094f,0,1.282f,2.188f,.069f,WOOD|0x9d5a36);
        for(int i=0;i<2;i++){
            float y=.56f+1.07f*i;
            g.box(.643f,y,.044f,1.02f,.85f,.032f,WALNUT);
            g.box(.643f,y,.066f,.964f,.792f,.026f,WOOD|0xba7445);
            g.box(.643f,y,.081f,.882f,.704f,.018f,WOOD|0x995837);
        }
        face(g,1.20f,1.088f,.05f,.056f,.036f,BRASS);
        g.rod(1.2f,1.088f,.07f,1.2f,1.088f,.135f,.021f,BRASS);
        g.rod(1.2f,1.088f,.133f,1.035f,1.088f,.133f,.022f,GOLD);
        if(!open){
            // A real padlock with a recessed keyway. Its enamel matches the floor socket.
            for(int i=-1;i<=1;i+=2)g.box(.643f+i*.081f,.441f,.121f,.037f,.128f,.038f,BRASS);
            g.box(.643f,.498f,.121f,.185f,.036f,.038f,GOLD);
            g.box(.643f,.307f,.123f,.274f,.22f,.057f,BRASS);
            g.box(.643f,.307f,.158f,.234f,.182f,.022f,color);
            face(g,.643f,.335f,.174f,.032f,.015f,INK);
            g.box(.643f,.291f,.177f,.033f,.077f,.01f,INK);
        }
        g.pop();
    }

    private static void mouseHole(Geo g){
        at(g,-1.25f,0,3.61f,180);
        // The opening is only tall enough for the unprotected hamster.
        g.detail(24);
        face(g,0,.10f,.012f,.142f,.03f,WALNUT);
        g.box(0,.052f,.012f,.282f,.103f,.028f,WALNUT);
        face(g,0,.094f,.033f,.113f,.021f,0x130f1a);
        g.box(0,.049f,.034f,.226f,.098f,.021f,0x130f1a);
        g.box(0,.006f,.114f,.226f,.012f,.137f,WOOD|0x4e3025);
        for(int i=0;i<6;i++){
            float x=.018f*sin(i*3.7f),z=.155f+.071f*i;
            g.detail(8);g.ell(x,.017f,z,.011f,.01f,.021f,0xd8a153);
            g.ell(x,.019f,z,.003f,.009f,.018f,0xffecb8);
        }
        g.pop();
    }

    // Start at the height of the +Z edge. In deck coordinates y=0 is the
    // rolling surface; its -Z edge is exactly one rise above the +Z edge.
    private static float tilt(Geo g,float depth,float rise){
        g.move(0,rise*.5f,0);
        g.rx((float)Math.atan2(rise,depth)*radiansToDegrees);
        return (float)Math.sqrt(depth*depth+rise*rise);
    }

    private static void wedgeSides(Geo g,float w,float d,float rise,int color){
        for(int side=-1;side<=1;side+=2){
            float x=side*w*.5f,z=side*d*.5f;
            g.tri(x,0,z,x,0,-z,x,rise,-d*.5f,color);
        }
        g.box(0,rise*.5f,-d*.5f+.004f,w,rise,.008f,color);
    }

    private static void incline(Geo g,Surface p){
        float w=p.w,d=p.d;
        wedgeSides(g,w-.008f,d,p.delta,WALNUT);
        if(p.h>0)g.box(0,-p.h*.5f,0,w-.008f,p.h,d,WALNUT);
        float len=tilt(g,d,p.delta);
        g.box(0,-.005f,0,w,.01f,len,BIRCH);
        int n=Math.max(3,Math.round(len/.11f));
        for(int i=0;i<n;i++){
            float z=((i+.5f)/n-.5f)*len;
            g.box(0,.0005f,z,w-.045f,.001f,len/n-.005f,(i%2==0)?OAK:WOOD|0xc88753);
        }
        for(int side=-1;side<=1;side+=2)g.box(side*(w*.5f-.021f),.001f,0,.026f,.002f,len,BRASS);
    }

    private static void pedestal(Geo g,Area a,Surface p,int index){
        float w=p.w,d=p.d,h=p.h;
        int accent=PALETTE[(a.id+index)%PALETTE.length];
        if(a.kind==BRIDGE){
            // Cross-braced supports under individually cut boards.
            for(int side=-1;side<=1;side+=2){
                for(int i=-1;i<=1;i+=2)g.box(i*(w*.5f-.076f),-h*.5f,side*(d*.5f-.059f),.081f,h,.072f,WALNUT);
                g.push();g.move(0,-h*.5f,side*(d*.5f-.072f));
                g.rz(side*atan2(h-.08f,w-.125f)*radiansToDegrees);
                g.box(0,0,0,(float)Math.sqrt(sq(w-.125f)+sq(h-.08f)),.054f,.05f,OAK);g.pop();
                g.box(side*(w*.5f-.078f),-.078f,0,.084f,.08f,d,WALNUT);
            }
            for(int i=0;i<5;i++){
                float z=(i-2)*d/5;
                g.box(0,-.026f,z,w,.052f,d/5-.004f,i%2==0?BIRCH:OAK);
                for(int side=-1;side<=1;side+=2)g.cyl(side*(w*.5f-.074f),-.002f,z,.009f,.006f,IRON);
            }
        }else if(a.id==10||a.id==14){
            // Bound books, including gilt rules and the edge of each page block.
            int n=Math.max(1,(int)(h/.105f));
            float t=h/n;
            for(int k=0;k<n;k++){
                float y=-h+t*k;
                int c=PALETTE[(index+k+2)%6];
                g.box(0,y+t*.5f,-.017f,w-.022f,t-.008f,d-.036f,IVORY);
                g.box(0,y+.006f,0,w,.012f,d,c|CLOTH);
                g.box(0,y+t-.006f,0,w,.012f,d,c|CLOTH);
                g.box(0,y+t*.5f,d*.5f-.02f,w,t,.04f,c|CLOTH);
                for(int side=-1;side<=1;side+=2){
                    g.box(side*(w*.5f-.062f),y+t*.5f,d*.5f,.014f,t*.94f,.005f,BRASS);
                }
            }
        }else{
            // Chests and drawers with lipped lids and fitted handles.
            int body=a.id==0?WOOD|0x864129:a.kind==STAIR||a.kind==CLOSET?CLOTH|accent:OAK;
            g.box(0,-h*.5f,0,w-.023f,h-.022f,d-.024f,body);
            g.box(0,-h+.018f,0,w,.036f,d,WALNUT);
            g.box(0,-.048f,0,w-.008f,.018f,d-.008f,BRASS);
            g.box(0,-.021f,0,w,.042f,d,a.id==0?WALNUT:BIRCH);
            int n=Math.max(1,(int)(h/.285f));
            float height=(h-.08f)/n;
            for(int i=0;i<n;i++){
                float y=-.056f-(i+.5f)*height;
                g.box(0,y,d*.5f-.008f,w-.079f,height-.014f,.013f,body);
                if(a.id==0){
                    g.box(0,y+.027f,d*.5f,.117f,.113f,.023f,BRASS);
                    g.box(0,y+.041f,d*.5f+.013f,.055f,.076f,.02f,IRON);
                }else{
                    for(int side=-1;side<=1;side+=2)
                        g.box(side*.092f,y,d*.5f+.008f,.02f,.038f,.03f,BRASS);
                    g.box(0,y,d*.5f+.028f,.203f,.019f,.021f,GOLD);
                }
            }
            for(int side=-1;side<=1;side+=2){
                g.box(side*(w*.5f-.024f),-h*.5f,d*.5f-.007f,.035f,h-.061f,.015f,BRASS);
                g.box(side*(w*.5f-.05f),-.003f,0,.036f,.008f,d-.028f,body);
            }
        }
        g.detail(12);
    }

    private static void wardrobe(Geo g,Surface p){
        float w=p.w,d=p.d,h=p.h;
        g.box(0,-h*.5f,-.028f,w-.044f,h-.06f,d-.056f,WALNUT);
        for(int j=0;j<4;j++){
            float x=(j-1.5f)*w/4,z=d*.5f;
            g.box(x,-h*.5f,z-.04f,w*.25f-.016f,h-.133f,.05f,OAK);
            for(int i=-1;i<=1;i+=2){
                g.box(x+.35f*i,-h*.5f,z-.012f,.042f,h-.28f,.029f,WALNUT);
                g.box(x,-h*.5f+.87f*i,z-.012f,.706f,.043f,.028f,WALNUT);
            }
            g.box(x,-1.15f,z-.012f,.68f,.041f,.026f,WALNUT);
            g.ell(x+(j%2==0?.29f:-.29f),-1,z+.007f,.031f,.085f,.039f,GOLD);
        }
        g.box(0,-.036f,0,w,.072f,d,WALNUT);
        g.box(0,-.086f,0,w-.02f,.032f,d-.02f,BRASS);
        g.box(0,-h+.05f,0,w,.1f,d,WALNUT);
    }

    // A narrow funicular. The rails flank the usable deck, leaving its centre
    // open when it rises or rolls away. Track ends are fixed in world space.
    private static void track(Geo g){
        g.detail(8);
        for(int side=-1;side<=1;side+=2){
            float x=side*.457f;
            g.rod(x,.017f,1.11f,x,.927f,-1.37f,.014f,STEEL);
            g.rod(x,.009f,1.11f,x,.919f,-1.37f,.019f,IRON);
            for(int j=0;j<11;j++){
                float u=j*.10f,z=1.11f-2.48f*u,h=.016f+.91f*u;
                g.box(x,h-.031f,z,.107f,.024f,.071f,OAK);
                if(j>0&&j%2==0){
                    g.box(x,(h-.04f)*.5f,z,.042f,h-.04f,.043f,WALNUT);
                    g.box(x,.025f,z,.091f,.05f,.094f,IRON);
                    g.rod(x,h-.065f,z,x,.015f,z+.27f,.016f,OAK);
                }
            }
        }
    }

    private static void train(Geo g,Area a){
        Surface p=a.wagon;
        at(g,p.x,p.h,p.z,0);
        g.detail(10);
        g.box(0,-.014f,0,p.w,.020f,p.d,ENAMEL);
        for(int i=-3;i<=3;i++)g.box(i*p.w/7,-.004f,0,p.w/7-.004f,.008f,p.d,i%2==0?BIRCH:OAK);
        for(int side=-1;side<=1;side+=2){
            g.box(.405f*side,-.007f,0,.03f,.014f,p.d,BRASS);
            g.box(0,-.001f,side*(p.d*.5f-.016f),.73f,.004f,.023f,IRON);
            // The centre wheels ride the incline while the passenger platform stays level.
            float x=side*.455f;
            g.rod(x-.052f,.037f,0,x+.052f,.037f,0,.045f,IRON);
            g.rod(x-.054f,.037f,0,x+.054f,.037f,0,.033f,LOCKED);
            g.rod(x-.056f,.037f,0,x+.056f,.037f,0,.011f,BRASS);
        }
        // Offset engine so the player can roll off the forward edge of the deck.
        g.move(.55f*a.flip,.008f,.012f);
        g.box(0,.074f,0,.232f,.047f,.584f,LOCKED);
        g.rod(0,.176f,.147f,0,.176f,-.255f,.097f,ENAMEL);
        for(int i=0;i<3;i++){
            float z=-.241f+i*.156f;
            face(g,0,.176f,z,.10f,.013f,BRASS);
        }
        g.cyl(0,.322f,-.164f,.039f,.122f,IRON);
        g.cone(0,.396f,-.164f,.039f,.059f,.046f,IRON);
        g.cyl(0,.420f,-.164f,.063f,.013f,BRASS);
        g.box(0,.173f,.189f,.212f,.14f,.198f,LOCKED);
        for(int x=-1;x<=1;x+=2)for(int z=-1;z<=1;z+=2)
            g.box(.096f*x,.29f,.181f+.084f*z,.023f,.175f,.023f,LOCKED);
        g.box(0,.38f,.18f,.279f,.029f,.256f,IRON);
        g.box(0,.398f,.18f,.25f,.01f,.25f,BRASS);
        face(g,0,.18f,.296f,.054f,.022f,BRASS);
        face(g,0,.18f,.313f,.039f,.016f,a.powered()?LIT:LOCKED);
        for(int side=-1;side<=1;side+=2){
            float x=side*.105f;
            for(int j=-1;j<=1;j++){
                float z=j*.189f;
                g.rod(x-.023f,.059f,z,x+.023f,.059f,z,.062f,INK);
                g.rod(x-.025f,.059f,z,x+.025f,.059f,z,.046f,0xd6372c);
                g.rod(x-.027f,.059f,z,x+.027f,.059f,z,.015f,GOLD);
            }
            g.box(x*1.282f,.06f+.024f*sin(p.z*17),.024f*cos(p.z*17),.012f,.014f,.408f,STEEL);
        }
        g.pop();
    }

    private static void balanceBoard(Geo g,Surface p,boolean powered){
        float w=p.w,axle=p.h+p.delta*.5f-.078f;
        at(g,p.x,0,p.z,0);
        g.detail(10);
        if(axle>0){
            g.rod(-w*.5f,axle,0,w*.5f,axle,0,.056f,WALNUT);
            for(int side=-1;side<=1;side+=2){
                float x=side*w*.5f;
                g.box(x*.84f,axle*.5f,0,.075f,axle,.103f,IRON);
                g.rod(x,axle,0,x+.054f*side,axle,0,.056f,BRASS);
                g.rod(x+.054f*side,axle,0,x+.059f*side,axle,0,.038f,IRON);
            }
        }
        g.move(0,p.h,0);
        float len=tilt(g,p.d,p.delta);
        g.box(0,-.012f,0,w,.024f,len,WALNUT);
        for(int i=-2;i<=2;i++)g.box(i*w/5,.0005f,0,w/5-.006f,.001f,len-.01f,i%2==0?OAK:BIRCH);
        for(int side=-1;side<=1;side+=2){
            g.box(side*(w*.5f-.025f),.001f,0,.028f,.002f,len,BRASS);
            g.box(side*(w*.5f-.025f),.0025f,0,.014f,.002f,len-.03f,powered?LIT:LOCKED);
        }
        g.box(0,.001f,0,w*.50f,.002f,len*.82f,CLOTH|(powered?ENAMEL:LOCKED));
        chevrons(g,.003f,IVORY);
        g.pop();
    }

    // A narrow strip of the luminous band around a held round object.
    private static void strip(Geo g,int index,int count,float r,float y,float r2,float y2,int color){
        float a=index*PI2/count,b=(index+1)*PI2/count;
        float x=sin(a),z=cos(a),u=sin(b),v=cos(b);
        g.tri(x*r,y,z*r,x*r2,y2,z*r2,u*r2,y2,v*r2,color);
        g.tri(x*r,y,z*r,u*r2,y2,v*r2,u*r,y,v*r,color);
    }

    // Mark the uphill direction (-Z) on both the tread and the empty dock.
    private static void chevrons(Geo g,float y,int color){
        for(int i=0;i<2;i++)for(int side=-1;side<=1;side+=2){
            float x=side*.14f,z=i*.114f-.12f;
            g.tri(0,y,z,x,y,z+.080f,x,y,z+.128f,color);
            g.tri(0,y,z,x,y,z+.128f,0,y,z+.048f,color);
        }
    }

    private static void wedgeDock(Geo g,Piece p){
        at(g,p.tx,0,p.tz,0);
        // Inlaid strips clear the patterned rugs. The solid bar is the high end.
        int amber=GLOW|0xffbb49;
        for(int side=-1;side<=1;side+=2){
            float x=side*(WEDGE_W*.5f-.018f);
            g.box(x,.015f,0,.036f,.003f,WEDGE_D,ENAMEL);
            for(int i=0;i<8;i++)
                g.box(x,.017f,((i+.5f)/8-.5f)*WEDGE_D,.021f,.002f,WEDGE_D*.09f,amber);
            g.box(0,.015f,side*(WEDGE_D*.5f-.018f),WEDGE_W-.072f,.003f,.036f,ENAMEL);
            g.box(0,.017f,side*(WEDGE_D*.5f-.018f),WEDGE_W-.040f,.002f,.022f,side<0?amber:BRASS);
        }
        g.box(0,.015f,0,.347f,.003f,.31f,ENAMEL);
        chevrons(g,.018f,amber);
        g.pop();
    }

    private static void wedge(Geo g,Piece p,boolean held){
        at(g,p.x,0,p.z,0);
        float w=WEDGE_W,d=WEDGE_D,h=WEDGE_H;
        wedgeSides(g,w,d,h,ENAMEL);
        int trim=p.placed||held?LIT:GOLD;
        // Painted side cheeks, with recessed handholds and brass end plates.
        g.detail(8);
        for(int side=-1;side<=1;side+=2){
            float x=side*(w*.5f+.001f),z=side*d*.40f;
            g.tri(x,.025f,z,x,.025f,-z,x,h*.82f,-d*.40f,0x259e9c);
            g.box(x,.112f,-d*.255f,.007f,.062f,.252f,BRASS);
            g.box(x+side*.004f,.112f,-d*.255f,.008f,.042f,.226f,INK);
            for(int j=-1;j<=1;j+=2)
                g.rod(x,.112f,-d*.255f+j*.142f,x+.007f*side,.112f,-d*.255f+j*.142f,.010f,trim);
            g.box(x*.82f,h*.48f,-d*.5f,.043f,h*.87f,.005f,BRASS);
        }
        float len=tilt(g,d,h);
        g.box(0,-.006f,0,w,.012f,len,WALNUT);
        for(int i=0;i<12;i++){
            float z=((i+.5f)/12-.5f)*len;
            g.box(0,.0005f,z,w-.046f,.001f,len/12-.004f,i%2==0?OAK:BIRCH);
        }
        for(int side=-1;side<=1;side+=2){
            float x=side*(w*.5f-.027f);
            g.box(x,.001f,0,.039f,.002f,len,ENAMEL);
            g.box(x,.0025f,0,.018f,.002f,len-.018f,trim);
        }
        g.box(0,.0015f,0,w*.52f,.0015f,len-.042f,CLOTH|0x12485a);
        for(int i=-1;i<=1;i++){
            at(g,0,0,len*i*.29f,0);
            chevrons(g,.003f,p.placed?LIT:GLOW|0xffcd50);
            g.pop();
        }
        g.pop();
    }

    private static void wedgeClips(Geo g,Quest s,Piece p,float fx,float fz){
        // Use the edge facing the player. Endpoints move up the slope on side grabs.
        boolean end=Math.abs(fz)*WEDGE_W>Math.abs(fx)*WEDGE_D;
        float sign=(end?fz:fx)>0?1:-1;
        g.detail(6);
        for(int side=-1;side<=1;side+=2){
            float x=end?-sign*side*WEDGE_W*.35f:-sign*(WEDGE_W*.5f-.027f);
            float z=end?-sign*(WEDGE_D*.5f-.068f):sign*side*WEDGE_D*.20f;
            float y=WEDGE_H*(.5f-z/WEDGE_D)+.007f;
            g.rod(s.x+.111f*fx-.082f*side*fz,s.y-.044f,s.z+.111f*fz+.082f*side*fx,
                  p.x+x,y,p.z+z,.0026f,LIT);
            g.cyl(p.x+x,y,p.z+z,.013f,.014f,GOLD);
        }
    }

    /** The two clips follow the actual body, including lag against a wall on a turn. */
    private static void harness(Geo g,Quest s,Piece p){
        float dx=p.x-s.x,dz=p.z-s.z;
        float distance=(float)Math.sqrt(dx*dx+dz*dz);
        if(p.kind==PAD){
            if(distance>.0001f)wedgeClips(g,s,p,dx/distance,dz/distance);
            return;
        }
        float y=p.y-s.y;
        at(g,s.x,s.y,s.z,-atan2(dx,-dz)*radiansToDegrees);
        g.detail(6);
        for(int side=-1;side<=1;side+=2){
            float x=side*p.r*.60f,z=p.r*.80f-distance;
            g.rod(.082f*side,-.044f,-.111f,x,y,z,.0026f,LIT);
            g.rod(x,y-.011f,z,x,y+.011f,z,.009f,GOLD);
        }
        g.move(0,y,-distance);
        for(int i=0;i<36;i++)if(i%3!=2)
            strip(g,i,36,p.r+.009f,0,p.r+.009f,.008f,LIT);
        g.pop();
    }

    private static void summit(Geo g,Area a){
        Surface top=a.summit;
        int color=a.reached?LIT:GOLD;
        at(g,top.x,top.h,top.z+top.d*.244f,0);
        g.detail(16);
        g.cyl(0,.003f,0,.158f,.006f,BRASS);
        g.cyl(0,.007f,0,.142f,.004f,ENAMEL);
        for(int i=0;i<10;i++){
            float a0=i*PI/5,a1=(i+1)*PI/5,r=i%2==0?.124f:.059f;
            float s=.183f-r;
            g.tri(0,.010f,0,r*sin(a0),.010f,-r*cos(a0),s*sin(a1),.010f,-s*cos(a1),color);
        }
        // Inlaid strip on the vertical face, visible before reaching the top.
        g.box(0,-.022f,top.d*.256f+.004f,top.w*.72f,.019f,.009f,color);
        g.pop();
    }

    private static void musicBox(Geo g,int room){
        String code=House.CODES[room];
        at(g,House.riddleX(room),0,-3.45f,0);
        g.detail(16);
        g.cyl(0,.018f,0,.125f,.036f,WALNUT);
        g.cone(0,.048f,0,.103f,.050f,.038f,BRASS);
        g.cyl(0,.181f,0,.023f,.241f,BRASS);
        g.cyl(0,.248f,0,.04f,.028f,GOLD);
        g.box(0,.359f,0,.548f,.236f,.067f,WALNUT);
        g.box(0,.359f,.035f,.513f,.204f,.016f,BRASS);
        g.box(0,.359f,.046f,.493f,.184f,.016f,ENAMEL);
        // Brass winding key, room number and the complete left-to-right tune.
        g.rod(.269f,.359f,0,.318f,.359f,0,.012f,BRASS);
        for(int i=-1;i<=1;i+=2)g.ell(.321f,.359f+i*.025f,0,.009f,.035f,.026f,GOLD);
        digit(g,room%7+1,0,.413f,.059f,.055f,IVORY);
        for(int i=0;i<code.length();i++){
            float x=(i-(code.length()-1)*.5f)*.078f;
            face(g,x,.326f,.06f,.036f,.013f,BRASS);
            face(g,x,.326f,.071f,.030f,.012f,KEYPAD[code.charAt(i)-'0']|GLOW);
            face(g,x-.008f,.335f,.078f,.006f,.003f,IVORY);
        }
        g.pop();
    }

    private static void pad(Geo g,Area a,int i,boolean down){
        at(g,a.keyX[i],down?.023f:.034f,a.keyZ[i],0);
        g.detail(20);
        g.cyl(0,0,0,.183f,.011f,KEYPAD[i]);
        int c=a.tuned()?LIT:IVORY;
        if(i==0){
            g.detail(8);
            for(int j=0;j<5;j++){
                float t=j*PI2/5;
                g.cyl(.061f*sin(t),.008f,.061f*cos(t),.047f,.004f,c);
            }
            g.cyl(0,.011f,0,.034f,.004f,INK);
        }else if(i==1){
            for(int j=-1;j<=1;j+=2)for(int k=-2;k<=2;k++){
                at(g,.044f*k,.009f,.034f*j+.015f*sin(k*PI*.5f),-24*cos(k*PI*.5f));
                g.box(0,0,0,.05f,.004f,.017f,c);g.pop();
            }
        }else{
            g.cyl(0,.009f,0,.064f,.004f,c);
            for(int k=0;k<8;k++){
                g.ry(45);g.box(.10f,.009f,0,.036f,.004f,.018f,c);
            }
        }
        g.pop();
    }

    private static void socket(Geo g,Piece p){
        at(g,p.tx,0,p.tz,0);
        g.detail(24);
        g.cyl(0,.011f,0,.203f,.022f,IRON);
        g.cyl(0,.022f,0,.194f,.008f,BRASS);
        g.cyl(0,.027f,0,.184f,.007f,COLORS[p.kind]|GLOW);
        g.cyl(0,.031f,0,.132f,.004f,INK);
        // Raised crest repeats the outline of the required object.
        at(g,0,.035f,0,0);
        int color=COLORS[p.kind];
        g.detail(12);
        switch(p.kind){
            case RED:
                g.cyl(0,0,0,.103f,.005f,color);
                g.box(0,.004f,0,.197f,.004f,.022f,IVORY);
                break;
            case CYAN:
                g.box(0,0,0,.139f,.004f,.096f,color);
                for(int i=-1;i<=1;i+=2)g.box(i*.078f,0,0,.025f,.005f,.158f,color);
                for(int i=-2;i<=2;i++)g.box(i*.021f,.004f,0,.007f,.004f,.094f,IVORY);
                break;
            case SUN:
                g.cyl(0,0,0,.078f,.005f,color);
                for(int j=0;j<10;j++){g.ry(36);g.box(.09f,0,0,.038f,.005f,.037f,color);}
                g.cyl(0,.004f,0,.032f,.004f,INK);
                break;
            case LIME:
                g.box(0,0,0,.126f,.004f,.162f,color);
                for(int i=-1;i<=1;i+=2)g.box(0,.004f,i*.049f,.147f,.004f,.015f,IVORY);
                break;
            case VIOLET:
                for(int i=0;i<4;i++){
                    g.tri(0,.005f,0,.109f,0,0,0,0,.109f,i%2==0?color:0xd193ff);g.ry(90);
                }
                break;
            case CORAL:
                g.box(0,0,.026f,.177f,.005f,.092f,color);
                g.box(0,0,-.078f,.118f,.005f,.026f,color);
                for(int i=-1;i<=1;i+=2)g.box(.046f*i,0,-.04f,.024f,.005f,.066f,color);
                break;
            case INDIGO:
                g.cyl(0,0,0,.078f,.004f,color);
                g.ry(32);g.box(0,.004f,0,.242f,.004f,.023f,IVORY);
                break;
            case SNOW:
                g.cyl(0,0,0,.086f,.004f,color);
                g.cyl(.014f,.004f,.008f,.057f,.004f,0xa4bdc2);
                g.cyl(-.015f,.008f,-.021f,.024f,.004f,0xffffff);
                break;
        }
        g.pop();
        g.detail(6);
        for(int i=0;i<8;i++){
            g.ry(45);g.cyl(.19f,.026f,0,.008f,.009f,STEEL);
        }
        if(p.dest!=p.origin){
            at(g,0,.032f,.159f,0);g.rx(-90);
            route(g,p,.035f);g.pop();
        }
        g.pop();
    }

    /** Destination mark cast into the component and repeated on its matching cup. */
    private static void route(Geo g,Piece p,float r){
        int n=p.door>=0?p.door%7+1:House.hallId(p.dest)?0:p.dest%7+1;
        g.detail(12);
        face(g,0,0,0,r,r*.16f,BRASS);
        face(g,0,0,r*.09f,r*.83f,r*.09f,ENAMEL);
        if(n>0)digit(g,n,0,0,r*.16f,r*1.22f,IVORY);
        else{
            face(g,0,r*.11f,r*.15f,r*.47f,r*.06f,GOLD);
            g.box(0,-.22f*r,.15f*r,.95f*r,.68f*r,.071f*r,GOLD);
            face(g,0,r*.11f,r*.19f,r*.26f,r*.05f,ENAMEL);
            g.box(0,-.22f*r,.19f*r,.52f*r,.71f*r,.059f*r,ENAMEL);
        }
    }

    private static void piece(Geo g,Piece p,Area source){
        // Axis follows the velocity heading. Roll is integrated by Physics only in contact.
        at(g,p.x,p.y,p.z,p.placed?0:-p.axis*radiansToDegrees);
        g.scale(p.r,p.r,p.r);
        // Show the gear teeth and serial number to the approaching player.
        // As the gear travels, align its axle with the direction of rolling.
        if(p.kind==SUN)g.ry(p.placed?77f:77f*Math.max(0,1-Math.abs(p.roll)*.55f));
        if(!p.placed)g.rx(p.roll*radiansToDegrees);
        g.detail(16);
        int color=COLORS[p.kind];
        float emblem=.965f;
        switch(p.kind){
            case RED:
                g.detail(24);
                g.ell(0,0,0,1,1,1,color);
                g.cyl(0,0,0,1.008f,.14f,IVORY);
                g.cyl(0,0,0,1.014f,.046f,GOLD);
                g.cyl(0,.984f,0,.21f,.033f,0xb2201d);
                emblem=1.012f;
                break;
            case CYAN:
                g.push();g.rz(90);
                g.cyl(0,0,0,.665f,1.34f,color|CLOTH);
                for(int i=-4;i<=4;i++)
                    g.cyl(0,i*.137f,0,.692f,.082f,(i%2==0?0x0d95a9:0x61d5da)|CLOTH);
                for(int side=-1;side<=1;side+=2){
                    g.cyl(0,side*.678f,0,.96f,.133f,color);
                    g.cyl(0,side*.746f,0,.819f,.046f,0x9fe6d8);
                    g.cyl(0,side*.78f,0,.28f,.077f,BRASS);
                    g.cyl(0,side*.831f,0,.16f,.05f,INK);
                }
                g.pop();emblem=.695f;
                break;
            case SUN:
                g.push();g.rz(90);
                g.cyl(0,0,0,.815f,.66f,color|METAL);
                for(int i=0;i<12;i++){g.ry(30);g.box(.865f,0,0,.249f,.621f,.219f,color|METAL);}
                for(int side=-1;side<=1;side+=2){
                    g.cyl(0,side*.36f,0,.614f,.071f,IRON);
                    g.cyl(0,side*.42f,0,.345f,.116f,GOLD);
                    g.cyl(0,side*.51f,0,.189f,.085f,INK);
                    for(int j=0;j<6;j++){
                        g.ry(60);g.box(.456f,side*.411f,0,.25f,.065f,.10f,color);
                    }
                }
                g.pop();g.ry(90);emblem=.556f;
                break;
            case LIME:
                g.cone(0,-.433f,0,.684f,.874f,.866f,color|WOOD);
                g.cone(0,.433f,0,.874f,.684f,.866f,color|WOOD);
                for(int side=-1;side<=1;side+=2){
                    g.cyl(0,side*.903f,0,.703f,.12f,WOOD|0xbce460);
                    g.cyl(0,side*.601f,0,.781f,.103f,IRON);
                    g.cyl(0,side*.604f,0,.788f,.032f,BRASS);
                }
                g.cyl(0,.969f,0,.506f,.033f,WOOD|0x718c39);
                emblem=.872f;break;
            case VIOLET:
                // Alternating gemstone facets with a narrow equatorial girdle.
                for(int j=0;j<8;j++){
                    int c=j%2==0?0xcc94ff:0x994ac8;
                    float x=.676f;
                    g.tri(0,.99f,0,.956f,.04f,0,x,.04f,-x,c);
                    g.tri(0,-.99f,0,.956f,-.04f,0,x,-.04f,-x,j%2==0?color:0x813bae);
                    g.ry(45);
                }
                g.detail(8);g.cyl(0,0,0,.966f,.08f,0xe2b2ff);
                emblem=.966f;break;
            case CORAL:
                if(source.kind==SPRING && source.drive==p){
                    // Heavy miniature iron. The wide dark sole and hollow handle
                    // echo the counterweight engraved in the orange socket.
                    g.box(0,-.798f,0,1.44f,.234f,1.22f,IRON);
                    g.box(0,-.609f,0,1.385f,.15f,1.185f,STEEL);
                    g.box(0,-.245f,0,1.305f,.601f,1.152f,color);
                    for(int side=-1;side<=1;side+=2)
                        g.rod(side*.458f,0,0,side*.395f,.645f,0,.114f,IRON);
                    g.rod(-.495f,.665f,0,.495f,.665f,0,.163f,WOOD|0xda6727);
                    g.cyl(0,.127f,0,.199f,.192f,BRASS);
                    emblem=.577f;
                }else{
                    g.cone(0,-.272f,0,.88f,.636f,1.336f,color|METAL);
                    g.cyl(0,-.933f,0,.893f,.115f,IRON);
                    g.cyl(0,.394f,0,.648f,.098f,GOLD);
                    for(int i=-1;i<=1;i+=2)g.box(i*.337f,.625f,0,.169f,.445f,.16f,IRON);
                    g.box(0,.845f,0,.846f,.18f,.159f,IRON);
                    emblem=.764f;
                }
                break;
            case INDIGO:
                g.ell(0,0,0,.775f,.775f,.775f,color);
                g.push();g.rz(28);
                g.cyl(0,0,0,1.014f,.084f,BRASS);
                g.cyl(0,0,0,1.021f,.027f,IVORY);
                for(int side=-1;side<=1;side+=2)g.cyl(0,.802f*side,0,.181f,.281f,BRASS);
                g.pop();emblem=1.021f;
                break;
            case SNOW:
                g.detail(20);
                g.ell(0,0,0,1,1,1,color|METAL);
                g.ell(-.33f,.368f,.846f,.196f,.159f,.062f,GLOW|0xffffff);
                g.ell(-.036f,.579f,.801f,.069f,.061f,.039f,0xffffff);
                emblem=1;break;
        }
        if(p.dest!=p.origin){
            for(int side=-1;side<=1;side+=2){
                at(g,0,0,side*emblem,side<0?180:0);route(g,p,.352f);g.pop();
            }
        }
        g.pop();
    }
}
