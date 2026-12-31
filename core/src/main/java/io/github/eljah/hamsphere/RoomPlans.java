package io.github.eljah.hamsphere;

import static io.github.eljah.hamsphere.RoomPlans.Item.*;

/** The same placement list drives 3D props and collisions at paw height. */
final class RoomPlans {
    private static final float HALL_WALL=2.51f;
    enum Item {
        // Width, depth, supporting surface height. Smaller raised parts use local X/Z.
        PIANO(1.70,.76,.81,top(0,-.15,1.67,.45,1.35)), DRUMS(1.40,.95,.71),
        SPEAKER(.31,.29,1.21), GUITAR(.54,.35,.72,top(0,0,.14,.12,1.28)),
        RANGE(.83,.73,.93,top(.195,.159,.28,.28,1.16)), SINK(.81,.71,.90),
        FRIDGE(.86,.76,1.93), COFFEE(1.44,.68,.856,top(-.436,.024,.319,.422,1.24)),
        TABLE(2.45,.94,.774,top(0,0,.37,.37,1.01)), BUFFET(1.77,.59,.856),
        DINER(.53,.55,.52,top(0,-.207,.43,.047,.98)),
        DESK(1.95,.78,.801,top(-.616,0,.33,.33,1.30)), TOOLS(2.04,.73,.901,top(0,-.3,1.96,.12,2.045)),
        BOXES(1.11,.68,.49,top(.072,.007,.51,.55,.975)), WORKSTOOL(.55,.55,.52),
        TREE(.68,.60,1.63), FLOWERS(1.43,.56,.48), FOUNTAIN(.96,.96,.14,top(0,0,.58,.58,.99)),
        ORANGERY(1.32,.75,.48,top(0,0,1.31,.38,1.87)),
        BOOKSHELF(1.59,.53,2.557),
        CHAIR(.83,.94,.15,top(0,-.094,.83,.46,.36),top(0,-.366,.83,.208,.98)),
        FLOORLAMP(.36,.36,1.70), GLOBE(.61,.61,1.21),
        BATH(1.96,.91,.592), WASHSTAND(1.14,.68,.793,top(0,.031,.61,.61,.956)),
        TOWELS(1.45,.62,1.867), BASKET(.63,.63,.466),
        GAME(.88,.85,.968,top(0,-.151,.86,.514,1.92)), DOLLHOUSE(1.26,.66,.561,top(0,0,1.04,.58,1.55)),
        TRACK(1.53,.88,.552), BLOCKS(.95,.64,.411,top(0,0,.81,.16,1.19)),
        PALETTE(1.23,.62,.81), EASEL(.99,.82,1.93), SEWING(1.29,.69,.793,top(0,.052,.64,.27,1.25)),
        FABRIC(1.45,.56,1.867), MANNEQUIN(.46,.46,1.646),
        SOFA(2.49,1.00,.46,top(0,-.33,2.05,.27,.97),top(-1.12,0,.21,.93,.77),top(1.12,0,.21,.93,.77)),
        TV(1.73,.60,.558,top(0,0,1.072,.592,1.302)), RECORDS(1.23,.65,.86),
        BED(2.10,1.08,.596,top(.99,0,.12,1.08,1.29),top(.69,0,.39,.87,.853)),
        NIGHT(.61,.61,.58,top(0,.032,.34,.34,1.06)), BUREAU(1.72,.59,.871), RACK(.58,.58,1.802),
        WEIGHTS(1.75,.51,.95), BENCH(1.52,.69,.515), PUNCH(.74,.72,1.628), BALLS(1.40,.53,1.609),
        SAMOVAR(1.34,.75,.757,top(0,0,.44,.44,1.48)), CHINA(1.44,.56,1.967),
        TEA(1.48,.83,.774,top(0,0,.37,.37,1.01)), AQUARIUM(2.28,.68,1.755), CORAL(1.33,.68,1.755),
        PROJECTOR(.84,.67,.916,top(0,0,.65,.36,1.56)), TELESCOPE(1.07,1.03,1.47),
        ATLAS(1.44,.74,.801,top(-.362,0,.38,.38,1.58)),
        CLOTHES(2.09,.6,2.225), BOOTS(1.36,.45,.775), HALL_VASE(.43,.42,1.246),
        // Centre the frame on the optical plane. Its moulding and backing
        // project equally far on either side, with the collision face in front.
        HALL_MIRROR(2*HallMirror.HALF+.144,2*(HALL_WALL-HallMirror.X),HallMirror.HIGH+.20),
        HALL_SEAT(1.70,.47,.494,top(-.80,0,.08,.44,.76),top(.80,0,.08,.44,.76));

