package app.morphe.extension.newx.quota;
import app.morphe.extension.crimera.settings.SettingsRegistry;
public final class QuotaSettings {
    public static final String HOME="newx.quota.home";
    public static final String SEARCH="newx.quota.search";
    private QuotaSettings(){}
    public static boolean anyEnabled(){ return SettingsRegistry.isRegistered(HOME)||SettingsRegistry.isRegistered(SEARCH); }
    public static int home(){ return parse(SettingsRegistry.getStringOrDefault(HOME,"0")); }
    public static int search(){ return parse(SettingsRegistry.getStringOrDefault(SEARCH,"0")); }
    private static int parse(String s){ try{ return Math.max(0,Integer.parseInt(s.trim())); }catch(Exception e){ return 0; } }
}
