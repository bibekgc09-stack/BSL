# SocialShopApp — Android Kotlin (Native) 🛍️👥

**Pure native Android app — Kotlin + Jetpack Compose + Material 3.**
React Native/Expo wala purana version isse replace ho gaya hai.
Is APK ko koi Metro server nahi chahiye — phone me seedha install karo, app chalega.

## ✨ Features

- **Follow / Unfollow** — users aur shops dono ko (neela button → Following)
- **Home feed** — products with photos, rating, price
- **Shop screen** — har card pe "Follow Shop" + "Add to Cart"
- **Product detail** — badi photo, shop info, Follow Shop, Add to Cart, Buy Now
- **Cart** — quantity +/−, remove, total, checkout (demo order dialog)
- **Profile** — avatar, followers/following stats, followed shops list (unfollow yahi se)
- **Bottom navigation** — Home / Shop / Cart (badge count ke saath) / Profile
- **Design** — Material 3, har card pe proper elevation (4–8dp shadows), rounded corners

## 🛠️ Tech Stack

| Cheez | Version |
|---|---|
| Kotlin | 2.0.21 |
| Jetpack Compose + Material 3 | Compose BOM 2024.09.03 |
| Android Gradle Plugin | 8.7.3 |
| Gradle | 8.9 |
| Java | 17 |
| minSdk / targetSdk | 24 / 34 (compileSdk 35) |
| Image loading | Coil Compose 2.7.0 |
| Package name | `com.bibekgc09stack.socialshop` |

## 📁 Project Structure

```
BSL-Kotlin (repo root)
├── settings.gradle.kts
├── build.gradle.kts            # plugin versions (AGP, Kotlin, Compose)
├── gradle.properties
├── app/
│   ├── build.gradle.kts        # android config + dependencies
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/bibekgc09stack/socialshop/
│           ├── MainActivity.kt          # app entry + bottom nav
│           ├── data/Models.kt           # User, Product, CartLine + mock data
│           └── ui/
│               ├── AppState.kt          # follow + cart state logic
│               ├── theme/Theme.kt       # Material 3 colors
│               ├── components/
│               │   ├── AppHeader.kt     # neela header (elevation)
│               │   ├── FollowButton.kt  # Follow/Following button
│               │   ├── ProductCard.kt   # product card (elevation 6dp)
│               │   └── CartItemCard.kt  # cart row
│               └── screens/
│                   ├── HomeScreen.kt
│                   ├── ShopScreen.kt
│                   ├── CartScreen.kt
│                   ├── ProductDetailScreen.kt
│                   └── ProfileScreen.kt
└── .github/workflows/build-apk.yml   # APK build workflow
```

## 🚀 APK Download (GitHub Actions)

1. Repo ke **Actions** tab me jao → **Build APK (Kotlin)**
2. Latest successful run kholo → neeche **Artifacts** me `SocialShopApp-APK-Kotlin-Release.zip` download karo
3. Zip extract karo → `app-release.apk` phone me install karo 📱

Har `main` branch push pe APK auto ban jata hai (bina kisi token/secret ke).

## 💻 Local me chalana

```bash
# Android Studio me project folder kholo, ya terminal se:
gradle assembleRelease     # release APK banega (debug key se signed, installable)
# APK location:
# app/build/outputs/apk/release/app-release.apk

gradle assembleDebug       # debug APK
gradle installDebug        # phone/emulator connected ho to install
```

Zaroori tools: **JDK 17** + **Android SDK platform 35**.

## 📝 Note

- Release APK abhi **debug keystore** se signed hai taaki seedha install ho sake.
  Play Store pe daalna ho to apni release keystore bana kar `app/build.gradle.kts` me `signingConfigs` me lagana.
- Data abhi demo (mock) hai — backend lagana ho to `MockData` ko API calls se replace karna hoga.

---

**Made by [@bibekgc09-stack](https://github.com/bibekgc09-stack)** — ab Android Kotlin (KT) me! 🚀
