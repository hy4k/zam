package com.example.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * Tile types along the 24-stone Treasure Trail storybook island.
 */
@Serializable
enum class TreasureTileType(val label: String, val badge: String) {
    START("Harbor", "⛵"),
    NORMAL("Pearl Stone", "•"),
    BOOST("Wind Gale +2", "🌬️"),
    SLIDE("Splash Back -2", "🌊"),
    CHEST("Treasure Chest", "🎁"),
    JUDGE_CHALLENGE("Judge Moly", "⚖️"),
    CASTLE("Star Castle", "👑")
}

@Immutable
data class TreasureTileDef(
    val index: Int,
    val type: TreasureTileType,
    val zoneName: String
)

/**
 * A real brain, word, math, or playful family challenge hosted & judged by Holy Moly.
 * Scales fairly between kids and parents so everyone can play on the same multi-day board.
 */
@Serializable
@Immutable
data class TreasureChallenge(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val isRealWorldDare: Boolean = false,
    val forKid: Boolean = true,
    val rewardSteps: Int = 2,
    val rewardStars: Int = 4,
    val judgeHint: String = ""
)

/**
 * Persistent multi-day Treasure Trail board state synced across every family phone
 * via Supabase `family_live_states` (`treasure_trail`) + Realtime broadcast.
 */
@Serializable
@Immutable
data class TreasureTrailState(
    val chapterNumber: Int = 1,
    val startedEpochDay: Long = 0L,
    val lastPlayedEpochDay: Long = 0L,
    val includeHolyMolyPlayer: Boolean = true,
    /** Token positions by player key ("MITHUN", "MAFITHA", "ZAYN", "KID_2", "KID_3", or "HOLY_MOLY"). */
    val positions: Map<String, Int> = emptyMap(),
    /** Golden treasure keys collected by each player in the current chapter. */
    val goldenKeys: Map<String, Int> = emptyMap(),
    /** Cumulative season crowns won across chapters/days. */
    val seasonCrowns: Map<String, Int> = emptyMap(),
    /** Suggested next turn player key (drop-in turns by any available family member are always allowed). */
    val suggestedTurnKey: String = FamilyMemberId.ZAYN.name,
    val lastRollerKey: String? = null,
    val lastDiceRoll: Int = 0,
    val turnCount: Int = 0,
    val activeChallenge: TreasureChallenge? = null,
    val activeChallengePlayerKey: String? = null,
    val winnerKey: String? = null,
    val judgeBanner: String = "Roll the die to begin Chapter 1!",
    val lastUpdatedMs: Long = 0L
) {
    fun currentDayCount(nowMs: Long = System.currentTimeMillis()): Int {
        val today = nowMs / 86_400_000L
        if (startedEpochDay <= 0L) return 1
        return ((today - startedEpochDay).coerceAtLeast(0L) + 1L).toInt()
    }

    fun activePlayerKeys(familyUnit: FamilyUnit): List<String> {
        val humans = familyUnit.activeSlots.map { it.name }
        return if (includeHolyMolyPlayer) humans + HOLY_MOLY_TOKEN_KEY else humans
    }

    fun positionOf(playerKey: String): Int = positions[playerKey] ?: 0
    fun keysOf(playerKey: String): Int = goldenKeys[playerKey] ?: 0
    fun crownsOf(playerKey: String): Int = seasonCrowns[playerKey] ?: 0

    companion object {
        const val HOLY_MOLY_TOKEN_KEY = "HOLY_MOLY"
        const val LAST_TILE_INDEX = 23
    }
}

/**
 * Pure deterministic board layout, age-adaptive Judge Moly challenge deck,
 * and state transition engine for Treasure Trail.
 */
object TreasureTrailEngine {

