package com.ionicbyte.dnicalc

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val ads = AdSession(this)
        setContent {
            val palette = if (isSystemInDarkTheme()) darkColorScheme(
                primary = Color(0xFFFFB49E), onPrimary = Color(0xFF581905),
                primaryContainer = Color(0xFF72311F), onPrimaryContainer = Color(0xFFFFDBCF),
                background = Color(0xFF1D1715), surface = Color(0xFF1D1715),
                surfaceContainer = Color(0xFF302624), onSurfaceVariant = Color(0xFFE2C9C1)
            ) else lightColorScheme(
                primary = Color(0xFFA93619), onPrimary = Color.White,
                primaryContainer = Color(0xFFFFDBCF), onPrimaryContainer = Color(0xFF68210D),
                background = Color(0xFFFFF8F5), surface = Color(0xFFFFF8F5),
                surfaceContainer = Color.White, onSurfaceVariant = Color(0xFF64504B)
            )
            MaterialTheme(colorScheme = palette) { Calculator(ads) }
        }
        session = ads
        ads.start()
    }

    private lateinit var session: AdSession

    override fun onResume() {
        super.onResume()
        session.retryIfNeeded()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Calculator(ads: AdSession, model: DocumentModel = viewModel()) {
    val state by model.screen.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxSize(), color = colors.background) {
        Box(Modifier.safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 620.dp).fillMaxSize()) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = RoundedCornerShape(14.dp), color = colors.primary) {
                            Canvas(Modifier.size(44.dp)) {
                                val ink = colors.onPrimary
                                drawRoundRect(ink, topLeft = center.copy(x = size.width*.16f, y = size.height*.25f),
                                    size = size.copy(width = size.width*.68f, height = size.height*.5f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()))
                                drawCircle(colors.primary, size.width*.085f, center.copy(x = size.width*.35f))
                                for (y in listOf(.44f,.56f)) drawLine(colors.primary,
                                    center.copy(x = size.width*.51f, y = size.height*y),
                                    center.copy(x = size.width*.73f, y = size.height*y), 2.dp.toPx())
                            }
                        }
                        Text("Calculador DNI", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    PrimaryTabRow(selectedTabIndex = state.page.ordinal) {
                        Page.entries.forEach { page ->
                            Tab(selected = page == state.page, onClick = {
                                focus.clearFocus()
                                model.select(page)
                            }, text = { Text(page.title) })
                        }
                    }
                    when (state.page) {
                        Page.GUIDE -> Guide(ads)
                        else -> Form(state, model, ads)
                    }
                }
                val showBanner = state.bannerEligible
                if (ads.ready && showBanner && !WindowInsets.isImeVisible && LocalWindowInfo.current.containerSize.height > with(LocalDensity.current) { 600.dp.roundToPx() }) {
                    Banner()
                }
            }
        }
    }
}

