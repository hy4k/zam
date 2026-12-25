package com.example.data.model

import androidx.compose.runtime.Immutable

/**
 * Where tapping "Start" on Today's Family Spark takes the user.
 */
enum class SparkLaunchAction {
    HOLY_MOLY_VIDEO,
    HOLY_MOLY_VOICE,
    FAMILY_PLAY,
    FAMILY_VIDEO_CALL
}

/**
 * One bite-sized daily real-world or family co-play spark hosted by Holy Moly.
 * Designed to pull children off passive TV/YouTube and make parents feel playful and young again.
 */
@Immutable
data class DailyFamilySpark(
    val dayNumber: Int,
    val title: String,
    val prompt: String,
    val badgeEmoji: String,
    val action: SparkLaunchAction
)

object DailySparkCatalog {
    val sparks: List<DailyFamilySpark> = listOf(
        DailyFamilySpark(
            dayNumber = 1,
            title = "Color Hunt",
            prompt = "Find something yellow & show Holy Moly!",
            badgeEmoji = "🌟",
            action = SparkLaunchAction.HOLY_MOLY_VIDEO
        ),
        DailyFamilySpark(
            dayNumber = 2,
            title = "Monster Sketch",
            prompt = "Draw a silly creature & show Holy Moly!",
            badgeEmoji = "🎨",
            action = SparkLaunchAction.HOLY_MOLY_VIDEO
        ),
        DailyFamilySpark(
            dayNumber = 3,
            title = "Lion Face Call",
            prompt = "Video call family for a 10-sec lion roar!",
            badgeEmoji = "🦁",
            action = SparkLaunchAction.FAMILY_VIDEO_CALL
        ),
        DailyFamilySpark(
            dayNumber = 4,
            title = "Family Match",
            prompt = "Play a quick Family Play round together!",
            badgeEmoji = "🎲",
            action = SparkLaunchAction.FAMILY_PLAY
        ),
        DailyFamilySpark(
            dayNumber = 5,
            title = "Treasure Spy",
            prompt = "Show Holy Moly something round in your room!",
            badgeEmoji = "🔍",
            action = SparkLaunchAction.HOLY_MOLY_VIDEO
        ),
        DailyFamilySpark(
            dayNumber = 6,
            title = "Story Relay",
            prompt = "Make up a 1-minute space story with Moly!",
            badgeEmoji = "🚀",
            action = SparkLaunchAction.HOLY_MOLY_VOICE
        ),
        DailyFamilySpark(
            dayNumber = 7,
            title = "Freeze Dance",
            prompt = "Ask Holy Moly to host 60-sec Freeze Dance!",
            badgeEmoji = "💃",
            action = SparkLaunchAction.HOLY_MOLY_VOICE
        ),
        DailyFamilySpark(
            dayNumber = 8,
            title = "Word Explorer",
            prompt = "Show a fruit or snack & learn a fun rhyme!",
            badgeEmoji = "🥭",
            action = SparkLaunchAction.HOLY_MOLY_VIDEO
        ),
        DailyFamilySpark(
            dayNumber = 9,
            title = "Rematch Time",
            prompt = "Challenge Mom or Dad in Family Play!",
            badgeEmoji = "🏆",
            action = SparkLaunchAction.FAMILY_PLAY
        ),
        DailyFamilySpark(
            dayNumber = 10,
            title = "Secret Riddle",
            prompt = "Ask Holy Moly for today's mystery riddle!",
            badgeEmoji = "✨",
            action = SparkLaunchAction.HOLY_MOLY_VOICE
        ),
        DailyFamilySpark(
            dayNumber = 11,
            title = "Smile Snap",
            prompt = "Call family & share today's happiest thing!",
            badgeEmoji = "💛",
            action = SparkLaunchAction.FAMILY_VIDEO_CALL
        ),
        DailyFamilySpark(
            dayNumber = 12,
            title = "Nature Scout",
            prompt = "Show a leaf, flower, or cloud to Moly!",
            badgeEmoji = "🌿",
            action = SparkLaunchAction.HOLY_MOLY_VIDEO
        ),
        DailyFamilySpark(
            dayNumber = 13,
            title = "Toy Parade",
            prompt = "Introduce your favorite toy to Holy Moly!",
            badgeEmoji = "🧸",
            action = SparkLaunchAction.HOLY_MOLY_VIDEO
        ),
        DailyFamilySpark(
            dayNumber = 14,
            title = "Team Victory",
            prompt = "Win a Family Play game with Holy Moly!",
            badgeEmoji = "👑",
            action = SparkLaunchAction.FAMILY_PLAY
        )
    )

    fun sparkForEpochDay(epochDay: Long): DailyFamilySpark {
        val index = Math.floorMod(epochDay, sparks.size.toLong()).toInt()
        return sparks[index]
    }

    fun todaySpark(nowMs: Long = System.currentTimeMillis()): DailyFamilySpark {
        val epochDay = nowMs / 86_400_000L
        return sparkForEpochDay(epochDay)
    }
}
