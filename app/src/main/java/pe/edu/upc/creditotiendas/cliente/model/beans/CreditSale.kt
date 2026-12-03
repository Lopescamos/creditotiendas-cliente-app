package pe.edu.upc.creditotiendas.cliente.model.beans

data class SaleLineItem(
    val productId: Long,
    val quantity: Double,
    val unitPrice: Double,
    val subtotal: Double
)

data class CreditSaleResponse(
    val id: Long,
    val creditProfileId: Long,
    val saleDate: String?,
    val totalAmount: Double,
    val modality: String,                   // SINGLE_PAYMENT | INSTALLMENTS
    val termDays: Int,
    val graceDays: Int,
    val installmentCount: Int,
    val fixedInstallment: Double,
    val financedCapital: Double,
    val interestRateSnapshot: Double?,
    val rateTypeSnapshot: String?,
    val capitalizationPeriodSnapshot: String?,
    val lateInterestRateSnapshot: Double?,
    val lateInterestRateTypeSnapshot: String?,
    val status: String,                     // ACTIVE | OVERDUE | PAID_ON_TIME | PAID_LATE
    val originPurchaseRequestId: Long?,
    val details: List<SaleLineItem>?
)
