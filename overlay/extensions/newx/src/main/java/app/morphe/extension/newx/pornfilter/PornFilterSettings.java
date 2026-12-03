package app.morphe.extension.newx.pornfilter;
import app.morphe.extension.crimera.settings.SettingsRegistry;
public final class PornFilterSettings {
    public static final String ENABLED="newx.pornfilter.enabled";
    public static final String THRESHOLD="newx.pornfilter.threshold";
    public static final String GEMINI_KEY="newx.pornfilter.gemini_key";
    public static final String CF_TOKEN="newx.pornfilter.cf_token";
    public static final String CF_ACCOUNT="newx.pornfilter.cf_account";
    private PornFilterSettings(){}
    public static boolean enabled(){ return SettingsRegistry.isRegistered(ENABLED) && SettingsRegistry.getBooleanOrDefault(ENABLED,false); }
    public static double threshold(){
        try{ return Double.parseDouble(SettingsRegistry.getStringOrDefault(THRESHOLD,"0.10")); }catch(Exception e){ return 0.10; }
    }
    public static String geminiKey(){ return SettingsRegistry.getStringOrDefault(GEMINI_KEY,""); }
    public static String cfToken(){ return SettingsRegistry.getStringOrDefault(CF_TOKEN,""); }
    public static String cfAccount(){ return SettingsRegistry.getStringOrDefault(CF_ACCOUNT,""); }
}
