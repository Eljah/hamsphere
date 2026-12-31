package io.github.eljah.hamsphere;

import static java.lang.Math.*;
import static io.github.eljah.hamsphere.Geo.*;

/** Twenty-four rooms and four wings, in metres. A placed prop's front faces local +Z. */
public final class Interiors {
    private static final int OAK=WOOD|0xb66f3d, WALNUT=WOOD|0x6e3925, DARK=WOOD|0x44221f;
    private static final int BRASS=METAL|0xdba752, IRON=METAL|0x343437, PEWTER=METAL|0x99a4a3;
    private static final int IVORY=0xffedcf, TRIM=WOOD|0xefdfbf, INK=0x28232a;
    private static final int LAMP=GLOW|0xffdf91, LINEN=CLOTH|0xf3e4cc;
    private static final int JADE=CLOTH|0x306b63, WINE=CLOTH|0x9d3e36, OCHRE=CLOTH|0xe59e42;
    private static final int NAVY=CLOTH|0x334767, SKY=CLOTH|0x70a7b0;
    private static final int[] BOOKS={0x8a3136,0xdbaa54,0x285d64,0x44272a,0xb0603d,0x567775,0x42506b,0xc9805a};
    // Each row corresponds to a wing, including its connecting hall.
    private static final int[] WALLS={
        0xd1c397,0xb9d5db,0xdde2ca,0x839991,0xf2d5a8,0xc2836c,0xf2d7ae,
        0xe4b782,0xb5bfa5,0xe0ebbf,0xb59c78,0xb9dbe0,0xe8c26c,0xd6e9dc,
        0xe3dccc,0xd0a4ae,0x6a8a89,0xddc69c,0xb7d6df,0xeed9b4,0x9daaad,
        0x448d95,0xe4bd94,0x71363d,0x31415c,0xbfb5b1,0xd7b2a7,0x3a506a};
    private static final int[] PANELS={
        0x697c69,0x7397a4,0x8cbbb3,0x744736,0x4f9182,0x70352f,0x7e402e,
        0x843a35,0x846047,0x48796b,0x54352e,0x428893,0x4094a6,0x498e86,
        0xa38465,0x7a485e,0x4a3535,0x707c85,0x426787,0x916244,0x475769,
        0x264e67,0x855742,0x461c2b,0x25243a,0x735652,0x957481,0x263447};
    private static final int[] DRAPES={
        JADE,WINE,SKY,OCHRE,JADE,WINE,WINE, WINE,NAVY,LINEN,WINE,SKY,JADE,JADE,
        LINEN,JADE,OCHRE,NAVY,WINE,WINE,OCHRE, SKY,WINE,WINE,NAVY,OCHRE,NAVY,NAVY};
    private static final int[] SIDES={-1,1};

    // Solid columns (x,z,width,depth,top). Raised fittings overlap their bases.
    private static final float[][][] BLOCKS={
        { {-2.64f,-3f,.55f,.55f,1.63f}, {-2.65f,-.65f,1.02f,2.48f,.46f},
          {-2.94f,-.65f,.27f,2.05f,.97f}, {-2.65f,-1.77f,.93f,.21f,.77f}, {-2.65f,.47f,.93f,.21f,.77f},
          {-2.7f,1.04f,.37f,.37f,1.60f}, {-2.58f,2.46f,.99f,1.05f,.35f}, {-2.82f,2.68f,.45f,.43f,.95f},
          {2.58f,-3.35f,1.22f,.78f,1.038f}, {2.89f,-.49f,.64f,2.36f,.52f},
          {2.89f,-.49f,.54f,.924f,1.118f}, {2.87f,-1.51f,.28f,.253f,.984f}, {2.87f,.53f,.28f,.253f,.984f},
          {2.63f,1.74f,.98f,1.10f,.36f}, {2.95f,1.84f,.30f,.75f,.99f}, {2.86f,3.17f,.56f,.56f,1.82f} },
        { {-2.62f,-3.22f,.96f,.68f,.96f}, {-2.84f,-3.22f,.33f,.33f,1.412f},
          {-2.82f,-.7f,.64f,1.50f,.61f}, {-2.47f,.54f,.52f,.50f,.688f},
          {-2.67f,2.36f,.94f,1.17f,.506f}, {-2.67f,2.36f,.16f,.71f,1.12f},
          {2.61f,-1.88f,1.08f,2.12f,1.78f}, {2.92f,1.23f,.54f,1.80f,1.063f},
          {2.92f,.704f,.35f,.35f,1.547f}, {2.61f,2.9f,.76f,.76f,.485f}, {2.61f,2.9f,.29f,.66f,.955f} },
        { {-2.76f,-2.66f,.75f,.73f,1.81f}, {-2.78f,-.95f,.72f,2.6f,.854f},
          {-2.55f,1.1f,.72f,.56f,.466f}, {-2.89f,2.68f,.55f,1.47f,2.164f},
          {2.90f,-2.3f,.57f,1.60f,.873f}, {2.69f,.80f,.61f,.62f,.466f}, {2.8f,2.58f,.74f,1.49f,.858f} },
        { {-2.69f,-3.08f,.50f,.5f,1.63f}, {-2.81f,-.78f,.76f,1.94f,.79f},
          {-2.88f,-1.443f,.36f,.36f,1.282f}, {-2.30f,-.71f,.58f,.57f,.406f}, {-2.08f,-.75f,.13f,.48f,1.06f},
          {-2.63f,1.2f,.66f,.66f,1.21f}, {-2.62f,2.78f,.9f,.85f,.733f}, {2.94f,-.10f,.51f,6.53f,2.557f} },
        { {-2.64f,-2.15f,1.07f,2.10f,.596f}, {-2.64f,-3.14f,1.07f,.12f,1.29f}, {-2.64f,-2.84f,.87f,.39f,.853f},
          {-2.87f,-.68f,.61f,.62f,.544f}, {-2.84f,-.77f,.34f,.34f,.95f}, {-2.62f,1.23f,.72f,.48f,.466f},
          {-2.70f,2.97f,.64f,.64f,1.63f}, {2.74f,-2.68f,.72f,.76f,.608f}, {2.72f,-2.68f,.34f,.34f,1.04f},
          {2.88f,-.58f,.6f,1.78f,.868f}, {2.55f,1.66f,.91f,.91f,.328f}, {2.89f,1.65f,.22f,.74f,.889f},
          {2.88f,3f,.55f,.55f,1.77f} }
    };

    public static float[][] obstacles(int room) {
        if(room<4) return BLOCKS[room];
        if(room==26) return BLOCKS[4];
        return RoomPlans.blocks[room];
    }

    public static void build(Geo g,int room) {
        Interiors home=new Interiors(g,room);
        g.push();
        g.detail(10);
        if(room%7==6) home.corridor();
        else home.shell();
        switch(room) {
            case 0: home.living(); break;
            case 1: home.nursery(); break;
            case 2: home.laundry(); break;
            case 3: home.study(); break;
            case 26: home.bedroom(); break;
            default:
                for(RoomPlans.Placement piece:RoomPlans.plan[room]) {
                    home.at(piece.x,0,piece.z,piece.yaw);
                    home.furniture(piece.type);
                    home.end();
                }
        }
        g.detail(12);
        g.pop();
    }

    private final Geo g;
    private final int room;

    private Interiors(Geo g,int room) { this.g=g; this.room=room; }

    private void at(double x,double y,double z,double yaw) {
        g.push();
        g.move((float)x,(float)y,(float)z);
        if(yaw!=0) g.ry((float)yaw);
    }
    private void end() { g.pop(); }

    private void b(double x,double y,double z,double w,double h,double d,int c) {
        g.box((float)x,(float)y,(float)z,(float)w,(float)h,(float)d,c);
    }
    private void e(double x,double y,double z,double w,double h,double d,int c) {
        g.ell((float)x,(float)y,(float)z,(float)w,(float)h,(float)d,c);
    }
    private void tube(double x,double y,double z,double r,double h,int c) {
        g.cyl((float)x,(float)y,(float)z,(float)r,(float)h,c);
    }
    private void taper(double x,double y,double z,double r,double rr,double h,int c) {
        g.cone((float)x,(float)y,(float)z,(float)r,(float)rr,(float)h,c);
    }
    private void rod(double x,double y,double z,double a,double m,double n,double r,int c) {
        g.rod((float)x,(float)y,(float)z,(float)a,(float)m,(float)n,(float)r,c);
    }
    private void kit(String data,double w,double h,double d,int... colors) {
        FurnitureKit.draw(g,data,(float)w,(float)h,(float)d,colors);
    }

    private boolean tiled() { return room==2 || room==4 || room==9 || room==11 || room==13 || room==21; }

    private void shell() {
        b(0,-.067,0,6.6,.134,7.6,tiled()?TILE|0xd4dfd8:FLOOR|((room/7)%2==0?0xc78853:0xad7248));
        b(0,3.16,0,6.6,.12,7.6,room==24?0x263055:0xfff1dc);
        at(3.25,0,0,-90); wall(7.5); end();
        at(-3.25,0,-.85,90);
        if(room==23) { at(-.85,0,0,0); wall(7.5); end(); }
        else window();
        end();
        at(0,0,3.75,180);
        for(int s:SIDES) { at(s*1.95,0,0,0); wall(2.60); end(); }
        casing();
        end();
        at(0,0,-3.75,0);
        wall(6.5);
        switch(room) {
            case 0:
                at(-1.23,1.98,.054,0); clock(); end();
                at(1.30,1.98,.054,0); flowerPrint(); end();
                break;
            case 1: case 12: case 22:
                at(0,1.99,.054,0); sailboat(); end();
                for(int i:SIDES) {
                    at(i*1.21,1.82,.054,0); g.scale(.65f,.65f,1); flowerPrint(); end();
                }
                break;
            case 2: case 4: case 8: case 11: case 18:
                at(-1.32,1.95,.054,0); clock(); end();
                at(1.27,2.03,.054,0); ventilator(); end();
                break;
            case 5: case 16: case 23:
                stageBackdrop(); break;
            case 24: starChart(); break;
            case 26: break; // wardrobe fills the far wall
            case 14: case 15:
                at(0,1.94,.051,0); flowerPrint(); end();
                for(int i:SIDES) { at(i*1.07,1.94,.053,0); painting(.86,.72); end(); }
                break;
            default:
                at(0,1.92,.054,0); painting(1.74,1.058); end();
                for(int s:SIDES) { at(1.44*s,1.81,.045,0); sconce(); end(); }
        }
        end();
        if(room==2 || room==3 || room==4 || room==9 || room==18) {
            at(.12,2.74,0,0);
            kit(FurnitureKit.ceilingFan,1.24,.36,1.43,BRASS,LAMP,WALNUT);
            end();
        } else if(room!=24 && room!=23) pendant();
        if(!tiled() && room!=8 && room!=14 && room!=18 && room!=22) rug();
    }

    /** Recessed painted panelling with stepped skirting and cornice. */
    private void wall(double w) {
        b(0,1.55,-.06,w,3.1,.12,WALL|WALLS[room]);
        int panel=(tiled()?TILE:WOOD)|PANELS[room];
        b(0,.47,.011,w,.94,.022,panel);
        int n=(int)round(w/.63);
        for(int i=0;i<n;i++) {
            double slot=w/n;
            at(slot*(i+.5)-w/2,0,0,0);
            b(-slot/2+.025,.49,.027,.046,.79,.018,panel);
            if(!tiled()) {
                for(int s:SIDES) {
                    b(.024+s*(slot/2-.064),.50,.024,.012,.606,.016,panel);
                    b(.024,.50+s*.3,.024,slot-.12,.014,.016,panel);
                }
            }
            end();
        }
        b(0,.061,.035,w,.122,.07,TRIM);
        b(0,.132,.029,w,.021,.055,TRIM);
        b(0,.906,.025,w,.038,.054,TRIM);
        b(0,.942,.036,w,.036,.074,TRIM);
        b(0,.967,.020,w,.017,.04,TRIM);
        b(0,2.975,.024,w,.057,.048,TRIM);
        b(0,3.02,.038,w,.049,.076,TRIM);
        b(0,3.074,.066,w,.059,.132,TRIM);
    }

