package com.tools.utility

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var permissionStatusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // স্ক্রিন অন রাখা
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        if (hasAllPermissions()) {
            showDashboard()
        } else {
            showPermissionScreen()
        }
    }

    private fun hasAllPermissions(): Boolean {
        val overlay = Settings.canDrawOverlays(this)
        val writeSettings = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.System.canWrite(this) else true
        val battery = isIgnoringBatteryOptimizations()
        val accessibility = isAccessibilityServiceEnabled()
        return overlay && writeSettings && battery && accessibility
    }

    private fun isIgnoringBatteryOptimizations(): Boolean {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            powerManager.isIgnoringBatteryOptimizations(packageName)
        } else {
            true
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val service = packageName + "/" + MyAccessibilityService::class.java.canonicalName
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return enabled?.contains(service) == true
    }

    private fun showPermissionScreen() {
        setContentView(R.layout.activity_permission)
        
        permissionStatusText = findViewById(R.id.permissionStatusText)
        val btnGrant = findViewById<Button>(R.id.btnGrantPermission)
        
        updatePermissionStatus()

        btnGrant.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivityForResult(intent, 101)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(this)) {
                val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
                intent.data = Uri.parse("package:$packageName")
                startActivityForResult(intent, 102)
            } else if (!isIgnoringBatteryOptimizations()) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = Uri.parse("package:$packageName")
                startActivityForResult(intent, 103)
            } else if (!isAccessibilityServiceEnabled()) {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                startActivityForResult(intent, 104)
            }
        }
    }

    private fun updatePermissionStatus() {
        val overlay = if (Settings.canDrawOverlays(this)) "✅  Overlay Permission" else "❌  Overlay Permission"
        val writeSettings = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.System.canWrite(this)) "✅  Write Settings" else "❌  Write Settings"
        val battery = if (isIgnoringBatteryOptimizations()) "✅  Battery Optimization" else "❌  Battery Optimization"
        val accessibility = if (isAccessibilityServiceEnabled()) "✅  Accessibility Service" else "❌  Accessibility Service"

        permissionStatusText.text = "$overlay\n\n$writeSettings\n\n$battery\n\n$accessibility"
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode in 101..104) {
            if (hasAllPermissions()) {
                showDashboard()
            } else {
                showPermissionScreen()
            }
        }
    }

    // ==========================================
    // ড্যাশবোর্ড (কোনো কিয়স্ক নেই)
    // ==========================================
    private fun showDashboard() {
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnFakeMail).setOnClickListener {
            openWebView("https://temp-mail.org/en/")
        }

        findViewById<Button>(R.id.btnQrCode).setOnClickListener {
            openWebView("https://www.qr-code-generator.com/")
        }

        findViewById<Button>(R.id.btnQrRev).setOnClickListener {
            openWebView("https://www.qrcode-monkey.com/")
        }
    }

    private fun openWebView(url: String) {
        val intent = Intent(this, WebViewActivity::class.java)
        intent.putExtra("URL", url)
        startActivity(intent)
    }
}
