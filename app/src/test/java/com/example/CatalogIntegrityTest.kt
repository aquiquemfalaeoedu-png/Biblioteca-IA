package com.example

import com.example.data.CatalogData
import com.example.data.ComboVisualPreviews
import com.example.data.CommandEmojiMapper
import com.example.data.CommandRecord
import com.example.data.TextSearch
import com.squareup.moshi.Moshi
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogIntegrityTest {

    @Test
    fun comandosJsonParsesAllItemsCombosAndCategories() {
        val assetFile = listOf(
            File("src/main/assets/comandos.json"),
            File("app/src/main/assets/comandos.json"),
        ).first { it.exists() }

        val json = assetFile.readText(Charsets.UTF_8)
        val adapter = Moshi.Builder().build().adapter(CatalogData::class.java)
        val data = adapter.fromJson(json)

        assertNotNull("CatalogData must parse from comandos.json", data)
        data!!
        assertEquals(16, data.cats.size)
        assertEquals(923, data.items.size)
        assertEquals(56, data.combos.size)
        assertTrue(data.sinonimos.isNotEmpty())
        assertTrue(data.items.all { it.cmd.startsWith("/") })
        assertTrue(data.items.all { it.desc.isNotBlank() })
        assertTrue(data.items.all { it.prompt.isNotBlank() })
        assertTrue(data.items.all { it.exemplo.isNotBlank() })
        assertTrue(data.items.all { it.objetivos.isNotEmpty() })
    }

    @Test
    fun textSearchNormalizesAccentsAndSlashes() {
        assertEquals("diagnostico tecnico", TextSearch.normalize("Diagnóstico Técnico"))
        assertEquals("/mecanicamoto", TextSearch.ensureLeadingSlash("mecanicamoto"))
        assertEquals("/mecanicamoto", TextSearch.ensureLeadingSlash("/mecanicamoto"))
        assertEquals(listOf("resumir", "codigo"), TextSearch.tokenize("Resumir código"))
    }

    @Test
    fun emojiMapperAndComboPreviewsResolveAgainstCatalog() {
        val assetFile = listOf(
            File("src/main/assets/comandos.json"),
            File("app/src/main/assets/comandos.json"),
        ).first { it.exists() }
        val data = Moshi.Builder().build().adapter(CatalogData::class.java)
            .fromJson(assetFile.readText(Charsets.UTF_8))!!

        val allCmdKeys = (data.items.map { it.cmd.trim().lowercase() } +
            data.combos.map { it.cmd.trim().lowercase() }).toSet()

        // Every mapped preview key must exist in the catalog
        ComboVisualPreviews.allMappedKeys().forEach { mappedKey ->
            assertTrue("Preview key not found in catalog: $mappedKey", mappedKey in allCmdKeys)
        }

        // Every catalog item must receive a non-blank semantic emoji
        val catMap = data.cats.associateBy { it.k }
        data.items.forEach { item ->
            val cat = catMap[item.cat]
            val rec = CommandRecord(
                key = item.cmd.lowercase(),
                baseId = item.id,
                cmd = item.cmd,
                desc = item.desc,
                cat = item.cat,
                catName = cat?.n.orEmpty(),
                catEmoji = cat?.e.orEmpty(),
                sub = item.sub,
                objetivos = item.objetivos,
                uso = item.uso,
                passos = item.passos,
                exemplo = item.exemplo,
                prompt = item.prompt,
                dif = item.dif,
                sim = item.sim,
                isCombo = item.cat == "combos" || item.cmd.contains("+"),
                isCustom = false,
                isModified = false,
                isFavorite = false,
                lastUsedAt = 0L,
                useCount = 0,
                searchBlob = "",
            )
            assertTrue("Blank emoji for ${item.cmd}", CommandEmojiMapper.emojiFor(rec).isNotBlank())
        }
    }
}
