package app.morphe.extension.newx.pornfilter;
import java.util.ArrayList;
import java.util.List;
public final class VideoRouter {
    public static final String Q_PORN = "porn";
    public static final String Q_START = "start";
    public static final int SECTION_SECONDS = 60;
    public static final int MAX_SECONDS = 120;
    public static final class Section {
        public final int index; public final double startSec; public final double endSec; public final String question;
        public Section(int index, double startSec, double endSec, String question) {
            this.index = index; this.startSec = startSec; this.endSec = endSec; this.question = question;
        }
        public String cacheKey(String mediaId) { return mediaId + "|s" + index + "|" + question; }
        @Override public boolean equals(Object o) {
            if (!(o instanceof Section)) return false; Section s = (Section) o;
            return index == s.index && Double.compare(startSec, s.startSec) == 0
                && Double.compare(endSec, s.endSec) == 0 && question.equals(s.question);
        }
        @Override public int hashCode() {
            int r = index; r = 31 * r + Double.hashCode(startSec); r = 31 * r + Double.hashCode(endSec);
            return 31 * r + question.hashCode();
        }
        @Override public String toString() { return "Section{" + index + "," + startSec + "-" + endSec + "," + question + "}"; }
    }
    private VideoRouter() {}
    public static int roundSeconds(double durationSec) { return (int) Math.round(durationSec); }
    public static List<Section> route(double durationSec) {
        int d = roundSeconds(durationSec); List<Section> out = new ArrayList<>();
        if (d <= SECTION_SECONDS) { out.add(new Section(0, 0, Math.max(durationSec, 0), Q_PORN)); return out; }
        if (d <= MAX_SECONDS) {
            out.add(new Section(0, 0, SECTION_SECONDS, Q_PORN));
            out.add(new Section(1, SECTION_SECONDS, durationSec, Q_PORN));
            if (d == MAX_SECONDS) {
                out.add(new Section(0, 0, SECTION_SECONDS, Q_START));
                out.add(new Section(1, SECTION_SECONDS, durationSec, Q_START));
            }
            return out;
        }
        out.add(new Section(0, 0, durationSec, Q_PORN)); return out;
    }
    public static int requiredAnswers(double durationSec) { return route(durationSec).size(); }
}
