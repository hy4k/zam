package com.example.ui.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.FamilyMemberId
import kotlinx.serialization.Serializable
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * The 4 fluorescent Infinity Stone tiers for "Snap Rope!" with exact neon colors,
 * point values, power tiers, and calibrated magnetic attraction physics.
 */
@Serializable
enum class MagnetStoneType(
    val displayName: String,
    val shortName: String,
    val powerTier: Int,
    val points: Int,
    val pullLabel: String,
    val pullStrength: Float,
    val fieldRadiusNorm: Float,
    val stoneRadiusNorm: Float,
    val primaryColor: Color,
    val highlightColor: Color,
    val deepColor: Color,
    val auraColor: Color,
    val startingCount: Int
) {
    NORMAL(
        displayName = "Normal Stone",
        shortName = "Normal",
        powerTier = 0,
        points = 1,
        pullLabel = "Weak pull",
        pullStrength = 0.036f,
        fieldRadiusNorm = 0.21f,
        stoneRadiusNorm = 0.048f,
        primaryColor = Color(0xFF00F0FF),    // Electric Cyan / Neon Blue
        highlightColor = Color(0xFFD6FFFF),
        deepColor = Color(0xFF006D8A),
        auraColor = Color(0xFF00F0FF),
        startingCount = 4
    ),
    SILVER(
        displayName = "Silver Stone",
        shortName = "Silver",
        powerTier = 1,
        points = 5,
        pullLabel = "Medium pull",
        pullStrength = 0.095f,
        fieldRadiusNorm = 0.33f,
        stoneRadiusNorm = 0.052f,
        primaryColor = Color(0xFF39FF14),    // Fluorescent Lime / Neon Green
        highlightColor = Color(0xFFE2FFD9),
        deepColor = Color(0xFF0B8A00),
        auraColor = Color(0xFF39FF14),
        startingCount = 2
    ),
    GOLDEN(
        displayName = "Golden Stone",
        shortName = "Golden",
        powerTier = 2,
        points = 10,
        pullLabel = "Strong pull",
        pullStrength = 0.185f,
        fieldRadiusNorm = 0.46f,
        stoneRadiusNorm = 0.056f,
        primaryColor = Color(0xFFFFBE0B),    // Radiant Solar Amber / Neon Orange-Gold
        highlightColor = Color(0xFFFFF5C2),
        deepColor = Color(0xFFB55D00),
        auraColor = Color(0xFFFF9E00),
        startingCount = 2
    ),
    DIAMOND(
        displayName = "Diamond Stone",
        shortName = "Diamond",
        powerTier = 3,
        points = 100,
        pullLabel = "Extreme pull!",
        pullStrength = 0.360f,
        fieldRadiusNorm = 0.64f,
        stoneRadiusNorm = 0.062f,
        primaryColor = Color(0xFFFF007F),    // Ultra-Bright Neon Magenta
        highlightColor = Color(0xFFFFD6EE),
        deepColor = Color(0xFFB5179E),       // Neon Violet core/facet
        auraColor = Color(0xFFFF007F),
        startingCount = 1
    )
}

/**
 * An Infinity Stone resting or gliding inside the braided rope loop
 * (normalized coordinates in [-1, 1] space where the active rope loop has radius = [SnapRopeGameState.ropeRadiusNorm]).
 */
@Serializable
@Immutable
data class PlacedMagnetStone(
    val id: Int,
    val type: MagnetStoneType,
    val owner: FamilyMemberId,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val tugIntensity: Float = 0f,
    val isSnapped: Boolean = false
)

/**
 * Synced animation payload broadcast when a magnetic snap occurs, so every connected
 * family phone plays the exact shockwave, flying-cluster collection, and +Points popup together!
 */
@Serializable
@Immutable
data class SnapRewardEvent(
    val eventId: Long = 0L,
    val collectorMember: FamilyMemberId = FamilyMemberId.ZAYN,
    val collectorIsHolyMoly: Boolean = false,
    val pointsEarned: Int = 0,
    val collisionX: Float = 0f,
    val collisionY: Float = 0f,
    val collectedStones: List<PlacedMagnetStone> = emptyList()
)

@Serializable
@Immutable
data class SnapRopePlayer(
    val member: FamilyMemberId,
    val score: Int = 0,
    val pouch: Map<MagnetStoneType, Int> = defaultStartingPouch(),
    val collectedCount: Int = 0,
    val hasMagneticPulse: Boolean = true,
    val isHolyMoly: Boolean = false
) {
    val totalStonesLeft: Int get() = pouch.values.sum()
    val displayLabel: String get() = if (isHolyMoly) "Holy Moly" else member.displayName
    val shortLabel: String get() = if (isHolyMoly) "Holy Moly" else member.title
}

