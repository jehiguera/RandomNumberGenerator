package com.jehiguera.randomnumbergenerator

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.SecureRandom
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val lightColors = lightColorScheme(
    primary = Color(0xFF704188), onPrimary = Color.White,
    primaryContainer = Color(0xFFF2DAFF), onPrimaryContainer = Color(0xFF2D113B),
    secondaryContainer = Color(0xFFFFE0C0), onSecondaryContainer = Color(0xFF392006),
    surface = Color(0xFFFFF8FC), onSurface = Color(0xFF231923)
)
private val darkColors = darkColorScheme(
    primary = Color(0xFFDEB6F4), onPrimary = Color(0xFF3A184B),
    primaryContainer = Color(0xFF512963), onPrimaryContainer = Color(0xFFF2DAFF),
    secondaryContainer = Color(0xFF563917), onSecondaryContainer = Color(0xFFFFE0C0),
    surface = Color(0xFF1F1722), onSurface = Color(0xFFF0E1ED)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColors else lightColors) { RandomizerApp() } }
    }
}

private data class Tool(val id: String, val name: String, val symbol: String, val description: String)

private val tools = listOf(
    Tool("list", "Ruleta", "🎡", "Gira y deja que el gato decida"),
    Tool("dice", "Dados", "🎲", "Lanza hasta veinte dados"),
    Tool("teams", "Equipos", "🧶", "Reparte participantes al azar"),
    Tool("number", "Números", "🔢", "Elige un rango y una cantidad"),
    Tool("coin", "Moneda", "🪙", "Cara o cruz"),
    Tool("yesno", "Sí o no", "❓", "Resuelve una duda"),
    Tool("rps", "Piedra, papel o tijera", "✊", "Elige una jugada"),
    Tool("color", "Color al azar", "🎨", "Descubre un color"),
    Tool("bottle", "Girar botella", "🍾", "Elige una dirección")
)

@Composable
private fun RandomizerApp() {
    var selected by rememberSaveable { mutableStateOf("") }
    val back: () -> Unit = { selected = "" }
    BackHandler(enabled = selected.isNotEmpty(), onBack = back)
    when (selected) {
        "" -> Home { selected = it }
        "list" -> RouletteScreen(back)
        "dice" -> DiceScreen(back)
        "teams" -> TeamsScreen(back)
        "number" -> NumbersScreen(back)
        "about" -> AboutScreen(back)
        else -> tools.firstOrNull { it.id == selected }?.let { SimpleScreen(it, back) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolScreen(title: String, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(title) }, navigationIcon = { TextButton(onClick = back) { Text("‹ Inicio") } })
    }) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
