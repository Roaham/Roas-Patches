package dev.roa.patches.github.trending

import app.morphe.patcher.patch.patch
import dev.roa.patches.github.misc.extension.sharedExtensionPatch
import dev.roa.patches.github.misc.settings.addSetting
import dev.roa.patches.github.misc.settings.settingsPatch
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

@Suppress("unused")
val trendingFeedPatch = patch(
    name = "Trending & Discovery Feed",
    description = "Adds a daily/weekly/monthly trending repositories feed (GitHub Trending, OSS Insight, GitHub Search, Hacker News) with Catppuccin Mocha UI.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        addSetting("roa_trending_enabled")
    }
}