data class MagneticTensionLink(
    val targetStoneId: Int,
    val intensity: Float // 0f..1f
)

@Serializable
enum class SnapRopeTurnPhase {
    AIMING,
    SIMULATING,
    SNAP_FEEDBACK,
    GAME_OVER
}

@Serializable
@Immutable
data class SnapRopeGameState(
    val players: List<SnapRopePlayer> = defaultThreePlayers(),
    val activePlayerIndex: Int = 0,
    val selectedStoneType: MagnetStoneType = MagnetStoneType.NORMAL,
    val boardStones: List<PlacedMagnetStone> = emptyList(),
    val nextStoneId: Int = 1,
    val phase: SnapRopeTurnPhase = SnapRopeTurnPhase.AIMING,
    val lastEventBanner: String = "Zayn Adam starts! Place an Infinity Stone inside the rope.",
    val lastEventPositive: Boolean = true,
    val snappedStoneIds: Set<Int> = emptySet(),
    val activeReward: SnapRewardEvent? = null,
    val ropeRadiusNorm: Float = ROPE_RADIUS_NORM,
    val safeTurnsSinceShrink: Int = 0,
    val ropeShrinkCount: Int = 0,
    val lastShrinkEventId: Long = 0L,
    val pulseWaveId: Long = 0L,
    val turnNumber: Int = 1,
    val winnerMember: FamilyMemberId? = null,
    val winnerIsHolyMoly: Boolean = false,
    val includeHolyMoly: Boolean = false,
    val isTieGame: Boolean = false,
    val liveMode: Boolean = true,
    val roundId: Long = 1L,
    val lastUpdatedMs: Long = 0L
) {
    val currentPlayer: SnapRopePlayer
        get() = players[activePlayerIndex.coerceIn(0, players.lastIndex)]
}

/** Starting enlarged rope radius in normalized [-1, 1] canvas space. */
const val ROPE_RADIUS_NORM = 0.93f

/** Minimum tightened rope radius so outer stones are forced into magnetic overlap. */
const val MIN_ROPE_RADIUS_NORM = 0.44f

/** Amount the braided rope tightens inward after each full quiet round with no snap. */
const val ROPE_SHRINK_STEP = 0.085f

fun defaultStartingPouch(): Map<MagnetStoneType, Int> =
    MagnetStoneType.entries.associateWith { it.startingCount }

fun defaultThreePlayers(): List<SnapRopePlayer> = listOf(
    // Youngest player (6-year-old Zayn Adam) goes first by default!
    SnapRopePlayer(FamilyMemberId.ZAYN),
    SnapRopePlayer(FamilyMemberId.MAFITHA),
    SnapRopePlayer(FamilyMemberId.MITHUN)
)

fun buildPlayersForMembers(
    members: List<FamilyMemberId>,
    includeHolyMoly: Boolean = false
): List<SnapRopePlayer> {
    val distinct = members.distinct()
    val humans = when {
        includeHolyMoly && distinct.isNotEmpty() -> distinct.take(FamilyMemberId.MAX_FAMILY_HUMANS).map { SnapRopePlayer(it) }
        distinct.size >= 2 -> distinct.take(FamilyMemberId.MAX_FAMILY_HUMANS).map { SnapRopePlayer(it) }
        else -> listOf(
            SnapRopePlayer(FamilyMemberId.ZAYN),
            SnapRopePlayer(FamilyMemberId.MAFITHA),
            SnapRopePlayer(FamilyMemberId.MITHUN)
        )
    }
    return if (includeHolyMoly) {
        humans + SnapRopePlayer(member = FamilyMemberId.MITHUN, isHolyMoly = true)
    } else {
        humans
    }
}

/**
 * Clamps a normalized drop point so the Infinity Stone sits cleanly inside the active braided rope loop.
 */
fun clampInsideRope(
    x: Float,
    y: Float,
    stoneRadius: Float,
    ropeRadiusNorm: Float = ROPE_RADIUS_NORM
): Pair<Float, Float> {
    val maxDist = (ropeRadiusNorm - stoneRadius - 0.018f).coerceAtLeast(0.08f)
    val dist = hypot(x, y)
    return if (dist > maxDist && dist > 0.0001f) {
        val scale = maxDist / dist
        (x * scale) to (y * scale)
    } else {
        x to y
    }
}

