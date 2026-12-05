package com.example.ui.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.FamilyMemberId
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * The 4 magnetic stone tiers for "Snap Rope!" with exact point values and magnetic pull strengths.
 */
enum class MagnetStoneType(
    val displayName: String,
    val shortName: String,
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
        points = 1,
        pullLabel = "Weak pull",
        pullStrength = 0.00018f,
        fieldRadiusNorm = 0.16f,
        stoneRadiusNorm = 0.056f,
        primaryColor = Color(0xFF607B93),
        highlightColor = Color(0xFFA9C2D6),
        deepColor = Color(0xFF33495D),
        auraColor = Color(0xFF7CA4C4),
        startingCount = 4
    ),
    SILVER(
        displayName = "Silver Stone",
        shortName = "Silver",
        points = 5,
        pullLabel = "Medium pull",
        pullStrength = 0.00046f,
        fieldRadiusNorm = 0.25f,
        stoneRadiusNorm = 0.062f,
        primaryColor = Color(0xFF9EB5C8),
        highlightColor = Color(0xFFEAF6FF),
        deepColor = Color(0xFF5D768B),
        auraColor = Color(0xFF18C1EE),
        startingCount = 2
    ),
    GOLDEN(
        displayName = "Golden Stone",
        shortName = "Golden",
        points = 10,
        pullLabel = "Strong pull",
        pullStrength = 0.00095f,
        fieldRadiusNorm = 0.34f,
        stoneRadiusNorm = 0.067f,
        primaryColor = Color(0xFFFFB428),
        highlightColor = Color(0xFFFFEA92),
        deepColor = Color(0xFFC96A00),
        auraColor = Color(0xFFFF881B),
        startingCount = 2
    ),
    DIAMOND(
        displayName = "Diamond Stone",
        shortName = "Diamond",
        points = 100,
        pullLabel = "Super pull!",
        pullStrength = 0.00235f,
        fieldRadiusNorm = 0.49f,
        stoneRadiusNorm = 0.074f,
        primaryColor = Color(0xFF9675FF),
        highlightColor = Color(0xFFE6DCFF),
        deepColor = Color(0xFF5531C7),
        auraColor = Color(0xFF9675FF),
        startingCount = 1
    )
}

/**
 * A stone currently resting or moving inside the rope loop (normalized coordinates in [-1, 1] space
 * where the rope loop has radius = [ROPE_RADIUS_NORM]).
 */
@Immutable
data class PlacedMagnetStone(
    val id: Int,
    val type: MagnetStoneType,
    val owner: FamilyMemberId,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val shieldFactor: Float = 1f,
    val isSnapped: Boolean = false
)

@Immutable
data class SnapRopePlayer(
    val member: FamilyMemberId,
    val score: Int = 0,
    val pouch: Map<MagnetStoneType, Int> = defaultStartingPouch(),
    val hasMagnetShield: Boolean = false,
    val snapCount: Int = 0
) {
    val totalStonesLeft: Int get() = pouch.values.sum()
}

data class MagneticTensionLink(
    val targetStoneId: Int,
    val intensity: Float // 0f..1f
)

enum class SnapRopeTurnPhase {
    AIMING,
    SIMULATING,
    SNAP_FEEDBACK,
    GAME_OVER
}

@Immutable
data class SnapRopeGameState(
    val players: List<SnapRopePlayer> = defaultThreePlayers(),
    val activePlayerIndex: Int = 0,
    val selectedStoneType: MagnetStoneType = MagnetStoneType.NORMAL,
    val useShieldThisTurn: Boolean = false,
    val boardStones: List<PlacedMagnetStone> = emptyList(),
    val nextStoneId: Int = 1,
    val phase: SnapRopeTurnPhase = SnapRopeTurnPhase.AIMING,
    val lastEventBanner: String = "Pick a stone & drop it inside the rope loop!",
    val lastEventPositive: Boolean = true,
    val snappedStoneIds: Set<Int> = emptySet(),
    val turnNumber: Int = 1,
    val winnerMember: FamilyMemberId? = null
) {
    val currentPlayer: SnapRopePlayer
        get() = players[activePlayerIndex.coerceIn(0, players.lastIndex)]
}

const val ROPE_RADIUS_NORM = 0.86f
const val EMPTY_POUCH_BONUS = 20

fun defaultStartingPouch(): Map<MagnetStoneType, Int> =
    MagnetStoneType.entries.associateWith { it.startingCount }

fun defaultThreePlayers(): List<SnapRopePlayer> = listOf(
    // Put 6-year-old Zayn Adam first by default — youngest player goes first!
    SnapRopePlayer(FamilyMemberId.ZAYN),
    SnapRopePlayer(FamilyMemberId.MAFITHA),
    SnapRopePlayer(FamilyMemberId.MITHUN)
)

fun buildPlayersForMembers(members: List<FamilyMemberId>): List<SnapRopePlayer> {
    val distinct = members.distinct()
    val resolved = if (distinct.size >= 2) distinct.take(3) else listOf(FamilyMemberId.ZAYN, FamilyMemberId.MAFITHA)
    return resolved.map { SnapRopePlayer(it) }
}

/**
 * Clamps a normalized drop point so the stone sits cleanly inside the braided rope loop.
 */
fun clampInsideRope(x: Float, y: Float, stoneRadius: Float): Pair<Float, Float> {
    val maxDist = (ROPE_RADIUS_NORM - stoneRadius - 0.02f).coerceAtLeast(0.1f)
    val dist = hypot(x, y)
    return if (dist > maxDist && dist > 0.0001f) {
        val scale = maxDist / dist
        (x * scale) to (y * scale)
    } else {
        x to y
    }
}

