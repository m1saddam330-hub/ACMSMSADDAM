package app.motagri.ui.scanner
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.*
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@Composable
fun BarcodeScannerScreen(onResult: (String) -> Unit, onCancel: () -> Unit) {
    val ctx = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    var has by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()) { has = it }
    LaunchedEffect(Unit) { if (!has) launcher.launch(Manifest.permission.CAMERA) }
    if (!has) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("نحتاج صلاحية الكاميرا")
                Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) { Text("منح") }
                TextButton(onClick = onCancel) { Text("إلغاء") }
            }
        }
        return
    }
    val preview = remember { PreviewView(ctx) }
    val scanner = remember { BarcodeScanning.getClient(BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_CODE_128,
            Barcode.FORMAT_QR_CODE).build()) }
    var done by remember { mutableStateOf(false) }
    AndroidView(factory = { preview }, modifier = Modifier.fillMaxSize())
    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopEnd) {
        TextButton(onClick = onCancel) { Text("إلغاء", color = Color.White) }
    }
    LaunchedEffect(Unit) {
        val provider = ProcessCameraProvider.getInstance(ctx).get()
        val pv = Preview.Builder().build().also { it.setSurfaceProvider(preview.surfaceProvider) }
        val an = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
        an.setAnalyzer(Executors.newSingleThreadExecutor()) { img ->
            if (done) { img.close(); return@setAnalyzer }
            val m = img.image
            if (m != null) scanner.process(InputImage.fromMediaImage(m, img.imageInfo.rotationDegrees))
                .addOnSuccessListener { list -> list.firstOrNull()?.rawValue?.let {
                    if (!done) { done = true; onResult(it) } } }
                .addOnCompleteListener { img.close() }
            else img.close()
        }
        provider.unbindAll()
        provider.bindToLifecycle(lifecycle, CameraSelector.DEFAULT_BACK_CAMERA, pv, an)
    }
    DisposableEffect(Unit) { onDispose { scanner.close() } }
}