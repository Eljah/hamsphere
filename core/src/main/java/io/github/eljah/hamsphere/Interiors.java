package io.github.eljah.hamsphere;

import static java.lang.Math.*;
import static io.github.eljah.hamsphere.Geo.*;

/** Five interiors, in metres. A placed prop's front faces local +Z. */
public final class Interiors {
    private static final int OAK=WOOD|0xb66f3d, WALNUT=WOOD|0x6e3925, DARK=WOOD|0x44221f;
    private static final int BRASS=METAL|0xdba752, IRON=METAL|0x343437, PEWTER=METAL|0x99a4a3;
    private static final int IVORY=0xffedcf, TRIM=WOOD|0xefdfbf, INK=0x28232a;
    private static final int LAMP=GLOW|0xffdf91, LINEN=CLOTH|0xf3e4cc;
    private static final int JADE=CLOTH|0x306b63, WINE=CLOTH|0x9d3e36, OCHRE=CLOTH|0xe59e42;
    private static final int NAVY=CLOTH|0x334767, SKY=CLOTH|0x70a7b0;
    private static final int[] BOOKS={0x8a3136,0xdbaa54,0x285d64,0x44272a,0xb0603d,0x567775,0x42506b,0xc9805a};
    private static final int[] WALLS={0xd1c397,0xb9d5db,0xdde2ca,0x839991,0xd7b2a7};
    private static final int[] PANELS={0x697c69,0x7397a4,0x8cbbb3,0x744736,0x957481};
    private static final int[] DRAPES={JADE,WINE,SKY,OCHRE,NAVY};
    private static final int[] SIDES={-1,1};

    // AABB footprints (x,z,width,depth) of furniture below paw height.
    private static final float[][][] BLOCKS={
        { {-2.64f,-3f,.55f,.55f}, {-2.65f,-.65f,1.02f,2.48f}, {-2.7f,1.04f,.37f,.37f},
          {-2.58f,2.46f,.99f,1.05f}, {2.58f,-3.35f,1.22f,.78f},
          {2.89f,-.49f,.64f,2.36f}, {2.63f,1.74f,.98f,1.10f}, {2.86f,3.17f,.56f,.56f} },
        { {-2.62f,-3.22f,1.04f,.68f}, {-2.82f,-.7f,.64f,1.50f}, {-2.47f,.54f,.52f,.50f},
          {-2.67f,2.36f,.94f,1.17f}, {2.61f,-1.88f,1.08f,2.12f},
          {2.92f,1.23f,.54f,1.80f}, {2.61f,2.9f,.76f,.76f} },
        { {-2.76f,-2.66f,.75f,.73f}, {-2.78f,-.95f,.72f,2.6f}, {-2.55f,1.1f,.72f,.56f},
          {-2.89f,2.68f,.55f,1.47f}, {2.90f,-2.3f,.57f,1.60f}, {2.69f,.80f,.61f,.62f},
          {2.8f,2.58f,.74f,1.49f} },
        { {-2.69f,-3.08f,.50f,.5f}, {-2.81f,-.78f,.76f,1.94f}, {-2.30f,-.71f,.58f,.57f},
          {-2.63f,1.2f,.66f,.66f}, {-2.62f,2.78f,.9f,.85f}, {2.94f,-.10f,.51f,6.53f} },
        { {-2.64f,-2.15f,1.07f,2.10f}, {-2.87f,-.68f,.61f,.62f}, {-2.62f,1.23f,.72f,.48f},
          {-2.70f,2.97f,.64f,.64f}, {2.74f,-2.68f,.72f,.76f}, {2.88f,-.58f,.6f,1.78f},
          {2.55f,1.66f,.91f,.91f}, {2.88f,3f,.55f,.55f} }
    };

    public static float[][] obstacles(int room) { return BLOCKS[room]; }

