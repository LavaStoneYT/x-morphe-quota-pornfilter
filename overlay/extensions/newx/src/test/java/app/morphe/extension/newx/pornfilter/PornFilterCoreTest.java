package app.morphe.extension.newx.pornfilter;
import org.junit.Test;
import static org.junit.Assert.*;
public class PornFilterCoreTest {
    private PostContent post(String id,String text,String quoted,String parent){ return new PostContent(id,text,quoted,parent,null,null); }
    @Test public void localHitHidesOffline(){ FakeModelClient f=new FakeModelClient(); f.fail=true; PornFilterCore core=new PornFilterCore(f,new InMemoryScanCache());
        assertTrue(core.evaluate(post("1","send nudes",null,null),0.10).hide); assertEquals(0,f.calls.size()); }
    @Test public void quotedFlaggedHides(){ FakeModelClient f=new FakeModelClient(); PornFilterCore core=new PornFilterCore(f,new InMemoryScanCache());
        assertTrue(core.evaluate(post("2","nice weather","send nudes",null),0.10).hide); }
    @Test public void parentFlaggedHides(){ FakeModelClient f=new FakeModelClient(); PornFilterCore core=new PornFilterCore(f,new InMemoryScanCache());
        assertTrue(core.evaluate(post("3","nice weather",null,"porn video"),0.10).hide); }
    @Test public void video90sTwoRequests(){ FakeModelClient f=new FakeModelClient(); PornFilterCore core=new PornFilterCore(f,new InMemoryScanCache());
        PostContent p=post("4","hello",null,null); p.media.add(new PostContent.Media("v",PostContent.MediaType.VIDEO,"u",90,null,"video/mp4"));
        core.evaluate(p,0.10); long vids=f.calls.stream().filter(c->c.startsWith("video")).count(); assertEquals(2,vids); }
    @Test public void video120sStartQuestion(){ FakeModelClient f=new FakeModelClient(); PornFilterCore core=new PornFilterCore(f,new InMemoryScanCache());
        PostContent p=post("5","hello",null,null); p.media.add(new PostContent.Media("v",PostContent.MediaType.VIDEO,"u",120,null,"video/mp4"));
        core.evaluate(p,0.10); long vids=f.calls.stream().filter(c->c.startsWith("video")).count(); assertEquals(4,vids);
        assertTrue(f.calls.contains("video:"+PornFilterCore.Q_START)); }
    @Test public void thresholdChangeUsesCache(){ FakeModelClient f=new FakeModelClient(); f.textP=0.2; InMemoryScanCache c=new InMemoryScanCache(); PornFilterCore core=new PornFilterCore(f,c);
        assertFalse(core.evaluate(post("6","hello",null,null),0.5).hide); int n=f.calls.size();
        assertTrue(core.evaluate(post("6","hello",null,null),0.10).hide); assertEquals("no rescan",n,f.calls.size()); }
    @Test public void failClosedPending(){ FakeModelClient f=new FakeModelClient(); f.fail=true; PornFilterCore core=new PornFilterCore(f,new InMemoryScanCache());
        PornFilterCore.Decision d=core.evaluate(post("7","hello",null,null),0.10); assertTrue(d.pending); assertFalse(d.hide); }
    @Test public void modelHide(){ FakeModelClient f=new FakeModelClient(); f.textP=0.9; PornFilterCore core=new PornFilterCore(f,new InMemoryScanCache());
        assertTrue(core.evaluate(post("8","hello",null,null),0.10).hide); }
    @Test public void benignClear(){ FakeModelClient f=new FakeModelClient(); f.textP=0.0; PornFilterCore core=new PornFilterCore(f,new InMemoryScanCache());
        PornFilterCore.Decision d=core.evaluate(post("9","a nice day",null,null),0.10); assertFalse(d.hide); assertFalse(d.pending); }
}
