# Calculador DNI 3.0

Spanish DNI and NIE control-letter calculator and offline validator for DNI, NIE and entity NIF (formerly CIF). Checks format and control characters only. No official records or identity verification. K/L/M special personal NIF formats are outside the supported set.

## Build and test

Use Android Studio with its bundled JDK (tested with JBR 25), Android SDK platform 37.0 and Build Tools 36. Set JAVA_HOME to the JDK and ANDROID_HOME to the SDK for terminal builds. Java bytecode targets 17. Gradle 9.6.0 and the dependency versions are pinned in the wrapper and gradle/libs.versions.toml.

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug lintRelease bundleRelease
.\gradlew.bat connectedDebugAndroidTest
```

The second command requires an emulator or test device. Debug installs as com.ionicbyte.dnicalc.debug with Google's sample AdMob IDs. Release retains com.ionicbyte.dnicalc. Do not test by interacting with production ads.

## AdMob restriction

AdMob Policy Centre reports restricted ad serving for excessive ads relative to publisher content. Verify ad density on devices with consent and test inventory. The guide contains a single native placement with no banner. The calculator and validator hide banners until results exist. After publishing the compliant update, request a review in [AdMob Policy Centre](https://admob.google.com/v2/policycenter/issues). Only Google can lift the restriction.

## Release checklist

- Check the highest version code in all tracks of Play Console. The project proposes 4 after the repository's 3. Increase it if already used. Target API 36, minimum API 24. Android 5 and 6 devices cannot install this update.
- Keep the matching R8 mapping from app/build/outputs/mapping/release for crash diagnostics. Verify the app as an upgrade from the current store build through internal testing.
- In AdMob confirm that the original banner and interstitial are active, verify the registered app, review app-ads.txt and publish the relevant privacy messages. The Guía DNI Native Advanced unit is configured in app/src/release/res/values/native.xml. Check both consent paths, revocation from Guía and offline behavior with a registered test device and a reachable consent service.
- The DNI and NIE calculator and validator share the adaptive banner only after a result is available. The guide supports one native ad between the explanation and FAQ. It hides when the keyboard is visible or the window is short. The existing interstitial is eligible only on Nuevo cálculo after at least three successful DNI restarts and at least two minutes since the last impression attempt. No interstitial opens on launch, exit, copy, validation, NIE calculation or guide access. There are no rewarded ads. Monitor actual fill, earnings and retention after rollout.
- Review the [privacy draft](docs/privacidad.md), contact details, actual retention practices, regions and any additional ad partners. Publish the approved policy on a public HTML page at the [current URL](https://vilabesada.com/app-privacy-policy.html) or update the in-app and Play links together.
- Review the [Google SDK disclosure](https://developers.google.com/admob/android/privacy/play-data-disclosure) and reconcile the Data Safety form. Check collection and sharing for approximate location from IP, app interactions, crash logs, diagnostics, device and other IDs. Confirm purposes such as advertising, analytics and fraud prevention, regional consent choices, encryption in transit and deletion practices. The calculator does not submit entered documents to AdMob. Confirm the Ads, advertising ID, target audience and content rating declarations.
- Test on a phone with Google Play services, a smaller API 24 device, a recent tablet and a 16 KB page-size environment. Check screen readers, large fonts, keyboard, dark mode and network recovery. Review Play pre-launch results and update the store screenshots before a staged rollout.

## Novedades para Google Play

- Calcula la letra del DNI y del NIE, incluso si el número empieza por cero.
- Comprueba DNI, NIE y NIF de entidades en un solo campo.
- Pega números con espacios, puntos o guiones y copia el resultado o solo la letra.
- Disfruta del nuevo diseño con modo oscuro y consulta la guía de ejemplos.
- Las comprobaciones se realizan en tu dispositivo, incluso sin conexión.
