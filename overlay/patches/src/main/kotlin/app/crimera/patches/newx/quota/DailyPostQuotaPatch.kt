package app.crimera.patches.newx.quota

import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.timeline.newXTimelineFilterPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.settings.InputKind
import app.crimera.patches.settings.input
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val dailyPostQuotaPatch =
    bytecodePatch(
        name = "NewX: Daily post quota",
        description = "User-set daily limits for Home (For You + Following share one counter) and Search. Counts each unique post once when displayed; resets at local midnight; shows an end card at the quota.",
    ) {
        compatibleWith(COMPATIBILITY_NEW_X)
        dependsOn(newXTimelineFilterPatch)
        newXSettings {
            category(Categories.TIMELINE) {
                input(id = "newx.quota.home", strings = settingStrings("piko_newx_quota_home"), order = 900, defaultValue = "0", inputKind = InputKind.TEXT)
                input(id = "newx.quota.search", strings = settingStrings("piko_newx_quota_search"), order = 901, defaultValue = "0", inputKind = InputKind.TEXT)
            }
        }
    }
