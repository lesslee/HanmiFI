package com.hanmi.common.extend

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow


fun TextView.setDrawableTo(start: Int = 0, end: Int = 0) {
    val startIcon = if (start == 0) null else AppCompatResources.getDrawable(context, start)
    val endIcon = if (end == 0) null else AppCompatResources.getDrawable(context, end)
    setCompoundDrawablesWithIntrinsicBounds(startIcon, null, endIcon, null)

}

fun EditText.afterTextChangedFlow(): Flow<String> {
    return callbackFlow {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val text = s?.toString()?.trim() ?: ""
                trySend(text)
            }
        }
        addTextChangedListener(watcher)
        awaitClose {
            removeTextChangedListener(watcher)
        }
    }
}



