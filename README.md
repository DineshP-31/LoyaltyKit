# LoyaltyKit

A white-label loyalty app: **one Kotlin Multiplatform codebase, three branded apps** on Android and iOS,
with a shared Compose Multiplatform UI, MVVM and Clean Architecture.

| Brand | id | Android applicationId / iOS bundle id | Loyalty rule |
|---|---|---|---|
| Bean House (coffee) | `coffee` | `com.beanhouse.loyalty` | Stamps: 9 stamps, 10th coffee free |
| Olive Table (restaurant) | `restaurant` | `com.olivetable.rewards` | Points: 10 pts per £1, free dessert at 500, dinner for two at 1000 |
| Sharp Cuts (barber) | `barber` | `com.sharpcuts.loyalty` | Visits: 6th haircut free, visits expire after 365 days |

> **Status:** the app runs end to end, but on sample data. Debug builds sign in through an in-app mock, the loyalty
> card is always fake, and the server URLs are placeholders, so **release builds can't sign in yet**.
> See [What's left to do](#whats-left-to-do).

**Contents:** [Quick start](#quick-start) · [Features](#features) · [Tech stack](#tech-stack) ·
[Architecture](#architecture) · [Backend and sign-in](#backend-and-sign-in) · [Brands](#brands) ·
[Building](#building) · [Testing](#testing) · [Common changes](#common-changes) ·
[Troubleshooting](#troubleshooting) · [What's left to do](#whats-left-to-do)

## Quick start

You need the Android SDK (for Android) and, on a Mac, Xcode with the iOS 18.2 SDK or later plus XcodeGen (for iOS).
Gradle runs on JDK 21 and downloads it if it's missing.

```bash
./gradlew :androidApp:installCoffeeDebug     # install Bean House on a running emulator or phone
```

Then sign in with the demo account, or register any account:

| Email | Password |
|---|---|
| `demo@loyalty.example` | `password` |

## Features

```
Splash ──┬── saved session ──► Home
         └── signed out ─────► Login ◄──► Register
                                 └───────────┴──► Home
```

Once you reach Home, Back leaves the app instead of returning to Splash or Login.

**Splash**
- Shows the brand logo with an entrance animation for at least one second while the app starts.
- Opens Home if there is a saved session, otherwise Login.
- When signed in, it loads the loyalty card in advance. If that fails, it shows an error with a retry button.

**Login**
- Email and password, with a Show/Hide button and support for the system's password autofill.
- Checks that the email looks valid and the password isn't empty before calling the server.
- Explains what went wrong: wrong email or password, no connection, or an unexpected error.

**Register**
- Name, email, password (at least 8 characters) and password confirmation. Each problem appears under its field.
- Reports when the email already has an account. After registering, the customer is signed in and goes to Home.

**Home**
- Greets the customer and shows the card for the brand's rule: a stamp grid, a visit grid with days until expiry,
  or a points balance with progress towards each reward tier.
- Shows a banner when a reward can be claimed.
- Pull to refresh. If a refresh fails, the last card stays on screen.
- "Show my QR code" is a placeholder and does nothing yet.

**Everywhere**
- Light and dark themes for every brand, with text contrast checked by tests.
- The session is stored encrypted, so customers stay signed in after closing the app.
- Phones and tablets.

## Tech stack

| Area | Library |
|---|---|
| Language and UI | Kotlin Multiplatform, Compose Multiplatform, Material 3 |
| Navigation | JetBrains Navigation Compose, with type-safe destinations |
| Dependency injection | Koin |
| Networking | Ktor client (OkHttp on Android, Darwin on iOS) with kotlinx.serialization |
| Async | Kotlin coroutines and Flow |
| Secure storage | Android Keystore (AES-GCM), iOS Keychain |
| Tests | kotlin.test, Ktor MockEngine, Compose UI Test, Robolectric |

Android 7.0 (API 24) and iOS 18.2 are the minimum versions. Every library version is in `gradle/libs.versions.toml`.

## Architecture

### Modules

```
core/domain         Pure Kotlin. Models, repository contracts (LoyaltyRepository, AuthRepository), form validation,
                    use cases
core/data           Ktor client, ApiEnvironment (debug/prod URLs), DefaultAuthRepository, encrypted session storage,
                    FakeLoyaltyRepository (Ktor-backed one later)
core/designsystem   Semantic tokens, LoyaltyTheme, Brand contract, themeable components
feature             Screens, one package each: splash, auth/login, auth/register, home
shared/app          LoyaltyApp(brand, isDebug): DI startup, theme, navigation; LoyaltyBrand + BrandScreens contracts
brand/coffee        Tokens, Fraunces font, logo/stamp vectors, BrandConfig, iOS BrandKit framework
brand/restaurant    Tokens, Cormorant Garamond font, ..., iOS BrandKit framework
brand/barber        Tokens, Oswald font, ..., custom Home screen, iOS BrandKit framework
androidApp          Android application, one product flavor per brand
iosApp              XcodeGen spec (project.yml) → one Xcode project with a target and scheme per brand
```

Dependencies point inwards: `feature → domain + designsystem`, `data → domain`. `domain` and `designsystem` depend
on none of our modules, so screens never see Ktor or storage classes. `shared/app` wires everything together. The
brand modules and the platform apps are the outermost ring: they're the only things that depend on `shared/app`.

### How a screen is built

Every screen in `feature` has the same parts. For Login:

| File | Role |
|---|---|
| `LoginContract.kt` | `LoginUiState` (what to show), `LoginAction` (what the user did), `LoginEvent` (one-off navigation) |
| `LoginViewModel.kt` | Turns actions into state and events by calling use cases |
| `LoginScreen.kt` | `LoginRoute` connects the ViewModel; `LoginScreen` only draws the state, so brands can replace it |

### What happens when you sign in

```
LoginScreen ─► LoginViewModel ─► LoginUseCase ─► AuthRepository          (contract, core/domain)
                                                       ▲
                                             DefaultAuthRepository       (core/data)
                                              ├─ AuthApi: KtorAuthApi or MockAuthApi
                                              └─ SessionStorage ─► SecureStore: Keystore or Keychain
```

`DefaultAuthRepository` turns HTTP statuses and connection failures into an `AuthException`, which the ViewModel
turns into a message. Nothing outside `core/data` deals with HTTP.

### Dependency injection

Each layer has a Koin module: `domainModule`, `dataModule(environment)`, `splashModule`, `authModule`, `homeModule`
and the brand's own `koinModule`. `appModules()` in `shared/app` collects them, and `rememberPlatformModule()` adds
the platform's `SecureStore`.

## Backend and sign-in

### Debug and prod URLs

Both URLs are in `core/data/src/commonMain/kotlin/com/yourcompany/loyalty/core/data/remote/ApiEnvironment.kt`:

| Build | Environment | Base URL (placeholder) | Sign-in calls |
|---|---|---|---|
| Debug | `ApiEnvironment.Debug` | `https://api-debug.loyaltykit.example/v1/` | Answered in the app by `MockAuthApi` |
| Release | `ApiEnvironment.Prod` | `https://api.loyaltykit.example/v1/` | Sent to the server |

Android chooses with `BuildConfig.DEBUG`, iOS with the framework's build type (Xcode's Debug/Release).

To connect your server, replace the URLs and set `useMockApi = false` on `Debug`. Keep the trailing slash, and don't
start request paths with `/`, or the `/v1/` part is dropped.

Accounts registered with the mock are forgotten when the app restarts, but the signed-in session is kept.

### API contract

This is an assumed contract. If your API differs, change `AuthDtos.kt` and `KtorAuthApi.kt`.

| Call | Request body | Success (2xx) | Errors |
|---|---|---|---|
| `POST auth/login` | `{email, password}` | `{accessToken, user: {id, name, email}}` | 401 wrong credentials |
| `POST auth/register` | `{name, email, password}` | same as login | 409 email already registered |

Both send JSON, with the brand's tenant id in an `X-Tenant-Id` header. `HttpClientFactory.kt` sets up the shared
Ktor client: base URL, JSON, a 10-second connection timeout and a 30-second request timeout.

### Session

The access token and user are saved together. On Android they're encrypted with a key that never leaves the Keystore;
on iOS they're in the Keychain and are discarded when the app is reinstalled. A session that can't be read counts as
signed out. The token isn't sent with any request yet, because sign-in and registration are the only real API calls.

## Brands

### How a brand plugs in

Each brand module exposes one object implementing `LoyaltyBrand` (in `shared/app`):

- `tokens(darkTheme)` from `core/designsystem`'s `Brand` interface returns light **and** dark `BrandTokens`:
  colours, typography, shapes, spacing, assets and component styles.
- `koinModule` provides the brand's `BrandConfig` (tenant id, display name, loyalty rule).
- `screens: BrandScreens` is optional. Override `Splash`, `Login`, `Register` and/or `Home` to give the brand its own layout,
  while keeping the shared ViewModel, state and actions. Sharp Cuts overrides `Home` to show how this works.

Shared code never uses raw hex values or font files. It reads `LoyaltyTheme.colors`, `.typography`, `.shapes`,
`.spacing`, `.assets` and `.components`. `LoyaltyTheme` also maps the tokens onto `MaterialTheme`.

### Adding a fourth brand

1. Copy `brand/coffee` to `brand/<id>`, rename the package and the `*Brand` object, then change the tokens,
   font, logo and `BrandConfig`. Add sample data for the tenant in `FakeLoyaltyRepository`, or point it at the real API.
2. `include(":brand:<id>")` in `settings.gradle.kts`.
3. Android: add a flavor and a `"<id>Implementation"(projects.brand.<id>)` line in `androidApp/build.gradle.kts`.
   Then add `src/<id>/kotlin/CurrentBrand.kt` and `src/<id>/res` (colors, values-night/colors, `ic_launcher_foreground`).
4. iOS: add `iosApp/Brands/<Name>.xcconfig` and `iosApp/Brands/<Name>/` (Info.plist + Assets.xcassets),
   plus a target and scheme in `iosApp/project.yml`. Then run `xcodegen`.

## Building

### Android

```bash
./gradlew :androidApp:assembleCoffeeDebug
./gradlew :androidApp:assembleRestaurantDebug
./gradlew :androidApp:assembleBarberDebug
# install on a device/emulator: installCoffeeDebug, installRestaurantDebug, installBarberDebug
```

In Android Studio, pick the flavor in *Build Variants* (`coffeeDebug`, `restaurantDebug`, `barberDebug`).

### iOS

The Xcode project is **generated** from `iosApp/project.yml` with [XcodeGen](https://github.com/yonaskolb/XcodeGen)
and isn't committed. Don't edit `LoyaltyKit.xcodeproj` by hand, because the next `xcodegen` run will overwrite it.

```bash
brew install xcodegen          # once
cd iosApp && xcodegen          # (re)generate LoyaltyKit.xcodeproj; rerun after editing project.yml or adding files
open LoyaltyKit.xcodeproj      # then choose the Coffee, Restaurant or Barber scheme
```

From the command line:

```bash
cd iosApp && xcodegen
xcodebuild -project LoyaltyKit.xcodeproj -scheme Coffee     -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' build
xcodebuild -project LoyaltyKit.xcodeproj -scheme Restaurant -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' build
xcodebuild -project LoyaltyKit.xcodeproj -scheme Barber     -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' build
```

How it fits together: each target's xcconfig (`iosApp/Brands/<Brand>.xcconfig`) sets `KMP_MODULE`, for example
`:brand:coffee`. A pre-compile Run Script runs `./gradlew $KMP_MODULE:embedAndSignAppleFrameworkForXcode`.
That builds the brand's static framework, which every brand names `BrandKit`, so the shared Swift sources in
`iosApp/Sources` always `import BrandKit` and call `MainViewControllerKt.MainViewController()`.

Only Apple-silicon simulators are supported (`iosSimulatorArm64`). The project excludes x86_64 simulator slices.

## Testing

```bash
./gradlew allTests        # every module: Android tests on the JVM, plus the iOS simulator. No emulator needed
```

| What | Where |
|---|---|
| Loyalty rules, form validation, use cases | `core/domain` |
| Auth repository against a mock Ktor engine, session storage, fake loyalty repository | `core/data` |
| Splash, Login, Register and Home ViewModels | `feature` |
| UI tests and Koin wiring for each environment | `shared/app` |
| WCAG contrast (at least 4.5:1 for all text, light and dark) | `brand/*` |

### UI tests

UI tests live in `shared/app/src/commonTest` and are written once for both platforms. Extend `UiTest` when adding more.

- `AuthFlowUiTest` drives sign-in and registration through the real navigation, ViewModels and repositories, with
  the mock API.
- `AuthScreensUiTest` checks the Login and Register screens on their own.

```bash
./gradlew :shared:app:testAndroidHostTest          # Android, with Robolectric
./gradlew :shared:app:iosSimulatorArm64Test        # iOS simulator
```

### On an Android emulator or phone

The same UI tests also run on a device, as do the `KeystoreSecureStore` tests, which need a real Android Keystore.
`allTests` doesn't include these. Start and unlock a device first:

```bash
./gradlew :shared:app:connectedAndroidDeviceTest :core:data:connectedAndroidDeviceTest
# with several devices connected, pick one from `adb devices`:
ANDROID_SERIAL=emulator-5554 ./gradlew :shared:app:connectedAndroidDeviceTest
```

The UI test report is `shared/app/build/reports/androidTests/connected/androidMain/index.html`.

## Common changes

**Add an API call.** Create DTOs and an API class next to `KtorAuthApi`, taking the shared `HttpClient`. Add a
repository contract in `core/domain`, implement it in `core/data`, and bind both in `dataModule`.

**Add a screen.** Create a package in `feature` with a contract, ViewModel, screen and Koin module. Then, in
`shared/app`, add a destination in `Destinations.kt`, a `composable` in `LoyaltyNavHost`, the module in
`appModules()`, and a function in `BrandScreens` so brands can override it.

**Change text.** Shared text is in `feature/src/commonMain/composeResources/values/strings.xml`. Sharp Cuts' Home has
its own in `brand/barber`. Write apostrophes as `'`, not `\'`: Compose would show the backslash.

**Change a brand's look.** Edit its `*Colors.kt` and `*Brand.kt` in `brand/<id>`, then run `allTests` to check contrast.

## Troubleshooting

| Problem | Cause and fix |
|---|---|
| Release build says "We couldn't connect" on Login | The prod URL is still a placeholder. Set it in `ApiEnvironment.kt`. |
| Login never appears | You're still signed in. Clear the app's data or reinstall it. |
| A registered account stopped working in debug | The mock forgets accounts on restart. Use the demo account or register again. |
| Home shows a different name from the account | The loyalty card is sample data. |
| UI tests fail on an emulator | It may be locked. Unlock it, or use an emulator without a PIN. |
| New files don't show up in Xcode | Run `cd iosApp && xcodegen` again. |

## What's left to do

**Before release**

- **Auth backend:** set the real URLs in `ApiEnvironment` and turn off `Debug.useMockApi`.
- **Loyalty backend:** replace `FakeLoyaltyRepository` with a Ktor-backed implementation, send the access token with
  its requests, and bind it in `core/data`'s `dataModule`.
- **Signing (Android):** `signingConfigs` in `androidApp/build.gradle.kts` is a TODO that reads keystore
  details from environment variables. Never commit keystores or passwords.
- **Signing (iOS):** set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`, or `DEVELOPMENT_TEAM` per brand.
  Register the three bundle ids in your Apple Developer account.
- **Real artwork:** the logos, stamp icons, launcher icons and App Store icons are simple placeholder vectors.
  Replace `brand/<id>/src/commonMain/composeResources/drawable/{logo,stamp}.xml`,
  `androidApp/src/<flavor>/res/drawable/ic_launcher_foreground.xml` and
  `iosApp/Brands/<Brand>/Assets.xcassets/{AppIcon,LaunchLogo}`.
- **Fonts:** Fraunces, Cormorant Garamond and Oswald (SIL Open Font License) are bundled. Their licences are in
  `brand/<id>/FONT-LICENSE-*-OFL.txt`. Ship those notices with the apps, for example on an About/licences screen.

**Not built yet**

- **Sign-out:** there's no button for it.
- **Password reset and token refresh.**
- **QR code:** the "Show my QR code" button doesn't do anything yet (`HomeAction.ShowQrCode`).
- **Refresh errors in Sharp Cuts:** its custom Home doesn't show a message when a refresh fails; the default Home does.
- **iOS Keychain tests:** `KeychainSecureStore` has no automated test.
