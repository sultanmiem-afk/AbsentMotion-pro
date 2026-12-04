package app.absentmotion.effects

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CuratedPresetPackTest {
    private val assets = File("../shared/assets/effects")
    private val catalog = EffectCatalog.parse { File(assets, it).inputStream() }

    @Test fun beatEffectsExposeTheirCuratedPresetCollections() {
        val expected = mapOf(
            "beatglitch" to listOf("Glitch Punch", "Digital Stutter", "Soft Digital"),
            "beatblur" to listOf("Impact Blur", "Soft Beat Blur", "Half-Time Blur"),
            "beatglow" to listOf("Neon Impact", "White Flash Glow", "Dream Pulse"),
            "beatzoom" to listOf("Punch Zoom", "Micro Zoom", "Reverse Zoom"),
            "beatrgbsplit" to listOf("RGB Impact", "Diagonal RGB", "Soft Chromatic"),
            "beatpulse" to listOf("Hard Pulse", "Soft Pulse", "Reverse Pulse"),
            "beatflash" to listOf("White Flash", "Soft Flash", "Flash Burst"),
            "pulseopacity" to listOf("Soft Flash Pulse", "Gentle Strobe", "Strobe"),
        )
        for ((id, names) in expected) {
            assertEquals(id, names, catalog.find("absent.$id")!!.presets.map { it.name })
        }
    }

    @Test fun transitionPresetsAnimateTheirRevealParameter() {
        val cases = listOf(
            Triple("radialwipe", "Clock Sweep", "progress"),
            Triple("blockdissolve", "Pixel Break", "strength"),
            Triple("dissolve", "Film Dissolve", "progress"),
        )
        for ((id, presetName, parameter) in cases) {
            val preset = catalog.find("absent.$id")!!.presets.single { it.name == presetName }
            val frames = preset.keys[parameter]!!
            assertEquals("$id starts at zero", 0f, frames.first().v.toFloat(), 0.001f)
            assertEquals("$id starts at clip time zero", 0f, frames.first().t, 0.001f)
            assertTrue("$id has a later end keyframe", frames.last().t > frames.first().t)
            assertTrue("$id ends with a reveal value", frames.last().v.toFloat() > frames.first().v.toFloat())
        }
    }

    @Test fun strobePresetsStayAtOrBelowThreeFlashesPerSecond() {
        val strobe = catalog.find("absent.pulseopacity")!!
        for (preset in strobe.presets) {
            val frequency = preset.values["frequency"]!!.toFloat()
            assertTrue("${preset.name} uses a restrained flash rate", frequency <= 3f)
        }
    }

    @Test fun arabicPresetNamesAreAvailable() {
        val translations = JSONObject(File(assets, "i18n/ar.json").readText()).getJSONObject("effects")
        for (id in listOf("beatglitch", "beatblur", "beatglow", "beatzoom", "beatrgbsplit", "beatpulse", "beatflash", "pulseopacity", "radialwipe", "blockdissolve", "dissolve")) {
            assertTrue("$id has Arabic preset translations", translations.getJSONObject(id).getJSONObject("presets").length() == 3)
        }
    }
}
