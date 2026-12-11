package jp.co.human.localnote

import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import jp.co.human.localnote.ui.theme.LocalNoteTheme
import jp.co.human.localnote.ui.theme.RegisterScreen
import androidx.compose.ui.platform.LocalContext
import jp.co.human.localnote.ui.theme.MemoDetailScreen
import jp.co.human.localnote.ui.theme.ProfileScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 以下printfのようなもの
        // Log.d("yuto","message.%d".format(3))
        setContent{
            LocalNoteTheme {
                App()
            }

            /*LocalNoteTheme {
                Scaffold {innerPadding ->
                    Column(
                        modifier = Modifier.padding(paddingValues = innerPadding)
                    ) {
                        ScreenFrame { LoginScreen() }
                    }
                }*/

        }
    }
}



@Composable
fun MainScreen(){
    val message = remember {
        mutableStateOf("初期設定ミス")
    }
    Column{
        Text(message.value)
        Button(
            {
                message.value = "ボタン押した後ミス"
            }
        ) {
            Text("ここミス")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    LocalNoteTheme {
        MainScreen()
    }
}

fun loginError(id: String, password: String): String{
    if(id.isBlank() || password.isBlank()){
        return "IDとパスワードを入力してください"
    }
    if(id != "student" || password != "practice123"){
        return "IDまたはパスワードが違います"
    }
    return ""
}

@Composable
fun App(){
    val nav = rememberNavController()
    val userId = rememberSaveable { mutableStateOf("")}

    NavHost(
        navController = nav,
        startDestination = "login"
    ){
        composable("login"){
            LoginScreen(
                /*onLogin = {nav.navigate("home")},
                onRegister = { nav.navigate("register")}*/
                onLogin = { id ->
                    userId.value = id
                    nav.navigate("home") {
                        // 画面遷移の履歴からログイン画面を削除する
                        popUpTo("login") { inclusive = true }
                    }
                },
                onRegister = { nav.navigate("register") }
            )
        }

        composable("register"){
            RegisterScreen(
                onDone = { nav.popBackStack()}
            )
        }

        composable("home") {
            HomeScreen(onLogout = {
                // ログアウトしたらログイン画面に戻る
                // nav.popBackStack()
                userId.value = ""
                nav.navigate("login") {
                    popUpTo("home") { inclusive = true }

                }
            },
                onProfile = {
                    nav.navigate("profile")
                },
                onNewMemo = {
                    nav.navigate("memo/new")
                },
                onMemos = {
                    nav.navigate("memos")
                }
            )

        }

        composable("profile") {
            ProfileScreen(userId.value,
                onBack = { nav.popBackStack() })
        }
        
        composable("memo/new") {
            MemoCreateScreen(userId.value,
                onDone = { nav.popBackStack() })
        }

        composable("memos") {
            MemoListScreen(
                userId.value,
                onOpen = { id -> nav.navigate("memo/$id") },
                onBack = { nav.popBackStack() })
        }

        composable("memo/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull()
            if (id != null) {
                MemoDetailScreen(
                    id, userId.value,
                    onBack = { nav.popBackStack() })
            }
        }
    }
}

@Composable
fun HomeScreen(onLogout: () -> Unit,
               onProfile: () -> Unit,
               onNewMemo: () -> Unit,
               onMemos: () -> Unit){
    ScreenFrame {
        Text("ホーム")

        Button(onClick = onLogout) {
            Text("ログアウト")
        }
        Button(onClick = onProfile) {
            Text("プロフィール")
        }
        Button(onClick = onNewMemo) {
            Text("メモを登録")
        }
        Button(onClick = onMemos) {
            Text("メモ一覧")
        }
    }
}

@Composable
fun DatabaseCheckScreen(){
    val context = LocalContext.current
    val db = remember{ DbProvider.get(context) }
    val scope = rememberCoroutineScope()
    val result = remember { mutableStateOf("")}

    ScreenFrame {
        Button(onClick = {
            scope.launch {
                result.value = "登録件数：" + db.userDao().count()
            }
        }) { Text("DBを確認")}
        Text(result.value)
    }
}