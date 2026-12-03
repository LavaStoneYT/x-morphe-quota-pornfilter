package app.morphe.extension.newx.pornfilter;
import app.morphe.extension.newx.timeline.NewXTimelineFilter;
import app.morphe.extension.newx.timeline.TimelineModelAccess;
import app.morphe.extension.newx.utils.NewXUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/**
 * In-app glue. Synchronous pass = offline local list + cached P(yes); missing answers fail
 * closed (hidden) and are scanned async (small concurrency cap). 'View anyway' reveals an item.
 * Quoted/parent text and media are read via optional bridges on NewXTimelineFilter.
 */
public final class PornFilter {
    private static final ExecutorService POOL=Executors.newFixedThreadPool(3);
    private static final PersistentScanCache CACHE=new PersistentScanCache();
    private PornFilter(){}
    public static Object apply(Object items, TimelineModelAccess ma){
        if(!PornFilterSettings.enabled() || !(items instanceof Iterable<?>)) return items;
        double thr=PornFilterSettings.threshold();
        HttpModelClient http=new HttpModelClient(PornFilterSettings.geminiKey(),PornFilterSettings.cfToken(),PornFilterSettings.cfAccount());
        List<Object> out=new ArrayList<>(); boolean changed=false;
        for(Object o: (Iterable<?>)items){
            Object item = ma.isModuleItem(o) ? ma.getModuleItem(o) : o;
            if(item==null || !ma.isPost(item)){ out.add(o); continue; }
            String id=NewXUtils.identifierToString(ma.getPostId(item));
            if(id==null){ out.add(o); continue; }
            if(HiddenItemsStore.shared().isRevealed(id)){ out.add(o); continue; }
            String text=ma.getPostText(item);
            String quoted=NewXTimelineFilter.getQuotedPostText(item);
            String parent=NewXTimelineFilter.getParentPostText(item);
            // offline local list (text + quoted + parent)
            if(hit(text)||hit(quoted)||hit(parent)){ HiddenItemsStore.shared().recordHidden(id); changed=true; continue; }
            String ctx=(text==null?"":text)+(quoted!=null?"\nQuoted: "+quoted:"")+(parent!=null?"\nParent: "+parent:"");
            Double tc=CACHE.get("text|"+id);
            boolean hide=false, pending=false;
            if(tc==null){ pending=true; final String fid=id, fctx=ctx; POOL.submit(()->{ double p=http.pYesText(fctx,PornFilterCore.Q_PORN); if(p>=0) CACHE.put("text|"+fid,p); }); }
            else if(tc>=thr) hide=true;
            if(hide){ HiddenItemsStore.shared().recordHidden(id); changed=true; continue; }
            if(pending){ HiddenItemsStore.shared().recordHidden(id); changed=true; continue; } // fail closed
            out.add(o);
        }
        return changed? out : items;
    }
    private static boolean hit(String t){ if(t==null) return false; return LocalList.matcher().match(t).hide; }
}
