package jp.co.human.localnote

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLogin: (String) -> Unit,
    onRegister: () -> Unit
) {
    val loginId = rememberSaveable { mutableStateOf("") }
    val password = rememberSaveable { mutableStateOf("")}
    val message = rememberSaveable { mutableStateOf("")}
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).userDao() }
    val scope = rememberCoroutineScope()
    val busy = remember { mutableStateOf(false) }
    // mutableStateOf…値が変わったら画面も更新するというstate作成

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text("ログイン")
        TextField(
            value = loginId.value,
            onValueChange = { loginId.value = it },
            label = { Text("ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = password.value,
            onValueChange = { password.value = it},
            label = { Text("パスワード") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        /*Button(onClick =  {
            message.value = "入力したID：" + loginId.value
        }){
            Text("入力を確認")
        }*/

        /*Button(onClick =  {
            message.value = loginError(
                loginId.value.trim(),password.value
            ) // MainActivityの関数を呼び、結果を出力

            if(message.value.isEmpty()){
                password.value = ""
                onLogin()
            }*/
        Button(enabled = !busy.value, onClick = {
            if(loginId.value.isBlank() || password.value.isBlank()){
                message.value = "IDとパスワードを入力してください"
                return@Button
        }
        busy.value = true
        scope.launch {
            try{
                val user = dao.findById(loginId.value.trim())
                if(user != null && user.password == password.value){
                    password.value = ""
                    message.value = ""
                    onLogin(user.loginId) // 成功すればログイン中のIDを渡す
                } else {
                    message.value = "IDまたはパスワードが違います"
                }
            // 終了処理
            } catch (e: androidx.sqlite.SQLiteException){
                message.value = "DBの読み込みに失敗しました"
            } finally {
                busy.value = false
            }
        }
        }) {
            Text("ログイン")
        }
        Button(onClick =  {
            message.value = ""
            loginId.value = ""
            password.value = ""
        }){
            Text("クリア")
        }
        Text(message.value)

        TextButton(onClick = onRegister) {
            Text("新規ユーザー登録")
        }
    }

}