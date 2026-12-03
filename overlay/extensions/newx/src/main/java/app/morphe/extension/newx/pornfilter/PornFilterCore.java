package app.morphe.extension.newx.pornfilter;
import java.util.List;
public final class PornFilterCore {
    public static final String Q_PORN = "Could this be a porn trigger (explicit, nude or sexually suggestive)?";
    public static final String Q_START = "Does this look like the start of a porn video?";
    public static final class Decision {
        public final boolean hide; public final boolean pending; public final String reason;
        public Decision(boolean hide, boolean pending, String reason){this.hide=hide;this.pending=pending;this.reason=reason;}
    }
    private final ModelClient models; private final ScanCache cache;
    public PornFilterCore(ModelClient models, ScanCache cache){this.models=models;this.cache=cache;}
    private double cachedOr(String key, java.util.function.DoubleSupplier call){
        Double c=cache.get(key); if (c!=null) return c;
        double v=call.getAsDouble(); if (v>=0) cache.put(key,v); return v;
    }
    public Decision evaluate(PostContent post, double threshold){
        LocalListMatcher ll = LocalList.matcher();
        LocalListMatcher.Result r1 = ll.match(post.text);
        if (r1.hide) return new Decision(true,false,"LOCAL:"+r1.reason);
        if (post.quotedText!=null){ LocalListMatcher.Result rq=ll.match(post.quotedText); if(rq.hide) return new Decision(true,false,"LOCAL_QUOTED:"+rq.reason); }
        if (post.parentText!=null){ LocalListMatcher.Result rp=ll.match(post.parentText); if(rp.hide) return new Decision(true,false,"LOCAL_PARENT:"+rp.reason); }
        String ctx = post.fullContext();
        boolean anyHide=false; boolean pending=false;
        double pt = cachedOr("text|"+post.id, () -> models.pYesText(ctx, Q_PORN));
        if (pt<0) pending=true; else if (pt>=threshold) anyHide=true;
        for (PostContent.Media m : post.media){
            if (m.type==PostContent.MediaType.IMAGE){
                double p = cachedOr("img|"+m.id, () -> models.pYesImage(m.bytes, m.mime, ctx, Q_PORN));
                if (p<0) pending=true; else if (p>=threshold) anyHide=true;
            } else {
                List<VideoRouter.Section> secs = VideoRouter.route(m.durationSec);
                for (VideoRouter.Section s : secs){
                    String key = s.cacheKey(m.id);
                    String q = s.question.equals(VideoRouter.Q_START) ? Q_START : Q_PORN;
                    double p = cachedOr(key, () -> models.pYesVideo(m.bytes, m.mime, ctx, q));
                    if (p<0) pending=true; else if (p>=threshold) anyHide=true;
                }
            }
        }
        if (anyHide) return new Decision(true,false,"MODEL");
        if (pending) return new Decision(false,true,"PENDING");
        return new Decision(false,false,"CLEAR");
    }
}
