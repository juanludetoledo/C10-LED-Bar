package com.juanlu.c10led

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Actualización de la propia app desde GitHub.
 *  - update.json (en el repo) dice la última versión publicada y la URL del APK de la release.
 *  - En móvil/tablet: descarga el APK y lanza el instalador de Android (pide permiso si hace falta).
 *  - En el coche: deja elegir una carpeta (el USB) y guarda ahí el APK para instalarlo con el gestor de archivos.
 */
object Updater {
    const val URL_UPD = "https://raw.githubusercontent.com/juanludetoledo/C10-LED-Bar/main/update.json"

    data class Info(val codigo: Int, val version: String, val apk: String, val notas: String)

    /** versionCode instalado ahora mismo. */
    fun versionInstalada(ctx: Context): Int = try {
        val p = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        if (android.os.Build.VERSION.SDK_INT >= 28) p.longVersionCode.toInt() else @Suppress("DEPRECATION") p.versionCode
    } catch (e: Exception) { 0 }

    /** Nombre de versión visible (versionName). */
    fun nombreInstalado(ctx: Context): String = try {
        ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "?"
    } catch (e: Exception) { "?" }

    /**
     * Abre una URL siguiendo las redirecciones a mano (hasta 5). Necesario porque los
     * APK de las releases de GitHub redirigen a otro servidor (objects.githubusercontent.com)
     * y HttpURLConnection no siempre sigue ese salto entre dominios. Devuelve la conexion
     * ya con respuesta 200, o lanza excepcion.
     */
    private fun abrir(url: String, lecturaMs: Int): HttpURLConnection {
        var u = url
        var saltos = 0
        while (true) {
            val c = URL(u).openConnection() as HttpURLConnection
            c.instanceFollowRedirects = false
            c.connectTimeout = 15000; c.readTimeout = lecturaMs
            c.setRequestProperty("Accept", "*/*")
            c.setRequestProperty("User-Agent", "C10LED")
            c.connect()
            val code = c.responseCode
            if (code in 300..399 && saltos < 5) {
                val loc = c.getHeaderField("Location")
                c.disconnect()
                if (loc.isNullOrBlank()) throw Exception("redireccion sin Location")
                u = if (loc.startsWith("http")) loc else URL(URL(u), loc).toString()
                saltos++
                continue
            }
            if (code != 200) { c.disconnect(); throw Exception("HTTP $code") }
            return c
        }
    }

    /** Descarga y parsea update.json. Devuelve null si no hay red o el formato falla. */
    fun comprobar(ctx: Context): Info? = try {
        val c = abrir(URL_UPD, 20000)
        val txt = c.inputStream.bufferedReader().use { it.readText() }
        c.disconnect()
        val j = JSONObject(txt)
        val notas = j.optJSONObject("notas")?.optString(I18n.codigo, "") ?: ""
        Info(j.optInt("codigo", 0), j.optString("version", "?"), j.optString("apk", ""), notas)
    } catch (e: Exception) { null }

    /** Descarga el APK a la caché y devuelve el fichero, o null si falla. */
    fun descargarACache(ctx: Context, url: String): File? = try {
        val f = File(ctx.cacheDir, "update.apk")
        val c = abrir(url, 60000)
        c.inputStream.use { inp -> f.outputStream().use { out -> inp.copyTo(out, 65536) } }
        c.disconnect(); f
    } catch (e: Exception) { null }

    /** Copia a la caché un APK elegido por el usuario en el explorador. Devuelve el fichero, o null. */
    fun copiarApk(ctx: Context, uri: Uri): File? = try {
        val f = File(ctx.cacheDir, "update.apk")
        ctx.contentResolver.openInputStream(uri)!!.use { inp -> f.outputStream().use { out -> inp.copyTo(out, 65536) } }
        f
    } catch (e: Exception) { null }

    /** Descarga el APK en la carpeta elegida (USB). Devuelve KB escritos, o 0 si falla. */
    fun descargarAUsb(ctx: Context, tree: Uri, url: String, nombre: String): Long = try {
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val doc = DocumentsContract.createDocument(ctx.contentResolver, parent, "application/vnd.android.package-archive", nombre)
            ?: throw Exception("no se pudo crear el fichero en el USB")
        val c = abrir(url, 60000)
        var n = 0L
        c.inputStream.use { inp ->
            ctx.contentResolver.openOutputStream(doc)!!.use { out ->
                val b = ByteArray(65536); while (true) { val r = inp.read(b); if (r <= 0) break; out.write(b, 0, r); n += r }
            }
        }
        c.disconnect(); n / 1024
    } catch (e: Exception) { 0 }

    /** ¿Puede la app instalar APKs sin que el usuario active el permiso de "orígenes desconocidos"? */
    fun puedeInstalar(ctx: Context): Boolean = try {
        ctx.packageManager.canRequestPackageInstalls()
    } catch (e: Exception) { false }

