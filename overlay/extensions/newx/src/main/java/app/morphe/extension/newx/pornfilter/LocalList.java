package app.morphe.extension.newx.pornfilter;
public final class LocalList {
    private static volatile LocalListMatcher INSTANCE;
    private LocalList() {}
    public static LocalListMatcher matcher() {
        LocalListMatcher m = INSTANCE;
        if (m == null) { synchronized (LocalList.class) { m = INSTANCE;
            if (m == null) { m = new LocalListMatcher(LocalListMatcher.parseTsv(LocalListData.tsv())); INSTANCE = m; } } }
        return m;
    }
}