    private void casing() {
        // Door leaf, signs, interaction and locks live in the quest layer.
        int wood=room%7==6 && room/7==3 ? WALNUT : TRIM;
        b(0,2.65,-.06,1.3,.90,.12,WALL|WALLS[room]);
        for(int i:SIDES) {
            b(i*.704,1.16,.044,.108,2.32,.088,wood);
            b(i*.733,1.16,.092,.018,2.32,.018,wood);
            b(i*.714,.12,.052,.128,.24,.104,wood);
        }
        b(0,2.263,.051,1.55,.126,.102,wood);
        b(0,2.331,.066,1.62,.04,.132,wood);
        b(0,2.975,.024,1.3,.057,.048,TRIM);
        b(0,3.02,.038,1.3,.049,.076,TRIM);
        b(0,3.074,.066,1.3,.059,.132,TRIM);
        // The recess widens behind the jamb so a fully opened leaf fits at 96 degrees.
        b(0,1.1,-1.65,1.85,2.24,.08,GLOW|0xffedbd);
        b(0,-.041,-.83,1.85,.078,1.66,FLOOR|0xe8ab79);
        for(int s:SIDES) {
            b(s*.94,1.1,-.83,.104,2.2,1.66,0xf0d3ac);
            b(s*.867,.062,-.83,.052,.124,1.64,TRIM);
        }
        b(0,2.25,-.83,1.85,.10,1.66,IVORY);
    }

    private void window() {
        at(-3.275,0,0,0); wall(2.65); end();
        at(2.425,0,0,0); wall(.95); end();
        b(0,.31,-.06,3.9,.62,.12,WOOD|PANELS[room]);
        b(0,2.91,-.06,3.9,.38,.12,WALL|WALLS[room]);
        b(0,.06,.035,3.90,.12,.07,TRIM);
        b(0,3.04,.055,3.90,.12,.11,TRIM);
        b(0,.621,.048,4.19,.064,.38,TRIM);
        b(0,.578,.048,4.12,.022,.22,TRIM);
        for(int j=-2;j<=2;j++) b(j*.963,1.674,0,.066,2.15,.116,TRIM);
        for(int j=0;j<4;j++) b(0,.65+j*.68,0,3.94,.049,.103,TRIM);
        for(int i:SIDES) {
            b(i*1.99,1.686,.034,.094,2.12,.13,TRIM);
            tube(i*2.202,2.85,.253,.048,.062,BRASS);
        }
        rod(-2.235,2.84,.25,2.235,2.84,.25,.017,BRASS);
        g.detail(8);
        for(int i:SIDES) {
            // Drapes gather below the sill and flare again at the hem.
            for(int j=0;j<12;j++) {
                double a=j/11.0, top=i*(1.32+.83*a), bottom=i*(1.409+.787*a);
                double waist=i*(1.725+.33*a), dz=(j%2==0?.031:-.031);
                rod(top,2.811,.285+dz,waist,1.15,.261+dz,.056,DRAPES[room]);
                rod(waist,1.15,.261+dz,bottom,.032,.343+dz,.056,DRAPES[room]);
                tube(top,2.824,.252,.031,.05,BRASS);
            }
            b(i*1.887,1.14,.348,.467,.055,.032,BRASS);
            rod(i*1.68,1.12,.347,i*1.73,.91,.378,.008,BRASS);
            taper(i*1.73,.882,.378,.035,.012,.083,OCHRE);
        }
        g.detail(10);
        for(int j=-6;j<=6;j++) b(j*.158,.326,.081,.123,.405,.154,0xf2ebd9);
        for(int i:SIDES) rod(-1.133,.33+i*.122,.088,1.133,.33+i*.122,.088,.036,0xe2dccb);
        for(int j=0;j<3;j++) {
            at(-1.192+j*.266,.653,.108,j*51);
            kit(FurnitureKit.plantSmall3,.175,.234+.05*j,.15,j==1?0xb85f40:0xf3eddb,0x508145);
            end();
        }
        // Exterior set back from the mullions. No opaque pane casts a shadow into the room.
        b(0,4,-8,80,60,.12,GLOW|(room==24?0x263361:0xc2e3f3));
        if(room==24) {
            g.detail(6);
            for(int i=0;i<128;i++) {
                double u=12.1*sin(i*1.435),v=4.41+3.47*sin(i*5.361);
                double r=(i%6==0)?.036:.014;
                e(u,v,-7.69,r,r,r,GLOW|0xf0eac8);
            }
            for(int j=-14;j<=14;j++) {
                double y=1.18+.568*sin(15.6*j);
                b(.884*j,y-2,-6.49,.95,4,.24,GLOW|0x1c2843);
                for(int k=0;k<3;k++) b(.884*j+.255*(k-1),y-.331,-6.344,.126,.193,.042,LAMP);
            }
            g.detail(22);
            rod(-.56,3.65,-7.69,-.56,3.65,-7.61,.531,GLOW|0xffefb9);
            g.detail(10);
            return;
        }
        b(0,.02,-5,50,1.16,.11,GLOW|0x87b77c);
        g.detail(8);
        for(int j=-9;j<=9;j++) {
            double x=1.41*j;
            b(x,1.29,-4.74,.233,3.4,.245,WOOD|0x946443);
            e(x,2.67+.291*(j%3),-4.74,1.46,1.44,1.49,0x789b52);
            e(x+.482,3.64,-4.97,1.25,1.46,1.21,0xa1b754);
            e(x-.372,2.194,-4.04,1.211,.921,.991,0x588350);
        }
        g.detail(10);
    }

    private void pendant() {
        tube(0,3.08,0,.12,.03,BRASS);
        rod(0,3.08,0,0,2.67,0,.009,IRON);
        tube(0,2.68,0,.041,.111,BRASS);
        g.detail(24);
        taper(0,2.56,0,.334,.13,.183,room==1?SKY:DRAPES[room]);
        tube(0,2.465,0,.337,.017,BRASS);
        e(0,2.453,0,.237,.102,.237,LAMP);
        tube(0,2.352,0,.039,.02,BRASS);
        g.detail(10);
    }

    private void clock() {
        g.detail(32);
        rod(0,0,0,0,0,.067,.282,WALNUT);
        rod(0,0,.067,0,0,.074,.258,BRASS);
        rod(0,0,.074,0,0,.079,.239,IVORY);
        g.detail(8);
        for(int i=0;i<12;i++) {
            g.push(); g.rz(i*30);
            b(0,.198,.081,.014,i%3==0?.052:.031,.006,INK);
            g.pop();
        }
        rod(0,0,.088,-.119,.061,.088,.009,INK);
        rod(0,0,.1,.085,.15,.1,.008,INK);
        e(0,0,.108,.019,.019,.009,BRASS);
        g.detail(10);
    }

    /** Layered landscape behind a gilt mount, arranged on the wall by the corridor. */
    private void painting(double w,double h) {
        g.push(); g.scale((float)w,(float)h,1);
        b(0,0,.006,1,.999,.052,WALNUT);
        b(0,0,.037,.955,.944,.018,BRASS);
        b(0,0,.052,.92,.902,.019,IVORY);
        b(0,0,.067,.802,.746,.013,0xeeb584);
        e(.164,.159,.074,.137,.157,.005,0xffdd98);
        for(int i=0;i<3;i++) {
            double x=-.235+i*.233;
            g.tri((float)max(-.4,x-.32),-.23f,.082f,(float)min(.4,x+.25),-.23f,.082f,
                (float)x,(float)(.11+.09*(i%2)),.082f,(i==0?0x857686:0x705c6a));
        }
        b(0,-.246,.089,.8,.247,.006,0x426b77);
        for(int j=0;j<4;j++) b(.142+.033*(j%2),-.169-j*.041,.095,.227-j*.045,.008,.006,0xe7b481);
        for(int i=0;i<6;i++) {
            float x=-.338f+.056f*i;
            g.tri(x-.052f,-.36f,.102f,x+.052f,-.36f,.102f,x,(float)(.107-i*.064),.102f,0x263d46);
        }
        g.pop();
    }

    // Flat inlays save side faces at the edges of the woven motifs.
    private void diamond(double x,double z,double r,double h,double y,int color) {
        float l=(float)(x-r),m=(float)x,n=(float)(x+r);
        float a=(float)(z-h),b=(float)z,c=(float)(z+h),v=(float)y;
        g.tri(l,v,b,m,v,c,n,v,b,color);
        g.tri(n,v,b,m,v,a,l,v,b,color);
    }

    private void rug() {
        boolean runner=room==1 || room==15 || room==25 || room==26;
        at(runner?-.97:0,0,room==0?.28:0,0);
        double w=runner?.75:1.685,d=runner?2.35:2.17;
        int edge=room==26?NAVY:room/7==1?JADE:WINE,field=room==1?SKY:room==26?WINE:room/7==2?JADE:NAVY;
        b(0,.004,0,2*w,.008,2*d,edge);
        for(int s:SIDES) {
            for(int j=0;j<2;j++) {
                double k=.027+j*.157;
                b(s*(w-k),.0085,0,.012,.001,2*(d-k),LINEN);
                b(0,.0085,s*(d-k),2*(w-k),.001,.012,LINEN);
            }
            int n=(int)(w/.018);
            for(int j=0;j<n;j++) {
                b(-w+.024+j*.036,.003,s*(d+.034),.014,.004,.073+.006*(j%3),LINEN);
            }
            int a=(int)((w-.14)/.073),z=(int)((d-.14)/.073);
            for(int j=-a;j<=a;j++) diamond(j*.073,s*(d-.102),.035,.060,.009,j%2==0?OCHRE:LINEN);
            for(int j=-z;j<=z;j++) diamond(s*(w-.102),j*.073,.060,.035,.009,j%2==0?OCHRE:LINEN);
        }
        b(0,.0088,0,2*w-.435,.002,2*d-.435,field);
        int cols=runner?1:3;
        double dx=(w-.222)/cols, dz=(d-.223)/4;
        for(int i=1-cols;i<cols;i++) for(int j=-3;j<=3;j++) {
            double x=i*dx,z=j*dz;
            if((i+j)%2==0) {
                diamond(x,z,dx*.93,dz*.93,.0105,OCHRE);
                diamond(x,z,dx*.84,dz*.84,.0111,edge);
                diamond(x,z,dx*.53,dz*.53,.0117,LINEN);
                diamond(x,z,dx*.44,dz*.44,.0123,field);
                diamond(x,z,dx*.23,dz*.23,.0129,OCHRE);
                diamond(x,z,dx*.08,dz*.08,.0135,edge);
                for(int s:SIDES) {
                    diamond(x+dx*.678*s,z,.046,.047,.0121,LINEN);
                    diamond(x,z+dz*.678*s,.046,.047,.0121,LINEN);
                }
            } else {
                diamond(x,z,.084,.094,.011,LINEN);
                diamond(x,z,.034,.044,.0118,edge);
            }
        }
        end();
    }

