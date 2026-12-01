package app.motagri.ui.auth
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(vm: AuthViewModel = hiltViewModel(),
                onDone: () -> Unit, onSkip: () -> Unit) {
    var signUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var storeName by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text("تسجيل الدخول") }) }) { p ->
        Column(Modifier.padding(p).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("دفتر متجري", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(24.dp))
            if (signUp) {
                OutlinedTextField(storeName, { storeName = it },
                    label = { Text("اسم المتجر") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(email, { email = it }, label = { Text("البريد") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(pass, { pass = it }, label = { Text("كلمة المرور") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                loading = true; error = null
                vm.signIn(email, pass, signUp, storeName) { r ->
                    loading = false
                    if (r.isSuccess) onDone() else error = r.exceptionOrNull()?.message
                }
            }, enabled = !loading && email.isNotBlank() && pass.length >= 6,
                modifier = Modifier.fillMaxWidth()) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp))
                else Text(if (signUp) "إنشاء" else "دخول")
            }
            TextButton(onClick = { signUp = !signUp }) {
                Text(if (signUp) "لديك حساب؟" else "إنشاء حساب")
            }
            TextButton(onClick = onSkip) { Text("تخطي") }
        }
    }
}