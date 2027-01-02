package com.sujproject.converter // Sesuaikan dengan package name aplikasimu

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.documentfile.provider.DocumentFile
import rikka.shizuku.Shizuku
import java.io.File

class CapCutProjectSaver(
    private val activity: Activity,
    private val safLauncher: ActivityResultLauncher<Intent>
) {
    private val CAPCUT_PACKAGE = "com.lemon.lvoverseas"
    private val CAPCUT_RAW_PATH = "/storage/emulated/0/Android/data/$CAPCUT_PACKAGE/files/newdrafts"
    private val CAPCUT_DOC_URI = Uri.parse(
        "content://com.android.externalstorage.documents/tree/primary%3AAndroid%2Fdata%2F$CAPCUT_PACKAGE%2Ffiles%2Fnewdrafts/document/primary%3AAndroid%2Fdata%2F$CAPCUT_PACKAGE%2Ffiles%2Fnewdrafts"
    )

    private var pendingProjectFolder: File? = null

    /**
     * Panggil fungsi utama ini saat tombol SIMPAN ditekan
     */
    fun simpanOtomatisKeCapCut(folderHasilKonversi: File) {
        pendingProjectFolder = folderHasilKonversi

        // JALUR 1: Cek apakah Shizuku aktif (100% Otomatis tanpa pop-up folder)
        if (isShizukuReady()) {
            val suksesShizuku = injeksiViaShizuku(folderHasilKonversi)
            if (suksesShizuku) {
                Toast.makeText(activity, "Berhasil! Proyek langsung masuk ke CapCut.", Toast.LENGTH_LONG).show()
                return
            }
        }

        // JALUR 2: Cek apakah izin SAF permanen sudah pernah diberikan
        val prefs = activity.getSharedPreferences("SUJ_PREFS", Context.MODE_PRIVATE)
        val savedUri = prefs.getString("capcut_tree_uri", null)
        if (savedUri != null) {
            val suksesSaf = injeksiViaSaf(folderHasilKonversi, Uri.parse(savedUri))
            if (suksesSaf) {
                Toast.makeText(activity, "Berhasil masuk ke proyek CapCut!", Toast.LENGTH_LONG).show()
                return
            }
        }

        // JALUR 3: Minta izin folder SAF sekali (langsung diarahkan ke newdrafts)
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    putExtra(DocumentsContract.EXTRA_INITIAL_URI, CAPCUT_DOC_URI)
                }
            }
            safLauncher.launch(intent)
        } catch (e: Exception) {
            // JALUR 4 (Darurat): Simpan ke folder Download jika semua akses sistem diblokir
            simpanCadanganKeDownload(folderHasilKonversi)
        }
    }

    /**
     * Panggil fungsi ini di dalam callback ActivityResultLauncher SAF
     */
    fun tanganiHasilSaf(resultCode: Int, data: Intent?) {
        val folder = pendingProjectFolder ?: return
        if (resultCode == Activity.RESULT_OK && data?.data != null) {
            val treeUri = data.data!!
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            activity.contentResolver.takePersistableUriPermission(treeUri, flags)

            activity.getSharedPreferences("SUJ_PREFS", Context.MODE_PRIVATE)
                .edit()
                .putString("capcut_tree_uri", treeUri.toString())
                .apply()

            if (injeksiViaSaf(folder, treeUri)) {
                Toast.makeText(activity, "Berhasil masuk ke proyek CapCut!", Toast.LENGTH_LONG).show()
            } else {
                simpanCadanganKeDownload(folder)
            }
        } else {
            Toast.makeText(activity, "Akses folder dibatalkan, menyimpan ke Download...", Toast.LENGTH_SHORT).show()
            simpanCadanganKeDownload(folder)
        }
    }

    private fun isShizukuReady(): Boolean {
        return try {
            if (!Shizuku.pingBinder()) return false
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(1001)
                return false
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun injeksiViaShizuku(sumberFolder: File): Boolean {
        return try {
            val targetPath = "$CAPCUT_RAW_PATH/${sumberFolder.name}"
            val cmd = arrayOf("sh", "-c", "mkdir -p \"$targetPath\" && cp -r \"${sumberFolder.absolutePath}/.\" \"$targetPath/\"")
            val process = Shizuku.newProcess(cmd, null, null)
            process.waitFor() == 0
        } catch (e: Exception) {
            false
        }
    }

    private fun injeksiViaSaf(sumberFolder: File, treeUri: Uri): Boolean {
        return try {
            val rootDoc = DocumentFile.fromTreeUri(activity, treeUri) ?: return false
            val targetDocFolder = rootDoc.createDirectory(sumberFolder.name) ?: return false
            salinRekursifKeDocumentFile(sumberFolder, targetDocFolder)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun salinRekursifKeDocumentFile(sumber: File, tujuan: DocumentFile) {
        sumber.listFiles()?.forEach { file ->
            if (file.isDirectory) {
                val subDir = tujuan.createDirectory(file.name)
                if (subDir != null) salinRekursifKeDocumentFile(file, subDir)
            } else {
                val newFile = tujuan.createFile("application/octet-stream", file.name)
                newFile?.uri?.let { uri ->
                    activity.contentResolver.openOutputStream(uri)?.use { out ->
                        file.inputStream().use { input -> input.copyTo(out) }
                    }
                }
            }
        }
    }

    private fun simpanCadanganKeDownload(sumberFolder: File) {
        val downloadDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "SUJ_PROJECT/${sumberFolder.name}"
        )
        sumberFolder.copyRecursively(downloadDir, overwrite = true)
        Toast.makeText(activity, "Tersimpan di Download/SUJ_PROJECT/${sumberFolder.name}", Toast.LENGTH_LONG).show()
    }
}
