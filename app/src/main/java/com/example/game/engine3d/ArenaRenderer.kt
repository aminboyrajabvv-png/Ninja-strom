package com.example.game.engine3d

import com.example.game.model.ArenaId
import kotlin.math.cos
import kotlin.math.sin

data class DestructibleProp(
    val id: Int,
    val x: Float,
    val z: Float,
    val radius: Float,
    val height: Float,
    val maxHp: Float,
    var hp: Float,
    val kind: PropKind,
    val colorHex: Long
) {
    val isDestroyed: Boolean get() = hp <= 0f
}

enum class PropKind {
    PILLAR,
    CRATE,
    TRAINING_POST,
    BOULDER
}

data class GroundCrater(
    val x: Float,
    val z: Float,
    val radius: Float,
    val colorHex: Long
)

class ArenaRenderer(
    private val meshRenderer: ShinobiMeshRenderer,
    private val meshes: MeshLibrary
) {
    private val identity = FloatArray(16).apply { Math3D.setIdentity(this) }

    fun createPropsForArena(arenaId: ArenaId): MutableList<DestructibleProp> {
        val list = mutableListOf<DestructibleProp>()
        when (arenaId) {
            ArenaId.TRAINING_FIELD -> {
                list += DestructibleProp(1, -3.5f, 0f, 0.65f, 2.2f, 120f, 120f, PropKind.TRAINING_POST, 0xFF795548)
                list += DestructibleProp(2, 0f, -4.5f, 0.65f, 2.2f, 120f, 120f, PropKind.TRAINING_POST, 0xFF795548)
                list += DestructibleProp(3, 3.5f, 0f, 0.65f, 2.2f, 120f, 120f, PropKind.TRAINING_POST, 0xFF795548)
                list += DestructibleProp(4, -7.5f, 6.5f, 1.0f, 1.2f, 150f, 150f, PropKind.CRATE, 0xFF8D6E63)
                list += DestructibleProp(5, 7.5f, -6.5f, 1.0f, 1.2f, 150f, 150f, PropKind.CRATE, 0xFF8D6E63)
            }
            ArenaId.KONOHA_VILLAGE -> {
                list += DestructibleProp(1, -8f, -7f, 0.9f, 2.6f, 140f, 140f, PropKind.PILLAR, 0xFFBDC3C7)
                list += DestructibleProp(2, 8f, -7f, 0.9f, 2.6f, 140f, 140f, PropKind.PILLAR, 0xFFBDC3C7)
                list += DestructibleProp(3, -9f, 6f, 1.1f, 1.1f, 100f, 100f, PropKind.CRATE, 0xFFA67C52)
                list += DestructibleProp(4, 9f, 6f, 1.1f, 1.1f, 100f, 100f, PropKind.CRATE, 0xFFA67C52)
            }
            else -> {
                val col = arenaId.propColorHex
                for (i in 0 until 6) {
                    val ang = i * 60.0
                    val r = 10.5f
                    val px = (cos(Math.toRadians(ang)) * r).toFloat()
                    val pz = (sin(Math.toRadians(ang)) * r).toFloat()
                    val kind = if (i % 2 == 0) PropKind.PILLAR else PropKind.BOULDER
                    list += DestructibleProp(i + 1, px, pz, 1.05f, if (kind == PropKind.PILLAR) 3.0f else 1.5f, 150f, 150f, kind, col)
                }
            }
        }
        return list
    }

    fun renderArena(
        vpMatrix: FloatArray,
        arenaId: ArenaId,
        props: List<DestructibleProp>,
        craters: List<GroundCrater>,
        globalTime: Float,
        outlineEnabled: Boolean
    ) {
        val groundCol = Math3D.hexToRgba(arenaId.groundHex)
        val accentCol = Math3D.hexToRgba(arenaId.groundAccentHex)
        val rim = floatArrayOf(0.5f, 0.55f, 0.7f)

        // Main arena floor
        meshRenderer.drawPart(
            vpMatrix, identity, 0f, -0.25f, 0f, 0f, 0f, 0f,
            46f, 0.5f, 46f, meshes.cube, groundCol, rim, 0f, false
        )
        // Outer arena combat ring boundary
        meshRenderer.drawPart(
            vpMatrix, identity, 0f, 0.03f, 0f, 0f, 0f, 0f,
            23.5f, 0.08f, 23.5f, meshes.torus, accentCol, rim, 0.1f, false
        )

        // Ground damage craters from heavy hits & Ultimates
        for (c in craters) {
            val cCol = Math3D.hexToRgba(c.colorHex, 0.85f)
            meshRenderer.drawPart(
                vpMatrix, identity, c.x, 0.025f, c.z, 0f, 0f, 0f,
                c.radius, 0.03f, c.radius, meshes.cylinder, floatArrayOf(0.08f, 0.07f, 0.09f, 0.85f), rim, 0f, false
            )
            meshRenderer.drawPart(
                vpMatrix, identity, c.x, 0.035f, c.z, 0f, 0f, 0f,
                c.radius * 0.72f, 0.06f, c.radius * 0.72f, meshes.torus, cCol, rim, 0.35f, false
            )
        }

        // Arena-specific landmarks around perimeter
        when (arenaId) {
            ArenaId.KONOHA_VILLAGE -> renderKonohaLandmarks(vpMatrix, rim, globalTime, outlineEnabled)
            ArenaId.VALLEY_OF_THE_END -> renderValleyLandmarks(vpMatrix, rim, globalTime, outlineEnabled)
            ArenaId.FOREST_OF_DEATH, ArenaId.FOREST_ARENA -> renderForestLandmarks(vpMatrix, rim, outlineEnabled)
            ArenaId.HIDDEN_SAND -> renderSandLandmarks(vpMatrix, rim, outlineEnabled)
            ArenaId.ROCKY_BATTLEFIELD, ArenaId.MOUNTAIN_BATTLEFIELD -> renderMountainLandmarks(vpMatrix, rim, outlineEnabled)
            ArenaId.TRAINING_FIELD -> renderForestLandmarks(vpMatrix, rim, outlineEnabled)
        }

        // Render intact destructible props (showing crack tilt when damaged)
        for (p in props) {
            if (p.isDestroyed) continue
            val dmgRatio = 1f - (p.hp / p.maxHp)
            val wobble = if (dmgRatio > 0.35f) dmgRatio * 10f else 0f
            val col = Math3D.hexToRgba(p.colorHex)
            when (p.kind) {
                PropKind.PILLAR -> {
                    meshRenderer.drawPart(
                        vpMatrix, identity, p.x, p.height * 0.5f, p.z, wobble, 0f, wobble * 0.5f,
                        p.radius * 1.1f, p.height, p.radius * 1.1f,
                        meshes.cylinder, col, rim, 0f, outlineEnabled
                    )
                    meshRenderer.drawPart(
                        vpMatrix, identity, p.x, p.height + 0.15f, p.z, wobble, 0f, 0f,
                        p.radius * 1.35f, 0.3f, p.radius * 1.35f,
                        meshes.cube, accentCol, rim, 0f, outlineEnabled
                    )
                }
                PropKind.TRAINING_POST -> {
                    meshRenderer.drawPart(
                        vpMatrix, identity, p.x, p.height * 0.5f, p.z, wobble, 0f, -wobble,
                        0.55f, p.height, 0.55f,
                        meshes.cylinder, col, rim, 0f, outlineEnabled
                    )
                }
                PropKind.CRATE -> {
                    meshRenderer.drawPart(
                        vpMatrix, identity, p.x, p.height * 0.5f, p.z, 0f, 18f, wobble,
                        p.radius * 1.3f, p.height, p.radius * 1.3f,
                        meshes.cube, col, rim, 0f, outlineEnabled
                    )
                }
                PropKind.BOULDER -> {
                    meshRenderer.drawPart(
                        vpMatrix, identity, p.x, p.height * 0.45f, p.z, wobble, 0f, 0f,
                        p.radius * 1.7f, p.height * 1.2f, p.radius * 1.5f,
                        meshes.sphere, col, rim, 0f, outlineEnabled
                    )
                }
            }
        }
    }

    private fun renderKonohaLandmarks(vpMatrix: FloatArray, rim: FloatArray, globalTime: Float, outline: Boolean) {
        val wallCol = floatArrayOf(0.88f, 0.84f, 0.74f, 1f)
        val roofCol = floatArrayOf(0.75f, 0.24f, 0.18f, 1f)
        val woodCol = floatArrayOf(0.42f, 0.27f, 0.17f, 1f)
        val leafCol = floatArrayOf(0.18f, 0.62f, 0.32f, 1f)
        val cliffCol = floatArrayOf(0.44f, 0.36f, 0.30f, 1f)

        // Hokage Cliff Monument backdrop
        meshRenderer.drawPart(vpMatrix, identity, 0f, 6.5f, -26f, 0f, 0f, 0f, 36f, 14f, 8f, meshes.cube, cliffCol, rim, 0f, outline)
        // Carved Hokage faces
        for (i in -2..2) {
            meshRenderer.drawPart(vpMatrix, identity, i * 5.2f, 8.2f, -21.7f, 0f, 0f, 0f, 2.8f, 3.6f, 1.4f, meshes.cube, floatArrayOf(0.55f, 0.46f, 0.38f, 1f), rim, 0f, outline)
        }

        // Hokage Tower Residence
        meshRenderer.drawPart(vpMatrix, identity, 0f, 3.5f, -18.5f, 0f, 0f, 0f, 6.5f, 7f, 6.5f, meshes.cylinder, roofCol, rim, 0f, outline)
        meshRenderer.drawPart(vpMatrix, identity, 0f, 7.6f, -18.5f, 0f, 0f, 0f, 7.4f, 1.6f, 7.4f, meshes.cone, floatArrayOf(0.18f, 0.22f, 0.32f, 1f), rim, 0f, outline)

        // Traditional Konoha buildings on sides
        val positions = listOf(-17f to -12f, 17f to -12f, -18f to 4f, 18f to 4f, -15f to 16f, 15f to 16f)
        for ((bx, bz) in positions) {
            meshRenderer.drawPart(vpMatrix, identity, bx, 2.2f, bz, 0f, 0f, 0f, 5.2f, 4.4f, 4.8f, meshes.cube, wallCol, rim, 0f, outline)
            meshRenderer.drawPart(vpMatrix, identity, bx, 5.2f, bz, 0f, 45f, 0f, 6.6f, 2.2f, 6.6f, meshes.cone, roofCol, rim, 0f, outline)
        }

        // Konoha Leaf Trees
        val trees = listOf(-12f to -15f, 12f to -15f, -14f to -2f, 14f to -2f, -12f to 12f, 12f to 12f)
        for ((tx, tz) in trees) {
            meshRenderer.drawPart(vpMatrix, identity, tx, 1.5f, tz, 0f, 0f, 0f, 0.65f, 3.0f, 0.65f, meshes.cylinder, woodCol, rim, 0f, outline)
            val sway = sin(globalTime * 1.4f + tx) * 3f
            meshRenderer.drawPart(vpMatrix, identity, tx, 3.6f, tz, sway, 0f, 0f, 2.8f, 2.4f, 2.8f, meshes.sphere, leafCol, rim, 0f, outline)
        }
    }

    private fun renderValleyLandmarks(vpMatrix: FloatArray, rim: FloatArray, globalTime: Float, outline: Boolean) {
        val stoneCol = floatArrayOf(0.45f, 0.49f, 0.56f, 1f)
        val waterCol = floatArrayOf(0.15f, 0.65f, 0.95f, 0.85f)
        // Twin Giant Statues facing each other across the river
        meshRenderer.drawPart(vpMatrix, identity, -16f, 6.5f, -14f, 0f, 45f, 0f, 4.2f, 13f, 4.2f, meshes.cube, stoneCol, rim, 0f, outline)
        meshRenderer.drawPart(vpMatrix, identity, -16f, 14f, -14f, 0f, 45f, 0f, 2.8f, 2.8f, 2.8f, meshes.sphere, stoneCol, rim, 0f, outline)
        meshRenderer.drawPart(vpMatrix, identity, 16f, 6.5f, -14f, 0f, -45f, 0f, 4.2f, 13f, 4.2f, meshes.cube, stoneCol, rim, 0f, outline)
        meshRenderer.drawPart(vpMatrix, identity, 16f, 14f, -14f, 0f, -45f, 0f, 2.8f, 2.8f, 2.8f, meshes.sphere, stoneCol, rim, 0f, outline)
        // Waterfall shimmer
        val shimmer = 0.25f + sin(globalTime * 6f) * 0.1f
        meshRenderer.drawPart(vpMatrix, identity, 0f, 6f, -20f, 0f, 0f, 0f, 12f, 13f, 1.5f, meshes.cube, waterCol, rim, shimmer, false)
    }

    private fun renderForestLandmarks(vpMatrix: FloatArray, rim: FloatArray, outline: Boolean) {
        val trunk = floatArrayOf(0.32f, 0.22f, 0.15f, 1f)
        val canopy = floatArrayOf(0.12f, 0.42f, 0.22f, 1f)
        for (i in 0 until 10) {
            val ang = i * 36.0
            val r = 18.5f
            val tx = (cos(Math.toRadians(ang)) * r).toFloat()
            val tz = (sin(Math.toRadians(ang)) * r).toFloat()
            meshRenderer.drawPart(vpMatrix, identity, tx, 4.5f, tz, 0f, 0f, 0f, 1.8f, 9f, 1.8f, meshes.cylinder, trunk, rim, 0f, outline)
            meshRenderer.drawPart(vpMatrix, identity, tx, 9.5f, tz, 0f, 0f, 0f, 5.5f, 4.2f, 5.5f, meshes.sphere, canopy, rim, 0f, outline)
        }
    }

    private fun renderSandLandmarks(vpMatrix: FloatArray, rim: FloatArray, outline: Boolean) {
        val sandStone = floatArrayOf(0.80f, 0.63f, 0.40f, 1f)
        for (i in 0 until 8) {
            val ang = i * 45.0
            val r = 18.5f
            val sx = (cos(Math.toRadians(ang)) * r).toFloat()
            val sz = (sin(Math.toRadians(ang)) * r).toFloat()
            meshRenderer.drawPart(vpMatrix, identity, sx, 3.2f, sz, 0f, (i * 45f), 0f, 3.8f, 6.4f, 3.8f, meshes.cone, sandStone, rim, 0f, outline)
        }
    }

    private fun renderMountainLandmarks(vpMatrix: FloatArray, rim: FloatArray, outline: Boolean) {
        val rock = floatArrayOf(0.38f, 0.32f, 0.36f, 1f)
        for (i in 0 until 8) {
            val ang = i * 45.0
            val r = 19.5f
            val rx = (cos(Math.toRadians(ang)) * r).toFloat()
            val rz = (sin(Math.toRadians(ang)) * r).toFloat()
            meshRenderer.drawPart(vpMatrix, identity, rx, 4.5f, rz, 0f, (i * 30f), 0f, 5.5f, 9.5f, 5.5f, meshes.cone, rock, rim, 0f, outline)
        }
    }
}
