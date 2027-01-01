import java.nio.file.Path;
import java.nio.*;
import java.nio.file.*;
import org.jetbrains.skia.*;
public class RimCheck {
    public static void main(String[] args) throws Exception {
        Path dir=Path.of(args[0]);
        String src=by.sss.shouhunxiaogui.KeyboardRimKt.BoardEdgeProgram;
        Files.writeString(dir.resolve("rim.sksl"),src);
        RuntimeEffect fx=RuntimeEffect.Companion.makeForShader(src);
        for(int r:new int[]{0,48,82,108}) {
            for(String name:new String[]{"reference","clear","dark"}) {
                int w=1320,h=1044;
                int color=name.equals("reference")?0xf5dddee3:name.equals("clear")?0x70ebecf1:0xcc35363b;
                float[] u={w,h,r,r,183,183,3,0,.95f,.9f,13,.667f,1,0,.5f,2f,name.equals("dark")?1f:0f};
                ByteBuffer b=ByteBuffer.allocate(u.length*4).order(ByteOrder.nativeOrder());
                for(float v:u)b.putFloat(v);
                Data data=Data.Companion.makeFromBytes(b.array(),0,b.capacity());
                Shader child=Shader.Companion.makeColor(color);
                Shader shader=fx.makeShader(data,new Shader[]{child},null);
                Surface surface=Surface.Companion.makeRasterN32Premul(w,h);
                Paint paint=new Paint();paint.setShader(shader);
                surface.getCanvas().clear(0xff96959a).drawPaint(paint);
                Files.write(dir.resolve("rim-"+r+"-"+name+".png"),surface.makeImageSnapshot().encodeToData(EncodedImageFormat.PNG,100).getBytes());
                surface.close();paint.close();shader.close();child.close();data.close();
            }
        }
        System.out.println("OK "+src.length());
    }
}
