<div align="center">
  <h1>Su Terazisi 📐</h1>
  <p><strong>A Modern, Offline-First Precision Spirit Level App</strong><br><em>Modern, Çevrimdışı ve Hassas Su Terazisi Uygulaması</em></p>
  <br>

  <img src="github_showcase.png" alt="Su Terazisi GitHub Showcase" width="100%">
  <br><br>

  [![Android](https://img.shields.io/badge/ANDROID-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
  [![Kotlin](https://img.shields.io/badge/KOTLIN-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
  [![Jetpack Compose](https://img.shields.io/badge/JETPACK%20COMPOSE-4285F4?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/jetpack/compose)
  [![Navigation 3](https://img.shields.io/badge/NAVIGATION-3-4285F4?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/guide/navigation)
  [![Material 3](https://img.shields.io/badge/MATERIAL-3-7F52FF?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io/)<br>
  [![Version](https://img.shields.io/badge/VERSION-V1.0.0-007EC6?style=for-the-badge)](https://github.com/gokcank/SuTerazisi)
  [![License](https://img.shields.io/badge/LICENSE-MIT-4c1?style=for-the-badge)](LICENSE)
</div>

---

## 🇬🇧 English

### Overview
**Su Terazisi (Spirit Level)** is a modern, privacy-first, offline-first Android application designed to measure surface inclination and tilt with high precision. Powered by the device's built-in accelerometer, it provides intuitive visual, haptic, and acoustic feedback for home improvement, woodworking, construction, and everyday leveling tasks.

### Features
* **Dual Surface Measurement Modes:**
  * **2D Circular Bullseye Level:** Perfect for measuring flat surfaces (tables, floors, countertops) along both X and Y axes simultaneously.
  * **1D Horizontal Cylinder Bar:** Automatically adapts in landscape orientation for easy edge-to-edge leveling.
* **Hold / Freeze Screen:** Lock the measurement readings instantly so you can read values comfortably in awkward or hard-to-see positions.
* **Angle & Percentage Display:** Seamlessly toggle between angle degrees (`°`) and slope pitch percentage (`%`).
* **Zero Calibration:** Calibrate the zero point on flat surfaces to offset any physical camera bump or device casing imbalance.
* **Audio & Haptic Feedback:** Receive subtle haptic vibration and optional gentle audio tone feedback when perfect zero alignment is achieved.
* **First-Run Onboarding:** Interactive multi-step guide explaining accuracy tips, hold features, and surface calibration.
* **Offline First & Privacy:** Performs 100% of calculations on-device. No internet connection required, no tracking, and no external data transmission.
* **Modern UI/UX:** Built with Jetpack Compose, Material 3, dynamic dark/light theme support, and full English / Turkish localization.

### Tech Stack
* **Language:** Kotlin
* **UI Framework:** Jetpack Compose, Material 3, Navigation 3
* **Architecture:** MVVM (Model-View-ViewModel)
* **Asynchronous:** Kotlin Coroutines & StateFlow
* **Sensors & System Hardware:** Android Sensor API (`Sensor.TYPE_ACCELEROMETER`), `ToneGenerator`, `Vibrator`
* **Local Storage:** Android Shared Preferences for persistent settings and calibration offsets
* **Min SDK:** 24 · **Target SDK:** 36

### Privacy & Security
All configuration options and secrets are kept safe and decoupled from version control. The app runs completely offline without requesting any invasive permissions or internet access. Bug reporting includes diagnostic device logcat excerpts (`logcat -d -t 100`) directly formatted for email export, keeping user data under explicit user control at all times.

---

## 🇹🇷 Türkçe

### Genel Bakış
**Su Terazisi**, yüzey eğimlerini ve açılarını yüksek hassasiyetle ölçmek için tasarlanmış modern, gizlilik odaklı ve tamamen çevrimdışı çalışan bir Android uygulamasıdır. Cihazın kendi ivmeölçer sensörünü kullanarak ev tadilatı, mobilya montajı, inşaat ve günlük hizalama işlerinde görsel, titreşimli ve sesli geri bildirimler sunar.

### Özellikler
* **Çift Yüzey Ölçüm Modu:**
  * **2D Dairesel Terazi:** Masa, zemin veya tezgâh gibi düz yüzeylerde X ve Y eksenlerini eşzamanlı olarak ölçer.
  * **1D Yatay Çubuk Terazi:** Cihaz yatay konuma getirildiğinde otomatik olarak genişletilmiş yatay çubuk moduna geçer.
* **Ekran Dondurma (Hold):** Zor veya görünmesi güç açılarda ölçüm yaparken değerleri ekranda sabitleyip daha sonra rahatça inceleyin.
* **Derece ve Yüzde Gösterimi:** Açı göstergesini derece (`°`) ile eğim yüzdesi (`%`) arasında kolayca değiştirin.
* **Sıfır Kalibrasyon:** Cihazın kamera çıkıntısından veya kılıfından kaynaklanan sapmaları sıfırlamak için düz bir masada kalibre edin.
* **Sesli ve Titreşimli Geri Bildirim:** Tam sıfır dengesine ulaşıldığında kulak tırmalamayan kibar bir bip sesi ve hafif titreşimle bilgilendirilin.
* **İlk Kurulum Rehberi (Onboarding):** Ölçüm doğruluğu, ekran sabitleme ve kalibrasyon adımlarını tanıtan 3 aşamalı karşılama ekranı.
* **Çevrimdışı & Gizlilik Odaklı:** Tüm hesaplamaları %100 cihaz üzerinde gerçekleştirir. İnternet bağlantısı gerektirmez, veri takibi yapmaz.
* **Modern Arayüz (UI/UX):** Jetpack Compose, Material 3, açık/koyu tema ve Türkçe/İngilizce dil seçeneği.

### Kullanılan Teknolojiler
* **Dil:** Kotlin
* **Arayüz:** Jetpack Compose, Material 3, Navigation 3
* **Mimari:** MVVM (Model-View-ViewModel)
* **Asenkron İşlemler:** Coroutines & StateFlow
* **Sensörler ve Donanım:** Android Sensor API (`Sensor.TYPE_ACCELEROMETER`), `ToneGenerator`, `Vibrator`
* **Yerel Depolama:** Ayarlar ve kalibrasyon değerleri için SharedPreferences
* **Min SDK:** 24 · **Target SDK:** 36

### Gizlilik & Güvenlik
Uygulama hiçbir gereksiz izin veya internet bağlantısı istemeden tamamen çevrimdışı çalışır. Hakkında sayfasındaki hata raporu aracı, teşhis amacıyla sadece son logcat çıktılarını (`logcat -d -t 100`) hazırlar ve kullanıcının onayı ile e-posta uygulamasına aktarır.

---

<div align="center">
  <img src="logo.png" alt="Su Terazisi Logo" width="120">
</div>
