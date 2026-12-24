# Brew & Bean - Android Coffee App

A native Android coffee shop frontend built with Kotlin and Jetpack Compose. This is an independent implementation based on the publicly visible scope of the Neat Roots coffee-app tutorial. It is not the creator's original source-code export.

## Included screens and behaviour

- Home: search, coffee categories, popular drinks and product cards.
- Coffee details: description, rating, size selection and quantity selector.
- Favorites: add/remove drinks using the heart action.
- Cart: size-aware line items, quantity updates, remove action, subtotal and demo delivery fee.
- Profile: working light/dark theme toggle and app information.
- Navigation: bottom navigation between Home, Favorites, Cart and Profile; detail screen opens from a product card.

The menu and cart are in-memory demo data. No login, online payment, ordering backend, API, Firebase, database or external image hosting is configured. The app can be opened and used without adding API keys.

## Tech stack

- Kotlin 1.9.25
- Jetpack Compose + Material 3
- Navigation Compose 2.8.5
- Lifecycle ViewModel + StateFlow
- Compose compiler 1.5.15 / Gradle 8.9 / Android Gradle Plugin 8.7.3
- Min SDK 24, Compile/Target SDK 35, Java 17

## Open in Android Studio

1. Extract `CoffeeApp_Project.zip` completely.
2. Open Android Studio and choose **Open**.
3. Select the extracted `CoffeeApp` folder (the folder containing `settings.gradle.kts`). Do not select the `app` subfolder.
4. Allow Gradle Sync to finish. The first sync needs an internet connection to download Gradle and Android dependencies.
5. Choose an Android emulator or connect an Android phone, then press **Run**.

Recommended Android Studio: a recent stable version with Android SDK Platform 35 installed. Android Studio may offer to install missing SDK components; accept those prompts.

## Package structure

```text
CoffeeApp/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/coffeeapp/
│       │   │   ├── MainActivity.kt
│       │   │   ├── domain/
│       │   │   │   ├── model/       # Coffee, CartItem
│       │   │   │   └── repository/  # Sample coffee catalogue
│       │   │   └── ui/
│       │   │       ├── components/  # Reusable UI elements
│       │   │       ├── navigation/  # Bottom bar and NavHost
│       │   │       ├── screens/     # Home, detail, favourites, cart, profile
│       │   │       ├── theme/       # Colours and Material theme
│       │   │       └── viewmodel/   # State and app actions
│       │   └── res/values/strings.xml
│       └── test/                    # Basic unit test
├── gradle/wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Notes about the supplied tutorial and Drive resources

The linked video is titled **Build a Modern Coffee App - Jetpack Compose Course For Beginners (2026)** by Neat Roots and has a listed runtime of **5:36:27**. The public description identifies Compose layouts, state management, navigation, theming and reusable components as learning areas. Chapter-by-chapter timestamps were not exposed by the accessible video listing, so this project does not claim invented timestamps or a timestamp-perfect reconstruction.

The Google Drive folder was not readable through the available connection in this session. The app therefore uses local emoji-based artwork placeholders and sample product data. Replace the artwork in `ui/components/CoffeeArtwork.kt` with the supplied image assets if/when they are available locally.

## Hinglish comments

Important Kotlin files include Hinglish comments describing the purpose of the class and the main logic. Read the ViewModel first to understand how UI state is shared, then follow `CoffeeApp.kt` to see how navigation connects the screens.

## Gradle wrapper note

This ZIP includes a small Java bootstrap launcher in `gradle/wrapper/gradle-wrapper.jar` plus its readable source in `tools/wrapper/GradleWrapperMain.java`. It downloads the official Gradle 8.9 distribution from `services.gradle.org` only when it is not already cached on your computer. It does not bundle Gradle itself. Android Studio will still need internet access for the Android Gradle Plugin and library dependencies on first sync.

## Verification note

The Android manifest XML was parsed successfully, the domain model and sample repository Kotlin sources compiled successfully, and the ZIP archive was integrity-tested. A complete Android Gradle build was not run in this environment because Android SDK components are not installed here and external downloads are blocked. Run the first full Gradle Sync/Build in Android Studio on a machine with internet access.
