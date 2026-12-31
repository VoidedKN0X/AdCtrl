# Changelog

What changed in each AdCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/AdCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.26.7 (2026-12-31)

Checked before this release was published, with a made-up AdGuard Home and without a crash of AdCtrl. **On a Samsung Galaxy S9,** with copies shrunk like the released one: updated from 0.26.6 with the app lock on, where the PIN and the sign-in were kept. In Dutch and German with the largest text, the last kind of known list ("Andere", "Sonstige") stood one letter under the other in 0.26.6 and is whole now. The filters and the settings were looked at with the largest text upright, and on their side with the largest and the normal text. The app lock was turned off and on again. **On an Android emulator,** with copies that measure every page: German and French with the largest text upright, with panels open, and German on its side with the largest and the normal text. On its side, in English with normal text and in German with the largest: the panel for pausing the protection was scrolled to "Until I turn it back on", and a tap there turned the protection off on the server; one service was blocked for one client, and "Save changes" sent it to the server. The hours for blocked services were typed with the phone on its side; there, the keyboard covers the buttons until you close it. **Not tried:** a real server, notifications in the background, and a real finger.

### Fixed
- **With large text, the kinds of known lists under "Add blocklist" and "Add allowlist" can all be read.** The last one, "Other", stood at the edge with one letter under the other, and pushed the lists down out of sight. They wrap to the next line now.
- **With large text, DNS rewrites can be searched.** The button for a new one left the search field no room beside it; it stands under it now. The headings "Blocklists" and "Allowlists" get the room of their line in the same way.
- With large text, the names of services you can block are whole. They stand under each other instead of in two narrow columns.
- **With large text or the phone on its side, a question uses more of the screen and scrolls as a whole,** so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.
- **With the phone on its side, every choice for pausing the protection can be reached.** The panel didn't scroll, so "8 hours" and "Until I turn it back on" were below the screen.
- **With the phone on its side, the services blocked for one client can be saved.** The list pushed "Save changes" off the screen.
- With the phone on its side, the hours for blocked services are typed instead of set on a clock, which didn't fit the screen.
- With large text, names of clients, domains and servers and other titles get more lines instead of ending in dots.
- While a list is open at the bottom of the screen, the letters of the status bar follow a change between light and dark.

## v0.26.6 (2026-12-29)

Checked before this release was published, with test builds shrunk like the released one and a made-up AdGuard Home; no crash was logged. **On a Samsung Galaxy S9:** updated from 0.26.5 with the app lock on, where the PIN, the server and the settings were kept and a wrong PIN was refused; Back pressed twice while a new PIN was being saved; the lock turned off, and on again after a restart; the PIN page on its side in German at the largest text, also turned in the middle of a PIN. **An answer without the list of rules:** 0.26.5 replaced all rules by the one new rule; this version changed nothing and said so. **Rules added on the server while the editor was open:** nothing was saved, "Keep my text" showed the lines that would change, and "Load the server's rules" loaded them. **Changed elsewhere just before saving:** a client's switch, a blocked service, a filter list, an added DNS server, the time the query log is kept, and safe search each kept the other change. Blocking the last allowed client was refused; with a second one in the list it was blocked. After the server had stopped and come back, one tap on Retry brought back Queries, Filters and Clients. With "Confirm changes" on, saving rules and blocking a domain each asked for the PIN once, and leaving that page sent nothing. **On an Android emulator:** turning on the fingerprint (a made-up finger) asked for the PIN first, and a wrong finger was refused; "Forgot PIN?" with a screen lock on the phone deleted nothing until the screen lock was given, and then AdCtrl started empty. The settings were saved to a file after Android had ended AdCtrl while the file page was open. When they were damaged with a test command, no new file was left behind, and an earlier file stayed as it was; a damaged lock file, damaged settings and both at once were each noticed at the start. The windows for a certificate, plain HTTP, removing a server and changed rules were opened, the last one also in German and French at the largest text and scrolled to its last word. A question with a long client name, and the list of 43 changed rules before saving, were scrolled on their side to the last line and back. A planned pause was set, changed and removed with "Confirm changes" on (setting and changing asked for the PIN), and its window was turned and turned back with everything still chosen. On its side, a time was picked on the clock and shown in the list. The new texts were read in Dutch, German and French, in the dark and the light theme. **Not tried:** a real finger, "Forgot PIN?" on a phone with a screen lock, a phone with full storage, a real AdGuard Home, and an answer without its list for the allowed clients, the query log and the statistics (unit tests only).

### Fixed
- **Your custom rules can't be replaced by one rule any more.** AdGuard Home only takes the whole list. If its answer came without the list, AdCtrl took that for "no rules", and blocking or allowing one domain, pausing a client or copying settings to another server could have replaced all of them. The same went for the list of clients that may use AdGuard Home, the blocked services and the settings of the query log and the statistics. Now a part that is missing is never taken for empty: nothing is changed, and AdCtrl says so.
- **The custom rules editor no longer saves over rules that were added since you began.** If the list on the server isn't the same any more, AdCtrl says so, saves nothing and keeps your text. You can load the server's rules, or keep your text and see every line that would change before you save again.
- **A change sends only what you changed.** Settings of a client, the DNS settings, a filter list, safe search and the hours for blocked services were sent as the page had loaded them, so something changed elsewhere meanwhile was put back. Now they start from what the server has at that moment.
- **Blocking the last allowed client is refused.** When only listed clients may use AdGuard Home and you blocked the last one, the list became empty, and then every device could use it, also the one you had just blocked. AdCtrl now says so and changes nothing.
- **After "Retry", the pages Queries, Filters and Clients load again by themselves** when the server can be reached. They kept their error until you pulled them down or opened them again.
- A file that couldn't be written to its end, for example on a full phone, is deleted instead of left half.
- With very large text, or with the phone on its side, a question whose text or title doesn't fit can be scrolled. Its last words were cut off.
- The window for a pause at a set time stays open, with what you chose, when you turn the phone. It closed when you hadn't typed a time.
- With the phone on its side, every time can be picked on the clock: it scrolls. Its right half was cut off.

## v0.26.5 (2026-12-27)

Checked before this release was published, with test builds shrunk like the released ones and a made-up AdGuard Home; no crash was logged. **On a Samsung Galaxy S9:** after updating from 0.26.4 with the app lock on, the PIN and the server were kept. **A password that is no longer right:** in one walk through the app (opened, the four tabs, 20 seconds on a page, one tap on Retry, opened again), 0.26.4 sent it 22 times and this version 3 times, the same whether the server answered at once or after half a second; with the right password everything came back. When Android started the app by itself, 0.26.4 sent the refused password each time and this version didn't. "Sign in again" with a wrong password, and back: the old sign-in was still there. **Background checks** were switched on and asked for by hand: after one refusal, the next check by itself sent nothing; with the right password they went on; and a made-up proxy's page in between didn't stop them. **Pause:** the live countdown for a pause of one minute came and went, and protection was on again. A page brought back after Android had ended the app showed everything. **App lock:** off and on again, each with a restart; Cancel and Back tapped while it was being saved; the PIN page with the phone on its side, in Dutch and German with large text, where digits already typed stayed; turning on the fingerprint (a made-up finger) asked for the PIN first and stayed off after a wrong PIN, Back and Cancel; "Forgot PIN?" to the end, and signing in after it. **Settings that can't be read** (damaged with a test command): the export said so and left no file behind, and a file that was already there stayed as it was. **Looks:** all pages in the light theme and with large and the largest text, and the first page in Dutch, German and French. **On an Android emulator:** **Without internet**, "Check now" still reached the server; behind a Wi-Fi sign-in page nothing was sent, by hand or by itself, until it was signed in there. With the waiting times made shorter: the end of a client's pause that came due behind such a page, or while the server was off, was carried out once the server could be reached again; when it hadn't worked after the last counted try, one notification said so, and it was gone after the server came back. A daily pause whose server was off for its whole length was noted as failed and planned for the next day, and one that came due behind a sign-in page started after signing in, for the time that was left. A waiting pause that was given another time, switched off, or whose server was removed in the meantime wasn't sent. With the first Android 16, 0.26.4 showed nothing during a pause and this version shows the countdown. **Not tried:** a real server, proxy, VPN, hotel Wi-Fi or finger. That the lock stays on when the phone's secure storage doesn't answer, or when the app locks at that moment, was only read in the code.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **A refused sign-in isn't sent again and again any more.** AdGuard Home blocks an address after a few wrong passwords (5 by default), and then the right one doesn't work for a while either. When the saved password was no longer right, AdCtrl sent it with every part of every page and with every refresh. Now the status is asked first, once, and after a refusal nothing more is sent by itself, also not by the checks in the background. AdCtrl tries once more when you tap Retry or Check now, pull down to refresh, save the sign-in again or open the app.
- **Background checks also run while the internet is down.** They waited for a network that reaches the internet, so your server at home wasn't checked just then. The other side of it: on a Wi-Fi without internet, a server you reach through the internet can now be reported as not reachable. On a Wi-Fi with a sign-in page, such as in a hotel, no check runs until you have signed in there, and "Check now" says so.
- **A planned pause, and the end of a client's pause, work without internet too, and don't give up as easily.** On a Wi-Fi with a sign-in page nothing is sent, and the step follows once you have signed in there. When AdGuard Home can't be reached, AdCtrl keeps trying, less and less often: a planned pause for as long as it would last, the end of a client's pause until it's done. Before, it gave up after about two and a half hours. The notification that a client's pause couldn't be ended still comes at that point, and goes away when it's done.
- A proxy or VPN in between that answers with its own sign-in page no longer counts as a wrong password. AdCtrl says that something else than AdGuard Home answered, and the checks in the background go on.
- **The live countdown also comes on phones with the first Android 16 (16.0).** While protection was paused, nothing was shown there, because AdCtrl asked Android for a Live Update in a way that only exists since a later Android 16. Seen on an Android emulator. On 16.0 the countdown is an ordinary notification.
- When AdGuard Home refuses even the status (with 403 or 429: a wrong password in older versions, or your address blocked for a while), AdCtrl says that. Before, it only named the error.
- When the phone's secure storage doesn't answer for a moment while you turn the lock off, the lock stays on. Before, a saved password could be left behind that could never be opened again. This was found by reading the code, never seen.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- The message when "Forgot PIN?" couldn't delete everything is short enough to be read whole.
- After a wrong PIN, some of the keys you had pressed lost their background.
- When your settings can't be read, saving them to a file says so and leaves no empty file behind.
- With large text, long texts in the settings are no longer cut off with dots.

## v0.26.4 (2026-12-26)

Checked before this release was published, with test builds shrunk like the released ones and a made-up AdGuard Home on a computer that closes a connection after one second without a request; no crash was logged. **On a Samsung Galaxy S9:** after updating from 0.26.3 with the app lock on, the PIN and the server were kept. "Clear DNS cache", tapped three seconds after the last request, reached the server once. When the server refused it, or took it without an answer, it also went out once, and AdCtrl said the first, or that it isn't known. A pause of the protection arrived once. The settings were exported; when they were damaged with a test command while the file page was open, AdCtrl said that nothing was saved because they can't be read, and an empty file stayed in the picked place. The overview, the queries, the filters and the clients were opened, and the lock was turned off and on again with a restart after each. **On an Android emulator:** the same without the pause. There, two of six changes sent this way with 0.26.3 never arrived, and 0.26.3 said that it couldn't write the file. Also the first page in Dutch, German and French, and the pages with large text and in the light theme. **Not tried:** several servers at once, a real server and the fingerprint.

### Fixed
- **A change no longer fails because the server closed an idle connection.** Many servers close a connection after a few seconds without a request. The next change could then be sent on it and never arrive, and AdCtrl showed an error although AdGuard Home was there. Every change now gets a new connection, and still goes out once.
- When your settings become unreadable while you pick a file to export them to, AdCtrl says that. Before, it said the file couldn't be written.

