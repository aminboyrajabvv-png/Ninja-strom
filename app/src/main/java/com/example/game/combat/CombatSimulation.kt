package com.example.game.combat

import com.example.game.audio.SfxType
import com.example.game.audio.ShinobiAudioEngine
import com.example.game.data.ShinobiCatalog
import com.example.game.engine3d.*
import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class FighterEntity(
    val isPlayer: Boolean,
    val shinobi: ShinobiDef,
    val skin: SkinDef,
    val weapon: WeaponDef?,
    val stats: CombatStats,
    var x: Float,
    var y: Float = 0f,
    var z: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var yawDeg: Float = 0f,
    var hp: Float = stats.maxHp,
    var chakra: Float = stats.maxChakra,
    var awakeningGauge: Float = 0f,
    var isAwakened: Boolean = false,
    var awakeningTimer: Float = 0f,
    var action: FighterAction = FighterAction.IDLE,
    var actionTimer: Float = 0f,
    var actionDuration: Float = 0f,
    var comboStep: Int = 0,
    var hitConnectedInSwing: Boolean = false,
    var isGuarding: Boolean = false,
    var isChargingChakra: Boolean = false,
    var subCooldown: Float = 0f,
    var jutsuCooldowns: FloatArray = FloatArray(5),
    var comboCounter: Int = 0,
    var comboResetTimer: Float = 0f,
    var aiThinkTimer: Float = 0f,
    var aiTargetMoveX: Float = 0f,
    var aiTargetMoveZ: Float = 0f,
    var hitFlashTimer: Float = 0f
) {
    fun toRenderState(): FighterRenderState = FighterRenderState(
        shinobi = shinobi,
        skin = skin,
        weapon = weapon,
        x = x,
        y = y,
        z = z,
        yawDeg = yawDeg,
        action = action,
        actionTime = actionTimer,
        isAwakened = isAwakened,
        isGuarding = isGuarding,
        isChargingChakra = isChargingChakra,
        scaleMultiplier = if (isAwakened && shinobi.id == "choji") 1.25f else if (isAwakened) 1.08f else 1f,
        alpha = if (hitFlashTimer > 0f && ((hitFlashTimer * 25).toInt() % 2 == 0)) 0.65f else 1f
    )
}

data class ActiveJutsuEffect(
    val ownerIsPlayer: Boolean,
    val jutsu: JutsuDef,
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vz: Float,
    var life: Float,
    var maxLife: Float,
    var radius: Float,
    var hasHit: Boolean = false,
    var cloneCount: Int = 0
)

data class Particle3D(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var life: Float = 0f,
    var maxLife: Float = 1f,
    var size: Float = 0.2f,
    var colorHex: Long = 0xFFFFFFFF
)

data class SubstitutionLog(
    var x: Float,
    var y: Float,
    var z: Float,
    var life: Float
)

data class CombatHudSnapshot(
    val p1Name: String = "",
    val p1Hp: Float = 1000f,
    val p1MaxHp: Float = 1000f,
    val p1Chakra: Float = 100f,
    val p1MaxChakra: Float = 100f,
    val p1Awakening: Float = 0f,
    val p1Awakened: Boolean = false,
    val p1Combo: Int = 0,
    val p1SubCooldown: Float = 0f,
    val p1JutsuCooldowns: List<Float> = listOf(0f, 0f, 0f, 0f),
    val p1UltimateCooldown: Float = 0f,
    val p2Name: String = "",
    val p2Hp: Float = 1000f,
    val p2MaxHp: Float = 1000f,
    val p2Chakra: Float = 100f,
    val p2MaxChakra: Float = 100f,
    val p2Awakened: Boolean = false,
    val p2Combo: Int = 0,
    val elapsedSec: Int = 0,
    val cinematicActive: Boolean = false,
    val cinematicTitle: String = "",
    val bannerMessage: String = "",
    val practiceStepsCompleted: Set<String> = emptySet(),
    val battleEnded: Boolean = false,
    val playerWon: Boolean = false
)

