package com.nera.nerai.data.export

import com.nera.nerai.data.model.ReportReference

object BibTexExporter {

    fun generateBibTex(references: List<ReportReference>): String {
        val sb = StringBuilder()
        sb.append("% ==========================================================\n")
        sb.append("% NERA (Nuclear Energy Research Agent) Generated Citations\n")
        sb.append("% ==========================================================\n\n")

        references.forEachIndexed { index, ref ->
            val source = ref.source
            val citeKey = "nera_ref_${ref.citationNumber}_${source?.publisher?.lowercase()?.replace(" ", "") ?: "inst"}"

            sb.append("@techreport{$citeKey,\n")
            sb.append("  author      = {${source?.authors?.joinToString(" and ") ?: source?.publisher ?: "Nuclear Research Institution"}},\n")
            sb.append("  title       = {${source?.title ?: ref.citationLabel ?: "Research Report"}},\n")
            sb.append("  institution = {${source?.publisher ?: "Nuclear Energy Agency"}},\n")
            if (!source?.publicationDate.isNullOrBlank()) {
                sb.append("  year        = {${source?.publicationDate?.take(4)}},\n")
            }
            if (!source?.url.isNullOrBlank()) {
                sb.append("  url         = {${source?.url}},\n")
            }
            if (!source?.doi.isNullOrBlank()) {
                sb.append("  doi         = {${source?.doi}},\n")
            }
            sb.append("  note        = {Retrieved via NERA Autonomous Nuclear Research Agent}\n")
            sb.append("}\n\n")
        }

        return sb.toString()
    }
}
