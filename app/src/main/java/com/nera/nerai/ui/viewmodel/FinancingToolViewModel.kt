package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FinancingResult(
    val debtServiceCoverageRatio: Float, // DSCR (Target > 1.30x)
    val waccPercentage: Float, // Weighted Average Cost of Capital
    val annualDebtServiceMillion: Float,
    val bankabilityRating: String, // Fully Bankable, Requires Guarantee, High Risk
    val totalProjectCapExMillion: Float
)

class FinancingToolViewModel : ViewModel() {

    private val _debtRatioPercentage = MutableStateFlow(70f) // 70% Debt / 30% Equity
    val debtRatioPercentage: StateFlow<Float> = _debtRatioPercentage.asStateFlow()

    private val _interestRate = MutableStateFlow(5.5f) // %
    val interestRate: StateFlow<Float> = _interestRate.asStateFlow()

    private val _loanTenorYears = MutableStateFlow(20f) // Years
    val loanTenorYears: StateFlow<Float> = _loanTenorYears.asStateFlow()

    private val _govGuaranteePercentage = MutableStateFlow(50f) // %
    val govGuaranteePercentage: StateFlow<Float> = _govGuaranteePercentage.asStateFlow()

    fun updateDebtRatio(v: Float) { _debtRatioPercentage.value = v }
    fun updateInterestRate(v: Float) { _interestRate.value = v }
    fun updateLoanTenor(v: Float) { _loanTenorYears.value = v }
    fun updateGovGuarantee(v: Float) { _govGuaranteePercentage.value = v }

    fun calculateFinancing(): FinancingResult {
        val debtPct = _debtRatioPercentage.value / 100f
        val interest = _interestRate.value / 100f
        val tenor = _loanTenorYears.value
        val guarantee = _govGuaranteePercentage.value / 100f

        val totalCapEx = 1350f // $1,350M for 300 MWe SMR plant ($4,500/kW)
        val debtAmount = totalCapEx * debtPct
        val equityAmount = totalCapEx * (1f - debtPct)

        // Reduced interest with government loan guarantee
        val effectiveInterest = interest * (1f - 0.3f * guarantee)

        // Annual debt service estimate (simple amortization)
        val annualDebtService = (debtAmount / tenor) + (debtAmount * effectiveInterest * 0.5f)

        // Estimated net annual operating cash flow = $120M
        val annualCashFlow = 120f
        val dscr = annualCashFlow / annualDebtService.coerceAtLeast(1f)

        // WACC calculation (Equity cost = 12%)
        val wacc = (debtPct * effectiveInterest * (1f - 0.25f)) + ((1f - debtPct) * 0.12f)

        val rating = when {
            dscr >= 1.35f -> "Fully Bankable (Investment Grade)"
            dscr >= 1.15f -> "Bankable with Export Credit / Loan Guarantees"
            else -> "High Debt Risk (Requires Equity Injection)"
        }

        return FinancingResult(
            debtServiceCoverageRatio = dscr,
            waccPercentage = wacc * 100f,
            annualDebtServiceMillion = annualDebtService,
            bankabilityRating = rating,
            totalProjectCapExMillion = totalCapEx
        )
    }
}
