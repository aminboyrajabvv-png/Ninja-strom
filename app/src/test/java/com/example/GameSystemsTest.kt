package com.example

import com.example.game.audio.ShinobiAudioEngine
import com.example.game.combat.CombatSimulation
import com.example.game.data.ShinobiCatalog
import com.example.game.model.*
import com.example.game.storage.SaveRepository
import org.junit.Assert.*
import org.junit.Test

class GameSystemsTest {

    @Test
    fun catalog_has_7_starters_and_24_total_shinobi() {
        assertEquals(7, ShinobiCatalog.starterShinobi.size)
        assertEquals(25, ShinobiCatalog.allShinobi.size)
        assertEquals(25, ShinobiCatalog.allShinobi.map { it.id }.toSet().size)
        ShinobiCatalog.allShinobi.forEach { s ->
            assertTrue("${s.id} must have >= 3 jutsus", s.jutsus.size >= 3)
            assertTrue("${s.id} ultimate must be flagged", s.ultimateJutsu.isUltimate)
            assertEquals("${s.id} must have 4 skins", 4, s.skins.size)
        }
        assertEquals(15, ShinobiCatalog.rankStages.size)
        assertEquals(8, ArenaId.entries.size)
    }

    @Test
    fun xp_progression_scales_and_caps_at_100() {
        val (lvl, rem) = SaveRepository.applyXp(1, 0, 500)
        assertTrue(lvl > 1)
        assertTrue(rem >= 0)

        val (maxLvl, maxRem) = SaveRepository.applyXp(99, 0, 10_000_000)
        assertEquals(100, maxLvl)
        assertEquals(0, maxRem)
    }

    @Test
    fun combat_simulation_steps_and_casts_jutsu() {
        val naruto = ShinobiCatalog.getShinobi("naruto")
        val audio = ShinobiAudioEngine()
        val sim = CombatSimulation(
            config = BattleConfig(
                mode = BattleMode.CLASSIC,
                playerCharacterId = "naruto",
                opponentCharacterIds = listOf("sasuke"),
                arenaId = ArenaId.TRAINING_FIELD,
                aiDifficulty = AiDifficulty.GENIN
            ),
            playerLevel = 5,
            playerSkin = naruto.skins.first(),
            playerWeapon = ShinobiCatalog.weapons.first(),
            graphics = GraphicsQuality.MEDIUM,
            audio = audio,
            onBattleFinish = {}
        )
        val initialChakra = sim.player.chakra
        sim.playerCastJutsu(0)
        assertTrue(sim.player.chakra < initialChakra)
        assertTrue(sim.activeEffects.isNotEmpty())
        repeat(20) { sim.step(0.03f) }
        assertTrue(sim.elapsedSec > 0.4f)
        audio.release()
    }
}
