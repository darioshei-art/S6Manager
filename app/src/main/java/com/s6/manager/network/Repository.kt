package com.s6.manager.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * لایه‌ی میانی بین صفحات و ApiService: خطاها رو می‌گیره و Result برمی‌گردونه
 * تا هر Activity مجبور نباشه try/catch تکراری بنویسه.
 */
object Repository {

    private suspend fun <T> safeCall(block: suspend () -> ApiEnvelope<T>): Result<T> {
        return withContext(Dispatchers.IO) {
            try {
                val res = block()
                if (res.ok && res.data != null) Result.success(res.data)
                else Result.failure(Exception(res.error ?: "خطای نامشخص از سرور"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getUnits() = safeCall { RetrofitClient.api.getUnits() }

    suspend fun getBalance() = safeCall { RetrofitClient.api.getBalance() }

    suspend fun getReport(
        unitNumber: String? = null,
        payerType: String? = null,
        type: String? = null,
        search: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null
    ) = safeCall {
        RetrofitClient.api.getReport(
            unitNumber = unitNumber, payerType = payerType, type = type,
            search = search, dateFrom = dateFrom, dateTo = dateTo
        )
    }

    suspend fun getFuturePlans() = safeCall { RetrofitClient.api.getFuturePlans() }

    suspend fun addOrUpdateUnit(unit: UnitDto) = safeCall {
        RetrofitClient.api.addOrUpdateUnit(request = AddUnitRequest(apiKey = BackendConfig.API_KEY, unit = unit))
    }

    suspend fun deleteUnit(unitNumber: String) = safeCall {
        RetrofitClient.api.deleteUnit(request = DeleteUnitRequest(apiKey = BackendConfig.API_KEY, unitNumber = unitNumber))
    }

    suspend fun addTransaction(tx: TransactionWriteDto) = safeCall {
        RetrofitClient.api.addTransaction(request = AddTransactionRequest(apiKey = BackendConfig.API_KEY, tx = tx))
    }

    suspend fun markDebtPaid(id: String) = safeCall {
        RetrofitClient.api.markDebtPaid(request = MarkDebtPaidRequest(apiKey = BackendConfig.API_KEY, id = id))
    }

    suspend fun groupChargePerUnit(dateISO: String) = safeCall {
        RetrofitClient.api.groupCharge(
            request = GroupChargeRequest(apiKey = BackendConfig.API_KEY, dateISO = dateISO, mode = "perUnitCharge")
        )
    }

    suspend fun groupChargeCustomAmount(dateISO: String, amount: Double) = safeCall {
        RetrofitClient.api.groupCharge(
            request = GroupChargeRequest(
                apiKey = BackendConfig.API_KEY, dateISO = dateISO,
                mode = "customAmount", customAmount = amount
            )
        )
    }

    suspend fun syncBalance(newBalance: Double) = safeCall {
        RetrofitClient.api.syncBalance(request = SyncBalanceRequest(apiKey = BackendConfig.API_KEY, newBalance = newBalance))
    }

    suspend fun addFuturePlan(plan: FuturePlanWriteDto) = safeCall {
        RetrofitClient.api.addFuturePlan(request = AddFuturePlanRequest(apiKey = BackendConfig.API_KEY, plan = plan))
    }

    suspend fun deleteFuturePlan(id: String) = safeCall {
        RetrofitClient.api.deleteFuturePlan(request = DeleteFuturePlanRequest(apiKey = BackendConfig.API_KEY, id = id))
    }
}
