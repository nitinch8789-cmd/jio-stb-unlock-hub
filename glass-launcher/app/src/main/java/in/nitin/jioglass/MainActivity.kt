package `in`.nitin.jioglass

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var content: LinearLayout
    private val prefs by lazy { getSharedPreferences("glass", MODE_PRIVATE) }
    private val apps = mutableListOf<Pair<String, android.content.pm.ResolveInfo>>()
    private val pickPhoto = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        loadWallpaper()
        loadApps()
    }

    private fun buildUi() {
        root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(12, 18, 30)) }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(42, 28, 42, 26)
        }
        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = "JIO GLASS"; textSize = 27f; setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }
        top.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(actionButton("Feel & Look") { showCustomize() })
        content.addView(top)
        content.addView(TextView(this).apply {
            text = "Your entertainment, in a clearer view"; textSize = 14f
            setTextColor(0xFFB8C7D9.toInt()); setPadding(2, 5, 0, 22)
        })
        val heading = TextView(this).apply {
            text = "APPS"; textSize = 13f; setTextColor(0xFFDCE8F5.toInt())
            setPadding(2, 6, 0, 12); letterSpacing = .18f
        }
        content.addView(heading)
        val scroll = HorizontalScrollView(this).apply { isFillViewport = true }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        scroll.addView(row)
        content.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        appRow = row
        content.addView(TextView(this).apply {
            text = "OK: Open app     MENU: Customize     BACK: Home"; textSize = 12f
            setTextColor(0xFF8FA3BA.toInt()); gravity = Gravity.CENTER
        })
    }

    private lateinit var appRow: LinearLayout

    private fun actionButton(label: String, click: () -> Unit): Button =
        Button(this).apply {
            text = label; textSize = 12f; isAllCaps = false
            setOnClickListener { click() }
            background = glassDrawable()
            setTextColor(Color.WHITE)
        }

    private fun glassDrawable(): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = 22f
        setColor(((prefs.getInt("opacity", 66).coerceIn(10, 90) * 255 / 100) shl 24) or 0x003B526B)
        setStroke(2, 0x88FFFFFF.toInt())
    }

    private fun loadApps() {
        appRow.removeAllViews()
        apps.clear()
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val list = packageManager.queryIntentActivities(intent, 0)
        val filtered = list.filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        filtered.forEach { info ->
            val name = info.loadLabel(packageManager).toString()
            apps.add(name to info)
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = glassDrawable()
                isFocusable = true
                isFocusableInTouchMode = true
                setPadding(18, 14, 18, 14)
                setOnClickListener { launch(info) }
                setOnFocusChangeListener { v, hasFocus ->
                    v.alpha = if (hasFocus) 1f else .82f
                    v.scaleX = if (hasFocus) 1.06f else 1f
                    v.scaleY = if (hasFocus) 1.06f else 1f
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            card.addView(icon, LinearLayout.LayoutParams(62, 62))
            card.addView(TextView(this).apply {
                text = name; textSize = 13f; setTextColor(Color.WHITE)
                gravity = Gravity.CENTER; maxLines = 2
            }, LinearLayout.LayoutParams(104, 42))
            val lp = LinearLayout.LayoutParams(132, 156)
            lp.setMargins(0, 0, 14, 0)
            appRow.addView(card, lp)
        }
        if (apps.isEmpty()) {
            appRow.addView(TextView(this).apply {
                text = "No TV apps found"; setTextColor(Color.WHITE); textSize = 18f
            })
        } else appRow.getChildAt(0)?.requestFocus()
    }

    private fun launch(info: android.content.pm.ResolveInfo) {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        i.setClassName(info.activityInfo.packageName, info.activityInfo.name)
        try { startActivity(i) } catch (_: Exception) {
            Toast.makeText(this, "App open nahi ho paya", Toast.LENGTH_SHORT).show()
        }
    }

    private fun chooseWallpaper() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "image/*"
        }
        startActivityForResult(i, pickPhoto)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickPhoto && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {}
                prefs.edit().putString("wallpaper", uri.toString()).apply()
                loadWallpaper()
            }
        }
    }

    private fun loadWallpaper() {
        val saved = prefs.getString("wallpaper", null) ?: return
        try {
            root.background = android.graphics.drawable.Drawable.createFromStream(
                contentResolver.openInputStream(Uri.parse(saved)), null
            )
            root.foreground = null
        } catch (_: Exception) { root.setBackgroundColor(Color.rgb(12, 18, 30)) }
        content.background = GradientDrawable().apply {
            setColor(0x440A1422)
            cornerRadius = 26f
        }
    }

    private fun showCustomize() {
        val options = arrayOf("Wallpaper: Choose custom image", "Glass transparency", "Reset wallpaper")
        AlertDialog.Builder(this).setTitle("Customize Jio Glass")
            .setItems(options) { _, which ->
                if (which == 0) {
                    chooseWallpaper()
                } else if (which == 1) {
                    val seek = SeekBar(this).apply { max = 90; progress = prefs.getInt("opacity", 66).coerceIn(10, 90) }
                    AlertDialog.Builder(this).setTitle("Glass transparency")
                        .setView(seek).setPositiveButton("Save") { _, _ ->
                            prefs.edit().putInt("opacity", seek.progress.coerceIn(10, 90)).apply()
                            loadApps()
                            Toast.makeText(this, "Setting saved", Toast.LENGTH_SHORT).show()
                        }.setNegativeButton("Cancel", null).show()
                } else {
                    prefs.edit().remove("wallpaper").apply()
                    root.setBackgroundColor(Color.rgb(12, 18, 30))
                    content.background = null
                }
            }.setNegativeButton("Close", null).show()
    }

    override fun onResume() { super.onResume(); if (::appRow.isInitialized) loadApps() }
}
