package app.morphe.extension.newx.pornfilter;
import java.util.ArrayList;
import java.util.List;
public final class PostContent {
    public enum MediaType { IMAGE, GIF, VIDEO }
    public static final class Media {
        public final String id; public final MediaType type; public final String url;
        public final double durationSec; public final byte[] bytes; public final String mime;
        public Media(String id, MediaType type, String url, double durationSec, byte[] bytes, String mime) {
            this.id=id; this.type=type; this.url=url; this.durationSec=durationSec; this.bytes=bytes; this.mime=mime;
        }
    }
    public final String id; public final String text; public final String quotedText; public final String parentText;
    public final String quotedId; public final String parentId;
    public final List<Media> media = new ArrayList<>();
    public PostContent(String id, String text, String quotedText, String parentText, String quotedId, String parentId) {
        this.id=id; this.text=text; this.quotedText=quotedText; this.parentText=parentText; this.quotedId=quotedId; this.parentId=parentId;
    }
    public String fullContext() {
        StringBuilder b=new StringBuilder();
        if (text!=null) b.append("Post: ").append(text).append('\n');
        if (quotedText!=null) b.append("Quoted post: ").append(quotedText).append('\n');
        if (parentText!=null) b.append("Parent post: ").append(parentText).append('\n');
        return b.toString();
    }
}
