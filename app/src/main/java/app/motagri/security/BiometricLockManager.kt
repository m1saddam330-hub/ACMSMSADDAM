package app.motagri.security
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricLockManager(private val a: FragmentActivity) {
    fun authenticate(onOk: () -> Unit, onErr: (String) -> Unit) {
        val p = BiometricPrompt(a, ContextCompat.getMainExecutor(a),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(r: BiometricPrompt.AuthenticationResult) = onOk()
                override fun onAuthenticationError(c: Int, m: CharSequence) = onErr(m.toString())
            })
        p.authenticate(BiometricPrompt.PromptInfo.Builder()
            .setTitle("قفل التطبيق").setSubtitle("أدخل بصمتك")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL).build())
    }
}