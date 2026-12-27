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
     * Mapeamento por chave normalizada (`cmd.trim().lowercase()`).
     * Abrange 30 combos visuais/técnicos e 114 comandos individuais das mesmas
     * categorias (100% da categoria `diagramas` e comandos equivalentes).
     */
    private val previewsByCommandKey: Map<String, ComboVisualPreview> = mapOf(
        // === VISTA EXPLODIDA, DESMONTAGEM, MANUAIS E PROCEDIMENTOS ===
        // Combos
        "/manualtecnico + /stepbystep + /anatomy + /explodedview" to explodedManualPreview, // item 882
        "/manual + /stepbystep + /anatomy + /explodedview" to explodedManualPreview, // extra 6
        "/explodedview + /anatomy + /layers" to explodedManualPreview, // item 900
        "/expert + /stepbystep + /checklist + /mistakes" to explodedManualPreview, // item 879
        "/sop + /checklist + /manual" to explodedManualPreview, // item 901
        "/mistakes + /dosanddonts + /bestpractice" to explodedManualPreview, // item 903
        // Comandos individuais
        "/explodedview" to explodedManualPreview,
        "/teardown" to explodedManualPreview,
        "/partsdiagram" to explodedManualPreview,
        "/construction" to explodedManualPreview,
        "/materialcallout" to explodedManualPreview,
        "/annotated" to explodedManualPreview,
        "/manual" to explodedManualPreview,
        "/manualservico" to explodedManualPreview,
        "/manualtecnico" to explodedManualPreview,
        "/sop" to explodedManualPreview,
        "/playbook" to explodedManualPreview,
        "/desmontagem" to explodedManualPreview,
        "/blueprint" to explodedManualPreview,
        "/orthographic" to explodedManualPreview,
        "/dimensioned" to explodedManualPreview,
        "/footweartechpack" to explodedManualPreview,
        "/stepbystep" to explodedManualPreview,
        "/checklist" to explodedManualPreview,
        "/mistakes" to explodedManualPreview,
        "/dosanddonts" to explodedManualPreview,
        "/bestpractice" to explodedManualPreview,
        "/workshopscene" to explodedManualPreview,
        "/levitationrig" to explodedManualPreview,

        // === RAIO X, CORTE TRANSVERSAL, ANATOMIA INTERNA E CAMADAS ===
        // Combos
        "/xray + /inside + /cutaway + /anatomy + /layers + /cycle" to xrayCutawayPreview, // item 897
        "/expert + /research + /sources + /factcheck + /anatomy + /explodedview + /xray + /crosssection + /stepbystep + /checklist" to xrayCutawayPreview, // item 895
        // Comandos individuais
        "/xray" to xrayCutawayPreview,
        "/cutaway" to xrayCutawayPreview,
        "/crosssection" to xrayCutawayPreview,
        "/ghostedview" to xrayCutawayPreview,
        "/skeletalview" to xrayCutawayPreview,
        "/anatomy" to xrayCutawayPreview,
        "/3danatomy" to xrayCutawayPreview,
        "/inside" to xrayCutawayPreview,
        "/layers" to xrayCutawayPreview,
        "/layerview" to xrayCutawayPreview,
        "/layercut" to xrayCutawayPreview,
        "/microscopic" to xrayCutawayPreview,
        "/macroscopic" to xrayCutawayPreview,

        // === FLUXOGRAMA DE FALHAS, ESQUEMAS, PROCESSOS E MAPAS ===
        // Combos
        "/rootcause + /flowchart + /schematic" to faultFlowchartPreview, // item 899
        "/expert + /rootcause + /fivewhys + /actionplan + /factcheck" to faultFlowchartPreview, // item 877
        "/expert + /rootcause + /fivewhys + /actionplan" to faultFlowchartPreview, // extra 1
        "/analisar + /rootcause + /fivewhys + /actionplan + /stepbystep + /factcheck" to faultFlowchartPreview, // item 896
        "/risks + /riskmatrix + /dependencies" to faultFlowchartPreview, // item 902
        "/researchplan + /journalist + /evidencecheck" to faultFlowchartPreview, // item 906
        "/journey + /pipeline + /workflow" to faultFlowchartPreview, // item 919
        "/audit + /auditoriaprofunda" to faultFlowchartPreview, // extra 56
        // Comandos individuais
        "/flowchart" to faultFlowchartPreview,
        "/diagram" to faultFlowchartPreview,
        "/schematic" to faultFlowchartPreview,
        "/process" to faultFlowchartPreview,
        "/mindmap" to faultFlowchartPreview,
        "/conceptmap" to faultFlowchartPreview,
        "/map" to faultFlowchartPreview,
        "/network" to faultFlowchartPreview,
        "/ecosystem" to faultFlowchartPreview,
        "/journey" to faultFlowchartPreview,
        "/workflow" to faultFlowchartPreview,
        "/pipeline" to faultFlowchartPreview,
        "/decisiontree" to faultFlowchartPreview,
        "/rootcause" to faultFlowchartPreview,
        "/fivewhys" to faultFlowchartPreview,
        "/riskmatrix" to faultFlowchartPreview,
        "/dependencies" to faultFlowchartPreview,
        "/pareto" to faultFlowchartPreview,
        "/cycle" to faultFlowchartPreview,
        "/sourcemap" to faultFlowchartPreview,
        "/activesmap" to faultFlowchartPreview,
        "/shotsetup" to faultFlowchartPreview,
        "/lightingdiagram" to faultFlowchartPreview,
        "/floorplan" to faultFlowchartPreview,
        "/visualize" to faultFlowchartPreview,
        "/audit" to faultFlowchartPreview,
        "/auditoriaprofunda" to faultFlowchartPreview,
        "/lean" to faultFlowchartPreview,
        "/automation" to faultFlowchartPreview,
        "/automationplan" to faultFlowchartPreview,

        // === INFOGRÁFICO COMPARATIVO, ROADMAP, TABELAS, MATRIZES E DADOS ===
        // Combos
        "/comparison + /versus + /thenvsnow + /evolution + /timeline + /scale + /microscopic + /macroscopic" to comparisonInfographicPreview, // item 898
        "/cheatsheet + /sketchnote + /keypoints" to comparisonInfographicPreview, // item 907
        "/expert + /summarize + /table + /diagram" to comparisonInfographicPreview, // item 881
        "/dataanalysis + /spreadsheet + /chart + /insights + /matrixcompare" to comparisonInfographicPreview, // item 921
        "/dataanalysis + /spreadsheet + /chart + /insights" to comparisonInfographicPreview, // extra 20
        "/brainstorm + /compareideas + /proscons + /bestoption" to comparisonInfographicPreview, // item 890
        "/roadmap + /prioritize + /actionplan + /risks" to comparisonInfographicPreview, // item 891
        "/decisionmatrix + /assumptions + /validate" to comparisonInfographicPreview, // item 904
        "/kanbanflow + /lean + /productivity" to comparisonInfographicPreview, // item 908
        "/kpi + /metrics + /strategy" to comparisonInfographicPreview, // item 918
        "/businessmodel + /budget + /proposal" to comparisonInfographicPreview, // item 917
        "/businessmodel + /budget + /proposal + /decisionmatrix" to comparisonInfographicPreview, // item 920
        // Comandos individuais
        "/infographic" to comparisonInfographicPreview,
        "/comparison" to comparisonInfographicPreview,
        "/versus" to comparisonInfographicPreview,
        "/thenvsnow" to comparisonInfographicPreview,
        "/beforeafter" to comparisonInfographicPreview,
        "/evolution" to comparisonInfographicPreview,
        "/timeline" to comparisonInfographicPreview,
        "/timelineboard" to comparisonInfographicPreview,
        "/roadmap" to comparisonInfographicPreview,
        "/scale" to comparisonInfographicPreview,
        "/cheatsheet" to comparisonInfographicPreview,
        "/table" to comparisonInfographicPreview,
        "/spectable" to comparisonInfographicPreview,
        "/sizechart" to comparisonInfographicPreview,
        "/resultchart" to comparisonInfographicPreview,
        "/chart" to comparisonInfographicPreview,
        "/dashboard" to comparisonInfographicPreview,
        "/dashboardanalysis" to comparisonInfographicPreview,
        "/dataanalysis" to comparisonInfographicPreview,
        "/spreadsheet" to comparisonInfographicPreview,
        "/decisionmatrix" to comparisonInfographicPreview,
        "/matrixcompare" to comparisonInfographicPreview,
        "/swot" to comparisonInfographicPreview,
        "/heatmap" to comparisonInfographicPreview,
        "/metrics" to comparisonInfographicPreview,
        "/kpi" to comparisonInfographicPreview,
        "/kanbanflow" to comparisonInfographicPreview,
        "/kanban" to comparisonInfographicPreview,
        "/prioritize" to comparisonInfographicPreview,
        "/proscons" to comparisonInfographicPreview,
        "/compareideas" to comparisonInfographicPreview,

        // === DESENHO TÉCNICO A TRAÇO, ESBOÇOS, WIREFRAME E STORYBOARD ===
        // Combos
        "/pencilsketch + /inkdrawing + /crosshatching" to manualLineArtPreview, // item 916
        "/storyboard + /wireframe + /stickynotes" to manualLineArtPreview, // item 914
        // Comandos individuais
        "/pencilsketch" to manualLineArtPreview,
        "/inkdrawing" to manualLineArtPreview,
        "/crosshatching" to manualLineArtPreview,
        "/patentdrawing" to manualLineArtPreview,
        "/isometric" to manualLineArtPreview,
        "/isometricroom" to manualLineArtPreview,
        "/wireframe" to manualLineArtPreview,
        "/storyboard" to manualLineArtPreview,
        "/storyboardpro" to manualLineArtPreview,
        "/brandshootstoryboard" to manualLineArtPreview,
        "/cinematicsketch" to manualLineArtPreview,
        "/sketchnote" to manualLineArtPreview,
        "/handwritten" to manualLineArtPreview,
        "/stickynotes" to manualLineArtPreview,
        "/napkinsketch" to manualLineArtPreview,
        "/whiteboard" to manualLineArtPreview,
        "/architecture" to manualLineArtPreview,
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
