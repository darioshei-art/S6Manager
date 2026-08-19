package com.s6.manager.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * از @Url کامل استفاده می‌کنیم (به‌جای ترکیب baseUrl + مسیر نسبی) چون آدرس
 * Apps Script (…/exec) با اسلش پایانی که Retrofit برای baseUrl لازم داره سازگار نیست.
 */
interface ApiService {

    @GET
    suspend fun getUnits(
        @Url url: String = BackendConfig.BASE_URL,
        @Query("action") action: String = "getUnits",
        @Query("apiKey") apiKey: String = BackendConfig.API_KEY
    ): ApiEnvelope<List<UnitDto>>

    @GET
    suspend fun getBalance(
        @Url url: String = BackendConfig.BASE_URL,
        @Query("action") action: String = "getBalance",
        @Query("apiKey") apiKey: String = BackendConfig.API_KEY
    ): ApiEnvelope<BalanceDto>

    @GET
    suspend fun getReport(
        @Url url: String = BackendConfig.BASE_URL,
        @Query("action") action: String = "getReport",
        @Query("apiKey") apiKey: String = BackendConfig.API_KEY,
        @Query("unitNumber") unitNumber: String? = null,
        @Query("payerType") payerType: String? = null,
        @Query("type") type: String? = null,
        @Query("search") search: String? = null,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null
    ): ApiEnvelope<List<TransactionDto>>

    @GET
    suspend fun getFuturePlans(
        @Url url: String = BackendConfig.BASE_URL,
        @Query("action") action: String = "getFuturePlans",
        @Query("apiKey") apiKey: String = BackendConfig.API_KEY
    ): ApiEnvelope<List<FuturePlanDto>>

    @POST
    suspend fun addOrUpdateUnit(@Url url: String = BackendConfig.BASE_URL, @Body request: AddUnitRequest):
            ApiEnvelope<Map<String, Boolean>>

    @POST
    suspend fun deleteUnit(@Url url: String = BackendConfig.BASE_URL, @Body request: DeleteUnitRequest):
            ApiEnvelope<Map<String, Boolean>>

    @POST
    suspend fun addTransaction(@Url url: String = BackendConfig.BASE_URL, @Body request: AddTransactionRequest):
            ApiEnvelope<Map<String, String>>

    @POST
    suspend fun markDebtPaid(@Url url: String = BackendConfig.BASE_URL, @Body request: MarkDebtPaidRequest):
            ApiEnvelope<Map<String, Boolean>>

    @POST
    suspend fun groupCharge(@Url url: String = BackendConfig.BASE_URL, @Body request: GroupChargeRequest):
            ApiEnvelope<Map<String, Any>>

    @POST
    suspend fun syncBalance(@Url url: String = BackendConfig.BASE_URL, @Body request: SyncBalanceRequest):
            ApiEnvelope<BalanceDto>

    @POST
    suspend fun addFuturePlan(@Url url: String = BackendConfig.BASE_URL, @Body request: AddFuturePlanRequest):
            ApiEnvelope<Map<String, String>>

    @POST
    suspend fun deleteFuturePlan(@Url url: String = BackendConfig.BASE_URL, @Body request: DeleteFuturePlanRequest):
            ApiEnvelope<Map<String, Boolean>>
}