    private void bulbLamp(double h) {
        tube(0,h*.435,0,.014,h*.83,BRASS);
        taper(0,.026,0,.107,.069,.031,BRASS);
        tube(0,.011,0,.111,.022,IRON);
        e(0,h-.091,0,.071,.082,.071,LAMP);
        g.detail(20);
        double r=h<1?.188:.254;
        taper(0,h-.115,0,r,r*.63,.235,LINEN);
        tube(0,h-.227,0,r+.003,.014,BRASS);
        tube(0,h,0,r*.63+.003,.014,BRASS);
        e(0,h+.019,0,.018,.02,.018,BRASS);
        g.detail(10);
    }

    private void tallPlant() {
        g.detail(14);
        taper(0,.191,0,.181,.245,.34,0xb65f40);
        tube(0,.331,0,.258,.071,0xc9794c);
        tube(0,.015,0,.23,.028,0x9b4b35);
        tube(0,.368,0,.226,.024,0x48312a);
        g.detail(8);
        for(int j=0;j<18;j++) {
            at(0,0,0,137.5*j);
            double h=.58+j*.052,r=.20+.083*(j%3)-.006*j;
            rod(0,.35,0,r,h,0,.009,0x476837);
            at(r,h,0,0); g.rz((float)(j*3.9-119));
            e(0,.081,0,.022,.192,.087,j%2==0?0x527938:0x315437);
            rod(-.021,-.02,0,-.017,.229,0,.004,0x8fa05a);
            end(); end();
        }
        g.detail(10);
    }

    private void bookStack(int count) {
        for(int i=0;i<count;i++) {
            at(0,i*.041,0,((i*23)%17)-6);
            int c=CLOTH|BOOKS[i%BOOKS.length];
            b(0,.02,0,.239,.027,.164,IVORY);
            b(0,.004,0,.248,.007,.176,c);
            b(0,.037,0,.248,.007,.176,c);
            b(0,.02,.082,.248,.033,.016,c);
            b(.077,.02,.091,.012,.037,.004,BRASS);
            end();
        }
    }

    private void cup() {
        g.detail(16);
        tube(0,.005,0,.089,.01,IVORY);
        taper(0,.049,0,.033,.051,.083,IVORY);
        tube(0,.091,0,.045,.002,0x5d341f);
        tube(0,.066,0,.048,.006,0x265565);
        rod(.043,.08,0,.072,.074,0,.007,IVORY);
        rod(.072,.074,0,.069,.041,0,.007,IVORY);
        rod(.069,.041,0,.034,.032,0,.007,IVORY);
        g.detail(10);
    }

    /** Hardwood drawer case with rails, recessed fronts and brass pulls. */
    private void chest(double w,double h,double d,int rows,int columns,int timber) {
        for(int i:SIDES) for(int j:SIDES) {
            double x=(w/2-.06)*i,z=(d/2-.05)*j;
            taper(x,.067,z,.023,.037,.134,timber);
            tube(x,.015,z,.024,.026,BRASS);
        }
        b(0,(h+.066)/2,0,w-.046,h-.147,d-.065,timber);
        b(0,h-.022,0,w,.044,d,timber);
        b(0,.112,0,w-.026,.032,d-.012,timber);
        double row=(h-.206)/rows, col=(w-.111)/columns;
        g.detail(8);
        for(int i=0;i<rows;i++) for(int j=0;j<columns;j++) {
            at((j-(columns-1)*.5)*col,.142+row*(i+.5),d*.5-.027,0);
            b(0,0,0,col-.012,row-.012,.034,timber);
            b(0,0,.019,col-.052,row-.052,.016,timber);
            b(0,0,.032,.093,.046,.008,BRASS);
            rod(-.036,0,.034,-.036,0,.065,.007,BRASS);
            rod(.036,0,.034,.036,0,.065,.007,BRASS);
            rod(-.036,0,.065,.036,0,.065,.007,BRASS);
            end();
        }
        g.detail(10);
    }

    private void seat(double w,double h,double d,int fabric) {
        b(0,0,0,w-.061,h-.028,d-.065,fabric);
        for(int i:SIDES) {
            at(0,0,i*(d*.5-.043),0);
            g.scale(1,(float)(h/.103),1);
            rod(-w*.5+.046,0,0,w*.5-.046,0,0,.044,fabric);
            end();
            at(i*(w*.5-.042),0,0,0);
            g.scale(1,(float)(h/.103),1);
            rod(0,0,-d*.5+.043,0,0,d*.5-.043,.044,fabric);
            end();
            for(int j:SIDES) e(i*(w*.5-.043),0,j*(d*.5-.043),.044,h*.45,.044,fabric);
        }
        e(0,h*.397,0,w*.45,h*.122,d*.457,fabric);
    }

    private void pillow(int fabric,int trim,float tilt) {
        g.push(); g.rx(-17); g.rz(tilt);
        g.rx(90); seat(.378,.14,.395,fabric);
        for(int i:SIDES) {
            rod(i*.165,.056,.158,i*.165,.056,-.158,.005,trim);
            rod(-.165,.056,i*.158,.165,.056,i*.158,.005,trim);
        }
        e(0,.071,0,.018,.009,.018,trim);
        g.pop();
    }

    private void sofa() {
        for(int i:SIDES) for(int j:SIDES) {
            taper(1.093*i,.081,.37*j,.028,.048,.162,WALNUT);
            tube(1.093*i,.018,.37*j,.031,.034,BRASS);
        }
        b(0,.175,0,2.362,.081,.91,WALNUT);
        b(0,.246,0,2.385,.113,.916,JADE);
        g.detail(12);
        for(int i=-1;i<=1;i++) {
            at(i*.674,.37,.104,0); seat(.669,.183,.77,JADE); end();
            at(i*.674,.589,-.331,0); g.rx(80); seat(.679,.211,.738,JADE);
            for(int j:SIDES) e(j*.148,.106,-.118,.016,.014,.016,JADE);
            end();
        }
        for(int i:SIDES) {
            b(1.123*i,.456,.013,.205,.457,.927,JADE);
            rod(1.123*i,.662,-.454,1.123*i,.662,.463,.11,JADE);
            for(int n=0;n<=5;n++) e(1.122*i,.25+.071*n,.48,.009,.009,.006,BRASS);
            at(.779*i,.672,.006,-18*i); pillow(i==1?OCHRE:WINE,LINEN,i*15); end();
        }
        g.detail(10);
    }

    private void fireplace() {
        b(0,.031,.028,1.239,.062,.722,0x9c8370);
        b(0,.54,-.07,1.146,.99,.518,0xd2a678);
        b(0,.41,.199,.763,.702,.035,INK);
        for(int i:SIDES) {
            b(i*.492,.485,.214,.178,.87,.128,TRIM);
            b(i*.492,.116,.232,.209,.124,.158,TRIM);
            b(i*.492,.892,.232,.208,.121,.157,TRIM);
            for(int j=-1;j<=1;j++) b(i*.492+.041*j,.513,.281,.019,.663,.014,TRIM);
        }
        b(0,.998,.012,1.225,.081,.63,WALNUT);
        b(0,.931,.03,1.166,.052,.558,OAK);
        b(0,.824,.22,.844,.136,.114,TRIM);
        g.detail(8);
        for(int i=0;i<7;i++) {
            double x=(i-3)*.084;
            taper(x,.216,.246,.065,.001,.135+(i*17%5)*.062,LAMP);
            rod(x,.079,.321,x,.24,.328,.009,IRON);
        }
        rod(-.26,.142,.29,.257,.105,.30,.043,DARK);
        rod(-.268,.106,.286,.256,.155,.278,.043,WALNUT);
        rod(-.299,.198,.327,.299,.198,.327,.01,IRON);
        at(0,1.038,.037,-4); kit(FurnitureKit.radio,.463,.32,.155,IRON,OAK,BRASS); end();
        for(int i:SIDES) {
            tube(i*.465,1.053,.118,.058,.029,BRASS);
            taper(i*.465,1.115,.118,.026,.014,.102,BRASS);
            tube(i*.465,1.262,.118,.023,.195,IVORY);
            e(i*.465,1.384,.118,.012,.032,.012,LAMP);
        }
        g.detail(10);
    }

    private void living() {
        at(-2.64,0,-3,0); tallPlant(); end();
        at(-2.604,0,-.65,90); sofa(); end();
        at(-2.7,0,1.04,0); bulbLamp(1.58); end();
        at(-2.58,0,2.46,133); kit(FurnitureKit.loungeChairRelax,.77,.956,.86,BRASS,WINE,WALNUT); end();
        at(2.58,0,-3.35,0); fireplace(); end();
        at(2.52,1.931,-3.701,0); painting(.988,.935); end();

        at(2.89,0,-.49,-90);
        chest(1.68,.52,.595,1,3,WALNUT);
        at(0,.52,.017,0); kit(FurnitureKit.televisionVintage,.924,.598,.542,METAL|0x406574,OAK,IRON,INK);
        rod(-.12,.578,0,-.337,.893,.05,.004,PEWTER);
        rod(-.12,.578,0,.165,.845,.017,.004,PEWTER);
        end();
        for(int s:SIDES) {
            at(1.019*s,0,.025,0); kit(FurnitureKit.speaker,.253,.984,.28,DARK,IRON); end();
        }
        at(-.649,.522,.147,-5); bookStack(3); end();
        at(.662,.522,.072,13); kit(FurnitureKit.plantSmall3,.188,.281,.158,0xd2864c,0x588445); end();
        end();
        at(2.63,0,1.74,-109); kit(FurnitureKit.loungeChairRelax,.76,.99,.858,BRASS,OCHRE,WALNUT); end();
        at(2.86,0,3.17,0); kit(FurnitureKit.coatRackStanding,.55,1.822,.55,WALNUT); end();
        at(3.195,1.86,1.74,-90); painting(1.55,.885); end();
    }

    private void ventilator() {
        b(0,0,0,.55,.455,.063,TRIM);
        b(0,0,.031,.481,.388,.02,0x5d797b);
        for(int j=-4;j<=4;j++) {
            at(0,j*.042,.067,0);
            g.rx(35); b(0,0,0,.477,.033,.031,IVORY);
            end();
        }
    }

    private void flowerPrint() {
        b(0,0,0,.628,.834,.046,WALNUT);
        b(0,0,.031,.593,.794,.024,BRASS);
        b(0,0,.05,.561,.761,.017,IVORY);
        b(0,0,.064,.469,.68,.013,0x38595d);
        for(int i:SIDES) {
            rod(.03*i,-.212,.08,.126*i,.174,.08,.008,0xabc384);
            at(.117*i,.173,.082,0);
            for(int j=0;j<8;j++) {
                g.rz(45);
                e(0,.058,0,.022,.046,.008,i==1?0xe49460:0xf6c67b);
            }
            e(0,0,.005,.037,.037,.007,0x843d24);
            end();
        }
        for(int i=-1;i<=1;i++) {
            at(0,-.168,.095,0); g.rz(i*54);
            e(0,.092,0,.038,.126,.007,0x91a461);
            end();
        }
        e(0,-.201,.111,.108,.116,.009,0xd69565);
        b(0,-.116,.106,.118,.082,.026,0xd69565);
    }

