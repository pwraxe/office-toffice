package com.codexdroid.officetoffice.utils

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.codexdroid.officetoffice.R
import com.codexdroid.officetoffice.data.preferences.SharePreference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppConstants {

    object PrefKeys {
        const val UNIQUE_ID = "yg3fr67u"
    }

    private val ubuntuRegularFont: FontFamily by lazy {
        FontFamily(Font(R.font.ubuntu_regular))
    }

    private val ubuntuBoldFont: FontFamily by lazy {
        FontFamily(Font(R.font.ubuntu_bold))
    }

    fun getUbuntuFont(isBold: Boolean = false): FontFamily {
        return if (isBold) ubuntuBoldFont else ubuntuRegularFont
    }

    @Composable
    fun SmallText(text: String) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontFamily = getUbuntuFont()
        )
    }

    @Composable
    fun RegularText(text: String) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontFamily = getUbuntuFont()
        )
    }

    fun Long.to12HourFormat(): String {
        if (this <= 0L) return "00:00"
        val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
        return sdf.format(Date(this))
    }

    fun getVibratorService(context: Context): Vibrator {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    fun formatTime(timestamp: Long, withSecond: Boolean = false): String {
        val pattern = "dd MMM yyyy, ${if (withSecond) "hh:mm:ss a" else "hh:mm a"}"
        val sdf = SimpleDateFormat(pattern, Locale.ENGLISH)
        return sdf.format(Date(timestamp))
    }

    fun getDeviceName(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}".replace(" ", "-") + "_" + "V${Build.VERSION.RELEASE}"
    }

    @SuppressLint("HardwareIds")
    fun getDeviceUniqueId(context: Context): String {
        var uniqueId = SharePreference.getString(PrefKeys.UNIQUE_ID)
        if (uniqueId != null) {
            return uniqueId
        }
        uniqueId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        SharePreference.saveString(PrefKeys.UNIQUE_ID, uniqueId)
        return uniqueId
    }
}