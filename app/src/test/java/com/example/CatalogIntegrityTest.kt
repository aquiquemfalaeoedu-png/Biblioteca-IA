package com.example

import com.example.data.CatalogData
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
}
