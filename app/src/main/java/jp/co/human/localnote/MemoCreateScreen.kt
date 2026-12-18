package jp.co.human.localnote

import androidx.compose.material3.Button
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import java.util.Date

@Composable
fun MemoCreateScreen(userId: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    val scope = rememberCoroutineScope()
    val title = rememberSaveable { mutableStateOf("") }
    val body = rememberSaveable { mutableStateOf("") }
    val error = remember { mutableStateOf("") }
    val saving = remember { mutableStateOf(false) }

    ScreenFrame {
        Text("メモを登録")
        TextField(
            title.value, { title.value = it },
            label = { Text("タイトル") }, singleLine = true
        )
        TextField(
            body.value, { body.value = it },
            label = { Text("本文") },
            minLines = 3, maxLines = 5
        )

        Button(enabled = !saving.value, onClick = {
            if (title.value.isBlank()) {
                error.value = "タイトルを入力してください"
                return@Button
            }
            saving.value = true
            scope.launch {
                try {
                    val now = Date()
                    dao.insert(
                        Memo(
                            userId = userId,
                            title = title.value.trim(),
                            body = body.value,
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                    onDone()
                } catch (
                    e: androidx.sqlite.SQLiteException
                ) {
                    error.value = "保存に失敗しました"
                } finally {
                    saving.value = false
                }
            }
        }) { Text("保存") }
        Text(error.value)
        TextButton(onClick = onDone) { Text("キャンセル") }
    }
}