package jp.co.human.localnote.ui.theme

import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Text
import androidx.core.widget.ContentLoadingProgressBar
import jp.co.human.localnote.DbProvider
import jp.co.human.localnote.Memo
import jp.co.human.localnote.ScreenFrame

@Composable
fun MemoDetailScreen(memoId: Long, userId: String,
                     onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    val memo = remember {mutableStateOf<Memo?>(null)} // memo型またはnullを許容
    val loaded = remember { mutableStateOf(false) }

    LaunchedEffect(memoId, userId) {
        memo.value = dao.findById(memoId, userId)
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
            // 対象メモが見つかった場合
            Text(current.title)
            Text(current.body, Modifier.weight(1f)
                .verticalScroll(rememberScrollState()))
        }
    }
}