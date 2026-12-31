package io.github.eljah.hamsphere;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

/** A compact stereo guide. Coordinates are thousandths of a viewing tangent. */
public final class HeadsetHud implements Disposable {
    private static final Color INK = new Color(0x142131ff);
    private static final Color MILK = new Color(0xfff8e7ff);
    private static final Color GOLD = new Color(0xffca66ff);
    private static final Color MINT = new Color(0x8ff2d8ff);
    private static final Color LIGHT = new Color(0xc7dce5ff);
    private static final Color DIM = new Color(0x496071ff);
    private static final float DEPTH = 2f; // metres from the viewer
    private final SpriteBatch batch = new SpriteBatch(1024);
    private final BitmapFont font = new BitmapFont(Gdx.files.internal("vr.fnt"),false);
    private final GlyphLayout layout = new GlyphLayout();
    private final Matrix4 canvas = new Matrix4();
    private final TextureRegion disk, ring, paw, check, square;
    private final NinePatch card;
    private final StringBuilder buffer = new StringBuilder(96);
    private float fx,fy,cx,cy,eyeOffset;
    private boolean webSession,missingHands;
    void browserTracking(boolean missing){
        webSession=true;
        missingHands=missing;
    }

    public HeadsetHud() {
        Texture tex=font.getRegion().getTexture();
        tex.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        font.setUseIntegerPositions(false);
        disk=new TextureRegion(tex,0,0,64,64);
        square=new TextureRegion(tex,29,29,5,5);
        ring=new TextureRegion(tex,64,0,64,64);
        paw=new TextureRegion(tex,192,0,64,64);
        card=new NinePatch(new TextureRegion(tex,256,0,64,64),17,17,17,17);
        check=new TextureRegion(tex,320,0,64,64);
    }

    /** Each eye uses its own asymmetric OpenGL frustum. No shared centre assumption. */
    public void setProjection(float[] p) {
        fx=p[0]; fy=p[5]; cx=-p[8]; cy=-p[9];
    }

    public void draw(Quest s,int width,int height,float targetX,float targetY,
                     boolean visible,boolean isLeftEye) {
        if(width<=0||height<=0)return;
        if(fx<=0||fy<=0){fx=(float)height/width;fy=1;cx=cy=0;}
        eyeOffset=isLeftEye?.032f:-.032f;
        canvas.idt();
        canvas.val[Matrix4.M00]=fx*.001f;
        canvas.val[Matrix4.M11]=fy*.001f;
        canvas.val[Matrix4.M03]=cx+fx*eyeOffset/DEPTH;
        canvas.val[Matrix4.M13]=cy;
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        batch.setProjectionMatrix(canvas);
        batch.begin();
        if(s.won)victory(s);
        else if(s.journal)journal(s);
        else panel(s);
        batch.end();
    }

    private void icon(TextureRegion image,float x,float y,float span,Color color) {
        batch.setColor(color);
        batch.draw(image,x-span*.5f,y-span*.5f,span,span);
    }
    private void card(float x,float y,float w,float h,Color color,float opacity) {
        batch.setColor(color.r,color.g,color.b,opacity);
        card.draw(batch,x-w*.5f,y-h*.5f,w,h);
    }
    // The compact VR atlas has only basic punctuation. Preserve separators in clues.
    private final StringBuilder printable=new StringBuilder(180);
    private CharSequence glyphs(CharSequence input){
        printable.setLength(0);
        for(int i=0;i<input.length();i++){
            char ch=input.charAt(i);
            switch(ch){
                case '№':printable.append('#');break;
                case '→':printable.append(" - ");break;
                case '–':printable.append('-');break;
                case '«':case '»':printable.append('"');break;
                default:printable.append(ch);
            }
        }
        return printable;
    }

    private void text(CharSequence value,float x,float y,float size,float width,Color color) {
        value=glyphs(value);
        float scale=size/48;
        font.getData().setScale(scale);
        font.setColor(color);
        layout.setText(font,value);
        if(layout.width>width){
            font.getData().setScale(scale*width/layout.width);
            layout.setText(font,value);
        }
        font.draw(batch,layout,x-layout.width*.5f,y+font.getCapHeight()*.5f);
    }

    private static final Color DANGER = new Color(0xff937aff);
    private static final String[] DOOR = {"Заперто", "Открыто", "Решено"};
    private static final String[] NUMBER = {"1","2","3","4","5","6"};
    private final int[] states=new int[6];
    private final String[] reasons=new String[6];
    private int cached=-1;
    private String exitReason="", things="";

    private void paragraph(String line,float x,float y,float size,float width,float height,Color color) {
        if(line==null||line.length()==0)return;
        CharSequence words=glyphs(line);
        float scale=size/48;
        do {
            font.getData().setScale(scale);
            layout.setText(font,words,color,width,Align.center,true);
            scale*=.94f;
        } while(layout.height>height&&scale>.28f);
        font.draw(batch,layout,x-width*.5f,y+layout.height*.5f);
    }

    private void number(int value){
        if(value<10)buffer.append('0');
        buffer.append(value);
    }
    private StringBuilder stats(Quest s){
        int t=(int)s.clock;
        buffer.setLength(0);
        buffer.append(s.cleared).append(" / 24    ·    ");
        if(t>=3600){buffer.append(t/3600).append(':');}
        number(t/60%60);buffer.append(':');number(t%60);
        buffer.append("    ·    Удары кота  ").append(s.misses);
        return buffer;
    }

