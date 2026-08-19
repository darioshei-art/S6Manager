package com.s6.manager.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * نکته‌ی مهم درباره‌ی Apps Script Web App:
 * لینک .../exec یک ریدایرکت (302) به script.googleusercontent.com می‌ده.
 * OkHttp به‌صورت پیش‌فرض ریدایرکت‌ها رو دنبال می‌کنه (followRedirects=true) که همینم
 * لازمه؛ در تست اولیه اگه با خطای خالی یا 405 مواجه شدی، اول با Postman یا مرورگر
 * لینک /exec رو تست کن تا مطمئن شی خود Web App درست دیپلوی و Public شده.
 */
object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://script.google.com/") // فقط برای اعتبارسنجی داخلی Retrofit؛ هر تابع آدرس کامل خودش رو با @Url می‌فرسته
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
