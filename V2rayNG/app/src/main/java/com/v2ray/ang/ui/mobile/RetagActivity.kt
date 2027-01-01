package com.v2ray.ang.ui.mobile

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.ui.mobile.base.BaseComponentActivity
import com.v2ray.ang.ui.mobile.compose.AppTopBar
import com.v2ray.ang.ui.mobile.compose.NavigationBarsSpacer
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder

class RetagActivity : BaseComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    @Composable
    override fun ScreenContent() {
        RetagScreen(onBackClick = { finish() })
    }
}

@Composable
fun RetagScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    var tag by remember { mutableStateOf("[v2rayNplus]") }
    var configs by remember { mutableStateOf("") }
    var includeBanner by remember {
        mutableStateOf(MmkvManager.decodeSettingsBool("retag_include_banner", true))
    }
    var handleVmess by remember {
        mutableStateOf(MmkvManager.decodeSettingsBool("retag_handle_vmess", true))
    }
    var autoCopy by remember {
        mutableStateOf(MmkvManager.decodeSettingsBool("retag_auto_copy", true))
    }

    fun copyConfigs(text: String) {
        if (text.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("retag_configs", text))
        Toast.makeText(context, context.getString(R.string.retag_copied), Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.title_retag),
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = tag,
                onValueChange = { tag = it },
                label = { Text(stringResource(R.string.retag_tag_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            RetagSwitchRow(
                title = stringResource(R.string.retag_include_banner),
                checked = includeBanner,
                onCheckedChange = {
                    includeBanner = it
                    MmkvManager.encodeSettings("retag_include_banner", it)
                }
            )
            RetagSwitchRow(
                title = stringResource(R.string.retag_handle_vmess),
                checked = handleVmess,
                onCheckedChange = {
                    handleVmess = it
                    MmkvManager.encodeSettings("retag_handle_vmess", it)
                }
            )
            RetagSwitchRow(
                title = stringResource(R.string.retag_auto_copy),
                checked = autoCopy,
                onCheckedChange = {
                    autoCopy = it
                    MmkvManager.encodeSettings("retag_auto_copy", it)
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = configs,
                onValueChange = { configs = it },
                label = { Text(stringResource(R.string.retag_configs_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (configs.isBlank()) {
                            Toast.makeText(context, context.getString(R.string.retag_empty_toast), Toast.LENGTH_SHORT).show()
                        } else {
                            val output = processConfigs(
                                configs,
                                tag.trim().ifEmpty { "[v2rayNplus]" },
                                includeBanner,
                                handleVmess
                            )
                            configs = output
                            if (autoCopy) {
                                copyConfigs(output)
                            } else {
                                val count = output.lines().count { it.isNotBlank() }
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.retag_done_count, count),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.retag_apply))
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = {
                        val clipboard =
                            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = clipboard.primaryClip
                        if (clip != null && clip.itemCount > 0) {
                            val pasted = clip.getItemAt(0).coerceToText(context).toString()
                            configs = pasted
                            if (pasted.isNotBlank()) {
                                val output = processConfigs(
                                    pasted,
                                    tag.trim().ifEmpty { "[v2rayNplus]" },
                                    includeBanner,
                                    handleVmess
                                )
                                configs = output
                                copyConfigs(output)
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.retag_paste))
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(onClick = { copyConfigs(configs) }) {
                    Text(stringResource(R.string.retag_copy))
                }
            }
            NavigationBarsSpacer()
        }
    }
}

@Composable
private fun RetagSwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private data class RetagParsedNode(
    val rawLine: String,
    val isVmess: Boolean,
    val vmessJson: JSONObject?,
    val baseUri: String?,
    val label: String,
    val isBanner: Boolean,
    val countryCode: String,
    val flagEmoji: String
)

private val retagCountryNames = mapOf(
    "DE" to "Germany", "US" to "United States", "NL" to "Netherlands",
    "GB" to "United Kingdom", "FR" to "France", "FI" to "Finland",
    "SE" to "Sweden", "TR" to "Turkey", "AE" to "UAE", "SG" to "Singapore",
    "JP" to "Japan", "CA" to "Canada", "IR" to "Iran", "CH" to "Switzerland",
    "AT" to "Austria", "IT" to "Italy", "ES" to "Spain", "PL" to "Poland",
    "NO" to "Norway", "RU" to "Russia", "IN" to "India", "KR" to "South Korea",
    "HK" to "Hong Kong", "TW" to "Taiwan", "AU" to "Australia", "BR" to "Brazil"
)

private val retagBannerKeywords = listOf(
    "daily update", "آپدیت کنید", "لیست را آپدیت", "dec30", "dey", "free"
)

private fun processConfigs(
    raw: String,
    tag: String,
    includeBanner: Boolean,
    handleVmess: Boolean
): String {
    val bannerText = "$tag | Daily Update | هر روز لیست را آپدیت کنید | Free"
    val seen = HashSet<String>()
    val banners = ArrayList<RetagParsedNode>()
    val withCountry = ArrayList<RetagParsedNode>()
    val withoutCountry = ArrayList<RetagParsedNode>()
    val rawKept = ArrayList<String>()
    var firstNode: RetagParsedNode? = null

    for (line in raw.lines()) {
        val s = line.trim()
        if (s.isEmpty() || !seen.add(s)) continue

        try {
            if (handleVmess && s.startsWith("vmess://", ignoreCase = true)) {
                val json = decodeVmess(s.substring(8))
                val ps = json.optString("ps", "").trim()
                val flag = extractFlag(ps)
                val code = flagToCode(flag)
                val node = RetagParsedNode(
                    rawLine = s,
                    isVmess = true,
                    vmessJson = json,
                    baseUri = null,
                    label = ps,
                    isBanner = isBanner(ps),
                    countryCode = code,
                    flagEmoji = flag
                )
                if (firstNode == null) firstNode = node
                when {
                    node.isBanner -> banners.add(node)
                    code.isNotEmpty() -> withCountry.add(node)
                    else -> withoutCountry.add(node)
                }
            } else {
                val hashIdx = s.indexOf('#')
                val base = if (hashIdx >= 0) s.substring(0, hashIdx) else s
                val fragRaw = if (hashIdx >= 0) s.substring(hashIdx + 1) else ""
                val frag = safeUrlDecode(fragRaw).trim()
                val flag = extractFlag(frag)
                val code = flagToCode(flag)
                val node = RetagParsedNode(
                    rawLine = s,
                    isVmess = false,
                    vmessJson = null,
                    baseUri = base,
                    label = frag,
                    isBanner = isBanner(frag),
                    countryCode = code,
                    flagEmoji = flag
                )
                if (firstNode == null) firstNode = node
                when {
                    node.isBanner -> banners.add(node)
                    code.isNotEmpty() -> withCountry.add(node)
                    else -> withoutCountry.add(node)
                }
            }
        } catch (e: Exception) {
            rawKept.add(s)
        }
    }

    withCountry.sortBy { it.countryCode }

    val out = ArrayList<String>()
    val bannerSrc = banners.firstOrNull() ?: firstNode
    if (includeBanner && bannerSrc != null) {
        out.add(applyLabel(bannerSrc, bannerText, handleVmess))
    }

    val counts = HashMap<String, Int>()
    for (node in withCountry) {
        val nextIdx = (counts[node.countryCode] ?: 0) + 1
        counts[node.countryCode] = nextIdx
        val country = retagCountryNames[node.countryCode] ?: node.countryCode
        val label = "$tag ${node.flagEmoji} $country #$nextIdx"
        out.add(applyLabel(node, label, handleVmess))
    }

    withoutCountry.forEachIndexed { idx, node ->
        val label = "$tag Global #${idx + 1}"
        out.add(applyLabel(node, label, handleVmess))
    }

    out.addAll(rawKept)
    return out.joinToString("\n")
}

private fun applyLabel(node: RetagParsedNode, label: String, handleVmess: Boolean): String {
    if (handleVmess && node.isVmess && node.vmessJson != null) {
        val copyJson = JSONObject(node.vmessJson.toString())
        copyJson.put("ps", label)
        return encodeVmess(copyJson)
    }
    val base = node.baseUri ?: node.rawLine.substringBefore('#')
    val encoded = URLEncoder.encode(label, "UTF-8")
        .replace("+", "%20")
        .replace("%5B", "[")
        .replace("%5D", "]")
    return "$base#$encoded"
}

private fun decodeVmess(raw: String): JSONObject {
    val norm = raw.trim().replace('-', '+').replace('_', '/')
    val padLen = (4 - norm.length % 4) % 4
    val padded = norm + "=".repeat(padLen)
    val decoded = String(Base64.decode(padded, Base64.DEFAULT), Charsets.UTF_8)
    return JSONObject(decoded)
}

private fun encodeVmess(json: JSONObject): String {
    val b64 = Base64.encodeToString(
        json.toString().toByteArray(Charsets.UTF_8),
        Base64.NO_WRAP
    )
    return "vmess://$b64"
}

private fun safeUrlDecode(input: String): String =
    try {
        URLDecoder.decode(input, "UTF-8")
    } catch (e: Exception) {
        input
    }

private fun isBanner(text: String): Boolean {
    val t = safeUrlDecode(text).lowercase()
    return retagBannerKeywords.any { t.contains(it) }
}

private fun extractFlag(text: String): String {
    val decoded = safeUrlDecode(text)
    val regex = Regex("[\\U0001F1E6-\\U0001F1FF]{2}")
    return regex.findAll(decoded).lastOrNull()?.value ?: ""
}

private fun flagToCode(flag: String): String {
    if (flag.length < 4) return ""
    val cp1 = flag.codePointAt(0)
    val cp2 = flag.codePointAt(2)
    if (cp1 !in 0x1F1E6..0x1F1FF || cp2 !in 0x1F1E6..0x1F1FF) return ""
    val c1 = (cp1 - 0x1F1E6 + 'A'.code).toChar()
    val c2 = (cp2 - 0x1F1E6 + 'A'.code).toChar()
    return "$c1$c2"
}
