package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Prévia visual ilustrativa associada a um combo técnico/visual.
 * Todas as imagens são empacotadas offline em `res/drawable/` e carregadas
 * somente quando o usuário expande "Ver detalhes".
 */
data class ComboVisualPreview(
    @DrawableRes val drawableResId: Int,
    val title: String,
    val caption: String,
    val kindLabel: String,
)

/**
 * Estrutura de dados independente que vincula combos às suas prévias visuais.
 * Para adicionar novas imagens no futuro, basta registrar uma entrada neste mapa
 * sem alterar a lógica principal da interface.
 */
object ComboVisualPreviews {

    private val explodedManualPreview = ComboVisualPreview(
        drawableResId = R.drawable.img_preview_exploded_view,
        title = "Prancha em vista explodida",
        caption = "Exemplo ilustrativo do estilo esperado: peças separadas, alinhadas em eixo e indicadas por linhas de chamada, sem medidas ou especificações inventadas.",
        kindLabel = "Vista explodida / Manual",
    )

    private val xrayCutawayPreview = ComboVisualPreview(
        drawableResId = R.drawable.img_preview_xray_cutaway,
        title = "Corte interno e visão em raio X",
        caption = "Exemplo ilustrativo do estilo esperado: carcaça translúcida revelando componentes internos e sua organização funcional, sem valores técnicos fictícios.",
        kindLabel = "Raio X / Corte transversal",
    )

    private val faultFlowchartPreview = ComboVisualPreview(
        drawableResId = R.drawable.img_preview_fault_flowchart,
        title = "Fluxograma de diagnóstico de falhas",
        caption = "Exemplo ilustrativo da estrutura esperada: etapas organizadas com decisões de sim/não e setas direcionais para isolar a causa provável de um problema.",
        kindLabel = "Diagrama / Fluxograma",
    )

    private val comparisonInfographicPreview = ComboVisualPreview(
        drawableResId = R.drawable.img_preview_comparison_infographic,
        title = "Comparação visual e linha do tempo",
        caption = "Exemplo ilustrativo da diagramação esperada: blocos comparativos lado a lado conectados a uma linha de evolução com marcos visuais claros.",
        kindLabel = "Infográfico / Comparativo",
    )

    private val manualLineArtPreview = ComboVisualPreview(
        drawableResId = R.drawable.img_preview_manual_sketch,
        title = "Ilustração técnica a traço",
        caption = "Exemplo ilustrativo do estilo esperado: desenho linear em nanquim com hachuras de sombreamento, no padrão clássico de manuais técnicos impressos.",
        kindLabel = "Desenho a traço / Manual",
    )

    /**
     * Mapeamento auditado por chave normalizada (`cmd.trim().lowercase()`).
     * Apenas 31 itens (8 combos + 23 comandos) cuja saída visual corresponde
     * diretamente às 5 ilustrações empacotadas offline, evitando repetições
     * em comandos genéricos, textuais ou de outros formatos visuais.
     */
    private val previewsByCommandKey: Map<String, ComboVisualPreview> = mapOf(
        // === VISTA EXPLODIDA E DESMONTAGEM DE PEÇAS (6 itens) ===
        // Combos
        "/manualtecnico + /stepbystep + /anatomy + /explodedview" to explodedManualPreview, // item 882
        "/manual + /stepbystep + /anatomy + /explodedview" to explodedManualPreview, // extra 6
        "/explodedview + /anatomy + /layers" to explodedManualPreview, // item 900
        // Comandos individuais
        "/explodedview" to explodedManualPreview,
        "/teardown" to explodedManualPreview,
        "/partsdiagram" to explodedManualPreview,

        // === RAIO X, CORTE TRANSVERSAL E INTERIOR (8 itens) ===
        // Combos
        "/xray + /inside + /cutaway + /anatomy + /layers + /cycle" to xrayCutawayPreview, // item 897
        "/expert + /research + /sources + /factcheck + /anatomy + /explodedview + /xray + /crosssection + /stepbystep + /checklist" to xrayCutawayPreview, // item 895
        // Comandos individuais
        "/xray" to xrayCutawayPreview,
        "/cutaway" to xrayCutawayPreview,
        "/crosssection" to xrayCutawayPreview,
        "/ghostedview" to xrayCutawayPreview,
        "/inside" to xrayCutawayPreview,
        "/layercut" to xrayCutawayPreview,

        // === FLUXOGRAMA DE DECISÃO E FALHAS (3 itens) ===
        // Combo
        "/rootcause + /flowchart + /schematic" to faultFlowchartPreview, // item 899
        // Comandos individuais
        "/flowchart" to faultFlowchartPreview,
        "/decisiontree" to faultFlowchartPreview,

        // === INFOGRÁFICO COMPARATIVO E LINHA DO TEMPO (9 itens) ===
        // Combo
        "/comparison + /versus + /thenvsnow + /evolution + /timeline + /scale + /microscopic + /macroscopic" to comparisonInfographicPreview, // item 898
        // Comandos individuais
        "/infographic" to comparisonInfographicPreview,
        "/comparison" to comparisonInfographicPreview,
        "/versus" to comparisonInfographicPreview,
        "/thenvsnow" to comparisonInfographicPreview,
        "/beforeafter" to comparisonInfographicPreview,
        "/evolution" to comparisonInfographicPreview,
        "/timeline" to comparisonInfographicPreview,
        "/timelineboard" to comparisonInfographicPreview,

        // === DESENHO TÉCNICO A TRAÇO / HACHURA (5 itens) ===
        // Combo
        "/pencilsketch + /inkdrawing + /crosshatching" to manualLineArtPreview, // item 916
        // Comandos individuais
        "/pencilsketch" to manualLineArtPreview,
        "/inkdrawing" to manualLineArtPreview,
        "/crosshatching" to manualLineArtPreview,
        "/patentdrawing" to manualLineArtPreview,
    )

    fun forRecord(record: CommandRecord): ComboVisualPreview? {
        return forCommandKey(record.cmd)
    }

    fun forCommandKey(cmd: String): ComboVisualPreview? {
        val normalized = cmd.trim().lowercase()
        return previewsByCommandKey[normalized]
    }

    fun allMappedKeys(): Set<String> = previewsByCommandKey.keys
}
