package com.example.data

/**
 * Mapeamento independente e determinístico de emojis semânticos para cada comando e combo.
 * Nunca altera o nome original (`record.cmd`), ID ou categoria do catálogo.
 */
object CommandEmojiMapper {

    private data class EmojiRule(
        val emoji: String,
        val keywords: List<String>,
    )

    // Regras ordenadas por especificidade para que comandos técnicos e combos
    // recebam um ícone coerente com sua finalidade principal.
    private val commandPriorityRules = listOf(
        EmojiRule(
            emoji = "⚡",
            keywords = listOf(
                "eletric", "elétric", "circuit", "bateria", "rele", "relé", "tensao", "tensão",
                "corrente", "fiacao", "fiação", "voltagem", "alternador", "ignicao", "ignição",
                "energia", "solar", "led", "eletron", "eletrôn",
            ),
        ),
        EmojiRule(
            emoji = "🔧",
            keywords = listOf(
                "mecanic", "mecânic", "oficina", "reparo", "conserto", "manutenc", "manutenç",
                "desmontag", "montag", "motor", "moto ", "carro", "automot", "peca", "peça",
                "valvula", "válvula", "rolamento", "torque", "ferramenta", "hydraulic", "hidraul",
                "bancada", "lubrific", "freio", "suspens", "engrenag",
            ),
        ),
        EmojiRule(
            emoji = "🔍",
            keywords = listOf(
                "rootcause", "fivewhys", "diagnost", "diagnóst", "causa raiz", "falha", "defeito",
                "troubleshoot", "debug", "auditor", "audit", "inspec", "inspeç", "investiga",
                "erro", "bug", "mistake", "validate",
            ),
        ),
        EmojiRule(
            emoji = "🧬",
            keywords = listOf(
                "anatomy", "anatom", "xray", "raio x", "raios x", "cutaway", "crosssection",
                "inside", "layers", "por dentro", "camada", "biolog", "medic", "saude", "saúde",
                "genet", "cientific", "científ", "microscop", "macroscop",
            ),
        ),
        EmojiRule(
            emoji = "📐",
            keywords = listOf(
                "explodedview", "vista explod", "prancha", "schematic", "esquemat", "esquemát",
                "blueprint", "wireframe", "arquitetura visual", "planta", "cad", "isometr",
                "technicaldrawing", "desenho tecnico", "desenho técnico", "scale", "escala",
            ),
        ),
        EmojiRule(
            emoji = "📊",
            keywords = listOf(
                "flowchart", "fluxograma", "diagram", "tabela", "table", "chart", "grafico",
                "gráfico", "infograph", "infográf", "matrix", "matriz", "spreadsheet", "planilha",
                "dataanalysis", "dados", "kpi", "metric", "timeline", "linha do tempo", "compar",
                "versus", "evolution", "cheatsheet", "sketchnote",
            ),
        ),
        EmojiRule(
            emoji = "📖",
            keywords = listOf(
                "manualtecnico", "manual", "sop", "pop", "procedimento", "guia", "handbook",
                "documentac", "documentaç", "checklist", "stepbystep", "passo a passo", "tutorial",
                "playbooks", "playbook", "wiki", "glossario", "glossário",
            ),
        ),
        EmojiRule(
            emoji = "🔬",
            keywords = listOf(
                "research", "pesquis", "factcheck", "sources", "fontes", "citations", "citação",
                "evidence", "evidenc", "paperexplainer", "artigo", "methodology", "findings",
                "journalist", "estudo de caso", "benchmark", "deepdive",
            ),
        ),
        EmojiRule(
            emoji = "📷",
            keywords = listOf(
                "photo", "foto", "restorephoto", "restauraç", "portrait", "retrato", "camera",
                "câmera", "lightfix", "lighting", "softbox", "goldenhour", "depthoffield",
                "skinreal", "denoise", "sharpen", "upscale", "productretouch", "removebackground",
                "beforeafter", "antes e depois", "carphoto", "facepreserve", "lens", "macrophoto",
            ),
        ),
        EmojiRule(
            emoji = "🎬",
            keywords = listOf(
                "video", "vídeo", "script30", "storyboard", "shotlist", "sceneplan", "cameraangle",
                "sounddesign", "voiceover", "reels", "tiktok", "youtube", "roteiro", "cinematic",
                "loopvideo", "videoprompt", "editing", "corte", "narracao", "narração", "film",
            ),
        ),
        EmojiRule(
            emoji = "💻",
            keywords = listOf(
                "code", "código", "codigo", "program", "python", "javascript", "typescript",
                "kotlin", "java", "sql", "api", "html", "css", "react", "android", "frontend",
                "backend", "git", "docker", "linux", "regex", "algoritm", "script", "refactor",
                "app", "software", "website", "site", "terminal", "json", "database", "banco de dados",
            ),
        ),
        EmojiRule(
            emoji = "🎓",
            keywords = listOf(
                "beginner", "teachme", "eli5", "feynman", "socratic", "analogy", "analogia",
                "practice", "aprend", "estud", "aula", "curso", "quiz", "flashcard", "mentor",
                "didatic", "didátic", "explic", "resumo de estudo", "revisão de prova", "exame",
            ),
        ),
        EmojiRule(
            emoji = "🎨",
            keywords = listOf(
                "pencilsketch", "inkdrawing", "crosshatching", "ilustraç", "ilustrac", "desenho",
                "sketch", "watercolor", "aquarela", "oilpainting", "anime", "cartoon", "vector",
                "3drender", "render", "art", "arte", "style", "estilo", "imageprompt", "palette",
                "paleta", "concept", "character", "personagem",
            ),
        ),
        EmojiRule(
            emoji = "🧩",
            keywords = listOf(
                "logo", "brand", "marca", "poster", "cartaz", "flyer", "banner", "mockup",
                "layout", "ui", "ux", "icon", "ícone", "typography", "tipografia", "packaging",
                "embalagem", "identity", "identidade visual", "card", "slide", "apresentaç",
            ),
        ),
        EmojiRule(
            emoji = "🛡️",
            keywords = listOf(
                "risk", "risco", "seguranç", "seguranc", "safety", "epi", "prevenc", "prevenç",
                "dosanddonts", "compliance", "lgpd", "privacidad", "backup", "proteç",
            ),
        ),
        EmojiRule(
            emoji = "💰",
            keywords = listOf(
                "budget", "orçamento", "orcamento", "preco", "preço", "pricing", "finance",
                "financ", "lucro", "custo", "proposta comercial", "businessmodel", "venda",
                "faturamento", "investiment", "economia",
            ),
        ),
        EmojiRule(
            emoji = "📣",
            keywords = listOf(
                "adcreative", "socialvisual", "headline", "cta", "anúncio", "anuncio", "marketing",
                "seo", "copy", "oferta", "funil", "launch", "lançament", "viralhook", "retention",
                "hashtag", "caption", "legenda", "contentcalendar", "repurpose", "persuas",
            ),
        ),
        EmojiRule(
            emoji = "✍️",
            keywords = listOf(
                "rewrite", "proofread", "shorten", "professional", "email", "e-mail", "mensagem",
                "texto", "redaç", "redac", "grammar", "gramát", "ortograf", "traduz", "translat",
                "summarize", "resum", "tom de voz", "carta", "artigo", "blog", "story", "crônica",
                "editor",
            ),
        ),
        EmojiRule(
            emoji = "🗂️",
            keywords = listOf(
                "kanban", "lean", "productivity", "produtividad", "roadmap", "prioritize",
                "actionplan", "plano de aç", "workflow", "pipeline", "journey", "jornada",
                "strategy", "estratég", "agenda", "rotina", "organiz", "gestão", "gestao",
                "projeto", "okr", "cronograma",
            ),
        ),
        EmojiRule(
            emoji = "🤖",
            keywords = listOf(
                "systemprompt", "masterprompt", "promptaudit", "promptengineer", "perguntarantes",
                "framework", "executemode", "critic", "counterargument", "ai ", "llm", "prompt",
                "instruç", "persona", "roleplay", "chainofthought", "fewshot",
            ),
        ),
        EmojiRule(
            emoji = "💡",
            keywords = listOf(
                "brainstorm", "compareideas", "proscons", "bestoption", "ideia", "criativ",
                "inovaç", "inovac", "decisionmatrix", "decisão", "decisao", "futuro", "cenário",
                "critique", "opinião", "insight", "soluç",
            ),
        ),
    )

