package com.example.data

import java.text.Normalizer
import java.util.Locale

object TextSearch {
    private val combiningMarks = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val whitespace = Regex("\\s+")

    fun normalize(value: String): String {
        if (value.isBlank()) return ""
        val decomposed = Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        return combiningMarks.replace(decomposed, "").trim()
    }

    fun commandKey(rawCmd: String): String = normalize(rawCmd).replace(whitespace, " ")

    fun ensureLeadingSlash(rawCmd: String): String {
        val trimmed = rawCmd.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("/") || trimmed.contains(" + ")) trimmed else "/$trimmed"
    }

    fun tokenize(query: String): List<String> {
        val normalized = normalize(query)
        if (normalized.isEmpty()) return emptyList()
        return normalized.split(whitespace).filter { it.isNotBlank() }
    }

    /**
     * Checks whether every query token matches either directly or via a synonym
     * extracted from the catalog's synonym dictionary.
     */
    fun matches(
        tokens: List<String>,
        record: CommandRecord,
        sinonimos: Map<String, List<String>>,
    ): Boolean {
        if (tokens.isEmpty()) return true
        val blob = record.searchBlob
        return tokens.all { token ->
            val bare = token.removePrefix("/")
            if (blob.contains(token) || (bare.isNotEmpty() && blob.contains(bare))) {
                true
            } else {
                val related = sinonimos[bare].orEmpty()
                related.any { syn -> blob.contains(normalize(syn)) }
            }
        }
    }

    val preferredObjectiveOrder = listOf(
        "Resumir",
        "Criar",
        "Corrigir",
        "Analisar",
        "Ideias",
        "Código",
        "Diagnosticar",
        "Editar Foto",
        "Vídeo",
        "Diagramas",
        "Vender",
        "Estudar",
        "Pesquisar",
        "Organizar",
        "Escrever",
        "Conteúdo",
        "Prompts",
    )
}
