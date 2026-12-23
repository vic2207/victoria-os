package org.victoriaos.files

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Environment
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.File
import java.security.MessageDigest

class MainActivity : Activity() {

    private lateinit var pathView: TextView
    private lateinit var listContainer: LinearLayout
    private var currentDir: File = Environment.getExternalStorageDirectory()

    private val bgDark = Color.parseColor("#121517")
    private val surfaceDark = Color.parseColor("#1C2024")
    private val textPrimary = Color.parseColor("#E6EAED")
    private val textMuted = Color.parseColor("#8E9AA3")
    private val accent = Color.parseColor("#52829E")
    private val danger = Color.parseColor("#C96A6A")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgDark)
            setPadding(48, 72, 48, 32)
        }

        val title = TextView(this).apply {
            text = "VictoriaFiles"
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accent)
            setPadding(0, 0, 0, 8)
        }

        pathView = TextView(this).apply {
            textSize = 13f
            setTextColor(textMuted)
            setPadding(0, 0, 0, 32)
        }

        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this).apply {
            addView(listContainer)
        }

        root.addView(title)
        root.addView(pathView)
        root.addView(scroll)
        setContentView(root)

        renderDirectory(currentDir)
    }

    private fun renderDirectory(dir: File) {
        currentDir = dir
        pathView.text = dir.absolutePath
        listContainer.removeAllViews()

        val parent = dir.parentFile
        if (parent != null && parent.canRead()) {
            addRow("..", "Назад", isFolder = true, onClick = {
                renderDirectory(parent)
            }, onLongClick = null)
        }

        val items = dir.listFiles()
            ?.sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
            ?: emptyList()

        if (items.isEmpty()) {
            addRow("Порожньо", "Немає доступних файлів", isFolder = false, onClick = {}, onLongClick = null)
            return
        }

        items.forEach { file ->
            val subtitle = if (file.isDirectory) {
                "Папка"
            } else {
                formatSize(file.length())
            }
            addRow(
                name = file.name,
                subtitle = subtitle,
                isFolder = file.isDirectory,
                onClick = {
                    if (file.isDirectory) {
                        renderDirectory(file)
                    } else {
                        showFileInfo(file)
                    }
                },
                onLongClick = {
                    showActionsDialog(file)
                }
            )
        }
    }

    private fun addRow(
        name: String,
        subtitle: String,
        isFolder: Boolean,
        onClick: () -> Unit,
        onLongClick: (() -> Unit)?
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(surfaceDark)
            setPadding(36, 26, 36, 26)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }
            setOnClickListener { onClick() }
            if (onLongClick != null) {
                setOnLongClickListener {
                    onLongClick()
                    true
                }
            }
        }

        val nameView = TextView(this).apply {
            text = if (isFolder) "[$name]" else name
            textSize = 16f
            typeface = if (isFolder) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setTextColor(if (isFolder) accent else textPrimary)
        }

        val subView = TextView(this).apply {
            text = subtitle
            textSize = 12f
            setTextColor(textMuted)
            setPadding(0, 4, 0, 0)
        }

        card.addView(nameView)
        card.addView(subView)
        listContainer.addView(card)
    }

    private fun showActionsDialog(file: File) {
        val actions = arrayOf("Перейменувати", "Видалити")
        AlertDialog.Builder(this)
            .setTitle(file.name)
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> showRenameDialog(file)
                    1 -> confirmDelete(file)
                }
            }
            .show()
    }

    private fun showRenameDialog(file: File) {
        val input = EditText(this).apply {
            setText(file.name)
            setSingleLine(true)
        }

        AlertDialog.Builder(this)
            .setTitle("Перейменувати")
            .setView(input)
            .setPositiveButton("Зберегти") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty() && newName != file.name) {
                    val target = File(file.parentFile, newName)
                    if (file.renameTo(target)) {
                        renderDirectory(currentDir)
                    } else {
                        showError("Не вдалося перейменувати об'єкт")
                    }
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun confirmDelete(file: File) {
        AlertDialog.Builder(this)
            .setTitle("Підтвердити видалення")
            .setMessage("Видалити ${file.name}?")
            .setPositiveButton("Видалити") { _, _ ->
                val deleted = if (file.isDirectory) file.deleteRecursively() else file.delete()
                if (deleted) {
                    renderDirectory(currentDir)
                } else {
                    showError("Не вдалося видалити об'єкт")
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun showError(message: String) {
        val view = TextView(this).apply {
            text = message
            setTextColor(danger)
            setPadding(48, 32, 48, 32)
        }
        AlertDialog.Builder(this)
            .setTitle("Помилка")
            .setView(view)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showFileInfo(file: File) {
        val sha256 = calcSha256(file)
        AlertDialog.Builder(this)
            .setTitle(file.name)
            .setMessage(
                buildString {
                    appendLine("Шлях: ${file.absolutePath}")
                    appendLine("Розмір: ${formatSize(file.length())}")
                    appendLine()
                    appendLine("SHA-256:")
                    append(sha256)
                }
            )
            .setPositiveButton("Закрити", null)
            .show()
    }

    private fun calcSha256(file: File): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buffer = ByteArray(1024 * 64)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "Помилка читання: ${e.message}"
        }
    }

    private fun formatSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes Б"
            bytes < 1024 * 1024 -> "%.1f КБ".format(bytes / 1024.0)
            bytes < 1024 * 1024 * 1024 -> "%.2f МБ".format(bytes / (1024.0 * 1024.0))
            else -> "%.2f ГБ".format(bytes / (1024.0 * 1024.0 * 1024.0))
        }
    }
}