/**
 * Shrinks the braided rope loop inward after a full quiet round and pushes outer stones
 * gently toward the center so magnetic fields overlap and prevent stalled games!
 */
fun shrinkRopeAndCompressStones(
    stones: List<PlacedMagnetStone>,
    currentRopeRadius: Float
): Pair<Float, List<PlacedMagnetStone>> {
    val nextRadius = (currentRopeRadius - ROPE_SHRINK_STEP).coerceAtLeast(MIN_ROPE_RADIUS_NORM)
    if (nextRadius >= currentRopeRadius - 0.001f) {
        return currentRopeRadius to stones
    }
    val shrinkRatio = (nextRadius / currentRopeRadius.coerceAtLeast(0.1f)).coerceIn(0.65f, 0.96f)
    val compressed = stones.map { stone ->
        val dist = hypot(stone.x, stone.y)
        // Outer stones are nudged inward cleanly as the tightening rope squeezes the arena
        val nudgedX = stone.x * shrinkRatio
        val nudgedY = stone.y * shrinkRatio
        val (cx, cy) = clampInsideRope(nudgedX, nudgedY, stone.type.stoneRadiusNorm, nextRadius)
        // Give compressed stones a tiny inward glide impulse so the squeeze looks alive!
        val dirX = if (dist > 0.01f) -stone.x / dist else 0f
        val dirY = if (dist > 0.01f) -stone.y / dist else 0f
        stone.copy(
            x = cx,
            y = cy,
            vx = dirX * 0.14f,
            vy = dirY * 0.14f
        )
    }
    return nextRadius to compressed
}

/**
 * Describes the directional magnetic pull between two Infinity Stones based on the
 * Power-Based Attraction Hierarchy:
 * - Higher-tier stones strongly pull weaker stones within the stronger stone's field radius.
 * - Equal-tier stones attract each other at close range with medium balanced force.
 */
private data class PairMagneticProfile(
    val effectiveRange: Float,
    val pullPower: Float,
    val weightA: Float, // How strongly stone A slides toward stone B
    val weightB: Float  // How strongly stone B slides toward stone A
)

private fun computePairMagneticProfile(a: MagnetStoneType, b: MagnetStoneType): PairMagneticProfile {
    if (a == b) {
        // Equal-tier stones attract each other at close range with medium balanced glide
        return when (a) {
            MagnetStoneType.NORMAL -> PairMagneticProfile(
                effectiveRange = 0.21f,
                pullPower = 0.042f,
                weightA = 0.50f,
                weightB = 0.50f
            )
            MagnetStoneType.SILVER -> PairMagneticProfile(
                effectiveRange = 0.30f,
                pullPower = 0.095f,
                weightA = 0.50f,
                weightB = 0.50f
            )
            MagnetStoneType.GOLDEN -> PairMagneticProfile(
                effectiveRange = 0.38f,
                pullPower = 0.145f,
                weightA = 0.50f,
                weightB = 0.50f
            )
            MagnetStoneType.DIAMOND -> PairMagneticProfile(
                effectiveRange = 0.54f,
                pullPower = 0.285f,
                weightA = 0.50f,
                weightB = 0.50f
            )
        }
    }

    val aIsStronger = a.powerTier > b.powerTier
    val stronger = if (aIsStronger) a else b
    val weaker = if (aIsStronger) b else a
    val tierGap = (stronger.powerTier - weaker.powerTier).coerceAtLeast(1)

    // Higher-tier stones pull weaker stones strongly across the arena!
    val range = when (stronger) {
        MagnetStoneType.DIAMOND -> when (weaker) {
            MagnetStoneType.GOLDEN -> 0.55f
            MagnetStoneType.SILVER -> 0.61f
            else -> 0.66f
        }
        MagnetStoneType.GOLDEN -> when (weaker) {
            MagnetStoneType.SILVER -> 0.41f
            else -> 0.47f
        }
        MagnetStoneType.SILVER -> 0.34f // pulls nearby Normal stones
        MagnetStoneType.NORMAL -> 0.21f
    }

    val basePower = stronger.pullStrength * (1.0f + (tierGap - 1) * 0.24f)
    // Both stones visibly glide, with the weaker stone zipping faster toward the stronger stone
    val weakerWeight = (0.72f + tierGap * 0.05f).coerceAtMost(0.86f)
    val strongerWeight = 1f - weakerWeight

    return if (aIsStronger) {
        PairMagneticProfile(
            effectiveRange = range,
            pullPower = basePower,
            weightA = strongerWeight,
            weightB = weakerWeight
        )
    } else {
        PairMagneticProfile(
            effectiveRange = range,
            pullPower = basePower,
            weightA = weakerWeight,
            weightB = strongerWeight
        )
    }
}

