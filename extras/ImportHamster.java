import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;

/** JDK 17. Run java extras/ImportHamster.java pet-hamster.glb from the repo root.
 * The offsets refer to the bufferViews of this exact, hash-checked Mint CC0 mesh.
 * Keep all original triangles, UV seams and the original JPEG diffuse atlas.
 */
class ImportHamster {
    static final String SOURCE="0967a4f4280792d565e5ebf2843aed3d0e2fffe6c7e83fdfa6ab0139d9071286";
    public static void main(String[] args) throws Exception {
        byte[] src=Files.readAllBytes(Path.of(args[0]));
        byte[] hash=MessageDigest.getInstance("SHA-256").digest(src);
        if(!SOURCE.equals(HexFormat.of().formatHex(hash)))throw new IOException("Expected Pet Hamster from Mint");
        ByteBuffer glb=ByteBuffer.wrap(src).order(ByteOrder.LITTLE_ENDIAN);
        int start=28+glb.getInt(12);
        glb.position(start);
        ByteBuffer b=glb.slice().order(ByteOrder.LITTLE_ENDIAN);
        int vertices=12314,indices=58536;
        try(DataOutputStream out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(Path.of("assets/hamster.bin"))))){
            out.writeBytes("HAM1");out.writeShort(vertices);out.writeShort(indices);
            for(int i=0;i<vertices;i++){
                for(int j=0;j<3;j++){
                    float v=b.getFloat(i*12+4*j);
                    if(j==2&&v<-.34f)v=-.34f+(v+.34f)*.17f; // short tail inside the shell
                    out.writeShort(Math.round(v*32767));
                }
                for(int j=0;j<3;j++)out.writeByte(Math.round(b.getFloat(147768+i*12+4*j)*127));
                for(int j=0;j<2;j++)out.writeShort(Math.round(b.getFloat(295536+i*8+4*j)*65535));
            }
            for(int i=0;i<indices;i++)out.writeShort(b.getInt(394048+i*4));
        }
        try(OutputStream out=Files.newOutputStream(Path.of("assets/hamster.jpg"))){
            out.write(src,start+628192,306543);
        }
    }
}
