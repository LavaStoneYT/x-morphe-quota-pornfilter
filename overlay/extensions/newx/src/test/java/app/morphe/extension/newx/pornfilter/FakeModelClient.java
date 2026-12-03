package app.morphe.extension.newx.pornfilter;
import java.util.ArrayList;
import java.util.List;
public final class FakeModelClient implements ModelClient {
    public final List<String> calls=new ArrayList<>();
    public double textP=0.0, imageP=0.0, videoP=0.0;
    public boolean fail=false;
    public double pYesText(String c,String q){calls.add("text:"+q); return fail?-1:textP;}
    public double pYesImage(byte[] b,String m,String c,String q){calls.add("image:"+q); return fail?-1:imageP;}
    public double pYesVideo(byte[] b,String m,String c,String q){calls.add("video:"+q); return fail?-1:videoP;}
    public String name(){return "fake";}
}
