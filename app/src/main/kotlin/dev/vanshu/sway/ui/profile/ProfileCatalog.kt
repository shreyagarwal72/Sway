@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package dev.vanshu.sway.ui.profile

import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.graphics.shapes.RoundedPolygon
import dev.vanshu.sway.data.LEVEL_TITLES
import dev.vanshu.sway.ui.theme.toShape

enum class BorderEffect { NONE, SPIN, SHINE, PULSE }

class AvatarBorder(
    val id: String,
    val name: String,
    val level: Int,
    val colors: List<Color>,
    val effect: BorderEffect = BorderEffect.NONE,
)

class ShapeDef(val id: String, val name: String, val level: Int, val polygon: RoundedPolygon) {
    val shape: Shape by lazy { polygon.toShape() }
}

private fun c(v: Long) = Color(v)

val AVATAR_BORDERS = listOf(
    AvatarBorder("ember", "Ember", 2, listOf(c(0xFFFF7043))),
    AvatarBorder("tide", "Tide", 4, listOf(c(0xFF29B6F6))),
    AvatarBorder("leaf", "Leaf", 6, listOf(c(0xFF66BB6A))),
    AvatarBorder("violet", "Violet", 8, listOf(c(0xFF7E57C2)), BorderEffect.PULSE),
    AvatarBorder("rose", "Rose", 10, listOf(c(0xFFEC407A), c(0xFFFF8A80)), BorderEffect.SHINE),
    AvatarBorder("gold", "Gold", 13, listOf(c(0xFFFFE082), c(0xFFFF8F00))),
    AvatarBorder("frost", "Frost", 16, listOf(c(0xFF80DEEA), c(0xFF00838F)), BorderEffect.SHINE),
    AvatarBorder("magma", "Magma", 19, listOf(c(0xFFFF8A65), c(0xFFBF360C)), BorderEffect.PULSE),
    AvatarBorder("lagoon", "Lagoon", 22, listOf(c(0xFF4DD0E1), c(0xFF0D47A1)), BorderEffect.SPIN),
    AvatarBorder("sunset", "Sunset", 26, listOf(c(0xFFFFD54F), c(0xFFFF7043), c(0xFFAD1457)), BorderEffect.SPIN),
    AvatarBorder("aurora", "Aurora", 31, listOf(c(0xFFA7FFEB), c(0xFF4DD0E1), c(0xFF7B1FA2), c(0xFF311B92)), BorderEffect.SPIN),
    AvatarBorder("inferno", "Inferno", 37, listOf(c(0xFFFFD180), c(0xFFFF7043), c(0xFFD84315), c(0xFF3E2723)), BorderEffect.SHINE),
    AvatarBorder("prism", "Prism", 45, listOf(c(0xFFFF4081), c(0xFFFFAB00), c(0xFF76FF03), c(0xFF00B8D4), c(0xFF651FFF)), BorderEffect.SPIN),
)

val AVATAR_SHAPES = listOf(
    ShapeDef("circle", "Circle", 1, MaterialShapes.Circle),
    ShapeDef("square", "Square", 3, MaterialShapes.Square),
    ShapeDef("pill", "Pill", 5, MaterialShapes.Pill),
    ShapeDef("pentagon", "Pentagon", 8, MaterialShapes.Pentagon),
    ShapeDef("gem", "Gem", 11, MaterialShapes.Gem),
    ShapeDef("cookie7", "Cookie 7", 14, MaterialShapes.Cookie7Sided),
    ShapeDef("sunny", "Sunny", 18, MaterialShapes.Sunny),
    ShapeDef("slanted", "Slanted", 22, MaterialShapes.Slanted),
    ShapeDef("arch", "Arch", 26, MaterialShapes.Arch),
    ShapeDef("burst", "Burst", 30, MaterialShapes.Burst),
    ShapeDef("puffy", "Puffy", 35, MaterialShapes.Puffy),
    ShapeDef("flower", "Flower", 40, MaterialShapes.Flower),
    ShapeDef("cookie12", "Cookie 12", 46, MaterialShapes.Cookie12Sided),
    ShapeDef("clover4", "Clover", 52, MaterialShapes.Clover4Leaf),
    ShapeDef("verysunny", "Very Sunny", 60, MaterialShapes.VerySunny),
)

/** Blob drawn behind the avatar on the profile hero. */
val HERO_SHAPES = listOf(
    ShapeDef("sunny", "Sunny", 1, MaterialShapes.Sunny),
    ShapeDef("cookie4", "Cookie 4", 3, MaterialShapes.Cookie4Sided),
    ShapeDef("softburst", "Soft Burst", 5, MaterialShapes.SoftBurst),
    ShapeDef("burst", "Burst", 9, MaterialShapes.Burst),
    ShapeDef("flower", "Flower", 14, MaterialShapes.Flower),
    ShapeDef("clover8", "Clover 8", 20, MaterialShapes.Clover8Leaf),
    ShapeDef("softboom", "Soft Boom", 27, MaterialShapes.SoftBoom),
    ShapeDef("cookie9", "Cookie 9", 34, MaterialShapes.Cookie9Sided),
    ShapeDef("verysunny", "Very Sunny", 42, MaterialShapes.VerySunny),
)

fun borderById(id: String): AvatarBorder? = AVATAR_BORDERS.firstOrNull { it.id == id }
fun avatarShapeById(id: String, level: Int): ShapeDef =
    AVATAR_SHAPES.firstOrNull { it.id == id && it.level <= level } ?: AVATAR_SHAPES.first()
fun heroShapeById(id: String, level: Int): ShapeDef =
    HERO_SHAPES.firstOrNull { it.id == id && it.level <= level } ?: HERO_SHAPES.first()

enum class RewardKind(val label: String) { BORDER("Border"), SHAPE("Avatar shape"), BACKDROP("Backdrop"), TITLE("Title") }

class Reward(val kind: RewardKind, val name: String, val level: Int, val id: String)

/** Every unlockable, sorted by level – drives the level roadmap and "next reward". */
val ALL_REWARDS: List<Reward> = (
    LEVEL_TITLES.filter { it.level > 1 }.map { Reward(RewardKind.TITLE, it.name, it.level, it.id) } +
        AVATAR_BORDERS.map { Reward(RewardKind.BORDER, it.name, it.level, it.id) } +
        AVATAR_SHAPES.filter { it.level > 1 }.map { Reward(RewardKind.SHAPE, it.name, it.level, it.id) } +
        HERO_SHAPES.filter { it.level > 1 }.map { Reward(RewardKind.BACKDROP, it.name, it.level, it.id) }
    ).sortedBy { it.level }

fun nextReward(level: Int): Reward? = ALL_REWARDS.firstOrNull { it.level > level }