    public static void build(Geo g,int room) {
        Interiors home=new Interiors(g,room);
        g.push();
        g.detail(10);
        home.shell();
        switch(room) {
            case 0: home.living(); break;
            case 1: home.nursery(); break;
            case 2: home.laundry(); break;
            case 3: home.study(); break;
            case 4: home.bedroom(); break;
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

    private void shell() {
        b(0,-.067,0,6.6,.134,7.6,room==2?TILE|0xcbd8d2:FLOOR|0xc78853);
        b(0,3.16,0,6.6,.12,7.6,0xfff1dc);
        at(3.25,0,0,-90); wall(7.5); end();
        at(-3.25,0,-.85,90); window(); end();
        at(0,0,3.75,180);
        for(int i:SIDES) { at(i*1.875,0,0,0); wall(2.75); end(); }
        casing(true);
        end();
        at(0,0,-3.75,0);
        if(room==4) wall(6.5);
        else {
            for(int i:SIDES) { at(i*1.875,0,0,0); wall(2.75); end(); }
            casing(false);
            // Diffuse light and a strip of floor beyond the open doorway.
            b(0,1.3,-1.75,3.8,3,.1,GLOW|0xffeec5);
            b(0,-.04,-.95,3.8,.08,1.9,FLOOR|0xeeaf74);
            for(int i:SIDES) b(i*.56,1.1,-.90,.12,2.2,1.80,0xf0d3ac);
            b(0,2.26,-.90,1,.12,1.80,IVORY);
        }
        if(room!=4) {
            at(-1.23,1.98,.054,0);
            if(room==1) sailboat(); else clock();
            end();
            at(1.30,1.98,.054,0);
            if(room==0) flowerPrint();
            else if(room==2) ventilator();
            else painting(1.04,.80);
            end();
            for(int i:SIDES) {
                at(i*.78,1.48,.06,0);
                b(0,0,0,.1,.14,.03,IVORY);
                b(0,.01,.018,.066,.078,.018,0xc8bdab);
                end();
            }
        }
        end();
        if(room==2 || room==3) {
            at(.12,2.74,0,0);
            kit(FurnitureKit.ceilingFan,1.24,.36,1.43,BRASS,LAMP,WALNUT);
            end();
        } else pendant();
        if(room!=2) rug();
    }

    /** Recessed painted panelling with stepped skirting and cornice. */
    private void wall(double w) {
        b(0,1.55,-.06,w,3.1,.12,WALL|WALLS[room]);
        int panel=(room==2?TILE:WOOD)|PANELS[room];
        b(0,.47,.011,w,.94,.022,panel);
        int n=(int)round(w/.63);
        for(int i=0;i<n;i++) {
            double slot=w/n;
            at(slot*(i+.5)-w/2,0,0,0);
            b(-slot/2+.025,.49,.027,.046,.79,.018,panel);
            if(room!=2) {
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

    private void casing(boolean shut) {
        b(0,2.65,-.06,1,.90,.12,WALL|WALLS[room]);
        for(int i:SIDES) {
            b(i*.554,1.16,.044,.108,2.32,.088,TRIM);
            b(i*.583,1.16,.092,.018,2.32,.018,TRIM);
            b(i*.557,.12,.052,.128,.24,.104,TRIM);
        }
        b(0,2.263,.051,1.25,.126,.102,TRIM);
        b(0,2.331,.066,1.32,.04,.132,TRIM);
        b(0,2.975,.024,1,.057,.048,TRIM);
        b(0,3.02,.038,1,.049,.076,TRIM);
        b(0,3.074,.066,1,.059,.132,TRIM);
        if(shut) {
            b(0,1.10,-.03,1,2.2,.06,OAK);
            for(int i:SIDES) for(int j:SIDES) {
                at(i*.229,1.12+j*.51,.016,0);
                b(0,0,0,.38,.89,.028,WALNUT);
                b(0,0,.015,.35,.86,.018,OAK);
                b(0,0,.03,.31,.82,.017,OAK);
                end();
            }
            b(.437,1.015,.048,.064,.2,.022,BRASS);
            rod(.438,1.04,.052,.438,1.04,.114,.018,BRASS);
            rod(.438,1.04,.114,.31,1.04,.114,.015,BRASS);
            rod(-.26,1.56,.072,-.07,1.56,.072,.019,BRASS);
            b(-.16,1.56,.051,.28,.08,.018,WALNUT);
        }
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
        b(0,4,-8,80,60,.12,GLOW|0xc2e3f3);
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
        taper(0,2.56,0,.334,.13,.183,room==1?SKY:JADE);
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
        boolean runner=room==1 || room==4;
        at(runner?-.97:0,0,room==0?.28:0,0);
        double w=runner?.75:1.685,d=runner?2.35:2.17;
        int edge=room==4?NAVY:WINE,field=room==1?SKY:room==4?WINE:NAVY;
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
        chest(1.04,.96,.68,3,2,TRIM);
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
}