    private void sailboat() {
        b(0,0,0,.69,.734,.046,TRIM);
        b(0,0,.032,.636,.68,.024,0x739eaf);
        e(.171,.212,.054,.067,.067,.012,0xfad18b);
        b(0,-.224,.054,.631,.223,.012,0x264866);
        g.tri(-.25f,-.1f,.073f, -.135f,-.21f,.073f, .248f,-.1f,.073f,0xc1432d);
        g.tri(.248f,-.1f,.073f, -.135f,-.21f,.073f, .169f,-.21f,.073f,0xc1432d);
        b(-.041,.064,.078,.012,.363,.013,0x59322b);
        g.tri(-.021f,-.071f,.081f, .205f,-.071f,.081f, -.021f,.211f,.081f,IVORY);
        g.tri(-.218f,-.071f,.081f, -.068f,-.071f,.081f, -.068f,.173f,.081f,IVORY);
    }

    private void toyCar(int color) {
        b(0,.072,0,.313,.067,.15,color);
        b(-.021,.126,0,.174,.074,.129,color);
        b(-.021,.131,0,.132,.05,.135,0x87c0cf);
        b(-.021,.131,0,.017,.056,.146,color);
        for(int s:SIDES) for(int j:SIDES) {
            rod(s*.102,.044,.06*j,s*.102,.044,.098*j,.044,INK);
            rod(s*.102,.044,.098*j,s*.102,.044,.101*j,.023,IVORY);
        }
        for(int s:SIDES) b(.158,.07,s*.05,.012,.028,.027,LAMP);
    }

    private void openStorage(double w,double h,double d,int rows,int wood) {
        b(0,h/2,-d*.5,w,h,.024,DARK);
        for(int i:SIDES) b(i*(w*.5-.021),h/2,0,.042,h,d,wood);
        for(int i=0;i<=rows;i++) {
            double y=.046+i*(h-.069)/rows;
            b(0,y,0,w,.041,d,wood);
            b(0,y-.012,d*.5,w,.021,.022,wood);
        }
        b(0,h,.012,w+.062,.034,d+.051,wood);
    }

    private void nursery() {
        at(-2.62,0,-3.22,0);
        chest(.96,.96,.68,3,2,TRIM);
        at(.205,.96,.063,24); toyCar(0xbf372f); end();
        at(-.217,.96,0,8); bulbLamp(.452); end();
        end();
        at(-2.82,0,-.70,90);
        openStorage(1.50,.593,.623,1,OAK);
        for(int j=-1;j<=1;j++) {
            at(j*.473,.067,.061,0);
            b(0,.196,0,.42,.392,.41,j==0?SKY:WINE);
            b(0,.247,.211,.153,.076,.012,LINEN);
            b(0,.247,.221,.112,.037,.01,INK);
            end();
        }
        at(.44,.609,.139,0); bookStack(3); end();
        at(-.437,.609,.143,36); toyCar(0xe9912f); end();
        end();
        at(-2.47,0,.54,55);
        tube(0,.023,0,.207,.046,OAK);
        tube(0,.344,0,.028,.625,OAK);
        for(int j=0;j<6;j++) {
            int[] rings={0xb94432,0xe3873e,0xeac153,0x619369,0x538ba4,0x665875};
            tube(0,.081+.077*j,0,.193-j*.019,.070,rings[j]);
        }
        e(0,.595,0,.094,.093,.094,0xbd3f3a);
        end();
        at(-2.67,0,2.36,90);
        chest(1.157,.506,.825,1,2,OAK);
        for(int j=0;j<4;j++) {
            at(.125*j-.321,.506,0,0);
            for(int i=0;i<4-j;i++) {
                b(i*.17,.08+j*.153,0,.149,.149,.149,WOOD|BOOKS[(i+j*3)%8]);
                b(i*.17,.08+j*.153,.076,.112,.109,.008,IVORY);
                e(i*.17,.08+j*.153,.084,.034,.034,.007,BOOKS[(i+j*3)%8]);
            }
            end();
        }
        end();
        at(2.61,0,-1.88,0);
        kit(FurnitureKit.bedBunk,1.08,1.78,2.12,OAK,LINEN,SKY);
        // Glowing pin lights threaded along the accessible side.
        g.detail(8);
        for(int i=0;i<12;i++) {
            double a=-.956+.17*i;
            double y=1.58+.033*cos(i*PI/3);
            rod(-.546,y,a,-.546,1.58+.033*cos((i+1)*PI/3),a+.17,.004,IRON);
            e(-.547,y-.014,a,.018,.024,.018,i%2==0?LAMP:GLOW|0xff9a58);
        }
        g.detail(10); end();
        at(2.92,0,1.23,-90);
        openStorage(1.8,1.046,.536,2,TRIM);
        for(int i=0;i<3;i++) {
            at(-.55+.55*i,.068,.023,0);
            b(0,.166,0,.496,.331,.451,i==0?JADE:i==1?OCHRE:WINE);
            b(0,.236,.227,.164,.055,.015,INK);
            end();
        }
        at(.467,.556,.077,0); bookStack(6); end();
        at(-.365,.556,.026,0); toyCar(0x398b7f); end();
        at(.322,1.063,0,-24); kit(FurnitureKit.radio,.357,.238,.147,INK,WINE,IVORY); end();
        at(-.526,1.063,0,0); bulbLamp(.484); end();
        end();
        at(2.61,0,2.90,-98);
        b(0,.234,0,.713,.464,.702,WOOD|0xc88c52);
        b(0,.451,0,.734,.067,.723,OAK);
        b(0,.309,.356,.168,.062,.021,WALNUT);
        for(int i=-1;i<=1;i++) {
            at(i*.185,.486,0,0);
            int c=i==0?0xc7423c:0x548a81;
            b(0,.145,0,.173,.29,.174,c);
            taper(0,.378,0,.138,0,.185,OCHRE);
            b(0,.094,.091,.074,.148,.015,IVORY);
            end();
        }
        end();
        at(3.023,1.454,.95,-90);
        kit(FurnitureKit.bear,.704,.824,.453,FUR|0xc18452,WALNUT,INK); end();
        // Balsa aircraft, suspended from two lines.
        at(1.01,2.106,-1.459,-147);
        rod(-.163,0,.015,-.163,.994,.015,.003,IVORY);
        rod(.163,0,.015,.163,.994,.015,.003,IVORY);
        e(0,0,0,.073,.083,.405,0xc44933);
        e(0,.004,.011,.542,.032,.129,0xf0b641);
        e(0,.055,-.305,.205,.021,.067,0xf0b641);
        e(0,.091,-.32,.019,.138,.074,0xc44933);
        rod(0,0,.376,0,0,.429,.049,INK);
        g.rz(31);
        e(0,0,.418,.037,.204,.013,WALNUT);
        end();
    }

    private void towels(int count,double width) {
        for(int j=0;j<count;j++) {
            at(0,.046+j*.092,0,(j%3-1)*4);
            seat(width,.098,.345,(j%3==0)?LINEN:(j%3==1?SKY:JADE));
            for(int s:SIDES) b(s*(width*.5-.072),0,.174,.018,.075,.004,j%3==0?SKY:LINEN);
            end();
        }
    }

    private void detergent(int color,double h) {
        g.detail(12);
        tube(0,h*.336,0,.064,h*.672,color);
        tube(0,h*.333,0,.065,h*.333,IVORY);
        taper(0,h*.745,0,.064,.031,h*.151,color);
        tube(0,h*.88,0,.027,h*.129,color);
        tube(0,h*.957,0,.033,h*.086,0xaf3a31);
        g.detail(10);
    }

    private void basket() {
        // Willow hoops, split canes and a pair of braided handles.
        g.detail(16);
        taper(0,.189,0,.226,.298,.361,CLOTH|0xae7549);
        for(int i=0;i<11;i++) tube(0,.019+i*.034,0,.234+i*.007,.015,OAK);
        tube(0,.368,0,.308,.025,WALNUT);
        g.detail(6);
        for(int i=0;i<36;i++) {
            at(0,0,0,i*10);
            rod(.229,0,0,.303,.373,0,.009,0xe7b678);
            end();
        }
        for(int i:SIDES) {
            rod(i*.28,.36,-.107,i*.294,.482,-.082,.014,WALNUT);
            rod(i*.28,.36,.107,i*.294,.482,.082,.014,WALNUT);
            rod(i*.294,.482,-.082,i*.294,.482,.082,.014,WALNUT);
        }
        g.detail(10);
        e(.056,.384,0,.213,.101,.181,LINEN);
        e(-.084,.391,-.013,.202,.087,.157,SKY);
    }

    private void laundry() {
        at(-2.76,0,-2.66,90);
        kit(FurnitureKit.washerDryerStacked,.731,1.81,.738,PEWTER,0xf5f1e8,IRON,METAL|0xb8ccce,0x34485b,0xe46c4c);
        at(0,1.81,0,0); towels(3,.534); end(); end();
        at(-2.78,0,-.95,90);
        at(-.926,0,0,0);
        kit(FurnitureKit.kitchenSink,.748,1.039,.714,TRIM,PEWTER,IRON,PEWTER,BRASS,WOOD|0x96c9be);
        end();
        at(.374,0,0,0);
        chest(1.85,.854,.712,3,3,TRIM);
        at(.446,.854,.04,0); towels(4,.514); end();
        for(int j=0;j<3;j++) {
            at(-.626+.184*j,.854,.095,0);
            detergent(j==1?0x478f9d:0xe89148,.36-j*.052); end();
        }
        end(); end();
        at(-2.55,0,1.1,71); basket(); end();
        at(-2.89,0,2.68,90);
        openStorage(1.47,2.147,.543,5,OAK);
        for(int j=0;j<5;j++) {
            for(int k:SIDES) {
                at(k*.341,.067+.4156*j,0,0);
                if(j==1 || (j==2 && k==1)) towels(3,.462);
                else if(j==3) {
                    for(int a=-1;a<=1;a++) {
                        at(.169*a,0,0,0); detergent(a==0?0x287676:0x6891b3,.30-.041*a); end();
                    }
                } else {
                    b(0,.156,0,.575,.312,.454,LINEN);
                    b(0,.176,.232,.136,.056,.011,BRASS);
                    b(0,.176,.241,.113,.034,.009,WALNUT);
                }
                end();
            }
        }
        end();
        at(2.90,0,-2.3,-90);
        chest(1.60,.873,.561,3,2,WOOD|0x517a75);
        at(.281,.873,0,0); towels(2,.511); end();
        at(-.411,.873,0,0); detergent(0xdfa047,.379); end();
        end();
        at(2.69,0,.80,0); basket(); end();
        at(2.8,0,2.58,-90);
        chest(1.49,.858,.738,3,2,TRIM);
        at(.33,.858,.094,0); kit(FurnitureKit.plantSmall3,.214,.335,.18,0xcf7146,0x467744); end();
        end();
        // Suspended drying rack with a row of mismatched socks.
        for(int i:SIDES) rod(2.53,3.1,i*1.69,2.53,2.046,i*1.69,.007,IRON);
        rod(2.53,2.046,-1.69,2.53,2.046,1.69,.01,PEWTER);
        for(int i=0;i<9;i++) {
            at(2.53,2.046,-1.42+i*.346,-90);
            g.rz(i*11%19-9);
            int color=(i%4==0?WINE:i%4==1?NAVY:i%4==2?LINEN:OCHRE);
            b(0,-.192,0,.134,.384,.037,color);
            b(0,-.059,0,.141,.021,.044,SKY);
            e(.043,-.369,0,.122,.067,.037,color);
            b(0,.017,.026,.027,.099,.028,OAK);
            end();
        }
    }