/**
 * Computes live magnetic tug links while a player aims an Infinity Stone inside the rope loop.
 * Uses the exact same Power-Based Attraction Hierarchy as [stepMagneticPhysics].
 */
fun computePreviewTensionLinks(
    aimX: Float,
    aimY: Float,
    aimType: MagnetStoneType,
    boardStones: List<PlacedMagnetStone>
): List<MagneticTensionLink> {
    return boardStones.mapNotNull { other ->
        val dist = hypot(other.x - aimX, other.y - aimY)
        val profile = computePairMagneticProfile(aimType, other.type)
        val minTouch = aimType.stoneRadiusNorm + other.type.stoneRadiusNorm
        if (dist < profile.effectiveRange * 1.08f) {
            val normalizedDanger = (1f - ((dist - minTouch) / (profile.effectiveRange - minTouch).coerceAtLeast(0.04f)))
                .coerceIn(0.08f, 1f)
            MagneticTensionLink(targetStoneId = other.id, intensity = normalizedDanger)
        } else {
            null
        }
    }
}

data class PhysicsStepResult(
    val stones: List<PlacedMagnetStone>,
    val snappedIds: Set<Int>,
    val isSettled: Boolean
)

/**
 * Advances the 2D Infinity Stone magnetic simulation by one step (`dt` in seconds).
 * Calibrated so stones visibly slide/glide across the velvet arena, trigger suspenseful
 * near-misses and chain reactions, and snap into clusters cleanly inside [ropeRadiusNorm].
 */
