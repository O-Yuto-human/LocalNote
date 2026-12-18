package jp.co.human.localnote

import androidx.compose.animation.core.keyframesWithSpline
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardElevation
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MemoListScreen(userId: String,
                   onOpen: (Long) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    /*val flow = remember(userId) { dao.observeByUser(userId) }
    val memos = flow.collectAsState(initial = emptyList())*/
    val keyword = rememberSaveable { mutableStateOf("") }
    val flow = remember(userId, keyword.value) {
        dao.search(userId, keyword.value)
    }
    val memos = flow.collectAsState(initial = emptyList())

    ScreenFrame {
        Text("メモ一覧")
        TextButton(onClick = onBack) { Text("戻る") }
        if (memos.value.isEmpty()) Text("メモはまだありません")

        TextField(keyword.value, { keyword.value = it },
            label = { Text("タイトルを検索") }, singleLine = true)
        if (memos.value.isEmpty()) {
            Text(if (keyword.value.isEmpty()) "メモはまだありません"
            else "一致するメモがありません")
        }

        LazyColumn(Modifier.weight(1f)) {
            items(memos.value, key = { it.id }) { memo ->
                Column {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        TextButton(onClick = { onOpen(memo.id) }) {
                            Column {
                                Text(memo.title)
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                }
            }
        }
    }
}