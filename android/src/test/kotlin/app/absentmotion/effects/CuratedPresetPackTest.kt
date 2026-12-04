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

    @Test fun motionBlurAndTransitionPacksAreAvailable() {
        val expected = mapOf(
            "motionblur" to listOf("Clean Motion", "Cinematic Shutter", "Action Trail"),
            "directionalblur" to listOf("Horizontal Rush", "Vertical Rush", "Diagonal Sweep"),
            "radialblur" to listOf("Center Punch", "Outward Burst", "Soft Zoom"),
            "chromaticzoomblur" to listOf("Rainbow Punch", "Neon Pull", "Subtle Chromatic"),
            "spinblur" to listOf("Quick Spin", "Orbit Sweep", "Gentle Twist"),
            "shutterblur" to listOf("Crisp Shutter", "Natural Shutter", "Long Trail"),
            "zoomstreaks" to listOf("Turbo Zoom Trails", "Bright Zoom Burst", "Soft Zoom Echo"),
            "spinstreaks" to listOf("Arc Spin Trails", "Full Spin Burst", "Soft Orbit Trails"),
            "wipe" to listOf("Left To Right", "Bottom Reveal", "Diagonal Soft Reveal"),
            "pagecurl" to listOf("Corner Page Turn", "Wide Paper Curl", "Quick Page Flip"),
            "flip" to listOf("Horizontal Card Flip", "Vertical Card Flip", "Diagonal Flip"),
            "polar" to listOf("Polar Unroll", "Circular Unwrap", "Reverse Orbit Reveal"),
        )
        for ((id, names) in expected) {
            assertEquals(id, names, catalog.find("absent.$id")!!.presets.map { it.name })
        }
    }

    @Test fun newTransitionPresetsAnimateTheirMainParameter() {
        val cases = listOf(
            Triple("wipe", "Left To Right", "end"),
            Triple("pagecurl", "Corner Page Turn", "progress"),
            Triple("flip", "Horizontal Card Flip", "rotY"),
            Triple("polar", "Polar Unroll", "amount"),
        )
        for ((id, presetName, parameter) in cases) {
            val preset = catalog.find("absent.$id")!!.presets.single { it.name == presetName }
            val frames = preset.keys[parameter]!!
            assertEquals("$id starts at clip time zero", 0f, frames.first().t, 0.001f)
            assertTrue("$id has a later end keyframe", frames.last().t > frames.first().t)
        }
    }

    @Test fun newMotionAndTransitionPresetsHaveArabicNames() {
        val translations = JSONObject(File(assets, "i18n/ar.json").readText()).getJSONObject("effects")
        val ids = listOf("motionblur", "directionalblur", "radialblur", "chromaticzoomblur", "spinblur", "shutterblur", "zoomstreaks", "spinstreaks", "wipe", "pagecurl", "flip", "polar")
        for (id in ids) {
            val names = translations.getJSONObject(id).getJSONObject("presets")
            assertTrue("$id has three translated preset names", names.length() >= 3)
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
    @Test fun glitchFxPackContainsFifteenDistinctPresets() {
        val expected = mapOf(
            "glitch" to listOf("RGB Tear", "Signal Break", "Soft Digital Drift"),
            "datamosh" to listOf("Motion Smear", "Pixel Drag", "Heavy Data Melt"),
            "blocknoise" to listOf("Pixel Storm", "Monochrome Static", "Digital Blocks"),
            "rgbsplit" to listOf("RGB Impact", "Diagonal RGB", "Neon Fringe"),
            "scanlines" to listOf("CRT Pulse", "Rolling Signal", "Fine Monitor"),
        )
        assertEquals(15, expected.values.sumOf { it.size })
        for ((id, names) in expected) assertEquals(id, names, catalog.find("absent.$id")!!.presets.map { it.name })
    }

    @Test fun glitchFxPresetsHaveArabicNamesAndValidValues() {
        val translations = JSONObject(File(assets, "i18n/ar.json").readText()).getJSONObject("effects")
        val ids = listOf("glitch", "datamosh", "blocknoise", "rgbsplit", "scanlines")
        for (id in ids) {
            val effect = catalog.find("absent.$id")!!
            val names = translations.getJSONObject(id).getJSONObject("presets")
            assertEquals(3, names.length())
            for (preset in effect.presets) {
                assertTrue(id + "." + preset.name + " has an Arabic label", names.has(preset.name))
                for ((paramId, raw) in preset.values) {
                    val param = effect.params.single { it.id == paramId }
                    if (param.kind == "float" || param.kind == "angle") {
                        val value = raw.toFloat()
                        assertTrue(id + "." + preset.name + "." + paramId + " is in range", value >= param.min && value <= param.max)
                    }
                }
            }
        }
    }
}