private fun Home(open: (String) -> Unit) {
    Scaffold { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Randomizer", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Text("Pequeñas decisiones. Grandes maullidos.", style = MaterialTheme.typography.bodyMedium)
                    }
                    CatMascot(Modifier.size(76.dp))
                }
            }
            Text("Elige una herramienta", style = MaterialTheme.typography.titleLarge)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = if (maxWidth < 320.dp) 1 else if (maxWidth > 680.dp) 3 else 2
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    tools.chunked(columns).forEach { group ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            group.forEach { tool ->
                                ElevatedCard(onClick = { open(tool.id) }, modifier = Modifier.weight(1f).heightIn(min = 116.dp)) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(tool.symbol, fontSize = 24.sp, modifier = Modifier.clearAndSetSemantics {})
                                        Text(tool.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(tool.description, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            repeat(columns - group.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            TextButton(onClick = { open("about") }, modifier = Modifier.fillMaxWidth()) { Text("Acerca de y privacidad") }
        }
    }
}

private const val DEVELOPER_EMAIL = "jhiguera@ieee.org"

@Composable
private fun AboutScreen(back: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var feedback by rememberSaveable { mutableStateOf("") }
    ToolScreen("Acerca de Randomizer", back) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Randomizer", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Pequeñas decisiones. Grandes maullidos.", style = MaterialTheme.typography.bodyMedium)
                    Text("Versión " + BuildConfig.VERSION_NAME, style = MaterialTheme.typography.labelMedium)
                }
                CatMascot(Modifier.size(60.dp))
            }
        }

        Text("Desarrollador", style = MaterialTheme.typography.titleLarge)
        Text("Jorge Higuera Portilla", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text(DEVELOPER_EMAIL, style = MaterialTheme.typography.bodyMedium)
        Button(
            onClick = {
                try {
                    context.startActivity(
                        Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", DEVELOPER_EMAIL, null))
                            .putExtra(Intent.EXTRA_SUBJECT, "Randomizer: consulta o sugerencia")
                    )
                    feedback = ""
                } catch (_: ActivityNotFoundException) {
                    feedback = "No hay una app de correo disponible. Puedes copiar la dirección."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Escribir al desarrollador") }
        OutlinedButton(
            onClick = {
                clipboard.setText(AnnotatedString(DEVELOPER_EMAIL))
                feedback = "Correo copiado."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Copiar correo") }
        if (feedback.isNotEmpty()) Notice(feedback)

        HorizontalDivider()
        Text("Qué puedes hacer", style = MaterialTheme.typography.titleLarge)
        AboutFeature("Números", "Elige un rango y una cantidad, con o sin repetición. Activa Ambiente CESA para ver escenas de electrónica.")
        AboutFeature("Ruleta y equipos", "Sortea opciones de tus listas o reparte participantes en equipos equilibrados y comparte el resultado.")
        AboutFeature("Dados y decisiones rápidas", "Lanza hasta 20 dados, tira una moneda, elige sí o no, juega a piedra, papel o tijera, saca un color o gira la botella.")

        HorizontalDivider()
        Text("Privacidad", style = MaterialTheme.typography.titleLarge)
        Text("Los sorteos funcionan sin conexión, sin cuenta, sin anuncios y sin analítica de la app. Tus listas se guardan en este dispositivo y puedes borrarlas desde la ruleta.")
        Text("Si copias o compartes algo, Android entrega el resultado al portapapeles o a la app que elijas. Randomizer no lo envía por su cuenta.")
    }
}

@Composable
private fun AboutFeature(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(description, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CatMascot(modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = "Mascota de Randomizer: una gata tricolor" }) {
        fun point(x: Float, y: Float) = Offset(size.width * x, size.height * y)
        val head = Path().apply {
            moveTo(size.width * .15f, size.height * .55f)
            lineTo(size.width * .20f, size.height * .13f)
            lineTo(size.width * .39f, size.height * .34f)
            lineTo(size.width * .61f, size.height * .34f)
            lineTo(size.width * .82f, size.height * .13f)
            lineTo(size.width * .86f, size.height * .59f)
            cubicTo(size.width * .93f, size.height * 1.03f, size.width * .07f, size.height * 1.03f, size.width * .15f, size.height * .55f)
            close()
        }
        drawPath(head, Color(0xFF493228))
        drawOval(Color(0xFFD98B49), topLeft = point(.17f, .37f), size = Size(size.width * .36f, size.height * .36f))
        drawOval(Color(0xFFFFE9CF), topLeft = point(.29f, .59f), size = Size(size.width * .42f, size.height * .28f))
        drawCircle(Color(0xFFCCEA85), size.width * .039f, point(.35f, .57f))
        drawCircle(Color(0xFFCCEA85), size.width * .039f, point(.65f, .57f))
        drawCircle(Color(0xFF673C4D), size.width * .034f, point(.50f, .70f))
        for (i in 0..1) {
            val y = .68f + i * .06f
            drawLine(Color(0xFFB88C72), point(.12f, y), point(.34f, y + .03f), size.width * .023f)
            drawLine(Color(0xFFB88C72), point(.66f, y + .03f), point(.89f, y), size.width * .023f)
        }
    }
}

@Composable
private fun NumbersScreen(back: () -> Unit) {
    var minimum by rememberSaveable { mutableStateOf("1") }
    var maximum by rememberSaveable { mutableStateOf("100") }
    var quantity by rememberSaveable { mutableStateOf("6") }
    var unique by rememberSaveable { mutableStateOf(true) }
    var result by rememberSaveable { mutableStateOf<IntArray?>(null) }
    var error by rememberSaveable { mutableStateOf("") }
    val rng = remember { SecureRandom() }
    val clipboard = LocalClipboardManager.current
    var cesaEnabled by rememberSaveable { mutableStateOf(true) }
    var cesaIndex by rememberSaveable { mutableIntStateOf(-1) }
    var cesaRemaining by rememberSaveable { mutableIntStateOf(0) }
    // Scenes have their own random stream and do not consume a numbers draw.
    val cesaRng = remember { SecureRandom() }
    val cesaTopic = CesaTopic.entries.getOrNull(cesaIndex)
    ToolScreen("Números al azar", back) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Ambiente CESA", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Switch(
                checked = cesaEnabled,
                onCheckedChange = { cesaEnabled = it },
                modifier = Modifier.semantics { contentDescription = "Ambiente CESA" }
            )
        }
        if (cesaEnabled) CesaScene(cesaTopic) { CatMascot(Modifier.size(26.dp)) }
        OutlinedTextField(minimum, { minimum = it.take(11) }, label = { Text("Mínimo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(maximum, { maximum = it.take(11) }, label = { Text("Máximo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(quantity, { quantity = it.take(5) }, label = { Text("Cantidad") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Switch(unique, onCheckedChange = { unique = it }, modifier = Modifier.semantics { contentDescription = "Sin números repetidos" })
            Text("Sin números repetidos")
        }
        Button(onClick = {
            val min = minimum.toIntOrNull()
            val max = maximum.toIntOrNull()
            val count = quantity.toIntOrNull()
            error = when {
                min == null || max == null || count == null -> "Introduce números enteros válidos."
                min > max -> "El mínimo no puede superar al máximo."
                count !in 1..10_000 -> "Introduce una cantidad entre 1 y 10.000."
                unique && count.toLong() > max.toLong() - min + 1 -> "No hay suficientes números distintos."
                else -> ""
            }
            result = if (error.isEmpty()) {
                val numbers = RandomRules.randomNumbers(min!!, max!!, count!!, unique, rng).toIntArray()
                if (cesaEnabled) {
                    val draw = drawCesaTopic(cesaRemaining, cesaTopic, cesaRng)
                    cesaRemaining = draw.remaining
                    cesaIndex = draw.topic.ordinal
                }
                numbers
            } else null
        }, modifier = Modifier.fillMaxWidth()) { Text("Generar") }
        if (error.isNotEmpty()) Notice(error, isError = true)
        result?.let { values ->
            val summary = values.take(100).joinToString(" · ")
            Notice(if (values.size > 100) summary + " · …\nMostrando 100 de " + values.size + ". Puedes copiar la lista completa." else summary)
            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(values.joinToString(", "))) }, modifier = Modifier.fillMaxWidth()) { Text("Copiar todos") }
        }
    }
}

@Composable
private fun Notice(message: String, isError: Boolean = false) {
    Text(
        message, style = MaterialTheme.typography.titleMedium,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun Counter(label: String, count: Int, min: Int, max: Int, enabled: Boolean, update: (Int) -> Unit) {
    Text(label, style = MaterialTheme.typography.titleMedium)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = { update(count - 1) }, enabled = enabled && count > min, modifier = Modifier.semantics { contentDescription = "Reducir cantidad" }) { Text("−") }
        Text(count.toString(), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        OutlinedButton(onClick = { update(count + 1) }, enabled = enabled && count < max, modifier = Modifier.semantics { contentDescription = "Aumentar cantidad" }) { Text("+") }
    }
}

private fun preferences(context: Context) = context.getSharedPreferences("randomizer_local", Context.MODE_PRIVATE)

@Composable
private fun DiceScreen(back: () -> Unit) {
    var count by rememberSaveable { mutableIntStateOf(2) }
    var dice by rememberSaveable { mutableStateOf(intArrayOf()) }
    var pending by rememberSaveable { mutableStateOf<IntArray?>(null) }
    var haptics by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val rng = remember { SecureRandom() }
    val feedback = LocalHapticFeedback.current
    LaunchedEffect(pending) {
        val next = pending ?: return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        dice = next
        pending = null
        if (haptics) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    ToolScreen("Dados", back) {
        Counter("Cantidad de dados", count, 1, 20, pending == null) { count = it }
        val moving = pending != null
        val shown = if (moving) {
            IntArray(count) { index -> ((progress.value * 13f).toInt() + index * 3) % 6 + 1 }
        } else dice
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = (maxWidth / 58.dp).toInt().coerceIn(2, 8)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shown.toList().chunked(columns).forEachIndexed { row, values ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        values.forEachIndexed { col, value ->
                            val index = row * columns + col
                            val angle = if (moving && progress.value > 0f) progress.value * 360f * (if (index % 2 == 0) 1f else -1f) else 0f
                            Box(
                                Modifier.size(48.dp).rotate(angle).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
                                    .clearAndSetSemantics { if (!moving) contentDescription = "Dado " + (index + 1) + ": " + value },
                                contentAlignment = Alignment.Center
                            ) {
                                DiePips(value)
                            }
                        }
                    }
                }
            }
        }
        if (moving) Notice("Lanzando…") else if (dice.isNotEmpty()) Notice("Total: " + dice.sum())
        Button(onClick = { pending = IntArray(count) { rng.nextInt(6) + 1 } }, enabled = !moving, modifier = Modifier.fillMaxWidth()) { Text("Lanzar dados") }
        HapticSwitch(haptics) { haptics = it }
    }
}

@Composable
private fun DiePips(value: Int) {
    val ink = MaterialTheme.colorScheme.onPrimaryContainer
    Canvas(Modifier.size(36.dp)) {
        val corner = .27f
        val far = .73f
        fun pip(x: Float, y: Float) = drawCircle(ink, size.minDimension * .077f, Offset(size.width * x, size.height * y))
        if (value % 2 != 0) pip(.5f, .5f)
        if (value >= 2) { pip(corner, corner); pip(far, far) }
        if (value >= 4) { pip(far, corner); pip(corner, far) }
        if (value == 6) { pip(corner, .5f); pip(far, .5f) }
    }
}

@Composable
private fun HapticSwitch(value: Boolean, update: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Switch(value, onCheckedChange = update, modifier = Modifier.semantics { contentDescription = "Vibración al terminar" })
        Text("Vibración al terminar")
    }
}