    val boardTiles: List<TreasureTileDef> = listOf(
        TreasureTileDef(0, TreasureTileType.START, "Sunlit Harbor"),
        TreasureTileDef(1, TreasureTileType.NORMAL, "Sunlit Harbor"),
        TreasureTileDef(2, TreasureTileType.CHEST, "Sunlit Harbor"),
        TreasureTileDef(3, TreasureTileType.JUDGE_CHALLENGE, "Sunlit Harbor"),
        TreasureTileDef(4, TreasureTileType.BOOST, "Sunlit Harbor"),
        TreasureTileDef(5, TreasureTileType.NORMAL, "Sunlit Harbor"),
        TreasureTileDef(6, TreasureTileType.JUDGE_CHALLENGE, "Emerald Meadow"),
        TreasureTileDef(7, TreasureTileType.NORMAL, "Emerald Meadow"),
        TreasureTileDef(8, TreasureTileType.SLIDE, "Emerald Meadow"),
        TreasureTileDef(9, TreasureTileType.CHEST, "Emerald Meadow"),
        TreasureTileDef(10, TreasureTileType.JUDGE_CHALLENGE, "Emerald Meadow"),
        TreasureTileDef(11, TreasureTileType.BOOST, "Emerald Meadow"),
        TreasureTileDef(12, TreasureTileType.NORMAL, "Crystal Lagoon"),
        TreasureTileDef(13, TreasureTileType.JUDGE_CHALLENGE, "Crystal Lagoon"),
        TreasureTileDef(14, TreasureTileType.CHEST, "Crystal Lagoon"),
        TreasureTileDef(15, TreasureTileType.SLIDE, "Crystal Lagoon"),
        TreasureTileDef(16, TreasureTileType.NORMAL, "Crystal Lagoon"),
        TreasureTileDef(17, TreasureTileType.JUDGE_CHALLENGE, "Crystal Lagoon"),
        TreasureTileDef(18, TreasureTileType.BOOST, "Golden Ridge"),
        TreasureTileDef(19, TreasureTileType.CHEST, "Golden Ridge"),
        TreasureTileDef(20, TreasureTileType.JUDGE_CHALLENGE, "Golden Ridge"),
        TreasureTileDef(21, TreasureTileType.SLIDE, "Golden Ridge"),
        TreasureTileDef(22, TreasureTileType.NORMAL, "Golden Ridge"),
        TreasureTileDef(23, TreasureTileType.CASTLE, "Star Castle")
    )

    private val kidChallenges: List<TreasureChallenge> = listOf(
        TreasureChallenge(
            id = "kid_1",
            prompt = "Which planet is famous for its big shiny rings?",
            options = listOf("Saturn", "Mars", "Moon"),
            correctIndex = 0,
            forKid = true,
            judgeHint = "Saturn wears sparkling ice rings!"
        ),
        TreasureChallenge(
            id = "kid_2",
            prompt = "What do caterpillars turn into after a cozy nap?",
            options = listOf("Frog", "Butterfly", "Turtle"),
            correctIndex = 1,
            forKid = true,
            judgeHint = "A colorful fluttering butterfly!"
        ),
        TreasureChallenge(
            id = "kid_3",
            prompt = "If you have 4 stars and Holy Moly gives 3 more, how many?",
            options = listOf("6", "7", "8"),
            correctIndex = 1,
            forKid = true,
            judgeHint = "4 + 3 = 7 bright stars!"
        ),
        TreasureChallenge(
            id = "kid_4",
            prompt = "Real-World Dare: Find something BLUE nearby & say its name!",
            options = listOf("Done! Showed it!", "Skip for now"),
            correctIndex = 0,
            isRealWorldDare = true,
            forKid = true,
            judgeHint = "Awesome explorer eyes!"
        ),
        TreasureChallenge(
            id = "kid_5",
            prompt = "Which word rhymes with 'STAR'?",
            options = listOf("Car", "Boat", "Tree"),
            correctIndex = 0,
            forKid = true,
            judgeHint = "Star and Car rhyme!"
        ),
        TreasureChallenge(
            id = "kid_6",
            prompt = "Which animal has the longest neck to munch tall leaves?",
            options = listOf("Penguin", "Giraffe", "Dolphin"),
            correctIndex = 1,
            forKid = true,
            judgeHint = "A tall, friendly giraffe!"
        ),
        TreasureChallenge(
            id = "kid_7",
            prompt = "Real-World Dare: Do 5 happy frog hops around the room!",
            options = listOf("Hopped 5 times!", "Skip for now"),
            correctIndex = 0,
            isRealWorldDare = true,
            forKid = true,
            judgeHint = "Super bouncy energy!"
        ),
        TreasureChallenge(
            id = "kid_8",
            prompt = "What colors mix together to make GREEN?",
            options = listOf("Blue + Yellow", "Red + White", "Pink + Black"),
            correctIndex = 0,
            forKid = true,
            judgeHint = "Blue and Yellow make lush meadow green!"
        )
    )

