package com.s6.manager

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.s6.manager.databinding.ActivityLoginBinding

/**
 * Login screen.
 * Credentials are stored ONLY on-device using EncryptedSharedPreferences (AES-256),
 * never in the Apps Script backend or Google Sheet, so only the phone owner can
 * change or know them. On first-ever launch, the initial username/password from
 * the project spec are seeded in, and the owner can change both from here.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var prefs: android.content.SharedPreferences

    companion object {
        private const val PREFS_FILE = "s6_secure_prefs"
        private const val KEY_USERNAME = "auth_username"
        private const val KEY_PASSWORD = "auth_password"
        private const val KEY_STAY_LOGGED_IN = "stay_logged_in"

        // Seed values requested for first run only.
        private const val DEFAULT_USERNAME = "dariosh"
        private const val DEFAULT_PASSWORD = "09010934619"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = createEncryptedPrefs()
        seedDefaultCredentialsIfNeeded()

        // If the user previously logged in and did NOT explicitly log out
        // ("خروج امن"), skip straight to the dashboard.
        if (prefs.getBoolean(KEY_STAY_LOGGED_IN, false)) {
            goToDashboard()
            return
        }

        animateEntrance()

        binding.buttonLogin.setOnClickListener { attemptLogin() }
        binding.textChangeCredentials.setOnClickListener { showChangeCredentialsDialog() }
    }

    private fun createEncryptedPrefs(): android.content.SharedPreferences {
        val masterKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            this,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private fun seedDefaultCredentialsIfNeeded() {
        if (!prefs.contains(KEY_USERNAME)) {
            prefs.edit()
                .putString(KEY_USERNAME, DEFAULT_USERNAME)
                .putString(KEY_PASSWORD, DEFAULT_PASSWORD)
                .apply()
        }
    }

    private fun attemptLogin() {
        val enteredUser = binding.editUsername.text?.toString()?.trim().orEmpty()
        val enteredPass = binding.editPassword.text?.toString()?.trim().orEmpty()

        val savedUser = prefs.getString(KEY_USERNAME, DEFAULT_USERNAME)
        val savedPass = prefs.getString(KEY_PASSWORD, DEFAULT_PASSWORD)

        if (enteredUser == savedUser && enteredPass == savedPass) {
            binding.textError.visibility = android.view.View.GONE
            prefs.edit().putBoolean(KEY_STAY_LOGGED_IN, true).apply()
            goToDashboard()
        } else {
            binding.textError.visibility = android.view.View.VISIBLE
            shakeView(binding.buttonLogin)
        }
    }

    private fun showChangeCredentialsDialog() {
        // Owner must re-authenticate with the CURRENT password before changing anything.
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_change_credentials, null)

        val currentPassField = dialogView.findViewById<EditText>(R.id.editCurrentPassword)
        val newUserField = dialogView.findViewById<EditText>(R.id.editNewUsername)
        val newPassField = dialogView.findViewById<EditText>(R.id.editNewPassword)

        val savedUser = prefs.getString(KEY_USERNAME, DEFAULT_USERNAME)
        val savedPass = prefs.getString(KEY_PASSWORD, DEFAULT_PASSWORD)
        newUserField.setText(savedUser)

        AlertDialog.Builder(this)
            .setTitle(R.string.change_credentials)
            .setView(dialogView)
            .setPositiveButton("ذخیره") { _, _ ->
                val currentPass = currentPassField.text?.toString()?.trim().orEmpty()
                if (currentPass != savedPass) {
                    Toast.makeText(this, "رمز فعلی اشتباه است", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val newUser = newUserField.text?.toString()?.trim().orEmpty()
                val newPass = newPassField.text?.toString()?.trim().orEmpty()
                if (newUser.isEmpty() || newPass.isEmpty()) {
                    Toast.makeText(this, "فیلدها نباید خالی باشند", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                prefs.edit()
                    .putString(KEY_USERNAME, newUser)
                    .putString(KEY_PASSWORD, newPass)
                    .apply()
                Toast.makeText(this, "نام کاربری و رمز عبور به‌روزرسانی شد", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun goToDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun animateEntrance() {
        binding.root.alpha = 0f
        binding.root.animate().alpha(1f).setDuration(500).start()

        val card = binding.buttonLogin
        card.scaleX = 0.9f
        card.scaleY = 0.9f
        val sx = ObjectAnimator.ofFloat(card, "scaleX", 0.9f, 1f)
        val sy = ObjectAnimator.ofFloat(card, "scaleY", 0.9f, 1f)
        AnimatorSet().apply {
            playTogether(sx, sy)
            duration = 400
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun shakeView(view: android.view.View) {
        val shake = ObjectAnimator.ofFloat(view, "translationX", 0f, 25f, -25f, 15f, -15f, 6f, -6f, 0f)
        shake.duration = 500
        shake.start()
    }
}

/**
 * Utility for other screens/activities to force a full logout ("خروج امن"):
 * clears the stay-logged-in flag so the app requires username/password again.
 */
fun Context.performSecureLogout() {
    val masterKey = MasterKey.Builder(this)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    val prefs = EncryptedSharedPreferences.create(
        this,
        "s6_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    prefs.edit().putBoolean("stay_logged_in", false).apply()
    val intent = Intent(this, LoginActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    startActivity(intent)
}
