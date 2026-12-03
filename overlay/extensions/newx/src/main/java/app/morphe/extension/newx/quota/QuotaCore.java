package app.morphe.extension.newx.quota;
import java.util.ArrayList;
import java.util.List;
public final class QuotaCore {
    public enum Surface { HOME, SEARCH }
    public static final class Result {
        public final List<String> visibleIds; public final boolean endCard; public final boolean animate; public final boolean suggestions;
        public Result(List<String> visibleIds,boolean endCard,boolean animate,boolean suggestions){
            this.visibleIds=visibleIds;this.endCard=endCard;this.animate=animate;this.suggestions=suggestions;
        }
    }
    private QuotaCore(){}
    public static Result apply(List<String> displayedIds, QuotaState state, int quota, String today, Surface surface){
        if (state.date==null || !state.date.equals(today)){ state.date=today; state.count=0; state.seen.clear(); }
        if (quota<=0){ return new Result(new ArrayList<>(displayedIds), false, false, false); }
        List<String> visible=new ArrayList<>();
        for (String id: displayedIds){
            if (state.seen.contains(id)){ if (state.count<=quota) visible.add(id); continue; }
            if (state.count>=quota){ break; }
            state.seen.add(id); state.count++; visible.add(id);
        }
        boolean atQuota = state.count>=quota;
        boolean endCard = atQuota;
        boolean animate=false, suggestions=false;
        if (endCard && surface==Surface.HOME){
            suggestions=true;
            if (state.animDate==null || !state.animDate.equals(today)){ animate=true; state.animDate=today; }
        }
        return new Result(visible, endCard, animate, suggestions);
    }
}