    private val parentChallenges: List<TreasureChallenge> = listOf(
        TreasureChallenge(
            id = "par_1",
            prompt = "Playful Dare: Give your kid a goofy 3-second lion roar!",
            options = listOf("Roared loud!", "Pass"),
            correctIndex = 0,
            isRealWorldDare = true,
            forKid = false,
            judgeHint = "Judge Moly awards 10/10 parent silliness!"
        ),
        TreasureChallenge(
            id = "par_2",
            prompt = "Quick Riddle: What has keys that open no locks?",
            options = listOf("A Piano", "A Castle", "A Compass"),
            correctIndex = 0,
            forKid = false,
            judgeHint = "A piano has keys and plays music!"
        ),
        TreasureChallenge(
            id = "par_3",
            prompt = "Family Spark: Name 1 funny thing your kid did this week!",
            options = listOf("Shared it!", "Pass"),
            correctIndex = 0,
            isRealWorldDare = true,
            forKid = false,
            judgeHint = "Memories like that belong in the Jar!"
        ),
        TreasureChallenge(
            id = "par_4",
            prompt = "Brain Teaser: Which ocean is the deepest on Earth?",
            options = listOf("Atlantic", "Pacific", "Indian"),
            correctIndex = 1,
            forKid = false,
            judgeHint = "The mighty Pacific Ocean!"
        ),
        TreasureChallenge(
            id = "par_5",
            prompt = "Quick Riddle: The more of me you take, the more you leave behind.",
            options = listOf("Footsteps", "Clouds", "Stars"),
            correctIndex = 0,
            forKid = false,
            judgeHint = "Footsteps along the Treasure Trail!"
        ),
        TreasureChallenge(
            id = "par_6",
            prompt = "Playful Dare: Balance on one foot for 5 seconds right now!",
            options = listOf("Nailed it!", "Pass"),
            correctIndex = 0,
            isRealWorldDare = true,
            forKid = false,
            judgeHint = "Still young and agile!"
        )
    )

    fun createInitialState(
        familyUnit: FamilyUnit,
        chapterNumber: Int = 1,
        existingCrowns: Map<String, Int> = emptyMap(),
        includeHolyMoly: Boolean = true,
        nowMs: Long = System.currentTimeMillis()
    ): TreasureTrailState {
        val today = nowMs / 86_400_000L
        val keys = familyUnit.activeSlots.map { it.name } +
            if (includeHolyMoly) listOf(TreasureTrailState.HOLY_MOLY_TOKEN_KEY) else emptyList()
        val firstPlayer = familyUnit.members.firstOrNull { it.role == FamilyRole.KID }?.slot?.name
            ?: familyUnit.activeSlots.firstOrNull()?.name
            ?: FamilyMemberId.ZAYN.name
        return TreasureTrailState(
            chapterNumber = chapterNumber,
            startedEpochDay = today,
            lastPlayedEpochDay = today,
            includeHolyMolyPlayer = includeHolyMoly,
            positions = keys.associateWith { 0 },
            goldenKeys = keys.associateWith { 0 },
            seasonCrowns = existingCrowns,
            suggestedTurnKey = firstPlayer,
            judgeBanner = "Chapter $chapterNumber • Roll to begin!",
            lastUpdatedMs = nowMs
        )
    }

    fun ensurePlayersSynced(
        state: TreasureTrailState,
        familyUnit: FamilyUnit,
        nowMs: Long = System.currentTimeMillis()
    ): TreasureTrailState {
        if (state.positions.isEmpty()) {
            return createInitialState(
                familyUnit = familyUnit,
                chapterNumber = state.chapterNumber.coerceAtLeast(1),
                existingCrowns = state.seasonCrowns,
                includeHolyMoly = state.includeHolyMolyPlayer,
                nowMs = nowMs
            )
        }
        val expectedKeys = state.activePlayerKeys(familyUnit)
        val mergedPos = state.positions.toMutableMap()
        val mergedKeys = state.goldenKeys.toMutableMap()
        expectedKeys.forEach { key ->
            mergedPos.putIfAbsent(key, 0)
            mergedKeys.putIfAbsent(key, 0)
        }
        val validTurn = if (state.suggestedTurnKey in expectedKeys) {
            state.suggestedTurnKey
        } else {
            expectedKeys.firstOrNull() ?: FamilyMemberId.ZAYN.name
        }
        return state.copy(
            positions = mergedPos,
            goldenKeys = mergedKeys,
            suggestedTurnKey = validTurn
        )
    }

    fun displayNameForKey(playerKey: String, familyUnit: FamilyUnit): String {
        if (playerKey == TreasureTrailState.HOLY_MOLY_TOKEN_KEY) return "Holy Moly"
        val slot = runCatching { FamilyMemberId.valueOf(playerKey) }.getOrNull() ?: return playerKey
        return familyUnit.shortNameFor(slot)
    }