    /** Abre los ajustes para conceder el permiso de instalar APKs. */
    fun pedirPermisoInstalar(ctx: Context) {
        try {
            ctx.startActivity(Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + ctx.packageName))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) { }
    }

    /** Lanza el instalador de Android con el APK descargado (vía FileProvider). */
    fun lanzarInstalador(ctx: Context, f: File) {
        try {
            val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", f)
            ctx.startActivity(Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) { }
    }
}

/** Tarjeta de "Buscar actualización" para la pestaña SISTEMA. */
@Composable
internal fun TarjetaActualizacion() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var fase by remember { mutableStateOf(0) }          // 0 inicio · 1 comprobando · 2 resultado
    var ocupado by remember { mutableStateOf(false) }   // descargando
    var info by remember { mutableStateOf<Updater.Info?>(null) }
    var alDia by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf("") }

    val verInst = remember { Updater.versionInstalada(ctx) }
    val nombreInst = remember { Updater.nombreInstalado(ctx) }

    // Selector de carpeta (USB) para el modo coche.
    val pickUsb = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        val i = info
        if (tree == null || i == null) return@rememberLauncherForActivityResult
        ocupado = true; aviso = ""
        scope.launch {
            try { ctx.contentResolver.takePersistableUriPermission(tree,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION) } catch (e: Exception) {}
            val nombre = "C10-LED-Control-" + i.version + ".apk"
            val kb = withContext(Dispatchers.IO) { Updater.descargarAUsb(ctx, tree, i.apk, nombre) }
            ocupado = false
            aviso = if (kb > 0) I18n.t("up_usb_ok", nombre) else I18n.t("up_err")
        }
    }

    // Selector de archivos: elegir un APK del explorador e instalarlo (sin pasar por el navegador).
    val pickApk = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        ocupado = true; aviso = ""
        scope.launch {
            val f = withContext(Dispatchers.IO) { Updater.copiarApk(ctx, uri) }
            ocupado = false
            when {
                f == null -> aviso = I18n.t("up_err")
                !Updater.puedeInstalar(ctx) -> { aviso = I18n.t("up_perm"); Updater.pedirPermisoInstalar(ctx) }
                else -> Updater.lanzarInstalador(ctx, f)
            }
        }
    }

    Tarjeta {
        Etiq(I18n.t("up_title"))
        Text(I18n.t("up_actual", nombreInst), color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))

        if (fase == 1 || ocupado) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Acento)
                Spacer(Modifier.width(10.dp))
                Text(if (ocupado) I18n.t("up_bajando") else I18n.t("up_comprobando"), color = Txt, fontSize = 13.sp)
            }
            return@Tarjeta
        }

        if (fase == 2) {
            val i = info
            if (alDia || i == null) {
                Nota(if (aviso.isNotBlank()) aviso else I18n.t("up_aldia"))
            } else {
                Text(I18n.t("up_hay", i.version), color = Acento, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                if (i.notas.isNotBlank()) { Spacer(Modifier.height(4.dp)); Text(i.notas, color = Txt, fontSize = 12.sp, lineHeight = 17.sp) }
                Spacer(Modifier.height(10.dp))
                Nota(I18n.t("up_elige"))
                Spacer(Modifier.height(8.dp))
                Boton(I18n.t("up_instalar"), Modifier.fillMaxWidth(), principal = true) {
                    ocupado = true; aviso = ""
                    scope.launch {
                        val f = withContext(Dispatchers.IO) { Updater.descargarACache(ctx, i.apk) }
                        ocupado = false
                        when {
                            f == null -> aviso = I18n.t("up_err")
                            !Updater.puedeInstalar(ctx) -> { aviso = I18n.t("up_perm"); Updater.pedirPermisoInstalar(ctx) }
                            else -> Updater.lanzarInstalador(ctx, f)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Boton(I18n.t("up_usb"), Modifier.fillMaxWidth()) { pickUsb.launch(null) }
                if (aviso.isNotBlank()) { Spacer(Modifier.height(8.dp)); Nota(aviso) }
            }
            Spacer(Modifier.height(10.dp))
        }

        Boton(I18n.t("up_buscar"), Modifier.fillMaxWidth()) {
            fase = 1; aviso = ""
            scope.launch {
                val r = withContext(Dispatchers.IO) { Updater.comprobar(ctx) }
                if (r == null) { info = null; alDia = false; aviso = I18n.t("up_err_red") }
                else { info = r; alDia = r.codigo <= verInst }
                fase = 2
            }
        }
        Spacer(Modifier.height(6.dp))
        Boton(I18n.t("up_archivo"), Modifier.fillMaxWidth()) { pickApk.launch(arrayOf("*/*")) }
    }
}