private const val INITIAL_OPTIONS = "Pizza\nPelícula\nPaseo\nLeer\nVideojuego\nCocinar"
private const val PRESETS_KEY = "roulette_presets"
private val wheelPalette = listOf(
    Color(0xFFF8D987), Color(0xFFDCC6F3), Color(0xFFB8DFD4), Color(0xFFF5BDCD),
    Color(0xFFEACAA9), Color(0xFFC6D7FA), Color(0xFFF0C9ED), Color(0xFFD4E5AB)
)
private fun cleanLines(input: String) = input.lineSequence().map(String::trim).filter(String::isNotEmpty).toList()

@Composable
private fun RouletteScreen(back: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { preferences(context) }
    var input by rememberSaveable { mutableStateOf(INITIAL_OPTIONS) }
    var presets by remember { mutableStateOf(prefs.getStringSet(PRESETS_KEY, emptySet()).orEmpty().toList().sorted()) }
    var dropdown by remember { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    var isError by rememberSaveable { mutableStateOf(false) }
    var settled by rememberSaveable { mutableFloatStateOf(0f) }
    var pending by rememberSaveable { mutableIntStateOf(-1) }
    var winner by rememberSaveable { mutableIntStateOf(-1) }
    var haptics by rememberSaveable { mutableStateOf(false) }
    val rng = remember { SecureRandom() }
    val feedback = LocalHapticFeedback.current
    val options = remember(input) { cleanLines(input) }
    val rotation = remember { Animatable(settled) }
    val valid = options.size in 2..16 && options.all { it.length <= 60 } && options.distinct().size == options.size
    val spinning = pending >= 0
    fun updateInput(value: String) {
        input = value.take(1000)
        winner = -1
        message = ""
    }
    fun savePresets(newPresets: List<String>) {
        presets = newPresets
        prefs.edit().putStringSet(PRESETS_KEY, newPresets.toSet()).apply()
    }
    LaunchedEffect(pending) {
        val index = pending
        if (index !in options.indices) return@LaunchedEffect
        rotation.snapTo(settled)
        val destination = RandomRules.landingRotation(settled, index, options.size)
        rotation.animateTo(destination, tween(1650, easing = FastOutSlowInEasing))
        settled = destination % 360f
        rotation.snapTo(settled)
        winner = index
        pending = -1
        if (haptics) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    ToolScreen("Ruleta", back) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            RouletteWheel(options.size.takeIf { valid } ?: 0, rotation.value, winner >= 0, Modifier.size(232.dp))
        }
        if (spinning) Notice("Girando…") else if (winner in options.indices) Notice("Ganadora: " + options[winner])
        if (valid) Text(options.mapIndexed { i, name -> (i + 1).toString() + ". " + name }.joinToString("  ·  "), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            input, ::updateInput, enabled = !spinning, label = { Text("Opciones, una por línea") },
            supportingText = { Text("De 2 a 16 opciones distintas, hasta 60 caracteres por opción.") },
            minLines = 3, maxLines = 5, modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {
            if (valid) {
                winner = -1
                message = ""
                pending = rng.nextInt(options.size)
            } else {
                isError = true
                message = "Revisa la cantidad, longitud y opciones repetidas."
            }
        }, enabled = !spinning, modifier = Modifier.fillMaxWidth()) { Text("Girar la ruleta") }
        OutlinedButton(onClick = {
            val list = options.joinToString("\n")
            when {
                !valid -> { isError = true; message = "Añade una lista válida antes de guardarla." }
                list in presets -> { isError = false; message = "Esta lista ya está guardada." }
                presets.size >= 8 -> { isError = true; message = "Puedes guardar hasta 8 listas. Borra una antes de añadir otra." }
                else -> { savePresets((presets + list).sorted()); isError = false; message = "Lista guardada en este dispositivo." }
            }
        }, enabled = !spinning, modifier = Modifier.fillMaxWidth()) { Text("Guardar lista") }
        if (presets.isNotEmpty()) {
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { dropdown = true }, enabled = !spinning, modifier = Modifier.fillMaxWidth()) { Text("Cargar lista guardada") }
                DropdownMenu(expanded = dropdown, onDismissRequest = { dropdown = false }) {
                    presets.forEach { list ->
                        DropdownMenuItem(text = { Text(cleanLines(list).take(3).joinToString(", ").take(75)) }, onClick = {
                            updateInput(list)
                            dropdown = false
                        })
                    }
                }
            }
            val list = options.joinToString("\n")
            if (list in presets) TextButton(onClick = { savePresets(presets - list); isError = false; message = "Lista eliminada." }, enabled = !spinning) { Text("Eliminar esta lista guardada") }
        }
        if (message.isNotEmpty()) Notice(message, isError)
        HapticSwitch(haptics) { haptics = it }
    }
}