    fun isKidPlayer(playerKey: String, familyUnit: FamilyUnit): Boolean {
        if (playerKey == TreasureTrailState.HOLY_MOLY_TOKEN_KEY) return true
        val slot = runCatching { FamilyMemberId.valueOf(playerKey) }.getOrNull() ?: return true
        return familyUnit.members.firstOrNull { it.slot == slot }?.role == FamilyRole.KID
    }

    data class RollOutcome(
        val state: TreasureTrailState,
        val bonusFamilyStars: Int,
        val activitySummary: String?
    )

    /**
     * Rolls the die (1..6) for any player (supports both turn-order play AND drop-in play
     * when other family members are offline or busy).
     */
    fun applyRoll(
        current: TreasureTrailState,
        familyUnit: FamilyUnit,
        rollerKey: String,
        diceRoll: Int,
        nowMs: Long = System.currentTimeMillis()
    ): RollOutcome {
        val synced = ensurePlayersSynced(current, familyUnit, nowMs)
        if (synced.winnerKey != null || synced.activeChallenge != null) {
            return RollOutcome(synced, 0, null)
        }

        val clampedRoll = diceRoll.coerceIn(1, 6)
        val today = nowMs / 86_400_000L
        val oldPos = synced.positionOf(rollerKey)
        val landedIndex = (oldPos + clampedRoll).coerceAtMost(TreasureTrailState.LAST_TILE_INDEX)
        val landedTile = boardTiles[landedIndex]
        val rollerName = displayNameForKey(rollerKey, familyUnit)

        val nextPositions = synced.positions.toMutableMap()
        val nextKeys = synced.goldenKeys.toMutableMap()
        val nextCrowns = synced.seasonCrowns.toMutableMap()

        var finalIndex = landedIndex
        var bonusStars = 0
        var challenge: TreasureChallenge? = null
        var challengePlayer: String? = null
        var winner: String? = null
        var banner: String
        var activitySummary: String? = null

        when (landedTile.type) {
            TreasureTileType.CASTLE -> {
                nextPositions[rollerKey] = TreasureTrailState.LAST_TILE_INDEX
                nextCrowns[rollerKey] = synced.crownsOf(rollerKey) + 1
                winner = rollerKey
                bonusStars = 15
                banner = "👑 $rollerName reached Star Castle! +15 ★"
                activitySummary = "$rollerName won Treasure Trail Chapter ${synced.chapterNumber}!"
            }

            TreasureTileType.BOOST -> {
                finalIndex = (landedIndex + 2).coerceAtMost(TreasureTrailState.LAST_TILE_INDEX)
                nextPositions[rollerKey] = finalIndex
                bonusStars = 3
                if (finalIndex == TreasureTrailState.LAST_TILE_INDEX) {
                    nextCrowns[rollerKey] = synced.crownsOf(rollerKey) + 1
                    winner = rollerKey
                    bonusStars = 15
                    banner = "🌬️ Wind boost to Star Castle! $rollerName wins!"
                    activitySummary = "$rollerName won Treasure Trail Chapter ${synced.chapterNumber}!"
                } else {
                    banner = "🌬️ $rollerName rolled $clampedRoll + Wind Boost to #${finalIndex + 1}!"
                }
            }

            TreasureTileType.SLIDE -> {
                finalIndex = (landedIndex - 2).coerceAtLeast(0)
                nextPositions[rollerKey] = finalIndex
                banner = "🌊 Splash! $rollerName rolled $clampedRoll & slid to #${finalIndex + 1}"
            }

            TreasureTileType.CHEST -> {
                nextPositions[rollerKey] = landedIndex
                nextKeys[rollerKey] = synced.keysOf(rollerKey) + 1
                bonusStars = 5
                banner = "🎁 $rollerName found a Golden Key! +5 ★"
                activitySummary = "$rollerName found a Golden Key on Treasure Trail!"
            }

            TreasureTileType.JUDGE_CHALLENGE -> {
                nextPositions[rollerKey] = landedIndex
                if (rollerKey == TreasureTrailState.HOLY_MOLY_TOKEN_KEY) {
                    // Holy Moly solves his own playful riddle and cheers the family!
                    finalIndex = (landedIndex + 1).coerceAtMost(TreasureTrailState.LAST_TILE_INDEX)
                    nextPositions[rollerKey] = finalIndex
                    bonusStars = 2
                    banner = "✨ Holy Moly aced a puzzle & hopped to #${finalIndex + 1}!"
                } else {
                    val deck = if (isKidPlayer(rollerKey, familyUnit)) kidChallenges else parentChallenges
                    val pickIdx = ((synced.turnCount + landedIndex + synced.chapterNumber) % deck.size).coerceAtLeast(0)
                    challenge = deck[pickIdx]
                    challengePlayer = rollerKey
                    banner = "⚖️ Judge Moly has a challenge for $rollerName!"
                }
            }

            TreasureTileType.START, TreasureTileType.NORMAL -> {
                nextPositions[rollerKey] = landedIndex
                banner = "🎲 $rollerName rolled $clampedRoll → Tile #${landedIndex + 1}"
            }
        }

        val nextTurnKey = if (challenge != null || winner != null) {
            rollerKey
        } else {
            computeNextTurnKey(synced.activePlayerKeys(familyUnit), rollerKey)
        }

        val updated = synced.copy(
            startedEpochDay = if (synced.startedEpochDay > 0L) synced.startedEpochDay else today,
            lastPlayedEpochDay = today,
            positions = nextPositions,
            goldenKeys = nextKeys,
            seasonCrowns = nextCrowns,
            suggestedTurnKey = nextTurnKey,
            lastRollerKey = rollerKey,
            lastDiceRoll = clampedRoll,
            turnCount = synced.turnCount + 1,
            activeChallenge = challenge,
            activeChallengePlayerKey = challengePlayer,
            winnerKey = winner,
            judgeBanner = banner,
            lastUpdatedMs = nowMs
        )
        return RollOutcome(updated, bonusStars, activitySummary)
    }