@Composable
private fun Form(state: Screen, model: DocumentModel, ads: AdSession) {
    val checking = state.page == Page.CHECK
    val focus = LocalFocusManager.current
    val input = if (checking) state.document else state.body
    val normalized = Documents.normalize(input)
    val check = if (checking) Documents.check(input) else null
    val result = state.result
    val error = if (checking) normalized.length >= 9 && check == null else state.attempt && result == null
    val submit = {
        focus.clearFocus()
        if (!checking) model.calculate()
    }
    val hint = when {
        checking -> "Ej. 12345678Z, X1234567L o B12345674"
        state.nie -> "X, Y o Z y siete cifras, sin la letra final"
        else -> "Ocho cifras, incluidos los ceros iniciales"
    }
    Text(if (checking) "Comprueba un documento" else "Calcula la letra",
        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(18.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!checking) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("DNI", "NIE").forEachIndexed { index, name ->
                    val selected = state.nie == (index == 1)
                    FilterChip(selected, { if (!selected) model.mode(index == 1) }, { Text(name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer))
                }
            }
            OutlinedTextField(input, model::edit, Modifier.fillMaxWidth().testTag("input"),
                label = { Text(when {
                    checking -> "DNI, NIE o NIF de entidad"
                    state.nie -> "Número de NIE"
                    else -> "Número de DNI"
                }) }, singleLine = true, isError = error,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false,
                    keyboardType = if (!checking && !state.nie) KeyboardType.Number else KeyboardType.Ascii,
                    imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }))
            Text(when {
                error -> "Revisa el formato. $hint."
                checking && normalized.length in 1..8 -> "Caracteres pendientes: ${9 - normalized.length}"
                else -> hint
            }, style = MaterialTheme.typography.bodyMedium,
                color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            if (!checking && result == null) {
                Button(submit, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = input.isNotBlank()) {
                    Text("Calcular letra")
                }
            }
            if (input.isNotEmpty()) TextButton({
                focus.clearFocus()
                model.edit("")
                if (!checking && result != null && !state.nie) ads.restartDni()
            }) { Text(if (!checking && result != null) "Nuevo cálculo" else "Borrar") }
        }
    }
    if (!checking && result != null) ResultCard(result)
    if (check != null) {
        val name = if (check.kind == Kind.ENTITY) "NIF de entidad" else check.kind.name
        Panel {
            Heading(if (check.valid) "Control correcto" else "Control incorrecto")
            Text("$name · " + if (check.valid) "El carácter de control coincide." else "El carácter de control no coincide.")
        }
    }
    Text(if (checking) "Solo comprueba el formato y el carácter de control. No acredita la identidad ni la existencia del documento."
        else "El cálculo se realiza en tu dispositivo. Puedes pegar números con puntos, espacios o guiones.",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun Heading(label: String) {
    Text(label, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun ResultCard(result: String) {
    val context = LocalContext.current
    fun copy(value: String) {
        val clip = ClipData.newPlainText("Resultado", value)
        clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
        context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
        if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
    }
    Panel {
        Heading("Letra de control: ${result.last()}")
        Text(result, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
        FlowRow {
            TextButton({ copy(result) }) { Text("Copiar todo") }
            TextButton({ copy(result.last().toString()) }) { Text("Copiar letra") }
        }
    }
}

@Composable
private fun Guide(ads: AdSession) {
    Heading("Cómo funciona")
    Text("DNI · Divide las ocho cifras entre 23. El resto indica la posición de la letra en TRWAGMYFPDXBNJZSQVHLCKE, empezando por cero. Por ejemplo, 12345678 da la Z.")
    Text("NIE · Sustituye la X por 0, la Y por 1 o la Z por 2 y aplica el mismo cálculo. Ejemplo: X1234567L.")
    Text("NIF de entidad (antes CIF) · Introduce la letra inicial, siete cifras y el control. Se duplican las cifras de posición impar y se suman los dígitos de los productos y las cifras pares. La diferencia hasta el siguiente múltiplo de diez determina el control, numérico o alfabético según la entidad.")
    Heading("Ejemplo paso a paso")
    Text("Para el DNI 12345678, el cociente entero es 536768. Al multiplicarlo por 23 obtenemos 12345664. La diferencia es 14, que corresponde a la Z. El documento completo es 12345678Z.")
    Text("Con un NIE como Y1234567, la Y se convierte en 1. El número 11234567 deja un resto de 10 al dividirlo entre 23. La letra de control es X y se conserva la Y original.")
    if (ads.ready) GuideAd()
    Heading("Preguntas frecuentes")
    Text("¿Por qué no coincide? Comprueba los ceros iniciales y distingue la letra O del número 0. En Validar debes incluir el carácter final.")
    Text("¿Es un servicio oficial? No. Es una herramienta independiente. No consulta registros públicos ni verifica la vigencia del documento.")
    Heading("Privacidad")
    Text("La aplicación procesa los números en memoria, sin guardarlos ni enviarlos a los anunciantes. Si copias un resultado, pasa al portapapeles del sistema.")
    Text("Usamos Google AdMob para mostrar publicidad. Google puede tratar identificadores, dirección IP, interacciones y diagnósticos para publicidad, medición y prevención del fraude.")
    if (ads.privacyOptions) OutlinedButton(ads::privacy) { Text("Opciones de privacidad") }
    Text("Ionic Byte · dnicalc@nixijav.com")
    val uri = LocalUriHandler.current
    val context = LocalContext.current
    fun open(url: String) {
        try {
            uri.openUri(url)
        } catch (_: IllegalArgumentException) {
            Toast.makeText(context, "No hay navegador disponible", Toast.LENGTH_SHORT).show()
        }
    }
    TextButton({ open("https://vilabesada.com/app-privacy-policy.html") }) {
        Text("Política de privacidad")
    }
    TextButton({ open("https://policies.google.com/technologies/partner-sites?hl=es") }) {
        Text("Cómo usa Google los datos")
    }
}
