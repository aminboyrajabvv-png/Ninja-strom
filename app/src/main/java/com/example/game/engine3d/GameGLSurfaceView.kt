package com.example.game.engine3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import com.example.game.combat.CombatSimulation
import com.example.game.data.ShinobiCatalog
import com.example.game.model.*
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class Scene3DMode {
    INTRO_CINEMATIC,
    KONOHA_HUB,
    PREVIEW_PEDESTAL,
    BATTLE
}

class GameGLRenderer(
    private val onHudSnapshot: ((com.example.game.combat.CombatHudSnapshot) -> Unit)? = null
) : GLSurfaceView.Renderer {

    private lateinit var shader: ToonShaderProgram
    private lateinit var meshes: MeshLibrary
    private lateinit var shinobiRenderer: ShinobiMeshRenderer
    private lateinit var arenaRenderer: ArenaRenderer

    @Volatile var sceneMode: Scene3DMode = Scene3DMode.KONOHA_HUB
    @Volatile var graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH
    @Volatile var targetFps: TargetFps = TargetFps.FPS_60

    // Preview / Hub character state
    @Volatile var hubShinobi: ShinobiDef = ShinobiCatalog.allShinobi.first()
    @Volatile var hubSkin: SkinDef = hubShinobi.skins.first()
    @Volatile var hubWeapon: WeaponDef? = ShinobiCatalog.weapons.first()
    @Volatile var hubJoyX: Float = 0f
    @Volatile var hubJoyZ: Float = 0f
    @Volatile var cameraOrbitYaw: Float = 25f
    @Volatile var cameraOrbitPitch: Float = 20f

    private var hubX = 0f
    private var hubY = 0f
    private var hubZ = 2.5f
    private var hubYaw = 0f
    private var hubAction = FighterAction.IDLE

    // Combat simulation
    @Volatile var combatSim: CombatSimulation? = null
        set(value) {
            field = value
            if (value != null && ::arenaRenderer.isInitialized) {
                value.initArena(arenaRenderer)
            }
        }

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val identity = FloatArray(16).apply { Math3D.setIdentity(this) }

    private var globalTime = 0f
    private var lastFrameNs = System.nanoTime()
    private var hudEmitAccum = 0f
    private val hubProps = mutableListOf<DestructibleProp>()
    private val npcList = listOf("kakashi", "sakura", "shikamaru")

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        shader = ToonShaderProgram()
        meshes = MeshLibrary()
        shinobiRenderer = ShinobiMeshRenderer(shader, meshes)
        arenaRenderer = ArenaRenderer(shinobiRenderer, meshes)
        hubProps.clear()
        hubProps.addAll(arenaRenderer.createPropsForArena(ArenaId.KONOHA_VILLAGE))
        combatSim?.initArena(arenaRenderer)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = if (height > 0) width.toFloat() / height.toFloat() else 1.77f
        Math3D.perspective(projMatrix, 50f, aspect, 0.25f, 140f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val rawDt = ((now - lastFrameNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        val minFrameNs = 1_000_000_000L / targetFps.hz
        val elapsedNs = now - lastFrameNs
        if (elapsedNs < minFrameNs) {
            val sleepMs = (minFrameNs - elapsedNs) / 1_000_000L
            if (sleepMs > 1L) runCatching { Thread.sleep(sleepMs) }
        }
        lastFrameNs = System.nanoTime()
        globalTime += rawDt

        val sim = combatSim
        val activeArena = when (sceneMode) {
            Scene3DMode.BATTLE -> {
                val arena = ArenaId.KONOHA_VILLAGE
                arena
            }
            else -> ArenaId.KONOHA_VILLAGE
        }

        val skyColor = if (sceneMode == Scene3DMode.BATTLE && sim != null) {
            if (sim.cinematicTimer > 0f) floatArrayOf(0.04f, 0.02f, 0.10f, 1f)
            else Math3D.hexToRgba(ArenaId.KONOHA_VILLAGE.skyBottomHex)
        } else {
            Math3D.hexToRgba(activeArena.skyBottomHex)
        }

        if (sceneMode == Scene3DMode.BATTLE && sim != null) {
            // Use selected battle arena sky
            val arenaSky = if (sim.cinematicTimer > 0f) {
                floatArrayOf(0.03f, 0.02f, 0.08f, 1f)
            } else {
                Math3D.hexToRgba(currentBattleArenaId.skyBottomHex)
            }
            GLES20.glClearColor(arenaSky[0], arenaSky[1], arenaSky[2], 1f)
        } else {
            GLES20.glClearColor(skyColor[0], skyColor[1], skyColor[2], 1f)
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        when (sceneMode) {
            Scene3DMode.INTRO_CINEMATIC -> renderIntro(rawDt)
            Scene3DMode.KONOHA_HUB -> renderKonohaHub(rawDt)
            Scene3DMode.PREVIEW_PEDESTAL -> renderPreviewPedestal()
            Scene3DMode.BATTLE -> renderBattle(rawDt)
        }
    }

    @Volatile var currentBattleArenaId: ArenaId = ArenaId.KONOHA_VILLAGE

    private fun setupCameraAndLight(eyeX: Float, eyeY: Float, eyeZ: Float, cx: Float, cy: Float, cz: Float) {
        Math3D.lookAt(viewMatrix, eyeX, eyeY, eyeZ, cx, cy, cz)
        Math3D.multiplyMM(vpMatrix, projMatrix, viewMatrix)
        GLES20.glUseProgram(shader.programId)
        GLES20.glUniform3f(shader.uLightDirLoc, 0.48f, 0.82f, 0.35f)
        GLES20.glUniform3f(shader.uCameraPosLoc, eyeX, eyeY, eyeZ)
    }

    private fun renderIntro(dt: Float) {
        val panAngle = globalTime * 14f
        val rad = Math.toRadians(panAngle.toDouble())
        val eyeX = sin(rad).toFloat() * 14f
        val eyeZ = cos(rad).toFloat() * 14f + 4f
        val eyeY = 6.2f + sin(globalTime * 0.7f) * 1.2f
        setupCameraAndLight(eyeX, eyeY, eyeZ, 0f, 3.0f, -10f)

        val outline = graphicsQuality.outlineEnabled
        arenaRenderer.renderArena(vpMatrix, ArenaId.KONOHA_VILLAGE, hubProps, emptyList(), globalTime, outline)

        // Render patrol shinobi in village
        npcList.forEachIndexed { idx, id ->
            val def = ShinobiCatalog.getShinobi(id)
            val ang = globalTime * 22f + idx * 120f
            val nx = cos(Math.toRadians(ang.toDouble())).toFloat() * (4.5f + idx * 1.5f)
            val nz = sin(Math.toRadians(ang.toDouble())).toFloat() * (4.5f + idx * 1.5f)
            shinobiRenderer.renderShinobi(
                vpMatrix,
                FighterRenderState(def, def.skins.first(), null, nx, 0f, nz, -ang, FighterAction.RUN, globalTime, false, false, false),
                globalTime, outline
            )
        }
    }

    private fun renderKonohaHub(dt: Float) {
        val mag = kotlin.math.sqrt(hubJoyX * hubJoyX + hubJoyZ * hubJoyZ)
        if (mag > 0.1f) {
            val yawRad = Math.toRadians(cameraOrbitYaw.toDouble())
            val fwdX = -sin(yawRad).toFloat()
            val fwdZ = -cos(yawRad).toFloat()
            val rightX = cos(yawRad).toFloat()
            val rightZ = -sin(yawRad).toFloat()

            val moveX = rightX * hubJoyX - fwdX * hubJoyZ
            val moveZ = rightZ * hubJoyX - fwdZ * hubJoyZ
            val spd = hubShinobi.baseSpeed * 0.85f
            hubX = (hubX + moveX * spd * dt).coerceIn(-15f, 15f)
            hubZ = (hubZ + moveZ * spd * dt).coerceIn(-15f, 15f)
            hubYaw = Math.toDegrees(kotlin.math.atan2(moveX.toDouble(), moveZ.toDouble())).toFloat()
            hubAction = if (mag > 0.55f) FighterAction.RUN else FighterAction.WALK
        } else {
            hubAction = FighterAction.IDLE
        }

        val yawR = Math.toRadians(cameraOrbitYaw.toDouble())
        val pitchR = Math.toRadians(cameraOrbitPitch.coerceIn(10f, 52f).toDouble())
        val dist = 6.2f
        val eyeX = hubX + (sin(yawR) * cos(pitchR) * dist).toFloat()
        val eyeY = hubY + 1.6f + (sin(pitchR) * dist).toFloat()
        val eyeZ = hubZ + (cos(yawR) * cos(pitchR) * dist).toFloat()
        setupCameraAndLight(eyeX, eyeY, eyeZ, hubX, hubY + 1.2f, hubZ)

        val outline = graphicsQuality.outlineEnabled
        arenaRenderer.renderArena(vpMatrix, ArenaId.KONOHA_VILLAGE, hubProps, emptyList(), globalTime, outline)

        shinobiRenderer.renderShinobi(
            vpMatrix,
            FighterRenderState(hubShinobi, hubSkin, hubWeapon, hubX, hubY, hubZ, hubYaw, hubAction, globalTime, false, false, false),
            globalTime, outline
        )

        // Friendly Konoha NPCs standing/patrolling
        npcList.forEachIndexed { i, id ->
            val def = ShinobiCatalog.getShinobi(id)
            val px = -6f + i * 6f
            val pz = -9.5f
            shinobiRenderer.renderShinobi(
                vpMatrix,
                FighterRenderState(def, def.skins.first(), null, px, 0f, pz, 0f, FighterAction.IDLE, globalTime + i, false, false, false),
                globalTime + i, outline
            )
        }
    }

    private fun renderPreviewPedestal() {
        val rot = globalTime * 35f + cameraOrbitYaw
        setupCameraAndLight(0f, 1.8f, 3.8f, 0f, 1.05f, 0f)
        val outline = graphicsQuality.outlineEnabled
        // Glowing pedestal
        shinobiRenderer.drawPart(
            vpMatrix, identity, 0f, -0.1f, 0f, 0f, rot, 0f,
            2.1f, 0.2f, 2.1f, meshes.cylinder,
            floatArrayOf(0.10f, 0.16f, 0.30f, 1f), floatArrayOf(1f, 0.45f, 0.1f), 0.15f, false
        )
        shinobiRenderer.drawPart(
            vpMatrix, identity, 0f, 0.02f, 0f, 0f, -rot * 1.5f, 0f,
            1.25f, 0.08f, 1.25f, meshes.torus,
            floatArrayOf(1f, 0.42f, 0.10f, 0.9f), floatArrayOf(1f, 0.8f, 0.2f), 0.85f, false
        )
        shinobiRenderer.renderShinobi(
            vpMatrix,
            FighterRenderState(hubShinobi, hubSkin, hubWeapon, 0f, 0f, 0f, rot, FighterAction.IDLE, globalTime, false, false, false),
            globalTime, outline
        )
    }

    private fun renderBattle(dt: Float) {
        val sim = combatSim ?: return
        sim.step(dt)

        val p1 = sim.player
        val p2 = sim.opponent
        val outline = graphicsQuality.outlineEnabled

        // Dynamic Ultimate Storm 4 style 3D Combat Camera
        val shakeX = if (sim.screenShake > 0f) (Random.nextFloat() - 0.5f) * sim.screenShake * 0.5f else 0f
        val shakeY = if (sim.screenShake > 0f) (Random.nextFloat() - 0.5f) * sim.screenShake * 0.5f else 0f

        if (sim.cinematicTimer > 0f) {
            val caster = if (sim.cinematicCasterIsP1) p1 else p2
            val angle = globalTime * 95f
            val r = 2.9f
            val ex = caster.x + sin(Math.toRadians(angle.toDouble())).toFloat() * r
            val ez = caster.z + cos(Math.toRadians(angle.toDouble())).toFloat() * r
            setupCameraAndLight(ex, caster.y + 1.55f, ez, caster.x, caster.y + 1.25f, caster.z)
        } else {
            // Over-the-shoulder / side-angle dynamic fighter framing
            val midX = (p1.x * 0.58f + p2.x * 0.42f)
            val midZ = (p1.z * 0.58f + p2.z * 0.42f)
            val midY = ((p1.y + p2.y) * 0.4f) + 1.2f
            val sep = Math3D.distXZ(p1.x, p1.z, p2.x, p2.z)
            val camDist = (6.8f + sep * 0.48f).coerceIn(6.8f, 15.5f)
            val dx = p2.x - p1.x
            val dz = p2.z - p1.z
            val len = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
            // Perpendicular offset so both fighters stay clearly visible in 3D space
            val perpX = -dz / len
            val perpZ = dx / len
            val backX = -dx / len
            val backZ = -dz / len

            val eyeX = midX + (perpX * 0.78f + backX * 0.42f) * camDist + shakeX
            val eyeZ = midZ + (perpZ * 0.78f + backZ * 0.42f) * camDist
            val eyeY = (3.3f + sep * 0.18f).coerceIn(3.3f, 6.2f) + shakeY
            setupCameraAndLight(eyeX, eyeY, eyeZ, midX, midY, midZ)
        }

        arenaRenderer.renderArena(vpMatrix, currentBattleArenaId, sim.props, sim.craters, globalTime, outline)

        // Render fighters
        shinobiRenderer.renderShinobi(vpMatrix, p1.toRenderState(), globalTime, outline)
        shinobiRenderer.renderShinobi(vpMatrix, p2.toRenderState(), globalTime, outline)

        // Render Substitution Wooden Logs
        for (log in sim.logs) {
            shinobiRenderer.drawPart(
                vpMatrix, identity, log.x, log.y, log.z, 90f, 30f, 0f,
                0.38f, 0.95f, 0.38f, meshes.cylinder,
                floatArrayOf(0.45f, 0.28f, 0.15f, 1f), floatArrayOf(0.8f, 0.6f, 0.4f), 0f, outline
            )
        }

        // Render active Jutsus (Orbs, Clones, Blast Rings, Beams)
        val rim = floatArrayOf(1f, 1f, 1f)
        for (eff in sim.activeEffects) {
            val c1 = Math3D.hexToRgba(eff.jutsu.primaryColorHex, 0.88f)
            val c2 = Math3D.hexToRgba(eff.jutsu.secondaryColorHex, 0.75f)
            val pulse = 1f + sin(globalTime * 24f) * 0.15f
            when (eff.jutsu.type) {
                JutsuType.PROJECTILE, JutsuType.DASH_STRIKE -> {
                    shinobiRenderer.drawPart(
                        vpMatrix, identity, eff.x, eff.y, eff.z, 0f, globalTime * 360f, 0f,
                        eff.radius * pulse, eff.radius * pulse, eff.radius * pulse,
                        meshes.sphere, c1, rim, 0.95f, false
                    )
                    shinobiRenderer.drawPart(
                        vpMatrix, identity, eff.x, eff.y, eff.z, 45f, -globalTime * 540f, 30f,
                        eff.radius * 1.4f, eff.radius * 0.25f, eff.radius * 1.4f,
                        meshes.torus, c2, rim, 0.95f, false
                    )
                }
                JutsuType.CLONE_SWARM -> {
                    val caster = if (eff.ownerIsPlayer) p1 else p2
                    for (cIdx in -1..1) {
                        val ox = eff.x + cIdx * 1.1f
                        shinobiRenderer.renderShinobi(
                            vpMatrix,
                            caster.toRenderState().copy(x = ox, y = 0f, z = eff.z, action = FighterAction.RUN, alpha = 0.75f),
                            globalTime + cIdx, false
                        )
                    }
                }
                JutsuType.AREA_BLAST, JutsuType.DEFENSE_COUNTER, JutsuType.BEAM_BARRAGE -> {
                    val expand = (1f - (eff.life / eff.maxLife)).coerceIn(0.2f, 1.3f)
                    shinobiRenderer.drawPart(
                        vpMatrix, identity, eff.x, eff.y, eff.z, 0f, globalTime * 240f, 0f,
                        eff.radius * expand, eff.radius * expand * 0.75f, eff.radius * expand,
                        meshes.sphere, floatArrayOf(c1[0], c1[1], c1[2], 0.45f), rim, 0.95f, false
                    )
                    shinobiRenderer.drawPart(
                        vpMatrix, identity, eff.x, 0.2f, eff.z, 0f, -globalTime * 300f, 0f,
                        eff.radius * expand * 1.25f, 0.35f, eff.radius * expand * 1.25f,
                        meshes.torus, c2, rim, 0.95f, false
                    )
                }
            }
        }

        // Render pooled 3D particles
        for (pt in sim.particles) {
            if (!pt.active) continue
            val a = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            val col = Math3D.hexToRgba(pt.colorHex, a)
            shinobiRenderer.drawPart(
                vpMatrix, identity, pt.x, pt.y, pt.z, 0f, 0f, 0f,
                pt.size, pt.size, pt.size, meshes.cube, col, rim, 0.85f, false
            )
        }

        hudEmitAccum += dt
        if (hudEmitAccum >= 0.05f) {
            hudEmitAccum = 0f
            onHudSnapshot?.invoke(sim.snapshot())
        }
    }
}

class GameGLSurfaceView(
    context: Context,
    val renderer: GameGLRenderer,
    private val allowOrbitDrag: Boolean = true
) : GLSurfaceView(context) {

    private var lastTouchX = 0f
    private var lastTouchY = 0f

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!allowOrbitDrag) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.x
                lastTouchY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - lastTouchX
                val dy = event.y - lastTouchY
                lastTouchX = event.x
                lastTouchY = event.y
                renderer.cameraOrbitYaw = (renderer.cameraOrbitYaw - dx * 0.35f) % 360f
                renderer.cameraOrbitPitch = (renderer.cameraOrbitPitch + dy * 0.25f).coerceIn(8f, 55f)
            }
        }
        return true
    }
}
