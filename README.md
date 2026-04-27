# Müşteri Küresi (CustomerGlobe)

Android için interaktif 3D dünya küresi uygulaması.
Parmakla küreyi döndürürsün; bir ülkeye dokununca o ülkeye yaklaşır;
müşteri bulunan şehirlerde kırmızı iğneler görünür; iğneye dokununca
o şehirdeki müşteri listesi alttan çıkar; bir müşteri ismine dokununca
detay ekranı açılır.

## Mimari

- **Kotlin + Jetpack Compose** ile yazılmış native Android uygulaması.
- 3D küre, `WebView` içinde `globe.gl` (Three.js tabanlı) ile çiziliyor.
  Bu yaklaşım gerçek bir küre görünümü ve döndürme/zoom hissi verir,
  uydu görüntüsü dokusu kullanır.
- Müşteri verisi şimdilik `data/SampleData.kt` içinde sabit. Daha sonra
  bir REST API veya Room DB ile değiştirebilirsin.
- JS ↔ Kotlin köprüsü `web/GlobeBridge.kt` üzerinden çalışıyor.
  - JS → Kotlin: şehir/ülke tıklamaları
  - Kotlin → JS: müşteri listesinin küreye yüklenmesi, kameranın
    bir ülkeye/şehire uçurulması

## Çalıştırma

### Android Studio
1. `Open` ile bu klasörü aç (Hedgehog veya üstü önerilir).
2. İlk Gradle senkronizasyonu bağımlılıkları indirir.
3. `Run ▶` ile bir cihaz veya emülatörde çalıştır (API 26+).

### Komut satırı
```bash
./gradlew assembleDebug
# çıktı: app/build/outputs/apk/debug/app-debug.apk
```

> Not: `globe.gl`, `three.js` ve dünya doku görseli ilk açılışta
> internet üzerinden yüklenir (`unpkg.com` ve GitHub raw).
> Tamamen offline çalışması istenirse bunları `app/src/main/assets`
> altına kopyalayıp `globe.html` içindeki URL'leri yerel yollara
> çevir.

## Kendi müşterilerini eklemek

`app/src/main/java/com/customerglobe/app/data/SampleData.kt` dosyasındaki
listeye yeni `Customer` kayıtları ekle. Önemli alanlar:

- `cityId`: aynı şehirdeki müşterileri grupluyor (örn. `FR-PAR`).
- `lat`, `lng`: küre üzerindeki kırmızı iğnenin koordinatı.
- `countryCode`: ISO-2 (FR, DE, TR, US, JP …).

API'ye bağlamak istediğinde `CustomerRepository` sınıfını bir
`suspend fun fetchAll()` döndürecek şekilde değiştirip
`MainActivity` içinde Compose `LaunchedEffect` ile yükle.

## Branş

Çalışma branşı: `claude/globe-customer-app-5IjSY`