    private void progress(float x,String label,float fraction,float grip) {
        icon(ring,x,-321,65,DIM);
        for(int i=0;i<32*fraction;i++){
            float a=i*.19635f;
            icon(disk,x+27*(float)Math.sin(a),-321+27*(float)Math.cos(a),7,fraction>=1?MINT:GOLD);
        }
        if(grip>.15f)icon(paw,x,-321,28,GOLD);
        else text(label,x,-321,22,29,MILK);
    }

    private void lock(float x,float y) {
        icon(ring,x,y+4,16,GOLD);
        batch.draw(square,x-9,y-9,18,13);
        icon(disk,x,y-3,5,INK);
    }

    private void panel(Quest s) {
        cached=-1;
        card(0,-319,682,114,INK,.83f);
        progress(-292,"Л",s.wheelL,s.gripL);
        progress(292,"П",s.wheelR,s.gripR);
        buffer.setLength(0);
        buffer.append(Quest.WINGS[s.room/7]).append("   ·   ").append(Quest.ROOMS[s.room]);
        boolean done=s.status(s.room)==2;
        if(done)buffer.append("   ·   Решено");
        text(buffer,0,-288,24,493,done?MINT:GOLD);
        text(stats(s),0,-320,23,487,s.alert>.6f?DANGER:MILK);
        String line=s.holding?s.nearby:s.messageTime>0?s.message:s.nearby;
        if(missingHands&&!s.holding&&s.messageTime<=0)line="Для прыжка держи оба контроллера перед собой";
        if(line==null||line.isEmpty())line=s.strokes<5?"Курки по очереди    ·    A   Журнал":
            "A   Журнал    ·    По кругу обеими руками для прыжка";
        text(line,0,-351,22,501,s.holding?MINT:LIGHT);
    }

    // Looking towards the next wing: the farthest pair of doors goes on top.
    private void journal(Quest s){
        int first=s.room/7*7;
        if(cached!=s.room){
            for(int i=0;i<6;i++){
                states[i]=s.status(first+i);
                reasons[i]=states[i]==0?s.reason(first+i):DOOR[states[i]];
            }
            exitReason=first+13<Quest.ROOMS.length?Quest.WINGS[first/7+1]+"  ·  "+s.reason(first+13):"";
            things=s.contents(s.room);
            cached=s.room;
        }
        card(0,-12,1040,654,INK,.97f);
        text(Quest.WINGS[first/7],-242,265,34,468,GOLD);
        text(stats(s),252,265,25,460,LIGHT);
        if(first+13<Quest.ROOMS.length) {
            paragraph(exitReason,-242,217,20,483,48,MILK);
        }
        card(-242,38,42,299,DIM,.58f);
        if(s.room==first+6)icon(paw,-242,38,32,GOLD);
        for(int i=0;i<6;i++){
            float x=(i%2==0?-372:-112), y=-68+i/2*106;
            int id=first+i, status=states[i];
            Color tint=s.room==id?GOLD:status==2?MINT:status==0?LIGHT:MILK;
            card(x,y,219,97,tint,s.room==id?.24f:.12f);
            text(NUMBER[i],x-87,y+21,19,25,tint);
            if(s.room==id)icon(paw,x-87,y-13,23,GOLD);
            else if(status==2)icon(check,x-87,y-13,23,MINT);
            else if(status==0)lock(x-87,y-13);
            text(Quest.ROOMS[id],x+12,y+21,23,168,tint);
            paragraph(reasons[i],x+12,y-16,19,163,43,status==2?MINT:LIGHT);
        }
        text(Quest.ROOMS[s.room],254,210,32,454,MILK);
        paragraph(s.objective,254,147,27,446,72,GOLD);
        paragraph(s.clue,254,56,23,445,92,MILK);
        paragraph(s.detail,254,-43,22,446,89,LIGHT);
        paragraph(things,254,-131,22,446,72,MINT);
        text("Жёлтая лапка отмечает твоё место",-242,-147,20,448,GOLD);
        text("Зажми боковую кнопку средним пальцем, чтобы удержать груз на повороте",0,-193,22,951,MINT);
        text("Прыжок   ·   Одновременно опиши каждой рукой полный круг за 3 секунды",0,-228,22,951,MILK);
        text("Бег   ·   Курки по очереди     Поворот   ·   Правый стик     Тормоз   ·   Нажми на стик",0,-263,22,951,LIGHT);
        String controls=s.rolling?"A   Закрыть   ·   B   Ко входу   ·   X   Выключить вращение":
            "A   Закрыть   ·   B   Ко входу   ·   X   Включить вращение";
        text(webSession?controls+"   ·   Y   Выйти из VR":controls,0,-295,24,941,GOLD);
    }

    private void victory(Quest s) {
        card(0,-125,580,245,INK,.94f);
        icon(disk,0,-47,62,MINT);
        icon(check,0,-47,42,INK);
        text("Свобода!",0,-107,47,532,MILK);
        text(stats(s),0,-158,25,525,LIGHT);
        text("A   Сыграть ещё",0,-208,29,525,GOLD);
    }

    @Override public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
