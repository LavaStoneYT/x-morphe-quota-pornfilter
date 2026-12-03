package app.morphe.extension.newx.pornfilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
public class VideoRouterTest {
    private long count(List<VideoRouter.Section> s,String q){return s.stream().filter(x->x.question.equals(q)).count();}
    @Test public void upTo60oneRequest(){ assertEquals(1,VideoRouter.route(30).size()); assertEquals(1,VideoRouter.route(60).size()); assertEquals(1,VideoRouter.route(60.4).size()); }
    @Test public void over60to120twoSections(){ List<VideoRouter.Section> s=VideoRouter.route(90); assertEquals(2,s.size()); assertEquals(2,count(s,VideoRouter.Q_PORN)); assertEquals(0,count(s,VideoRouter.Q_START)); assertEquals(0,s.get(0).startSec,0.01); assertEquals(60,s.get(0).endSec,0.01); assertEquals(60,s.get(1).startSec,0.01); }
    @Test public void exactly120alsoStartQuestion(){ List<VideoRouter.Section> s=VideoRouter.route(120); assertEquals(4,s.size()); assertEquals(2,count(s,VideoRouter.Q_PORN)); assertEquals(2,count(s,VideoRouter.Q_START)); }
    @Test public void over120unchanged(){ assertEquals(1,VideoRouter.route(121).size()); assertEquals(1,VideoRouter.route(150).size()); assertEquals(0,count(VideoRouter.route(150),VideoRouter.Q_START)); }
    @Test public void rounding(){ assertEquals(60,VideoRouter.roundSeconds(59.6)); assertEquals(120,VideoRouter.roundSeconds(119.6)); assertEquals(1,VideoRouter.route(59.6).size()); assertEquals(4,VideoRouter.route(119.6).size()); }
    @Test public void cacheKeysDistinct(){ List<VideoRouter.Section> s=VideoRouter.route(120); java.util.Set<String> keys=new java.util.HashSet<>(); for(VideoRouter.Section x:s) keys.add(x.cacheKey("m1")); assertEquals(4,keys.size()); assertTrue(keys.contains("m1|s0|porn")); assertTrue(keys.contains("m1|s1|start")); }
}
