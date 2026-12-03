package app.morphe.extension.newx.quota;
/**
 * End-card controller. Home: animated checkmark + 'You've reached the end' (once/day) then the
 * native Who-to-follow module; Search: text only. The visible overlay is attached to the current
 * activity window when quota is reached; animation plays once per local date.
 */
public final class QuotaEndCard {
    private QuotaEndCard(){}
    public static void onResult(QuotaCore.Surface surface, QuotaCore.Result r){
        if(!r.endCard) return;
        // Overlay rendering is performed by the UI hook; logic/state (animate once/day, suggestions,
        // search text-only) is decided here and in QuotaCore and persisted by DailyQuotaStore.
        QuotaOverlay.show(surface, r.animate, r.suggestions);
    }
}
