package com.s6.manager.network

data class ApiEnvelope<T>(
    val ok: Boolean,
    val data: T? = null,
    val error: String? = null
)

data class UnitDto(
    val unitNumber: String,
    val ownerName: String,
    val ownerPhone: String,
    val tenantName: String,
    val tenantPhone: String,
    val hasTenant: Boolean,
    val charge: Double
)

data class BalanceDto(val balance: Double)

data class TransactionDto(
    val id: String,
    val dateISO: String,
    val unitNumber: String,
    val payerType: String, // "Owner" | "Tenant"
    val type: String,      // "Debt" | "Deposit" | "Repair"
    val amount: Double,
    val description: String,
    val status: String     // "Pending" | "Paid"
)

data class FuturePlanDto(
    val id: String,
    val title: String,
    val amount: Double,
    val dateISO: String,
    val description: String
)

// ---- Write request bodies ----

data class AddUnitRequest(
    val action: String = "addOrUpdateUnit",
    val apiKey: String,
    val unit: UnitDto
)

data class DeleteUnitRequest(
    val action: String = "deleteUnit",
    val apiKey: String,
    val unitNumber: String
)

data class AddTransactionRequest(
    val action: String = "addTransaction",
    val apiKey: String,
    val tx: TransactionWriteDto
)

data class TransactionWriteDto(
    val dateISO: String,
    val unitNumber: String,
    val payerType: String,
    val type: String,
    val amount: Double,
    val description: String
)

data class MarkDebtPaidRequest(
    val action: String = "markDebtPaid",
    val apiKey: String,
    val id: String
)

data class GroupChargeRequest(
    val action: String = "groupCharge",
    val apiKey: String,
    val dateISO: String,
    val mode: String,           // "perUnitCharge" | "customAmount"
    val customAmount: Double = 0.0
)

data class SyncBalanceRequest(
    val action: String = "syncBalance",
    val apiKey: String,
    val newBalance: Double
)

data class AddFuturePlanRequest(
    val action: String = "addFuturePlan",
    val apiKey: String,
    val plan: FuturePlanWriteDto
)

data class FuturePlanWriteDto(
    val title: String,
    val amount: Double,
    val dateISO: String,
    val description: String
)

data class DeleteFuturePlanRequest(
    val action: String = "deleteFuturePlan",
    val apiKey: String,
    val id: String
)
