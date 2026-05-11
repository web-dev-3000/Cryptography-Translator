package com.user0.cryptographytranslator

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.io.ByteArrayInputStream
import android.content.ContentValues
import android.content.Context
import android.provider.MediaStore
import android.os.Environment
import java.io.OutputStream

class MainActivity : ComponentActivity() {

    // State to track if the UI should be visible or shielded
    private var isAppVisible by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //OWASP MASVS practice: Blind any screen recorders, RATs, or screenshots; also cats are cool and stuff don't you think?
        //Basically this must execute before the UI is drawn.
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )

        // Observe lifecycle changes to toggle the Privacy Shield
        val observer = LifecycleEventObserver { _, event ->
            isAppVisible = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE -> false
                else -> isAppVisible
            }
        }
        lifecycle.addObserver(observer)

        enableEdgeToEdge()
        val cryptoManager = CryptoManager()
        setContent {
            if (isAppVisible) {
                CryptoScreen(cryptoManager)
            } else {
                PrivacySplash()
            }
        }
    }
}

@Composable
fun PrivacySplash() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "🛡️ Privacy Shield Active",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.Gray
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptoScreen(cryptoManager: CryptoManager) {
    var isDarkMode by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current

    val customColorScheme = if (isDarkMode) {
        darkColorScheme(
            primary = Color(0xFF4DA3FF), background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E), onSurface = Color(0xFFE0E0E0),
            outline = Color(0xFF444444), surfaceVariant = Color(0xFF252525)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF007BFF), background = Color(0xFFF4F7F6),
            surface = Color(0xFFFFFFFF), onSurface = Color(0xFF333333),
            outline = Color(0xFFDDDDDD), surfaceVariant = Color(0xFFF8F9FA)
        )
    }

    val codeBg = if (isDarkMode) Color(0xFF2D2D2D) else Color(0xFF282C34)
    val codeText = Color(0xFF61DAFB)

    MaterialTheme(colorScheme = customColorScheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                    .verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cryptography Translator", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Button(onClick = { isDarkMode = !isDarkMode }, shape = RoundedCornerShape(4.dp)) {
                        Text(if (isDarkMode) "☀️ Light" else "🌙 Dark", fontSize = 12.sp)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(top = 8.dp, bottom = 24.dp), thickness = 2.dp, color = MaterialTheme.colorScheme.primary)

                Card(
                    modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                        var isEncryptMode by remember { mutableStateOf(true) }
                        Surface(
                            modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), shape = RoundedCornerShape(4.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Mode: ", fontWeight = FontWeight.SemiBold)
                                RadioButton(selected = isEncryptMode, onClick = { isEncryptMode = true })
                                Text("Encrypt", modifier = Modifier.padding(end = 8.dp))
                                RadioButton(selected = !isEncryptMode, onClick = { isEncryptMode = false })
                                Text("Decrypt")
                            }
                        }

                        var selectedCipher by remember { mutableStateOf("AES-GCM") }
                        var expanded by remember { mutableStateOf(false) }
                        val ciphers = listOf("AES-GCM", "Base64", "Hex", "Caesar", "ROT13", "Vigenère", "Playfair", "XOR", "Rail Fence", "LSB Stegano")

                        Column {
                            Text("Choose Cipher:", fontWeight = FontWeight.SemiBold)
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                OutlinedTextField(
                                    value = selectedCipher, onValueChange = {}, readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    ciphers.forEach { cipher ->
                                        DropdownMenuItem(text = { Text(cipher) }, onClick = { selectedCipher = cipher; expanded = false })
                                    }
                                }
                            }
                        }

                        // --- Caesar & Rail Fence Number Inputs ---
                        var shiftOrRows by remember { mutableStateOf("3") }
                        if (selectedCipher == "Caesar" || selectedCipher == "Rail Fence") {
                            Column {
                                Text(if (selectedCipher == "Caesar") "Shift (1-25):" else "Rows (2-10):", fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = shiftOrRows,
                                    onValueChange = { if (it.all { c -> c.isDigit() }) shiftOrRows = it },
                                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(4.dp)
                                )
                            }
                        }

                        // --- LSB Steganography Image Picker ---
                        var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
                        val context = androidx.compose.ui.platform.LocalContext.current
                        val imagePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                            androidx.activity.result.contract.ActivityResultContracts.GetContent()
                        ) { uri ->
                            uri?.let {
                                val source = android.graphics.ImageDecoder.createSource(context.contentResolver, it)
                                selectedBitmap = android.graphics.ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                                    decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                                }
                            }
                        }

                        if (selectedCipher == "LSB Stegano") {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text("Select a Cover Image:", fontWeight = FontWeight.SemiBold)
                                Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                                    Text("Browse Gallery 🖼️")
                                }
                                if (selectedBitmap != null) {
                                    Text("Image Loaded! Ready for processing.", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }
                            }
                        }

                        var textKey by remember { mutableStateOf("SECRET") }
                        if (selectedCipher in listOf("Vigenère", "Playfair", "XOR")) {
                            Column {
                                Text("Secret Key:", fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = textKey, onValueChange = { textKey = it },
                                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(4.dp)
                                )
                            }
                        }

                        var inputText by remember { mutableStateOf("") }
                        Column {
                            Text("Enter your text:", fontWeight = FontWeight.SemiBold)
                            OutlinedTextField(
                                value = inputText, onValueChange = { inputText = it },
                                modifier = Modifier.fillMaxWidth().height(100.dp),
                                placeholder = { Text("Enter your text here...") }, shape = RoundedCornerShape(4.dp)
                            )
                        }

                        var outputText by remember { mutableStateOf("") }
                        Column {
                            Text("Output:", fontWeight = FontWeight.SemiBold)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
                            Surface(modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp), color = codeBg, shape = RoundedCornerShape(4.dp)) {
                                SelectionContainer {
                                    Text(text = outputText, color = codeText, modifier = Modifier.padding(15.dp), fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                outputText = try {
                                    when (selectedCipher) {
                                        "AES-GCM" -> {
                                            if (isEncryptMode) {
                                                val encrypted = cryptoManager.encrypt(inputText.toByteArray())
                                                android.util.Base64.encodeToString(encrypted, android.util.Base64.DEFAULT)
                                            } else {
                                                val decoded = android.util.Base64.decode(inputText, android.util.Base64.DEFAULT)
                                                val inputStream = ByteArrayInputStream(decoded)
                                                String(cryptoManager.decrypt(inputStream))
                                            }
                                        }
                                        "Base64" -> if (isEncryptMode) android.util.Base64.encodeToString(inputText.toByteArray(), android.util.Base64.DEFAULT)
                                        else String(android.util.Base64.decode(inputText, android.util.Base64.DEFAULT))
                                        "Hex" -> if (isEncryptMode) inputText.toHex() else inputText.fromHex()
                                        "Caesar" -> inputText.caesar(shiftOrRows.toIntOrNull() ?: 0, isEncryptMode) // Fixed variable name!
                                        "ROT13" -> inputText.rot13()
                                        "Vigenère" -> inputText.vigenere(textKey, isEncryptMode)
                                        "Playfair" -> inputText.playfair(textKey, isEncryptMode)
                                        "XOR" -> inputText.xorCipher(textKey, isEncryptMode)
                                        "Rail Fence" -> inputText.railFence(shiftOrRows.toIntOrNull() ?: 3, isEncryptMode)
                                        "LSB Stegano" -> {
                                            if (selectedBitmap == null) "Error: No cover image selected! 🛑"
                                            else if (isEncryptMode) {
                                                // 1. Encoding the image
                                                val hiddenImage = selectedBitmap!!.encodeLSB(inputText)
                                                selectedBitmap = hiddenImage

                                                // 2. Saves it to the phone's gallery natively
                                                val saveStatus = saveBitmapToGallery(context, hiddenImage)

                                                // 3. Shows the success message in the UI
                                                "Message hidden! $saveStatus"
                                            } else {
                                                selectedBitmap!!.decodeLSB()
                                            }
                                        }
                                        else -> ""
                                    }
                                } catch (e: Exception) { "Error: ${e.message} 🛑" }
                            },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(if (isEncryptMode) "Process 🔒" else "Process 🔓", fontWeight = FontWeight.Bold)
                        }

                        // Bottom Action Buttons
                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                                listOf("Copy", "Clear").forEach { action ->
                                    Button(
                                        onClick = {
                                            if (action == "Copy") clipboardManager.setText(AnnotatedString(outputText))
                                            else { inputText = ""; outputText = "" }
                                        },
                                        shape = RoundedCornerShape(4.dp), modifier = Modifier.weight(1f)
                                    ) { Text(action, fontSize = 12.sp) }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                                listOf("Reverse", "Swap").forEach { action ->
                                    Button(
                                        onClick = {
                                            if (action == "Reverse") outputText = outputText.reversed()
                                            else { inputText = outputText; outputText = "" }
                                        },
                                        shape = RoundedCornerShape(4.dp), modifier = Modifier.weight(1f)
                                    ) { Text(action, fontSize = 12.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Cryptography & Encoding Extension Functions ---

fun String.toHex(): String = this.toByteArray().joinToString("") { "%02x".format(it) }
fun String.fromHex(): String = this.chunked(2).map { it.toInt(16).toByte() }.toByteArray().let { String(it) }

fun String.caesar(shift: Int, encrypt: Boolean): String {
    val s = if (encrypt) shift % 26 else (26 - (shift % 26)) % 26
    return this.map { char ->
        if (char.isLetter()) {
            val base = if (char.isUpperCase()) 'A' else 'a'
            ((char.code - base.code + s) % 26 + base.code).toChar()
        } else char
    }.joinToString("")
}

fun String.rot13(): String = this.caesar(13, true)

fun String.vigenere(key: String, encrypt: Boolean): String {
    if (key.isEmpty()) return this
    val cleanKey = key.filter { it.isLetter() }.uppercase()
    var keyIndex = 0
    return this.map { char ->
        if (char.isLetter()) {
            val base = if (char.isUpperCase()) 'A' else 'a'
            val k = cleanKey[keyIndex % cleanKey.length].code - 'A'.code
            val shift = if (encrypt) k else (26 - k) % 26
            keyIndex++
            ((char.code - base.code + shift) % 26 + base.code).toChar()
        } else char
    }.joinToString("")
}

fun String.xorCipher(key: String, encrypt: Boolean): String {
    if (key.isEmpty()) return this
    val k = key.toByteArray()
    return if (encrypt) {
        val input = this.toByteArray()
        val out = ByteArray(input.size)
        for (i in input.indices) out[i] = (input[i].toInt() xor k[i % k.size].toInt()).toByte()
        out.joinToString("") { "%02x".format(it) }
    } else {
        val input = this.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val out = ByteArray(input.size)
        for (i in input.indices) out[i] = (input[i].toInt() xor k[i % k.size].toInt()).toByte()
        String(out)
    }
}

fun String.playfair(key: String, encrypt: Boolean): String {
    val alphabet = "ABCDEFGHIKLMNOPQRSTUVWXYZ"
    val cleanKey = (key.uppercase().replace("J", "I").filter { it.isLetter() } + alphabet).toSet().toList()

    val matrix = Array(5) { CharArray(5) }
    var idx = 0
    for (r in 0..4) for (c in 0..4) matrix[r][c] = cleanKey[idx++]

    fun pos(c: Char): Pair<Int, Int> {
        for (r in 0..4) for (col in 0..4) if (matrix[r][col] == c) return Pair(r, col)
        return Pair(0, 0)
    }

    val text = this.uppercase().replace("J", "I").filter { it.isLetter() }
    val prepared = java.lang.StringBuilder()
    var i = 0
    while (i < text.length) {
        val a = text[i]
        val b = if (i + 1 < text.length) text[i + 1] else 'X'
        if (a == b) { prepared.append(a).append('X'); i++ }
        else { prepared.append(a).append(b); i += 2 }
    }
    if (prepared.length % 2 != 0) prepared.append('X')

    val result = java.lang.StringBuilder()
    for (k in prepared.indices step 2) {
        val (r1, c1) = pos(prepared[k])
        val (r2, c2) = pos(prepared[k + 1])
        if (r1 == r2) {
            val s = if (encrypt) 1 else 4
            result.append(matrix[r1][(c1 + s) % 5]).append(matrix[r2][(c2 + s) % 5])
        } else if (c1 == c2) {
            val s = if (encrypt) 1 else 4
            result.append(matrix[(r1 + s) % 5][c1]).append(matrix[(r2 + s) % 5][c2])
        } else {
            result.append(matrix[r1][c2]).append(matrix[r2][c1])
        }
    }
    return result.toString()
}

// --- Rail Fence Cipher ---
fun String.railFence(rails: Int, encrypt: Boolean): String {
    if (rails <= 1 || this.isEmpty()) return this
    val safeRails = rails.coerceIn(2, 10)

    return if (encrypt) {
        val fence = Array(safeRails) { StringBuilder() }
        var rail = 0
        var direction = 1
        for (char in this) {
            fence[rail].append(char)
            rail += direction
            if (rail == 0 || rail == safeRails - 1) direction *= -1
        }
        fence.joinToString("")
    } else {
        val fence = Array(safeRails) { CharArray(this.length) }
        var rail = 0
        var direction = 1
        for (i in this.indices) {
            fence[rail][i] = '*'
            rail += direction
            if (rail == 0 || rail == safeRails - 1) direction *= -1
        }
        var index = 0
        for (r in 0 until safeRails) {
            for (c in this.indices) {
                if (fence[r][c] == '*' && index < this.length) {
                    fence[r][c] = this[index++]
                }
            }
        }
        val result = java.lang.StringBuilder()
        rail = 0
        direction = 1
        for (i in this.indices) {
            result.append(fence[rail][i])
            rail += direction
            if (rail == 0 || rail == safeRails - 1) direction *= -1
        }
        result.toString()
    }
}

// --- LSB Steganography ---
fun Bitmap.encodeLSB(message: String): Bitmap {
    val bytes = message.toByteArray(Charsets.UTF_8)
    val msgLength = bytes.size
    val dataBits = BooleanArray(32 + bytes.size * 8)

    for (i in 0..31) dataBits[i] = (msgLength shr (31 - i)) and 1 == 1

    var bitIndex = 32
    for (byte in bytes) {
        for (i in 0..7) dataBits[bitIndex++] = (byte.toInt() shr (7 - i)) and 1 == 1
    }

    if (dataBits.size > this.width * this.height * 3) throw Exception("Message too large for this image! 🛑")

    val outBitmap = this.copy(Bitmap.Config.ARGB_8888, true)
    val pixels = IntArray(outBitmap.width * outBitmap.height)
    outBitmap.getPixels(pixels, 0, outBitmap.width, 0, 0, outBitmap.width, outBitmap.height)

    var dataIndex = 0
    for (i in pixels.indices) {
        if (dataIndex >= dataBits.size) break
        val color = pixels[i]
        // Explicitly using android.graphics.Color to avoid clashes!
        var r = android.graphics.Color.red(color)
        var g = android.graphics.Color.green(color)
        var b = android.graphics.Color.blue(color)

        if (dataIndex < dataBits.size) r = (r and 0xFE) or (if (dataBits[dataIndex++]) 1 else 0)
        if (dataIndex < dataBits.size) g = (g and 0xFE) or (if (dataBits[dataIndex++]) 1 else 0)
        if (dataIndex < dataBits.size) b = (b and 0xFE) or (if (dataBits[dataIndex++]) 1 else 0)

        pixels[i] = android.graphics.Color.argb(android.graphics.Color.alpha(color), r, g, b)
    }
    outBitmap.setPixels(pixels, 0, outBitmap.width, 0, 0, outBitmap.width, outBitmap.height)
    return outBitmap
}

fun Bitmap.decodeLSB(): String {
    val pixels = IntArray(this.width * this.height)
    this.getPixels(pixels, 0, this.width, 0, 0, this.width, this.height)

    var length = 0
    var bitIndex = 0

    for (i in pixels.indices) {
        val color = pixels[i]
        for (channel in listOf(android.graphics.Color.red(color), android.graphics.Color.green(color), android.graphics.Color.blue(color))) {
            if (bitIndex < 32) {
                length = (length shl 1) or (channel and 1)
                bitIndex++
            } else break
        }
        if (bitIndex >= 32) break
    }

    if (length <= 0 || length > 5000000) return "No valid hidden message found. 🛑"

    val messageBytes = ByteArray(length)
    var currentByte = 0
    var bitCount = 0
    var byteIndex = 0

    bitIndex = 0
    for (i in pixels.indices) {
        if (byteIndex >= length) break
        val color = pixels[i]

        for (channel in listOf(android.graphics.Color.red(color), android.graphics.Color.green(color), android.graphics.Color.blue(color))) {
            if (bitIndex < 32) { bitIndex++; continue }

            currentByte = (currentByte shl 1) or (channel and 1)
            bitCount++

            if (bitCount == 8) {
                messageBytes[byteIndex++] = currentByte.toByte()
                currentByte = 0
                bitCount = 0
                if (byteIndex >= length) break
            }
        }
    }
    return String(messageBytes, Charsets.UTF_8)
}
// --- Save Bitmap to Gallery (Lossless PNG for Stegano) ---
fun saveBitmapToGallery(context: Context, bitmap: Bitmap): String {
    val filename = "Stegano_${System.currentTimeMillis()}.png"
    var fos: OutputStream? = null
    var imageUri: android.net.Uri? = null

    // Tell Android we want to save a PNG in the Pictures folder
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CryptoTranslator")
    }

    try {
        val resolver = context.contentResolver
        imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        if (imageUri != null) {
            fos = resolver.openOutputStream(imageUri)
            // 100% quality PNG is REQUIRED so Android doesn't crush our hidden bits!
            if (fos != null) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
                fos.close()
                return "Saved to Gallery! (Pictures/CryptoTranslator) 🖼️"
            }
        }
    } catch (e: Exception) {
        return "Save failed: ${e.message} 🛑"
    }
    return "Save failed: Unknown error 🛑"
}