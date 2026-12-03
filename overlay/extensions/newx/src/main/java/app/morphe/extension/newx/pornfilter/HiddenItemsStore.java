package app.morphe.extension.newx.pornfilter;
import app.morphe.extension.shared.settings.StringSetting;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
/** 'View anyway' reveal set + hidden-id record, persisted. */
public final class HiddenItemsStore {
    private static final StringSetting REVEALED=new StringSetting("newx.pornfilter.revealed","");
    private static final StringSetting HIDDEN=new StringSetting("newx.pornfilter.hidden","");
    private static final HiddenItemsStore I=new HiddenItemsStore();
    public static HiddenItemsStore shared(){return I;}
    private Set<String> parse(String s){
        Set<String> set=new LinkedHashSet<>();
        if(s!=null) for(String x: s.split(",")) if(!x.isEmpty()) set.add(x);
        return set;
    }
    public boolean isRevealed(String id){return parse(REVEALED.get()).contains(id);}
    public void reveal(String id){Set<String> s=parse(REVEALED.get());s.add(id);REVEALED.save(String.join(",",s));}
    public void recordHidden(String id){Set<String> s=parse(HIDDEN.get());s.add(id);HIDDEN.save(String.join(",",s));}
    public Set<String> hidden(){return Collections.unmodifiableSet(parse(HIDDEN.get()));}
}
