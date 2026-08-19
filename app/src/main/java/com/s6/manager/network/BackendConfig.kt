package com.s6.manager.network

/**
 * !! بعد از Deploy کردن Apps Script Web App (فایل Code.gs که جدا برات فرستادم)،
 * این دو مقدار رو با مقدار واقعی خودت جایگزین کن:
 *
 * BASE_URL = لینکی که گوگل بعد از Deploy بهت میده (چیزی شبیه زیر، با /exec در آخرش):
 *            https://script.google.com/macros/s/AKfycb.../exec
 *
 * API_KEY  = همون مقداری که داخل Code.gs برای متغیر API_KEY گذاشتی.
 */
object BackendConfig {
    const val BASE_URL = "https://script.google.com/macros/s/REPLACE_WITH_YOUR_DEPLOYMENT_ID/exec"
    const val API_KEY = "S6-CHANGE-THIS-KEY-1404"
}
