# vpnXclient

Android VPN client by v2rayNplus, based on v2rayNG.

- Telegram: https://t.me/v2rayNplus
- Website: https://v2raynplus.github.io/
- Source: https://github.com/v2rayNplus/vpnXclient

Base project: https://github.com/2dust/v2rayNG (GPL-3.0, see LICENSE).

A free subscription is built into the app and is added automatically on first launch. Local DNS and FakeDNS are enabled by default. A load-balance (policy group) profile named v2rayNplus Load Balance is created automatically in the Default tab and selected by default. Insecure VLESS/Trojan nodes without valid TLS that Xray rejects are skipped. Free subscription servers cannot be shared, edited or have their addresses shown in the server list.

## FAQ

- **Airplane mode to change IP range:** turn the VPN off, turn Airplane mode on for 10-20 seconds, turn it off, wait for mobile data, then connect again.
- **APN with varzesh3.com during disruptions:** Android Settings, Connections (or Mobile network), Access Point Names, New APN: Name `varzesh3`, APN `varzesh3.com`, leave username/password/server empty, save and select it.
- Full FAQ is inside the app: About, FAQ.


## Share my VPN (LAN)

Open Share my VPN from the main drawer, turn it on, and reconnect the VPN once. The app shows this phone IP address, the SOCKS5 proxy port and a QR code; on the other device (same Wi-Fi/hotspot) scan the QR with v2rayNG or add the SOCKS5 proxy manually. The current IP and port are shown when you open the page and refresh on return. Config Retag is also available from the main drawer.

Support: https://t.me/v2rayNplus

## Premium

Premium servers are coming soon.

## Config Retag

Settings, Config Retag: paste configs (one per line), set a new tag, and apply. It de-duplicates lines, sorts nodes by country flag, relabels them like `[v2rayNplus] sample`, adds a banner line, and handles VMess configs. Ported from https://github.com/v2rayNplus/v2ray-config-retag. Pasting in the Retag screen applies the retag immediately and copies the result.