@Composable
private fun RouletteWheel(optionCount: Int, rotation: Float, revealed: Boolean, modifier: Modifier) {
    val background = MaterialTheme.colorScheme.primaryContainer
    val pointerColor = MaterialTheme.colorScheme.onSurface
    val paint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            color = android.graphics.Color.rgb(44, 26, 48)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
    }
    Canvas(modifier.semantics { contentDescription = if (revealed) "Ruleta detenida" else "Ruleta" }) {
        val radius = size.minDimension * .45f
        val origin = Offset(center.x - radius, center.y - radius)
        if (optionCount < 2) {
            drawCircle(background, radius = radius)
        } else {
            val sweep = 360f / optionCount
            repeat(optionCount) { index ->
                val starting = -90f + rotation + index * sweep
                drawArc(wheelPalette[index % wheelPalette.size], starting, sweep, true, origin, Size(radius * 2f, radius * 2f))
                val middle = (starting + sweep * .5f) * PI / 180.0
                val x = center.x + cos(middle).toFloat() * radius * .72f
                val y = center.y + sin(middle).toFloat() * radius * .72f
                paint.textSize = radius * if (optionCount > 10) .18f else .24f
                drawIntoCanvas { it.nativeCanvas.drawText((index + 1).toString(), x, y - (paint.ascent() + paint.descent()) / 2f, paint) }
            }
        }
        drawCircle(pointerColor, radius = radius * .10f)
        val pointer = Path().apply {
            moveTo(center.x - radius * .12f, center.y - radius * 1.07f)
            lineTo(center.x + radius * .12f, center.y - radius * 1.07f)
            lineTo(center.x, center.y - radius * .81f)
            close()
        }
        drawPath(pointer, pointerColor)
    }
}

