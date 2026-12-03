package app.morphe.extension.newx.pornfilter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
public final class InMemoryScanCache implements ScanCache {
    private final Map<String,Double> m=new ConcurrentHashMap<>();
    public Double get(String k){return m.get(k);}
    public void put(String k,double v){m.put(k,v);}
    public boolean contains(String k){return m.containsKey(k);}
    public int size(){return m.size();}
}