    private void library(int shelf) {
        openStorage(1.56,2.54,.47,6,WALNUT);
        for(int s:SIDES) {
            b(.734*s,1.277,.251,.077,2.46,.04,WALNUT);
            b(.734*s,1.277,.274,.009,2.45,.011,BRASS);
        }
        for(int row=0;row<6;row++) {
            at(0,.0665+row*.411833,.031,0);
            if(row==1 && shelf==1) {
                at(.41,0,.03,0); bookStack(6); end();
                at(-.29,0,0,0); kit(FurnitureKit.radio,.414,.287,.154,IRON,OAK,BRASS); end();
            } else if(row==0 && shelf%2==0) {
                for(int s:SIDES) {
                    b(.34*s,.178,.021,.658,.347,.353,CLOTH|0xb28557);
                    b(.34*s,.204,.205,.166,.043,.018,BRASS);
                    b(.34*s,.204,.215,.136,.031,.014,IVORY);
                }
            } else {
                double x=-.686;
                for(int j=0;j<24;j++) {
                    int n=31*row+11*j+41*shelf;
                    double thickness=.044+.012*(n%5);
                    if(x+thickness>.697) break;
                    double height=.197+.017*((n*n+row)%10);
                    at(x+thickness*.5,0,.018*(n%3)-.034,0);
                    int c=BOOKS[((n*n)%31+j+row)%BOOKS.length];
                    b(0,height/2,0,thickness-.003,height,.294,CLOTH|c);
                    b(0,height-.029,.148,thickness-.003,.008,.004,BRASS);
                    b(0,.046,.148,thickness-.003,.006,.004,BRASS);
                    if(j%3==0) b(0,height*.66,.149,thickness*.69,.058,.005,LINEN);
                    end();
                    x+=thickness;
                }
            }
            end();
        }
    }

    private void globe() {
        tube(0,.031,0,.244,.063,WALNUT);
        taper(0,.277,0,.061,.026,.43,OAK);
        e(0,.491,0,.094,.116,.094,WALNUT);
        tube(0,.577,0,.207,.042,WALNUT);
        at(0,.891,0,0); g.rz(23);
        rod(0,-.33,0,0,.329,0,.012,BRASS);
        g.detail(22);
        e(0,0,0,.271,.271,.271,0x548897);
        g.detail(8);
        for(int i=0;i<38;i++) {
            double x=.301*sin(2*PI*i/38),y=.301*cos(2*PI*i/38);
            double u=.301*sin(2*PI*(i+1)/38),v=.301*cos(2*PI*(i+1)/38);
            rod(x,y,0,u,v,0,.008,BRASS);
        }
        for(int j=0;j<16;j++) {
            at(0,0,0,j*131);
            g.rx((j*47%123)-61);
            e(0,0,.228,.121,.086,.054,j%2==0?0xb89b56:0x8b9758);
            end();
        }
        g.detail(20);
        tube(0,0,0,.278,.007,BRASS);
        g.detail(10);
        end();
    }

    private void study() {
        for(int i=0;i<4;i++) {
            at(2.94,0,-.10+(i-1.5)*1.632,-90);
            library(i);
            end();
        }
        at(-2.69,0,-3.08,0); tallPlant(); end();
        at(-2.81,0,-.78,90);
        b(0,.757,0,1.945,.054,.758,WALNUT);
        b(0,.785,0,.966,.012,.591,CLOTH|0x2c685d);
        for(int s:SIDES) {
            at(s*.718,0,0,0); chest(.473,.731,.706,3,1,WALNUT); end();
        }
        at(-.726,.784,.076,0); bookStack(4); end();
        at(.663,.784,-.07,0); bulbLamp(.498); end();
        at(.386,.795,.138,15); cup(); end();
        at(-.012,.793,.056,-9);
        for(int i:SIDES) {
            at(.115*i,0,0,0); g.rz(i*6);
            b(0,.017,0,.231,.032,.294,LINEN);
            for(int line=0;line<14;line++) b(0,.034,-.116+line*.017,.183-.013*(line%3),.002,.003,0x978878);
            end();
        }
        rod(-.19,.068,-.104,.02,.047,-.064,.007,0xad503d); end();
        end();
        at(-2.30,0,-.71,-77); kit(FurnitureKit.chairDesk,.562,1.06,.536,IRON,WINE); end();
        at(-2.63,0,1.20,89); globe(); end();
        at(-2.62,0,2.78,107);
        chest(.902,.733,.78,2,1,WALNUT);
        at(-.175,.735,.036,0); kit(FurnitureKit.kitchenCoffeeMachine,.314,.337,.424,IRON,BRASS,IVORY); end();
        at(.187,.735,.193,0); cup(); end();
        end();
        at(2.49,1.372,-3.697,0); painting(1.104,.694); end();
        at(-3.197,1.994,2.32,90); painting(1.46,.817); end();
    }

    private void bed() {
        for(int i:SIDES) for(int j:SIDES) {
            b(i*.455,.169,j*.958,.083,.338,.083,WALNUT);
            b(i*.455,.033,j*.958,.092,.062,.092,BRASS);
        }
        b(0,.289,0,1.06,.132,2.10,OAK);
        b(0,.796,-.996,1.072,.903,.107,WALNUT);
        b(0,.813,-.943,.948,.721,.073,WINE);
        for(int j=0;j<3;j++) for(int i=-2;i<=2;i++) {
            e(i*.157,.668+j*.167,-.896,.016,.016,.012,BRASS);
        }
        b(0,1.258,-.996,1.119,.063,.126,OAK);
        at(0,.433,0,0); seat(1.023,.162,1.972,LINEN); end();
        for(int i:SIDES) {
            at(.214*i,.658,-.668,i*8);
            g.rx(-24); pillow(i==1?LINEN:SKY,NAVY,i*5); end();
        }
        at(0,.521,.279,0); seat(1.049,.106,1.526,SKY); end();
        b(0,.581,.291,1.025,.019,1.47,SKY);
        for(int z=0;z<7;z++) {
            int color=z%2==0?NAVY:LINEN;
            b(0,.593,-.25+.178*z,1.029,.007,.026,color);
            for(int i:SIDES) b(i*.522,.416,-.25+.178*z,.016,.351,.026,color);
        }
        for(int i:SIDES) b(i*.519,.418,.291,.015,.348,1.469,SKY);
        at(0,.604,-.408,0); seat(1.074,.071,.272,LINEN); end();
    }

    private void bedroom() {
        at(-2.64,0,-2.15,0); bed(); end();
        at(-2.87,0,-.68,90);
        chest(.616,.544,.605,2,1,WALNUT);
        at(.087,.546,.032,0); bulbLamp(.402); end();
        end();
        at(-2.62,0,1.23,0); basket(); end();
        at(-2.7,0,2.97,0); tallPlant(); end();
        at(2.74,0,-2.68,-90);
        chest(.746,.608,.714,2,1,OAK);
        at(0,.608,.016,0); bulbLamp(.43); end(); end();
        at(2.88,0,-.58,-90);
        chest(1.78,.868,.6,3,3,WALNUT);
        at(.517,.87,-.02,0); kit(FurnitureKit.radio,.416,.294,.149,INK,OAK,BRASS); end();
        at(-.497,.87,0,0); bookStack(3); end();
        at(.017,.87,.138,-44); cup(); end();
        end();
        at(3.174,1.798,-.58,-90);
        g.detail(28);
        rod(0,0,0,0,0,.047,.566,WALNUT);
        rod(0,0,.047,0,0,.064,.529,BRASS);
        rod(0,0,.064,0,0,.076,.502,METAL|0xb6c7cb);
        g.detail(10); end();
        at(2.55,0,1.66,-88); kit(FurnitureKit.loungeChairRelax,.743,.889,.871,BRASS,NAVY,WALNUT); end();
        at(2.88,0,3,0); kit(FurnitureKit.coatRackStanding,.53,1.77,.53,OAK); end();
        at(-2.553,1.864,-3.699,0); painting(.948,.81); end();
        at(-3.184,1.655,2.36,90); clock(); end();
    }
    // Hall walls use the same 1.3 m doorway module as each room.
    private void corridor() {
        int wing=room/7, field=DRAPES[room];
        b(0,-.05,0,5.3,.1,20.12,wing==1?TILE|0xc2dbd9:FLOOR|0xac7549);
        b(0,3.15,0,5.3,.1,20.12,wing==3?0x314364:IVORY);
        for(int side:SIDES) {
            at(0,0,side*10,side<0?0:180);
            for(int s:SIDES) { at(s*1.625,0,0,0); wall(1.95); end(); }
            casing();
            end();
            at(side*2.60,0,0,-90*side);
            for(int j=-1;j<=1;j++) { at(j*6.6,0,0,0); casing(); end(); }
            for(int i:SIDES) {
                at(i*8.625,0,0,0); wall(2.75); end();
                at(i*3.30,0,0,0); wall(5.3); end();
                at(i*8.6,1.86,.037,0); sconce(); end();
                for(int s:SIDES) {
                    at(3.3*i+2.19*s,1.88,.037,0); sconce(); end();
                }
                // Free the last wall bay beside door 2 for the floor mirror.
                boolean besideMirror=side>0&&i>0;
                at(besideMirror?2.75:3.30*i,1.84,.046,0);
                if(besideMirror&&(wing==1||wing==2)) g.scale(.79f,1,1);
                if(wing==1) {
                    b(0,0,.01,3.35,1.55,.031,TRIM);
                    b(0,0,.036,3.26,1.46,.024,GLOW|0xbce4ea);
                    for(int j=-3;j<=3;j++) b(j*.409,0,.06,.04,1.51,.048,TRIM);
                    b(0,0,.059,3.31,.043,.051,TRIM);
                    b(0,-.8,.09,3.48,.053,.236,TRIM);
                } else if(wing==2) {
                    painting(1.63,1.08);
                    at(-1.39,0,0,0); sailboat(); end();
                    at(1.39,0,0,0); flowerPrint(); end();
                } else if(wing==3) {
                    for(int j=-1;j<=1;j++) {
                        at(j*.922,0,0,0); moon(j); end();
                    }
                } else {
                    if(i*side>0) painting(1.83,1.13);
                    else { g.scale(1.33f,1.33f,1); clock(); }
                }
                end();
            }
            end();
        }
        b(0,.003,0,1.986,.006,19.63,field);
        int rim=wing==2?NAVY:LINEN;
        for(int i:SIDES) {
            b(i*.944,.0068,0,.049,.0015,19.54,rim);
            b(i*.75,.0068,0,.023,.0015,19.54,rim);
            for(int j=-38;j<=38;j++) diamond(.843*i,.25*j,.058,.10,.008,rim);
        }
        for(int j=-7;j<=7;j++) {
            diamond(0,j*1.32,.461,.579,.0074,rim);
            diamond(0,j*1.32,.418,.53,.0084,field);
            diamond(0,j*1.32,.115,.155,.0094,rim);
        }
        g.detail(10);
        for(int j=-2;j<=2;j++) {
            at(0,0,j*3.3,0);
            b(0,3.047,0,5.07,.096,.20,wing==3?WALNUT:TRIM);
            if(wing==0) {
                tube(0,2.875,0,.019,.33,BRASS);
                tube(0,2.69,0,.252,.04,BRASS);
                for(int n=0;n<6;n++) {
                    at(0,0,0,n*60);
                    rod(.14,2.68,0,.38,2.59,0,.016,BRASS);
                    e(.38,2.631,0,.08,.113,.08,LAMP);
                    end();
                }
            } else if(wing==1) {
                b(0,2.91,0,2.83,.061,.747,TRIM);
                b(0,2.872,0,2.75,.014,.65,GLOW|0xfff6d8);
                for(int n=-2;n<=2;n++) b(n*.47,2.85,0,.041,.044,.685,TRIM);
            } else if(wing==2) {
                for(int s:SIDES) {
                    rod(s*.66,2.77,0,s*.66,3.04,0,.017,IRON);
                    b(s*.66,2.724,0,.947,.111,.166,IRON);
                    for(int n=-1;n<=1;n++) {
                        at(.66*s+.31*n,2.678,0,0); g.rz(38*s);
                        tube(0,-.081,0,.068,.163,IRON);
                        tube(0,-.166,0,.054,.011,LAMP);
                        end();
                    }
                }
            } else {
                tube(0,2.868,0,.014,.295,BRASS);
                taper(0,2.668,0,.19,.041,.12,BRASS);
                e(0,2.542,0,.166,.15,.166,GLOW|0xffc780);
                tube(0,2.434,0,.124,.017,BRASS);
            }
            end();
        }
    }

