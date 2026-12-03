package app.morphe.extension.newx.pornfilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
public class LocalListMatcherTest {
    private final LocalListMatcher m=LocalList.matcher();
    @Test public void everyEntryDetectedAfterNormalization(){
        List<LocalListMatcher.Entry> es=LocalListMatcher.parseTsv(LocalListData.tsv());
        assertTrue("list size", es.size()>=2000);
        for(LocalListMatcher.Entry e: es){
            LocalListMatcher.Result r=m.match(e.term);
            assertTrue("detect "+e.term, r.matched.contains(e.term));
            if(e.explicit) assertTrue("explicit hides "+e.term, r.hide);
        }
    }
    @Test public void obfuscatedVariantsMatch(){
        assertTrue(m.match("f u c k").hide);
        assertTrue(m.match("fuuuuck").hide);
        assertTrue(m.match("f.u.c.k").hide);
        assertTrue(m.match("p0rn").hide);
        assertTrue(m.match("send nudes").hide);
        assertTrue(m.match("\uD83C\uDF46").hide);
    }
    @Test public void suggestiveNeedsTwo(){
        assertFalse(m.match("sexy").hide);
        assertTrue(m.match("sexy horny").hide);
    }
    @Test public void benignNeverMatches(){
        String[] benign={"Essex","cockpit","breast cancer screening","classic","assessment","hello",
            "the analyst","grape","Scunthorpe","sexual health education","chicken breast recipe",
            "I live in Sussex","the cockpit voice recorder","a glass of water","class assignment",
            "breaststroke technique","peninsula travel","therapist session"};
        for(String b: benign) assertFalse("benign: "+b, m.match(b).hide);
    }
}
