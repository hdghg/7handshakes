package io.github.hdghg.sevenhandshakes.util

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.google.zxing.client.android.Intents
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import timber.log.Timber

/** Why a QR scan returned nothing, other than the user backing out. */
enum class QrScanFailure {
    /** The user did not let the app use the camera. */
    NO_CAMERA_PERMISSION,
}

/**
 * Returns an action that opens the zxing camera screen to scan a QR code.
 * [onSuccess] gets the code's text; [onFail] is called when the scan could not run.
 * A scan the user cancels calls neither.
 */
@Composable
fun rememberQrScanner(
    onSuccess: (value: String) -> Unit,
    onFail: (failure: QrScanFailure) -> Unit,
): () -> Unit {
    val currentOnSuccess by rememberUpdatedState(onSuccess)
    val currentOnFail by rememberUpdatedState(onFail)
    val launcher =
        rememberLauncherForActivityResult(ScanContract()) { result ->
            val value = result.contents
            when {
                value != null -> {
                    Timber.d("QR scanned: %d chars", value.length)
                    currentOnSuccess(value)
                }
                result.originalIntent?.hasExtra(Intents.Scan.MISSING_CAMERA_PERMISSION) == true -> {
                    Timber.w("QR scan failed: no camera permission")
                    currentOnFail(QrScanFailure.NO_CAMERA_PERMISSION)
                }
                else -> Timber.d("QR scan cancelled")
            }
        }
    return {
        launcher.launch(
            ScanOptions()
                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setPrompt("")
                .setBeepEnabled(false)
                .setOrientationLocked(false),
        )
    }
}
