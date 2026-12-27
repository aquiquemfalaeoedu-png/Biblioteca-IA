package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CatalogData(
    val versao: Int = 1,
    val cats: List<CatalogCategory> = emptyList(),
    val items: List<CatalogItem> = emptyList(),
    val combos: List<CatalogCombo> = emptyList(),
    val sinonimos: Map<String, List<String>> = emptyMap(),
)

@JsonClass(generateAdapter = true)
data class CatalogCategory(
    val k: String,
    val e: String,
    val n: String,
    val syn: String = "",
    val ctx: String = "",
)

@JsonClass(generateAdapter = true)
data class SimGroup(
    val g: String = "",
    val c: List<String> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CatalogItem(
    val id: Int,
    val cmd: String,
    val desc: String,
    val cat: String,
    val sub: String,
    val uso: String = "",
    val orig: String = "",
    val passos: List<String> = emptyList(),
    val dif: String = "",
    val exemplo: String = "",
    val prompt: String = "",
    val objetivos: List<String> = emptyList(),
    val sim: List<SimGroup> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CatalogCombo(
    val id: Int,
    val cmd: String,
    val cmds: List<String> = emptyList(),
    val uso: String = "",
    val quando: String = "",
    val prompt: String = "",
    val passos: List<String> = emptyList(),
    val informar: String = "",
    val tema: String = "",
    val ex: String = "",
    val variante: String = "",
    val fmt: String = "",
)

@JsonClass(generateAdapter = true)
data class BackupCommandEntry(
    val cmd: String,
    val desc: String,
    val cat: String,
    val sub: String,
    val objetivos: List<String> = emptyList(),
    val uso: String = "",
    val passos: List<String> = emptyList(),
    val exemplo: String = "",
    val prompt: String = "",
    val dif: String = "",
    val isCombo: Boolean = false,
    val isCustom: Boolean = false,
    val isModified: Boolean = false,
    val isDeleted: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class BackupMetaEntry(
    val cmd: String,
    val isFavorite: Boolean = false,
    val lastUsedAt: Long = 0L,
    val useCount: Int = 0,
)

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val app: String = "Biblioteca IA",
    val versao: Int = 1,
    val exportadoEm: Long = 0L,
    val totalComandos: Int = 0,
    val comandos: List<BackupCommandEntry> = emptyList(),
    val alteracoesLocais: List<BackupCommandEntry> = emptyList(),
    val metadados: List<BackupMetaEntry> = emptyList(),
)

data class CommandRecord(
    val key: String,
    val baseId: Int,
    val cmd: String,
    val desc: String,
    val cat: String,
    val catName: String,
    val catEmoji: String,
    val sub: String,
    val objetivos: List<String>,
    val uso: String,
    val passos: List<String>,
    val exemplo: String,
    val prompt: String,
    val dif: String,
    val sim: List<SimGroup>,
    val isCombo: Boolean,
    val isCustom: Boolean,
    val isModified: Boolean,
    val isFavorite: Boolean,
    val lastUsedAt: Long,
    val useCount: Int,
    val searchBlob: String,
) {
    fun resolvedPrompt(customTopic: String): String {
        val trimmed = customTopic.trim().trimEnd('.')
        if (trimmed.isEmpty()) return prompt
        return if (prompt.contains("[SEU TEMA]", ignoreCase = true)) {
            prompt.replace(Regex("\\[SEU TEMA\\]", RegexOption.IGNORE_CASE), trimmed)
        } else if (prompt.contains("[tema]", ignoreCase = true)) {
            prompt.replace(Regex("\\[tema\\]", RegexOption.IGNORE_CASE), trimmed)
        } else {
            "$prompt\nTema: $trimmed."
        }
    }

    fun combinedCopyText(customTopic: String): String {
        val fullPrompt = resolvedPrompt(customTopic)
        return "$cmd\n\n$fullPrompt"
    }
}

data class CatalogSnapshot(
    val categories: List<CatalogCategory>,
    val commands: List<CommandRecord>,
    val allObjectives: List<String>,
    val sinonimos: Map<String, List<String>>,
    val totalActiveCommands: Int,
    val totalCombos: Int,
)

data class CommandDraft(
    val originalKey: String? = null,
    val cmd: String,
    val cat: String,
    val sub: String,
    val objetivos: List<String>,
    val desc: String,
    val exemplo: String,
    val prompt: String,
    val uso: String = "",
    val isCombo: Boolean? = null,
)

data class BackupImportPreview(
    val payload: BackupPayload,
    val customOrModifiedCount: Int,
    val favoriteCount: Int,
    val totalCommandsInFile: Int,
)