    /**
     * Resolves an active Judge Moly challenge and advances the turn.
     */
    fun resolveChallenge(
        current: TreasureTrailState,
        familyUnit: FamilyUnit,
        selectedOptionIndex: Int,
        nowMs: Long = System.currentTimeMillis()
    ): RollOutcome {
        val challenge = current.activeChallenge ?: return RollOutcome(current, 0, null)
        val playerKey = current.activeChallengePlayerKey ?: return RollOutcome(current, 0, null)
        val playerName = displayNameForKey(playerKey, familyUnit)
        val isCorrect = selectedOptionIndex == challenge.correctIndex

        val nextPositions = current.positions.toMutableMap()
        val nextCrowns = current.seasonCrowns.toMutableMap()
        var winner: String? = null
        var bonusStars = 0
        var banner: String
        var activitySummary: String? = null

        if (isCorrect) {
            val boosted = (current.positionOf(playerKey) + challenge.rewardSteps)
                .coerceAtMost(TreasureTrailState.LAST_TILE_INDEX)
            nextPositions[playerKey] = boosted
            bonusStars = challenge.rewardStars
            if (boosted == TreasureTrailState.LAST_TILE_INDEX) {
                nextCrowns[playerKey] = current.crownsOf(playerKey) + 1
                winner = playerKey
                bonusStars += 12
                banner = "👑 Judge Moly approves! $playerName wins Chapter ${current.chapterNumber}!"
                activitySummary = "$playerName won Treasure Trail Chapter ${current.chapterNumber}!"
            } else {
                banner = "⭐ Judge Moly: Spot on, $playerName! +${challenge.rewardSteps} steps & +$bonusStars ★"
                activitySummary = "$playerName passed Judge Moly's Treasure Trail challenge!"
            }
        } else {
            banner = "💛 Judge Moly: Nice try, $playerName! ${challenge.judgeHint}"
        }

        val nextTurnKey = if (winner != null) {
            playerKey
        } else {
            computeNextTurnKey(current.activePlayerKeys(familyUnit), playerKey)
        }

        val updated = current.copy(
            positions = nextPositions,
            seasonCrowns = nextCrowns,
            suggestedTurnKey = nextTurnKey,
            activeChallenge = null,
            activeChallengePlayerKey = null,
            winnerKey = winner,
            judgeBanner = banner,
            lastUpdatedMs = nowMs
        )
        return RollOutcome(updated, bonusStars, activitySummary)
    }

    private fun computeNextTurnKey(order: List<String>, justPlayedKey: String): String {
        if (order.isEmpty()) return justPlayedKey
        val idx = order.indexOf(justPlayedKey)
        return if (idx < 0) order.first() else order[(idx + 1) % order.size]
    }
}