## v0.26.3 (2026-12-26)

Checked before this release was published, on a Samsung Galaxy S9, with a test copy shrunk like the released one and a made-up AdGuard Home that takes a change and never answers. "Clear DNS cache" went out six times in 0.26.2, which then said the server couldn't be reached. In 0.26.3 it went out once, with the new message. Also by tapping: typing the PIN after updating from 0.26.2, turning the app lock off and on again, "Try again" and "Start over" when the settings can't be read, "Try again" when the list of servers can't be read, removing one server and then the last one, and "Forgot PIN?" to the end, after which the servers were gone, the lock was off and a new server stayed after a restart. The damaged files were made with test commands. Not seen on a phone: other changes than this one without an answer, several servers at once, a pause, a full phone, a lock with both copies damaged, the background checks, a fingerprint, and a real AdGuard Home. Those parts were only read or tested automatically.

### Fixed
- **A change is sent once.** When AdGuard Home had taken a request and the connection broke before its answer, AdCtrl's network library sent the request again by itself, so a rewrite could be added twice or an update started again. Now every change goes out once.
- **No answer is no longer shown as "Can't reach the server".** When a change went out and no answer came, AdCtrl says that it isn't known whether it was done, also when you change several servers at once.
- A scheduled pause and the end of a client's pause are still tried again later when no answer came: doing those twice changes nothing.
- **Removing a server only counts when it is gone from this phone.** On a full phone it could come back later, with its password. Now AdCtrl says that it couldn't be removed. Removing the last server also deletes damaged files that were kept aside, because its login may be in there.
- **A damaged file can no longer turn the app lock off.** Android reads such a file as empty, and AdCtrl then took it for "no PIN was ever set". The lock now has a second copy. If neither can be read, AdCtrl stays locked and offers the reset with the phone's own screen lock.
- **Turning the app lock off only counts once that's saved.** If it can't be saved, for example on a full phone, the lock stays on with the same PIN and says so. Before, its keys could be gone while the lock was still there, and no PIN would have opened it.
- **Settings that can't be read are no longer taken for the standard ones.** AdCtrl says so, keeps the file, and lets you try again or start over. Until then "Confirm changes", "Hide in screenshots" and "Hide in recent apps" count as on, and the background checks pause.
- **The list of servers and their logins is kept twice.** When neither copy can be read, AdCtrl says so and can look again, and adding a server puts the damaged files aside instead of writing over them.
- A pause planned for a set time is no longer forgotten when the list of servers can't be read at that moment.

## v0.26.2 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up AdGuard Home. A build like the released one, updated from 0.26.1 with the app lock on: the PIN and the login were kept, also after a restart, and a wrong PIN was refused; the "Search the query log" shortcut opened behind the lock, with the cursor in the search field. A test build with made-up failures of the secure keys and a made-up fingerprint: with the PIN's key failing, nothing on the phone changed, and the PIN worked again once the key did; the fingerprint opened the lock and a new PIN was chosen; with the fingerprint failing too, the reset kept the server, and AdCtrl asked for its password again, which then worked. Not tried with AdCtrl: a phone that really lost its key, a real fingerprint, the reset with a real screen lock, a real AdGuard Home, a device's pause with the secure storage failing, and the new pages in Dutch, German and French.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. AdCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your servers and settings. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- **A saved password that can't be opened is never thrown away.** It stays exactly as it was saved until you type it again, and nothing is sent to AdGuard Home without it.
- The "Search the query log" shortcut puts the cursor in the search field.
- A device's pause only starts when the phone can also end it.

### Security
- New keys for the PIN and your password are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- What the Overview keeps on the phone to open faster is never saved unencrypted any more. Without a key it isn't saved.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v0.26.1 (2026-12-23)

Checked on a phone before this release was published: a test build of this version with a made-up AdGuard Home, not a real one. After the update from 0.26.0 with an app lock, the sign-in was still there and the numbers loaded. "Forgot PIN?", with the app stopped right after confirming, left none of the app's files behind. Not tried on a phone: confirming the reset with the phone's screen lock, and giving up a real push address at ntfy.

### Changed
- **"Forgot PIN?" erases everything AdCtrl keeps on the phone:** every server with its password, statistics, the push address and settings. Until now the push address and settings stayed behind. The page lists what goes and asks twice. The reset is written down first, and one that was cut off is finished at the next start. With push on, the push address is also given up at ntfy.

## v0.26.0 (2026-12-22)

Checked on a phone before this release was published: the DNS settings page against a stand-in for AdGuard Home (the answer mode, own addresses, DNSSEC, the question before saving, and that only what was changed is sent), in four languages, light and dark, with large text and in landscape. Not checked against a real AdGuard Home.

