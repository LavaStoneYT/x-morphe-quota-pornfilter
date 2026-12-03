package app.morphe.extension.newx.pornfilter;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;
public final class TextNormalizer {
    private static final Map<Character, Character> LEET = new HashMap<>();
    private static final Map<Character, String> CONFUSE = new HashMap<>();
    private static final Map<String, String> EMOJI = new HashMap<>();
    static {
        String[][] leet = {{"0","o"},{"1","i"},{"3","e"},{"4","a"},{"5","s"},{"7","t"},{"8","b"},{"9","g"},
            {"@","a"},{"$","s"},{"!","i"},{"|","i"},{"+","t"},{"(","c"},{")","o"}};
        for (String[] p : leet) LEET.put(p[0].charAt(0), p[1].charAt(0));
        String[][] cf = {{"\u0430","a"},{"\u0435","e"},{"\u043E","o"},{"\u0440","p"},{"\u0441","c"},{"\u0443","y"},
            {"\u0445","x"},{"\u0456","i"},{"\u0455","s"},{"\u0458","j"},{"\u04BB","h"},{"\u0501","d"},
            {"\u03BF","o"},{"\u03B1","a"},{"\u03B5","e"},{"\u03B9","i"},{"\u03BA","k"},{"\u03BD","v"},{"\u03C1","p"},{"\u03C4","t"},{"\u03C5","u"}};
        for (String[] p : cf) CONFUSE.put(p[0].charAt(0), p[1]);
        EMOJI.put("\uD83C\uDF46","dick"); EMOJI.put("\uD83C\uDF51","ass"); EMOJI.put("\uD83D\uDCA6","cum");
        EMOJI.put("\uD83D\uDD1E","nsfw"); EMOJI.put("\uD83C\uDF3D","porn"); EMOJI.put("\uD83C\uDF4C","dick");
        EMOJI.put("\uD83D\uDC31","pussy"); EMOJI.put("\uD83D\uDC0D","dick"); EMOJI.put("\uD83C\uDF52","boob");
    }
    private TextNormalizer() {}
    public static String normalize(String input) {
        if (input == null || input.isEmpty()) return "";
        String s = input;
        for (Map.Entry<String,String> e : EMOJI.entrySet()) s = s.replace(e.getKey(), " " + e.getValue() + " ");
        s = Normalizer.normalize(s, Normalizer.Form.NFKD);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) continue;
            String cf = CONFUSE.get(c);
            if (cf != null) { sb.append(cf); continue; }
            Character lt = LEET.get(c);
            if (lt != null) c = lt;
            sb.append(Character.toLowerCase(c));
        }
        String collapsed = collapseRuns(sb.toString());
        StringBuilder out = new StringBuilder(collapsed.length());
        for (int i = 0; i < collapsed.length(); i++) {
            char c = collapsed.charAt(i);
            out.append(Character.isLetterOrDigit(c) ? c : ' ');
        }
        return out.toString().replaceAll(" +", " ").trim();
    }
    private static String collapseRuns(String s) {
        StringBuilder b = new StringBuilder(s.length()); char prev = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c) && c == prev) continue;
            b.append(c); prev = c;
        }
        return b.toString();
    }
    public static String compact(String input) { return normalize(input).replace(" ", ""); }

    /** Punctuation removed within words (spaces kept): f*ck / f.u.c.k -> fuck. */
    public static String normalizePunct(String input) {
        if (input == null || input.isEmpty()) return "";
        String s = input;
        for (Map.Entry<String,String> e : EMOJI.entrySet()) s = s.replace(e.getKey(), " " + e.getValue() + " ");
        s = Normalizer.normalize(s, Normalizer.Form.NFKD);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) continue;
            Character cf = CONFUSE.get(c); if (cf != null) { sb.append(cf); continue; }
            Character lt = LEET.get(c); if (lt != null) c = lt;
            c = Character.toLowerCase(c);
            if (Character.isLetterOrDigit(c) || Character.isWhitespace(c)) sb.append(c);
        }
        return collapseRuns(sb.toString()).replaceAll("\\s+", " ").trim();
    }
    /** Join runs of single-letter space-separated tokens: f u c k -> fuck. */
    public static String normalizeJoin(String input) {
        String n = normalize(input);
        if (n.isEmpty()) return "";
        String[] tok = n.split(" ");
        StringBuilder out = new StringBuilder(); StringBuilder run = new StringBuilder();
        for (String t : tok) {
            if (t.length() == 1) { run.append(t); }
            else { if (run.length() >= 2) out.append(run).append(' '); else if (run.length()==1) out.append(run).append(' '); run.setLength(0); out.append(t).append(' '); }
        }
        if (run.length() >= 2) out.append(run).append(' '); else if (run.length()==1) out.append(run).append(' ');
        return out.toString().replaceAll(" +", " ").trim();
    }

}
