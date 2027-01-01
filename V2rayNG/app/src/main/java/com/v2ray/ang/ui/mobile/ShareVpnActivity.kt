package com.v2ray.ang.ui.mobile

import android.os.Bundle
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.SettingsManager
import com.v2ray.ang.ui.mobile.base.BaseComponentActivity
import com.v2ray.ang.ui.mobile.compose.AppTopBar
import com.v2ray.ang.ui.mobile.compose.NavigationBarsSpacer
import com.v2ray.ang.util.QRCodeDecoder
import java.net.Inet4Address
import java.net.NetworkInterface

class ShareVpnActivity : BaseComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    @Composable
    override fun ScreenContent() {
        ShareVpnScreen(onBackClick = { finish() })
    }
}

@Composable
fun ShareVpnScreen(onBackClick: () -> Unit) {
    var sharing by remember {
        mutableStateOf(MmkvManager.decodeSettingsBool(AppConfig.PREF_PROXY_SHARING, false))
    }
    val ips = remember { localIpv4Addresses() }
    val socksPort = remember { SettingsManager.getSocksPort() }
    val username = remember { SettingsManager.getSocksUsername() }
    val password = remember { SettingsManager.getSocksPassword() }
    val firstIp = ips.firstOrNull()
    val shareUri = remember(firstIp, socksPort, username, password) {
        if (firstIp == null) {
            null
        } else if (username != null && password != null) {
            "socks://$username:$password@$firstIp:$socksPort"
        } else {
            "socks://$firstIp:$socksPort"
        }
    }
    val qrBitmap = remember(shareUri) { shareUri?.let { QRCodeDecoder.createQRCode(it) } }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.title_share_vpn),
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.title_share_vpn),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.share_vpn_switch_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = sharing,
                    onCheckedChange = { checked ->
                        sharing = checked
                        MmkvManager.encodeSettings(AppConfig.PREF_PROXY_SHARING, checked)
                    }
                )
            }
            Text(
                text = stringResource(R.string.share_vpn_reconnect_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (!sharing) {
                Text(
                    text = stringResource(R.string.share_vpn_disabled_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            } else if (ips.isEmpty()) {
                Text(
                    text = stringResource(R.string.share_vpn_no_ip),
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                ShareSectionTitle(stringResource(R.string.share_vpn_ip_title))
                ips.forEach { ip ->
                    SelectionContainer {
                        Text(ip, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                ShareSectionTitle(stringResource(R.string.share_vpn_port_title))
                SelectionContainer {
                    Text("$socksPort · ${stringResource(R.string.share_vpn_type)}", style = MaterialTheme.typography.bodyLarge)
                }
                if (username != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ShareSectionTitle(stringResource(R.string.share_vpn_username))
                    SelectionContainer {
                        Text(username, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                if (password != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ShareSectionTitle(stringResource(R.string.share_vpn_password))
                    SelectionContainer {
                        Text(password, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                if (qrBitmap != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(220.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.share_vpn_qr_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                ShareSectionTitle(stringResource(R.string.share_vpn_how_title))
                Text(
                    text = stringResource(R.string.share_vpn_how_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            NavigationBarsSpacer()
        }
    }
}

@Composable
private fun ShareSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

private fun localIpv4Addresses(): List<String> {
    val result = mutableListOf<String>()
    try {
        val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
        val preferred = interfaces.filter { iface ->
            if (!iface.isUp || iface.isLoopback) {
                false
            } else {
                val name = iface.name.lowercase()
                name.startsWith("wlan") || name.startsWith("ap") || name.contains("rndis") || name.startsWith("eth")
            }
        }
        for (iface in preferred) {
            for (addr in iface.inetAddresses) {
                if (addr is Inet4Address && !addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                    addr.hostAddress?.let { if (it !in result) result.add(it) }
                }
            }
        }
    } catch (e: Exception) {
        // No interface list available; the screen shows the no-IP hint.
    }
    return result
}
