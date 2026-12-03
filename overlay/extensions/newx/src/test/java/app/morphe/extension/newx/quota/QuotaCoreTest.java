package app.morphe.extension.newx.quota;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
public class QuotaCoreTest {
    @Test public void countUniqueAndTruncate(){ QuotaState st=new QuotaState(null,0,null);
        QuotaCore.Result r=QuotaCore.apply(Arrays.asList("a","b","c","d"),st,2,"2026-12-03",QuotaCore.Surface.HOME);
        assertEquals(Arrays.asList("a","b"),r.visibleIds); assertTrue(r.endCard); assertEquals(2,st.count); }
    @Test public void endCardAfterLastPost(){ QuotaState st=new QuotaState(null,0,null);
        QuotaCore.Result r=QuotaCore.apply(Arrays.asList("a","b"),st,2,"d",QuotaCore.Surface.HOME);
        assertEquals(2,r.visibleIds.size()); assertTrue(r.endCard); }
    @Test public void noEndCardBeforeQuota(){ QuotaState st=new QuotaState(null,0,null);
        QuotaCore.Result r=QuotaCore.apply(Arrays.asList("a"),st,3,"d",QuotaCore.Surface.HOME); assertFalse(r.endCard); }
    @Test public void homeAnimatesOncePerDay(){ QuotaState st=new QuotaState(null,0,null);
        QuotaCore.Result r1=QuotaCore.apply(Arrays.asList("a","b"),st,2,"d1",QuotaCore.Surface.HOME); assertTrue(r1.animate); assertTrue(r1.suggestions);
        QuotaCore.Result r2=QuotaCore.apply(Arrays.asList("a","b"),st,2,"d1",QuotaCore.Surface.HOME); assertFalse(r2.animate); assertTrue(r2.suggestions); }
    @Test public void searchTextOnly(){ QuotaState st=new QuotaState(null,0,null);
        QuotaCore.Result r=QuotaCore.apply(Arrays.asList("a","b"),st,2,"d",QuotaCore.Surface.SEARCH); assertTrue(r.endCard); assertFalse(r.animate); assertFalse(r.suggestions); }
    @Test public void resetOnDateChange(){ QuotaState st=new QuotaState(null,0,null);
        QuotaCore.apply(Arrays.asList("a","b"),st,2,"d1",QuotaCore.Surface.HOME); assertEquals(2,st.count);
        QuotaCore.Result r=QuotaCore.apply(Arrays.asList("c","d"),st,2,"d2",QuotaCore.Surface.HOME); assertEquals(2,st.count); assertEquals(Arrays.asList("c","d"),r.visibleIds); }
    @Test public void quotaZeroOff(){ QuotaState st=new QuotaState(null,0,null);
        QuotaCore.Result r=QuotaCore.apply(Arrays.asList("a","b","c"),st,0,"d",QuotaCore.Surface.HOME); assertEquals(3,r.visibleIds.size()); assertFalse(r.endCard); }
    @Test public void uniqueAcrossPasses(){ QuotaState st=new QuotaState(null,0,null);
        QuotaCore.apply(Arrays.asList("a","b"),st,3,"d",QuotaCore.Surface.HOME);
        QuotaCore.Result r=QuotaCore.apply(Arrays.asList("a","b","c"),st,3,"d",QuotaCore.Surface.HOME); assertEquals(3,st.count); assertTrue(r.endCard); }
}