/**
 * Computes live magnetic tug links while a player aims a stone inside the rope loop.
 * Returns links with intensity 0f..1f so the UI can draw pulsing magnetic lines & danger cues.
 */
fun computePreviewTensionLinks(
    aimX: Float,
    aimY: Float,
    aimType: MagnetStoneType,
    shieldActive: Boolean,
    boardStones: List<PlacedMagnetStone>
): List<MagneticTensionLink> {
    val aimShield = if (shieldActive) 0.52f else 1f
    val aimField = aimType.fieldRadiusNorm * aimShield

    return boardStones.mapNotNull { other ->
        val dist = hypot(other.x - aimX, other.y - aimY)
        val combinedRange = aimField + other.type.fieldRadiusNorm * other.shieldFactor
        val minTouch = aimType.stoneRadiusNorm + other.type.stoneRadiusNorm
        if (dist < combinedRange * 1.12f) {
            val normalizedDanger = (1f - ((dist - minTouch) / (combinedRange - minTouch).coerceAtLeast(0.05f)))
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
 * Advances the 2D magnetic tabletop simulation by one step (`dt` in seconds).
 * Stones attract each other with realistic inverse-square magnetic pull inside their combined
 * field radius, slow down via felt tabletop friction, and trigger a Magnetic SNAP if any pair touches!
 */
fun stepMagneticPhysics(
    stones: List<PlacedMagnetStone>,
    dt: Float
): PhysicsStepResult {
    if (stones.size <= 1) {
        return PhysicsStepResult(stones = stones, snappedIds = emptySet(), isSettled = true)
    }

    val safeDt = dt.coerceIn(0.004f, 0.032f)
    val ax = FloatArray(stones.size)
    val ay = FloatArray(stones.size)
    val collidedIndices = mutableSetOf<Int>()

    for (i in stones.indices) {
        val a = stones[i]
        for (j in i + 1 until stones.size) {
            val b = stones[j]
            val dx = b.x - a.x
            val dy = b.y - a.y
            val dist = hypot(dx, dy).coerceAtLeast(0.001f)
            val touchDist = (a.type.stoneRadiusNorm + b.type.stoneRadiusNorm) * 1.03f

            if (dist <= touchDist) {
                collidedIndices.add(i)
                collidedIndices.add(j)
                continue
            }

            val combinedField = a.type.fieldRadiusNorm * a.shieldFactor +
                b.type.fieldRadiusNorm * b.shieldFactor

            if (dist < combinedField) {
                // Smooth inverse-square attraction scaled by both magnets' power & shield state
                val proximityFactor = (1f - (dist / combinedField)).coerceIn(0f, 1f)
                val pullMagnitude = (a.type.pullStrength * a.shieldFactor + b.type.pullStrength * b.shieldFactor) *
                    (1f + proximityFactor * 3.8f) / max(dist * dist, 0.018f)
                val cappedForce = min(pullMagnitude, 2.8f)
                val nx = dx / dist
                val ny = dy / dist
                ax[i] += nx * cappedForce
                ay[i] += ny * cappedForce
                ax[j] -= nx * cappedForce
                ay[j] -= ny * cappedForce
            }
        }
    }

    // Tabletop felt friction damping
    val damping = 0.87f
    var maxSpeed = 0f
    var maxAccel = 0f

    val updated = stones.mapIndexed { idx, stone ->
        val rawVx = (stone.vx + ax[idx] * safeDt) * damping
        val rawVy = (stone.vy + ay[idx] * safeDt) * damping
        val speed = hypot(rawVx, rawVy)
        val clampedSpeed = min(speed, 1.45f)
        val scale = if (speed > 0.0001f) clampedSpeed / speed else 1f
        val vx = rawVx * scale
        val vy = rawVy * scale

        val nextX = stone.x + vx * safeDt
        val nextY = stone.y + vy * safeDt
        val (clampedX, clampedY) = clampInsideRope(nextX, nextY, stone.type.stoneRadiusNorm)

        maxSpeed = max(maxSpeed, hypot(vx, vy))
        maxAccel = max(maxAccel, hypot(ax[idx], ay[idx]))

        stone.copy(
            x = clampedX,
            y = clampedY,
            vx = vx,
            vy = vy,
            isSnapped = idx in collidedIndices
        )
    }

    // Re-check touches after integration & expand clump transitively so any chain snap is caught
    val snappedIndexSet = collidedIndices.toMutableSet()
    var expanded = true
    while (expanded) {
        expanded = false
        for (i in updated.indices) {
            for (j in i + 1 until updated.size) {
                val dist = hypot(updated[j].x - updated[i].x, updated[j].y - updated[i].y)
                val touchDist = (updated[i].type.stoneRadiusNorm + updated[j].type.stoneRadiusNorm) * 1.07f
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

    val settled = snappedIds.isEmpty() && maxSpeed < 0.018f && maxAccel < 0.14f
    return PhysicsStepResult(
        stones = finalStones,
        snappedIds = snappedIds,
        isSettled = settled
    )
}

/**
 * Picks the next available stone type in a player's pouch so they always have a valid stone selected.
 */
fun firstAvailableStoneType(pouch: Map<MagnetStoneType, Int>): MagnetStoneType =
    MagnetStoneType.entries.firstOrNull { (pouch[it] ?: 0) > 0 } ?: MagnetStoneType.NORMAL