### Added
- **How AdGuard Home answers** (Settings › DNS settings, the page that was called Upstream DNS): what a blocked name gets (default, refused, doesn't exist, null address or your own address), the TTL of blocked answers, the rate limit per client, DNSSEC, EDNS client subnet, and leaving out IPv6 addresses. Only what you change is sent, after the usual question, and read-only mode only lets you look.

## v0.25.5 (2026-12-22)

Checked on a spare test phone against a stand-in AdGuard Home server with made-up data before this release was published.

### Fixed
- **Overview no longer keeps the phone busy.** The pulsing dot at the end of the chart and the "live" light pulsed for as long as Overview was open, and every pulse redrew the chart and the blurred bars above it. They now pulse for a few seconds when Overview appears or you come back to the app, then rest, and are drawn on their own so the chart is not redrawn for them. This was the reason AdCtrl used a lot of battery while Overview was on screen.
- **The caption of the big number is no longer cut** in longer languages or at large text ("Von Filtern blockiert · Letzter …"): it takes more lines.
- **Tab names are no longer cut** at very large text ("Requêt…"): they grow with the text size up to 1.3 times, so all four fit beside each other.

## v0.25.4 (2026-12-22)

Checked on a spare test phone against a stand-in AdGuard Home server with made-up data before this release was published.

### Changed
- **Tapping the tab you are already on goes back to the top** of Overview, Queries, Filters and Clients.
- **The push address is taken off the clipboard again after a minute.** It holds your secret ntfy topic; it was already kept out of clipboard previews.
- **Countdowns only tick while you can see them.** The pause countdown on Overview and the scheduled-pause line no longer wake the phone while AdCtrl is in the background.
- **The keyboard is asked not to learn** what you type in the app.
- **Turning the phone keeps the page you were on** on wide screens.

### Security
- Connections use TLS 1.2 or 1.3 only; the outdated TLS 1.0 and 1.1 are never used. Plain HTTP to a server on your own network works as before.
- Example addresses in hints now use the reserved 192.168.0.x range.
- Releases are now signed with APK Signature Scheme v3 as well as v2, with the same key, so they install over earlier versions as before. Every build also checks the app's permissions against a fixed list, checks its libraries for known vulnerabilities and checks that the app writes nothing to the system log.

## v0.25.3 (2026-12-15)

Checked on a phone with a debug build against a test server before this release was published: setup with a pinned certificate, every tab, a client's page, Back, the app being closed by Android in the background, large text and display size, landscape, light theme and every language.

### Fixed
- **Switch explanations in Settings are never cut short.** With larger text or a longer translation (for example the app lock's explanation in French) they ended in "…" after three lines; they now show in full.

### Changed
- **Empty and error messages** (no clients, no queries, can't reach the server) scroll when large text or a short window doesn't fit them, instead of being cut off.
- **Landscape:** screens keep clear of side navigation buttons and the camera cutout on phones that have them at the side.

### Documentation
- README: screenshots.

## v0.25.2 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.25.1 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **System fonts only.** AdCtrl no longer bundles JetBrains Mono: domains, IP addresses, rules and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.25.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **Easter eggs.** Two hidden surprises, which only play a short animation and never change anything:
  - Tap the text of the protection card seven times quickly for a burst of confetti in your colours, with "Ads hate this one trick".
  - Open the Overview at 04:04 in the morning for a "404: ads not found" note.

### Fixed
- **The Overview opens at the top again.** When the app started, the "Blocked by filters" card with its chart loaded a moment after the rest, which could leave the screen scrolled past it so the chart seemed missing. The Overview now scrolls back to the top once that card shows up, as long as you haven't scrolled yourself.

## v0.24.1 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed
- **The chart on the Overview no longer stays hidden after opening the app.** The chart in the "Blocked by filters" card draws itself in from left to right, and until now it was hidden until that animation had played. When the app started, the animation could miss its start (for example while the app lock covered the screen), which left the chart invisible. Now the chart is only cut off while the animation is actually playing, and otherwise it's always drawn in full.

## v0.24.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The glass islands and background glows are gone. Every screen is now built from deep, dark tones in one colour family (or soft light ones in light mode), with solid rounded cards one tone above the background and no sharp corners anywhere.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), all the tones come from your wallpaper: background, cards, the accent and a second colour for charts. Turn it off in Settings and the same tones are worked out from AdCtrl's own green instead.
- **Frosted header on the Overview.** The title stays at the top and the cards scroll under it, blurred. The tab bar blurs what scrolls under it more strongly than before. "Reduce transparency" in Settings still makes both solid.
- **Slimmer tab bar.** The floating tab bar is thinner and a little in from the screen edges. Every tab now shows its icon and a small name, and the selected one sits on a soft pill of the accent that grows in when you switch tabs.
- **Overview hero.** The share blocked is one large, light number that counts up when it loads. Its chart draws itself in from left to right, runs from the accent into the second colour, has tick marks along the bottom and a softly pulsing dot at "now". A small "live" chip with a pulsing dot shows while protection is on.
- **Protection card.** While protection is on, the card is a block of the accent colour with the switch on the right. When paused or off, it turns back into a normal card with a coloured icon in the state's colour.
- **Statistics as a list.** The numbers under the range chips (queries, response time, malware, adult sites, safe search) are now one list, each with an icon in a circle and the value on the right, instead of a grid of tiles.
- **Settings and other lists.** Grouped rows are now separate rounded blocks with a small gap between them, with large corners on the outside of the group and small ones inside. Row icons sit in a round circle.
- **Switches.** On: the accent with a larger knob carrying a tick. Off: a quiet track with a smaller knob. The knob springs across and grows as it moves.
- **Sheets** use a tone one step above the cards.
- The page margin is a little narrower (16 instead of 20), so cards use more of the width.

## v0.23.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **No more pill around the camera.** The black island at the top of the screen that showed "Protected" and the share blocked is gone; it sat over the status bar icons. The protection state is still on the Overview, and the live countdown notification while protection is paused is unchanged.

## v0.23.1 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New app icon.** A drawn green shield with a tick on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons. It matches the new icons across the Ctrl apps.

## v0.23.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. AdCtrl is the first app with the new **Ctrl Island** design; the other Ctrl apps follow once it has been checked on a phone.

### New

- **A new look: Ctrl Island.** Deep black screens with soft glows in two colours, and the content in rounded glass islands: the Overview's sections, the settings groups, the protection card and the number tiles each sit in a frosted panel with a fine edge and a soft shine along the top.
- **A live island around the camera.** A black pill around the front camera shows what protection is doing right now: "Protected" with the share of queries blocked, "Paused" with the time left, or "Off". The camera stays in the middle of the pill and nothing is drawn over it. It springs open and closed, hides while AdCtrl is locked, and tapping it opens the Overview.
- **A new Overview hero.** The blocked share is now one big number with one decimal (for example 14.2%), with "x of y queries" under it, a chip showing whether protection is on, paused or off, and a small line of blocked queries over the chosen period. It replaces the ring.
- **Live countdown while paused.** When you pause protection for a set time, a notification counts down to the moment it comes back on. On Android 16 it shows as a Live Update, so the time left also appears as a chip in the status bar and on the lock screen. It ends on its own when the pause runs out and disappears as soon as protection is back on. On the lock screen it doesn't show the server's name. You can turn it off under Settings → Appearance → Live countdown; it needs AdCtrl's notifications to be allowed.
- **Reduce transparency.** A new switch under Settings → Appearance swaps the glass for solid dark panels and turns off all blur, for easier reading on any wallpaper and a little less work for the phone.

### Changed

- **Colour from wallpaper is now on by default.** The accent and both glow colours come from your wallpaper; turn it off under Settings → Appearance to keep AdCtrl's own green and cyan.
- **The tab bar is frosted glass.** Lists blur softly as they scroll under the floating tab bar, and the selected tab is a tinted pill in the accent colours instead of a white one.
- **Livelier switches.** Switches show the two accent colours, spring into place and give a light tap of vibration when you flip them.
- **Settings rows** show their icons in the accent colour on a soft tinted tile.
- **Sheets** have rounder top corners and a dark panel that matches the glass.

## v0.22.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.

## v0.22.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.22.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.21.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.

## v0.20.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings → Appearance lets AdCtrl use your wallpaper's colour (Material You) as its accent instead of mint: the Overview ring, the glow, switches and highlights all follow it. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** The Overview sections (attention, top domains and clients, upstreams), the protection row, the number tiles and all settings groups no longer sit in grey boxes: everything is straight on the black (or white) background, separated by spacing and thin lines, like the Pulse previews.
- **Section names line up with their rows.** With the boxes gone, the small grey section names now start at the same edge as the rows under them.

## v0.19.2 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Changed

- **The client filter chip in the Queries tab matches the new look.** When the log is filtered by a client, that chip is now a round white pill (black in light mode), like the other selected chips, instead of a square-cornered mint one.
- **The side rail on tablets and in landscape matches the tab bar.** The selected tab there is now marked white (black in light mode) instead of mint, the same as the floating tab bar on phones.

## v0.19.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **No more thick border around the Overview ring.** The ring's glow was drawn as a translucent band more than twice as wide as the ring, which looked like a heavy outline instead of a glow. It is now a soft blurred copy of the ring underneath, so the ring has a real glow and a clean edge.
- **A subtler ring track.** The empty part of the ring is now a faint groove just lighter than the background (just darker in light mode), so it no longer stands out as a second outline.

## v0.19.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. This is the first Ctrl app with the new look; the others follow once it has been tried.

### Changed

- **A new look: Pulse.** AdCtrl gets a calmer, more modern design, replacing the violet "Signal" look. Dark mode is now pure black with a soft mint glow at the top of every screen; light mode is a soft white with the same glow. Dark or light still follows your phone.
- **The Overview opens on a glowing ring.** The share of queries blocked by your filters is now a big number inside a mint ring that fills to that share, with "x of y queries" and the period underneath, instead of the violet card with small bars. The chart and the other numbers are still further down.
- **Simpler headers.** Each tab now shows "AdCtrl" small and grey above the tab's name, with your profile picture on the right, instead of the "AD/CTRL" wordmark above a very large title. On the Overview the line above the server's name says whether AdGuard Home is online.
- **A floating tab bar.** The tab bar is now a rounded, slightly see-through pill that is only as wide as its tabs, with a soft shadow. The open tab is a white pill (black in light mode) with its name.
- **Rounder controls.** Main buttons are white pills (black in light mode), secondary buttons are grey pills, and switches, chips, the back button and the profile picture are fully round. Cards no longer have an outline.
- **Settings rows have icon tiles.** Icons in settings and other grouped lists now sit in small rounded tiles.
- **A new font.** All text uses Instrument Sans instead of Space Grotesk. Section names are no longer in capitals, and numbers keep the same width so they don't jump when they change. Rules, upstream servers and other code-like text are still shown in JetBrains Mono.

## v0.18.3 (2026-11-25)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Unblocking a blocked query now always adds the allow rule to your custom rules.** Before adding anything, AdCtrl asks AdGuard Home's "check host" whether the domain is blocked, and when the check said it wasn't, AdCtrl answered "… already isn't blocked" and changed nothing. But that check can't see every reason a query in the log was blocked: a tracker hidden behind a CNAME (the name itself is fine, the address it points to is on a blocklist), a rule only for AAAA or HTTPS queries, or a blocked-services schedule that isn't active right now. Unblocking a query that the query log shows as blocked now adds the `@@…$important` allow rule even when the check disagrees. If one of your own custom rules blocks it, that line is still removed first, as before
- **Block works the same way the other way round.** Blocking a query the log shows as let through now adds the block rule even if the check says the domain is already blocked
- **The check uses the query's own type.** Block and Unblock from the query log now check the domain with the type of the query you tapped (A, AAAA, HTTPS, …) instead of always A, so rules for one query type are taken into account

## v0.18.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **A device's pause now really ends while AdCtrl is locked.** With the app lock on and background checks off, your server passwords are sealed with your PIN, so the job that ends a device's pause ("Pause blocking for this device") couldn't sign in once AdCtrl was locked, which is the normal case after closing the app. It gave up after about 2.5 hours and the allow-everything rule stayed, so that device (say, a kid's tablet) stayed unfiltered until you next opened AdCtrl. Now, when you pause a device, AdCtrl keeps a separate copy of that server's password just for this job (see Security below), and the pause ends on time even while AdCtrl is locked.
- **A notification if a device's pause can't be ended.** If ending a pause still fails after the retries (about 2.5 hours, for example because the server can't be reached), AdCtrl now posts a notification "A client pause on … couldn't be ended", saying filtering is still off for that device and to open AdCtrl. On a locked phone it shows no server name. It disappears once the pause is ended.
- **Pausing a second device no longer makes the first pause last longer.** Each new device pause replaced the job that ends pauses with one for its own end time, so pausing your tablet for 1 hour and then the TV for 8 hours kept the tablet unfiltered for 8 hours. The job is now always set for the pause that ends first.
- **A device's pause always gets its end job.** The job that ends the pause is now set up before the pause is written to the server, so leaving the screen at the wrong moment can no longer leave a pause with nothing to end it.
- **"Copy settings" no longer copies a device's pause.** Copying custom rules used to copy an active device pause (its allow-everything rule) to the other server, where nothing would end it, and wiped the other server's own pauses. Device pauses are now left out of the copy, and the other server keeps its own pauses.
- **"Copy settings" can't leave the other server half-changed.** Going back during a copy cancelled it halfway, and because removals were done first, the other server could end up with blocklists, rewrites or clients removed and the replacements not added. The copy now always runs to its end even if you leave the screen, Back is ignored and the back arrow hidden while it runs, and it adds and changes things before it removes anything. A new client that the other server refuses because a client being removed still uses its address is tried once more after the removals.
- **"Pause at a set time" keeps its time around clock changes.** On the day the clocks went forward or back (and the day after, for a daily pause), a pause planned for 21:00 started at 20:00 or 22:00. It now always starts at the time you chose.
- **"Confirm changes" right after opening AdCtrl.** In the first moment after AdCtrl started, a change could go through without the fingerprint or PIN because the setting hadn't been read yet. The setting is now read from storage each time.

### Security

- **The password copy for ending a device's pause.** It is encrypted with its own key in the phone's secure key store (not with your PIN, so the background job can use it while AdCtrl is locked), kept in its own file that is never backed up, used only by the job that ends device pauses, and deleted as soon as no device pause is left on that server, when the server is removed and with "Forgot PIN?". Without the app lock nothing changes: passwords were never sealed then.
- **"Forgot PIN?" now asks for the phone's own screen lock first.** Resetting the app lock removes every server, so it shouldn't be open to anyone who picks up your unlocked phone. After you confirm, AdCtrl asks for the phone's PIN, pattern, password or a fingerprint; only then is the lock reset. Cancelling leaves everything as it was. A phone without a screen lock keeps the old confirmation alone.

## v0.18.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **"Queries in the last 24 hours" reads right in every language.** The note above the Clients list and the queries heading on a client's page put the Overview's period into the sentence as a bare amount ("Queries in the 7 days"); in French and German that didn't read as a sentence. They now say "in the last 7 days" (Dutch "in de laatste 7 dagen", French "sur 7 jours", German "der letzten 7 Tage").
- **Blocked services groups in your language.** The group headings on the Blocked services page (AI, Gambling, Social network, Messenger and the others) came straight from AdGuard Home's English ids, like "Social network" or "Ai". They now use the phone's language; a group AdCtrl doesn't know yet still shows its id.

## v0.18.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **AdCtrl in Dutch, French and German, following the phone's language.** With the phone set to Dutch, French or German, every screen, message, notification and shortcut of AdCtrl is in that language (Belgian Dutch with the informal "je", French with the polite "vous", German with the informal "du"); any other language still gets English. There is no language switch in the app: Android decides, and under Settings > Apps > AdCtrl > Language you can also pick English, Dutch, French or German for AdCtrl alone. AdGuard Home's own names and technical words (DNS, DHCP, upstream, ClientID, DNS-over-HTTPS, TTL, CNAME, the filter rule syntax), units and the app name are not translated, and what the server itself sends (domain names, list and service names, AdGuard Home's error text) stays as AdGuard Home writes it. The translations were written with this release and have not been read on a phone yet: tell me where a word is off.

## v0.17.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Built and checked by CI only: none of this had been run on a phone or against a server when it was written. Every request was checked against AdGuard Home 0.107.79's API description (`openapi/openapi.yaml`), but please try each new screen once.

### New

- **DHCP** (profile picture › DHCP). Shown only when AdGuard Home's own DHCP server is switched on on the server you're connected to; when it's off, or when AdGuard Home has no DHCP server on that system, the entry isn't there. It shows the interface, the address range, gateway and lease time (not changed from the app), the static leases and the leases handed out. You can add a static lease, change its address or name (AdGuard Home 0.107.39 and newer), remove it after a confirmation, and tap a handed-out lease to make it static. MAC address, IPv4 address and hostname are checked before anything is sent. Read-only mode shows everything and changes nothing.
- **Encryption** (profile picture › Encryption): whether encryption is switched on in AdGuard Home, the server name, the HTTPS, DNS-over-TLS and DNS-over-QUIC ports, whether plain DNS is still served, and the certificate: how many days are left (orange under three weeks, red once expired or not valid yet), who it's issued to and by, the names it covers, and AdGuard Home's own checks of the certificate, chain and key. Status only; AdCtrl doesn't read the certificate or key themselves.
- **Copy settings to another server** (profile picture › Servers, with two or more servers): pick the target and what to copy (blocklists and allowlists with the filtering switch and update interval, custom rules, DNS rewrites, blocked services with their pause schedule, the safe browsing / parental control / safe search switches, clients). **Compare** only reads both servers and lists what would be added, removed and changed, with the names of what would be removed. **Copy** asks first, compares once more, and then sends the changes one by one with a counter. A change the target refuses is listed with AdGuard Home's reason and the rest goes on. Never copied: upstream DNS, DHCP, encryption, the access list, query log and statistics settings, and passwords. Read-only servers can't be a target.
- **Export and import settings** (profile picture › Settings › Export and import, and "Import settings from a file" on the first-start screen): saves AdCtrl's own settings (theme, live query log, which notifications and how often, the pause limit) and your servers' names, addresses, usernames and read-only switch to a JSON file, and reads them back on another phone. Passwords, the app lock and its PIN, trusted certificates, the "allow plain HTTP" switch and the push address are never written. Before anything changes, an import shows which servers it would add and which you already have; servers you already have are left exactly as they are, new ones come without a password (enter it under Servers), without a trusted certificate and with plain HTTP off, and hiding in screenshots or recent apps can only be switched on by a file, never off. Whether background checks run is not changed by an import.
- **Pause at a set time** (Overview, under the protection switch): pick a time of day, how long (5 minutes to 8 hours) and whether it's once or every day. AdGuard Home has no schedule for protection, so the phone sends the pause in the background at that time and AdGuard Home switches protection back on by itself when the duration is over. If the phone runs the job late, the pause still ends at the planned time; if it's later than that, the pause is skipped and the row says so. One schedule per server; tap the row to change or remove it. Not offered for read-only servers. With the app lock on it needs background checks to be on (otherwise the password is sealed while AdCtrl is locked), and the dialog says so. With "Confirm changes" on, you confirm when you save the schedule.
- **Temporary pause for one device** (a client's page › Pause): pause blocking for 10 or 30 minutes, 1, 2 or 8 hours. AdCtrl adds the rule from AdGuard Home's documentation that lets everything through for one client (`@@||*^$important,client=…`) to your custom rules, with a comment line holding the end time, and removes both when the time is up; "Tap to block again now" ends it early. Nothing about the pause is stored on the phone: it's visible in the custom rules, and any phone with AdCtrl (or the web interface) can end it. Blocked services, safe browsing and parental control are separate settings and keep working during the pause. If the phone is off or can't reach the server when the pause ends, it's ended as soon as AdCtrl is opened and reaches the server.
- **Statistics drill-down**: tapping a client in the Overview's top clients now opens the query log filtered by that client, like tapping a top domain already did. A new **Open client** chip next to the client filter in the query log opens that client's page.

### Changed

- **AdCtrl can now change a server in the background, but only for the two timed jobs above.** Until now nothing in the background ever changed anything. The background checks for notifications still only read. The timed jobs use their own connection that may send exactly what you set up, skips "Confirm changes" (nobody is there to ask), and still refuses on a read-only server.

### Project

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 401 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.

## v0.16.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** AdCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Changed

- **Live updates of the query log wait while you read older queries.** With live updates on, AdCtrl asked the server for the newest queries every 5 seconds, also while the list was scrolled far down where new rows (which come in at the top) can't be seen. Once the list is scrolled 50 rows or more away from the top, AdCtrl now stops asking; nothing in the list changes while you read. When you scroll back to the very top, the log refreshes right away and live updates carry on, so the queries that came in meanwhile appear then. If 50 or more came in while you were away, the list starts over from the newest 50, exactly as it already did when a whole page of new queries arrived between two updates; scrolling down loads the older ones again. Changing the search, a filter or the server starts live updates again. The pause button, pull to refresh and loading older queries by scrolling work as before.
- **A long live session no longer keeps every query in memory.** The live log used to grow for as long as the Queries tab stayed open: every update added the new queries on top and nothing was ever removed, so hours on a busy network meant tens of thousands of rows held in memory and gone through at every update. A live update now keeps the newest 2,000 rows and lets go of the ones below. Because live updates only run while the list is at or near the top (see above), rows are never removed around the place you are reading: when you scroll far down, updates are paused and everything you loaded stays until you are back at the top. Scrolling down past the 2,000th row loads the older queries from the server again, from exactly where the list was cut, so no query is skipped or shown twice.
- **Newer build tools and libraries; nothing changes in how AdCtrl looks or works.** AdCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: AndroidX Activity 1.10.1 → 1.13.0, Core 1.16.0 → 1.18.0, Lifecycle 2.9.1 → 2.10.0, Navigation 2.9.1 → 2.9.8, DataStore 1.1.7 → 1.3.0, kotlinx.serialization 1.9.0 → 1.13.0 and kotlinx.coroutines 1.10.2 → 1.11.0. No library was added, and CI's Google-free dependency audit still passes.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions AdCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. AdCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

## Project updates (2026-11-20)

Nothing in the app changed.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. No release has been published by the new workflow yet; the next version will be the first.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause, reproduced on DateCtrl: with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before.

## v0.15.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **The saved Overview is now encrypted on the phone.** To show the Overview when your server can't be reached, AdCtrl keeps the last one it fetched per server (`overview/<server id>.json` in the app's private storage). That file holds your most queried domains, most blocked domains and busiest clients, and used to be readable text. It is now encrypted with AES-256-GCM.
- **How the key works.** AdCtrl makes one random 256-bit data key and stores it in `data.key` in its private storage, itself encrypted by a key in the Android Keystore that can't be taken off the phone (in the StrongBox security chip when the phone has one). That Keystore key is separate from the ones that protect your server passwords and the app lock, which are untouched. It needs no fingerprint or PIN. What this protects against: someone reading AdCtrl's files copied off the phone. It works the same with the app lock on or off: the app lock still doesn't add your PIN to this file, and it does not protect against something that controls the running app.
- **Existing files are converted safely.** The first start after updating seals the saved Overviews that are there, in the background: an encrypted copy is written to a temporary file, read back from disk, decrypted and compared with the original, and only then swapped in, in one step. If the app is stopped half-way, the old file is simply still there and the next start tries again. Both the old and the new form are read, now and in later versions.
- **If the key can't be had** (the phone's Keystore doesn't work), nothing changes: AdCtrl keeps saving the Overview the way it did before, unencrypted, and tries again at the next start.
- **If an encrypted Overview can't be opened** (the Keystore key is gone or the file is damaged), AdCtrl deletes that one file and fetches the Overview again the next time the server answers. Nothing else is lost: it only ever held a copy of what your server has. Until then, an unreachable server shows an empty Overview instead of the last known one. An unusable `data.key` is never replaced, so after that the Overview is saved unencrypted, as before this change.
- **Going back to an older version of AdCtrl:** an older version can't read the encrypted file. It shows an empty Overview until the server answers and then saves its own, readable copy again. There is nothing to export first: the saved Overview is only a copy.

### Not encrypted, and why

- **The list of servers** (name, address, user name, last seen version) and **the app's settings** stay in the app's private settings as before. They are read the moment the app starts, to decide which screen to show; encrypting them would mean asking the Keystore on the main thread at every start (which was just removed to make the app start faster) or showing a wrong "no server yet" screen while the key loads. Server passwords were already encrypted and are unchanged, as are the app lock's own files.
- **What the background checks last saw** (`notify/<server id>.json`: which problems were already notified, how long protection has been off, the newest version notified, when the last check ran) stays a plain file. It holds no domains, clients or queries, and losing it would repeat notifications you already had.
- **The ntfy push address and the push registration** stay as they are: the push receiver reads them the moment a push arrives.
- AdCtrl keeps nothing else on the phone: the query log, the client list, filters and rules are read from your server each time and only held in memory.

### Changed

- The saved Overview is now written to a temporary file and swapped in, so a crash or power cut while saving can't leave half a file.

## v0.14.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The home screen widget is gone.** The **AdGuard protection** widget (protection on, paused or off, and the last 24 hours) has been removed from AdCtrl, together with its background refresh. If you had it on your home screen, Android shows an empty or "can't load" box in its place after updating: remove that box by hand. AdCtrl cancels the widget's leftover refresh job and deletes the small file with the widget's last numbers the next time you open the app.
- **The Quick Settings tile is gone.** The **AdGuard** tile for pausing and resuming protection has been removed. Pause from the Overview, or with the **Pause protection** app shortcut (long-press the AdCtrl icon), which opens the pause menu. App shortcuts are unchanged.
- **Settings › Quick Settings tile is gone** with it: "Tapping the tile pauses for" and "Pause all servers" only applied to the tile. Pausing on all servers from the Overview works as before.
- AdCtrl no longer opens from a long-press on a Quick Settings tile, and the texts under **App lock** no longer mention the tile and the widget.

### Changed

- **Faster start with a pinned certificate or a plain-HTTP server.** The connection setup for a server with a self-signed certificate you trusted (and the private-addresses-only setup for a plain-HTTP server) used to be made on the main thread while the app was starting, twice. It's now made once, on a background thread, with the first request.
- **One connection object at start instead of two.** AdCtrl made the active server's connection twice while starting; it now makes it once.
- **The Clients list redraws more cheaply.** The list was filtered and sorted again with every redraw of the screen; now only when the clients, the search or the filter change.

### Privacy

- The widget's saved numbers (protection state and the last 24 hours' query counts) are no longer kept on the phone, since the widget is gone.

## v0.13.1 (2026-11-20)

### Changed

- **The app icon matches the other Ctrl apps.** AdCtrl's icon was drawn in a darker set of greys than the rest of the series: a near-black background, a darker keycap and a front bar you could hardly see. It now uses the same background, keycap and bar colours as the other Ctrl apps, so the icons look like one family side by side. The purple symbol and the themed (monochrome) icon are unchanged.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v0.13.0 (2026-11-13)

Block or allow any domain straight from the query log, with Undo, and a Quick Settings tile that asks how long to pause and follows the countdown live.

### New

- **Block or allow from the query log:** a query's details now always offer both **Block this domain** and **Allow this domain**, plus **Block for this client only** and **Allow for this client only** when the query shows which device asked. The dialog shows the exact rule before anything is saved (for example `||example.com^`, or `@@||example.com^$important` to allow), and you still choose how much it covers: only that name, it and its subdomains, or the whole domain.
- **Opposite rules found and offered for removal:** when one of your own custom rules does the opposite (an allow rule when you block, or a block rule when you allow), the dialog lists it with **Remove this rule** switched on. Switch it off to keep it; the dialog then says what that means.
- **Undo:** after blocking or allowing, the message has an **Undo** button that puts your custom rules back exactly as they were (on every server that was changed), keeping any other edits made since.
- **Pause from the tile for 1 minute, 10 minutes, 1 hour or until you turn it back on:** tapping the AdGuard tile while protection is on now asks how long. You can still set a fixed duration under Settings › Quick Settings tile. Tapping it while paused or off turns protection back on.
- **The tile follows the state live:** while the Quick Settings panel is open, the tile shows protection on, paused (with the time left, counting down) or off, updates the moment you change it in AdCtrl, asks your server again every 15 seconds and lights up again when a pause ends.
- **The tile works with the app lock on:** as long as background checks are on (so your server password isn't sealed with your app PIN), the tile shows the state and can pause or resume while AdCtrl is locked. It never shows the server's name then, and every change from the tile needs your phone unlocked first. With background checks off, it still says AdCtrl is locked and opens it, because nothing can sign in without your PIN. With **Confirm changes** on, a tap opens AdCtrl's pause menu.

### Changed

- **Unblock is now called Allow** in the query details, Check host and the block dialog, to match AdGuard Home's allow rules.
- **International domain names** are written into rules in their punycode form (münchen.de becomes `xn--mnchen-3ya.de`), the way AdGuard Home matches them, and a wildcard name such as `*.example.com` becomes a rule for the domain and its subdomains. Names that contain rule characters can't be turned into a rule by mistake; AdCtrl points you to the custom rules editor instead.
- **Pausing on older AdGuard Home versions:** a server without the timed pause turns protection off and on the old way, and AdCtrl says so if you pick a set time there instead of quietly leaving protection off.
## v0.12.10 (2026-11-13)

A security and privacy check-up. Nothing works differently, and you don't need to sign in again.

### Security

- **Server passwords in the phone's security chip:** on phones with StrongBox (a separate security chip, such as Titan M on Pixels), the key that encrypts your saved server passwords is now made inside that chip, and falls back to the normal Android Keystore on phones without one. This applies when the key is first made (a new install, or after clearing AdCtrl's data); passwords you already saved stay encrypted with the key they have, so nothing changes for you.
- **Checked build tools:** the build now also checks the SHA-256 of the Gradle build tool it downloads, as it already did for every library.

### Performance

- Reading a saved password no longer opens the Android Keystore again each time, so background checks and the widget start their requests a little sooner.

## v0.12.9 (2026-11-12)

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters AdCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.

## v0.12.8 (2026-11-05)

AdCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so AdCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v0.12.7 (2026-11-05)

Password managers work on the server setup screen again.

### Fixed

- Password managers can fill the server setup screen (address, username and password) again. 0.12.6 hid it, the push notifications screen and "can't be undone" confirmations from every app that reads the screen through accessibility, which also blocked password managers that fill that way; now only the lock screen, the PIN screens, "Confirm changes" and "Forgot PIN?" are hidden from them. Other apps' floating windows are still kept off those screens, and screen readers such as TalkBack keep working everywhere.

## v0.12.6 (2026-11-05)

More protection for the PIN screens and confirmations, and a way to check that a download really comes from this repo. Nothing works differently in day-to-day use.

### Security

- **No floating windows over the PIN screen:** while the lock screen, a PIN screen, "Confirm changes", "Forgot PIN?" or another confirmation is open, other apps' floating windows (chat heads, overlays) are hidden, so they can't cover or imitate it. They come back as soon as the screen closes and keep working everywhere else in AdCtrl. This uses Android's "hide overlay windows" permission, which is granted at install without a prompt.
- **PIN and password screens hidden from accessibility misuse (Android 14+):** the same screens, and server setup where you type the password, are hidden from apps that use accessibility access to read the screen. Real accessibility tools such as TalkBack keep working.
- **Stricter about other apps' requests (Android 16+):** AdCtrl now only accepts requests from other apps that match what it declares, such as the launcher, the launcher shortcuts, the Quick Settings tile and ntfy. The shortcuts (Pause, Queries, Search, Blocked) are declared so they keep working.
- **Every library checked:** the build now refuses any library or build plugin whose SHA-256 doesn't match the one recorded in the repo.

### Project

- **Check a download:** this is the first release with GitHub build provenance. The release notes end with the APK's SHA-256, and `gh attestation verify AdCtrl-v0.12.6.apk -R VoidedKN0X/AdCtrl` proves the APK was built by this repo's workflow from the tagged commit. The README explains both, next to the signing-certificate fingerprint.

## Project updates (2026-11-05)

No app changes in this push, so no new version.

### Project

- **Proof of where each APK comes from:** from the next release on, the build workflow attests every APK with GitHub's build provenance (signed through Sigstore), and the release notes end with the APK's SHA-256. `gh attestation verify AdCtrl-vX.Y.Z.apk -R VoidedKN0X/AdCtrl` then proves an APK was built by this repo's workflow from the tagged commit.
- **Workflow audit:** a new zizmor workflow checks the GitHub Actions workflows for security problems whenever they change. zizmor itself is installed pinned to one version with its SHA-256.
- **Least privilege in CI:** every workflow now starts with no permissions, and each job asks only for what it needs. Only the release job can write, and it alone gets the permissions to sign the build provenance.
- **CodeQL:** a new workflow scans the app's code for security problems every week and when the app changes. Results go to the repo's Security tab; it never blocks a release.
- **Dependency verification:** a new workflow writes `gradle/verification-metadata.xml`, the SHA-256 of every library and Gradle plugin the build downloads, so the build can refuse anything that doesn't match. CLAUDE.md explains how to update it when a dependency changes.

## v0.12.5 (2026-11-05)

Plain HTTP now works over Tailscale, and the widget and Quick Settings tile give nothing away while AdCtrl is locked.

### Fixed

- **Plain HTTP over Tailscale**: AdCtrl only allowed plain `http://` for private addresses like `192.168.x.x` and names like `adguard.lan`, so a server reached over Tailscale was refused even with the server's HTTP switch on. Tailscale addresses (`100.64.0.0` to `100.127.255.255`, and `fd7a:115c:a1e0::` addresses) and Tailscale MagicDNS names ending in `.ts.net` now count as your own network too. A `.ts.net` name must still point to a Tailscale or private address, HTTP still has to be switched on per server after the warning, and plain HTTP to public addresses is still refused.

### Security

- **Widget hidden while locked**: the home screen widget only hid your server while your passwords were sealed with the app lock. With background checks on (which keep the passwords unsealed so they can sign in), it kept showing the server name, protection state and query counts even while AdCtrl was locked. It now says "AdCtrl is locked" whenever AdCtrl is locked, like the Quick Settings tile.
- **Quick Settings tile doesn't name the server while locked**: with more than one server, the locked tile still used the server's name as its label, and could show the last known protection state. While AdCtrl is locked it now shows the generic "AdGuard" label and only says AdCtrl is locked.
- **One less way in for other apps**: removed a component from AndroidX's profile installer that let other apps on the phone ask AdCtrl to rewrite its app-start performance profile. AdCtrl never needed it; start-up works as before.

### Project

- README and PRIVACY.md: plain HTTP is described as working on local addresses and over Tailscale, and the widget and tile are described as hidden whenever AdCtrl is locked.

## v0.12.4 (2026-11-05)

A privacy and security check-up: one permission fewer, and a clearer list of what AdCtrl may do and where it connects.

### Privacy

- **One permission fewer**: AdCtrl no longer has the "run foreground service" permission. Android's background work library added it for long jobs that show a notification, but AdCtrl's background checks and widget refreshes are short jobs that never need it, so it's gone, together with the library's unused foreground service. Notifications, the widget and push through ntfy work exactly as before.
- **Fewer log messages**: release builds now strip debug and info log messages from the libraries AdCtrl uses as well (AdCtrl itself writes nothing to the system log).

### Project

- README: the permissions table now lists every permission the app has, with what each one is for (including the ones Android's background work library adds), and the Privacy section lists everything AdCtrl connects to. It also explains why the well-known blocklist addresses (`adguardteam.github.io`) and the example upstream servers aren't contacted by your phone.
- README: the Ctrl series list now shows all 28 apps, with CallCtrl, ClockCtrl, ContactCtrl, DateCtrl, LijnCtrl, MailCtrl, RecorderCtrl and TextCtrl added.
- PRIVACY.md: the closing paragraph about permissions is up to date and links to the full list.
- The build now checks that the Gradle wrapper in the repo is an official Gradle release before building, and `.gitignore` also keeps `google-services.json` out of the repo.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## v0.12.3 (2026-11-02)

Security fixes for the app lock with the Quick Settings tile and the widget, and a more beginner-friendly project page.

### Security

- **Quick Settings tile and widget respect the lock timeout**: with the app lock set to lock again after 1, 5 or 15 minutes or 1 hour, AdCtrl only noticed the time had run out once you opened it again. Until then, the Quick Settings tile could still pause or resume protection and the widget kept showing your server, even long after the timeout. Both now check the timeout first: once it has run out, AdCtrl locks straight away, the tile says AdCtrl is locked and opens the lock screen, and the widget only says AdCtrl is locked (while your passwords are sealed).
- **Push address kept out of screenshots**: while the Notifications page shows your ntfy push address (which works like a password), the page is kept out of screenshots, screen recordings and the recent apps preview, whatever **Hide in screenshots** is set to.

### Project

- New **SECURITY.md**: how to report a security problem privately, what counts, and the release key's fingerprint.
- New issue forms for bug reports and feature requests, with a reminder to remove addresses, passwords and personal info; security problems go to a private report instead.
- README: clearer install steps (which file to tap under **Assets**), a new **Is it safe to install?** section with the signing key fingerprint and what each permission is for, a **How AdCtrl is made** section, the full Ctrl series list, and a security line under Support. The empty Screenshots section is gone.

## v0.12.2 (2026-11-02)

### Fixed

- **Bottom sheets no longer show a stray grey box/outline**: every sheet that slides up from the bottom (the pause menu, choice lists in Settings, the query details, adding or editing a blocklist, a DNS rewrite or a client, a client's blocked services and upstreams, and the blocked services schedule) drew its thin grey border in the wrong place: a grey rectangle cut across the sheet partway down, often through the first row, and a rounded outline showed near the top of the screen. Sheets now have no border at all, just the card colour with rounded top corners; the dimmed background already sets them apart. Dialogs keep their border, which was always drawn correctly.

## v0.12.1 (2026-10-25)

### Fixed

- **No crash when closing AdCtrl with a dialog or sheet open**: closing the app, pressing Back on the first screen or swiping it away from recent apps while a dialog or bottom sheet was open (or while the app lock was locking straight away) could crash AdCtrl on some phones, Samsung ones among them. Dialogs and sheets are no longer opened on a screen that is being closed, and the fingerprint prompt isn't asked for while AdCtrl is closing (it's offered again next time).
- **Dialogs and sheets stay under the lock**: an open dialog or bottom sheet (a rule, a client, a schedule, a confirmation) could stay on top of the lock screen or the **Confirm changes** screen, readable and usable, and in the way of the PIN pad. They're now hidden while AdCtrl is locked or asking to confirm a change, and come back as they were afterwards.
- **No crash from background work**: a failure in work AdCtrl finishes after you leave a screen (saving a setting, refreshing after a change, a push from ntfy starting a check) no longer crashes the app; that one step just doesn't happen.
- **Quick Settings tile**: a tap that failed in an unexpected way no longer leaves the tile stuck on "Working…" or crashes it.
- **Home screen widget**: a launcher that refuses a widget update while AdCtrl locks or closes can no longer crash the app.
- **Query log and statistics**: a retention period set on the server that isn't a whole number of hours (in AdGuard Home's config file, say) and reads like one of the choices ("1 day") no longer appears twice in the list or crashes the picker.

### Security

- WorkManager's debugging receiver, which AdCtrl never uses, is left out of the app.

### Changed

- Internal cleanup: removed unused code and resources.

## v0.12.0 (2026-10-25)

### New

- **Push through ntfy (UnifiedPush)**: tap your profile picture › **Settings › Notifications › Check when ntfy pushes** (off by default). AdCtrl registers with the ntfy app only (no push library, nothing Google) and shows its **Push address**; tap it to copy (copied as sensitive, so it stays out of clipboard previews and keyboard history). AdGuard Home can't send anything itself, so a push is a wake-up call: whatever posts to the address makes AdCtrl run its background check right away (protection off, paused too long, server unreachable, filter lists not updating, AdGuard Home updates) and post the same notifications as always. What the message says is ignored and never shown. The check runs at most once a minute however often something posts, only reads from your servers, and needs **Check in the background** on, whose regular checks stay the fallback. The page explains when ntfy isn't installed (with an Install ntfy button), while it waits for ntfy, when ntfy refused the registration (with Retry), when ntfy's server is temporarily unreachable, and when **Check in the background** is off. A **ntfy is battery-restricted** row under Battery opens ntfy's app info when Android may cut its connection. AdCtrl registers again at every start (same address), and turning push off removes the registration from ntfy so the old address stops working.
- **Upstream DNS** page (profile picture › **Upstream DNS**): view and edit the server's upstream DNS servers, fallback DNS servers, bootstrap DNS servers and private reverse DNS servers (one per line, `#` comments and `[/domain/]` lines kept as AdGuard Home has them), the upstream mode (load balancing, parallel requests, fastest IP address), **Use private reverse DNS resolvers**, and the DNS cache (on or off, size in bytes, minimum and maximum TTL, optimistic caching). It shows AdGuard Home's default private reverse DNS servers, and says so when the upstreams come from a file on the server.
  - **Checks before sending**: every server line is checked (known schemes `udp`, `tcp`, `tls`, `https`, `quic`, `h3`, `sdns`, plain addresses with an optional port, `[/domain/]` lines for upstream, fallback and private reverse DNS), the first bad line is named, the upstream list can't be empty, the cache needs a size above 0 when it's on, TTLs must be whole numbers and the minimum can't be above the maximum. Comments in bootstrap servers are only allowed from AdGuard Home v0.107.79, as AdGuard Home requires.
  - **Test upstreams**: asks AdGuard Home (POST /control/test_upstream_dns) to try the servers as typed, before saving, and lists each one with **Works** or AdGuard Home's error. Testing changes nothing, so it also works in read-only mode and doesn't ask for **Confirm changes**.
  - **Save changes** asks first ("Apply DNS settings?"), because AdGuard Home restarts its DNS server, then sends only the fields on this page (POST /control/dns_config), so blocking mode, rate limits and every other DNS setting stay as they are. Load balancing is sent as `load_balance`, or as the empty string AdGuard Home used before v0.107.44; before v0.107.64 the cache is turned off with a size of 0, as those versions expect. After saving, the page and the Overview's upstreams and cache reload.
- **Query log and statistics** page (profile picture › **Query log and statistics**): turn the query log and statistics on or off, choose how long they're kept (6 hours, 1, 7, 30 or 90 days for the query log; 1, 7, 30 or 90 days for statistics, plus the server's own value when it's set to something else), and **Anonymise client IP addresses**. Changes apply at once (PUT /control/querylog/config/update and /control/stats/config/update); AdCtrl reads the current configuration first and sends it back with only that field changed, so the ignored domains stay exactly as they are.
- **Clear query log** and **Reset statistics** on the same page (POST /control/querylog_clear and /control/stats_reset), each behind a confirmation that names the server and says it can't be undone. The Queries tab and the Overview reload afterwards.
- Both pages follow the selected server, respect **read-only mode** (you can look, and test upstreams, but nothing can be changed) and **Confirm changes**, and use the Ctrl / Signal look in dark and light mode.

### Changed

- The Notifications page's introduction and the Settings row mention push through ntfy.
- README: new feature lines, an **Upstream DNS, query log and statistics** section, and a **Push through ntfy** section with a one-line OpenWrt cron job (`uclient-fetch` or `curl`) and an optional hotplug script that pushes when the WAN connection comes back. PRIVACY.md describes push.

### Removed

- The unused `TabPlaceholder` component and its two strings (dead code since every tab was built).

## v0.11.0 (2026-10-25)

### New

- **Light mode that follows the device theme**: AdCtrl is now dark when your phone is in dark mode and light ("Signal Light") when it's in light mode, and switches by itself as soon as you change it (also with a scheduled or sunset dark mode). There's no setting for it in the app, and it still doesn't use your wallpaper (Material You) colours.
- **Signal Light colours**: an off-white background (#F5F5F1), white cards and sheets with light grey borders, near-black text (#0B0B0D) and grey secondary text (#5C5C64).
- **Same accent in both**: the hero card, main buttons, the selected tab, switches that are on and the PIN cells are filled with the same lilac (#B48CFF) with dark text on top in both modes. Where the accent is text or an icon on a light background (the slash in "AD/CTRL", status words, the selected Filters section, text buttons, links, the focused text field border and cursor, the fingerprint key, the "protection on" shield, chart lines for blocked queries), it uses a deeper violet (#6A3BDB) so it stays readable; in dark mode it stays #B48CFF.

### Changed

- **Status and navigation bars** match the theme: the background colour behind them, with light icons in dark mode and dark icons in light mode. The screen shown while AdCtrl starts also follows the theme, so there's no dark flash in light mode.
- **Every screen works in both modes**: Overview (hero card, protection card, metric cards, top lists, server info), Queries (rows, filters, the query details sheet, Check host), Filters (lists, the rules editor, services, rewrites, protection), Clients, your profile page, Settings, Notifications, Servers, server setup, all dialogs and bottom sheets, and the lock, PIN and Confirm changes screens.
- **Switches in light mode**: off is a light grey track with a grey knob; on is the accent with a dark knob, as in dark mode.
- **Progress bars in light mode**: a light grey track with a near-black bar (the accent for the top entry of each top list).
- **Lock screen in light mode**: white keys with a thin grey border, light grey borders on the empty PIN cells, and the accent fingerprint key in the deeper violet.
- **Floating tab bar in light mode**: white at 92 % with a thin grey border; the selected tab is still the accent block.
- **Errors and warnings** use a darker red (#D93636) and amber in light mode so they're readable on white.
- **Home screen widget** follows the phone's dark mode too: white card with dark text in light mode, the dark card as before in dark mode. The status icon colours switch with it.
- **Notifications** now have the accent colour on their icon, in the shade that fits the phone's theme.
- The launcher icon stays as it is (dark) in both modes.

## v0.10.0 (2026-10-25)

AdCtrl has a new look: "Ctrl / Signal", the design every Ctrl app is moving to. It's dark and high-contrast, with one lilac accent (#B48CFF). It only changes how AdCtrl looks: every screen, feature, setting and shortcut works the same as before.

### Changed

- **Dark only**: AdCtrl now always uses the near-black Ctrl / Signal colours (#08080A background, #141417 cards, off-white #F4F4F2 text, muted grey #A3A3AB for secondary text). The status and navigation bars use the same background, with light icons, edge to edge.
- **New fonts**: Space Grotesk for all text and headings, and JetBrains Mono for numbers, times, addresses, section labels and the wordmark. Both are bundled in the app (nothing is downloaded) and are free fonts under the SIL Open Font License. They replace Manrope.
- **New top of every tab**: an "AD/CTRL" wordmark (the slash in the accent) on the left and your profile picture on the right, as a rounded square with the first letter of the server's name. A small accent square on its corner shows you're connected. Tapping it still opens your profile, servers and settings.
- **Overview**: the server's name is shown big at the top, with "ADGUARD HOME · ONLINE" (or OFFLINE in red) above it and the AdGuard Home version below.
- **Blocked share as the hero card**: the first card on the Overview is an accent-coloured card with the share of queries blocked by filters as one giant number, how many queries that is, and a bar chart of the last 24 hours (or days, depending on the period you picked). Each bar is the queries in that hour or day, and the dark part at its foot is what was blocked.
- **Protection card**: shows "PROTECTION" with a mono ON / PAUSED / OFF / WAITING status and a square status dot, and the big protection switch is the new Ctrl switch. Switching off still opens the pause menu first; Resume now and Change still appear while paused or off.
- **Numbers as metric cards**: DNS queries, average processing time, malware and phishing, adult websites and safe search are separate cards, each with a mono label and a large number.
- **Top lists**: every entry has its rank in mono (01, 02 …), the count in mono, and a 6dp bar; the top entry's bar is in the accent.
- **Query log**: each row starts with the time in mono, then the domain; what happened is a mono status line in its colour, and the type, client, response time and upstream are on a mono line below. A square dot in the status colour sits on the right. Rows are separated by thin dividers.
- **Floating tab bar**: a dark bar with rounded corners floating above the bottom of the screen. The selected tab is an accent block with its icon and name; the others show only their icon. Screens leave room at the bottom so nothing is hidden behind it. The frosted-glass effect is gone, which also removes the haze blur library from the app.
- **Switches**: every switch in the app is the new Ctrl switch, a rounded rectangle with a square knob: accent with a dark knob when on, grey when off. TalkBack still reads them as switches.
- **Buttons**: main buttons (Save, Connect, Support) are accent-filled with dark text and 56dp tall; secondary buttons (Resume now, Block, Unblock, Check host, Clear) are dark with a thin border. Text buttons have rounded-square corners.
- **Text fields**: dark fields with a thin border and rounded corners; the border and cursor turn accent while you type.
- **Cards and settings groups**: dark cards with a thin border and 22dp corners. Group titles ("PRIVACY AND SECURITY", "NOTIFICATIONS", "BLOCKLISTS" …) are small mono capitals. Rows inside a group are separated by dividers, and their icons are plain outlined icons instead of tinted circles.
- **Dialogs and bottom sheets**: dark, with a thin border and 26dp corners.
- **Filters tab**: the section tabs (Lists, Rules, Services, Rewrites, Protection) use an accent indicator under the selected one; blocked services are rounded tiles.
- **Clients**: client pictures are rounded squares instead of circles; on a client's page the picture is an accent square.
- **App lock**: new lock screen with an accent lock badge, "VKNXWORKS · CTRL", a big "Locked" title, square PIN cells (filled in the accent as you type) and a 3-column keypad of rounded keys with mono digits. The fingerprint key sits left of 0, outlined in the accent; the delete key sits right of 0. When your PIN length needs an OK, the OK key takes the fingerprint key's place while you type. How the lock works is unchanged: same PIN, same fingerprint, same timeouts, "Forgot PIN?" and Confirm changes.
- **Profile page (tap your profile picture)**: the server is shown as an accent square with its letter, its name and its address in mono. **Support AdCtrl** is now an accent button at the bottom, above a "GOOGLE-FREE · TELEMETRY-FREE · ARM64" line and the version. The Settings row uses a sliders icon instead of a gear.
- **Server setup**: the first-start screen shows the wordmark and an accent shield badge.
- **Home screen widget**: always dark with the Ctrl / Signal colours (no longer follows the wallpaper colours) and a thin border; "protection on" is shown in the accent.
- **Launcher icon and app shortcuts**: same shapes as before, recoloured from green to the new accent on the darker background.
- **Charts**: lines are off-white for all queries and accent for blocked ones.
- Icons across the app use the outlined style.

### Removed

- **Theme and Use wallpaper colours** (Settings › Appearance): Ctrl / Signal is dark only and doesn't use wallpaper (Material You) colours, so the Appearance group is gone. If you had picked Light, Follow system or Pure black, or turned wallpaper colours on, AdCtrl now uses the dark Ctrl / Signal look anyway; your other settings are untouched.

## v0.9.4 (2026-10-22)

### Fixed

- **AdCtrl now really asks to show notifications**: on Android 13 and later an app can only show notifications after you allow it, and AdCtrl only asked when you turned **Check in the background** on. If that question was missed or answered with no, the background checks kept running but every alert (protection off, paused too long, server unreachable, failing lists, updates) was silently dropped. With background checks on, AdCtrl now asks once by itself as soon as it's unlocked, and never again after that, so it doesn't nag on every start.
- **Allow notifications always does something**: once you'd said no twice, Android stops showing its question, and the **Allow notifications** button on the Notifications screen did nothing at all. It now opens AdCtrl's notification settings in Android when the question can't be shown any more (and when notifications are turned off there), and the app lock doesn't lock you out when you come back.

### Changed

- **Notification switches show the truth**: while notifications are blocked, **Check in the background** and the **What to notify about** switches show as off, because nothing can reach you, and the red banner at the top explains why. Turning any of them on asks for the permission (or opens Android's settings when it can't ask any more). As soon as you allow notifications, in the dialog or in Android's settings, the switches show your saved choices again; you don't have to set anything twice.
- **Settings shows when notifications are blocked**: the **Notifications** row in Settings reads "Notifications are blocked: tap to allow them" while background checks are on but AdCtrl can't show notifications.

## v0.9.3 (2026-10-21)

### Fixed

- **Fingerprint unlock works again after you leave the app**: once you'd left AdCtrl with the back gesture or by swiping home, the lock screen no longer asked for your fingerprint when you came back, and tapping **Use fingerprint** did nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while AdCtrl was still coming back on screen, and the phone dropped it without answering, which left AdCtrl waiting for an answer that never came. Now the prompt only opens once AdCtrl is fully back on screen, a prompt that never answered can't block the next one, and the lock screen offers your fingerprint again every time you come back to it, not just the first time after it locked.
- **Confirm changes asks for your fingerprint again after you leave the app**: the same fix applies to the **Confirm changes** screen. If you leave AdCtrl while it's asking and come back, it offers your fingerprint again, and **Use fingerprint** always works.

## v0.9.2 (2026-10-21)

### Security

- **Your server passwords are never saved without the app lock's seal**: if AdCtrl had to save a server's password while it was locked (with the app lock on and background checks off), it saved it encrypted with the Android Keystore only, because the PIN's key wasn't in memory. It now keeps what's stored instead and saves new passwords only while unlocked, like ProxCtrl and TrueCtrl.

## v0.9.1 (2026-10-21)

### Fixed

- **Fingerprint unlock works again**: AdCtrl didn't ask Android for permission to use the fingerprint sensor, so the phone always answered that no fingerprint was available and **Unlock with fingerprint** in the app lock settings could never be turned on. AdCtrl now has that permission, so you can turn fingerprint unlock on (strong biometrics only, as before). The PIN keeps working as it did.

### Security

- **Your server passwords are always sealed with the app lock**: if AdCtrl was stopped in the split second between setting up the app lock and encrypting your server passwords with the PIN, they could stay encrypted with the Android Keystore only. AdCtrl now checks every time you unlock and seals anything that was missed.

## v0.9.0 (2026-10-21)

AdCtrl is no longer in early development: the widget, app shortcuts and notifications are here, so everything that was planned is in the app.

### New

- **Home screen widget "AdGuard protection"**: shows whether protection is on, paused (with a live countdown until it comes back on) or off on the server you have selected, plus the DNS queries and the share blocked by filters in the last 24 hours. Tap it to open AdCtrl. It updates when you use the app, with every background check, when a pause runs out and at least every 30 minutes, and it never changes anything itself. With more than one server it shows the server's name. When the server can't be reached it says so and how old the numbers are
- **App shortcuts** (long-press the AdCtrl icon): **Pause protection** opens the Overview's pause menu (nothing changes until you pick how long, and **Confirm changes** still asks when it's on), **Query log** opens the Queries tab, **Search the query log** opens it with the cursor in the search field, and **Blocked queries** opens it showing only blocked queries. With the app lock on, AdCtrl asks for your PIN before any of them does anything
- **Notifications** (tap your profile picture › **Settings › Notifications**): AdGuard Home can't send notifications itself, so AdCtrl checks your servers in the background every 15, 30, 60 or 120 minutes once you turn on **Check in the background** (off until you do). The checks only read from your own servers. Each kind can be switched on or off:
  - **Protection turned off** (on by default): protection, or filtering in AdGuard Home's settings, is off until someone turns it back on
  - **Paused longer than expected** (on by default): protection has been paused or off for longer than the time you choose under **Expect protection back within** (15 minutes to 8 hours, 1 hour by default), or a pause was set for longer than that
  - **Server unreachable** (on by default): two checks in a row couldn't reach AdGuard Home, or it refused the username and password
  - **Filter lists not updating** (off by default): enabled blocklists or allowlists with no rules, or that haven't updated for much longer than their update interval
  - **AdGuard Home updates** (off by default): once for each new version
- A notification goes away by itself once its problem is gone (protection back on, server reachable again). On the lock screen, notifications only say that something on your AdGuard Home needs a look, without server names or details. The Notifications page also shows when each server was last checked, has a **Check now** button and helps you let AdCtrl run in the background on ColorOS and similar phones
- Notifications have their own channels (**Protection off**, **Warnings**, **Updates**), so you can set the sound and importance of each in Android's settings

### Changed

- **App lock and background checks:** with background checks on, they have to sign in while AdCtrl is locked, so your server passwords are then only encrypted with the Android Keystore (as without the app lock) and the widget keeps showing your server. With them off, the passwords stay sealed with your PIN as before, and the widget only says "AdCtrl is locked". **Settings › Privacy and security** explains which one applies
- **The Quick Settings tile still only opens AdCtrl while it's locked**, whatever the background checks do
- **Use wallpaper colours** is the new name of the Dynamic colour switch, with "Replaces the default colours with ones from your wallpaper" underneath, the same wording as in every Ctrl app
- All text is now in one place, ready for translations: the last few bits (the "ms" unit, the local time zone name, and the error shown when a certificate can't be read during setup) moved there too
- **README**: the "Early development" notice and the Planned list are gone, and there's a new section on the widget, shortcuts and notifications. **PRIVACY.md** covers what the background checks and the widget keep on the phone

### Fixed

- Setting up a server with an unreadable certificate showed a raw technical error; it now shows the same clear message as other connection problems
- A failed fingerprint prompt could show a technical error message instead of "Couldn't unlock with your fingerprint"

## v0.8.3 (2026-10-21)

### Changed

- **The page behind your profile picture is now called You**, the same name as in every Ctrl app (before: "Account"). It still holds your servers, read-only mode, **Settings** and **About**, and the profile picture at the top right of every tab is still the only way into Settings.
- **The profile picture's placeholder** is now the same person picture as in the other Ctrl apps, instead of AdCtrl's shield. It shows when the server's name doesn't start with a letter; otherwise you still see the name's first letter.
- **README**: the paths to your servers, the app lock and Support now say "tap your profile picture › …" and name the **You** page.

## v0.8.2 (2026-10-21)

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in Settings › Privacy and security, both off by default, the same in every Ctrl app. **Hide in screenshots** keeps AdCtrl out of screenshots and screen recordings (and blanks its preview in recent apps); **Hide in recent apps** only shows a blank card in the recent apps view, so screenshots still work. Until now one switch did both and was on by default. If you had it on and ever changed a setting, both new switches start on; otherwise both start off, so screenshots of AdCtrl work and recent apps shows its preview until you turn them on
- **Always protected, whatever the switches say:** server setup (where your password is typed), the lock screen and the PIN screens are never in screenshots or screen recordings, and with the app lock on the recent apps view always shows a blank card
- **README** and **PRIVACY.md** describe the two switches

## v0.8.1 (2026-10-21)

### Changed

- **Settings are in the same order as in the other Ctrl apps**: Appearance, then Privacy and security, then the Quick Settings tile
- **README**: the App lock section now uses the same wording as the other Ctrl apps

### Security

- **The lock screen and the PIN screens are always kept out of screenshots, screen recordings and the recent apps view**, even with **Hide in screenshots and recent apps** turned off

## v0.8.0 (2026-10-21)

The app lock: the same one as in every other Ctrl app, with its own PIN, optional fingerprint unlock and your server passwords sealed while AdCtrl is locked.

### New

- **App lock** (**Account › Settings › Privacy and security › App lock**, off until you turn it on). AdCtrl asks for its own app PIN when you open it. The PIN needs at least 6 digits and is separate from your phone's; very obvious ones like 111111 or 123456 are refused. You choose it twice when turning the lock on
- **Unlock with fingerprint** (optional): only strong biometrics such as your fingerprint, not face unlock that only uses the camera, which a photo can sometimes fool. The PIN is still needed after the phone restarts and at least every 72 hours, the same as Android does for your screen lock
- **Lock again**: as soon as you leave the app (the default), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts. Opening a link in your browser from the Account page doesn't count as leaving, unless you stay away longer than 5 minutes
- **Confirm changes** (optional, with the app lock on): AdCtrl asks for your fingerprint or app PIN before anything that changes a server, such as pausing protection, blocking or unblocking a domain, editing rules, lists, blocked services, rewrites or clients. One confirmation covers the next minute. Cancelling sends nothing
- **Change app PIN** asks for your current PIN first, and turning the app lock off asks for the PIN too
- **Forgot PIN?** on the lock screen removes your servers and their passwords, and the statistics kept on the phone, so you can add them again. Nothing changes on your AdGuard Home servers

### Changed

- **Settings › Privacy** is now **Privacy and security**, with the app lock rows first and **Hide content in screenshots & recents** renamed to **Hide in screenshots and recent apps** (still on by default), the same as in the other Ctrl apps
- **Quick Settings tile with the app lock on:** while AdCtrl is locked, the tile shows "AdCtrl is locked · tap to open" and a tap opens AdCtrl's lock screen instead of pausing protection, so nobody can pause it without your PIN. With **Confirm changes** on, a tap always opens AdCtrl, because the tile itself can't ask for your fingerprint or PIN. With the lock unlocked (for example with "Lock again" after 15 minutes), the tile works as before
- The message when a change isn't confirmed now says it wasn't confirmed with your fingerprint or app PIN, and that nothing was sent
- **README**: new App lock section; Features list only what's in the app now, with the widget, app shortcuts and notifications under Planned; install through Obtainium or the CtrlF-Droid repo; MemoCtrl added to the Ctrl series table. **PRIVACY.md**: no notification permission (AdCtrl has no notifications yet), and how the app lock protects your passwords

### Security

- **Your server passwords are sealed while AdCtrl is locked.** With the app lock on, every saved password is also encrypted with a key that only exists in memory while AdCtrl is unlocked, and is wiped the moment it locks, together with any decrypted password. A locked AdCtrl, or a copy of its files, can't sign in to your servers, and nothing is sent to them until you unlock
- **The PIN can't be guessed off the phone.** It's never stored. It's stretched with 600,000 rounds of PBKDF2 and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying AdCtrl's files to a computer isn't enough to try PINs there
- **Wrong PINs lock the screen**: after 5 tries you wait 30 seconds, doubling with every further 5 wrong tries up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't reset the wait
- **Fingerprint unlock can't be faked**: the fingerprint has to unlock a key in the phone's secure hardware, so a tampered "success" on a rooted phone doesn't open the app. Adding a new fingerprint turns fingerprint unlock off until you turn it on again with your PIN
- With the app lock on, the recent apps view always shows a blank card, even with **Hide in screenshots and recent apps** off

## v0.7.1 (2026-10-21)

### Fixed

- **AdCtrl crashed when opening the Clients tab** as soon as some clients had queries in the chosen range and others didn't. Sorting the list mixed two kinds of number; it now sorts busiest first as intended
- A client sent by the server in an unexpected shape can no longer crash the Clients tab: it's still listed by its name and addresses, and other problems reading the clients show as an error with Retry instead
- The query log and the clients list can no longer crash if the server sends the same entry twice

## v0.7.0 (2026-10-21)

The Clients tab: every device on your network, what it's been doing, and its own settings. All four tabs are now complete.

### New

- **Clients list**: the clients you added and the devices AdGuard Home found by itself (from DHCP, ARP, reverse DNS, the hosts file or whois), busiest first, with their addresses, tags and number of queries in the range chosen on the Overview. Search by name, address or tag, and filter by All, Added, Found or Blocked. A device whose address belongs to a client you added is shown under that client
- **Client page**: name, addresses, tags, whois details, and whether it's blocked (with the access-list rule that blocks it)
- **Activity**: its queries in the Overview's range, how many of its newest 500 queries were blocked, its most queried and most blocked domains recently, and **Recent queries** to open its queries in the query log
- **Settings** for clients you added: use the network-wide settings or its own filtering, safe browsing, parental control and safe search; the network-wide blocked services or its own (pick from the full list); its own upstream DNS servers; and keeping it out of the query log or statistics. Only the setting you change is sent: everything else about the client, including settings AdCtrl doesn't show, stays as it was
- **Add a client** with a name, addresses (IP, CIDR range, MAC address or ClientID) and tags, from the **+** on the Clients tab or with **Add as a client** on a device AdGuard Home found. **Change name, addresses and tags** or **Remove** a client later
- **Block this client** stops AdGuard Home answering all of a device's DNS queries, through the access list, after a confirmation that names exactly what's added. **Unblock** lets it back. If your access list only allows listed clients, AdCtrl takes the device off the allowed list instead, and says so. MAC addresses can't be blocked this way, and the button explains why
- **Overview top clients** now open the client's page

### Privacy

- A client's recent queries are only read while its page is open, and never stored on the phone

## v0.6.0 (2026-10-21)

The Filters tab: lists, custom rules, blocked services, DNS rewrites and safe browsing, parental control and safe search, each in its own section at the top of the tab.

### New

- **Lists**: every blocklist and allowlist with its name, address, number of rules and when it last updated. A warning icon marks lists that never downloaded or have no rules. Switch each one on or off, tap one to rename it, change its address or remove it (after a confirmation), and **Update lists now** downloads them all again and says how many changed
- **Add a list** from your own address, or pick one of 45 well-known lists that come with AdCtrl (general, security, and trackers for OPPO & Realme, Samsung, Xiaomi, Smart TVs, consoles and more), taken from AdGuard Home's own vetted list. Nothing is downloaded to show them, and lists you already have are marked
- **Filtering on or off** for all lists and custom rules (turning it off asks first), and how often lists update: never, every hour, 12 hours, day, 3 days or week
- **Custom rules editor** with line numbers and colours for comments, block rules, allow rules (`@@`), hosts-file lines, anchors (`||`, `^`) and modifiers (`$…`). Long lines scroll sideways so line numbers always match
- **Search** the rules, with the number of matches and previous/next
- **Possible mistakes** are flagged with the line number: addresses with `http://`, paths, `*.example.com`, a missing `^`, browser element-hiding rules, spaces, empty rules and duplicates, with a one-tap fix where there's an obvious one
- **Save with a look first**: before saving, AdCtrl shows exactly which lines are added and removed. Unsaved edits are kept while you switch tabs, **Discard changes** puts the saved rules back, and going back with unsaved edits asks first
- **Blocked services**: every service AdGuard Home can block, grouped by kind, with search and a **Blocked** view. One tap blocks or unblocks a service; changes made elsewhere in the meantime are kept
- **Pause schedule** for blocked services: per day, the hours when they aren't blocked (for example games in the evening), in the server's time zone
- **DNS rewrites**: list, search, add, change and delete rewrites (domain → IP address, a domain, or keep the real A / AAAA answer), with wildcard domains like `*.example.com`. Each rewrite and all rewrites at once can be switched off without deleting them
- **Protection**: safe browsing, parental control and safe search for the whole network, and which search engines safe search applies to
- In **read-only mode** every section shows its settings without any way to change them

## v0.5.1 (2026-10-21)

### Changed

- **Block and Unblock keep your custom rules tidy.** Unblocking a domain that your own custom rule blocks now removes that line instead of adding an allow rule on top, and blocking a domain your own allow rule lets through removes that allow rule. The dialog shows exactly which line will be removed before you confirm
- A new rule is only added when it's still needed: when unblocking, if a blocklist, blocked service, safe browsing or parental control also blocks the domain once your rule is gone (then the allow rule is added, with the scope and client you chose); when blocking, if nothing blocks the domain once your allow rule is gone
- Every copy of a removed line goes, and nothing else in your custom rules changes. With **On all servers**, each server is checked and tidied on its own
- If the domain is already the way you asked, nothing is changed and AdCtrl says so
- **Check host** now offers **Block** for domains allowed by a rule too, so you can undo an unblock from there
- **Profile picture**: shows the first letter of the server's name only when the name starts with a letter. Names like `192.168.0.2` now show AdCtrl's shield instead of "1". Name a server (for example "Primary") under **Account › Servers › Change address or sign-in** to see its letter

## v0.5.0 (2026-10-21)

The Queries tab: your live query log, with one-tap block and unblock.

### New

- **Live query log**, newest first. New queries appear at the top every few seconds while the tab is open (pause and resume live updates with the button at the top), and older ones load as you scroll down, all the way back to what AdGuard Home keeps. Pull down to refresh
- Each query shows the domain, the time, what happened to it (blocked, blocked service, malware or phishing, adult website, safe search, allowed by rule, rewritten, processed, from cache) and which list blocked or allowed it, plus the query type, the client (by name when AdGuard Home knows it), the response time and the upstream DNS server
- **Search** domains or clients, and **filter** by All, Blocked, Allowed, Processed, Rewritten, Malware and phishing, or Adult websites
- **Query details**: tap a query for its answer records (and the upstream's original answer when it was changed), the rule that matched and the list it came from, the response code, time taken, upstream, cache and DNSSEC, and the client's name, IP address, ClientID, protocol and whois
- **Block or Unblock in one tap** from a query's details. Choose only this host, this host and its subdomains, or the whole domain, and optionally only for this client. AdCtrl shows the exact rule (like `||example.com^` or `@@||example.com^$important`) before adding it to your custom rules. Unblocking wins over every blocklist, blocked service, safe browsing and parental control. With more than one server, add the rule **on all servers** at once
- **This client's queries**: from a query's details, show only that client's queries; the search then narrows its domains. Tap the client chip to go back to everyone
- **Check host**: type a domain (optionally a client and query type) to see whether AdGuard Home would block it, and by which rule and list, with Block or Unblock right there. Open it from the button at the top of Queries or from a query's details
- **Overview top lists are tappable**: a top queried domain opens Queries searching for it, a top blocked domain opens the blocked queries for it, and a top client opens that client's queries

### Privacy

- The query log is only held in memory while you use AdCtrl: it's never written to the phone's storage, and it's cleared when you switch servers

## v0.4.1 (2026-10-21)

### Fixed

- **Pausing and resuming protection failed with error 415** ("only content-type application/json is allowed"), from the Overview and from the Quick Settings tile. AdGuard Home only accepts changes whose content type is exactly `application/json`, and AdCtrl added `; charset=utf-8` to it. Every change AdCtrl sends now uses exactly `application/json`
- **"Update available" never showed**, for the same reason: the update check failed quietly. It now works, on the Overview, in Server info and with **Check for updates**

## v0.4.0 (2026-10-21)

### New

- **Quick Settings tile.** Add the **AdGuard** tile from your phone's Quick Settings edit screen. It's lit while protection is on and dimmed while it's paused or off, with the state underneath: "On · tap to pause 5 minutes", "Paused · 4:32 left" (counting down while the panel is open), or "Off"
- **Tap the tile** to pause protection for your default duration, or to turn it back on when it's paused or off. **Long-press** it to open AdCtrl
- **Settings › Quick Settings tile**: choose how long a tap pauses for (30 seconds up to 8 hours, or until you turn it back on; 5 minutes by default), and whether the tile pauses **all servers** that aren't read-only or only the active one
- **5 minutes** is now also in the pause menu on the Overview
- With more than one server, the tile is named after the active server

### Security

- **No pausing from the lock screen**: tapping the tile on a locked phone asks you to unlock it first
- On a read-only server the tile only shows the state; tapping it opens AdCtrl instead of changing anything

## v0.3.0 (2026-10-20)

The Overview is here: protection, statistics and server info for your AdGuard Home.

### New

- **Protection switch** at the top of the Overview, showing whether AdGuard Home is blocking for your network. Switching it off opens the **pause menu** (nothing changes until you pick a duration): 30 seconds, 1 minute, 10 minutes, 1 hour, 8 hours, or until you turn it back on
- **Live countdown** while protection is paused, with **Resume now** and **Change pause**. When the pause runs out, the Overview checks the server and shows protection back on
- **All servers**: with more than one server, the pause menu can pause (or resume) every server that isn't read-only at once, for a primary and secondary pair. If one server can't be changed, AdCtrl tells you which
- **Statistics** for the last 24 hours, 7 days, 30 days or 90 days. Only ranges your server keeps statistics for are offered: total DNS queries, queries blocked by filters (with the percentage), malware and phishing blocked, adult websites blocked, safe search enforced, and the average processing time
- **Queries over time**: a graph of queries and blocked queries per hour or per day. Touch and drag across it to see the numbers at any point
- **Top lists**: top queried domains, top blocked domains, top clients and top upstream DNS servers, with each upstream's number of answers and average response time
- **Needs attention** list: protection off or paused, filtering switched off, filter lists that aren't updating (no rules, never downloaded, or not updated for over twice the update interval), a new AdGuard Home version, and statistics switched off
- **Server info**: AdGuard Home version, DNS addresses and port, upstream DNS servers, DNS cache and DHCP server on or off, and whether an update is available
- **Clear DNS cache** and **Update to …** (when AdGuard Home can update itself), each after a confirmation, plus **Check for updates**
- **Works offline**: when the server can't be reached, the Overview keeps showing the last known state, marked with when it was from and why it couldn't refresh, with **Retry**
- Pull down to refresh. The Overview refreshes every 30 seconds while you look at it, less often while the server is unreachable, and not at all in the background

### Changed

- **Read-only mode** now hides the protection switch, pause menu, clear cache and update actions; the state is still shown

### Privacy

- To show the last known Overview when the server is unreachable, AdCtrl keeps the latest statistics (including top domains and clients) in its private storage on the phone. It's never backed up or sent anywhere, and is deleted when you remove the server

## v0.2.0 (2026-10-20)

AdCtrl now connects to your AdGuard Home. The tabs are still placeholders; the Overview with the protection switch comes next.

### New

- **Add your AdGuard Home server.** On first start, AdCtrl asks for the address you open AdGuard Home's web interface on, plus your AdGuard Home username and password. Without `http://`, the address uses HTTPS; a port you type is kept. AdCtrl checks that the address really is AdGuard Home, that the sign-in works and which version it runs, then shows the version, the protection state and the DNS addresses before you tap **Continue**
- **Only the address you enter.** AdCtrl only ever connects to the exact address saved for each server. There's no second address and no automatic switching to another one
- **AdGuard Home v0.107.37 or newer.** Older versions are refused with a message saying which version is needed; after updating AdGuard Home, tap **Retry**
- **Several servers**, such as a primary and a secondary: **Account › Servers** lists them, with switching, changing the address or sign-in, read-only mode and removing a server. The profile picture shows the active server's first letter
- **Read-only mode** per server, during setup and under **Account**. In read-only mode AdCtrl refuses to send any change to that server, whatever the screen
- **Connection problems** show as a card on every tab, with the one action that fixes it: **Retry**, **Sign in again** for a wrong password, **Check again** for a changed certificate, or **Change address or sign-in**
- Clear messages for an unreachable server, a wrong username or password (including AdGuard Home's temporary block after several wrong passwords), an untrusted or changed certificate, an address that isn't AdGuard Home, a redirect, and a version that's too old

### Security

- **Your servers only.** Every request is checked before it's sent: anything other than your saved servers (or the address you're setting up) is blocked. Redirects are never followed, so your password can't be passed on to another host
- **Self-signed certificates** are shown by their SHA-256 fingerprint the first time you connect. Once you tap **Trust**, AdCtrl accepts only that exact certificate, and only for that server; if it ever changes, AdCtrl stops and asks again. There's never a "trust all" option
- **Plain HTTP only on your own network.** `http://` addresses are only accepted for private IPs (like 192.168.x.x) and local names (`.lan`, `.local`, `.home.arpa`, `.internal` or a single word), and only after you switch on **Allow plain HTTP for this server** and confirm a warning. A local name must also point to a private address, or AdCtrl won't connect
- **Passwords are encrypted** with a key in the Android Keystore that never leaves the phone. A saved password is only reused for the same address and username: changing either needs it typed again
- Server setup is always hidden from screenshots and the recent apps view, because the password is typed there

## v0.1.0 (2026-10-20)

The first build of AdCtrl: the app's shell, ready for the features that follow. It doesn't connect to an AdGuard Home server yet; adding a server comes in the next version.

### New

- **Four tabs** in a floating glass bar at the bottom: Overview, Queries, Filters and Clients. Each one says what it will show once a server is connected. On tablets, unfolded foldables and in landscape the tabs move to a side rail
- **Account page** opened by tapping the profile picture at the top right of any tab (there is no separate "You" tab), with links to Settings, GitHub Sponsors, bug reports, the source code and the licence
- **Settings** for the theme (follow system, dark, light or pure black) and dynamic colour from your wallpaper
- **App icon** in the Ctrl style: a shield with a check mark on a keycap, in AdCtrl's signal green, with a themed version for Android's themed icons

### Security

- **Screenshot protection on by default**: screenshots, screen recordings and the recent apps view show a blank screen, because the query log shows what everyone on your network visits. You can turn it off under **Settings › Privacy**
- Plain HTTP is switched off for the whole app for now. Later it will only be allowed for addresses on your own network, per server, after a warning
- Nothing the app stores is included in Android backups or moved to a new phone
- The only permission is network access. No downloadable emoji font is fetched at start-up

### Privacy

- **Google-free and telemetry-free from the start**: no Google Play services, Firebase, ML Kit, analytics or crash reporting. Every build now checks the app's libraries and fails if anything from Google Play services, Firebase, ML Kit, Play Core or Tink appears
- Added **PRIVACY.md** explaining what AdCtrl sends where (only to your own servers)

### Fixed

- The first build of 0.1.0 didn't compile because the bundled Manrope variable font's weights need an extra compiler setting; it's added, so 0.1.0 now builds and is published
- The Google-free library check stopped the second build of 0.1.0 because it ran after the release key had already been cleaned up, and the build refuses to set up a release without the key. The check now runs while the key is still available, and shows the reason on the build page if it ever fails again
