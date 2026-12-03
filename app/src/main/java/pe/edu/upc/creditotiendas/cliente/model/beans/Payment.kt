package pe.edu.upc.creditotiendas.cliente.model.beans

data class InstallmentPaymentDueResponse(
    val installmentId: Long,
    val number: Int,
    val dueDate: String,
    val daysLate: Int,
    val lateFee: Double,
    val interest: Double,
    val capital: Double,
    val total: Double
)

data class RegisterPaymentRequest(
    val installmentIds: List<Long>,
    val paymentDate: String,
    val paymentMethod: String,
    val reference: String? = null
)

data class PaymentAllocation(
    val installmentId: Long,
    val lateFeeAmount: Double,
    val interestAmount: Double,
    val capitalAmount: Double
)

data class PaymentResponse(
    val id: Long,
    val creditProfileId: Long,
    val totalAmount: Double,
    val paymentDate: String,
    val paymentMethod: String?,
    val reference: String?,
    val registeredAt: String?,
    val allocations: List<PaymentAllocation>
)
