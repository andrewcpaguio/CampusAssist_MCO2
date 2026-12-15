package com.example.campusassist.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.campusassist.R

/**
 * Opens the phone dialer with [number] pre-filled using ACTION_DIAL (no CALL permission needed).
 * Validates phone number prior to launching intent.
 */
fun Context.dialNumber(number: String, onFail: ((String) -> Unit)? = null) {
    if (!isValidPhoneNumber(number)) {
        val msg = getString(R.string.invalid_phone_number)
        if (onFail != null) onFail(msg) else Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        return
    }
    val digits = number.filter { it.isDigit() || it == '+' }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
    if (intent.resolveActivity(packageManager) != null) {
        launchSafely(intent, onFail)
    } else {
        val msg = getString(R.string.no_dialer_app)
        if (onFail != null) onFail(msg) else Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}

/**
 * Opens an email client draft with [address], [subject], and [body].
 * Validates email address prior to launching intent.
 */
fun Context.sendEmail(address: String, subject: String = "", body: String = "", onFail: ((String) -> Unit)? = null) {
    if (!isValidEmail(address)) {
        val msg = getString(R.string.invalid_email_address)
        if (onFail != null) onFail(msg) else Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${address.trim()}")).apply {
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    launchSafely(intent, onFail)
}

/**
 * Checks if a mail client app can resolve the email URI.
 */
fun Context.canResolveEmail(address: String): Boolean {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$address"))
    return intent.resolveActivity(packageManager) != null
}

/**
 * Opens a system share sheet to share plain text content.
 */
fun Context.shareText(title: String, text: String, onFail: ((String) -> Unit)? = null) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    launchSafely(Intent.createChooser(send, title), onFail)
}

/** Safely launches an intent, catching ActivityNotFoundException to prevent crashes. */
private fun Context.launchSafely(intent: Intent, onFail: ((String) -> Unit)? = null) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        val msg = "No app available for this action."
        if (onFail != null) onFail(msg) else Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
