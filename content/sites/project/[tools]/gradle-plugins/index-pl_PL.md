---
kind: "Wtyczki Gradle"
summary: "Kolekcja autorskich wtyczek Gradle do tworzenia oprogramowania wbudowanego, rozwoju platform oraz automatyzacji budowania w moich projektach monorepo opartych na Gradle."
downloadUrls:
  - name: "Plugin ESP-IDF (JAR)"
    url: "https://m2.miloszgilga.pl/#/releases/pl/miloszgilga/gradle/plugin-esp-idf"
  - name: "Plugin HostPlatform (JAR)"
    url: "https://m2.miloszgilga.pl/#/releases/pl/miloszgilga/gradle/plugin-host-platform"
  - name: "Plugin WebEmbed (JAR)"
    url: "https://m2.miloszgilga.pl/#/releases/pl/miloszgilga/gradle/plugin-web-embed"
docsUrls:
  - name: "Plugin ESP-IDF (Javadoc)"
    url: "https://m2.miloszgilga.pl/javadoc/releases/pl/miloszgilga/gradle/plugin-esp-idf/latest"
  - name: "Plugin HostPlatform (Javadoc)"
    url: "https://m2.miloszgilga.pl/javadoc/releases/pl/miloszgilga/gradle/plugin-host-platform/latest"
  - name: "Plugin WebEmbed (Javadoc)"
    url: "https://m2.miloszgilga.pl/javadoc/releases/pl/miloszgilga/gradle/plugin-web-embed/latest"
---

## Dostępne wtyczki

