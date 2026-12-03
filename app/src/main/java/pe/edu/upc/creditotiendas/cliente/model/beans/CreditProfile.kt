package pe.edu.upc.creditotiendas.cliente.model.beans

data class CreditProfileResponse(
    val id: Long,
    val userId: Long,
    val clientFullName: String?,
    val clientEmail: String?,
    val storeId: Long,
    val storeName: String?,
    val interestRate: Double,
    val rateType: String?,                  // NOMINAL | EFFECTIVE
    val capitalizationPeriod: String?,
    val lateInterestRate: Double,
    val lateInterestRateType: String?,
    val currencyId: Long?,
    val creditLimit: Double,
    val availableCredit: Double,
    val maxTermDays: Int,
    val cutoffDay: Int,
    val paymentDay: Int,
    val active: Boolean
)
