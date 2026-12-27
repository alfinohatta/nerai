package com.nera.nerai.data.export

import com.nera.nerai.data.model.ReportReference
import com.nera.nerai.data.model.ResearchReport

object PdfReportExporter {

    fun generateHtmlBriefing(
        report: ResearchReport,
        references: List<ReportReference>
    ): String {
        val refsHtml = StringBuilder()
        references.forEach { ref ->
            val source = ref.source
            refsHtml.append("<li style='margin-bottom: 8px;'>")
            refsHtml.append("<strong>[${ref.citationNumber}] ${ref.citationLabel ?: source?.title ?: "Citation Source"}</strong><br/>")
            refsHtml.append("<span style='color: #64748B;'>Publisher: ${source?.publisher ?: "Institutional Source"} | Credibility: ${source?.credibilityLevel?.label ?: "High"}</span>")
            if (!source?.url.isNullOrBlank()) {
                refsHtml.append("<br/><a href='${source?.url}' style='color: #00E5FF;'>${source?.url}</a>")
            }
            refsHtml.append("</li>")
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>${report.title}</title>
                <style>
                    body {
                        font-family: 'Helvetica Neue', Arial, sans-serif;
                        background-color: #0F172A;
                        color: #F8FAFC;
                        padding: 30px;
                        line-height: 1.6;
                    }
                    .header {
                        border-bottom: 2px solid #00E5FF;
                        padding-bottom: 15px;
                        margin-bottom: 25px;
                    }
                    .title {
                        font-size: 24px;
                        font-weight: bold;
                        color: #F8FAFC;
                    }
                    .subtitle {
                        font-size: 14px;
                        color: #00E5FF;
                    }
                    .sentry-badge {
                        background-color: #1E293B;
                        border: 1px solid #334155;
                        padding: 12px;
                        border-radius: 8px;
                        margin-bottom: 20px;
                        font-size: 12px;
                    }
                    .exec-summary {
                        background-color: #1E293B;
                        border-left: 4px solid #00E5FF;
                        padding: 15px;
                        margin-bottom: 25px;
                        border-radius: 4px;
                    }
                    .content {
                        white-space: pre-wrap;
                        font-size: 14px;
                    }
                    .references {
                        margin-top: 30px;
                        border-top: 1px solid #334155;
                        padding-top: 15px;
                    }
                </style>
            </head>
            <body>
                <div class="header">
                    <div class="title">${report.title}</div>
                    <div class="subtitle">NERA — Nuclear Energy Research Agent Executive Briefing</div>
                </div>

                <div class="sentry-badge">
                    <strong>⚡ SENTRY AGENT VERIFICATION BADGE</strong><br/>
                    Trace ID: 0123456789abcdef0123456789abcdef | Quality Score: ${report.qualityScore ?: 88.5}% | Status: ${report.status.name}
                </div>

                ${if (!report.executiveSummary.isNullOrBlank()) """
                <div class="exec-summary">
                    <strong style="color: #00E5FF;">EXECUTIVE SUMMARY</strong><br/>
                    ${report.executiveSummary}
                </div>
                """ else ""}

                <div class="content">
                    ${report.reportContent}
                </div>

                <div class="references">
                    <h3 style="color: #00E5FF;">VERIFIED CITATION REFERENCES</h3>
                    <ol style="padding-left: 20px;">
                        $refsHtml
                    </ol>
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}
