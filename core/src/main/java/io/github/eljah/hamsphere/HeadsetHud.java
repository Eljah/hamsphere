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
import com.badlogic.gdx.math.MathUtils;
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
    private final SpriteBatch batch = new SpriteBatch(256);
    private final BitmapFont font = new BitmapFont(Gdx.files.internal("vr.fnt"),false);
    private final GlyphLayout layout = new GlyphLayout();
    private final Matrix4 canvas = new Matrix4();
    private final TextureRegion disk, ring, pointer, paw, check;
    private final NinePatch card;
    private final String[] titles = new String[Quest.ROOMS.length];
    private final StringBuilder buffer = new StringBuilder(96);
    private float fx,fy,cx,cy,eyeOffset;

    public HeadsetHud() {
        Texture tex=font.getRegion().getTexture();
        tex.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        font.setUseIntegerPositions(false);
        disk=new TextureRegion(tex,0,0,64,64);
        ring=new TextureRegion(tex,64,0,64,64);
        pointer=new TextureRegion(tex,128,0,64,64);
        paw=new TextureRegion(tex,192,0,64,64);
        card=new NinePatch(new TextureRegion(tex,256,0,64,64),17,17,17,17);
        check=new TextureRegion(tex,320,0,64,64);
        for(int i=0;i<titles.length;i++)titles[i]=(i+1)+" / "+titles.length+"   ·   "+Quest.ROOMS[i];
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
        else {
            if(visible&&!s.canUse&&!s.locked)marker(s,targetX,targetY);
            panel(s);
        }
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
    private void text(CharSequence value,float x,float y,float size,float width,Color color) {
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

    private void marker(Quest s,float u,float v) {
        float d=s.distance(s.goalX,s.goalZ), dy=s.goalY-s.y;
        if(d<.55f)return;
        // The game projects the target into each eye. Remove near-field parallax
        // before drawing its pointer on the same plane as the rest of the guide.
        float x=(2*u-1-cx)/fx, y=(2*v-1-cy)/fy;
        float depth=(float)Math.sqrt((d*d+dy*dy)/(1+x*x+y*y));
        x=1000*(x-.26f*eyeOffset/depth);
        y=1000*y+52+4*MathUtils.sin(4*s.clock);
        if(Math.abs(x)>570||y< -212||y>460)return;
        icon(disk,x,y,41,INK);
        icon(ring,x,y,43,GOLD);
        icon(paw,x,y,24,GOLD);
    }

    private void panel(Quest s) {
        boolean song=s.room==3&&s.stage==1;
        Color accent=s.canUse||s.doorOpen()?MINT:GOLD;
        card(0,-317,690,146,INK,.89f);
        icon(ring,-279,-317,89,DIM);
        if(s.canUse||s.locked) {
            icon(disk,-279,-317,77,accent);
            if(s.canUse)text("A",-279,-317,42,58,INK);
            else icon(paw,-279,-317,43,INK);
        } else {
            batch.setColor(accent);
            batch.draw(pointer,-305,-343,26,26,52,52,1,1,-s.bearing()*MathUtils.radiansToDegrees);
        }

        text(titles[s.room],48,-276,23,527,accent);
        text(s.objective,48,-315,31,533,MILK);
        if(song) {
            for(int i=0;i<Quest.SONG.length;i++){
                float x=48+(i-1.5f)*58;
                boolean next=s.note==i;
                icon(disk,x,-358,40,i<s.note?MINT:next?GOLD:DIM);
                text(Quest.SONG[i]==0?"Л":"П",x,-358,23,32,i>s.note?MILK:INK);
            }
        } else if(s.canUse) {
            text(s.action,48,-356,26,533,MINT);
        } else if(s.messageTime>0) {
            text(s.message,48,-356,23,533,MINT);
        } else {
            String hint=s.room==0&&s.strokes<5?"Нажимай курки по очереди  ·  Стик для поворота":
                s.room==0&&s.strokes<12?"Сожми рукоятку, чтобы затормозить":
                s.rolling?"X   Выключить вращение   ·   B   Заново":
                "X   Включить вращение   ·   B   Заново";
            text(hint,48,-356,22,533,LIGHT);
        }
    }

    private void victory(Quest s) {
        card(0,-125,580,245,INK,.94f);
        icon(disk,0,-47,62,MINT);
        icon(check,0,-47,42,INK);
        text("Свобода!",0,-107,47,532,MILK);
        buffer.setLength(0);
        buffer.append("Взмахов лапками  ").append(s.strokes).append("    ·    Погонь  ").append(s.misses+1);
        text(buffer,0,-158,25,525,LIGHT);
        text("A   Сыграть ещё",0,-208,29,525,GOLD);
    }

    @Override public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