        final float width,depth,height;
        final float[][] raised;
        Item(double w,double d,double h,float[]... raised) {
            width=(float)w; depth=(float)d; height=(float)h; this.raised=raised;
        }
        private static float[] top(double u,double v,double w,double d,double h) {
            return new float[]{(float)u,(float)v,(float)w,(float)d,(float)h};
        }
    }

    static final class Placement {
        final Item type;
        final float x,z,yaw;
        Placement(Item type,int side,double distance,boolean hall) {
            this.type=type;
            x=side*((hall?HALL_WALL:3.15f)-type.depth*.5f);
            z=(float)distance;
            yaw=-90*side;
        }
    }
    private static Placement left(Item item,double z) { return new Placement(item,-1,z,false); }
    private static Placement right(Item item,double z) { return new Placement(item,1,z,false); }
    private static Placement hall(Item item,int side,double z) { return new Placement(item,side,z,true); }

    static final Placement[][] plan=new Placement[28][];
    static final float[][][] blocks=new float[28][][];
    private static void place(int index,Placement... pieces) {
        plan[index]=pieces;
        int count=pieces.length;
        for(Placement p:pieces) count+=p.type.raised.length;
        float[][] rows=new float[count][];
        int j=0;
        for(Placement p:pieces) {
            rows[j++]=new float[]{p.x,p.z,p.type.depth,p.type.width,p.type.height};
            int side=p.yaw<0?1:-1;
            for(float[] a:p.type.raised) {
                rows[j++]=new float[]{p.x-side*a[1],p.z+side*a[0],a[3],a[2],a[4]};
            }
        }
        blocks[index]=rows;
    }

