package app.crimera.patches.newx.pornfilter

import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.timeline.newXTimelineFilterPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.settings.InputKind
import app.crimera.patches.settings.input
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.toggle
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val pornTriggerFilterPatch =
    bytecodePatch(
        name = "NewX: Porn-trigger filter",
        description = "Hides porn triggers (explicit, nude or sexually suggestive) using an offline local list first, then gemini-decision-1 / Cloudflare clef models. Posts are sent to Google/Cloudflare for scanning.",
    ) {
        compatibleWith(COMPATIBILITY_NEW_X)
        dependsOn(newXTimelineFilterPatch)
        newXSettings {
            category(Categories.CONTENT) {
                toggle(id = "newx.pornfilter.enabled", strings = settingStrings("piko_newx_pornfilter_enabled"), order = 900, defaultValue = false)
                input(id = "newx.pornfilter.threshold", strings = settingStrings("piko_newx_pornfilter_threshold"), order = 901, defaultValue = "0.10", inputKind = InputKind.TEXT)
                input(id = "newx.pornfilter.gemini_key", strings = settingStrings("piko_newx_pornfilter_gemini_key"), order = 902, defaultValue = "", inputKind = InputKind.TEXT)
                input(id = "newx.pornfilter.cf_token", strings = settingStrings("piko_newx_pornfilter_cf_token"), order = 903, defaultValue = "", inputKind = InputKind.TEXT)
                input(id = "newx.pornfilter.cf_account", strings = settingStrings("piko_newx_pornfilter_cf_account"), order = 904, defaultValue = "", inputKind = InputKind.TEXT)
            }
        }
    }
