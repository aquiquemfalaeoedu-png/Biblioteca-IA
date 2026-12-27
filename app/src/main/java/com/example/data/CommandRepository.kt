package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.withContext

class CommandRepository(
    context: Context,
    private val dao: CommandDao,
) {
    private val appContext = context.applicationContext
    private val moshi: Moshi = Moshi.Builder().build()
    private val catalogAdapter = moshi.adapter(CatalogData::class.java)
    private val backupAdapter = moshi.adapter(BackupPayload::class.java).indent("  ")

    private val baseCatalogFlow = MutableStateFlow<CatalogData?>(null)
    private val baseKeysSet = MutableStateFlow<Set<String>>(emptySet())

    @Volatile
    private var lastSnapshot: CatalogSnapshot? = null

    suspend fun loadCatalogIfNeeded(): Result<Unit> = withContext(Dispatchers.IO) {
        if (baseCatalogFlow.value != null) return@withContext Result.success(Unit)
        runCatching {
            val rawJson = appContext.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = catalogAdapter.fromJson(rawJson)
                ?: throw IllegalStateException("Arquivo comandos.json inválido ou vazio.")
            baseKeysSet.value = buildBaseKeySet(parsed)
            baseCatalogFlow.value = parsed
        }
    }

    fun observeCatalog(): Flow<CatalogSnapshot> {
        return combine(
            baseCatalogFlow.filterNotNull(),
            dao.observeUserCommands(),
            dao.observeCommandMeta(),
        ) { base, userCommands, metas ->
            mergeCatalog(base, userCommands, metas).also { lastSnapshot = it }
        }
    }

    suspend fun saveCommand(draft: CommandDraft): CommandRecord = withContext(Dispatchers.IO) {
        val cleanCmd = TextSearch.ensureLeadingSlash(draft.cmd)
        val newKey = TextSearch.commandKey(cleanCmd)
        val originalKey = draft.originalKey
        val now = System.currentTimeMillis()
        val isKnownBase = baseKeysSet.value.contains(newKey)

        // If renaming a custom command, remove its old entry so it doesn't leave a duplicate
        if (originalKey != null && originalKey != newKey) {
            if (baseKeysSet.value.contains(originalKey)) {
                dao.upsertUserCommand(
                    UserCommandEntity(
                        commandKey = originalKey,
                        cmd = originalKey,
                        desc = "",
                        cat = draft.cat,
                        sub = draft.sub,
                        objetivosCsv = "",
                        uso = "",
                        passosJoined = "",
                        exemplo = "",
                        prompt = "",
                        dif = "",
                        isCombo = false,
                        isCustom = false,
                        isDeleted = true,
                        updatedAt = now,
                    ),
                )
            } else {
                dao.deleteUserCommand(originalKey)
            }
        }

        val normalizedObjectives = draft.objetivos
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .ifEmpty { listOf("Criar") }

        val resolvedIsCombo = draft.isCombo ?: (cleanCmd.contains(" + ") || draft.cat == "combos")
        val entity = UserCommandEntity(
            commandKey = newKey,
            cmd = cleanCmd,
            desc = draft.desc.trim(),
            cat = if (resolvedIsCombo && draft.cat.isBlank()) "combos" else draft.cat.ifBlank { "prompts" },
            sub = draft.sub.trim().ifBlank { if (resolvedIsCombo) "Combos" else "Geral" },
            objetivosCsv = normalizedObjectives.joinToString(LIST_DELIMITER),
            uso = draft.uso.trim(),
            passosJoined = "",
            exemplo = draft.exemplo.trim(),
            prompt = draft.prompt.trim(),
            dif = "",
            isCombo = resolvedIsCombo,
            isCustom = !isKnownBase,
            isDeleted = false,
            updatedAt = now,
        )
        dao.upsertUserCommand(entity)

        val base = baseCatalogFlow.value ?: error("Catálogo não carregado")
        val catMap = base.cats.associateBy { it.k }
        val meta = dao.getCommandMeta(newKey)
        toRecord(
            key = newKey,
            baseId = 0,
            cmd = entity.cmd,
            desc = entity.desc,
            cat = entity.cat,
            catInfo = catMap[entity.cat],
            sub = entity.sub,
            objetivos = normalizedObjectives,
            uso = entity.uso,
            passos = emptyList(),
            exemplo = entity.exemplo,
            prompt = entity.prompt,
            dif = "",
            sim = emptyList(),
            isCombo = entity.isCombo,
            isCustom = entity.isCustom,
            isModified = isKnownBase,
            meta = meta,
        )
    }

    data class DeletedSnapshot(
        val key: String,
        val previousEntity: UserCommandEntity?,
    )

    suspend fun deleteCommand(record: CommandRecord): DeletedSnapshot = withContext(Dispatchers.IO) {
        val previous = dao.getUserCommand(record.key)
        if (baseKeysSet.value.contains(record.key)) {
            dao.upsertUserCommand(
                UserCommandEntity(
                    commandKey = record.key,
                    cmd = record.cmd,
                    desc = record.desc,
                    cat = record.cat,
                    sub = record.sub,
                    objetivosCsv = record.objetivos.joinToString(LIST_DELIMITER),
                    uso = record.uso,
                    passosJoined = record.passos.joinToString(STEP_DELIMITER),
                    exemplo = record.exemplo,
                    prompt = record.prompt,
                    dif = record.dif,
                    isCombo = record.isCombo,
                    isCustom = false,
                    isDeleted = true,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        } else {
            dao.deleteUserCommand(record.key)
        }
        DeletedSnapshot(key = record.key, previousEntity = previous)
    }

    suspend fun undoDelete(snapshot: DeletedSnapshot) = withContext(Dispatchers.IO) {
        val prev = snapshot.previousEntity
        if (prev != null) {
            dao.upsertUserCommand(prev.copy(isDeleted = false))
        } else {
            dao.deleteUserCommand(snapshot.key)
        }
    }

    suspend fun restoreCommand(commandKey: String) = withContext(Dispatchers.IO) {
        dao.deleteUserCommand(commandKey)
    }

    suspend fun toggleFavorite(commandKey: String) = withContext(Dispatchers.IO) {
        val current = dao.getCommandMeta(commandKey) ?: CommandMetaEntity(commandKey = commandKey)
        dao.upsertCommandMeta(current.copy(isFavorite = !current.isFavorite))
    }

    suspend fun recordUsage(commandKey: String) = withContext(Dispatchers.IO) {
        val current = dao.getCommandMeta(commandKey) ?: CommandMetaEntity(commandKey = commandKey)
        dao.upsertCommandMeta(
            current.copy(
                lastUsedAt = System.currentTimeMillis(),
                useCount = current.useCount + 1,
            ),
        )
    }

    suspend fun buildBackupJson(): Pair<String, Int> = withContext(Dispatchers.IO) {
        loadCatalogIfNeeded()
        val base = baseCatalogFlow.value ?: error("Catálogo não carregado.")
        val userEntities = dao.getAllUserCommands()
        val metas = dao.getAllCommandMeta()
        val snapshot = lastSnapshot ?: mergeCatalog(base, userEntities, metas)

        val fullCommands = snapshot.commands.map { record ->
            BackupCommandEntry(
                cmd = record.cmd,
                desc = record.desc,
                cat = record.cat,
                sub = record.sub,
                objetivos = record.objetivos,
                uso = record.uso,
                passos = record.passos,
                exemplo = record.exemplo,
                prompt = record.prompt,
                dif = record.dif,
                isCombo = record.isCombo,
                isCustom = record.isCustom,
                isModified = record.isModified,
                isDeleted = false,
            )
        }

        val localChanges = userEntities.map { e ->
            BackupCommandEntry(
                cmd = e.cmd,
                desc = e.desc,
                cat = e.cat,
                sub = e.sub,
                objetivos = splitObjectives(e.objetivosCsv),
                uso = e.uso,
                passos = splitSteps(e.passosJoined),
                exemplo = e.exemplo,
                prompt = e.prompt,
                dif = e.dif,
                isCombo = e.isCombo,
                isCustom = e.isCustom,
                isModified = !e.isCustom && !e.isDeleted,
                isDeleted = e.isDeleted,
            )
        }

        val metaEntries = metas.map { m ->
            BackupMetaEntry(
                cmd = m.commandKey,
                isFavorite = m.isFavorite,
                lastUsedAt = m.lastUsedAt,
                useCount = m.useCount,
            )
        }

        val payload = BackupPayload(
            app = "Biblioteca IA",
            versao = 1,
            exportadoEm = System.currentTimeMillis(),
            totalComandos = fullCommands.size,
            comandos = fullCommands,
            alteracoesLocais = localChanges,
            metadados = metaEntries,
        )
        backupAdapter.toJson(payload) to fullCommands.size
    }

    suspend fun parseBackupJson(rawJson: String): Result<BackupImportPreview> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = backupAdapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("Arquivo JSON inválido.")
            val entries = if (payload.alteracoesLocais.isNotEmpty()) {
                payload.alteracoesLocais
            } else {
                payload.comandos.filter { it.isCustom || it.isModified || it.isDeleted }
            }
            val favCount = payload.metadados.count { it.isFavorite }
            BackupImportPreview(
                payload = payload,
                customOrModifiedCount = entries.size,
                favoriteCount = favCount,
                totalCommandsInFile = payload.comandos.size.coerceAtLeast(entries.size),
            )
        }
    }

    suspend fun applyBackup(preview: BackupImportPreview, replaceAll: Boolean) = withContext(Dispatchers.IO) {
        val payload = preview.payload
        val now = System.currentTimeMillis()
        val entriesToRestore = if (payload.alteracoesLocais.isNotEmpty()) {
            payload.alteracoesLocais
        } else {
            payload.comandos.filter { it.isCustom || it.isModified || it.isDeleted }
        }

        if (replaceAll) {
            dao.clearUserCommands()
            dao.clearCommandMeta()
        }

        val entities = entriesToRestore.map { e ->
            val key = TextSearch.commandKey(e.cmd)
            UserCommandEntity(
                commandKey = key,
                cmd = TextSearch.ensureLeadingSlash(e.cmd),
                desc = e.desc,
                cat = e.cat.ifBlank { "prompts" },
                sub = e.sub.ifBlank { "Geral" },
                objetivosCsv = e.objetivos.joinToString(LIST_DELIMITER),
                uso = e.uso,
                passosJoined = e.passos.joinToString(STEP_DELIMITER),
                exemplo = e.exemplo,
                prompt = e.prompt,
                dif = e.dif,
                isCombo = e.isCombo,
                isCustom = e.isCustom || !baseKeysSet.value.contains(key),
                isDeleted = e.isDeleted,
                updatedAt = now,
            )
        }
        if (entities.isNotEmpty()) {
            dao.upsertUserCommands(entities)
        }

        val metaMap = if (replaceAll) {
            mutableMapOf()
        } else {
            dao.getAllCommandMeta().associateBy { it.commandKey }.toMutableMap()
        }
        for (m in payload.metadados) {
            val key = TextSearch.commandKey(m.cmd)
            val existing = metaMap[key]
            metaMap[key] = CommandMetaEntity(
                commandKey = key,
                isFavorite = if (replaceAll) m.isFavorite else (m.isFavorite || existing?.isFavorite == true),
                lastUsedAt = maxOf(m.lastUsedAt, existing?.lastUsedAt ?: 0L),
                useCount = maxOf(m.useCount, existing?.useCount ?: 0),
            )
        }
        if (metaMap.isNotEmpty()) {
            dao.upsertCommandMetas(metaMap.values.toList())
        }
    }

    private fun buildBaseKeySet(base: CatalogData): Set<String> {
        val keys = HashSet<String>(base.items.size + base.combos.size)
        base.items.forEach { keys.add(TextSearch.commandKey(it.cmd)) }
        base.combos.forEach { keys.add(TextSearch.commandKey(it.cmd)) }
        return keys
    }

    private fun mergeCatalog(
        base: CatalogData,
        userCommands: List<UserCommandEntity>,
        metas: List<CommandMetaEntity>,
    ): CatalogSnapshot {
        val catMap = base.cats.associateBy { it.k }
        val userMap = userCommands.associateBy { it.commandKey }
        val metaMap = metas.associateBy { it.commandKey }

        val comboKeys = HashSet<String>()
        base.combos.forEach { comboKeys.add(TextSearch.commandKey(it.cmd)) }

        val records = LinkedHashMap<String, CommandRecord>(base.items.size + base.combos.size + userCommands.size)
        val extraObjectiveSet = LinkedHashSet<String>()

        // 1. Base items (923)
        for (item in base.items) {
            val key = TextSearch.commandKey(item.cmd)
            val override = userMap[key]
            if (override?.isDeleted == true) continue

            val meta = metaMap[key]
            val catKey = override?.cat ?: item.cat
            val catInfo = catMap[catKey]
            val objs = if (override != null) {
                splitObjectives(override.objetivosCsv).ifEmpty { item.objetivos }
            } else {
                item.objetivos
            }
            extraObjectiveSet.addAll(objs)

            records[key] = toRecord(
                key = key,
                baseId = item.id,
                cmd = override?.cmd ?: item.cmd,
                desc = override?.desc ?: item.desc,
                cat = catKey,
                catInfo = catInfo,
                sub = override?.sub ?: item.sub,
                objetivos = objs,
                uso = override?.uso?.ifEmpty { item.uso } ?: item.uso,
                passos = override?.passosJoined?.takeIf { it.isNotBlank() }?.let(::splitSteps) ?: item.passos,
                exemplo = override?.exemplo?.ifEmpty { item.exemplo } ?: item.exemplo,
                prompt = override?.prompt ?: item.prompt,
                dif = override?.dif?.ifEmpty { item.dif } ?: item.dif,
                sim = item.sim,
                isCombo = item.cat == "combos" || comboKeys.contains(key),
                isCustom = false,
                isModified = override != null,
                meta = meta,
            )
        }

        // 2. Extra combos not already present in base.items (all 56 combos preserved)
        for (combo in base.combos) {
            val key = TextSearch.commandKey(combo.cmd)
            if (records.containsKey(key)) continue
            val override = userMap[key]
            if (override?.isDeleted == true) continue

            val meta = metaMap[key]
            val catKey = override?.cat ?: "combos"
            val catInfo = catMap[catKey]
            val descText = listOf(combo.uso, combo.quando).filter { it.isNotBlank() }.joinToString(" — ")
            val objs = if (override != null) {
                splitObjectives(override.objetivosCsv).ifEmpty { inferComboObjectives(combo, records) }
            } else {
                inferComboObjectives(combo, records)
            }
            extraObjectiveSet.addAll(objs)

            records[key] = toRecord(
                key = key,
                baseId = 10_000 + combo.id,
                cmd = override?.cmd ?: combo.cmd,
                desc = override?.desc ?: descText,
                cat = catKey,
                catInfo = catInfo,
                sub = override?.sub ?: "Combos",
                objetivos = objs,
                uso = override?.uso?.ifEmpty { combo.informar } ?: combo.informar,
                passos = override?.passosJoined?.takeIf { it.isNotBlank() }?.let(::splitSteps) ?: combo.passos,
                exemplo = override?.exemplo?.ifEmpty { combo.ex } ?: combo.ex,
                prompt = override?.prompt ?: combo.prompt,
                dif = override?.dif ?: "",
                sim = emptyList(),
                isCombo = true,
                isCustom = false,
                isModified = override != null,
                meta = meta,
            )
        }

        // 3. Pure user-created custom commands (newest first)
        val customEntities = userCommands
            .filter { !it.isDeleted && !records.containsKey(it.commandKey) && !baseKeysSet.value.contains(it.commandKey) }
            .sortedByDescending { it.updatedAt }

        val customRecords = mutableListOf<CommandRecord>()
        for (e in customEntities) {
            val catInfo = catMap[e.cat]
            val objs = splitObjectives(e.objetivosCsv).ifEmpty { listOf("Criar") }
            extraObjectiveSet.addAll(objs)
            val meta = metaMap[e.commandKey]
            customRecords.add(
                toRecord(
                    key = e.commandKey,
                    baseId = -1,
                    cmd = e.cmd,
                    desc = e.desc,
                    cat = e.cat,
                    catInfo = catInfo,
                    sub = e.sub,
                    objetivos = objs,
                    uso = e.uso,
                    passos = splitSteps(e.passosJoined),
                    exemplo = e.exemplo,
                    prompt = e.prompt,
                    dif = e.dif,
                    sim = emptyList(),
                    isCombo = e.isCombo,
                    isCustom = true,
                    isModified = false,
                    meta = meta,
                ),
            )
        }

        val allRecords = customRecords + records.values
        val sortedObjectives = buildList {
            for (preferred in TextSearch.preferredObjectiveOrder) {
                if (extraObjectiveSet.remove(preferred)) add(preferred)
            }
            addAll(extraObjectiveSet.sorted())
        }

        return CatalogSnapshot(
            categories = base.cats,
            commands = allRecords,
            allObjectives = sortedObjectives,
            sinonimos = base.sinonimos,
            totalActiveCommands = allRecords.size,
            totalCombos = allRecords.count { it.isCombo },
        )
    }

    private fun inferComboObjectives(
        combo: CatalogCombo,
        existingByKey: Map<String, CommandRecord>,
    ): List<String> {
        val found = LinkedHashSet<String>()
        for (part in combo.cmds) {
            existingByKey[TextSearch.commandKey(part)]?.objetivos?.forEach { found.add(it) }
        }
        return if (found.isEmpty()) listOf("Criar") else found.take(3)
    }

    private fun toRecord(
        key: String,
        baseId: Int,
        cmd: String,
        desc: String,
        cat: String,
        catInfo: CatalogCategory?,
        sub: String,
        objetivos: List<String>,
        uso: String,
        passos: List<String>,
        exemplo: String,
        prompt: String,
        dif: String,
        sim: List<SimGroup>,
        isCombo: Boolean,
        isCustom: Boolean,
        isModified: Boolean,
        meta: CommandMetaEntity?,
    ): CommandRecord {
        val catName = catInfo?.n ?: cat
        val catEmoji = catInfo?.e ?: "✨"
        val searchBlob = TextSearch.normalize(
            buildString {
                append(cmd).append(' ')
                append(desc).append(' ')
                append(prompt).append(' ')
                append(exemplo).append(' ')
                append(sub).append(' ')
                append(catName).append(' ')
                append(catInfo?.syn.orEmpty()).append(' ')
                append(objetivos.joinToString(" ")).append(' ')
                append(uso)
            },
        )
        return CommandRecord(
            key = key,
            baseId = baseId,
            cmd = cmd,
            desc = desc,
            cat = cat,
            catName = catName,
            catEmoji = catEmoji,
            sub = sub,
            objetivos = objetivos,
            uso = uso,
            passos = passos,
            exemplo = exemplo,
            prompt = prompt,
            dif = dif,
            sim = sim,
            isCombo = isCombo,
            isCustom = isCustom,
            isModified = isModified,
            isFavorite = meta?.isFavorite == true,
            lastUsedAt = meta?.lastUsedAt ?: 0L,
            useCount = meta?.useCount ?: 0,
            searchBlob = searchBlob,
        )
    }

    private fun splitObjectives(csv: String): List<String> =
        csv.split(LIST_DELIMITER).map { it.trim() }.filter { it.isNotEmpty() }

    private fun splitSteps(raw: String): List<String> =
        raw.split(STEP_DELIMITER).map { it.trim() }.filter { it.isNotEmpty() }

    companion object {
        private const val ASSET_FILE_NAME = "comandos.json"
        private const val LIST_DELIMITER = "||"
        private const val STEP_DELIMITER = "\n@@\n"
    }
}