    /** In local coordinates the silvered surface faces +Z at z=0.
     * The low sill leaves the whole hamster visible even at floor level. */
    private void mirrorFrame(double width,double depth) {
        double a=HallMirror.HALF, h=HallMirror.HIGH, sill=HallMirror.LOW;
        int gilt=METAL|0xffd377, enamel=room==27?0x344573:0x115552;
        b(0,h/2,-depth*.25,width,h,depth*.50-.008,DARK);
        b(0,sill/2,.002,2*a,sill,.043,WALNUT);
        b(0,sill-.004,.023,2*a,.006,.009,gilt);
        b(0,h+.039,0,width,.078,depth*.68,WALNUT);
        b(0,h+.045,.027,width,.026,.008,DARK);
        b(0,h+.008,.028,width,.012,.008,gilt);
        b(0,h+.074,.007,width,.009,.028,BRASS);
        g.detail(8);
        for(int s:SIDES) {
            double x=s*(a+.036);
            b(x,h/2,0,.072,h,.052,WALNUT);
            b(x,h/2,.025,.028,h,.008,DARK);
            b(s*(a+.008),h/2,.024,.012,h,.016,gilt);
            b(s*(a+.064),h/2,.025,.009,h,.012,BRASS);
            for(int j=0;j<3;j++){
                double y=j==0?.147:j==1?h/2:h-.072;
                at(x,y,.029,0);g.rz(45);
                b(0,0,0,.036,.036,.008,BRASS);
                b(0,0,.005,.024,.024,.006,enamel);
                end();
            }
            b(x,.046,.005,.072,.092,.065,DARK);
            b(x,.079,.008,.072,.012,.063,BRASS);
            for(int i=0;i<4;i++){
                // Gilt rays spread across the crest from the paw medallion.
                double dx=s*(.12+.103*i);
                at(dx,h+.045,.032,0);g.rz(-s*26);
                e(0,0,0,.058-.005*i,.009,.004,gilt);
                end();
            }
        }
        double y=h+.102;
        g.detail(24);
        rod(0,y,-.025,0,y,.023,.098,WALNUT);
        rod(0,y,.023,0,y,.029,.089,BRASS);
        rod(0,y,.029,0,y,.033,.077,enamel);
        g.detail(10);
        e(0,y-.017,.033,.034,.025,.006,gilt);
        for(int s:SIDES) {
            e(.014*s,y+.029,.033,.011,.016,.006,gilt);
            e(.040*s,y+.012,.033,.010,.014,.006,gilt);
        }
    }

    private void sconce() {
        b(0,0,0,.084,.31,.056,BRASS);
        rod(0,-.08,.027,0,-.08,.18,.016,BRASS);
        tube(0,-.054,.18,.071,.06,BRASS);
        e(0,.048,.18,.093,.122,.093,LAMP);
    }

    private void moon(int phase) {
        b(0,0,0,.76,.88,.064,BRASS);
        b(0,0,.043,.704,.824,.034,0x15223d);
        rod(0,0,.063,0,0,.076,.221,GLOW|0xfbe5bc);
        if(phase!=0) rod(.131*phase,0,.078,.131*phase,0,.092,.219,0x15223d);
    }

    private void starChart() {
        b(0,1.839,.045,3.22,1.645,.067,BRASS);
        b(0,1.839,.087,3.131,1.55,.045,0x172440);
        g.detail(7);
        for(int i=0;i<115;i++) {
            double x=sin(i*13.25)*1.48,y=cos(i*6.087)*.711;
            double r=i%7==0?.018:.007;
            e(x,1.839+y,.12,r,r,.007,LAMP);
            e(x*1.9,3.087,y*4.1,.023,.01,.023,GLOW|0x9cbaf1);
        }
        for(int i=1;i<7;i++) {
            rod(-1.12+.34*(i-1),1.78+.271*sin((i-1)*1.41),.13,
                -1.12+.34*i,1.78+.271*sin(i*1.41),.13,.008,BRASS);
        }
        g.detail(10);
    }

    private void stageBackdrop() {
        if(room==5) {
            for(int j=-2;j<=2;j++) b(0,1.797+.138*j,.055,3.13,.014,.025,WALNUT);
            for(int j=0;j<8;j++) {
                double x=-1.26+.35*j,y=1.728+.069*((j*5)%7-2);
                e(x,y,.091,.094,.062,.029,INK);
                b(x+.082,y+.228,.091,.023,.455,.035,INK);
            }
        } else if(room==16) {
            for(int i=-1;i<=1;i++) {
                at(i*1.05,1.877,.046,0);
                if(i==0) sailboat(); else if(i<0) flowerPrint(); else painting(.846,.618);
                end();
            }
        } else {
            b(0,1.632,.06,3.6,2.071,.065,INK);
            b(0,1.632,.101,3.436,1.94,.021,GLOW|0xf6e9cd);
            for(int i:SIDES) for(int j=0;j<7;j++) tube(i*(1.799+.202*j),1.562,.176,.118,2.885,WINE);
            for(int i=0;i<28;i++) {
                double x=-1.58+.117*i;
                for(int s:SIDES) b(x,1.63+.886*s,.117,.079,.078,.013,INK);
            }
            for(int i=-1;i<=1;i++) {
                at(i*.86,1.64,.133,0); g.scale(.83f,.83f,.83f);
                if(i==0) sailboat(); else if(i<0) flowerPrint(); else painting(.805,.685);
                end();
            }
        }
    }
    /** A piece is drawn once in its local frame, in the footprint specified by the plan. */
    private void furniture(RoomPlans.Item item) {
        double w=item.width,d=item.depth;
        g.detail(10);
        switch(item) {
            case FLOORLAMP: bulbLamp(1.68); break;
            case TREE: tallPlant(); break;
            case GLOBE: globe(); break;
            case SOFA: sofa(); break;
            case BED: g.ry(-90); bed(); break;
            case BOOKSHELF: library(room%4); break;
            case BASKET: basket(); break;
            case CHAIR:
                kit(FurnitureKit.loungeChairRelax,w,.98,d,BRASS,room==23?WINE:DRAPES[room],WALNUT);
                break;
            case WORKSTOOL: case DINER:
                table(.413,.457,.399,WALNUT);
                at(0,.485,0,0); seat(.452,.076,.442,DRAPES[room]); end();
                if(item==RoomPlans.Item.DINER) {
                    for(int s:SIDES) b(s*.193,.675,-.209,.039,.611,.044,WALNUT);
                    for(int i=0;i<3;i++) b(0,.697+i*.119,-.209,.386,.075,.043,WALNUT);
                }
                break;
            case NIGHT:
                chest(w,.58,d,2,1,WALNUT); at(0,.58,.032,0); bulbLamp(.468); end(); break;
            case BUREAU:
                chest(w,.871,d,3,2,OAK);
                at(.473,.871,.017,0); bookStack(4); end();
                at(-.364,.871,0,0); kit(FurnitureKit.plantSmall3,.209,.337,.182,0xc78541,0x628943); end();
                break;
            case RACK: kit(FurnitureKit.coatRackStanding,w,1.802,d,WALNUT); break;
            case SPEAKER: kit(FurnitureKit.speaker,w,1.209,d,DARK,IRON); break;
            case TV:
                chest(w,.558,d,1,3,WALNUT);
                at(0,.558,0,0); kit(FurnitureKit.televisionVintage,1.072,.744,.592,METAL|0x365164,OAK,IRON,INK);
                for(int s:SIDES) rod(0,.70,0,s*.286,1.068,0,.007,PEWTER);
                end(); break;
            case RECORDS:
                openStorage(w,.721,d,1,WALNUT);
                for(int i=0;i<27;i++) {
                    b(-.534+.039*i,.296,.067,.036,.446,.46,BOOKS[i%8]);
                    b(-.534+.039*i,.416,.3,.035,.066,.011,IVORY);
                }
                b(0,.788,0,w-.13,.099,d-.09,OAK);
                tube(-.175,.848,.021,.225,.023,INK);
                tube(-.175,.865,.021,.072,.011,0xd6703a);
                rod(.262,.916,-.141,-.023,.899,.064,.014,PEWTER);
                tube(.262,.874,-.141,.031,.088,IRON);
                break;
            case DESK: case ATLAS:
                table(w,.801,d,WALNUT);
                at(w*.29,.801,.074,0); bookStack(4); end();
                if(item==RoomPlans.Item.ATLAS) {
                    at(-.362,.801,0,0); g.scale(.636f,.636f,.636f); globe(); end();
                } else {
                    at(-.616,.801,0,0); bulbLamp(.492); end();
                    b(0,.808,.058,.472,.01,.382,LINEN);
                    rod(.041,.827,-.063,.227,.827,.078,.009,INK);
                }
                break;
            case HALL_MIRROR: mirrorFrame(w,d); break;
            case HALL_VASE:
                b(0,.336,0,.293,.672,.297,WALNUT);
                for(int i=0;i<2;i++) b(0,.039+i*.647,0,.395,.076,.401,OAK);
                tube(0,.759,0,.119,.068,BRASS);
                e(0,.949,0,.167,.212,.164,room==27?0x7995b8:0x318478);
                taper(0,1.165,0,.072,.112,.162,BRASS);
                blossoms(1.24);
                break;
            case HALL_SEAT:
                table(w,.377,d-.04,WALNUT);
                at(0,.432,0,0); seat(w,.123,d,DRAPES[room]); end();
                for(int i:SIDES) {
                    b(i*.801,.548,0,.072,.335,.444,WALNUT);
                    rod(i*.802,.713,-.20,i*.802,.713,.205,.051,BRASS);
                }
                break;
            case PIANO: piano(); break;
            case DRUMS: drums(); break;
            case GUITAR: guitar(); break;
            case SINK: kit(FurnitureKit.kitchenSink,w,1.11,d,TRIM,PEWTER,IRON,PEWTER,BRASS,JADE); break;
            case RANGE:
                b(0,.45,0,w,.9,d,0xe3dfd2);
                b(0,.353,.371,.71,.521,.03,IRON);
                b(0,.349,.395,.60,.431,.022,METAL|0x374a51);
                b(0,.613,.431,.63,.04,.041,PEWTER);
                for(int i=-2;i<=2;i++) rod(.146*i,.769,.366,.146*i,.769,.412,.043,INK);
                for(int s:SIDES) for(int j:SIDES) tube(.197*s,.91,.159*j,.126,.022,IRON);
                tube(.195,1.016,.159,.136,.193,PEWTER);
                e(.195,1.109,.159,.14,.032,.14,0x9b4932);
                tube(.195,1.147,.159,.022,.029,IRON);
                rod(.278,1.039,.157,.488,1.039,.157,.027,IRON);
                break;
            case FRIDGE:
                b(0,.967,-.041,w,1.921,d-.09,0x86b8ac);
                b(0,1.235,.354,w-.009,1.354,.064,0x9dc7b8);
                b(0,.278,.354,w-.009,.519,.064,0x9dc7b8);
                for(int i=0;i<2;i++) b(-.315,.292+i*.592,.405,.044,.276,.047,PEWTER);
                b(.074,1.435,.393,.248,.328,.007,IVORY);
                for(int j=0;j<4;j++) b(.074,1.494-.043*j,.399,.175,.009,.006,NAVY);
                e(.059,1.596,.41,.028,.028,.017,0xc64a2f);
                break;
            case COFFEE: case BUFFET:
                chest(w,.856,d,3,3,room==4?TRIM:WALNUT);
                at(-.436,.856,.024,0);
                if(item==RoomPlans.Item.COFFEE) kit(FurnitureKit.kitchenCoffeeMachine,.319,.385,.422,IRON,PEWTER,IVORY);
                else fruit();
                end();
                at(.431,.856,.099,0); cup(); end();
                break;
            case TABLE: case TEA:
                table(w,.759,d,WALNUT);
                b(0,.763,0,w+.022,.023,.381,LINEN);
                for(int i:SIDES) {
                    tube(i*w*.303,.786,.005,.16,.022,IVORY);
                    tube(i*w*.303,.799,.005,.119,.009,0xe3dfcf);
                    for(int j:SIDES) rod(i*w*.303+.21*j,.79,-.096,i*w*.303+.21*j,.79,.102,.009,PEWTER);
                    at(i*w*.298,.764,-.306,0); cup(); end();
                }
                at(0,.78,0,0); fruit(); end(); break;
            case CHINA:
                openStorage(w,1.95,d,5,WALNUT);
                for(int j=0;j<5;j++) for(int i=-2;i<=2;i++) {
                    at(i*.251,.067+j*.376,.039,0);
                    if(j%2==1) cup();
                    else {
                        taper(0,.063,0,.047,.096,.126,IVORY);
                        tube(0,.129,0,.098,.01,BRASS);
                        tube(0,.136,0,.085,.005,0x346878);
                    }
                    end();
                }
                break;
            case SAMOVAR: samovar(); break;
            case BATH: bath(); break;
            case WASHSTAND:
                chest(w,.793,d,2,2,TRIM);
                taper(0,.872,.031,.212,.306,.149,IVORY);
                tube(0,.951,.031,.277,.01,0xa7cfce);
                rod(0,.801,-.24,0,1.16,-.24,.021,PEWTER);
                rod(0,1.16,-.24,0,1.16,-.019,.021,PEWTER);
                b(0,1.673,-.305,.985,.789,.043,BRASS);
                b(0,1.673,-.273,.921,.725,.036,METAL|0xb4c8ce);
                break;
            case TOWELS: case FABRIC:
                openStorage(w,1.85,d,4,TRIM);
                for(int row=0;row<4;row++) {
                    if(item==RoomPlans.Item.TOWELS) {
                        for(int s:SIDES) { at(s*.329,.067+.445*row,0,0); towels(3,.523); end(); }
                    } else {
                        for(int j=-3;j<=3;j++) {
                            double y=.163+row*.445;
                            rod(j*.174,y,-.206,j*.174,y,.263,.085,CLOTH|BOOKS[(j+8+row)%8]);
                            rod(j*.174,y,.262,j*.174,y,.269,.026,OAK);
                        }
                    }
                }
                break;
            case SEWING: sewing(); break;
            case MANNEQUIN: tailor(); break;
            case CLOTHES: clothes(); break;
            case BOOTS:
                openStorage(w,.758,d,2,WALNUT);
                for(int j=0;j<2;j++) for(int i=0;i<6;i++) {
                    double x=-.5+i*.197,y=.141+j*.344;
                    int c=BOOKS[(i/2+3*j)%8];
                    e(x,y,.033,.081,.078,.162,c);
                    tube(x,y+.091,-.059,.073,.174,c);
                    tube(x,y+.183,-.059,.076,.018,INK);
                }
                break;
            case FLOWERS: case ORANGERY:
                b(0,.226,0,w,.443,d,OAK);
                b(0,.434,0,w+.018,.064,d+.017,WALNUT);
                b(0,.467,0,w-.053,.013,d-.059,DARK);
                for(int j=-2;j<=2;j++) {
                    at(.243*j,0,.063*(j%2),j*31);
                    if(item==RoomPlans.Item.ORANGERY) {
                        rod(0,.45,0,0,1.4+.16*(j%2),0,.026,WALNUT);
                        e(0,1.4+.16*(j%2),0,.201,.456,.208,0x427748);
                        e(0,1.493+.16*(j%2),.21,.071,.071,.071,0xea933a);
                    } else blossoms(.473);
                    end();
                }
                break;
            case FOUNTAIN:
                tube(0,.066,0,.478,.119,0xb0b1a1);
                tube(0,.128,0,.437,.024,METAL|0x63bec6);
                for(int j=0;j<3;j++) {
                    tube(0,.273+.27*j,0,.046,.36,0xb0b1a1);
                    taper(0,.387+.27*j,0,.091,.342-.081*j,.123,0xb0b1a1);
                    tube(0,.454+.27*j,0,.303-.081*j,.006,METAL|0x67ccd5);
                }
                e(0,1.025,0,.07,.084,.07,BRASS);
                break;
            case AQUARIUM: case CORAL: aquarium(w,d,item==RoomPlans.Item.CORAL); break;
            case TELESCOPE: telescope(); break;
            case PROJECTOR: projector(); break;
            case BOXES: crates(); break;
            case TOOLS: tools(); break;
            case GAME: arcade(); break;
            case TRACK: raceway(); break;
            case BLOCKS: blocks(); break;
            case DOLLHOUSE: cottage(); break;
            case EASEL: easel(); break;
            case PALETTE:
                table(w,.81,d,OAK);
                e(0,.83,.034,.277,.024,.175,TRIM);
                for(int j=0;j<7;j++) {
                    e(.202*cos(j),.858,.118*sin(j),.042,.013,.034,BOOKS[j]);
                    tube(-.506+j*.169,.891,-.209,.063,.158,BOOKS[j]);
                    tube(-.506+j*.169,.975,-.209,.064,.017,IVORY);
                }
                break;
            case WEIGHTS: case BENCH: case PUNCH: case BALLS: gym(item); break;
        }
        g.detail(10);
    }

