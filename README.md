# AdCtrl

**Control your AdGuard Home DNS server from your phone.**

[![Latest release](https://img.shields.io/github/v/release/VoidedKN0X/AdCtrl?label=download)](https://github.com/VoidedKN0X/AdCtrl/releases/latest) ![Android 15+](https://img.shields.io/badge/Android-15%2B-3DDC84?logo=android&logoColor=white) [![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE) ![Telemetry-free](https://img.shields.io/badge/telemetry-none-brightgreen) [![Sponsor](https://img.shields.io/badge/sponsor-GitHub-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/VoidedKN0X)

AdCtrl is an Android app for [AdGuard Home](https://github.com/AdguardTeam/AdGuardHome): a fast, touch-first alternative to the web UI for what you do from your phone. See what's blocked, unblock a site that broke, pause protection and keep an eye on the devices on your network, from the app or its app shortcuts, with notifications when protection stays off or a server goes down.

Part of the [Ctrl series](#the-ctrl-series) by VKNXWorks.

## Screenshots

<p>
<img src=".github/assets/screenshots/1-overview.png" width="200" alt="Overview">
<img src=".github/assets/screenshots/2-queries.png" width="200" alt="Queries">
<img src=".github/assets/screenshots/3-filters.png" width="200" alt="Filters">
<img src=".github/assets/screenshots/4-clients.png" width="200" alt="Clients">
<img src=".github/assets/screenshots/5-overview-light.png" width="200" alt="Overview light">
</p>

## Features

- **Overview**: a big protection switch with pause for 30 seconds up to 8 hours (with a countdown), a **pause at a set time** (once or every day, sent by the phone in the background; AdGuard Home switches protection back on by itself), statistics for the last day to 90 days, a queries vs. blocked graph, top domains, clients and upstreams (tap a domain or a client to see its queries), and an attention list for paused protection, failing filter lists and updates
- **Queries**: the live query log with search and filters, the matched rule and list for every answer, and **Block this domain** / **Allow this domain** (also **for this client only**) on any query, for one subdomain, the whole domain or one client: the exact rule is shown before saving, your own opposite rule is offered for removal, and **Undo** puts your rules back
- **Filters**: blocklists and allowlists (with 45 well-known lists to pick from), a custom rules editor with highlighting, search, mistake hints and a look at the changes before saving, blocked services with a pause schedule, DNS rewrites, and safe browsing, parental control and safe search
- **DNS settings**: view and edit the upstream, fallback, bootstrap and private reverse DNS servers, the upstream mode (load balancing, parallel requests or fastest IP address) and the DNS cache, with **Test upstreams** showing which servers work before you apply anything; and how AdGuard Home answers: what blocked names get, the rate limit, DNSSEC, EDNS client subnet and leaving out IPv6 addresses
- **Query log and statistics**: turn them on or off, choose how long they're kept, anonymise client IPs, and clear the query log or reset the statistics (each after a confirmation)
- **DHCP**, only when AdGuard Home's own DHCP server is switched on on that server (otherwise the entry isn't shown): the address range, the leases it handed out and the static leases, with add, change and remove, and "make static" from a lease
- **Encryption status**: whether encryption is on, the HTTPS, DNS-over-TLS and DNS-over-QUIC ports, and the certificate with who it's for, who issued it, AdGuard Home's own checks and **how many days are left** before it expires
- **Clients**: every device with its queries, recent activity and its own settings (filtering, blocked services, upstreams, query log and statistics), adding found devices as clients, blocking a device entirely, and a **temporary pause for one device** (10 minutes to 8 hours; blocking comes back by itself)
- **App shortcuts** (long-press the AdCtrl icon): Pause protection, Query log, Search the query log and Blocked queries
- **Notifications** from AdCtrl's own background checks: protection turned off, paused for longer than you expect, a server that can't be reached, filter lists that stop updating and AdGuard Home updates
- **Push through ntfy** (UnifiedPush, optional): anything that posts to AdCtrl's push address, such as a cron job on your router, makes AdCtrl check your servers right away instead of waiting for the next background check
- **Several servers**, such as a primary and a secondary, with "apply to all servers" for rule changes and pausing, and **Copy settings to another server**: compare the server you're connected to with another one and make that one match (blocklists and allowlists, custom rules, DNS rewrites, blocked services, the safe browsing, parental control and safe search switches, and clients; you pick which), after a list of what would change and a confirmation (a device's temporary pause is never copied, and the other server keeps its own)
- **Export and import** of AdCtrl's own settings and your list of servers (names, addresses, usernames) to a file, for a new phone. Passwords, the app lock and trusted certificates are never in the file; an import only adds servers you don't have yet and never switches on plain HTTP
- **App lock** with its own PIN and optional fingerprint unlock; your server passwords stay encrypted while the app is locked, and **Confirm changes** can ask for the PIN or fingerprint before anything changes on a server
- **Short vibrations** when you switch tabs, flip a switch or type your PIN; a firmer one after a wrong PIN. They are Android's own touch feedback, which has its setting in Android
- **English, Dutch, French and German**, following your phone's language (or pick one for AdCtrl alone under Android's Settings › Apps › AdCtrl › Language)
- **Safe by design**: a read-only mode, confirmation before changes, certificate pinning, optional **Hide in screenshots** and **Hide in recent apps**, and passwords encrypted with the Android Keystore (in the phone's secure hardware)

## Requirements

- Android 15 or newer, on a 64-bit ARM phone (nearly every phone from the last several years)
- AdGuard Home v0.107.37 or newer
- **Google-free and de-Googled:** no Google Play services, Firebase or other Google services, and the app never contacts Google. It works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps).

## Install

1. Open the [Releases page](https://github.com/VoidedKN0X/AdCtrl/releases/latest) on your phone, scroll down to **Assets** and tap the file that ends in `.apk` (for example `AdCtrl-v0.12.4.apk`). The **Source code** (zip) and (tar.gz) files are not the app; you don't need them.
2. Open it on your phone. Android may ask you to allow installing apps from your browser or file manager.
3. Updates install over the old version. Your settings are kept.

**Automatic updates:** on your phone, tap one of the buttons below.

- **Obtainium:** install [Obtainium](https://github.com/ImranR98/Obtainium) first. The button adds AdCtrl and installs every new release for you.
- **F-Droid:** adds the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) to F-Droid, Droid-ify or Neo Store, with every Ctrl app and automatic updates.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/VoidedKN0X/AdCtrl"><img src=".github/assets/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a> <a href="https://voidedkn0x.github.io/CtrlF-Droid/"><img src=".github/assets/badge_ctrlf-droid.png" alt="Get it from our F-Droid repo" height="80"></a>

If the Obtainium button doesn't open the app, add `https://github.com/VoidedKN0X/AdCtrl` in Obtainium by hand.

## Is it safe to install?

- **Open source:** all of AdCtrl's code is in this repo, under the GPL-3.0 licence.
- **Built by GitHub, not on a personal computer:** every APK on the Releases page is built by GitHub Actions from the code in this repo, with [the build workflow](.github/workflows/build.yml). The signing key is kept away from the build: one job builds the APK without any secrets, and a separate job that runs no code from this repo signs it and checks the signature against the fingerprint below.
- **Always signed with the same key:** every release is signed with the same AdCtrl release key, and the build checks this before publishing. Android refuses to install an update signed with a different key over the app you have, and the CtrlF-Droid repo only accepts APKs signed with this key. The SHA-256 fingerprint of the signing certificate is:

  ```
  6B:5A:64:77:7A:50:72:14:AA:DF:B6:E6:63:03:31:A8:D7:40:A8:40:CE:D4:A6:F9:6D:B6:F4:66:D0:ED:DD:CE
  ```

  Advanced users can compare it with [AppVerifier](https://github.com/soupslurpr/AppVerifier).
- **Check a download:** each release's notes end with the APK's SHA-256, so you can check the file you downloaded (`sha256sum AdCtrl-vX.Y.Z.apk`). With the [GitHub CLI](https://cli.github.com/), `gh attestation verify AdCtrl-vX.Y.Z.apk -R VoidedKN0X/AdCtrl` proves the APK was built by this repo's build workflow from the tagged commit. The signing-certificate fingerprint above stays the check Android and AppVerifier use.

**Permissions** AdCtrl asks for:

| Permission | What it's for |
| --- | --- |
| Internet (`INTERNET`) | Talking to your own AdGuard Home servers. AdCtrl refuses to connect anywhere else. |
| Network state (`ACCESS_NETWORK_STATE`) | Waiting for a connection before a background check runs. Added by Android's background work library (WorkManager). |
| Fingerprint (`USE_BIOMETRIC`) | Optional fingerprint unlock for the app lock, and for **Confirm changes**. |
| Notifications (`POST_NOTIFICATIONS`) | Notifications from the background checks; only asked for when you turn them on. |
| Hide floating windows (`HIDE_OVERLAY_WINDOWS`) | Hide other apps' floating windows over the PIN screen, and over the lock screen and confirmations, only while they show. Granted at install, without a prompt. |
| Run at startup (`RECEIVE_BOOT_COMPLETED`) | Putting the background checks back on schedule after the phone restarts. Added by WorkManager. |
| Keep awake (`WAKE_LOCK`) | Keeping the phone awake for the few seconds a background check runs. Added by WorkManager. |

`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` is an internal permission Android adds to every app built for Android 13 and newer; it lets AdCtrl keep its own broadcasts private. AdCtrl has no location, camera, microphone, contacts, storage or foreground-service permission.

What AdCtrl does and doesn't do with your data is in the [Privacy](#privacy) section.

## Getting started

1. Open AdCtrl and enter the address you open AdGuard Home's web interface on, like `https://adguard.example.com` or `192.168.0.2:3000`. Without `http://`, AdCtrl uses HTTPS. AdCtrl only ever connects to this exact address; there's no second or fallback address.
2. Enter the username and password you sign in to AdGuard Home with.
3. If AdGuard Home uses a self-signed certificate, compare the fingerprint AdCtrl shows with your certificate's (on the server: `openssl x509 -in cert.pem -noout -fingerprint -sha256`), then tap **Trust**.
4. Check the version and protection state AdCtrl shows, choose whether to use **read-only mode**, and tap **Continue**.

Your servers, **DNS settings**, **Query log and statistics**, **Settings** and **About** are on the **You** page: tap your profile picture at the top right of any tab. Add a second server, such as a secondary AdGuard Home, there under **Servers**.

## Recommended AdGuard Home setup

- **Use HTTPS.** AdGuard Home signs you in with a username and password on every request (HTTP Basic auth), so reach it over HTTPS: turn on encryption in AdGuard Home under **Settings › Encryption settings**, or put it behind a reverse proxy such as Nginx Proxy Manager. Plain HTTP works for addresses on your own network and over Tailscale: private IPs (like `192.168.x.x`), Tailscale IPs (`100.64.0.0/10` and `fd7a:115c:a1e0::/48`), and `.lan`, `.local`, `.home.arpa`, `.internal`, Tailscale MagicDNS `.ts.net` or single-word names that point to one of those addresses. You switch it on per server, after a warning; AdCtrl refuses plain HTTP to any public address.
- **Use a dedicated, strong password.** Give the AdGuard Home admin account a long, random password that you don't use anywhere else.
- **Self-signed certificate?** AdCtrl shows its SHA-256 fingerprint the first time it connects. Compare it with your certificate and tap **Trust**; AdCtrl then accepts only that exact certificate for that server.

## DNS settings, query log and statistics

Both are on the **You** page (tap your profile picture) and change the server you have selected.

- **Upstream DNS:** one server per line, as in AdGuard Home's web interface (`9.9.9.9`, `tls://dns.quad9.net`, `https://dns.quad9.net/dns-query`, `[/lan/]192.168.0.1` for one domain; lines starting with `#` are comments). AdCtrl checks every line before sending it and marks the first one that doesn't look like a DNS server. **Test upstreams** asks AdGuard Home to try the servers as typed, without saving them, and shows **Works** or AdGuard Home's error for each. **Save changes** asks first, because AdGuard Home restarts its DNS server to apply them. The upstream mode and the cache (size, minimum and maximum TTL, optimistic caching) are on the same page.
- **Query log and statistics:** switch either off, pick how long they're kept (6 hours to 90 days for the query log, 1 to 90 days for statistics), and anonymise client IP addresses. These apply as soon as you pick them; the domains you told AdGuard Home to ignore stay as they are. **Clear query log** and **Reset statistics** each ask before anything is removed, and can't be undone.
- In **read-only mode** you can look at everything and run **Test upstreams**, but not change anything.

## Shortcuts and notifications

- **App shortcuts:** long-press the AdCtrl icon for **Pause protection** (opens the pause menu, nothing changes until you pick how long), **Query log**, **Search the query log** and **Blocked queries**. With the app lock on, AdCtrl asks for your PIN first.
- **Notifications:** AdGuard Home can't send notifications itself, so AdCtrl checks your servers in the background: tap your profile picture › **Settings › Notifications** and turn on **Check in the background** (off until you do; every 15, 30, 60 or 120 minutes). Each kind can be switched on or off:
  - **Protection turned off** (on): protection or filtering switched off until someone turns it back on
  - **Paused longer than expected** (on): protection paused or off for longer than the time you choose (15 minutes to 8 hours, 1 hour by default)
  - **Server unreachable** (on): two checks in a row couldn't reach AdGuard Home, or its sign-in stopped working
  - **Filter lists not updating** (off): enabled lists with no rules, or that haven't updated for much longer than their update interval
  - **AdGuard Home updates** (off): once for each new version

  The checks only read from your own servers. On the lock screen, notifications only say that something needs a look. On ColorOS and other phones that close background apps, allow AdCtrl to run in the background (the Battery row on the same page opens the right settings).

### Push through ntfy (optional)

Android runs background checks at most every 15 minutes, often later. With [ntfy](https://f-droid.org/packages/io.heckel.ntfy/) (UnifiedPush) a push can start the check straight away. AdGuard Home can't send anything itself, so a push is only a wake-up call: AdCtrl ignores what it says, checks your servers as usual and notifies about what it finds, at most once a minute. The regular background checks keep running too.

1. Install ntfy and connect it to your ntfy server (or ntfy.sh).
2. In AdCtrl: tap your profile picture › **Settings › Notifications**, turn on **Check in the background** and **Check when ntfy pushes**, then tap **Push address** to copy it. Treat it like a password.
3. Let something on your network post to that address. On an OpenWrt router running AdGuard Home, one cron line does it (every 5 minutes here). Add it with **System › Scheduled Tasks** in LuCI, or to `/etc/crontabs/root` followed by `/etc/init.d/cron restart`:

   ```sh
   */5 * * * * uclient-fetch -q -O /dev/null --post-data=check 'https://ntfy.example.com/upAbC123?up=1'
   ```

   With curl installed, `curl -fsS -d check 'https://ntfy.example.com/upAbC123?up=1' >/dev/null` does the same. To also check as soon as the router's internet connection comes back, put the same command in a hotplug script, `/etc/hotplug.d/iface/99-adctrl`:

   ```sh
   [ "$ACTION" = ifup ] && [ "$INTERFACE" = wan ] && uclient-fetch -q -O /dev/null --post-data=check 'https://ntfy.example.com/upAbC123?up=1'
   ```

Allow ntfy to run unrestricted in the background (AdCtrl shows a row for it under **Battery** when it isn't). Turning push off removes AdCtrl's registration in ntfy, so the old address stops working.

## App lock

Turn it on: tap your profile picture › **Settings › Privacy and security › App lock**. It's off until you turn it on.

- **Its own app PIN** of at least 6 digits, separate from your phone's screen lock. Very obvious PINs such as 111111 or 123456 are refused.
- **Unlock with fingerprint** (optional) only accepts strong biometrics, such as the fingerprint sensor, checked by the phone's secure hardware. Face unlock that only uses the camera isn't accepted. The PIN is still needed after the phone restarts and at least every 72 hours, and adding a new fingerprint to the phone turns fingerprint unlock off until you turn it on again.
- **Your server passwords are encrypted with the PIN while AdCtrl is locked.** The key only exists in memory while the app is unlocked and is wiped the moment it locks, and nothing is sent to your servers until you unlock. The PIN itself is never stored: it's stretched with 600,000 rounds of PBKDF2 and mixed with a key held in the phone's secure hardware, so a copy of the app's files isn't enough to guess it on a computer.
- **Wrong PINs:** after 5 tries you wait 30 seconds, doubling up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't skip the wait.
- **Lock again:** as soon as you leave the app (the default), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts. Opening a link in your browser from the You page doesn't count as leaving, unless you stay away for more than 5 minutes.
- **Change app PIN** asks for your current PIN first, and turning the app lock off asks for the PIN too.
- **Forgot your PIN?** It can't be recovered, and the lock can only go together with everything it protects. The lock screen lists what AdCtrl erases on the phone (every server with its password, the statistics kept on the phone, the push address and settings) and asks twice; then the app closes and starts as if it was just installed. Nothing changes on your AdGuard Home servers; a device's pause that is still running has to be ended there. If the phone has a screen lock, you confirm with it first.
- **Confirm changes** (optional) asks for your fingerprint or app PIN before anything that changes a server, such as pausing protection, blocking a domain or editing rules. One confirmation covers the next minute.
- **App shortcuts** open the lock screen first; **Pause protection** then still needs a duration picked on the phone (and **Confirm changes**, when it's on).
- **Timed jobs** (a pause at a set time, and the end of one device's pause) are the only things AdCtrl changes on a server without you in front of it, and only what you set up. They don't ask **Confirm changes** when they run (setting up a pause at a set time asks it then), they never run on a read-only server, and they need the password. With the app lock on and background checks off, the pause at a set time only works while background checks are on; to end a device's pause, AdCtrl keeps a separate copy of that server's password (encrypted with its own key in the phone's secure key store, not with your PIN) only while a device pause is active, and deletes it as soon as no pause is left, when the server is removed or with "Forgot PIN?". If a device's pause still can't be ended after a few hours of retries, a notification tells you, and it is ended the next time AdCtrl is open.
- **Background checks** for notifications have to sign in while AdCtrl is locked. While they're on, your server passwords are only encrypted with the Android Keystore, as without the app lock; turn them off to keep the passwords sealed with your PIN.

**Hide in screenshots** and **Hide in recent apps** (the last two switches in the same section, also without the app lock, both off by default): the first keeps AdCtrl out of screenshots and screen recordings (and blanks its recent-apps preview), the second shows a blank card for AdCtrl in the recent-apps view while screenshots still work. With the app lock on, the recent-apps view always shows a blank card. Server setup, the lock screen and the PIN screens are always kept out of screenshots.

## Privacy

**Telemetry-free and Google-free.** AdCtrl has no analytics, crash reporting, usage stats, ads or tracking of any kind, and no Google libraries or services. Your query log shows what everyone on your network visits, so it never leaves your phone except to and from your own server. See [PRIVACY.md](PRIVACY.md).

Everything AdCtrl connects to:

- **Your AdGuard Home servers**, at exactly the address you entered. Every other address is blocked inside the app, redirects are never followed, and plain HTTP only works for addresses on your own network or Tailscale when you switch it on for that server.
- **Nothing else.** With push turned on, the ntfy app on your phone delivers wake-up calls to AdCtrl; AdCtrl itself never connects to your ntfy server.

Things that look like other addresses but aren't connections from your phone:

- **Well-known blocklists** (Filters › Add a list): the addresses of these lists (on `adguardteam.github.io`) are sent to your AdGuard Home server, which downloads them; your phone doesn't.
- **Examples** in text fields, such as `https://dns.cloudflare.com/dns-query` as a placeholder for upstream servers, are only hints and are never contacted.
- **Links:** the Support, Report a bug, Source code and Licence rows in About, and **Install ntfy** (f-droid.org), open in your browser only when you tap them; the app itself doesn't contact GitHub or F-Droid.

## Security

Found a security problem? Please don't open a public issue: [report it privately](https://github.com/VoidedKN0X/AdCtrl/security/advisories/new). [SECURITY.md](SECURITY.md) says what counts, which versions get fixes and how releases are built and protected.

## How AdCtrl is made

AdCtrl is a one-person project by VoidedKN0X (VKNXWorks). Much of the code is written with the help of AI (Claude, by Anthropic). I decide what the app does, review the changes and use the app myself. Every change is listed in the [changelog](CHANGELOG.md), and you can read every line of code here.

## Build from source

You need [Android Studio](https://developer.android.com/studio), or JDK 17 and the Android SDK.

1. Clone the repo:
   ```bash
   git clone https://github.com/VoidedKN0X/AdCtrl.git
   cd AdCtrl
   ```
2. Build the app:
   ```bash
   ./gradlew assembleDebug
   ```
   On Windows, use `gradlew.bat assembleDebug`.
3. The APK is in `app/build/outputs/apk/debug/`. Copy it to your phone and install it.

Or open the folder in Android Studio and press **Run** with your phone connected.

**Dependency verification:** every library and Gradle plugin the build downloads is checked against its SHA-256 in `gradle/verification-metadata.xml`, and the build stops if one doesn't match. When you add or update a dependency or plugin, run the **Dependency verification metadata** workflow from the Actions tab, check the diff of the file it prints, and commit the new `gradle/verification-metadata.xml` in the same push.

## Support the project

AdCtrl is free and open source. If it's useful to you, you can support development on [GitHub Sponsors](https://github.com/sponsors/VoidedKN0X). Starring the repo and [reporting bugs](https://github.com/VoidedKN0X/AdCtrl/issues/new/choose) (pick **Bug report** or **Feature request**) helps too.

In the app, the **About** section at the bottom of the **You** page (tap your profile picture) has **Support AdCtrl** and **Report a bug** rows that open these pages.

## The Ctrl series

Native apps for self-hosted services and everyday tools, all with the same Ctrl Tonal design, dark or light with your phone. Most of them exist for Android and for Linux phones (postmarketOS / Phosh). The Android apps install from their Releases page or the [CtrlF-Droid](https://github.com/VoidedKN0X/CtrlF-Droid) F-Droid repo, the Linux apps with apk from the [Ctrl apk repository](https://github.com/VoidedKN0X/ctrl-apk).

| App | What it's for | Android | Linux |
| --- | --- | --- | --- |
| **AdCtrl** (this app) | Control your AdGuard Home DNS server | [AdCtrl](https://github.com/VoidedKN0X/AdCtrl) | [AdCtrl-Linux](https://github.com/VoidedKN0X/AdCtrl-Linux) |
| ArrCtrl | Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app | [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) | [ArrCtrl-Linux](https://github.com/VoidedKN0X/ArrCtrl-Linux) |
| AskCtrl | Chat with Claude, OpenAI and your own AI servers, with your own keys | [AskCtrl](https://github.com/VoidedKN0X/AskCtrl) | [AskCtrl-Linux](https://github.com/VoidedKN0X/AskCtrl-Linux) |
| AuthCtrl | Offline two-factor authenticator with an encrypted vault | [AuthCtrl](https://github.com/VoidedKN0X/AuthCtrl) | [AuthCtrl-Linux](https://github.com/VoidedKN0X/AuthCtrl-Linux) |
| BeamCtrl | TV remote for phones with an IR blaster | [BeamCtrl](https://github.com/VoidedKN0X/BeamCtrl) | – |
| BinCtrl | Waste collection calendar for Belgium, with reminders | [BinCtrl](https://github.com/VoidedKN0X/BinCtrl) | [BinCtrl-Linux](https://github.com/VoidedKN0X/BinCtrl-Linux) |
| CallCtrl | Phone app: dialer, call history and in-call screen | [CallCtrl](https://github.com/VoidedKN0X/CallCtrl) | – |
| CameraCtrl | Private camera with RAW (DNG) on every lens | [CameraCtrl](https://github.com/VoidedKN0X/CameraCtrl) | [CameraCtrl-Linux](https://github.com/VoidedKN0X/CameraCtrl-Linux) |
| ChatCtrl | Matrix chat client for matrix.org and self-hosted Synapse | [ChatCtrl](https://github.com/VoidedKN0X/ChatCtrl) | [ChatCtrl-Linux](https://github.com/VoidedKN0X/ChatCtrl-Linux) |
| ClockCtrl | Alarms, timers, stopwatch and world clock | [ClockCtrl](https://github.com/VoidedKN0X/ClockCtrl) | [ClockCtrl-Linux](https://github.com/VoidedKN0X/ClockCtrl-Linux) |
| ContactCtrl | Contacts: browse, edit, import and export | [ContactCtrl](https://github.com/VoidedKN0X/ContactCtrl) | – |
| CordCtrl | Unofficial, native Discord client | [CordCtrl](https://github.com/VoidedKN0X/CordCtrl) | [CordCtrl-Linux](https://github.com/VoidedKN0X/CordCtrl-Linux) |
| CraftyCtrl | Manage Minecraft servers on Crafty Controller | [CraftyCtrl](https://github.com/VoidedKN0X/CraftyCtrl) | [CraftyCtrl-Linux](https://github.com/VoidedKN0X/CraftyCtrl-Linux) |
| DateCtrl | Calendar for the calendars on your phone and your accounts | [DateCtrl](https://github.com/VoidedKN0X/DateCtrl) | [DateCtrl-Linux](https://github.com/VoidedKN0X/DateCtrl-Linux) |
| DiagCtrl | Offline phone tests and reports | [DiagCtrl](https://github.com/VoidedKN0X/DiagCtrl) | – |
| DocCtrl | Private, offline viewer for PDFs, e-books and comics | [DocCtrl](https://github.com/VoidedKN0X/DocCtrl) | [DocCtrl-Linux](https://github.com/VoidedKN0X/DocCtrl-Linux) |
| FilesCtrl | File manager with NFS, SMB, SFTP, FTP and WebDAV | [FilesCtrl](https://github.com/VoidedKN0X/FilesCtrl) | [FilesCtrl-Linux](https://github.com/VoidedKN0X/FilesCtrl-Linux) |
| FluxCtrl | Native Fluxer chat client with voice and video calls | [FluxCtrl](https://github.com/VoidedKN0X/FluxCtrl) | [FluxCtrl-Linux](https://github.com/VoidedKN0X/FluxCtrl-Linux) |
| FrigateCtrl | Watch and review your Frigate NVR cameras | [FrigateCtrl](https://github.com/VoidedKN0X/FrigateCtrl) | [FrigateCtrl-Linux](https://github.com/VoidedKN0X/FrigateCtrl-Linux) |
| GalleryCtrl | Private, offline gallery with an encrypted vault | [GalleryCtrl](https://github.com/VoidedKN0X/GalleryCtrl) | [GalleryCtrl-Linux](https://github.com/VoidedKN0X/GalleryCtrl-Linux) |
| HomeCtrl | Native app for your Home Assistant | [HomeCtrl](https://github.com/VoidedKN0X/HomeCtrl) | [HomeCtrl-Linux](https://github.com/VoidedKN0X/HomeCtrl-Linux) |
| ImmichCtrl | Photos and backup for your Immich server | [ImmichCtrl](https://github.com/VoidedKN0X/ImmichCtrl) | [ImmichCtrl-Linux](https://github.com/VoidedKN0X/ImmichCtrl-Linux) |
| JellyCtrl | Movies, shows, music and Live TV from Jellyfin | [JellyCtrl](https://github.com/VoidedKN0X/JellyCtrl) | [JellyCtrl-Linux](https://github.com/VoidedKN0X/JellyCtrl-Linux) |
| LijnCtrl | Live De Lijn bus and tram departures | [LijnCtrl](https://github.com/VoidedKN0X/LijnCtrl) | [LijnCtrl-Linux](https://github.com/VoidedKN0X/LijnCtrl-Linux) |
| LinkCtrl | Connect your phone and computer (KDE Connect) | [LinkCtrl](https://github.com/VoidedKN0X/LinkCtrl) | [LinkCtrl-Linux](https://github.com/VoidedKN0X/LinkCtrl-Linux) |
| LumenCtrl | Private, offline photo and video editor | [LumenCtrl](https://github.com/VoidedKN0X/LumenCtrl) | [LumenCtrl-Linux](https://github.com/VoidedKN0X/LumenCtrl-Linux) |
| MailCtrl | Email for Gmail and Proton Mail | [MailCtrl](https://github.com/VoidedKN0X/MailCtrl) | [MailCtrl-Linux](https://github.com/VoidedKN0X/MailCtrl-Linux) |
| MapsCtrl | Private, offline maps and navigation | [MapsCtrl](https://github.com/VoidedKN0X/MapsCtrl) | [MapsCtrl-Linux](https://github.com/VoidedKN0X/MapsCtrl-Linux) |
| MemoCtrl | Notes on your Memos server | [MemoCtrl](https://github.com/VoidedKN0X/MemoCtrl) | [MemoCtrl-Linux](https://github.com/VoidedKN0X/MemoCtrl-Linux) |
| NaviCtrl | Music player for Navidrome servers | [NaviCtrl](https://github.com/VoidedKN0X/NaviCtrl) | [NaviCtrl-Linux](https://github.com/VoidedKN0X/NaviCtrl-Linux) |
| NtfyCtrl | Shared ntfy push service for the Ctrl apps, with topics and history | – | [NtfyCtrl-Linux](https://github.com/VoidedKN0X/NtfyCtrl-Linux) |
| PaperCtrl | Scan and browse documents on Paperless-ngx | [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) | [PaperCtrl-Linux](https://github.com/VoidedKN0X/PaperCtrl-Linux) |
| PrintCtrl | Bambu Lab printers through Bambuddy, and Spoolman spools | [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl) | [PrintCtrl-Linux](https://github.com/VoidedKN0X/PrintCtrl-Linux) |
| ProxCtrl | Manage your Proxmox VE server | [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) | [ProxCtrl-Linux](https://github.com/VoidedKN0X/ProxCtrl-Linux) |
| RecorderCtrl | Private, offline voice recorder | [RecorderCtrl](https://github.com/VoidedKN0X/RecorderCtrl) | [RecorderCtrl-Linux](https://github.com/VoidedKN0X/RecorderCtrl-Linux) |
| ReelCtrl | Video and music player for the files on your phone and network streams | [ReelCtrl](https://github.com/VoidedKN0X/ReelCtrl) | [ReelCtrl-Linux](https://github.com/VoidedKN0X/ReelCtrl-Linux) |
| RideCtrl | Offline maintenance, fuel and mod log for your vehicles | [RideCtrl](https://github.com/VoidedKN0X/RideCtrl) | [RideCtrl-Linux](https://github.com/VoidedKN0X/RideCtrl-Linux) |
| SeerrCtrl | Request movies and shows on Seerr / Jellyseerr | [SeerrCtrl](https://github.com/VoidedKN0X/SeerrCtrl) | [SeerrCtrl-Linux](https://github.com/VoidedKN0X/SeerrCtrl-Linux) |
| SendCtrl | Send files and text to nearby devices with LocalSend | [SendCtrl](https://github.com/VoidedKN0X/SendCtrl) | [SendCtrl-Linux](https://github.com/VoidedKN0X/SendCtrl-Linux) |
| ShutterCtrl | Remote control and photo transfer for Canon cameras | [ShutterCtrl](https://github.com/VoidedKN0X/ShutterCtrl) | – |
| SkyCtrl | Weather, air quality, pollen and warnings for your places | [SkyCtrl](https://github.com/VoidedKN0X/SkyCtrl) | [SkyCtrl-Linux](https://github.com/VoidedKN0X/SkyCtrl-Linux) |
| SoundCtrl | JBL headphones and speakers, without the account | [SoundCtrl](https://github.com/VoidedKN0X/SoundCtrl) | – |
| SumCtrl | Offline calculator, unit converter and work tools | [SumCtrl](https://github.com/VoidedKN0X/SumCtrl) | [SumCtrl-Linux](https://github.com/VoidedKN0X/SumCtrl-Linux) |
| SynapseCtrl | Administer your Matrix Synapse server | [SynapseCtrl](https://github.com/VoidedKN0X/SynapseCtrl) | [SynapseCtrl-Linux](https://github.com/VoidedKN0X/SynapseCtrl-Linux) |
| TalkCtrl | Cardo intercom settings, radio and updates | [TalkCtrl](https://github.com/VoidedKN0X/TalkCtrl) | – |
| TapoCtrl | Tapo plugs, bulbs and cameras on your home network | [TapoCtrl](https://github.com/VoidedKN0X/TapoCtrl) | [TapoCtrl-Linux](https://github.com/VoidedKN0X/TapoCtrl-Linux) |
| TextCtrl | Private SMS and MMS messaging | [TextCtrl](https://github.com/VoidedKN0X/TextCtrl) | – |
| TrueCtrl | Monitor and manage your TrueNAS server | [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) | [TrueCtrl-Linux](https://github.com/VoidedKN0X/TrueCtrl-Linux) |
| TubeCtrl | YouTube without ads, with SponsorBlock, Return YouTube Dislike and DeArrow | [TubeCtrl](https://github.com/VoidedKN0X/TubeCtrl) | [TubeCtrl-Linux](https://github.com/VoidedKN0X/TubeCtrl-Linux) |
| VaultCtrl | Bitwarden and Vaultwarden password manager | [VaultCtrl](https://github.com/VoidedKN0X/VaultCtrl) | [VaultCtrl-Linux](https://github.com/VoidedKN0X/VaultCtrl-Linux) |
| WakeCtrl | Keep the screen awake, per app or while charging | [WakeCtrl](https://github.com/VoidedKN0X/WakeCtrl) | – |
| WrtCtrl | Manage your OpenWrt router | [WrtCtrl](https://github.com/VoidedKN0X/WrtCtrl) | [WrtCtrl-Linux](https://github.com/VoidedKN0X/WrtCtrl-Linux) |

## License

AdCtrl is licensed under the [GNU General Public License v3.0](LICENSE). © VKNXWorks

The app uses your phone's own fonts; none are bundled.

AdCtrl is an independent app and isn't made by or affiliated with AdGuard. AdGuard is a trademark of its owner.
