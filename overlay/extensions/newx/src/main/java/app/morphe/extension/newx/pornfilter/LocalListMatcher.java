package app.morphe.extension.newx.pornfilter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
public final class LocalListMatcher {
    public static final class Entry {
        public final String term; public final boolean explicit; public final String lang; public final String norm;
        public Entry(String term, boolean explicit, String lang) {
            this.term = term; this.explicit = explicit; this.lang = lang; this.norm = TextNormalizer.normalize(term);
        }
    }
    public static final class Result {
        public final boolean hide; public final String reason; public final Set<String> matched;
        public Result(boolean hide, String reason, Set<String> matched) { this.hide = hide; this.reason = reason; this.matched = matched; }
    }
    private static final String[] ALLOWLIST = {
        "breast cancer","breast screening","breast feeding","breast milk","breastfeed","chest pain","breast stroke","breaststroke",
        "cockpit","cocktail","cockatiel","cockerel","cockney","peacock","hancock","cockatoo","gamecock","stopcock","petcock",
        "essex","sussex","middlesex","wessex","sexton",
        "sex education","sex ed","sexual health","sex of the","same sex","sex ratio","sex crime news","sex trafficking news",
        "sexual assault news","sexual abuse news",
        "analyst","analysis","analyze","analytical","therapist","therapy","physical therapy",
        "rapeseed","grape","grapes","scunthorpe","penistone",
        "assess","assessment","assassin","class","classic","classify","bass","grass","mass","pass",
        "glass","brass","crass","morass","compass","embassy","hello","shell","hell","dickens","dickinson",
        "cummings","cumulative","cumulus","document","documentation","circumstance",
        "penalty","penalize","peninsula","openness","happiness","sadness",
        "chicken breast","turkey breast","breast of chicken","shiitake","portobello"
    };
    private final String[] allowNorm;
    private final List<Entry> entries;
    private final Map<Integer, Map<Character, Integer>> trans = new HashMap<>();
    private final int[] fail;
    private final List<List<Integer>> out;
    public LocalListMatcher(List<Entry> entries) {
        this.entries = new ArrayList<>(entries);
        this.allowNorm = new String[ALLOWLIST.length];
        for (int i = 0; i < ALLOWLIST.length; i++) allowNorm[i] = TextNormalizer.normalize(ALLOWLIST[i]);
        trans.put(0, new HashMap<>());
        List<List<Integer>> outputs = new ArrayList<>(); outputs.add(new ArrayList<>());
        int states = 1;
        for (int idx = 0; idx < this.entries.size(); idx++) {
            String w = this.entries.get(idx).norm;
            if (w.isEmpty()) continue;
            int cur = 0;
            for (int i = 0; i < w.length(); i++) {
                char c = w.charAt(i);
                Map<Character,Integer> mm = trans.get(cur);
                Integer nx = mm.get(c);
                if (nx == null) { nx = states++; mm.put(c, nx); trans.put(nx, new HashMap<>()); outputs.add(new ArrayList<>()); }
                cur = nx;
            }
            outputs.get(cur).add(idx);
        }
        this.out = outputs; this.fail = new int[states];
        Deque<Integer> q = new ArrayDeque<>();
        for (int nx : trans.get(0).values()) { fail[nx] = 0; q.add(nx); }
        while (!q.isEmpty()) {
            int r = q.poll();
            for (Map.Entry<Character,Integer> e : trans.get(r).entrySet()) {
                char c = e.getKey(); int s = e.getValue(); q.add(s);
                int state = fail[r];
                while (state != 0 && !trans.get(state).containsKey(c)) state = fail[state];
                Integer f = trans.get(state).get(c);
                fail[s] = (f != null && f != s) ? f : 0;
                outputs.get(s).addAll(outputs.get(fail[s]));
            }
        }
    }
    private int step(int state, char c) {
        while (state != 0 && !trans.get(state).containsKey(c)) state = fail[state];
        Integer nx = trans.get(state).get(c);
        return nx == null ? 0 : nx;
    }
    private String stripAllow(String normText) {
        String t = normText;
        for (String a : allowNorm) { if (!a.isEmpty()) t = t.replace(a, " "); }
        return t;
    }
    public Result match(String text) {
        Set<String> ex = new HashSet<>(); Set<String> su = new HashSet<>();
        if (text == null || text.isEmpty()) return new Result(false, null, ex);
        String norm = stripAllow(TextNormalizer.normalize(text));
        String padded = " " + norm + " ";
        int state = 0;
        for (int i = 0; i < padded.length(); i++) {
            state = step(state, padded.charAt(i));
            for (int idx : out.get(state)) {
                Entry en = entries.get(idx); String w = en.norm;
                int start = i - w.length() + 1;
                boolean lb = start == 0 || padded.charAt(start - 1) == ' ';
                boolean rb = (i + 1) >= padded.length() || padded.charAt(i + 1) == ' ';
                if (lb && rb) { if (en.explicit) ex.add(en.term); else su.add(en.term); }
            }
        }
        String compact = TextNormalizer.compact(stripAllow(text));
        for (Entry en : entries) {
            if (!en.explicit) continue;
            String cw = en.norm.replace(" ", "");
            if (cw.length() >= 5 && compact.contains(cw)) ex.add(en.term);
        }
        if (!ex.isEmpty()) return new Result(true, "LOCAL_EXPLICIT", ex);
        if (su.size() >= 2) return new Result(true, "LOCAL_SUGGESTIVE", su);
        Set<String> all = new HashSet<>(ex); all.addAll(su);
        return new Result(false, null, all);
    }
    public static List<Entry> parseTsv(String tsv) {
        List<Entry> list = new ArrayList<>();
        for (String line : tsv.split("\n")) {
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] p = line.split("\t");
            if (p.length < 2) continue;
            list.add(new Entry(p[0], p[1].trim().equalsIgnoreCase("E"), p.length > 2 ? p[2] : ""));
        }
        return list;
    }
}