    private void table(double w,double h,double d,int timber) {
        b(0,h-.031,0,w,.062,d,timber);
        b(0,h-.102,0,w-.091,.083,d-.071,timber);
        for(int s:SIDES) for(int j:SIDES) {
            double x=s*(w/2-.079),z=j*(d/2-.067);
            taper(x,(h-.09)/2,z,.027,.041,h-.09,timber);
            tube(x,.027,z,.029,.041,BRASS);
        }
    }
    private void blossoms(double y) {
        g.detail(7);
        for(int j=0;j<7;j++) {
            at(0,y,0,j*137);
            double h=.289+.109*(j%3);
            rod(0,0,0,.154,h,0,.008,0x417142);
            e(.131,h*.56,0,.069,.021,.035,0x588a4a);
            e(.154,h,0,.056,.062,.058,j%2==0?0xf4a767:0xd0484c);
            end();
        }
        g.detail(10);
    }
    private void fruit() {
        taper(0,.053,0,.076,.191,.105,0x4f8184);
        for(int j=0;j<6;j++) e(.11*sin(j),.123,.11*cos(j),.06,.066,.06,j%2==0?0xe99723:0xbb3932);
        e(0,.171,0,.071,.073,.071,0x739446);
    }
    private void piano() {
        b(0,.672,-.151,1.671,1.29,.445,DARK);
        b(0,1.325,-.151,1.704,.042,.475,WALNUT);
        b(0,.724,.195,1.687,.086,.355,DARK);
        for(int i:SIDES) {
            b(i*.785,.389,.284,.081,.778,.086,WALNUT);
            b(i*.79,.804,.193,.079,.118,.375,WALNUT);
            b(i*.075,.023,.134,.059,.031,.21,BRASS);
        }
        for(int i=0;i<42;i++) {
            double x=(i-20.5)*.0351;
            b(x,.787,.219,.033,.039,.306,IVORY);
            if(i%7!=2 && i%7!=6) b(x+.017,.829,.149,.021,.056,.185,INK);
        }
        for(int i:SIDES) {
            b(i*.128,1.114,.088,.241,.311,.015,IVORY);
            for(int j=0;j<9;j++) b(i*.128,1.205-j*.024,.098,.188,.004,.005,INK);
        }
    }
    private void drums() {
        g.detail(16);
        rod(0,.307,-.289,0,.307,.278,.301,WINE);
        rod(0,.307,.278,0,.307,.307,.287,IVORY);
        for(int i:SIDES) {
            tube(i*.37,.56,0,.179,.27,WINE);
            tube(i*.37,.699,0,.187,.026,PEWTER);
            tube(i*.37,.218,0,.016,.436,IRON);
            tube(i*.562,.537,-.173,.014,1.062,PEWTER);
            taper(i*.562,1.072,-.173,.187,.033,.045,BRASS);
            for(int j:SIDES) rod(i*.562,.18,-.173,i*.565,0,-.173+j*.207,.012,PEWTER);
        }
    }
    private void guitar() {
        b(0,.04,0,.483,.08,.302,IRON);
        e(0,.271,0,.232,.241,.082,OAK);
        e(0,.536,0,.176,.185,.074,OAK);
        rod(0,.442,.073,0,.442,.092,.066,INK);
        b(0,.85,0,.089,.659,.064,DARK);
        b(0,1.201,0,.137,.166,.072,OAK);
        b(0,.261,.089,.141,.026,.025,INK);
        for(int i=0;i<6;i++) rod(-.028+i*.011,.262,.1,-.028+i*.011,1.262,.052,.002,PEWTER);
    }
    private void samovar() {
        table(1.34,.757,.729,OAK);
        tube(0,.806,0,.164,.093,BRASS);
        e(0,1.102,0,.214,.262,.218,BRASS);
        tube(0,1.355,0,.179,.044,BRASS);
        tube(0,1.415,0,.069,.131,BRASS);
        rod(0,.983,.153,0,.983,.361,.022,BRASS);
        tube(0,1.002,.298,.014,.147,BRASS);
        for(int i:SIDES) {
            rod(i*.18,1.143,0,i*.28,1.143,0,.021,BRASS);
            rod(i*.27,1.143,-.068,i*.27,1.143,.068,.024,DARK);
            at(i*.445,.757,.113,0); cup(); end();
        }
    }
    private void bath() {
        for(int i:SIDES) for(int s:SIDES) e(i*.764,.094,s*.284,.084,.096,.078,BRASS);
        b(0,.339,0,1.85,.414,.85,IVORY);
        b(0,.557,0,1.963,.064,.913,IVORY);
        b(0,.592,0,1.79,.012,.768,METAL|0x8ac7d7);
        for(int j=0;j<26;j++) {
            double x=.76*cos(j*.13),z=.252*sin(j);
            e(x,.603,z,.058,.044,.055,LINEN);
        }
        rod(-.921,.583,0,-.921,.863,0,.026,BRASS);
        rod(-.921,.863,0,-.663,.863,0,.026,BRASS);
        for(int i:SIDES) tube(-.919,.64,.129*i,.041,.105,BRASS);
    }
    private void sewing() {
        table(1.29,.793,.689,WALNUT);
        b(0,.797,0,.527,.012,.672,WINE);
        b(0,.839,.052,.637,.063,.267,IRON);
        b(.215,1.026,.052,.131,.331,.138,IRON);
        b(0,1.187,.052,.568,.133,.126,IRON);
        b(-.22,1.108,.052,.126,.20,.154,IRON);
        rod(-.226,.89,.052,-.226,1.092,.052,.006,PEWTER);
        rod(.279,1.151,.052,.305,1.151,.052,.122,BRASS);
        for(int i=-1;i<=1;i++) {
            tube(i*.103,1.282,.064,.029,.063,OAK);
            tube(i*.103,1.284,.064,.033,.043,BOOKS[i+2]);
        }
        b(0,.727,.333,.527,.159,.015,WINE);
    }
    private void tailor() {
        tube(0,.025,0,.218,.051,DARK);
        tube(0,.619,0,.026,1.218,BRASS);
        taper(0,1.052,0,.212,.139,.277,LINEN);
        taper(0,1.306,0,.139,.231,.231,LINEN);
        taper(0,1.489,0,.232,.091,.134,LINEN);
        tube(0,1.59,0,.071,.113,OAK);
        tube(0,1.17,0,.156,.044,0xf5c457);
        rod(-.162,1.463,.101,.054,.922,.175,.012,0xf5c457);
    }
    private void clothes() {
        b(0,.061,0,2.09,.106,.57,WALNUT);
        b(0,2.181,0,2.09,.088,.579,WALNUT);
        for(int s:SIDES) b(1.013*s,1.142,0,.063,2.11,.579,WALNUT);
        rod(-1,1.931,0,1,1.931,0,.021,PEWTER);
        g.detail(7);
        for(int i=-6;i<=6;i++) {
            at(i*.143,1.93,0,78);
            rod(0,0,0,0,-.107,0,.008,BRASS);
            for(int s:SIDES) rod(0,-.107,0,.21*s,-.208,0,.011,OAK);
            double h=1.0+(i%3)*.162;
            int c=CLOTH|BOOKS[(i+8)%8];
            b(0,-.21-h/2,0,.377,h,.074,c);
            for(int s:SIDES) rod(.19*s,-.229,0,.25*s,-.892,0,.055,c);
            end();
        }
    }

