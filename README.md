<div align="center">

# Hotel The Blue Moon

**Luxury Beach Resort Android Application — Unawatuna, Galle, Sri Lanka**

Built in **pure Java + Android XML + Material 3** with an **Apple Liquid Glass–inspired UI**, adaptive phone/tablet layouts, branded crescent-moon launcher icon & splash screen, and standard **Sri Lankan Rupee (`LKR`)** pricing.

[![Download APK v2.0](https://img.shields.io/badge/Download_APK-v2.0_(10.04_MB)-C59A58?style=for-the-badge&logo=android&logoColor=0C1A30)](https://github.com/shakir-mhd/blue-moon-mobile-v2/releases/download/v2.0/Hotel-The-Blue-Moon-v2.0.apk)
[![Release v2.0](https://img.shields.io/badge/Release-v2.0-0C1A30?style=for-the-badge&logo=github)](https://github.com/shakir-mhd/blue-moon-mobile-v2/releases/tag/v2.0)

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-API_24–36-3DDC84?style=flat-square&logo=android&logoColor=white)
![Material 3](https://img.shields.io/badge/Material_3-1.12.0-757575?style=flat-square&logo=materialdesign&logoColor=white)
![Tests](https://img.shields.io/badge/Tests-13%2F13_Passing-16A34A?style=flat-square)
![Security](https://img.shields.io/badge/Lint_Security_Issues-0-16A34A?style=flat-square)

</div>

---

## Download & Install (Android APK)

You can download the ready-to-install APK directly without cloning the project:

1. **Direct download:** [Hotel-The-Blue-Moon-v2.0.apk](https://github.com/shakir-mhd/blue-moon-mobile-v2/releases/download/v2.0/Hotel-The-Blue-Moon-v2.0.apk) (`10.04 MB`, Android 7.0+ / API 24–36)
2. **Or from GitHub Releases:** Go to **Releases → Hotel The Blue Moon v2.0 (Latest) → Assets → `Hotel-The-Blue-Moon-v2.0.apk`** on the right sidebar.
3. Open the downloaded `.apk` on your Android phone and allow **Install unknown apps** when prompted.

> **Note:** The release asset is a debug-signed APK built for easy direct installation and testing. For Google Play Store distribution, generate a signed release APK/AAB in Android Studio via **Build → Generate Signed App Bundle / APK…**.

---

## Key Highlights

- **Pure Java + XML Architecture** — Zero Kotlin source files (`.kt`/`.kts`), using ViewBinding, Material 3, AndroidX Fragments, RecyclerView, and ViewPager2 with Groovy Gradle DSL.
- **Apple Liquid Glass UI (iOS 26–inspired)**
  - Custom `LiquidGlassContainer` with live blurred backdrop + AGSL specular rim refraction shader (API 33+), `RenderNode` + `RenderEffect` blur (API 31–32), and translucent frosted-glass fallback (API 24–30).
  - Event-driven backdrop updates (`OnScrollChangedListener` + `OnGlobalLayoutListener` + bounded 450 ms transition refresh) for **zero idle GPU/battery drain**.
  - Custom `LiquidGlassNavBar` floating pill with sliding luminous gold lens, spring overshoot, drag-to-scrub tab switching, icon bounce, and `CLOCK_TICK` haptic feedback.
  - Cross-window frosted dialog blur (`FLAG_BLUR_BEHIND`) on Android 12+ and subtle spring press-scale feedback (`AppleMotion`).
- **Adaptive Phone & Tablet Layouts**
  - **Phone:** Full-bleed edge-to-edge UI with floating Liquid Glass top capsule and floating pill bottom navigation bar.
  - **Tablet (`sw600dp`):** Floating `28dp` Liquid Glass sidebar navigation rail with dedicated header logo and quick-book button.
- **Branded Launcher Icon & Splash Screen**
  - Deep midnight-navy (`#0C1A30`) and champagne-gold (`#D5B780` / `#C59A58`) tilted crescent moon emblem matching the in-app header brand mark.
  - Adaptive icon (`mipmap-anydpi-v26`), themed monochrome icon (Android 13+), crisp legacy PNG icons (`mdpi`–`xxxhdpi` for API 24–25), and branded Android 12+ splash screen (`res/values-v31/themes.xml`).
- **Standard Sri Lankan Rupee (`LKR`) Currency**
  - ISO 4217 `LKR` formatting (`HotelRepository.formatLKR`) with standard 3-digit grouping (e.g., `LKR 10,000`, `LKR 100,000`, `LKR 12,345,678`) across Home, Rooms, Pricing, and the Booking Dialog.

---

## App Screens & Features

| Screen | Description |
| :--- | :--- |
| **Home** | Full-bleed hero showcase, quick booking CTA, resort overview, featured rooms carousel, amenities preview, and guest reviews |
| **Rooms** | Room categories (Single, Double, Family, Suite) with photography, capacity, included perks, and direct booking triggers |
| **Pricing** | Interactive stay-duration toggle (**One Night Stay** / **Full Day 24h Flex**) with live `LKR` tariff cards and deep-linked room selection |
| **Amenities** | Wellness, dining, pool, beach, and resort facilities grid with rich **Amenity Detail Dialog** and swipeable **Gallery Lightbox** (`ViewPager2`) |
| **Booking Dialog** | 3-step reservation flow (Dates & Room → Guest Details → Confirmation with `SecureRandom` booking reference) and live subtotal/tax calculation in `LKR` |
| **Contact** | Safe implicit intents for calling (`ACTION_DIAL`) and emailing (`ACTION_SENDTO`) with `ActivityNotFoundException` handling, plus a validated enquiry form |

---

## Project Structure

```text
blue-moon-mobile-v2/
├── app/
│   ├── build.gradle                     # App config (minSdk 24, targetSdk 36, Java 17, R8 release hardening)
│   ├── proguard-rules.pro               # Keeps data model classes under R8
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # Hardened manifest (allowBackup=false, usesCleartextTraffic=false)
│       │   ├── java/com/bluemoon/resort/
│       │   │   ├── MainActivity.java    # Edge-to-edge host, adaptive phone/tablet nav, dialogs
│       │   │   ├── data/                # AmenityModel, BookingRecord, GalleryItem, HotelRepository, ReviewModel, RoomModel
│       │   │   └── ui/
│       │   │       ├── ResortNavigator.java
│       │   │       ├── adapters/        # AmenitiesAdapter, GalleryPagerAdapter, PricingAdapter, RoomsAdapter
│       │   │       ├── dialogs/         # AmenityDetailDialogFragment, BookingDialogFragment, GalleryLightboxDialogFragment
│       │   │       ├── glass/           # AppleMotion, LiquidGlassContainer, LiquidGlassNavBar
│       │   │       └── screens/         # HomeFragment, RoomsFragment, PricingFragment, AmenitiesFragment, ContactFragment
│       │   └── res/
│       │       ├── anim/                # Glass dialog enter/exit transitions
│       │       ├── color/               # Navigation icon & label tint selectors
│       │       ├── drawable/            # Resort photography, vector icons, branded launcher layers
│       │       ├── layout/              # Phone layouts & dialog/item XMLs
│       │       ├── layout-sw600dp/      # Tablet floating glass navigation rail layout
│       │       ├── mipmap-*/            # Adaptive (v26+), monochrome, and legacy PNG launcher icons
│       │       ├── values/              # Colors, strings, attrs, Material 3 themes
│       │       ├── values-v27/          # Light navigation bar theme rules
│       │       ├── values-v31/          # Branded Android 12+ launch splash screen theme
│       │       └── xml/                 # backup_rules.xml, data_extraction_rules.xml
│       ├── test/                        # JUnit 4 unit tests (HotelRepositoryTest)
│       └── androidTest/                 # Espresso UI tests (MainActivityTest)
├── gradle/
│   ├── libs.versions.toml               # Version catalog
│   └── wrapper/                         # Gradle Wrapper 9.6.0
├── build.gradle
├── gradle.properties
└── settings.gradle
```

---

## Tech Stack & Versions

| Component | Version |
| :--- | :--- |
| **Android Gradle Plugin (AGP)** | `9.5.3` |
| **Gradle Wrapper** | `9.6.0` |
| **Java Compatibility** | Java `17` |
| **SDK Levels** | `minSdk 24` · `compileSdk 36` · `targetSdk 36` |
| **AppCompat / Material 3** | `1.7.1` / `1.12.0` |
| **ConstraintLayout / CardView** | `2.2.1` / `1.0.0` |
| **RecyclerView / ViewPager2** | `1.4.0` / `1.1.0` |
| **Fragment / Activity / Lifecycle** | `1.8.6` / `1.10.1` / `2.9.0` |
| **Testing** | JUnit `4.13.2`, AndroidX Test `1.7.0`, Ext JUnit `1.3.0`, Espresso `3.7.0` |

---

## Building From Source

### Prerequisites
- **Android Studio** (recent version with JDK 17+)
- **Android SDK 36**

### Steps
```bash
# Clone the repository
git clone https://github.com/shakir-mhd/blue-moon-mobile-v2.git
cd blue-moon-mobile-v2

# Build debug APK
./gradlew assembleDebug

# Build shrunk release APK (unsigned)
./gradlew assembleRelease

# Run unit tests & lint
./gradlew testDebugUnitTest lintDebug

# Run instrumented UI tests (requires running emulator/device)
./gradlew connectedDebugAndroidTest
```

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

---

## Verification & Security Status

All checks were verified prior to the `v2.0` release:

- **Unit tests (`testDebugUnitTest`):** `10/10` passed (`0` failures, `0` errors)
- **Instrumented UI tests (`connectedDebugAndroidTest` on Android 17 / API 37):** `3/3` passed (`0` failures, `0` errors)
- **Android Lint (`lintDebug` & `lintVitalAnalyzeRelease`):** `0` errors, `0` fatal issues, `0` security findings
- **Build Artifacts:** Debug APK `10.04 MB` (v2.0 release asset) · R8 Release APK `4.98 MB` (unsigned)
- **Security Hardening:**
  - `android:allowBackup="false"` with all domains excluded in `backup_rules.xml` and `data_extraction_rules.xml`
  - `android:usesCleartextTraffic="false"`
  - Single exported component (`MainActivity` with `MAIN`/`LAUNCHER`) and scoped `<queries>` for `tel:` / `mailto:` only
  - Zero dangerous permissions, zero `WebView`/JS bridges, zero hardcoded secrets/keys, and `SecureRandom` for booking references
  - `minifyEnabled = true`, `shrinkResources = true`, and `aidl`/`buildConfig`/`shaders` disabled for release builds

---

## Changelog

### v2.0
- Replaced default Android robot icon with branded midnight-navy & gold crescent moon launcher icon (adaptive, monochrome, and legacy PNG densities)
- Added branded Android 12+ launch splash screen (`res/values-v31/themes.xml`)
- Fixed `LiquidGlassContainer` redraw loop so idle GPU/CPU overhead is zero
- Upgraded AndroidX Espresso to `3.7.0` (plus `runner`/`core` `1.7.0` and `ext:junit` `1.3.0`) for Android 17 (API 37) test compatibility
- Converted currency formatting across all screens & tests to standard ISO 4217 `LKR` (`formatLKR`)
- Initial pure Java + XML release with Apple Liquid Glass UI and adaptive phone/tablet layouts

---

## Contact

**Hotel The Blue Moon** — Unawatuna, Galle, Sri Lanka  
Built & maintained by [@shakir-mhd](https://github.com/shakir-mhd)
