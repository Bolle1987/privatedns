<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/github/license/Bolle1987/privatedns" alt="License" /></a>
  <a href="https://github.com/Bolle1987/privatedns/releases/latest"><img src="https://img.shields.io/github/v/release/Bolle1987/privatedns" alt="Latest release" /></a>
  <a href="https://github.com/Bolle1987/privatedns/releases"><img src="https://img.shields.io/github/downloads/Bolle1987/privatedns/total" alt="Downloads" /></a>
</p>

<p align="center"><img src="docs/images/banner.svg" alt="Private DNS" /></p>

[Deutsche Version ↓](#deutsch)

Private DNS switches Android's Private DNS setting between off, automatic and your own DNS providers, from a Quick Settings tile, shortcuts or routines.

<p align="center">
<img src="docs/images/screenshot-en.png" width="270" alt="Start page of Private DNS with DNS modes and providers" />
<img src="docs/images/screenshot-select-en.png" width="270" alt="Selection of DNS mode and provider" />
<img src="docs/images/screenshot-settings-en.png" width="270" alt="Settings for the tile, shortcuts and routines" />
</p>

## Download

Get the latest APK from [Releases](https://github.com/Bolle1987/privatedns/releases/latest). Private DNS runs on 64-bit devices with Android 13 or later. [Verify the APK](SECURITY.md#verifying-releases).

> [!IMPORTANT]
> Android lets an app change the Private DNS setting only with the permission `WRITE_SECURE_SETTINGS`. You grant it once with [Shizuku](https://shizuku.rikka.app/) or with ADB on a computer; root is not needed.

## Features

- The Quick Settings tile cycles through the modes and providers you have turned on; a long press opens the full selection.
- Adds ten well-known DNS providers with one tap, or any other provider by its hostname.
- Gives each provider a label and one of 22 symbols, and sorts them by dragging.
- Shows the current DNS mode at the top of the start page.
- Places up to four shortcuts on the app icon and pins them to the home screen.
- Can be switched by routines and automation apps; a setting turns this off.
- Switches only while the device is unlocked, unless you allow it on the lock screen.
- Backs up providers, settings and shortcuts to a JSON file and restores the parts you select.
- Has no internet permission. DNS queries go from Android straight to the provider.

## Quick start

1. Install the APK and open Private DNS.
2. Grant the permission: start Shizuku and allow access, or run this command on a computer with USB debugging turned on:

   ```
   adb shell pm grant digital.boll.privatedns android.permission.WRITE_SECURE_SETTINGS
   ```

3. Tap "Add DNS provider" and pick a provider or enter your own.
4. Tap "Add tile" to put the tile into Quick Settings.

The help in the app explains both ways to grant the permission step by step.

## Languages

English, German, Spanish, French, Italian, Dutch, Polish and Portuguese, each translated completely. Private DNS follows the system language; "Language" under "App & data" changes it for this app only. English is used on devices set to any other language.

## Build

Requires JDK 21 and the Android SDK with platform 37.1. Set `ANDROID_HOME` or put the SDK path into `local.properties` as `sdk.dir`. The Gradle wrapper downloads the matching Gradle version; on Windows, use `gradlew.bat`.

```
./gradlew :app:assembleRelease
```

The result is `app/build/outputs/apk/release/PrivateDNS-release-unsigned.apk`. It is unsigned; `./gradlew :app:assembleDebug` builds an APK signed with your local debug key that can be installed directly.

## Security

Please report security issues privately as described in [SECURITY.md](SECURITY.md).

## License

GPL-3.0, see [LICENSE](LICENSE).

Private DNS is based on [Private DNS Quick Setting 3.0](https://github.com/flashsphere/private-dns-qs/tree/v3.0) by flashsphere (GPL-3.0). Bolle modified it in 2027; the main changes are listed in [CHANGELOG.md](CHANGELOG.md).

## Support

If Private DNS is useful to you, you can [say thanks](https://chris-boll.de/donate).

<table><tr></tr><tr><td width="10000"></td></tr></table>

<a name="deutsch"></a>

<p align="center"><img src="docs/images/banner.svg" alt="Private DNS" /></p>

Private DNS schaltet die Android-Einstellung "Privates DNS" zwischen aus, automatisch und eigenen DNS-Anbietern um: per Kachel in den Schnelleinstellungen, Kurzbefehl oder Routine.

<p align="center">
<img src="docs/images/screenshot-de.png" width="270" alt="Startseite von Private DNS mit DNS-Modi und Anbietern" />
<img src="docs/images/screenshot-select-de.png" width="270" alt="Auswahl von DNS-Modus und Anbieter" />
<img src="docs/images/screenshot-settings-de.png" width="270" alt="Einstellungen für Kachel, Kurzbefehle und Routinen" />
</p>

## Download

Die neueste APK gibt es unter [Releases](https://github.com/Bolle1987/privatedns/releases/latest). Private DNS läuft auf 64-Bit-Geräten ab Android 13. [APK prüfen](SECURITY.md#sicherheit).

> [!IMPORTANT]
> Android erlaubt einer App das Ändern der Einstellung nur mit der Berechtigung `WRITE_SECURE_SETTINGS`. Sie wird einmalig mit [Shizuku](https://shizuku.rikka.app/) oder mit ADB am Computer erteilt; Root ist nicht nötig.

## Funktionen

- Die Kachel in den Schnelleinstellungen wechselt reihum durch die eingeschalteten Modi und Anbieter; langes Drücken öffnet die ganze Auswahl.
- Fügt zehn bekannte DNS-Anbieter mit einem Tipp hinzu, jeden anderen über seinen Hostnamen.
- Gibt jedem Anbieter eine Bezeichnung und eines von 22 Symbolen und sortiert die Anbieter per Ziehen.
- Zeigt den aktuellen DNS-Modus oben auf der Startseite.
- Legt bis zu vier Kurzbefehle auf das App-Symbol und heftet sie an den Startbildschirm.
- Lässt sich von Routinen und Automatisierungs-Apps umschalten; eine Einstellung schaltet das ab.
- Schaltet nur bei entsperrtem Gerät um, außer Sie erlauben es auch auf dem Sperrbildschirm.
- Sichert Anbieter, Einstellungen und Kurzbefehle in eine JSON-Datei und stellt die gewählten Teile wieder her.
- Hat keine Internet-Berechtigung. DNS-Anfragen gehen von Android direkt an den Anbieter.

## Schnellstart

1. Die APK installieren und Private DNS öffnen.
2. Die Berechtigung erteilen: Shizuku starten und den Zugriff erlauben, oder an einem Computer bei eingeschaltetem USB-Debugging diesen Befehl ausführen:

   ```
   adb shell pm grant digital.boll.privatedns android.permission.WRITE_SECURE_SETTINGS
   ```

3. Auf "DNS-Anbieter hinzufügen" tippen und einen Anbieter wählen oder einen eigenen eingeben.
4. Auf "Kachel hinzufügen" tippen, damit die Kachel in den Schnelleinstellungen erscheint.

Die Hilfe in der App erklärt beide Wege zur Berechtigung Schritt für Schritt.

## Sprachen

Deutsch, Englisch, Spanisch, Französisch, Italienisch, Niederländisch, Polnisch und Portugiesisch, jeweils vollständig übersetzt. Private DNS folgt der Systemsprache; "Sprache" unter "App & Daten" ändert sie nur für diese App. Auf Geräten mit einer anderen Sprache erscheint Englisch.

## Bauen

Voraussetzungen: JDK 21 und das Android SDK mit Plattform 37.1. `ANDROID_HOME` setzen oder den SDK-Pfad als `sdk.dir` in `local.properties` eintragen. Der Gradle-Wrapper lädt die passende Gradle-Version; unter Windows `gradlew.bat` verwenden.

```
./gradlew :app:assembleRelease
```

Das Ergebnis ist `app/build/outputs/apk/release/PrivateDNS-release-unsigned.apk`. Es ist unsigniert; `./gradlew :app:assembleDebug` baut eine mit dem lokalen Debug-Schlüssel signierte APK, die sich direkt installieren lässt.

## Sicherheit

Sicherheitslücken bitte vertraulich melden, wie in [SECURITY.md](SECURITY.md#sicherheit) beschrieben.

## Lizenz

GPL-3.0, siehe [LICENSE](LICENSE).

Private DNS beruht auf [Private DNS Quick Setting 3.0](https://github.com/flashsphere/private-dns-qs/tree/v3.0) von flashsphere (GPL-3.0). Bolle hat den Code 2027 geändert; die wichtigsten Änderungen stehen in [CHANGELOG.md](CHANGELOG.md).

## Danke sagen

Wenn Ihnen Private DNS hilft, können Sie [Danke sagen](https://chris-boll.de/danke).
