package pe.edu.upc.creditotiendas.cliente.model.beans

data class InstallmentResponse(
    val id: Long,
    val creditSaleId: Long,
    val number: Int,
    val dueDate: String,
    val capital: Double,
    val interest: Double,
    val fixedInstallment: Double,
    val remainingBalance: Double,
    val status: String,                     // PENDING | OVERDUE | PAID_ON_TIME | PAID_LATE
    val paymentDate: String?
)

data class ScheduledInstallment(
    val number: Int,
    val dueDate: String,
    val interest: Double,
    val capital: Double,
    val amount: Double,
    val remainingBalance: Double
)

data class PaymentPlanResponse(
    val financedCapital: Double,
    val fixedInstallment: Double,
    val totalInterest: Double,
    val totalToPay: Double,
    val installments: List<ScheduledInstallment>
)
