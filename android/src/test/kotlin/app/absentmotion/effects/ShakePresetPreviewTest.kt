package app.absentmotion.effects

import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ShakePresetPreviewTest {
    private val effectsDir = File("../shared/assets/effects")
    private val catalog = EffectCatalog.parse { File(effectsDir, it).inputStream() }
    private val showcase = JSONObject(File("../tools/effect_showcase.json").readText()).getJSONObject("effects")

    @Test fun everyShakePresetHasAnAnimatedPreviewRecipe() {
        val keys = listOf("autoshake", "beatshake", "oscillate", "randomjitter", "swing")
        for (key in keys) {
            val effect = catalog.definitions.first { it.key == key }
            val recipe = showcase.optJSONObject(key)
            assertTrue("$key needs a showcase recipe", recipe != null)
            assertTrue("$key preview must animate", recipe!!.optInt("animate") > 0)
            assertTrue("$key must have presets", effect.presets.isNotEmpty())
            for (preset in effect.presets) {
                val path = effect.thumbnail(preset)
                assertTrue("$key / ${preset.name} must use an animated WebP asset path: $path", path.endsWith(".webp"))
            }
        }
    }
}