fun stepMagneticPhysics(
    stones: List<PlacedMagnetStone>,
    dt: Float,
    ropeRadiusNorm: Float = ROPE_RADIUS_NORM,
    wobblePhase: Boolean = false,
    surgeMode: Boolean = false
): PhysicsStepResult {
    if (stones.size <= 1) {
        return PhysicsStepResult(
            stones = stones.map { it.copy(tugIntensity = 0f, vx = 0f, vy = 0f) },
            snappedIds = emptySet(),
            isSettled = true
        )
    }

    val safeDt = dt.coerceIn(0.004f, 0.032f)
    val ax = FloatArray(stones.size)
    val ay = FloatArray(stones.size)
    val tug = FloatArray(stones.size)
    val collidedIndices = mutableSetOf<Int>()

    val rangeMult = if (surgeMode) 1.55f else 1.0f
    val forceMult = if (surgeMode) 2.35f else 1.0f

    for (i in stones.indices) {
        val a = stones[i]
        for (j in i + 1 until stones.size) {
            val b = stones[j]
            val dx = b.x - a.x
            val dy = b.y - a.y
            val dist = hypot(dx, dy).coerceAtLeast(0.001f)
            val touchDist = (a.type.stoneRadiusNorm + b.type.stoneRadiusNorm) * 1.05f

            if (dist <= touchDist) {
                collidedIndices.add(i)
                collidedIndices.add(j)
                tug[i] = 1f
                tug[j] = 1f
                continue
            }

            val profile = computePairMagneticProfile(a.type, b.type)
            val effectiveRange = profile.effectiveRange * rangeMult
            if (dist < effectiveRange) {
                val proximity = (1f - ((dist - touchDist) / (effectiveRange - touchDist).coerceAtLeast(0.04f)))
                    .coerceIn(0f, 1f)
                tug[i] = max(tug[i], proximity)
                tug[j] = max(tug[j], proximity)

                // Brief wobble window builds tension before full magnetic glide & snap!
                val wobbleScale = if (wobblePhase) 0.25f else 1.0f
                val pullMagnitude = profile.pullPower * forceMult * wobbleScale *
                    (0.45f + proximity * 2.4f) / max(dist * dist, 0.024f)
                val cappedForce = min(pullMagnitude, if (surgeMode) 7.5f else 5.8f)
                val nx = dx / dist
                val ny = dy / dist
                // Asymmetric hierarchy weights: weaker stone glides faster toward stronger stone
                ax[i] += nx * cappedForce * (profile.weightA * 2f)
                ay[i] += ny * cappedForce * (profile.weightA * 2f)
                ax[j] -= nx * cappedForce * (profile.weightB * 2f)
                ay[j] -= ny * cappedForce * (profile.weightB * 2f)
            }
        }

        // During Magnetic Pulse, add a gentle radial pull toward the center of the ring
        // so even far-apart stones glide inward and trigger chain reactions!
        if (surgeMode) {
            val distFromCenter = hypot(a.x, a.y)
            if (distFromCenter > 0.06f) {
                val inwardForce = 0.85f * (distFromCenter / ropeRadiusNorm.coerceAtLeast(0.2f))
                ax[i] += (-a.x / distFromCenter) * inwardForce
                ay[i] += (-a.y / distFromCenter) * inwardForce
                tug[i] = max(tug[i], 0.45f)
            }
        }
    }

    // Smooth tabletop velvet friction: allows visible gliding while stopping weak edge drift
    val damping = 0.90f
    val staticFrictionThreshold = if (surgeMode) 0.08f else 0.24f
    var maxSpeed = 0f
    var maxAccel = 0f

    val updated = stones.mapIndexed { idx, stone ->
        val accelMag = hypot(ax[idx], ay[idx])
        val currentSpeed = hypot(stone.vx, stone.vy)
        // If resting and magnetic pull is below static felt friction, it trembles without snapping!
        val effectiveAx = if (currentSpeed < 0.015f && accelMag < staticFrictionThreshold) 0f else ax[idx]
        val effectiveAy = if (currentSpeed < 0.015f && accelMag < staticFrictionThreshold) 0f else ay[idx]

        val rawVx = (stone.vx + effectiveAx * safeDt) * damping
        val rawVy = (stone.vy + effectiveAy * safeDt) * damping
        val speed = hypot(rawVx, rawVy)
        val clampedSpeed = min(speed, 1.85f)
        val scale = if (speed > 0.0001f) clampedSpeed / speed else 1f
        val vx = if (clampedSpeed < 0.004f && effectiveAx == 0f && effectiveAy == 0f) 0f else rawVx * scale
        val vy = if (clampedSpeed < 0.004f && effectiveAx == 0f && effectiveAy == 0f) 0f else rawVy * scale

        val nextX = stone.x + vx * safeDt
        val nextY = stone.y + vy * safeDt
        val (clampedX, clampedY) = clampInsideRope(nextX, nextY, stone.type.stoneRadiusNorm, ropeRadiusNorm)

        maxSpeed = max(maxSpeed, hypot(vx, vy))
        maxAccel = max(maxAccel, hypot(effectiveAx, effectiveAy))

        stone.copy(
            x = clampedX,
            y = clampedY,
            vx = vx,
            vy = vy,
            tugIntensity = tug[idx],
            isSnapped = idx in collidedIndices
        )
    }

    // Re-check touches after integration & expand cluster transitively so chain snaps collect all attached stones!
    val snappedIndexSet = collidedIndices.toMutableSet()
    var expanded = true
    while (expanded) {
        expanded = false
        for (i in updated.indices) {
            for (j in i + 1 until updated.size) {
                val dist = hypot(updated[j].x - updated[i].x, updated[j].y - updated[i].y)
                val touchDist = (updated[i].type.stoneRadiusNorm + updated[j].type.stoneRadiusNorm) * 1.09f
                if (dist <= touchDist) {
                    if (snappedIndexSet.add(i)) expanded = true
                    if (snappedIndexSet.add(j)) expanded = true
                }
            }
        }
    }

    val snappedIds = snappedIndexSet.map { updated[it].id }.toSet()
    val finalStones = if (snappedIds.isNotEmpty()) {
        updated.map { it.copy(isSnapped = it.id in snappedIds) }
    } else {
        updated
    }

    val settled = !wobblePhase && snappedIds.isEmpty() && maxSpeed < 0.012f && maxAccel < 0.06f
    return PhysicsStepResult(
        stones = finalStones,
        snappedIds = snappedIds,
        isSettled = settled
    )
}

/**
 * Picks the next available Infinity Stone type in a player's pouch so they always have a valid stone selected.
 */
fun firstAvailableStoneType(pouch: Map<MagnetStoneType, Int>): MagnetStoneType =
    MagnetStoneType.entries.firstOrNull { (pouch[it] ?: 0) > 0 } ?: MagnetStoneType.NORMAL

/**
 * Finds the next player index (cyclically after [currentIndex]) who still has Infinity Stones left.
 * Returns null when ALL players have placed/collected all their stones.
 */
fun nextPlayerWithStonesIndex(players: List<SnapRopePlayer>, currentIndex: Int): Int? {
    if (players.isEmpty()) return null
    for (offset in 1..players.size) {
        val candidate = (currentIndex + offset) % players.size
        if (players[candidate].totalStonesLeft > 0) {
            return candidate
        }
    }
    return null
}
