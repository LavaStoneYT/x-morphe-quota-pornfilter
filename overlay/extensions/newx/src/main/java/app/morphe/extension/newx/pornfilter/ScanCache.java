package app.morphe.extension.newx.pornfilter;
public interface ScanCache {
    Double get(String key);
    void put(String key, double pYes);
    boolean contains(String key);
}
