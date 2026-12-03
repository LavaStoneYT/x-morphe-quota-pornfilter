package app.morphe.extension.newx.pornfilter;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
/**
 * Decision-model client. Text/images: gemini-decision-1 (Google AI Studio) with fallback to
 * @cf/cloudflare/clef on error/timeout/429/5xx. GIFs/videos: @cf/cloudflare/clef-omni.
 * Uses native P(yes) ('noul'). Returns -1 on failure so the caller fails closed.
 */
public final class HttpModelClient implements ModelClient {
    private static final int TIMEOUT_MS = 8000;
    private final String geminiKey, cfToken, cfAccount;
    public HttpModelClient(String geminiKey, String cfToken, String cfAccount){
        this.geminiKey=geminiKey; this.cfToken=cfToken; this.cfAccount=cfAccount;
    }
    public String name(){return "http";}

    private static String post(String url, String[] headers, String body) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setRequestMethod("POST"); c.setConnectTimeout(TIMEOUT_MS); c.setReadTimeout(TIMEOUT_MS);
        c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json");
        for(int i=0;i+1<headers.length;i+=2) c.setRequestProperty(headers[i],headers[i+1]);
        try(OutputStream os=c.getOutputStream()){ os.write(body.getBytes(StandardCharsets.UTF_8)); }
        int code=c.getResponseCode();
        if(code==429 || code>=500) throw new RuntimeException("retryable "+code);
        if(code>=400) throw new RuntimeException("http "+code);
        StringBuilder sb=new StringBuilder();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8))){
            String line; while((line=r.readLine())!=null) sb.append(line);
        }
        return sb.toString();
    }
    private static double noul(String resp, boolean cloudflare) throws Exception {
        JSONObject o=new JSONObject(resp);
        JSONObject answers = cloudflare ? o.getJSONObject("result").getJSONObject("answers") : o.getJSONObject("answers");
        JSONObject a=answers.getJSONObject("porn");
        return a.getDouble("noul");
    }
    private double gemini(String inputJson) throws Exception {
        String body="{\"model\":\"gemini-decision-1\",\"input\":"+inputJson+",\"questions\":{\"porn\":{\"type\":\"noul\",\"instructions\":\""+PornFilterCore.Q_PORN.replace("\"","'")+"\"}}}";
        String resp=post("https://generativelanguage.googleapis.com/v1beta/decisions", new String[]{"x-goog-api-key",geminiKey}, body);
        return noul(resp,false);
    }
    private double clef(String model, String state, String mediaKey, String b64) throws Exception {
        JSONObject q=new JSONObject().put("porn", new JSONObject().put("type","noul").put("instructions",PornFilterCore.Q_PORN));
        JSONObject body=new JSONObject().put("model",model).put("state",state).put("questions",q);
        if(mediaKey!=null && b64!=null) body.put(mediaKey, new JSONArray().put(b64));
        String url="https://api.cloudflare.com/client/v4/accounts/"+cfAccount+"/ai/run/@cf/cloudflare/"+model;
        String resp=post(url, new String[]{"Authorization","Bearer "+cfToken}, body.toString());
        return noul(resp,true);
    }
    public double pYesText(String context, String question){
        if(geminiKey!=null && !geminiKey.isEmpty()){
            try{ JSONArray in=new JSONArray().put(new JSONObject().put("type","text").put("text",context));
                 return gemini(in.toString()); }catch(Exception ignored){}
        }
        if(cfToken!=null && !cfToken.isEmpty()){
            try{ return clef("clef",context,null,null); }catch(Exception ignored){}
        }
        return -1;
    }
    public double pYesImage(byte[] image, String mime, String context, String question){
        String b64=Base64.encodeToString(image,Base64.NO_WRAP);
        if(geminiKey!=null && !geminiKey.isEmpty()){
            try{ JSONArray in=new JSONArray().put(new JSONObject().put("type","text").put("text",context))
                    .put(new JSONObject().put("type","image").put("data",b64).put("mime_type",mime));
                 return gemini(in.toString()); }catch(Exception ignored){}
        }
        if(cfToken!=null && !cfToken.isEmpty()){
            try{ return clef("clef",context,"images",b64); }catch(Exception ignored){}
        }
        return -1;
    }
    public double pYesVideo(byte[] clip, String mime, String context, String question){
        if(cfToken==null || cfToken.isEmpty()) return -1;
        String b64=Base64.encodeToString(clip,Base64.NO_WRAP);
        try{
            JSONObject q=new JSONObject().put("porn", new JSONObject().put("type","noul").put("instructions",question));
            JSONObject body=new JSONObject().put("model","clef-omni").put("state",context).put("questions",q)
                .put("videos", new JSONArray().put(b64));
            String url="https://api.cloudflare.com/client/v4/accounts/"+cfAccount+"/ai/run/@cf/cloudflare/clef-omni";
            String resp=post(url, new String[]{"Authorization","Bearer "+cfToken}, body.toString());
            return noul(resp,true);
        }catch(Exception e){ return -1; }
    }
}
