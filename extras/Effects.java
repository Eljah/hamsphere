import java.io.*;
import java.util.Random;
import javax.sound.sampled.*;
/** Regenerate the one-shot foley effects with java extras/Effects.java from the project root. */
public class Effects {
    public static void main(String[] args)throws Exception{
        Random r=new Random(320);
        double[] pitch={0,240,1410,103,620,530,820,157};
        for(int id=1;id<8;id++){
            int len=id==1?1400:7200;
            byte[] samples=new byte[len*2];
            for(int i=0;i<len;i++){
                double t=i/22050.,p=pitch[id],phase=Math.PI*2*t*p;
                double v=Math.sin(phase*(id==7?1-.9*t:id==1?1-2*t:1))+.22*Math.sin(phase*2.44);
                if(id==3||id==1||id==4)v+=.54*(r.nextDouble()*2-1)*Math.exp(-t*32);
                int amp=(int)(13500*Math.min(1,t*900)*v*Math.exp(-t*(id==1?85:id==3?18:14)));
                samples[i*2]=(byte)amp;samples[i*2+1]=(byte)(amp>>8);
            }
            AudioFormat fmt=new AudioFormat(22050,16,1,true,false);
            AudioSystem.write(new AudioInputStream(new ByteArrayInputStream(samples),fmt,len),AudioFileFormat.Type.WAVE,new File("assets/fx"+id+".wav"));
        }
    }
}
