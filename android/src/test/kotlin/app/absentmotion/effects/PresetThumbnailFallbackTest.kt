package app.absentmotion.effects

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException

class PresetThumbnailFallbackTest {
    @Test fun missingPresetThumbnailUsesTheEffectThumbnail() {
        val base = byteArrayOf(1, 2, 3)
        val catalog = EffectCatalog(open = { path ->
            if (path == "thumb/autoshake.webp") ByteArrayInputStream(base)
            else throw FileNotFoundException(path)
        })

        assertArrayEquals(base, catalog.bytes("thumb/autoshake.micro-shake.webp"))
    }

    @Test fun existingPresetThumbnailTakesPriority() {
        val preset = byteArrayOf(4, 5, 6)
        val base = byteArrayOf(1, 2, 3)
        val catalog = EffectCatalog(open = { path ->
            ByteArrayInputStream(if (path == "thumb/autoshake.micro-shake.webp") preset else base)
        })

        assertArrayEquals(preset, catalog.bytes("thumb/autoshake.micro-shake.webp"))
    }

    @Test fun unrelatedMissingAssetDoesNotFallBack() {
        val catalog = EffectCatalog(open = { throw FileNotFoundException(it) })

        assertNull(catalog.bytes("thumb/autoshake.webp"))
    }
}