@Composable
private fun TeamsScreen(back: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val rng = remember { SecureRandom() }
    var input by rememberSaveable { mutableStateOf("Ana\nLuis\nMarta\nCarlos\nSofía\nPedro") }
    var teamCount by rememberSaveable { mutableIntStateOf(2) }
    var results by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var error by rememberSaveable { mutableStateOf("") }
    ToolScreen("Equipos al azar", back) {
        OutlinedTextField(input, { input = it.take(5000); results = arrayListOf(); error = "" },
            label = { Text("Participantes, uno por línea") }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())
        Counter("Número de equipos", teamCount, 2, 10, true) { teamCount = it; results = arrayListOf(); error = "" }
        Button(onClick = {
            val names = cleanLines(input)
            error = when {
                names.size < teamCount -> "Introduce al menos " + teamCount + " participantes."
                names.size > 100 -> "Introduce hasta 100 participantes."
                names.any { it.length > 60 } -> "Cada nombre puede tener hasta 60 caracteres."
                names.distinct().size != names.size -> "Distingue los nombres repetidos (por ejemplo, Ana P. y Ana R.)."
                else -> ""
            }
            results = if (error.isEmpty()) ArrayList(RandomRules.balancedTeams(names, teamCount, rng).map { it.joinToString("\n") }) else arrayListOf()
        }, modifier = Modifier.fillMaxWidth()) { Text("Crear equipos") }
        if (error.isNotEmpty()) Notice(error, isError = true)
        if (results.isNotEmpty()) {
            Notice("Equipos preparados: " + results.size)
            results.forEachIndexed { index, team ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Equipo " + (index + 1), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(team, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            val shareText = results.mapIndexed { index, team -> "Equipo " + (index + 1) + "\n" + team }.joinToString("\n\n")
            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(shareText)) }, modifier = Modifier.fillMaxWidth()) { Text("Copiar equipos") }
            Button(onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }
                context.startActivity(Intent.createChooser(intent, "Compartir equipos"))
            }, modifier = Modifier.fillMaxWidth()) { Text("Compartir equipos") }
        }
    }
}

