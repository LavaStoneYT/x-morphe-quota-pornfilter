package app.morphe.extension.newx.pornfilter;
import app.morphe.extension.shared.settings.StringSetting;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/** Persistent raw P(yes) cache (JSON in a StringSetting). Threshold changes need no rescans. */
public final class PersistentScanCache implements ScanCache {
    private static final StringSetting STORE=new StringSetting("newx.pornfilter.cache","{}");
    private final Map<String,Double> m=new ConcurrentHashMap<>();
    private volatile boolean loaded=false;
    private void load(){
        if(loaded) return;
        synchronized(this){ if(loaded) return;
            String s=STORE.get();
            if(s!=null && s.length()>2){
                for(String part: s.substring(1,s.length()-1).split(",")){
                    int i=part.lastIndexOf(':'); if(i<0) continue;
                    String k=part.substring(0,i); String v=part.substring(i+1);
                    k=k.replace("\"","").trim();
                    if(k.startsWith("\"")) k=k.substring(1);
                    try{ m.put(strip(k), Double.parseDouble(v.trim())); }catch(Exception ignored){}
                }
            }
            loaded=true;
        }
    }
    private static String strip(String k){ k=k.trim(); if(k.startsWith("\""))k=k.substring(1); if(k.endsWith("\""))k=k.substring(0,k.length()-1); return k; }
    public Double get(String k){load();return m.get(k);}
    public void put(String k,double v){load();m.put(k,v);persist();}
    public boolean contains(String k){load();return m.containsKey(k);}
    private void persist(){
        StringBuilder b=new StringBuilder("{"); boolean first=true;
        for(Map.Entry<String,Double> e: m.entrySet()){
            if(!first)b.append(","); first=false;
            b.append("\"").append(e.getKey().replace("\"","")).append("\":").append(e.getValue());
        }
        b.append("}"); STORE.save(b.toString());
    }
}