    static {
        place(4, left(RANGE,-2.89),left(SINK,-1.81),left(COFFEE,-.55),left(DINER,1),left(FRIDGE,2.42),
                 right(CHINA,-2.72),right(TABLE,-.43),right(DINER,1.18),right(BUFFET,2.60));
        place(5, left(GUITAR,-2.97), left(DRUMS,-1.49),left(FLOORLAMP,-.19),left(CHAIR,.85),left(RECORDS,2.64),
                 right(SPEAKER,-3.02),right(PIANO,-1.71),right(WORKSTOOL,-.28),right(SPEAKER,.47),right(SOFA,2.13));
        place(6, hall(HALL_MIRROR,1,HallMirror.Z),
                 hall(HALL_VASE,-1,-8.54),hall(HALL_SEAT,-1,-3.30),hall(HALL_VASE,1,-3.30),
                 hall(HALL_VASE,-1,3.30),hall(HALL_SEAT,1,3.30),hall(HALL_VASE,1,8.54));

        place(7, left(DINER,-2.95),left(TABLE,-1.24),left(DINER,.57),left(DINER,1.29),left(BUFFET,2.71),
                 right(BUFFET,-2.49),right(DINER,-1.02),right(TABLE,.77),right(CHINA,2.84));
        place(8, left(BOXES,-2.95),left(DESK,-1.06),left(WORKSTOOL,.47),left(BOXES,1.53),left(RACK,2.98),
                 right(TOOLS,-2.30),right(BUREAU,-.24),right(BOXES,1.39),right(WORKSTOOL,2.79));
        place(9, left(TREE,-3),left(FLOWERS,-1.78),left(FOUNTAIN,-.25),left(FLOWERS,1.22),left(TREE,2.85),
                 right(ORANGERY,-2.74),right(TREE,-1.49),right(CHAIR,-.52),right(FLOWERS,.85),right(ORANGERY,2.61));
        place(10,left(GLOBE,-2.92),left(CHAIR,-1.78),left(FLOORLAMP,-.97),left(DESK,.40),left(BOOKSHELF,2.65),
                 right(BOOKSHELF,-2.69),right(BOOKSHELF,-.97),right(CHAIR,.51),right(BOOKSHELF,2.39));
        place(11,left(BASKET,-2.79),left(BATH,-1.13),left(WORKSTOOL,.3),left(FLOWERS,1.36),left(BASKET,2.94),
                 right(TOWELS,-2.7),right(WASHSTAND,-1.09),right(WASHSTAND,.18),right(TOWELS,2.50));
        place(12,left(DOLLHOUSE,-2.73),left(TRACK,-1.16),left(BLOCKS,.34),left(CHAIR,1.68),left(GAME,2.9),
                 right(GAME,-2.77),right(GAME,-1.69),right(BOXES,-.29),right(SOFA,1.88));
        place(13, hall(HALL_MIRROR,1,HallMirror.Z),
                 hall(HALL_VASE,-1,-8.54),hall(HALL_VASE,1,-8.54),hall(HALL_VASE,-1,-4.31),
                 hall(HALL_SEAT,1,-3.3),hall(HALL_VASE,-1,-1.68),hall(HALL_VASE,1,2.34),
                 hall(HALL_SEAT,-1,3.3),hall(HALL_VASE,-1,4.86),hall(HALL_VASE,1,8.54),hall(HALL_VASE,-1,8.54));

        place(14,left(BOXES,-3),left(EASEL,-1.70),left(WORKSTOOL,-.61),left(PALETTE,.59),left(EASEL,2.32),
                 right(BOXES,-2.93), right(BUREAU,-1.26), right(EASEL,.4),right(PALETTE,2.13));
        place(15,left(MANNEQUIN,-3.05),left(SEWING,-1.72),left(WORKSTOOL,-.58),left(BASKET,.81),left(FABRIC,2.50),
                 right(FABRIC,-2.64),right(FABRIC,-1.06),right(MANNEQUIN,.21),right(DESK,1.72),right(RACK,3.22));
        place(16,left(CHAIR,-2.82),left(FLOORLAMP,-1.77),left(SOFA,-.23),left(CHAIR,1.80),left(TREE,2.95),
                 right(RECORDS,-2.82),right(SPEAKER,-1.53),right(TV,-.17),right(SPEAKER,1.18),right(BUREAU,2.56));
        place(17,left(NIGHT,-2.96),left(BED,-1.40),left(NIGHT,.07),left(CHAIR,1.44),left(FLOORLAMP,2.43),
                 right(CLOTHES,-2.2),right(BUREAU,-.01),right(TREE,1.58),right(RACK,2.96));
        place(18,left(BALLS,-2.59),left(BENCH,-.72),left(WEIGHTS,1.04),left(PUNCH,2.69),
                 right(PUNCH,-2.51),right(WEIGHTS,-.37),right(BENCH,1.43),right(BASKET,2.93));
        place(19,left(TREE,-2.81),left(CHAIR,-1.67),left(TEA,-.24),left(CHAIR,1.13),left(CHINA,2.63),
                 right(SAMOVAR,-2.83),right(CHINA,-1.22),right(TEA,.61),right(CHAIR,2.15),right(TREE,3.12));
        place(20, hall(HALL_MIRROR,1,HallMirror.Z),
                 hall(HALL_SEAT,1,-8.54),hall(HALL_VASE,-1,-3.3),hall(HALL_SEAT,1,-3.3),
                 hall(HALL_SEAT,-1,3.3),hall(HALL_VASE,1,3.3),hall(HALL_SEAT,-1,8.54));

        place(21,left(CORAL,-2.78),left(AQUARIUM,-.49),left(BASKET,1.32),left(CORAL,2.62),
                 right(AQUARIUM,-2.21),right(CORAL,-.04),right(AQUARIUM,2.11));
        place(22,left(DOLLHOUSE,-2.79),left(TRACK,-1.16),left(BLOCKS,.38),left(WORKSTOOL,1.73),left(BOXES,2.91),
                 right(TOOLS,-2.31),right(DOLLHOUSE,-.37),right(TRACK,1.29),right(BLOCKS,2.76));
        place(23,left(SPEAKER,-2.87),left(CHAIR,-1.72),left(CHAIR,-.72),left(CHAIR,.28),left(PROJECTOR,2.48),
                 right(SPEAKER,-2.87),right(CHAIR,-1.72),right(CHAIR,-.72),right(CHAIR,.28),right(SOFA,2.29));
        place(24,left(GLOBE,-3.05),left(TELESCOPE,-1.38),left(WORKSTOOL,-.26),left(ATLAS,1.14),left(BOXES,2.95),
                 right(BOOKSHELF,-2.55),right(GLOBE,-1.14),right(ATLAS,.41),right(CHAIR,2.34),right(FLOORLAMP,3.2));
        place(25,left(RACK,-2.94),left(BOOTS,-1.76),left(BASKET,-.21),left(MANNEQUIN,.62),left(CLOTHES,2.36),
                 right(CLOTHES,-2.35),right(CLOTHES,-.06),right(BOOTS,1.87),right(RACK,3.09));
        place(27, hall(HALL_MIRROR,1,HallMirror.Z),
                 hall(HALL_VASE,1,-8.5),hall(HALL_SEAT,-1,-3.3),hall(HALL_VASE,1,-3.3),
                 hall(HALL_SEAT,1,3.3),hall(HALL_VASE,-1,3.3),hall(HALL_VASE,-1,8.5));
    }
}
