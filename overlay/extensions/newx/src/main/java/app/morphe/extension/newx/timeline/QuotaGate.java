package app.morphe.extension.newx.timeline;
import app.morphe.extension.newx.quota.DailyQuotaStore;
import app.morphe.extension.newx.quota.QuotaCore;
import app.morphe.extension.newx.quota.QuotaEndCard;
import app.morphe.extension.newx.quota.QuotaSettings;
import app.morphe.extension.newx.quota.QuotaState;
import app.morphe.extension.newx.utils.NewXUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public final class QuotaGate {
    private QuotaGate(){}
    public static Object apply(Object items, TimelineModelAccess ma){
        if(!QuotaSettings.anyEnabled() || !(items instanceof Iterable<?>)) return items;
        QuotaCore.Surface surface=detectSurface(items, ma);
        int quota = surface==QuotaCore.Surface.HOME ? QuotaSettings.home() : QuotaSettings.search();
        if(quota<=0) return items;
        List<Object> list=new ArrayList<>(); for(Object o:(Iterable<?>)items) list.add(o);
        List<String> ids=new ArrayList<>();
        for(Object o: list){
            Object item = ma.isModuleItem(o)? ma.getModuleItem(o): o;
            if(item!=null && ma.isPost(item)){ String id=NewXUtils.identifierToString(ma.getPostId(item)); if(id!=null) ids.add(id); }
        }
        QuotaState st=DailyQuotaStore.shared().load(surface);
        QuotaCore.Result r=QuotaCore.apply(ids, st, quota, DailyQuotaStore.today(), surface);
        DailyQuotaStore.shared().save(surface, st);
        if(!r.endCard && r.visibleIds.size()==ids.size()) return items;
        Set<String> vis=new HashSet<>(r.visibleIds);
        List<Object> out=new ArrayList<>();
        for(Object o: list){
            Object item = ma.isModuleItem(o)? ma.getModuleItem(o): o;
            if(item!=null && ma.isPost(item)){ String id=NewXUtils.identifierToString(ma.getPostId(item)); if(id!=null && !vis.contains(id)) continue; }
            out.add(o);
        }
        QuotaEndCard.onResult(surface, r);
        return out;
    }
    private static QuotaCore.Surface detectSurface(Object items, TimelineModelAccess ma){
        for(Object o:(Iterable<?>)items){
            Object item = ma.isModuleItem(o)? ma.getModuleItem(o): o;
            if(item==null) continue;
            String eid = ma.isPost(item)? ma.getPostEntryId(item) : (ma.isModule(item)? ma.getModuleEntryId(item): null);
            if(eid!=null && eid.startsWith("search")) return QuotaCore.Surface.SEARCH;
        }
        return QuotaCore.Surface.HOME;
    }
}
