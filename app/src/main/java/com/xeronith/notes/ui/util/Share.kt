package com.xeronith.notes.ui.util

import android.content.Context
import android.content.Intent

fun shareNote(context: Context, title: String, content: String) {
    val text = buildString {
        if (title.isNotBlank()) {
            append(title.trim())
            append("\n\n")
        }
        append(content.trim())
    }
    if (text.isBlank()) return
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title.ifBlank { "A note" })
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share note"))
}
