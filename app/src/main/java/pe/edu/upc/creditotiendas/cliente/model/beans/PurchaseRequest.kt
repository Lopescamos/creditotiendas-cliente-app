package pe.edu.upc.creditotiendas.cliente.model.beans

data class PurchaseRequestEligibilityResponse(
    val eligible: Boolean,
    val failures: List<String>?
)

data class PurchaseRequestItem(val productId: Long, val quantity: Int)

data class CreatePurchaseRequest(val items: List<PurchaseRequestItem>)

data class PurchaseRequestResponse(
    val id: Long,
    val creditProfileId: Long,
    val requestedAt: String,
    val status: String,                     // PENDING | APPROVED | REJECTED
    val rejectionReason: String?,
    val respondedAt: String?,
    val generatedSaleId: Long?,
    val totalAmount: Double,
    val details: List<SaleLineItem>?
)
