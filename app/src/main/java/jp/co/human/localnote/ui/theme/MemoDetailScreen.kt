package jp.co.human.localnote.ui.theme

import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import jp.co.human.localnote.DbProvider
import jp.co.human.localnote.Memo
import jp.co.human.localnote.ScreenFrame
import kotlinx.coroutines.launch

@Composable
fun MemoDetailScreen(memoId: Long, userId: String,
                     onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    val memo = remember {mutableStateOf<Memo?>(null)} // memo型またはnullを許容
    val loaded = remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val title = remember { mutableStateOf("") }
    val body = remember { mutableStateOf("") }
    val error = remember { mutableStateOf("") }
    val confirmDelete = remember { mutableStateOf(false) }

    LaunchedEffect(memoId, userId) {
        val current = dao.findById(memoId, userId)
        memo.value = current
        if (current != null) {
            title.value = current.title
            body.value = current.body
        }
        loaded.value = true
    }

    ScreenFrame {
        TextButton(onClick = onBack) { Text("戻る") }
        val current = memo.value
        if (!loaded.value) {
            CircularProgressIndicator(
                modifier = Modifier.wrapContentSize(),
                )
            Text("読み込み中")
        }
        else if (current == null) {
            Text("メモが見つかりません")
        }
        else {
            // TODO: 対象メモが見つかった場合、編集可能に
            /*Text(current.title)
            Text(current.body, Modifier.weight(1f)
                .verticalScroll(rememberScrollState()))*/
            TextField(title.value, { title.value = it },
                label = { Text("タイトル") }, singleLine = true)
            TextField(body.value, { body.value = it },
                label = { Text("本文") }, minLines = 3, maxLines = 5)
            Text(error.value)
            // 編集内容を保存
            Button(onClick = {
                scope.launch {
                    if (title.value.isBlank()) {
                        error.value = "タイトルを入力してください"
                    } else {
                        val rows = dao.update(memoId, userId,
                            title.value.trim(), body.value)
                        if ( rows == 1 ) onBack()
                        else error.value = "保存できませんでした"
                    }
                }
            }) { Text("保存") }
            Button(onClick = { confirmDelete.value = true }) {
                Text("削除")
            }
        }

    }
    if (confirmDelete.value) {
        AlertDialog(
            onDismissRequest = { confirmDelete.value = false },
            title = { Text("このメモを削除しますか？") },
            text = { Text("削除すると元に戻せません。") },

            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val rows = dao.delete(memoId, userId)
                        confirmDelete.value = false
                        if (rows == 1) onBack()
                        else error.value = "削除できませんでした"
                    }
                }) { Text("削除する") }
            },
            dismissButton = {
                TextButton(onClick = {
                    confirmDelete.value = false
                }) {
                    Text("キャンセル")
                }
            }
        )
    }
}