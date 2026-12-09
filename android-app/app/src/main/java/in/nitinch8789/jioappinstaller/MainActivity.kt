package `in`.nitinch8789.jioappinstaller

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.flyfishxu.kadb.Kadb
import java.io.File

class MainActivity : Activity() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var ip: EditText
    private lateinit var port: EditText
    private lateinit var status: TextView
    private lateinit var result: TextView
    private lateinit var installButton: Button
    private var apkUri: Uri? = null
    private var backupUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 15, 38)
        window.navigationBarColor = Color.rgb(8, 15, 38)
        setContentView(buildUi())
    }

    private fun buildUi(): ScrollView {
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(7, 13, 34)) }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(26), dp(20), dp(28))
        }
        scroll.addView(column)

        column.addView(label("Jio Box Master", 28f, Color.WHITE, true))
        column.addView(label("Pixel 8 से Jio Set-Top Box मैनेज करें", 14f, Color.LTGRAY, false))

        column.addView(label("Jio Box IP Address", 14f, Color.CYAN, false))
        ip = edit("10.229.242.126")
        column.addView(ip, params())

        column.addView(label("ADB Port", 14f, Color.CYAN, false))
        port = edit("5555")
        port.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        column.addView(port, params())

        status = label("● डिस्कनेक्टेड", 15f, Color.YELLOW, false)
        column.addView(status)

        column.addView(button("कनेक्शन टेस्ट करें") { testConnection() })
        column.addView(button("APK चुनें") { chooseApk() }.also { it.tag = "choose" })
        installButton = button("Jio Box में APK इंस्टॉल करें") { installApk() }
        installButton.isEnabled = false
        column.addView(installButton)
        column.addView(button("इंस्टॉल किए गए ऐप देखें") { listApps() })
        column.addView(button("Jio / System Launcher खोजें") { findSystemLauncher() })
        column.addView(button("Jio Launcher की जानकारी निकालें") { inspectJioLauncher() })
        column.addView(button("Jio Launcher APK का बैकअप निकालें") { exportJioLauncherApk() })
        column.addView(button("Jio Launcher की लाइव सेटिंग जाँचें") { inspectLauncherSettings() })
        column.addView(button("Launcher customization components खोजें") { inspectCustomizationComponents() })
        column.addView(button("Jio Settings टीवी पर खोलें") { openJioSettings() })
        column.addView(button("ऐप अनइंस्टॉल करें") { askUninstall() })

        result = TextView(this).apply {
            text = "फोन और Jio Box को एक ही Wi-Fi / Hotspot पर रखें।"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(dp(14), dp(16), dp(14), dp(16))
            setBackgroundColor(Color.rgb(23, 31, 56))
        }
        column.addView(result, params().apply { topMargin = dp(18) })

        column.addView(label("पहली बार कनेक्ट करने पर TV पर आने वाली ADB अनुमति स्वीकार करें। यह ऐप ADB सुरक्षा को bypass नहीं करता और Box में TCP ADB पहले से चालू होना चाहिए.", 12f, Color.GRAY, false))
        return scroll
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(8), 0, dp(10))
        }

    private fun edit(value: String) = EditText(this).apply {
        setSingleLine(true)
        setText(value)
        setTextColor(Color.WHITE)
        setHintTextColor(Color.GRAY)
        setPadding(dp(14), dp(10), dp(14), dp(10))
        setBackgroundColor(Color.rgb(30, 39, 67))
    }

    private fun button(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(20, 135, 205))
        setOnClickListener { action() }
        layoutParams = params().apply { topMargin = dp(9) }
    }

    private fun params() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun endpoint(): Pair<String, Int> {
        val address = ip.text.toString().trim()
        val portNumber = port.text.toString().trim().toIntOrNull()
        require(address.isNotBlank()) { "IP Address डालें।" }
        require(portNumber != null && portNumber in 1..65535) { "सही Port डालें।" }
        return address to portNumber
    }

    private fun withAdb(task: suspend (Kadb) -> String) {
        val target = try { endpoint() } catch (error: Exception) {
            Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
            return
        }
        status.text = "● कनेक्ट हो रहा है…"
        scope.launch {
            try {
                val message = withContext(Dispatchers.IO) {
                    Kadb.create(target.first, target.second).use { adb -> task(adb) }
                }
                status.text = "● सफल"
                status.setTextColor(Color.rgb(100, 220, 150))
                result.text = message
            } catch (error: Exception) {
                status.text = "● विफल"
                status.setTextColor(Color.rgb(255, 130, 120))
                result.text = error.message ?: error.javaClass.simpleName
            }
        }
    }

    private fun testConnection() = withAdb { adb ->
        val model = adb.shell("getprop ro.product.model")
        val android = adb.shell("getprop ro.build.version.release")
        check(model.exitCode == 0) { model.allOutput }
        "कनेक्शन सफल!\nमॉडल: " + model.allOutput.trim() + "\nAndroid: " + android.allOutput.trim()
    }

    private fun exportJioLauncherApk() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_TITLE, "Jio-Launcher-45.00.00.176-backup.apk")
        }
        startActivityForResult(intent, 42)
    }

    private fun chooseApk() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/vnd.android.package-archive"
        }
        startActivityForResult(intent, 41)
    }

    @Deprecated("Uses the platform document picker for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 41 && resultCode == RESULT_OK) {
            apkUri = data?.data
            installButton.isEnabled = apkUri != null
            result.text = if (apkUri != null) "APK चुनी गई: " + apkUri.toString() else "कोई APK नहीं चुनी गई।"
        }
        if (requestCode == 42 && resultCode == RESULT_OK) {
            backupUri = data?.data
            val destination = backupUri
            if (destination == null) {
                result.text = "बैकअप स्थान नहीं चुना गया।"
            } else {
                withAdb { adb ->
                    val packageName = "com.iwedia.ui.rjio.launcher.reliance"
                    val pathResult = adb.shell("pm path " + packageName)
                    check(pathResult.exitCode == 0) { pathResult.allOutput }
                    val remotePath = pathResult.allOutput.lineSequence().firstOrNull { it.startsWith("package:") }
                        ?.removePrefix("package:")?.trim()
                    require(!remotePath.isNullOrBlank()) { "Jio Launcher APK path नहीं मिला।" }
                    val local = File(cacheDir, "Jio-Launcher-backup.apk")
                    try {
                        adb.pull(local, remotePath)
                        require(local.length() > 0L) { "बैकअप फाइल खाली है।" }
                        contentResolver.openOutputStream(destination, "w").use { output ->
                            requireNotNull(output) { "चुनी गई जगह पर फाइल नहीं लिखी जा सकी।" }
                            local.inputStream().use { input -> input.copyTo(output) }
                        }
                        "Jio Launcher APK का बैकअप सफल!\\nफाइल: Jio-Launcher-backup.apk\\nआकार: " + local.length() + " bytes"
                    } finally {
                        local.delete()
                    }
                }
            }
        }
    }

    private fun installApk() {
        val uri = apkUri ?: return
        withAdb { adb ->
            val apk = File(cacheDir, "jio-installer-selected.apk")
            contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "APK फाइल पढ़ी नहीं जा सकी।" }
                apk.outputStream().use { output -> input.copyTo(output) }
            }
            require(apk.length() > 0L) { "APK फाइल खाली है।" }
            val installResult = adb.install(apk)
            apk.delete()
            "इंस्टॉल अनुरोध पूरा हुआ।\n" + installResult.toString() + "\nयदि TV पर पुष्टि मांगी जाए तो उसे स्वीकार करें।"
        }
    }

    private fun listApps() = withAdb { adb ->
        val response = adb.shell("pm list packages -3")
        check(response.exitCode == 0) { response.allOutput }
        response.allOutput.ifBlank { "कोई third-party app नहीं मिली।" }
    }

    private fun inspectJioLauncher() = withAdb { adb ->
        val pkg = "com.iwedia.ui.rjio.launcher.reliance"
        val path = adb.shell("pm path " + pkg)
        val details = adb.shell("dumpsys package " + pkg)
        "Jio Launcher package: " + pkg +
            "\\nAPK path:\\n" + path.allOutput.trim() +
            "\\n\\nPackage details:\\n" + details.allOutput.lines()
                .filter { it.contains("versionName") || it.contains("versionCode") || it.contains("codePath") || it.contains("flags=") || it.contains("firstInstallTime") || it.contains("lastUpdateTime") }
                .take(20).joinToString("\\n")
    }

    private fun findSystemLauncher() = withAdb { adb ->
        val home = adb.shell("cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME")
        val likely = adb.shell("pm list packages | grep -Ei 'jio|home|launcher|tv'")
        "HOME / Launcher activities:\\n" + home.allOutput.trim() +
            "\\n\\nJio / Home / Launcher matching packages:\\n" + likely.allOutput.trim()
    }


    private fun inspectLauncherSettings() = withAdb { adb ->
        val pkg = "com.iwedia.ui.rjio.launcher.reliance"
        val home = adb.shell("cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME")
        val top = adb.shell("dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity|ResumedActivity' | head -5")
        val prefs = adb.shell("settings list system | grep -Ei 'wallpaper|theme|launcher|home|color|row' ; settings list global | grep -Ei 'wallpaper|theme|launcher|home|color|row' ; settings list secure | grep -Ei 'wallpaper|theme|launcher|home|color|row'")
        val pkgInfo = adb.shell("dumpsys package " + pkg + " | grep -Ei 'versionName|versionCode|flags=|userId|enabled=' | head -20")
        "Jio Launcher live read-only check\\n\\nHOME resolver:\\n" + home.allOutput.trim() +
            "\\n\\nCurrent foreground activity:\\n" + top.allOutput.trim() +
            "\\n\\nRelevant Android settings (filtered):\\n" + prefs.allOutput.trim() +
            "\\n\\nLauncher package:\\n" + pkgInfo.allOutput.trim() +
            "\\n\\nNote: private launcher app data is not read or modified."
    }


    private fun inspectCustomizationComponents() = withAdb { adb ->
        val launcher = "com.iwedia.ui.rjio.launcher.reliance"
        val settings = "com.user.jiosettings"
        val installed = adb.shell("pm list packages -f | grep -Ei 'jio|launcher|settings|iwedia'")
        val launcherInfo = adb.shell("dumpsys package " + launcher + " | grep -Ei 'Activity|Receiver|Service|Provider|permission|versionName|enabled=' | head -100")
        val settingsInfo = adb.shell("dumpsys package " + settings + " | grep -Ei 'Activity|Receiver|Service|Provider|permission|versionName|enabled=' | head -100")
        val leanback = adb.shell("cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER")
        "Read-only launcher component scan\\n\\nInstalled related packages:\\n" + installed.allOutput.trim() +
            "\\n\\nJio Launcher components:\\n" + launcherInfo.allOutput.trim() +
            "\\n\\nJio Settings components:\\n" + settingsInfo.allOutput.trim() +
            "\\n\\nTV app launch activities:\\n" + leanback.allOutput.trim() +
            "\\n\\nNo package settings or app data were changed."
    }


    private fun openJioSettings() = withAdb { adb ->
        val pkg = "com.user.jiosettings"
        val exists = adb.shell("pm path " + pkg)
        require(exists.exitCode == 0 && exists.allOutput.contains("package:")) { "Jio Settings package नहीं मिला: " + exists.allOutput }
        val launch = adb.shell("monkey -p " + pkg + " 1")
        "Jio Settings launch command:\\n" + launch.allOutput.trim() +
            "\\n\\nPackage path:\\n" + exists.allOutput.trim() +
            "\\n\\nयदि TV पर Settings स्क्रीन खुली है, तो रिमोट से मेन्यू देखें। कोई Launcher या Default setting नहीं बदली गई।"
    }

    private fun askUninstall() {
        val field = EditText(this).apply { hint = "com.example.app" }
        AlertDialog.Builder(this)
            .setTitle("Package name")
            .setView(field)
            .setNegativeButton("रद्द", null)
            .setPositiveButton("Uninstall") { _, _ ->
                val packageName = field.text.toString().trim()
                if (!packageName.matches(Regex("[A-Za-z0-9_.]+"))) {
                    Toast.makeText(this, "सही package name डालें।", Toast.LENGTH_LONG).show()
                } else {
                    withAdb { adb ->
                        val response = adb.shell("pm uninstall " + packageName)
                        check(response.exitCode == 0) { response.allOutput }
                        response.allOutput.ifBlank { "Uninstall command पूरी हुई।" }
                    }
                }
            }.show()
    }
}