@Composable
private fun SimpleScreen(tool: Tool, back: () -> Unit) {
    val rng = remember { SecureRandom() }
    val clipboard = LocalClipboardManager.current
    var result by rememberSaveable { mutableStateOf("") }
    var colorValue by rememberSaveable { mutableIntStateOf(-1) }
    ToolScreen(tool.name, back) {
        Text(tool.symbol, style = MaterialTheme.typography.displayMedium)
        if (tool.id == "color" && colorValue >= 0) {
            Box(Modifier.fillMaxWidth().height(100.dp).background(Color(colorValue or 0xFF000000.toInt()), RoundedCornerShape(12.dp)))
        }
        if (result.isNotEmpty()) Notice(result)
        Button(onClick = {
            result = when (tool.id) {
                "coin" -> if (rng.nextBoolean()) "Cara" else "Cruz"
                "yesno" -> if (rng.nextBoolean()) "Sí" else "No"
                "rps" -> listOf("Piedra", "Papel", "Tijera")[rng.nextInt(3)]
                "color" -> { colorValue = rng.nextInt(0x1000000); "#%06X".format(colorValue) }
                "bottle" -> "Dirección: " + rng.nextInt(360) + "°"
                else -> ""
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text(when (tool.id) { "coin" -> "Lanzar moneda"; "bottle" -> "Girar botella"; else -> "Generar" })
        }
        if (tool.id == "color" && result.isNotEmpty()) {
            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(result)) }, modifier = Modifier.fillMaxWidth()) { Text("Copiar código de color") }
        }
    }
}