| Moduł              | ID pluginu                                                                    | Opis                                                                                     | Dokumentacja                                                                                        | Repozytorium                                                                              |
|:-------------------|:------------------------------------------------------------------------------|:-----------------------------------------------------------------------------------------|:----------------------------------------------------------------------------------------------------|:------------------------------------------------------------------------------------------|
| `plugin-esp-idf`   | `pl.miloszgilga.gradle.esp-idf`<br>`pl.miloszgilga.gradle.esp-idf-components` | Wieloplatformowa nakładka Gradle dla projektów firmware ESP-IDF (Windows, Linux, macOS). | [Javadoc](https://m2.miloszgilga.pl/javadoc/releases/pl/miloszgilga/gradle/plugin-esp-idf/latest)   | [Reposilite](https://m2.miloszgilga.pl/#/releases/pl/miloszgilga/gradle/plugin-esp-idf)   |
| `plugin-host-platform` | `pl.miloszgilga.gradle.host-platform` | Wykrywa system operacyjny i architekturę CPU hosta oraz udostępnia DSL zależności warunkowych. | [Javadoc](https://m2.miloszgilga.pl/javadoc/releases/pl/miloszgilga/gradle/plugin-host-platform/latest) | [Reposilite](https://m2.miloszgilga.pl/#/releases/pl/miloszgilga/gradle/plugin-host-platform) |
| `plugin-web-embed` | `pl.miloszgilga.gradle.frontend-builder`<br>`pl.miloszgilga.gradle.web-embed` | Buduje zasoby frontendowe przez Node/Yarn i osadza je w zasobach serwera JVM.            | [Javadoc](https://m2.miloszgilga.pl/javadoc/releases/pl/miloszgilga/gradle/plugin-web-embed/latest) | [Reposilite](https://m2.miloszgilga.pl/#/releases/pl/miloszgilga/gradle/plugin-web-embed) |

## Użycie

### Dodanie repozytoriów

```kotlin
pluginManagement {
  repositories {
    maven {
      name = "ReposiliteReleases"
      url = uri("https://m2.miloszgilga.pl/releases")
    }
    // opcjonalnie: wymagane tylko jeśli wykorzystywane są wersje snapshot
    maven {
      name = "ReposiliteSnapshots"
      url = uri("https://m2.miloszgilga.pl/snapshots")
    }
    gradlePluginPortal()
  }
}
```

### Użycie `plugin-esp-idf`

Moduł ten udostępnia dwie uzupełniające się wtyczki dla projektów monorepo opartych o ESP-IDF:

- `pl.miloszgilga.gradle.esp-idf` - opakowuje przepływy pracy `idf.py` i Doxygen, zarządza przyrostowym budowaniem
  (cache) oraz eksportuje skompilowany plik binarny firmware'u poprzez konfigurację `firmwareBinary`,
- `pl.miloszgilga.gradle.esp-idf-components` - udostępnia katalog podprojektu Gradle jako artefakt współdzielonych
  komponentów C/C++ poprzez konfigurację `espComponents`, automatycznie przekazując flagę `-DEXTRA_COMPONENT_DIRS` do
  CMake.

> [!NOTE]
> Aby korzystać z tej wtyczki, nadal trzeba mieć zainstalowane i skonfigurowane środowisko **ESP-IDF** w swoim systemie.
> Wtyczka służy jako wygodna, wieloplatformowa nakładka dla projektów monorepo korzystających z Gradle Kotlin DSL.

#### Struktura projektu

```text
monorepo-root/
├── firmware/
│   ├── common-components/   # aplikuje pl.miloszgilga.gradle.esp-idf-components
│   └── device-app/          # aplikuje pl.miloszgilga.gradle.esp-idf
└── settings.gradle.kts
```

#### Konfiguracja współdzielonych komponentów

W module współdzielonych komponentów (`firmware/common-components/build.gradle.kts`):

```kotlin
plugins {
  id("pl.miloszgilga.gradle.esp-idf-components") version "X.Y.Z"
}
```

#### Konfiguracja firmware'u

Wtyczkę `pl.miloszgilga.gradle.esp-idf` należy zaaplikować, dostosować rozszerzenie `espIdf` oraz podpiąć moduły
współdzielonych komponentów poprzez `espComponents` w pliku `build.gradle.kts` projektu firmware:

```kotlin
plugins {
  id("pl.miloszgilga.gradle.esp-idf") version "X.Y.Z"
}

espIdf {
  chip.set("esp32c3") // domyślnie: "esp32"
  port.set("/dev/ttyACM0") // domyślnie: port szeregowy zależny od systemu (COM3, /dev/ttyACM0, /dev/cu.usbmodem101)
  baud.set("921600") // domyślnie: "921600"
  appVersion.set("1.0.0") // domyślnie: project.version (lub "0.0.1-local-dev", jeśli nie określono)
  extraComponentDirs.from(rootProject.file("vendor/external-components")) // opcjonalnie: dodatkowe lokalne katalogi komponentów
  usbipdAutoAttach.set(true) // domyślnie: false (tylko WSL2: automatycznie współdzieli i podpina port USB przez usbipd.exe)
  usbipdDevicePattern.set("(303a:|10c4:ea60|1a86:|0403:|USB JTAG|CP210|CH340|CH9102)") // opcjonalnie: wyrażenie regularne dopasowujące VID:PID lub nazwę urządzenia
}

dependencies {
  espComponents(project(":firmware:common-components")) // opcjonalnie: współdzielone moduły komponentów Gradle
}
```

> [!NOTE]
> Podczas korzystania z `usbipdAutoAttach` należy pamiętać, że system Windows nie posiada wbudowanego narzędzia
> `usbipd` - należy je jednorazowo zainstalować po stronie Windowsa z projektu
> [usbipd-win](https://github.com/dorssel/usbipd-win) (`winget install --interactive --exact dorssel.usbipd-win`). Gdy
> opcja `usbipdAutoAttach` jest włączona, zadania wymagające portu szeregowego (`flashFirmware`, `monitorFirmware`,
> `runFirmware`, `eraseFlash`) automatycznie wykonają `bind` (z jednorazowym oknem UAC w Windowsie, jeśli urządzenie ma
> status `Not shared`) i podepną płytkę do WSL2. Przy uruchomieniu bezpośrednio na natywnym Windowsie, Linuxie lub macOS
> zadanie `attachUsbWsl` jest pomijane, a komendy `idf.py` korzystają ze standardowego portu lokalnego.

#### Dostępne zadania (`esp-idf`)

| Zadanie           | Opis                                                                                      |
|:------------------|:------------------------------------------------------------------------------------------|
| `attachUsbWsl`    | Współdzieli i podpina wykryte urządzenie USB ESP32 z Windowsa do WSL2 (`usbipd`).         |
| `checkEnv`        | Weryfikuje, czy środowisko ESP-IDF oraz `idf.py` są poprawnie skonfigurowane.             |
| `setChip`         | Ustawia docelowy układ mikrokontrolera do kompilacji (np. `esp32c3`, `esp32s3`, `esp32`). |
| `buildFirmware`   | Buduje pełny firmware (bootloader, tablicę partycji oraz aplikację).                      |
| `buildAppOnly`    | Buduje wyłącznie plik binarny aplikacji (pomija obrazy bootloadera i partycji).           |
| `rebuildFirmware` | Wymusza rekonfigurację CMake i wykonuje pełną przebudowę firmware'u.                      |
| `flashFirmware`   | Buduje i wgrywa pełny firmware na płytkę.                                                 |
| `flashAppOnly`    | Buduje i wgrywa wyłącznie partycję aplikacji na płytkę.                                   |
| `monitorFirmware` | Otwiera monitor portu szeregowego z dekodowaniem śladów stosu (backtrace).                |
| `runFirmware`     | Buduje, wgrywa pełny firmware na płytkę i natychmiast uruchamia monitor szeregowy.        |
| `eraseFlash`      | Czyści całą pamięć flash układu (w tym NVS oraz pozostałe partycje).                      |
| `cleanFirmware`   | Czyści pliki wyjściowe budowania (`idf.py fullclean`).                                    |
| `generateDocs`    | Generuje dokumentację projektu przy użyciu narzędzia Doxygen.                             |

### Użycie `plugin-host-platform`

Moduł ten udostępnia wtyczkę `pl.miloszgilga.gradle.host-platform`, która wykrywa bieżący system operacyjny oraz
architekturę CPU hosta w sposób zgodny z Gradle Configuration Cache (z wykorzystaniem `ProviderFactory`) i rejestruje
rozszerzenie `hostPlatform` (`PlatformExtension`).

Wtyczka eliminuje imperatywne instrukcje `if` wewnątrz bloków `dependencies { ... }` oraz udostępnia typowane
wyliczenia (`HostPlatform`, `OperatingSystem`, `Architecture`) wraz ze standardowymi klasyfikatorami artefaktów
natywnych Maven/Gradle.

#### Zależności warunkowe

Należy zaaplikować wtyczkę `pl.miloszgilga.gradle.host-platform` i zadeklarować zależności zależne od platformy za
pomocą bloków `on`, `onOs` lub `onArch` (każdy blok wykonuje się z `DependencyHandler` jako odbiornikiem):

```kotlin
import pl.miloszgilga.hostplatform.Architecture
import pl.miloszgilga.hostplatform.HostPlatform
import pl.miloszgilga.hostplatform.OperatingSystem

plugins {
  java
  id("pl.miloszgilga.gradle.host-platform") version "X.Y.Z"
}

dependencies {
  implementation("com.example:native-sdk:1.0.0")
}

hostPlatform {
  // dopasowanie dokładnej kombinacji systemu operacyjnego i architektury
  on(HostPlatform.MACOS_X86_64) {
    runtimeOnly(variantOf("com.example:native-sdk:1.0.0") { classifier(current.classifier) })
  }

  // dopasowanie rodziny systemu operacyjnego niezależnie od architektury
  onOs(OperatingSystem.LINUX) {
    runtimeOnly("com.example:linux-native-helper:1.0.0")
  }

  // dopasowanie architektury CPU niezależnie od systemu operacyjnego
  onArch(Architecture.ARM64) {
    runtimeOnly("com.example:arm64-optimizations:1.0.0")
  }
}
```

#### Bezpośrednie zapytania o platformę

Wykryte właściwości platformy oraz metody pomocnicze można odczytywać bezpośrednio w skrypcie budowania lub we własnych
zadaniach:

```kotlin
import pl.miloszgilga.hostplatform.Architecture
import pl.miloszgilga.hostplatform.HostPlatform
import pl.miloszgilga.hostplatform.OperatingSystem

val currentPlatform: HostPlatform = hostPlatform.current // np. HostPlatform.MACOS_ARM64
val currentOs: OperatingSystem = hostPlatform.os // np. OperatingSystem.MACOS
val currentArch: Architecture = hostPlatform.arch // np. Architecture.ARM64
val nativeClassifier: String = hostPlatform.current.classifier // np. "macos_arm64"

if (hostPlatform.isPlatform(HostPlatform.LINUX_X86_64, HostPlatform.LINUX_ARM64)) {
  // logika specyficzna dla systemu linux
}

if (hostPlatform.isOs(OperatingSystem.WINDOWS) && hostPlatform.isArch(Architecture.X86_64)) {
  // logika specyficzna dla windows x64
}
```

> [!TIP]
> Podczas testowania lub sprawdzania konfiguracji dla innych środowisk można nadpisać wykrytą platformę za pomocą
> właściwości projektu Gradle bez modyfikowania właściwości systemowych JVM:
> `-PhostPlatform.osName="Linux" -PhostPlatform.osArch="aarch64"`.

#### Obsługiwane platformy

| HostPlatform | OperatingSystem | Architecture | classifier |
| :--- | :--- | :--- | :--- |
| `LINUX_X86_64` | `LINUX` | `X86_64` | `linux_amd64` |
| `LINUX_ARM64` | `LINUX` | `ARM64` | `linux_arm64` |
| `MACOS_X86_64` | `MACOS` | `X86_64` | `macos_amd64` |
| `MACOS_ARM64` | `MACOS` | `ARM64` | `macos_arm64` |
| `WINDOWS_X86_64` | `WINDOWS` | `X86_64` | `windows_amd64` |
| `WINDOWS_ARM64` | `WINDOWS` | `ARM64` | `windows_arm64` |
| `UNKNOWN` | `UNKNOWN` | `UNKNOWN` | `unknown` |

### Użycie `plugin-web-embed`

Moduł ten dostarcza dwie uzupełniające się wtyczki zaprojektowane z myślą o projektach monorepo, w których backend JVM
osadza skompilowaną aplikację frontendową opartą o Node/Yarn (np. Svelte, React lub Vite):

- `pl.miloszgilga.gradle.frontend-builder` - zarządza środowiskiem Node.js/Yarn, uruchamia skrypty deweloperskie i
  budujące oraz udostępnia skompilowany katalog wyjściowy poprzez konfigurację Gradle `webResources`,
- `pl.miloszgilga.gradle.web-embed` - rozwiązuje artefakt `webResources` z modułu frontendowego i pakuje go do zasobów
  classpath JVM podczas wykonywania zadania `processResources`.

> [!TIP]
> Ponieważ wtyczka `web-embed` podpina się bezpośrednio pod standardowe zadanie Gradle `processResources`, wtyczki
> pakujące takie jak `shadowJar` czy `jib` (`jibDockerBuild`) automatycznie wyzwalają budowanie frontendu
> (`yarnInstall` -> `buildWeb`) i dołączają skompilowane zasoby do docelowego katalogu w classpath bez konieczności
> ręcznego definiowania zależności między zadaniami. Dzięki przyrostowemu budowaniu w Gradle (cache), zmiana wyłącznie w
> kodzie backendu pomija ponowne budowanie frontendu (`UP-TO-DATE`).

#### Struktura projektu

Domyślnie wtyczka `web-embed` automatycznie wykrywa i podpina siostrzany podprojekt `:ui` znajdujący się w tym samym
module nadrzędnym:

```text
monorepo-root/
├── my-service/
│   ├── server/   # aplikuje pl.miloszgilga.gradle.web-embed
│   └── ui/       # aplikuje pl.miloszgilga.gradle.frontend-builder
└── settings.gradle.kts
```

#### Konfiguracja frontendu

Należy zaaplikować `pl.miloszgilga.gradle.frontend-builder` oraz opcjonalnie dostosować rozszerzenie `frontendBuilder`:

```kotlin
plugins {
  id("pl.miloszgilga.gradle.frontend-builder") version "X.Y.Z"
}

frontendBuilder {
  nodeVersion.set("26.13.1") // domyślnie: "26.13.1"
  yarnVersion.set("1.22.22") // domyślnie: "1.22.22"
  downloadNode.set(true) // domyślnie: true
  buildDirName.set("dist") // domyślnie: "dist" (dla standardowej konfiguracji Vite)
  devScript.set("dev") // domyślnie: "dev"
  buildScript.set("build") // domyślnie: "build"
  inputFiles.set(listOf("package.json", "tsconfig.json", "vite.config.ts", "yarn.lock"))
  additionalInputs.from("public") // opcjonalne dodatkowe pliki lub katalogi śledzone przez buildWeb
  additionalDeletes.from(".vite") // opcjonalne dodatkowe pliki lub katalogi usuwane podczas clean
}
```

#### Konfiguracja backendu

Wtyczkę `pl.miloszgilga.gradle.web-embed` należy zaaplikować obok dowolnej wtyczki JVM (`java`, `application`,
`org.jetbrains.kotlin.jvm`, itp.). Jeśli istnieje siostrzany projekt `:ui`, żadna dodatkowa konfiguracja nie jest
wymagana:

```kotlin
plugins {
  application
  id("pl.miloszgilga.gradle.web-embed") version "X.Y.Z"
}

// Opcjonalna konfiguracja:
webEmbed {
  uiProject.set(":my-service:ui") // opcjonalnie: nadpisuje automatyczne wyszukiwanie siostrzanego modułu :ui
  targetDir.set("webapp") // domyślnie: "webapp" (mapuje do src/main/resources/webapp)
  autoWireSiblingUi.set(true) // domyślnie: true
  skip.set(false) // domyślnie: false (można też przełączyć flagą -PskipWebEmbed)
}
```

#### Pomijanie budowania frontendu

Podczas lokalnego developmentu, gdy serwer backendowy oraz serwer deweloperski UI (`yarnDev`) uruchamiane są osobno,
można pominąć budowanie i pakowanie zasobów frontendowych, przekazując właściwość projektu `-PskipWebEmbed`:

```bash
./gradlew :my-service:server:run -PskipWebEmbed
```

Gdy flaga jest aktywna, konfiguracja `uiResources` jest wykluczana z grafu wykonania zadań, dzięki czemu `yarnInstall`
oraz `buildWeb` nie są uruchamiane.

#### Dostępne zadania (`frontend-builder`)

| Zadanie       | Opis                                                                          |
|:--------------|:------------------------------------------------------------------------------|
| `yarnInstall` | Instaluje zależności frontendowe za pomocą Yarn.                              |
| `yarnDev`     | Uruchamia lokalny serwer deweloperski frontendu (`yarn run dev`).             |
| `buildWeb`    | Kompiluje produkcyjną paczkę frontendową i publikuje artefakt `webResources`. |
| `clean`       | Usuwa wygenerowany katalog budowania oraz elementy z `additionalDeletes`.     |
