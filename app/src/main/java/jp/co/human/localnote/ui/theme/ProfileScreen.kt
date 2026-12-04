package jp.co.human.localnote.ui.theme

import androidx.compose.material3.Button
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import jp.co.human.localnote.DbProvider
import jp.co.human.localnote.ScreenFrame
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(userId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).userDao() }
    val scope = rememberCoroutineScope()
    val name = remember { mutableStateOf("") }
    val message = remember { mutableStateOf("") }
    val ready = remember { mutableStateOf(false) }

    // ユーザー取得
    LaunchedEffect(userId) {
        val user = dao.findById(userId)
        if (user == null) {
            message.value = "ユーザーが見つかりません"
        } else {
            name.value = user.name
            ready.value = true
        }
    }

    // IDは表示のみ、名前を変更可能に
    ScreenFrame {
        Text("プロフィール")
        Text("ID:" + userId)
        TextField(name.value, { name.value = it},
            label = { Text("名前") }, enabled = ready.value)

        Button(enabled = ready.value, onClick = {
            scope.launch {
                if (name.value.isBlank()){
                    message.value = "名前を入力してください"
                } else {
                    val rows = dao.updateName(
                        userId,name.value.trim())
                    message.value = if (rows == 1) "保存しました"
                    else "保存できませんでした"
                }
            }
        }) { Text("保存") }
        Text(message.value)
        TextButton(onClick = onBack) { Text("戻る") }
    }
}