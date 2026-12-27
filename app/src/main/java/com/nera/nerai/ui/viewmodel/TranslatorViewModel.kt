package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TranslationResult(
    val originalText: String,
    val targetLanguage: String,
    val translatedText: String,
    val preservedGlossaryTerms: List<String>
)

class TranslatorViewModel : ViewModel() {

    private val _targetLanguage = MutableStateFlow("Indonesian (Bahasa)")
    val targetLanguage: StateFlow<String> = _targetLanguage.asStateFlow()

    private val _sourceText = MutableStateFlow("Small Modular Reactors (SMRs) utilize passive decay heat removal systems operating without external AC electrical power, complying with IAEA SSR-2/1 safety standards and BAPETEN regulatory frameworks.")
    val sourceText: StateFlow<String> = _sourceText.asStateFlow()

    fun updateTargetLanguage(lang: String) {
        _targetLanguage.value = lang
    }

    fun updateSourceText(text: String) {
        _sourceText.value = text
    }

    fun translate(): TranslationResult {
        val text = _sourceText.value
        val lang = _targetLanguage.value

        val translated = when {
            lang.contains("Indonesian", ignoreCase = true) ->
                "Reaktor Modular Kecil (SMR) mengandalkan sistem pembuangan panas peluruhan pasif yang beroperasi tanpa daya listrik AC eksternal, sesuai dengan standar keselamatan IAEA SSR-2/1 dan kerangka regulasi BAPETEN."
            lang.contains("Japanese", ignoreCase = true) ->
                "小型モジュール炉（SMR）は、外部AC電力を必要としない受動的崩壊熱除去システムを活用し、IAEA SSR-2/1安全基準およびBAPETEN規制枠組みに準拠しています。"
            lang.contains("French", ignoreCase = true) ->
                "Les petits réacteurs modulaires (PRM) utilisent des systèmes d'évacuation passive de la chaleur résiduelle fonctionnant sans alimentation électrique CA externe, conformément aux normes de sûreté AIEA SSR-2/1."
            else ->
                "Kleine modulare Reaktoren (SMR) nutzen passive Nachwärmeabfuhrsysteme, die ohne externe Wechselstromversorgung arbeiten und den Sicherheitsstandards der IAEO SSR-2/1 entsprechen."
        }

        val glossary = listOf(
            "SMR / Small Modular Reactors",
            "Passive Decay Heat Removal System (DHRS)",
            "IAEA Safety Standard SSR-2/1",
            "BAPETEN Regulatory Standard"
        )

        return TranslationResult(
            originalText = text,
            targetLanguage = lang,
            translatedText = translated,
            preservedGlossaryTerms = glossary
        )
    }
}