    private void aquarium(double w,double d,boolean coral) {
        chest(w,.626,d,2,coral?2:3,DARK);
        b(0,1.17,-d*.44,w,1.083,.058,GLOW|0x1a5971);
        b(0,1.71,0,w,.089,d,IRON);
        b(0,.674,0,w,.089,d,IRON);
        for(int i:SIDES) for(int j:SIDES) b(i*(w*.5-.027),1.17,j*(d*.5-.028),.054,1.07,.056,IRON);
        b(0,1.656,0,w-.132,.032,.21,GLOW|0x88f5fc);
        g.detail(8);
        for(int j=0;j<15;j++) {
            double x=w*(j-7)*.0601;
            e(x,.746,.05*sin(j),.128,.084,.138,j%2==0?0x976553:0xb59271);
            rod(x,.751,0,x+.054*sin(j),.957+.116*cos(j),-.085,.024,coral?0xd46457:0x5bab72);
        }
        for(int j=0;j<5;j++) {
            double x=(j-2)*w*.158,y=1.133+.223*sin(3.67*j+1);
            at(x,y,.109,j%2==0?0:180);
            int c=j%2==0?0xee9142:0xfad76d;
            e(0,0,0,.121,.061,.047,c);
            e(-.116,0,0,.047,.067,.014,c);
            e(.063,.018,.037,.011,.011,.011,INK);
            e(.063,.018,-.037,.011,.011,.011,INK);
            end();
        }
    }
    private void telescope() {
        for(int i=0;i<3;i++) {
            at(0,0,0,i*120);
            rod(.457,.023,0,.023,1.115,0,.027,WALNUT); end();
        }
        e(0,1.119,0,.111,.099,.103,BRASS);
        at(0,1.221,0,52); g.rx(43);
        rod(0,0,-.556,0,0,.391,.112,0xece6d6);
        rod(0,0,-.581,0,0,-.491,.128,BRASS);
        rod(0,0,-.592,0,0,-.57,.105,METAL|0x263849);
        rod(0,0,.39,0,0,.577,.057,IRON);
        rod(0,.138,-.25,0,.138,.188,.028,BRASS);
        rod(0,.116,-.092,0,.145,-.092,.022,IRON);
        end();
    }
    private void projector() {
        table(.84,.916,.67,DARK);
        b(0,1.106,0,.564,.38,.354,IRON);
        rod(.199,1.17,-.158,.199,1.17,-.311,.092,PEWTER);
        rod(.199,1.17,-.307,.199,1.17,-.314,.082,LAMP);
        for(int s:SIDES) {
            rod(.169*s,1.41,-.073,.169*s,1.41,.024,.154,PEWTER);
            for(int i=0;i<5;i++) {
                double x=.169*s+.096*cos(i*PI*.4),y=1.41+.096*sin(i*PI*.4);
                rod(x,y,-.076,x,y,.029,.034,INK);
            }
        }
    }
    private void crates() {
        for(int i=0;i<3;i++) {
            at(i<2?(i-.5)*.53:.072,i==2?.48:0,.007,i==2?8:0);
            b(0,.24,0,.506,.48,.551,WOOD|0xbe8e5d);
            b(0,.24,.277,.088,.48,.013,0xe3bb84);
            b(0,.487,0,.088,.015,.551,0xe3bb84);
            b(.139,.307,.278,.143,.09,.011,IVORY);
            for(int j=0;j<3;j++) b(.139,.286+.016*j,.287,.106,.006,.011,INK);
            end();
        }
    }
    private void tools() {
        table(2.04,.901,.73,OAK);
        b(0,1.475,-.326,1.96,1.14,.052,WALNUT);
        for(int j=0;j<7;j++) {
            double x=.24*(j-3);
            b(x,1.67,-.254,.038,.38,.036,PEWTER);
            tube(x,1.429,-.254,.043,.213,j%2==0?0xc44531:0x237486);
            if(j%2==0) b(x,1.832,-.254,.193,.061,.069,IRON);
            else taper(x,1.864,-.254,.024,.006,.086,PEWTER);
        }
        b(-.576,.971,.217,.402,.135,.24,0x356c87);
        for(int s:SIDES) b(-.576+.106*s,1.085,.217,.034,.15,.26,PEWTER);
        for(int j=0;j<4;j++) b(.33,.941+j*.081,0,.965,.076,.21,j%2==0?WALNUT:OAK);
    }
    private void arcade() {
        b(0,.457,0,.864,.902,.819,NAVY);
        b(0,1.364,-.153,.866,.929,.514,INK);
        b(0,1.83,-.071,.884,.178,.738,WINE);
        b(0,1.833,.306,.743,.10,.029,LAMP);
        b(0,1.323,.107,.754,.688,.027,0x123741);
        for(int i=0;i<6;i++) for(int j=0;j<3;j++)
            b(-.294+i*.118,1.399+j*.079,.13,.109,.066,.021,GLOW|BOOKS[(i+j)%8]);
        b(.104,1.083,.134,.236,.026,.022,LAMP);
        e(.171,1.211,.138,.031,.031,.031,LAMP);
        b(0,.924,.084,.87,.088,.689,OCHRE);
        tube(-.216,1.008,.269,.014,.128,IRON);
        e(-.216,1.077,.269,.046,.047,.046,WINE);
        for(int s:SIDES) tube(.196+s*.074,.979,.257,.045,.047,s==1?WINE:JADE);
        b(0,.526,.418,.198,.29,.021,IRON);
        b(0,.58,.437,.101,.023,.021,LAMP);
    }
    private void raceway() {
        table(1.53,.51,.88,TRIM);
        b(0,.534,0,1.47,.036,.794,INK);
        for(int j=-5;j<=5;j++) b(j*.124,.556,0,.071,.009,.022,IVORY);
        for(int s:SIDES) {
            at(.209*s,.555,.166*s,s==1?0:180); toyCar(s==1?0xb2362d:0x4188ab); end();
            b(0,.571,.391*s,1.47,.052,.031,WINE);
        }
    }
    private void blocks() {
        chest(.95,.411,.64,1,1,TRIM);
        for(int j=0;j<5;j++) for(int i=j;i<5;i++) {
            at((i-2-j*.5)*.174,.411+j*.157,0,0);
            b(0,.079,0,.165,.157,.16,WOOD|BOOKS[(i+j)%8]);
            b(0,.08,.081,.12,.119,.01,LINEN);
            e(0,.08,.089,.036,.036,.01,BOOKS[(i+j)%8]);
            end();
        }
    }
    private void cottage() {
        table(1.26,.561,.66,OAK);
        b(0,.916,0,.957,.71,.498,0xd9a471);
        for(int i:SIDES) {
            at(i*.26,1.401,0,0); g.rz(-i*32); b(0,0,0,.658,.066,.616,WINE); end();
            for(int j=0;j<2;j++) {
                b(i*.311,.777+.297*j,.258,.204,.216,.033,IVORY);
                b(i*.311,.777+.297*j,.28,.164,.176,.013,0x437987);
                b(i*.311,.777+.297*j,.291,.018,.179,.014,TRIM);
            }
        }
        g.tri(-.476f,1.267f,.249f,.476f,1.267f,.249f,0,1.56f,.249f,0xd9a471);
        b(0,.788,.259,.233,.454,.044,WALNUT);
        b(.278,1.48,-.061,.125,.301,.129,WINE);
    }
    private void easel() {
        for(int i:SIDES) rod(i*.433,0,.28,i*.213,1.929,.032,.027,OAK);
        rod(0,0,-.391,0,1.87,.053,.028,OAK);
        b(0,.737,.243,1.009,.045,.155,OAK);
        at(0,1.261,.188,0); g.rx(-8);
        if(room==14) painting(.94,1.01);
        else flowerPrint();
        end();
    }
    private void gym(RoomPlans.Item type) {
        switch(type) {
            case WEIGHTS:
                for(int s:SIDES) b(s*.711,.471,0,.086,.942,.314,IRON);
                for(int j=0;j<3;j++) {
                    double y=.234+.299*j;
                    b(0,y-.092,0,1.71,.076,.392,IRON);
                    for(int k=-1;k<=1;k++) {
                        double x=.41*k;
                        rod(x-.148,y,.083,x+.148,y,.083,.023,PEWTER);
                        for(int s:SIDES) rod(x+s*.077,y,.083,x+s*.163,y,.083,.095,BOOKS[j+3]|METAL);
                    }
                }
                break;
            case BENCH:
                table(1.476,.387,.567,IRON);
                at(0,.448,0,0); seat(1.52,.134,.591,WINE);end(); break;
            case PUNCH:
                tube(0,.083,0,.346,.155,IRON);
                tube(0,.44,0,.036,.704,PEWTER);
                tube(0,1.111,0,.242,1.034,WINE);
                for(int i:SIDES) tube(0,1.111+i*.451,0,.247,.076,INK);
                break;
            case BALLS:
                openStorage(1.4,1.592,.53,3,OAK);
                for(int j=0;j<3;j++) for(int i=-1;i<=1;i++) {
                    e(i*.417,.26+.508*j,0,.187,.187,.187,BOOKS[(j*3+i+8)%8]);
                    tube(i*.417,.26+.508*j,0,.188,.015,IVORY);
                }
                break;
            default: throw new IllegalArgumentException("Not gym equipment");
        }
    }
}
