package com.example.game.engine3d

import android.opengl.GLES20
import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.sin

enum class FighterAction {
    IDLE,
    WALK,
    RUN,
    JUMP,
    DASH,
    ATTACK_1,
    ATTACK_2,
    ATTACK_3,
    HEAVY_ATTACK,
    GUARD,
    CHAKRA_CHARGE,
    JUTSU_CAST,
    ULTIMATE_CAST,
    AWAKENING_BURST,
    SUBSTITUTION,
    HIT_STUN,
    KNOCKDOWN,
    VICTORY,
    DEFEAT
}

data class FighterRenderState(
    val shinobi: ShinobiDef,
    val skin: SkinDef,
    val weapon: WeaponDef?,
    val x: Float,
    val y: Float,
    val z: Float,
    val yawDeg: Float,
    val action: FighterAction,
    val actionTime: Float,
    val isAwakened: Boolean,
    val isGuarding: Boolean,
    val isChargingChakra: Boolean,
    val scaleMultiplier: Float = 1f,
    val alpha: Float = 1f
)

class ShinobiMeshRenderer(
    private val shader: ToonShaderProgram,
    private val meshes: MeshLibrary
) {
    private val mvp = FloatArray(16)
    private val model = FloatArray(16)
    private val temp = FloatArray(16)
    private val part = FloatArray(16)

    fun drawPart(
        vpMatrix: FloatArray,
        parentMatrix: FloatArray,
        tx: Float, ty: Float, tz: Float,
        rx: Float, ry: Float, rz: Float,
        sx: Float, sy: Float, sz: Float,
        mesh: GpuMesh,
        rgba: FloatArray,
        rimRgb: FloatArray,
        emissive: Float = 0f,
        drawOutline: Boolean = true,
        outlineThickness: Float = 0.028f
    ) {
        Math3D.setIdentity(part)
        Math3D.translate(part, tx, ty, tz)
        Math3D.rotate(part, ry, 0f, 1f, 0f)
        Math3D.rotate(part, rx, 1f, 0f, 0f)
        Math3D.rotate(part, rz, 0f, 0f, 1f)
        Math3D.scale(part, sx, sy, sz)
        Math3D.multiplyMM(model, parentMatrix, part)
        Math3D.multiplyMM(mvp, vpMatrix, model)

        if (drawOutline && rgba[3] >= 0.99f) {
            GLES20.glUseProgram(shader.outlineProgramId)
            GLES20.glCullFace(GLES20.GL_FRONT)
            GLES20.glUniformMatrix4fv(shader.outlineMvpLoc, 1, false, mvp, 0)
            GLES20.glUniform1f(shader.outlineThicknessLoc, outlineThickness)
            GLES20.glUniform4f(shader.outlineColorLoc, 0.04f, 0.04f, 0.07f, 1f)
            mesh.draw(shader.outlinePosLoc, shader.outlineNormalLoc)
            GLES20.glCullFace(GLES20.GL_BACK)
        }

        GLES20.glUseProgram(shader.programId)
        GLES20.glUniformMatrix4fv(shader.uMvpLoc, 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(shader.uModelLoc, 1, false, model, 0)
        GLES20.glUniform4fv(shader.uColorLoc, 1, rgba, 0)
        GLES20.glUniform3fv(shader.uRimColorLoc, 1, rimRgb, 0)
        GLES20.glUniform1f(shader.uEmissiveLoc, emissive)
        mesh.draw(shader.aPosLoc, shader.aNormalLoc)
    }

    fun renderShinobi(
        vpMatrix: FloatArray,
        f: FighterRenderState,
        globalTime: Float,
        outlineEnabled: Boolean
    ) {
        val skin = f.skin
        val tunicColor = Math3D.hexToRgba(skin.tunicColorHex, f.alpha)
        val pantsColor = Math3D.hexToRgba(skin.pantsColorHex, f.alpha)
        val accentColor = Math3D.hexToRgba(skin.accentColorHex, f.alpha)
        val hairColor = Math3D.hexToRgba(skin.hairColorHex, f.alpha)
        val skinColor = Math3D.hexToRgba(skin.skinColorHex, f.alpha)
        val eyeColor = Math3D.hexToRgba(skin.eyeGlowHex, f.alpha)
        val headbandColor = Math3D.hexToRgba(skin.headbandColorHex, f.alpha)
        val cloakColor = Math3D.hexToRgba(if (skin.cloakColorHex != 0L) skin.cloakColorHex else skin.tunicColorHex, f.alpha)
        val awakenRgba = Math3D.hexToRgba(f.shinobi.awakeningColorHex, 0.42f)
        val rimRgb = if (f.isAwakened) {
            floatArrayOf(awakenRgba[0], awakenRgba[1], awakenRgba[2])
        } else {
            floatArrayOf(0.95f, 0.65f, 0.35f)
        }

        // Procedural skeletal pose angles
        var leanFwd = 0f
        var bobY = sin(globalTime * 3.5f) * 0.03f
        var lArmX = 18f; var rArmX = -18f
        var lArmZ = 14f; var rArmZ = -14f
        var lLegX = 0f; var rLegX = 0f
        var torsoYaw = 0f

        val t = f.actionTime
        when (f.action) {
            FighterAction.IDLE -> {
                bobY = sin(globalTime * 3.2f) * 0.028f
                lArmX = -32f + sin(globalTime * 3.2f) * 4f
                rArmX = -24f - sin(globalTime * 3.2f) * 4f
                lLegX = 10f; rLegX = -10f
            }
            FighterAction.WALK -> {
                val stride = sin(globalTime * 8.5f)
                bobY = abs(stride) * 0.05f
                leanFwd = 10f
                lLegX = stride * 28f
                rLegX = -stride * 28f
                lArmX = -stride * 22f
                rArmX = stride * 22f
            }
            FighterAction.RUN, FighterAction.DASH -> {
                // Classic forward-leaning shinobi sprint with arms swept back!
                val stride = sin(globalTime * 15f)
                leanFwd = if (f.action == FighterAction.DASH) 42f else 32f
                bobY = abs(stride) * 0.08f
                lLegX = stride * 48f
                rLegX = -stride * 48f
                lArmX = 68f + stride * 8f
                rArmX = 68f - stride * 8f
                lArmZ = 22f; rArmZ = -22f
            }
            FighterAction.JUMP -> {
                leanFwd = 14f
                lLegX = 28f; rLegX = -36f
                lArmX = -35f; rArmX = -35f
                lArmZ = 35f; rArmZ = -35f
            }
            FighterAction.ATTACK_1 -> {
                val p = (t / 0.25f).coerceIn(0f, 1f)
                torsoYaw = -35f * p
                rArmX = -95f * p; lArmX = 25f
                leanFwd = 16f * p
            }
            FighterAction.ATTACK_2 -> {
                val p = (t / 0.28f).coerceIn(0f, 1f)
                torsoYaw = 38f * p
                lArmX = -95f * p; rArmX = 25f
                leanFwd = 20f * p
            }
            FighterAction.ATTACK_3, FighterAction.HEAVY_ATTACK -> {
                val p = (t / 0.42f).coerceIn(0f, 1f)
                torsoYaw = p * 360f
                rLegX = -85f * sin(p * 3.14f)
                lArmX = -50f; rArmX = -50f
                lArmZ = 45f; rArmZ = -45f
            }
            FighterAction.GUARD -> {
                leanFwd = -6f
                lArmX = -75f; rArmX = -75f
                lArmZ = -32f; rArmZ = 32f
            }
            FighterAction.CHAKRA_CHARGE -> {
                bobY = -0.10f + sin(globalTime * 22f) * 0.02f
                lLegX = 22f; rLegX = -22f
                lArmX = -45f; rArmX = -45f
                lArmZ = 18f; rArmZ = -18f
            }
            FighterAction.JUTSU_CAST, FighterAction.ULTIMATE_CAST -> {
                val p = (t / 0.55f).coerceIn(0f, 1f)
                leanFwd = 15f * p
                rArmX = -90f; lArmX = -70f
                rArmZ = 12f; lArmZ = -12f
                bobY = if (f.action == FighterAction.ULTIMATE_CAST) 0.18f else 0.05f
            }
            FighterAction.AWAKENING_BURST -> {
                leanFwd = -18f
                lArmX = -125f; rArmX = -125f
                lArmZ = 48f; rArmZ = -48f
                bobY = 0.22f
            }
            FighterAction.HIT_STUN -> {
                leanFwd = -28f
                lArmX = -40f; rArmX = -40f
                lArmZ = 45f; rArmZ = -45f
            }
            FighterAction.KNOCKDOWN, FighterAction.DEFEAT -> {
                leanFwd = -82f
                bobY = -0.58f
                lArmZ = 55f; rArmZ = -55f
            }
            FighterAction.VICTORY -> {
                bobY = 0.04f
                rArmX = -145f
                lArmX = 15f
            }
            FighterAction.SUBSTITUTION -> {
                bobY = 0.25f
            }
        }

        // Root matrix
        val root = FloatArray(16)
        Math3D.setIdentity(root)
        Math3D.translate(root, f.x, f.y + bobY, f.z)
        Math3D.rotate(root, f.yawDeg + torsoYaw, 0f, 1f, 0f)
        Math3D.scale(root, f.scaleMultiplier, f.scaleMultiplier, f.scaleMultiplier)

        // Ground shadow disc
        if (f.y >= -0.05f) {
            val shadowRoot = FloatArray(16)
            Math3D.setIdentity(shadowRoot)
            Math3D.translate(shadowRoot, f.x, 0.02f, f.z)
            val shadowScale = (1.0f - (f.y * 0.15f)).coerceIn(0.45f, 1.0f) * f.scaleMultiplier
            drawPart(
                vpMatrix, shadowRoot, 0f, 0f, 0f, 0f, 0f, 0f,
                0.95f * shadowScale, 0.01f, 0.95f * shadowScale,
                meshes.cylinder, floatArrayOf(0.03f, 0.04f, 0.08f, 0.45f), rimRgb, 0f, false
            )
        }

        // Pelvis pivot (y ~ 0.88)
        val upperBody = FloatArray(16)
        Math3D.setIdentity(temp)
        Math3D.translate(temp, 0f, 0.88f, 0f)
        Math3D.rotate(temp, leanFwd, 1f, 0f, 0f)
        Math3D.multiplyMM(upperBody, root, temp)

        val emissiveGlow = if (f.isAwakened) 0.25f else 0f

        // Torso
        drawPart(vpMatrix, upperBody, 0f, 0.26f, 0f, 0f, 0f, 0f, 0.46f, 0.56f, 0.28f, meshes.cube, tunicColor, rimRgb, emissiveGlow, outlineEnabled)
        // Waist sash / belt
        drawPart(vpMatrix, upperBody, 0f, 0.02f, 0f, 0f, 0f, 0f, 0.48f, 0.12f, 0.30f, meshes.cube, accentColor, rimRgb, emissiveGlow, outlineEnabled)

        // Optional Akatsuki / Hokage / Legend Cloak
        if (skin.hasCloak) {
            drawPart(vpMatrix, upperBody, 0f, 0.08f, -0.14f, 10f, 0f, 0f, 0.56f, 0.92f, 0.14f, meshes.cube, cloakColor, rimRgb, emissiveGlow, outlineEnabled)
            // High anime collar
            drawPart(vpMatrix, upperBody, 0f, 0.56f, -0.06f, 0f, 0f, 0f, 0.44f, 0.18f, 0.28f, meshes.cylinder, accentColor, rimRgb, emissiveGlow, outlineEnabled)
        }

        // Head
        drawPart(vpMatrix, upperBody, 0f, 0.72f, 0f, 0f, 0f, 0f, 0.36f, 0.38f, 0.34f, meshes.sphere, skinColor, rimRgb, 0f, outlineEnabled)

        // Anime Eyes (glowing iris plates on face front +Z)
        val eyeEmissive = if (f.isAwakened) 0.95f else 0.55f
        drawPart(vpMatrix, upperBody, -0.08f, 0.73f, 0.155f, 0f, 0f, 0f, 0.065f, 0.038f, 0.03f, meshes.cube, eyeColor, rimRgb, eyeEmissive, false)
        drawPart(vpMatrix, upperBody, 0.08f, 0.73f, 0.155f, 0f, 0f, 0f, 0.065f, 0.038f, 0.03f, meshes.cube, eyeColor, rimRgb, eyeEmissive, false)

        // Headband (Forehead protector)
        if (f.shinobi.hasHeadband) {
            drawPart(vpMatrix, upperBody, 0f, 0.81f, 0.01f, 0f, 0f, 0f, 0.38f, 0.08f, 0.36f, meshes.cylinder, headbandColor, rimRgb, 0f, outlineEnabled)
            // Metal plate on forehead
            drawPart(vpMatrix, upperBody, 0f, 0.81f, 0.18f, 0f, 0f, 0f, 0.18f, 0.065f, 0.03f, meshes.cube, floatArrayOf(0.76f, 0.80f, 0.86f, f.alpha), rimRgb, 0.2f, false)
        }

        // Mask for Kakashi
        if (f.shinobi.hairStyle == HairStyle.MASKED_SPIKY) {
            drawPart(vpMatrix, upperBody, 0f, 0.65f, 0.04f, 0f, 0f, 0f, 0.34f, 0.18f, 0.32f, meshes.cylinder, pantsColor, rimRgb, 0f, outlineEnabled)
        }

        // Distinct Hair Styles
        renderHair(vpMatrix, upperBody, f.shinobi.hairStyle, hairColor, rimRgb, outlineEnabled)

        // Left Arm
        val lArmPivot = FloatArray(16)
        Math3D.setIdentity(temp)
        Math3D.translate(temp, -0.31f, 0.48f, 0f)
        Math3D.rotate(temp, lArmX, 1f, 0f, 0f)
        Math3D.rotate(temp, lArmZ, 0f, 0f, 1f)
        Math3D.multiplyMM(lArmPivot, upperBody, temp)
        drawPart(vpMatrix, lArmPivot, 0f, -0.22f, 0f, 0f, 0f, 0f, 0.14f, 0.48f, 0.14f, meshes.cylinder, tunicColor, rimRgb, emissiveGlow, outlineEnabled)
        drawPart(vpMatrix, lArmPivot, 0f, -0.46f, 0f, 0f, 0f, 0f, 0.12f, 0.12f, 0.12f, meshes.sphere, skinColor, rimRgb, 0f, outlineEnabled)

        // Right Arm + Equipped Weapon
        val rArmPivot = FloatArray(16)
        Math3D.setIdentity(temp)
        Math3D.translate(temp, 0.31f, 0.48f, 0f)
        Math3D.rotate(temp, rArmX, 1f, 0f, 0f)
        Math3D.rotate(temp, rArmZ, 0f, 0f, 1f)
        Math3D.multiplyMM(rArmPivot, upperBody, temp)
        drawPart(vpMatrix, rArmPivot, 0f, -0.22f, 0f, 0f, 0f, 0f, 0.14f, 0.48f, 0.14f, meshes.cylinder, tunicColor, rimRgb, emissiveGlow, outlineEnabled)
        drawPart(vpMatrix, rArmPivot, 0f, -0.46f, 0f, 0f, 0f, 0f, 0.12f, 0.12f, 0.12f, meshes.sphere, skinColor, rimRgb, 0f, outlineEnabled)

        f.weapon?.let { w ->
            val wCol = Math3D.hexToRgba(w.colorHex, f.alpha)
            val isLong = w.style in listOf("BLADE", "GREATSWORD", "SAMEHADA")
            val bladeLen = when (w.style) {
                "GREATSWORD", "SAMEHADA" -> 0.85f
                "BLADE" -> 0.55f
                else -> 0.30f
            }
            val bladeWidth = if (w.style == "GREATSWORD" || w.style == "SAMEHADA") 0.13f else 0.055f
            drawPart(
                vpMatrix, rArmPivot, 0f, -0.50f, bladeLen * 0.45f,
                90f, 0f, 0f,
                bladeWidth, bladeLen, if (isLong) 0.04f else 0.05f,
                meshes.cone, wCol, rimRgb, 0.3f, false
            )
        }

        // Legs (attached to root pelvis)
        val lLegPivot = FloatArray(16)
        Math3D.setIdentity(temp)
        Math3D.translate(temp, -0.14f, 0.84f, 0f)
        Math3D.rotate(temp, lLegX, 1f, 0f, 0f)
        Math3D.multiplyMM(lLegPivot, root, temp)
        drawPart(vpMatrix, lLegPivot, 0f, -0.38f, 0f, 0f, 0f, 0f, 0.17f, 0.72f, 0.17f, meshes.cylinder, pantsColor, rimRgb, 0f, outlineEnabled)
        drawPart(vpMatrix, lLegPivot, 0f, -0.78f, 0.05f, 0f, 0f, 0f, 0.17f, 0.12f, 0.28f, meshes.cube, accentColor, rimRgb, 0f, outlineEnabled)

        val rLegPivot = FloatArray(16)
        Math3D.setIdentity(temp)
        Math3D.translate(temp, 0.14f, 0.84f, 0f)
        Math3D.rotate(temp, rLegX, 1f, 0f, 0f)
        Math3D.multiplyMM(rLegPivot, root, temp)
        drawPart(vpMatrix, rLegPivot, 0f, -0.38f, 0f, 0f, 0f, 0f, 0.17f, 0.72f, 0.17f, meshes.cylinder, pantsColor, rimRgb, 0f, outlineEnabled)
        drawPart(vpMatrix, rLegPivot, 0f, -0.78f, 0.05f, 0f, 0f, 0f, 0.17f, 0.12f, 0.28f, meshes.cube, accentColor, rimRgb, 0f, outlineEnabled)

        // Guard Shield Dome
        if (f.isGuarding) {
            drawPart(
                vpMatrix, root, 0f, 1.0f, 0.15f, 0f, globalTime * 90f, 0f,
                1.45f, 1.65f, 1.45f,
                meshes.sphere, floatArrayOf(0.1f, 0.85f, 1.0f, 0.28f),
                floatArrayOf(0.2f, 0.9f, 1f), 0.75f, false
            )
        }

        // Chakra Charge / Awakening Aura
        if (f.isChargingChakra || f.isAwakened) {
            val auraColor = if (f.isAwakened) awakenRgba else floatArrayOf(0.05f, 0.78f, 1.0f, 0.35f)
            val pulse = 1f + sin(globalTime * 14f) * 0.12f
            drawPart(
                vpMatrix, root, 0f, 0.12f, 0f, 0f, globalTime * 180f, 0f,
                1.15f * pulse, 0.22f, 1.15f * pulse,
                meshes.torus, auraColor, rimRgb, 0.85f, false
            )
            drawPart(
                vpMatrix, root, 0f, 0.95f, 0f, 0f, -globalTime * 120f, 0f,
                1.05f * pulse, 1.95f, 1.05f * pulse,
                meshes.cylinder, floatArrayOf(auraColor[0], auraColor[1], auraColor[2], 0.20f),
                rimRgb, 0.9f, false
            )
            if (f.isAwakened) {
                // Wing / Susanoo / Tail spectral blades behind back
                drawPart(vpMatrix, upperBody, -0.45f, 0.45f, -0.25f, -20f, 0f, 35f, 0.18f, 1.1f, 0.45f, meshes.cone, auraColor, rimRgb, 0.85f, false)
                drawPart(vpMatrix, upperBody, 0.45f, 0.45f, -0.25f, -20f, 0f, -35f, 0.18f, 1.1f, 0.45f, meshes.cone, auraColor, rimRgb, 0.85f, false)
            }
        }
    }

    private fun renderHair(
        vpMatrix: FloatArray,
        upperBody: FloatArray,
        style: HairStyle,
        hairColor: FloatArray,
        rimRgb: FloatArray,
        outline: Boolean
    ) {
        when (style) {
            HairStyle.SPIKY, HairStyle.MASKED_SPIKY -> {
                val tilt = if (style == HairStyle.MASKED_SPIKY) -25f else 0f
                drawPart(vpMatrix, upperBody, 0f, 0.95f, -0.02f, -15f + tilt, 0f, 0f, 0.26f, 0.30f, 0.26f, meshes.cone, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, -0.15f, 0.91f, -0.04f, -10f, 0f, 35f, 0.20f, 0.28f, 0.20f, meshes.cone, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, 0.15f, 0.91f, -0.04f, -10f, 0f, -35f, 0.20f, 0.28f, 0.20f, meshes.cone, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, 0f, 0.86f, -0.16f, -55f, 0f, 0f, 0.28f, 0.28f, 0.22f, meshes.cone, hairColor, rimRgb, 0f, outline)
            }
            HairStyle.DUCKBUTT -> {
                drawPart(vpMatrix, upperBody, 0f, 0.92f, -0.10f, -45f, 0f, 0f, 0.30f, 0.36f, 0.28f, meshes.cone, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, -0.14f, 0.72f, 0.08f, 15f, 0f, 12f, 0.10f, 0.28f, 0.12f, meshes.cone, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, 0.14f, 0.72f, 0.08f, 15f, 0f, -12f, 0.10f, 0.28f, 0.12f, meshes.cone, hairColor, rimRgb, 0f, outline)
            }
            HairStyle.SHORT_BOB, HairStyle.SLICK_BACK -> {
                drawPart(vpMatrix, upperBody, 0f, 0.84f, -0.04f, 0f, 0f, 0f, 0.40f, 0.26f, 0.38f, meshes.sphere, hairColor, rimRgb, 0f, outline)
            }
            HairStyle.LONG_STRAIGHT -> {
                drawPart(vpMatrix, upperBody, 0f, 0.84f, -0.04f, 0f, 0f, 0f, 0.40f, 0.26f, 0.38f, meshes.sphere, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, 0f, 0.46f, -0.17f, 6f, 0f, 0f, 0.36f, 0.62f, 0.12f, meshes.cube, hairColor, rimRgb, 0f, outline)
            }
            HairStyle.WILD_MANE -> {
                drawPart(vpMatrix, upperBody, 0f, 0.88f, -0.08f, -15f, 0f, 0f, 0.46f, 0.36f, 0.42f, meshes.sphere, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, 0f, 0.45f, -0.22f, 12f, 0f, 0f, 0.48f, 0.68f, 0.20f, meshes.cone, hairColor, rimRgb, 0f, outline)
            }
            HairStyle.PONYTAIL -> {
                drawPart(vpMatrix, upperBody, 0f, 0.86f, -0.02f, 0f, 0f, 0f, 0.38f, 0.24f, 0.36f, meshes.sphere, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, 0f, 0.88f, -0.22f, -55f, 0f, 0f, 0.16f, 0.42f, 0.16f, meshes.cone, hairColor, rimRgb, 0f, outline)
            }
            HairStyle.CROWN_HORNS -> {
                drawPart(vpMatrix, upperBody, 0f, 0.84f, -0.04f, 0f, 0f, 0f, 0.40f, 0.26f, 0.38f, meshes.sphere, hairColor, rimRgb, 0f, outline)
                drawPart(vpMatrix, upperBody, -0.12f, 0.99f, 0.05f, 12f, 0f, 18f, 0.08f, 0.26f, 0.08f, meshes.cone, floatArrayOf(0.95f, 0.95f, 1f, 1f), rimRgb, 0.2f, outline)
                drawPart(vpMatrix, upperBody, 0.12f, 0.99f, 0.05f, 12f, 0f, -18f, 0.08f, 0.26f, 0.08f, meshes.cone, floatArrayOf(0.95f, 0.95f, 1f, 1f), rimRgb, 0.2f, outline)
            }
            HairStyle.HOOD_CLOAK -> {
                drawPart(vpMatrix, upperBody, 0f, 0.78f, -0.02f, 0f, 0f, 0f, 0.44f, 0.44f, 0.42f, meshes.sphere, hairColor, rimRgb, 0f, outline)
            }
        }
    }
}
