package app.morphe.extension.newx.pornfilter;
public interface ModelClient {
    double pYesText(String context, String question);
    double pYesImage(byte[] image, String mime, String context, String question);
    double pYesVideo(byte[] clip, String mime, String context, String question);
    String name();
}