class CombatSimulation(
    private val config: BattleConfig,
    playerLevel: Int,
    playerSkin: SkinDef,
    playerWeapon: WeaponDef,
    private val graphics: GraphicsQuality,
    private val audio: ShinobiAudioEngine,
    private val onBattleFinish: (BattleResultData) -> Unit
) {
    val player: FighterEntity
    val opponent: FighterEntity
    val props: MutableList<DestructibleProp> = mutableListOf()
    val craters: MutableList<GroundCrater> = mutableListOf()
    val activeEffects: MutableList<ActiveJutsuEffect> = mutableListOf()
    val logs: MutableList<SubstitutionLog> = mutableListOf()
    val particles: Array<Particle3D> = Array(graphics.particleLimit) { Particle3D() }

    private var particleCursor = 0
    var elapsedSec = 0f
    var screenShake = 0f
    var hitStopTimer = 0f
    var cinematicTimer = 0f
    var cinematicCasterIsP1 = true
    var cinematicTitle = ""
    var bannerMessage = ""
    var bannerTimer = 0f
    var battleEnded = false
    var endDelayTimer = 0f

    // Training flags
    var dummyBehavior: TrainingDummyBehavior = TrainingDummyBehavior.PASSIVE
    var infiniteResources: Boolean = config.mode == BattleMode.TRAINING
    val practiceCompleted = mutableSetOf<String>()

    // Telemetry for Battle Results
    private var maxComboAchieved = 0
    private var totalDamageDealt = 0f
    private var totalJutsusUsed = 0
    private var totalSubsUsed = 0
    private var playerAwakenedOnce = false

    // Live input state from virtual controls
    @Volatile var joyX = 0f
    @Volatile var joyZ = 0f
    @Volatile var guardHeld = false
    @Volatile var chargeHeld = false

    val unlockedPlayerJutsus: List<JutsuDef>

    init {
        val p1Def = ShinobiCatalog.getShinobi(config.playerCharacterId)
        val p2Id = config.opponentCharacterIds.firstOrNull() ?: "sasuke"
        val p2Def = ShinobiCatalog.getShinobi(p2Id)
        val p2Skin = p2Def.skins.first()

        val p1Stats = p1Def.statsAtLevel(playerLevel, playerWeapon)
        val enemyLevel = (playerLevel + config.rankStageNumber * 2).coerceIn(1, 100)
        val p2Stats = p2Def.statsAtLevel(enemyLevel, null)

        player = FighterEntity(
            isPlayer = true,
            shinobi = p1Def,
            skin = playerSkin,
            weapon = playerWeapon,
            stats = p1Stats,
            x = -4.5f, z = 0f, yawDeg = 90f
        )
        opponent = FighterEntity(
            isPlayer = false,
            shinobi = p2Def,
            skin = p2Skin,
            weapon = null,
            stats = p2Stats,
            x = 4.5f, z = 0f, yawDeg = -90f
        )
        unlockedPlayerJutsus = p1Def.unlockedJutsus(playerLevel)
    }

    fun initArena(arenaRenderer: ArenaRenderer) {
        props.clear()
        props.addAll(arenaRenderer.createPropsForArena(config.arenaId))
    }

    fun step(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        if (screenShake > 0f) screenShake = (screenShake - dt * 2.8f).coerceAtLeast(0f)
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) bannerMessage = ""
        }

        if (hitStopTimer > 0f) {
            hitStopTimer -= dt
            updateParticles(dt * 0.35f)
            return
        }

        if (cinematicTimer > 0f) {
            cinematicTimer -= dt
            updateParticles(dt)
            if (cinematicTimer <= 0f) {
                val caster = if (cinematicCasterIsP1) player else opponent
                val target = if (cinematicCasterIsP1) opponent else player
                executeUltimateImpact(caster, target)
            }
            return
        }

        if (battleEnded) {
            endDelayTimer -= dt
            updateFighterPhysics(player, dt)
            updateFighterPhysics(opponent, dt)
            updateParticles(dt)
            if (endDelayTimer <= 0f && endDelayTimer > -99f) {
                endDelayTimer = -100f
                emitResult()
            }
            return
        }

        elapsedSec += dt

        // Training mode auto-refill
        if (config.mode == BattleMode.TRAINING && infiniteResources) {
            player.chakra = player.stats.maxChakra
            player.hp = Math3D.lerp(player.hp, player.stats.maxHp, dt * 1.5f)
            opponent.hp = Math3D.lerp(opponent.hp, opponent.stats.maxHp, dt * 1.5f)
        }

        handlePlayerInput(dt)
        if (config.mode != BattleMode.LAN_MULTIPLAYER) {
            updateAi(dt)
        }

        updateFighterState(player, opponent, dt)
        updateFighterState(opponent, player, dt)
        updateEffects(dt)
        updateParticles(dt)
        updateLogs(dt)

        if (config.mode != BattleMode.TRAINING) {
            if (opponent.hp <= 0f || player.hp <= 0f) {
                battleEnded = true
                endDelayTimer = 1.6f
                val pWon = opponent.hp <= 0f
                if (pWon) {
                    player.action = FighterAction.VICTORY
                    opponent.action = FighterAction.DEFEAT
                    audio.playSfx(SfxType.VICTORY_FANFARE)
                } else {
                    opponent.action = FighterAction.VICTORY
                    player.action = FighterAction.DEFEAT
                    audio.playSfx(SfxType.DEFEAT_TONE)
                }
            }
        }
    }

    private fun handlePlayerInput(dt: Float) {
        if (player.action == FighterAction.HIT_STUN || player.action == FighterAction.KNOCKDOWN) return

        player.isGuarding = guardHeld && !isAttackBusy(player.action)
        player.isChargingChakra = chargeHeld && !isAttackBusy(player.action) && !player.isGuarding

        if (player.isGuarding) {
            player.action = FighterAction.GUARD
            player.vx *= 0.7f
            player.vz *= 0.7f
            practiceCompleted += "GUARD"
            return
        }

        if (player.isChargingChakra) {
            player.action = FighterAction.CHAKRA_CHARGE
            player.chakra = (player.chakra + 28f * dt).coerceAtMost(player.stats.maxChakra)
            player.vx *= 0.7f
            player.vz *= 0.7f
            if (Random.nextFloat() < 0.35f) {
                spawnParticle(player.x + randSym(0.7f), 0.1f, player.z + randSym(0.7f), 0f, 3.2f, 0f, 0.45f, 0.18f, 0xFF00D4FF)
            }
            practiceCompleted += "CHAKRA"
            return
        }

        if (!isAttackBusy(player.action)) {
            val mag = sqrt(joyX * joyX + joyZ * joyZ)
            if (mag > 0.12f) {
                val spd = player.stats.speed * (if (player.isAwakened) 1.22f else 1f)
                player.vx = joyX * spd
                player.vz = joyZ * spd
                player.yawDeg = Math.toDegrees(kotlin.math.atan2(joyX.toDouble(), joyZ.toDouble())).toFloat()
                if (player.y <= 0.05f) {
                    player.action = if (mag > 0.55f) FighterAction.RUN else FighterAction.WALK
                }
            } else {
                player.vx *= 0.78f
                player.vz *= 0.78f
                if (player.y <= 0.05f && player.action in listOf(FighterAction.WALK, FighterAction.RUN, FighterAction.GUARD, FighterAction.CHAKRA_CHARGE)) {
                    player.action = FighterAction.IDLE
                }
            }
        }
    }

    private fun updateAi(dt: Float) {
        if (config.mode == BattleMode.TRAINING) {
            when (dummyBehavior) {
                TrainingDummyBehavior.PASSIVE -> {
                    opponent.isGuarding = false
                    opponent.vx *= 0.8f
                    opponent.vz *= 0.8f
                    if (opponent.action !in listOf(FighterAction.HIT_STUN, FighterAction.KNOCKDOWN)) {
                        opponent.action = FighterAction.IDLE
                    }
                    return
                }
                TrainingDummyBehavior.AUTO_GUARD -> {
                    opponent.isGuarding = true
                    opponent.action = FighterAction.GUARD
                    opponent.yawDeg = Math3D.angleDegTo(opponent.x, opponent.z, player.x, player.z)
                    return
                }
                TrainingDummyBehavior.COUNTER_ATTACK -> {
                    opponent.isGuarding = false
                    opponent.aiThinkTimer -= dt
                    val dist = Math3D.distXZ(opponent.x, opponent.z, player.x, player.z)
                    opponent.yawDeg = Math3D.angleDegTo(opponent.x, opponent.z, player.x, player.z)
                    if (dist < 2.6f && opponent.aiThinkTimer <= 0f) {
                        performAttack(opponent, player)
                        opponent.aiThinkTimer = 1.6f
                    }
                    return
                }
                TrainingDummyBehavior.AGGRESSIVE_AI -> Unit
            }
        }

        if (opponent.action == FighterAction.HIT_STUN || opponent.action == FighterAction.KNOCKDOWN) return

        val diff = config.aiDifficulty
        opponent.aiThinkTimer -= dt
        val dist = Math3D.distXZ(opponent.x, opponent.z, player.x, player.z)
        opponent.yawDeg = Math3D.angleDegTo(opponent.x, opponent.z, player.x, player.z)

        if (opponent.aiThinkTimer <= 0f) {
            opponent.aiThinkTimer = 0.25f + (1f - diff.reactionSpeed) * 0.45f
            opponent.isGuarding = false
            opponent.isChargingChakra = false

            if (opponent.awakeningGauge >= 100f && !opponent.isAwakened && Random.nextFloat() < 0.7f) {
                triggerAwakening(opponent)
                return
            }

            if (isAttackBusy(player.action) && dist < 3.2f && Random.nextFloat() < diff.guardChance) {
                opponent.isGuarding = true
                opponent.action = FighterAction.GUARD
                return
            }

            if (opponent.chakra < 32f && dist > 5.0f && Random.nextFloat() < 0.5f) {
                opponent.isChargingChakra = true
                opponent.action = FighterAction.CHAKRA_CHARGE
                return
            }

            if (dist < 2.35f && Random.nextFloat() < diff.aggression) {
                performAttack(opponent, player)
            } else if (dist in 3.0f..9.5f && opponent.chakra >= 35f && Random.nextFloat() < diff.jutsuChance * 0.45f) {
                val jList = opponent.shinobi.jutsus
                val pick = Random.nextInt(jList.size.coerceAtMost(3))
                castJutsu(opponent, player, pick)
            } else if (opponent.chakra >= 90f && dist < 7f && diff == AiDifficulty.KAGE && Random.nextFloat() < 0.14f) {
                castUltimate(opponent, player)
            } else if (dist > 2.2f) {
                val rad = Math.toRadians(opponent.yawDeg.toDouble())
                opponent.aiTargetMoveX = sin(rad).toFloat()
                opponent.aiTargetMoveZ = cos(rad).toFloat()
            } else {
                opponent.aiTargetMoveX = 0f
                opponent.aiTargetMoveZ = 0f
            }
        }

        if (opponent.isChargingChakra) {
            opponent.chakra = (opponent.chakra + 24f * dt).coerceAtMost(opponent.stats.maxChakra)
            return
        }

        if (!isAttackBusy(opponent.action) && !opponent.isGuarding) {
            val spd = opponent.stats.speed * 0.9f
            opponent.vx = opponent.aiTargetMoveX * spd
            opponent.vz = opponent.aiTargetMoveZ * spd
            if (abs(opponent.vx) + abs(opponent.vz) > 0.4f && opponent.y <= 0.05f) {
                opponent.action = FighterAction.RUN
            } else if (opponent.y <= 0.05f) {
                opponent.action = FighterAction.IDLE
            }
        }
    }

    // --- Player & Network Action Triggers ---
    fun playerAttack() {
        if (battleEnded || cinematicTimer > 0f) return
        performAttack(player, opponent)
        practiceCompleted += "COMBO"
    }

    fun playerJump() {
        if (battleEnded || cinematicTimer > 0f) return
        if (player.y <= 0.05f && player.action != FighterAction.HIT_STUN) {
            player.vy = 9.2f
            player.action = FighterAction.JUMP
            audio.playSfx(SfxType.JUMP)
        }
    }

    fun playerDash() {
        if (battleEnded || cinematicTimer > 0f) return
        if (player.chakra < 8f || isAttackBusy(player.action)) return
        player.chakra -= 8f
        val yaw = Math3D.angleDegTo(player.x, player.z, opponent.x, opponent.z)
        player.yawDeg = yaw
        val rad = Math.toRadians(yaw.toDouble())
        player.vx = sin(rad).toFloat() * 16.5f
        player.vz = cos(rad).toFloat() * 16.5f
        player.action = FighterAction.DASH
        player.actionTimer = 0f
        player.actionDuration = 0.24f
        audio.playSfx(SfxType.DASH)
        spawnBurst(player.x, 0.8f, player.z, 0xFF00D4FF, 10)
    }

    fun playerSubstitute() {
        if (battleEnded || cinematicTimer > 0f) return
        if (player.subCooldown > 0f) return
        performSubstitution(player, opponent)
        totalSubsUsed++
        practiceCompleted += "SUBSTITUTE"
    }

    fun playerCastJutsu(index: Int) {
        if (battleEnded || cinematicTimer > 0f) return
        if (castJutsu(player, opponent, index)) {
            totalJutsusUsed++
            practiceCompleted += "JUTSU"
        }
    }

    fun playerCastUltimate() {
        if (battleEnded || cinematicTimer > 0f) return
        if (castUltimate(player, opponent)) {
            totalJutsusUsed++
            practiceCompleted += "ULTIMATE"
        }
    }

    fun playerAwaken() {
        if (battleEnded || cinematicTimer > 0f) return
        if (triggerAwakening(player)) {
            playerAwakenedOnce = true
            practiceCompleted += "AWAKEN"
        }
    }

    private fun performAttack(attacker: FighterEntity, defender: FighterEntity) {
        if (attacker.action in listOf(FighterAction.HIT_STUN, FighterAction.KNOCKDOWN, FighterAction.JUTSU_CAST, FighterAction.ULTIMATE_CAST)) return
        if (isAttackBusy(attacker.action) && attacker.actionTimer < attacker.actionDuration * 0.45f) return

        attacker.yawDeg = Math3D.angleDegTo(attacker.x, attacker.z, defender.x, defender.z)
        attacker.comboStep = (attacker.comboStep % 4) + 1
        attacker.action = when (attacker.comboStep) {
            1 -> FighterAction.ATTACK_1
            2 -> FighterAction.ATTACK_2
            3 -> FighterAction.ATTACK_3
            else -> FighterAction.HEAVY_ATTACK
        }
        attacker.actionTimer = 0f
        attacker.actionDuration = if (attacker.comboStep == 4) 0.42f else 0.26f
        attacker.hitConnectedInSwing = false

        val rad = Math.toRadians(attacker.yawDeg.toDouble())
        attacker.vx = sin(rad).toFloat() * 5.2f
        attacker.vz = cos(rad).toFloat() * 5.2f
        audio.playSfx(SfxType.ATTACK_SWING)
    }

    private fun performSubstitution(f: FighterEntity, foe: FighterEntity) {
        f.subCooldown = 8.5f
        logs += SubstitutionLog(f.x, 0.5f, f.z, 2.2f)
        spawnBurst(f.x, 1.0f, f.z, 0xFFE2E8F0, 18)
        val behindRad = Math.toRadians((foe.yawDeg + 180f).toDouble())
        f.x = (foe.x + sin(behindRad).toFloat() * 2.3f).coerceIn(-17f, 17f)
        f.z = (foe.z + cos(behindRad).toFloat() * 2.3f).coerceIn(-17f, 17f)
        f.y = 0.2f
        f.vy = 1.5f
        f.action = FighterAction.IDLE
        f.yawDeg = Math3D.angleDegTo(f.x, f.z, foe.x, foe.z)
        audio.playSfx(SfxType.SUBSTITUTION_POOF)
    }

    private fun castJutsu(caster: FighterEntity, foe: FighterEntity, index: Int): Boolean {
        val list = if (caster.isPlayer) unlockedPlayerJutsus else caster.shinobi.jutsus
        val jutsu = list.getOrNull(index) ?: list.firstOrNull() ?: return false
        if (caster.jutsuCooldowns[index] > 0f || caster.chakra < jutsu.chakraCost) return false
        if (isAttackBusy(caster.action)) return false

        caster.chakra -= jutsu.chakraCost
        caster.jutsuCooldowns[index] = jutsu.cooldownSec
        caster.yawDeg = Math3D.angleDegTo(caster.x, caster.z, foe.x, foe.z)
        caster.action = FighterAction.JUTSU_CAST
        caster.actionTimer = 0f
        caster.actionDuration = 0.52f

        val rad = Math.toRadians(caster.yawDeg.toDouble())
        val dirX = sin(rad).toFloat()
        val dirZ = cos(rad).toFloat()

        when (jutsu.type) {
            JutsuType.PROJECTILE -> {
                activeEffects += ActiveJutsuEffect(
                    ownerIsPlayer = caster.isPlayer,
                    jutsu = jutsu,
                    x = caster.x + dirX * 1.1f, y = 1.1f, z = caster.z + dirZ * 1.1f,
                    vx = dirX * 14f, vz = dirZ * 14f,
                    life = 1.5f, maxLife = 1.5f, radius = 0.9f * jutsu.effectScale
                )
            }
            JutsuType.DASH_STRIKE -> {
                caster.vx = dirX * 18f
                caster.vz = dirZ * 18f
                activeEffects += ActiveJutsuEffect(
                    ownerIsPlayer = caster.isPlayer,
                    jutsu = jutsu,
                    x = caster.x + dirX * 0.8f, y = 1.0f, z = caster.z + dirZ * 0.8f,
                    vx = dirX * 18f, vz = dirZ * 18f,
                    life = 0.65f, maxLife = 0.65f, radius = 1.35f * jutsu.effectScale
                )
            }
            JutsuType.CLONE_SWARM -> {
                activeEffects += ActiveJutsuEffect(
                    ownerIsPlayer = caster.isPlayer,
                    jutsu = jutsu,
                    x = caster.x + dirX * 1.2f, y = 0.2f, z = caster.z + dirZ * 1.2f,
                    vx = dirX * 12f, vz = dirZ * 12f,
                    life = 0.95f, maxLife = 0.95f, radius = 1.8f * jutsu.effectScale, cloneCount = 3
                )
            }
            JutsuType.AREA_BLAST -> {
                activeEffects += ActiveJutsuEffect(
                    ownerIsPlayer = caster.isPlayer,
                    jutsu = jutsu,
                    x = caster.x + dirX * 1.8f, y = 0.4f, z = caster.z + dirZ * 1.8f,
                    vx = 0f, vz = 0f,
                    life = 0.85f, maxLife = 0.85f, radius = 3.2f * jutsu.effectScale
                )
            }
            JutsuType.DEFENSE_COUNTER -> {
                caster.hp = (caster.hp + 55f).coerceAtMost(caster.stats.maxHp)
                activeEffects += ActiveJutsuEffect(
                    ownerIsPlayer = caster.isPlayer,
                    jutsu = jutsu,
                    x = caster.x, y = 1.0f, z = caster.z,
                    vx = 0f, vz = 0f,
                    life = 0.85f, maxLife = 0.85f, radius = 3.0f * jutsu.effectScale
                )
            }
            JutsuType.BEAM_BARRAGE -> {
                activeEffects += ActiveJutsuEffect(
                    ownerIsPlayer = caster.isPlayer,
                    jutsu = jutsu,
                    x = caster.x + dirX * 2.5f, y = 1.0f, z = caster.z + dirZ * 2.5f,
                    vx = dirX * 10f, vz = dirZ * 10f,
                    life = 1.0f, maxLife = 1.0f, radius = 2.2f * jutsu.effectScale
                )
            }
        }

        showBanner("${caster.shinobi.name}: ${jutsu.name.uz}")
        audio.playSfx(SfxType.JUTSU_CAST, caster.shinobi.voicePitchHz)
        spawnBurst(caster.x, 1.0f, caster.z, jutsu.primaryColorHex, 16)
        return true
    }

    private fun castUltimate(caster: FighterEntity, foe: FighterEntity): Boolean {
        val ult = caster.shinobi.ultimateJutsu
        if (caster.jutsuCooldowns[4] > 0f || caster.chakra < ult.chakraCost) return false
        caster.chakra -= ult.chakraCost
        caster.jutsuCooldowns[4] = ult.cooldownSec
        caster.yawDeg = Math3D.angleDegTo(caster.x, caster.z, foe.x, foe.z)
        caster.action = FighterAction.ULTIMATE_CAST
        caster.actionTimer = 0f
        caster.actionDuration = 1.9f

        cinematicCasterIsP1 = caster.isPlayer
        cinematicTimer = 1.65f
        cinematicTitle = "${caster.shinobi.name} — ${ult.name.en}"
        audio.playSfx(SfxType.ULTIMATE_BOOM, caster.shinobi.voicePitchHz)
        spawnBurst(caster.x, 1.4f, caster.z, ult.primaryColorHex, 28)
        return true
    }

    private fun executeUltimateImpact(caster: FighterEntity, target: FighterEntity) {
        val ult = caster.shinobi.ultimateJutsu
        val dist = Math3D.distXZ(caster.x, caster.z, target.x, target.z)
        activeEffects += ActiveJutsuEffect(
            ownerIsPlayer = caster.isPlayer,
            jutsu = ult,
            x = target.x, y = 0.8f, z = target.z,
            vx = 0f, vz = 0f,
            life = 1.15f, maxLife = 1.15f, radius = 4.6f, hasHit = true
        )
        if (dist < 14f) {
            val dmg = (ult.baseDamage + caster.stats.attack * 2.1f - target.stats.defense * 0.4f).coerceAtLeast(180f)
            applyDamage(caster, target, dmg, isHeavy = true, knockback = 12f)
            craters += GroundCrater(target.x, target.z, 3.6f, ult.primaryColorHex)
            damageNearbyProps(target.x, target.z, 5.5f, 160f)
        }
        screenShake = 1.1f
        hitStopTimer = 0.14f
        spawnBurst(target.x, 1.2f, target.z, ult.primaryColorHex, 36)
        spawnBurst(target.x, 1.4f, target.z, ult.secondaryColorHex, 24)
    }

    private fun triggerAwakening(f: FighterEntity): Boolean {
        if (f.isAwakened || f.awakeningGauge < 100f) return false
        f.isAwakened = true
        f.awakeningGauge = 100f
        f.awakeningTimer = 18f
        f.action = FighterAction.AWAKENING_BURST
        f.actionTimer = 0f
        f.actionDuration = 0.65f
        f.chakra = f.stats.maxChakra
        screenShake = 0.55f
        showBanner("${f.shinobi.name}: ${f.shinobi.awakeningName.en}!")
        audio.playSfx(SfxType.AWAKENING_ROAR, f.shinobi.voicePitchHz)
        spawnBurst(f.x, 1.0f, f.z, f.shinobi.awakeningColorHex, 30)
        return true
    }

    private fun updateFighterState(f: FighterEntity, foe: FighterEntity, dt: Float) {
        if (f.subCooldown > 0f) f.subCooldown = (f.subCooldown - dt).coerceAtLeast(0f)
        for (i in f.jutsuCooldowns.indices) {
            if (f.jutsuCooldowns[i] > 0f) f.jutsuCooldowns[i] = (f.jutsuCooldowns[i] - dt).coerceAtLeast(0f)
        }
        if (f.hitFlashTimer > 0f) f.hitFlashTimer = (f.hitFlashTimer - dt).coerceAtLeast(0f)
        if (f.comboResetTimer > 0f) {
            f.comboResetTimer -= dt
            if (f.comboResetTimer <= 0f) f.comboCounter = 0
        }

        // Passive chakra & awakening regeneration
        f.chakra = (f.chakra + f.stats.chakraRegenPerSec * dt).coerceAtMost(f.stats.maxChakra)
        if (f.isAwakened) {
            f.awakeningTimer -= dt
            f.awakeningGauge = (f.awakeningTimer / 18f * 100f).coerceIn(0f, 100f)
            if (f.awakeningTimer <= 0f) {
                f.isAwakened = false
                f.awakeningGauge = 0f
            }
        } else if (f.hp < f.stats.maxHp * 0.65f) {
            f.awakeningGauge = (f.awakeningGauge + dt * 5.2f).coerceAtMost(100f)
        }

        f.actionTimer += dt

        // Melee hitbox window
        if (f.action in listOf(FighterAction.ATTACK_1, FighterAction.ATTACK_2, FighterAction.ATTACK_3, FighterAction.HEAVY_ATTACK)
            && !f.hitConnectedInSwing
            && f.actionTimer >= f.actionDuration * 0.3f
        ) {
            val dist = Math3D.distXZ(f.x, f.z, foe.x, foe.z)
            if (dist < 2.65f && abs(f.y - foe.y) < 2.1f) {
                f.hitConnectedInSwing = true
                val isHeavy = f.action == FighterAction.ATTACK_3 || f.action == FighterAction.HEAVY_ATTACK
                val mult = if (isHeavy) 1.55f else 1.0f
                val dmg = ((f.stats.attack * 0.82f * mult) * (if (f.isAwakened) 1.28f else 1f) - foe.stats.defense * 0.25f).coerceAtLeast(18f)
                applyDamage(f, foe, dmg, isHeavy, if (isHeavy) 7.5f else 2.2f)
            }
            damageNearbyProps(f.x, f.z, 2.5f, 45f)
        }

        if (f.actionDuration > 0f && f.actionTimer >= f.actionDuration) {
            f.action = FighterAction.IDLE
            f.actionTimer = 0f
            f.actionDuration = 0f
        }

        updateFighterPhysics(f, dt)
    }

    private fun updateFighterPhysics(f: FighterEntity, dt: Float) {
        f.x += f.vx * dt
        f.z += f.vz * dt
        if (f.y > 0f || f.vy > 0f) {
            f.vy -= 22f * dt
            f.y += f.vy * dt
            if (f.y <= 0f) {
                f.y = 0f
                f.vy = 0f
                if (f.action == FighterAction.JUMP) f.action = FighterAction.IDLE
            }
        }
        // Keep inside 3D circular arena bounds (r = 18.5)
        val r = sqrt(f.x * f.x + f.z * f.z)
        if (r > 18.5f) {
            val scale = 18.5f / r
            f.x *= scale
            f.z *= scale
        }
        if (f.action in listOf(FighterAction.HIT_STUN, FighterAction.KNOCKDOWN, FighterAction.DASH)) {
            f.vx *= 0.88f
            f.vz *= 0.88f
        }
    }

    private fun applyDamage(attacker: FighterEntity, defender: FighterEntity, rawDmg: Float, isHeavy: Boolean, knockback: Float) {
        if (defender.isGuarding && !isHeavy) {
            defender.hp = (defender.hp - rawDmg * 0.18f).coerceAtLeast(1f)
            audio.playSfx(SfxType.GUARD_BLOCK)
            spawnBurst(defender.x, 1.0f, defender.z, 0xFF00D4FF, 8)
            return
        }

        val finalDmg = if (defender.isGuarding) rawDmg * 0.65f else rawDmg
        defender.isGuarding = false
        defender.hp = (defender.hp - finalDmg).coerceAtLeast(0f)
        defender.hitFlashTimer = 0.25f
        defender.action = if (isHeavy) FighterAction.KNOCKDOWN else FighterAction.HIT_STUN
        defender.actionTimer = 0f
        defender.actionDuration = if (isHeavy) 0.65f else 0.28f

        val rad = Math.toRadians(attacker.yawDeg.toDouble())
        defender.vx = sin(rad).toFloat() * knockback
        defender.vz = cos(rad).toFloat() * knockback
        if (isHeavy) {
            defender.vy = 4.2f
            craters += GroundCrater(defender.x, defender.z, 1.5f, 0xFFFF6B1A)
        }

        attacker.comboCounter++
        attacker.comboResetTimer = 2.4f
        attacker.awakeningGauge = (attacker.awakeningGauge + if (isHeavy) 9f else 5f).coerceAtMost(100f)
        defender.awakeningGauge = (defender.awakeningGauge + 6f).coerceAtMost(100f)

        if (attacker.isPlayer) {
            totalDamageDealt += finalDmg
            if (attacker.comboCounter > maxComboAchieved) maxComboAchieved = attacker.comboCounter
        }

        screenShake = if (isHeavy) 0.45f else 0.14f
        hitStopTimer = if (isHeavy) 0.065f else 0.025f
        audio.playSfx(if (isHeavy) SfxType.HIT_HEAVY else SfxType.HIT_LIGHT)
        spawnBurst(defender.x, 1.1f, defender.z, if (isHeavy) 0xFFFF6B1A else 0xFFFFFFFF, if (isHeavy) 16 else 8)
    }

    private fun updateEffects(dt: Float) {
        val it = activeEffects.iterator()
        while (it.hasNext()) {
            val e = it.next()
            e.life -= dt
            e.x += e.vx * dt
            e.z += e.vz * dt
            if (Random.nextFloat() < 0.65f) {
                spawnParticle(e.x + randSym(0.4f), e.y + randSym(0.4f), e.z + randSym(0.4f), randSym(1.5f), 1.5f, randSym(1.5f), 0.35f, 0.22f, e.jutsu.primaryColorHex)
            }

            if (!e.hasHit) {
                val target = if (e.ownerIsPlayer) opponent else player
                val caster = if (e.ownerIsPlayer) player else opponent
                val dist = Math3D.distXZ(e.x, e.z, target.x, target.z)
                if (dist <= e.radius + 0.85f) {
                    e.hasHit = true
                    val dmg = (e.jutsu.baseDamage + caster.stats.attack * 1.15f - target.stats.defense * 0.3f).coerceAtLeast(45f)
                    applyDamage(caster, target, dmg, isHeavy = true, knockback = 8.5f)
                    craters += GroundCrater(target.x, target.z, e.radius * 0.9f, e.jutsu.primaryColorHex)
                    damageNearbyProps(e.x, e.z, e.radius + 1.5f, 95f)
                    spawnBurst(e.x, e.y, e.z, e.jutsu.secondaryColorHex, 20)
                }
            }

            if (e.life <= 0f) it.remove()
        }
    }

    private fun damageNearbyProps(cx: Float, cz: Float, range: Float, dmg: Float) {
        for (p in props) {
            if (p.isDestroyed) continue
            if (Math3D.distXZ(cx, cz, p.x, p.z) <= range + p.radius) {
                val wasAlive = p.hp > 0f
                p.hp -= dmg
                if (wasAlive && p.isDestroyed) {
                    audio.playSfx(SfxType.PROP_SHATTER)
                    spawnBurst(p.x, 1.0f, p.z, p.colorHex, 22)
                }
            }
        }
    }

    private fun updateLogs(dt: Float) {
        val it = logs.iterator()
        while (it.hasNext()) {
            val l = it.next()
            l.life -= dt
            if (l.life <= 0f) it.remove()
        }
    }

    private fun spawnBurst(x: Float, y: Float, z: Float, colorHex: Long, count: Int) {
        repeat(count) {
            spawnParticle(
                x, y, z,
                randSym(6.5f), Random.nextFloat() * 5.5f + 1.0f, randSym(6.5f),
                0.45f + Random.nextFloat() * 0.35f,
                0.18f + Random.nextFloat() * 0.16f,
                colorHex
            )
        }
    }

    private fun spawnParticle(x: Float, y: Float, z: Float, vx: Float, vy: Float, vz: Float, life: Float, size: Float, colorHex: Long) {
        val p = particles[particleCursor]
        particleCursor = (particleCursor + 1) % particles.size
        p.active = true
        p.x = x; p.y = y; p.z = z
        p.vx = vx; p.vy = vy; p.vz = vz
        p.life = life; p.maxLife = life
        p.size = size
        p.colorHex = colorHex
    }

    private fun updateParticles(dt: Float) {
        for (p in particles) {
            if (!p.active) continue
            p.life -= dt
            if (p.life <= 0f) {
                p.active = false
                continue
            }
            p.vy -= 9.5f * dt
            p.x += p.vx * dt
            p.y = (p.y + p.vy * dt).coerceAtLeast(0.05f)
            p.z += p.vz * dt
        }
    }

    private fun showBanner(msg: String) {
        bannerMessage = msg
        bannerTimer = 1.6f
    }

    private fun isAttackBusy(a: FighterAction): Boolean = a in listOf(
        FighterAction.ATTACK_1, FighterAction.ATTACK_2, FighterAction.ATTACK_3,
        FighterAction.HEAVY_ATTACK, FighterAction.JUTSU_CAST, FighterAction.ULTIMATE_CAST,
        FighterAction.AWAKENING_BURST, FighterAction.DASH
    )

    private fun randSym(amp: Float): Float = (Random.nextFloat() * 2f - 1f) * amp

    fun snapshot(): CombatHudSnapshot = CombatHudSnapshot(
        p1Name = player.shinobi.name,
        p1Hp = player.hp,
        p1MaxHp = player.stats.maxHp,
        p1Chakra = player.chakra,
        p1MaxChakra = player.stats.maxChakra,
        p1Awakening = player.awakeningGauge,
        p1Awakened = player.isAwakened,
        p1Combo = player.comboCounter,
        p1SubCooldown = player.subCooldown,
        p1JutsuCooldowns = listOf(player.jutsuCooldowns[0], player.jutsuCooldowns[1], player.jutsuCooldowns[2], player.jutsuCooldowns[3]),
        p1UltimateCooldown = player.jutsuCooldowns[4],
        p2Name = opponent.shinobi.name,
        p2Hp = opponent.hp,
        p2MaxHp = opponent.stats.maxHp,
        p2Chakra = opponent.chakra,
        p2MaxChakra = opponent.stats.maxChakra,
        p2Awakened = opponent.isAwakened,
        p2Combo = opponent.comboCounter,
        elapsedSec = elapsedSec.toInt(),
        cinematicActive = cinematicTimer > 0f,
        cinematicTitle = cinematicTitle,
        bannerMessage = bannerMessage,
        practiceStepsCompleted = practiceCompleted.toSet(),
        battleEnded = battleEnded,
        playerWon = opponent.hp <= 0f
    )

    fun forceExitResult() {
        if (!battleEnded) emitResult(victoryOverride = false)
    }

    private fun emitResult(victoryOverride: Boolean? = null) {
        val won = victoryOverride ?: (opponent.hp <= 0f)
        val baseXp = when (config.mode) {
            BattleMode.RANK -> ShinobiCatalog.rankStages.find { it.stage == config.rankStageNumber }?.rewardXp ?: 160
            BattleMode.CLASSIC -> 120 + config.aiDifficulty.ordinal * 45
            BattleMode.LAN_MULTIPLAYER -> 190
            BattleMode.TRAINING -> 60
        }
        val baseCoins = when (config.mode) {
            BattleMode.RANK -> ShinobiCatalog.rankStages.find { it.stage == config.rankStageNumber }?.rewardCoins ?: 160
            BattleMode.CLASSIC -> 110 + config.aiDifficulty.ordinal * 40
            BattleMode.LAN_MULTIPLAYER -> 180
            BattleMode.TRAINING -> 40
        }
        val xp = if (won) baseXp + maxComboAchieved * 6 else (baseXp * 0.35f).toInt()
        val coins = if (won) baseCoins + maxComboAchieved * 4 else (baseCoins * 0.25f).toInt()

        onBattleFinish(
            BattleResultData(
                victory = won,
                mode = config.mode,
                playerCharacterId = player.shinobi.id,
                opponentCharacterId = opponent.shinobi.id,
                durationSec = elapsedSec.toInt().coerceAtLeast(1),
                maxCombo = maxComboAchieved,
                damageDealt = totalDamageDealt.toInt(),
                jutsusUsed = totalJutsusUsed,
                substitutionsUsed = totalSubsUsed,
                awakened = playerAwakenedOnce,
                xpGained = xp,
                coinsEarned = coins,
                oldLevel = 1,
                newLevel = 1,
                newlyUnlockedJutsus = emptyList(),
                newlyUnlockedCharacter = null,
                rankStageNumber = config.rankStageNumber
            )
        )
    }
}
