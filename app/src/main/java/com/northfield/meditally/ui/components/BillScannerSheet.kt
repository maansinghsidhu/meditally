package com.northfield.meditally.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.meditally.R
import com.northfield.meditally.domain.MoneyCents
import com.northfield.meditally.domain.OcrBillParser
import com.northfield.meditally.domain.ParsedBillCandidate
import com.northfield.meditally.ui.theme.TabularMonoNumberStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BillScannerSheet(
    initialOcrText: String,
    isProcessing: Boolean,
    onImportUri: (Uri) -> Unit,
    onCaptureBitmapForOcr: (Bitmap) -> Unit,
    onConfirmCandidates: (List<ParsedBillCandidate>) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var showLiveCamera by remember { mutableStateOf(false) }
    var rawText by remember(initialOcrText) { mutableStateOf(initialOcrText) }
    val candidates = remember(rawText) { OcrBillParser.extractCandidates(rawText) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPerm = granted
        showLiveCamera = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onImportUri(uri)
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportUri(uri)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.scanner_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.scanner_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    onClick = {
                        if (hasCameraPerm) {
                            showLiveCamera = !showLiveCamera
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                ) {
                    Text(
                        if (showLiveCamera) "Hide Camera" else stringResource(R.string.action_camera_scan),
                    )
                }
                OutlinedButton(
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                ) {
                    Text(stringResource(R.string.action_pick_photo))
                }
                OutlinedButton(
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf", "image/*")) },
                ) {
                    Text(stringResource(R.string.action_import_pdf))
                }
            }

            if (showLiveCamera && hasCameraPerm) {
                CameraCapturePanel(
                    onCaptured = { bmp ->
                        showLiveCamera = false
                        onCaptureBitmapForOcr(bmp)
                    },
                )
            }

            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                label = { Text(stringResource(R.string.scanner_ocr_input_label)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ocr_bill_text"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    onClick = {
                        rawText = "11/12/2026 99284 Emergency Dept Level 4 $1,480.00 $177.00\n" +
                            "11/12/2026 80053 Comprehensive Metabolic Panel $240.00 $9.00\n" +
                            "11/12/2026 80048 Basic Metabolic Panel $165.00 $90.00"
                    },
                ) {
                    Text(stringResource(R.string.action_paste_sample_ocr))
                }
            }

            if (isProcessing) {
                Text(
                    text = "Running on-device OCR...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                text = "Detected Offline Line Items (${candidates.size})",
                style = MaterialTheme.typography.titleMedium,
            )

            candidates.take(6).forEach { cand ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${cand.code} • ${cand.description}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = "DOS ${cand.serviceDateIso}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "Owes ${MoneyCents.format(cand.patientRespCents)}",
                            style = MaterialTheme.typography.labelLarge.merge(TabularMonoNumberStyle),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Button(
                onClick = { onConfirmCandidates(candidates) },
                enabled = candidates.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_import_ocr_lines"),
            ) {
                Text("Add ${candidates.size} Extracted Lines to Claim")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CameraCapturePanel(onCaptured: (Bitmap) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        providerFuture.addListener(
            {
                runCatching {
                    val provider = providerFuture.get()
                    val preview = Preview.Builder().build().apply {
                        surfaceProvider = previewView.surfaceProvider
                    }
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageCapture,
                    )
                }
            },
            executor,
        )
        onDispose {
            runCatching { providerFuture.get().unbindAll() }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
        ) {
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxWidth().height(200.dp))
        }
        Button(
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
            onClick = {
                imageCapture.takePicture(
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(image: ImageProxy) {
                            val bmp = image.toBitmap()
                            image.close()
                            onCaptured(bmp)
                        }

                        override fun onError(exception: ImageCaptureException) {
                            // Handled gracefully by leaving scanner sheet open
                        }
                    },
                )
            },
        ) {
            Text(stringResource(R.string.action_capture_bill_frame))
        }
    }
}
