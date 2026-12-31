package com.rxguard.setu.features.scanner

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun Scanner(
  button: String,
  busyLabel: String,
  noText: String,
  ocrFail: String,
  captureFail: String,
  previewHeight: Dp,
  onText: (String) -> Unit,
) {
  val context = LocalContext.current
  val owner = LocalLifecycleOwner.current
  val camera = remember { LifecycleCameraController(context) }
  val ocr = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
  var busy by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf("") }
  DisposableEffect(owner) {
    try {
      camera.bindToLifecycle(owner)
    } catch (_: Exception) {
      error = captureFail
    }
    onDispose {
      runCatching { camera.unbind() }
      runCatching { ocr.close() }
    }
  }
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Card(shape = RoundedCornerShape(16.dp)) {
      AndroidView(
        factory = { viewContext ->
          PreviewView(viewContext).apply {
            controller = camera
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            contentDescription = button
          }
        },
        modifier = Modifier.fillMaxWidth().height(previewHeight),
      )
    }
    Button(
      enabled = !busy,
      onClick = {
        busy = true
        error = ""
        camera.takePicture(
          ContextCompat.getMainExecutor(context),
          object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
              val media = image.image
              if (media == null) {
                image.close()
                busy = false
                error = captureFail
                return
              }
              ocr.process(InputImage.fromMediaImage(media, image.imageInfo.rotationDegrees))
                .addOnSuccessListener { result ->
                  if (result.text.isBlank()) error = noText else onText(result.text)
                }
                .addOnFailureListener { error = ocrFail }
                .addOnCompleteListener {
                  image.close()
                  busy = false
                }
            }

            override fun onError(exception: ImageCaptureException) {
              error = captureFail
              busy = false
            }
          },
        )
      },
      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
      shape = RoundedCornerShape(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (busy) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = LocalContentColor.current,
          )
          Spacer(Modifier.width(8.dp))
          Text(busyLabel)
        } else {
          Text(button)
        }
      }
    }
    if (error.isNotEmpty()) {
      Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
  }
}