    private val categoryFallbackEmojis = mapOf(
        "foto" to "📷",
        "imagem" to "🎨",
        "design" to "🧩",
        "diagramas" to "📐",
        "video" to "🎬",
        "conteudo" to "📱",
        "marketing" to "📣",
        "escrita" to "✍️",
        "aprender" to "🎓",
        "pesquisa" to "🔬",
        "analise" to "🔍",
        "negocios" to "💼",
        "codigo" to "💻",
        "ideias" to "💡",
        "prompts" to "🤖",
        "combos" to "⚙️",
    )

    /**
     * Retorna o emoji mais adequado para o comando ou combo fornecido.
     */
    fun emojiFor(record: CommandRecord): String {
        val haystack = buildString {
            append(record.cmd.lowercase())
            append(' ')
            append(record.sub.lowercase())
            append(' ')
            append(record.desc.lowercase())
        }
        return matchRule(haystack)
            ?: categoryFallbackEmojis[record.cat.lowercase()]
            ?: record.catEmoji.takeIf { it.isNotBlank() }
            ?: "🔹"
    }

    /**
     * Retorna um emoji discreto para nomes curtos de comandos relacionados (ex.: chips).
     */
    fun emojiForCommandName(cmd: String, fallback: String = "🔹"): String {
        val normalized = cmd.trim().lowercase()
        return matchRule(normalized) ?: fallback
    }

    private fun matchRule(normalizedText: String): String? {
        for (rule in commandPriorityRules) {
            if (rule.keywords.any { keyword -> normalizedText.contains(keyword) }) {
                return rule.emoji
            }
        }
        return null
    }
}
