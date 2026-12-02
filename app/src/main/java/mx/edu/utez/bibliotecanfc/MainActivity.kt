package mx.edu.utez.bibliotecanfc

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utez.bibliotecanfc.data.AppSettingsStore
import mx.edu.utez.bibliotecanfc.data.LibraryDatabase
import mx.edu.utez.bibliotecanfc.data.LoanReminderScheduler
import mx.edu.utez.bibliotecanfc.data.RememberedSessionStore
import mx.edu.utez.bibliotecanfc.data.retrofit.RetrofitClient
import mx.edu.utez.bibliotecanfc.presentation.LibraryViewModel
import mx.edu.utez.bibliotecanfc.presentation.LibraryViewModelFactory
import mx.edu.utez.bibliotecanfc.presentation.NfcAction
import mx.edu.utez.bibliotecanfc.presentation.NfcResult
import mx.edu.utez.bibliotecanfc.ui.LibraryApp
import java.nio.charset.Charset
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : ComponentActivity() {
    companion object {
        private const val DEBUG_TAG = "NFC_DEBUG"
        private const val WRITE_TAG = "NFC_WRITE"
    }

    private var nfcAdapter: NfcAdapter? = null
    private var nfcPendingIntent: PendingIntent? = null
    @Volatile private var activeNfcAction: NfcAction = NfcAction.Idle
    @Volatile private var readerModeEnabled = false
    @Volatile private var onNfcResult: ((NfcResult) -> Unit)? = null
    private val tagHandled = AtomicBoolean(false)
    private val readerCallback = NfcAdapter.ReaderCallback { tag -> handleTag(tag) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        nfcPendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        Log.d(DEBUG_TAG, "onCreate; adaptador=$nfcAdapter")

        val database = LibraryDatabase.getInstance(applicationContext)
        val sessionStore = RememberedSessionStore(applicationContext)
        val appSettingsStore = AppSettingsStore(applicationContext)
        val loanReminderScheduler = LoanReminderScheduler(applicationContext)

        setContent {
            var darkTheme by remember { mutableStateOf(appSettingsStore.isDarkThemeEnabled()) }
            val libraryViewModel: LibraryViewModel = viewModel(factory = LibraryViewModelFactory(
                database.bookDao(), database.copyDao(), RetrofitClient.apiService, sessionStore, appSettingsStore, loanReminderScheduler
            ))
            val nfcAction by libraryViewModel.nfcAction.collectAsState()
            LaunchedEffect(nfcAction) {
                Log.d(DEBUG_TAG, "LaunchedEffect NFC; acción=$nfcAction")
                configureNfc(nfcAction, libraryViewModel::onNfcResult)
            }
            LibraryApp(libraryViewModel, darkTheme) { enabled ->
                darkTheme = enabled
                appSettingsStore.setDarkThemeEnabled(enabled)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(DEBUG_TAG, "onResume; acción=$activeNfcAction")
        syncReaderMode()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        @Suppress("DEPRECATION")
        val tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG) as? Tag
        if (tag != null) {
            Log.d(DEBUG_TAG, "Foreground dispatch recibió tarjeta; acción=$activeNfcAction")
            Thread { handleTag(tag) }.start()
        }
    }

    override fun onPause() {
        disableReaderMode()
        super.onPause()
    }

    private fun configureNfc(action: NfcAction, callback: (NfcResult) -> Unit) {
        Log.d(DEBUG_TAG, "configureNfc; acción=$action")
        onNfcResult = callback

        if (action == NfcAction.Idle) {
            activeNfcAction = NfcAction.Idle
            disableReaderMode()
            return
        }

        val adapter = nfcAdapter
        if (adapter == null) {
            activeNfcAction = NfcAction.Idle
            callback(NfcResult.Failed("Este dispositivo no cuenta con NFC."))
            return
        }
        if (!adapter.isEnabled) {
            activeNfcAction = NfcAction.Idle
            callback(NfcResult.Failed("Activa NFC en los ajustes del teléfono e inténtalo de nuevo."))
            return
        }

        if (activeNfcAction != action && readerModeEnabled) disableReaderMode()
        if (activeNfcAction != action) tagHandled.set(false)
        activeNfcAction = action
        syncReaderMode()
    }

    private fun syncReaderMode() {
        val adapter = nfcAdapter ?: return
        Log.d(DEBUG_TAG, "syncNfcDispatch; enabled=${adapter.isEnabled}, action=$activeNfcAction, active=$readerModeEnabled")
        if (!adapter.isEnabled || activeNfcAction == NfcAction.Idle || readerModeEnabled || isFinishing) return

        try {
            Log.d(DEBUG_TAG, "Activando Foreground Dispatch")
            Toast.makeText(this, "Lector NFC activado", Toast.LENGTH_SHORT).show()
            adapter.enableForegroundDispatch(
                this,
                nfcPendingIntent,
                arrayOf(IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED)),
                null
            )
            readerModeEnabled = true
            Log.d(DEBUG_TAG, "Foreground Dispatch activado")
        } catch (error: IllegalStateException) {
            Log.e(DEBUG_TAG, "No se pudo activar Foreground Dispatch", error)
            runOnUiThread { onNfcResult?.invoke(NfcResult.Failed("No se pudo activar el lector NFC.")) }
        }
    }

    private fun disableReaderMode() {
        if (!readerModeEnabled) return
        try { nfcAdapter?.disableForegroundDispatch(this) } catch (error: IllegalStateException) {
            Log.e(DEBUG_TAG, "No se pudo desactivar Foreground Dispatch", error)
        } finally {
            readerModeEnabled = false
        }
    }

    private fun handleTag(tag: Tag) {
        Log.d(DEBUG_TAG, "Callback recibido; tecnologías=${tag.techList.joinToString()}")
        runOnUiThread {
            Toast.makeText(this, "Tarjeta recibida por la aplicación", Toast.LENGTH_SHORT).show()
        }
        if (!tagHandled.compareAndSet(false, true)) {
            Log.d(DEBUG_TAG, "Tarjeta ignorada porque ya fue procesada")
            return
        }

        val action = activeNfcAction
        Log.d(DEBUG_TAG, "Procesando acción=$action")

        when (action) {
            NfcAction.Idle -> finishNfcOperation()
            NfcAction.ReadCopy -> {
                val payload = readTextPayload(tag)
                Log.d(DEBUG_TAG, "Payload leído=$payload")
                runOnUiThread {
                    if (payload == null) onNfcResult?.invoke(NfcResult.Failed("La tarjeta fue detectada, pero no contiene un texto NDEF."))
                    else onNfcResult?.invoke(NfcResult.Read(payload))
                    finishNfcOperation()
                }
            }
            is NfcAction.WriteCopy -> {
                val payload = "EJEMPLAR:${action.copyId}"
                runOnUiThread {
                    Toast.makeText(this, "Intentando escribir $payload", Toast.LENGTH_SHORT).show()
                }
                val written = writeTextPayload(tag, payload)
                runOnUiThread {
                    if (written) onNfcResult?.invoke(NfcResult.Written(action.copyId, payload))
                    else onNfcResult?.invoke(NfcResult.Failed("No se pudo escribir la etiqueta. Verifica que esté desbloqueada y vuelve a intentarlo."))
                    if (!written) Toast.makeText(this, "Falló la escritura NFC", Toast.LENGTH_LONG).show()
                    finishNfcOperation()
                }
            }
        }
    }

    private fun finishNfcOperation() {
        activeNfcAction = NfcAction.Idle
        disableReaderMode()
    }

    private fun readTextPayload(tag: Tag): String? {
        val ndef = Ndef.get(tag) ?: run {
            Log.e(DEBUG_TAG, "La tarjeta no expone NDEF")
            return null
        }
        return try {
            ndef.connect()
            ndef.ndefMessage?.records.orEmpty().firstNotNullOfOrNull { record ->
                if (record.tnf != NdefRecord.TNF_WELL_KNOWN || !record.type.contentEquals(NdefRecord.RTD_TEXT)) null
                else decodeTextRecord(record)
            }
        } catch (error: Exception) {
            Log.e(DEBUG_TAG, "Error real al leer NFC: ${error.javaClass.simpleName}: ${error.message}", error)
            null
        } finally {
            try { ndef.close() } catch (_: Exception) { }
        }
    }

    private fun decodeTextRecord(record: NdefRecord): String? {
        val bytes = record.payload
        if (bytes.isEmpty()) return null
        val status = bytes[0].toInt() and 0xFF
        val textStart = 1 + (status and 0x3F)
        if (textStart > bytes.size) return null
        return String(bytes, textStart, bytes.size - textStart,
            Charset.forName(if ((status and 0x80) == 0) "UTF-8" else "UTF-16"))
    }

    private fun writeTextPayload(tag: Tag, text: String): Boolean {
        val message = NdefMessage(arrayOf(NdefRecord.createTextRecord("es", text)))
        val required = message.toByteArray().size
        val ndef = Ndef.get(tag)
        Log.d(WRITE_TAG, "Iniciando escritura=$text; tecnologías=${tag.techList.joinToString()}")

        if (ndef != null) {
            return try {
                ndef.connect()
                Log.d(WRITE_TAG, "NDEF conectado; writable=${ndef.isWritable}; max=${ndef.maxSize}; required=$required")
                if (!ndef.isWritable) return false
                if (ndef.maxSize < required) return false
                ndef.writeNdefMessage(message)
                Log.d(WRITE_TAG, "Escritura correcta")
                true
            } catch (error: Exception) {
                Log.e(WRITE_TAG, "Error real al escribir: ${error.javaClass.simpleName}: ${error.message}", error)
                false
            } finally {
                try { ndef.close() } catch (_: Exception) { }
            }
        }

        val formatable = NdefFormatable.get(tag) ?: run {
            Log.e(WRITE_TAG, "La tarjeta no es NDEF ni NdefFormatable")
            return false
        }
        return try {
            formatable.connect()
            formatable.format(message)
            Log.d(WRITE_TAG, "Tarjeta formateada y escrita")
            true
        } catch (error: Exception) {
            Log.e(WRITE_TAG, "Error real al formatear: ${error.javaClass.simpleName}: ${error.message}", error)
            false
        } finally {
            try { formatable.close() } catch (_: Exception) { }
        }
    }
}
