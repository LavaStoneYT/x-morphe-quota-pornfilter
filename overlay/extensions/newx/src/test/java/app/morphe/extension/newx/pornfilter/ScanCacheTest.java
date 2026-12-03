package app.morphe.extension.newx.pornfilter;
import org.junit.Test;
import static org.junit.Assert.*;
public class ScanCacheTest {
    @Test public void putGetContains(){ InMemoryScanCache c=new InMemoryScanCache(); assertNull(c.get("k")); assertFalse(c.contains("k")); c.put("k",0.42); assertEquals(0.42,c.get("k"),0.0001); assertTrue(c.contains("k")); }
    @Test public void perSectionQuestionKeys(){ InMemoryScanCache c=new InMemoryScanCache(); for(VideoRouter.Section s:VideoRouter.route(120)) c.put(s.cacheKey("vid"),0.1); assertEquals(4,c.size()); }
}
