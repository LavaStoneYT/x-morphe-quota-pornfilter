package app.morphe.extension.newx.quota;
import app.morphe.extension.shared.settings.StringSetting;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
/** Persists per-surface count + local date + animation date; resets by date compare on read. */
public final class DailyQuotaStore {
    private static final StringSetting HOME=new StringSetting("newx.quota.home.state","");
    private static final StringSetting SEARCH=new StringSetting("newx.quota.search.state","");
    private static final DailyQuotaStore I=new DailyQuotaStore();
    public static DailyQuotaStore shared(){return I;}
    public static String today(){ return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()); }
    public QuotaState load(QuotaCore.Surface s){
        String raw=(s==QuotaCore.Surface.HOME?HOME:SEARCH).get();
        QuotaState st=new QuotaState(null,0,null);
        if(raw!=null && !raw.isEmpty()){
            String[] p=raw.split("\\|");
            if(p.length>=3){ st.date=p[0]; st.animDate=p[2].isEmpty()?null:p[2];
                try{ st.count=Integer.parseInt(p[1]); }catch(Exception ignored){}
                if(p.length>=4) for(String id: p[3].split(",")) if(!id.isEmpty()) st.seen.add(id);
            }
        }
        return st;
    }
    public void save(QuotaCore.Surface s, QuotaState st){
        String raw=st.date+"|"+st.count+"|"+(st.animDate==null?"":st.animDate)+"|"+String.join(",",st.seen);
        (s==QuotaCore.Surface.HOME?HOME:SEARCH).save(raw);
    }
}
