# Kampüs Akıllı E-Scooter Kiralama Sistemi

Üniversite kampüsü içerisindeki **E-Scooter**, **E-Bisiklet** ve **Hızlı Scooter** filosunu yönetmek, öğrencilere QR kod veya kampüs istasyon haritası üzerinden hızlı kiralama sunmak amacıyla **Java Spring Boot**, **JdbcTemplate** ve **SQLite** teknolojileriyle geliştirilmiş tam Türkçe web uygulamasıdır.

---

## Projenin Amacı ve Özellikleri

- **Kampüs İstasyon Haritası (`/kampus` ve `/`):** Tüm kampüs durakları kartlar halinde listelenir; araçların tipi, renkli batarya seviyesi ve dakikalık/açılış tarifesi görüntülenir. Bataryası `%15` altında olan veya bakiyesi yetersiz araçlar Türkçe uyarı ile kiralanamaz.
- **QR Kod Merkezi (`/qr` ve `/arac/{aracKodu}`):** Sistemdeki her araç için ZXing ile otomatik PNG QR kod üretilir (`http://<host>:8080/arac/{aracKodu}`). QR kodlar indirilebilir veya doğrudan açılarak tek tuşla sürüş başlatılabilir.
- **Canlı Sürüş Ekranı (`/surus`):** Aktif kiralaması bulunan öğrenciler otomatik olarak canlı sürüş ekranına yönlendirilir. Ekranda canlı kronometre, geçen dakika, ham ve `%20` indirimli tahmini tutar, kalan batarya ve sunum testleri için **"Hızlı Test: +10 Dk İlerle"** butonu bulunur.
- **Yönetici ve Bakım Paneli (`/admin`):** Sadece `ADMIN` rolünün erişebildiği panelde özet istatistik kartları (Toplam Araç, Aktif Sürüş, Düşük Bataryalı Araç, Toplam Ciro), tek tıkla **"Şarj Et (%100)"**, **"Bakıma Al / Aktif Et"**, yeni araç/istasyon ekleme formları ve son kiralamalar geçmişi yer alır.
- **Öğrenci Cüzdanı:** Üst menüde yer alan **"Bakiye Yükle (+50 TL)"** ve ana paneldeki cüzdan bölümü ile bakiye yüklenebilir.

---

## Kullanılan Teknolojiler

| Teknoloji | Sürüm / Açıklama |
| :--- | :--- |
| **Java / Spring Boot** | Java 17+ (JDK 25 uyumlu) / Spring Boot 4.0.10 (`spring-boot-starter-webmvc`) |
| **Veri Erişimi** | Spring `JdbcTemplate` + `sqlite-jdbc` (3.49.1.0) |
| **Veritabanı** | SQLite (`kampus_scooter.db` - otomatik tablo ve veri kurulumu) |
| **Arayüz Motoru** | Thymeleaf + Özel Responsive CSS |
| **QR Kod Üretimi** | Google ZXing (`core` & `javase` 3.5.3) |
| **Güvenlik** | `HttpSession` + `AuthInterceptor` rol bazlı erişim kontrolü |

---

## Nesne Tabanlı Programlama (OOP) Mimarisi (`com.kampus.scooter.model`)

### 1. Arayüzler (Interfaces)
- **`Kiralanabilir`**: `kiralamayiBaslat()` ve `kiralamayiBitir()` sözleşmelerini tanımlar.
- **`SarjEdilebilir`**: `bataryaDoldur()` sözleşmesini tanımlar.

### 2. Soyut Sınıf, Kapsülleme ve Çok Biçimlilik (`MikroArac`)
`abstract class MikroArac implements Kiralanabilir, SarjEdilebilir`:
- **Kapsülleme (Encapsulation):** `id`, `aracKodu`, `bataryaYuzdesi`, `durum`, `mevcutIstasyonId` alanları `private` tanımlıdır. `setBataryaYuzdesi(int)` bataryanın `0–100` aralığında kalmasını doğrular; `kiralamayiBaslat()` bataryanın en az `%15` ve durumun `Müsait` olmasını denetler.
- **Çok Biçimlilik (Polymorphism):** `abstract double ucretHesapla(int dakika)` ve `abstract int bataryaTuket(int dakika)` metotları alt sınıflar tarafından `@Override` edilir:

| Alt Sınıf | DB Tipi | Açılış Ücreti | Dakika Ücreti | Batarya Tüketimi |
| :--- | :--- | :--- | :--- | :--- |
| **`EScooter`** | `SCOOTER` | `5.00 TL` | `2.50 TL / dk` | Standart (`%1 / dk`) |
| **`EBisiklet`** | `BISIKLET` | `8.00 TL` | `3.00 TL / dk` | Düşük (`%0.5 / dk`) |
| **`HizliScooter`** | `SPORT` | `10.00 TL` | `4.00 TL / dk` | Yüksek (`%2 / dk`) |

### 3. Kullanıcı Kalıtımı (`Kullanici`)
- **`Kullanici`** (soyut üst sınıf): Ortak kimlik, rol ve çok biçimli `indirimliUcretHesapla(double hamUcret)` metodu.
- **`Ogrenci extends Kullanici`**: `bakiye` yönetimi (`bakiyeEkle`, `bakiyeDus`) ve tüm sürüşlerde otomatik **`%20` öğrenci indirimi**.
- **`Yonetici extends Kullanici`**: `ADMIN` yetkisi ile filo, istasyon, şarj ve bakım yönetimi.

---

## Veritabanı Şeması (`kampus_scooter.db`)

Uygulama başlatıldığında `DatabaseInitializer` tarafından aşağıdaki 4 tablo ve örnek veriler otomatik oluşturulur:

1. **`kullanicilar`** (`id`, `kullanici_adi`, `sifre`, `ad_soyad`, `rol` [`OGRENCI`/`ADMIN`], `bakiye`)
2. **`istasyonlar`** (`id`, `istasyon_adi`, `konum_aciklama`, `kapasite`)
   - Başlangıç durakları: *Mühendislik Fakültesi*, *Merkez Kütüphane*, *Yemekhane*, *KYK Yurtları*
3. **`araclar`** (`id`, `arac_kodu`, `tip` [`SCOOTER`/`BISIKLET`/`SPORT`], `batarya_yuzdesi`, `durum` [`Müsait`/`Kullanımda`/`Şarjda`], `istasyon_id`)
   - Başlangıçta 10 örnek araç (`KMP-SP-302` aracı `%10` düşük batarya ve `Şarjda` durumundadır)
4. **`kiralamalar`** (`id`, `kullanici_id`, `arac_id`, `baslangic_istasyon_id`, `bitis_istasyon_id`, `dakika`, `toplam_ucret`, `durum` [`Aktif`/`Tamamlandı`], `tarih`)

---

## Güvenlik ve Rotalar

`AuthInterceptor` tüm isteklerde `HttpSession` oturumunu doğrular:
- Oturum açmamış kullanıcılar otomatik olarak `/login` sayfasına yönlendirilir.
- `OGRENCI` rolündeki kullanıcılar `/admin` ve alt rotalarına erişemez (HTTP `403 Forbidden` — `yetkisiz.html`).

| Rota | Açıklama |
| :--- | :--- |
| `/login` | Giriş ekranı ve örnek test kullanıcıları bilgi kutusu |
| `/` | Ana kontrol paneli (aktif sürüş varsa `/surus` yönlendirmesi) |
| `/kampus` | Kampüs istasyon kartları ve araç listesi |
| `/qr` | Tüm araçlar için QR kod merkezi ve PNG indirme |
| `/arac/{aracKodu}` | QR ile açılan araç detay ve tek tuşla sürüş başlatma sayfası |
| `/surus` | Canlı kronometre, `+10 Dk İlerle` test butonu ve sürüş bitirme |
| `/admin` | Sadece `ADMIN` rolüne açık filo, şarj, bakım ve istasyon paneli |

---

## Çalıştırma ve Test Hesapları

### Hızlı Başlatma (Windows)
Proje kök dizinindeki **`baslat.bat`** dosyasına çift tıklayın. Betik, sistem `PATH` değişkeninde Java tanımlı olmasa bile kurulu JDK/JRE dizinlerini otomatik tespit eder ve uygulamayı **8080** portunda başlatır.

### Maven ile Çalıştırma ve Test
```bash
mvn clean package
java -jar target/kampus-scooter-sistemi-1.0.0.jar
```

### Giriş Bilgileri (`http://localhost:8080/login`)

| Rol | Ad Soyad | Kullanıcı Adı | Şifre | Açıklama |
| :--- | :--- | :--- | :--- | :--- |
| **Öğrenci (`OGRENCI`)** | MUHAMMED NUR ELAMMAR | `ogrenci1` | `1234` | `150.00 TL` başlangıç bakiyesi, `%20` öğrenci indirimi |
| **Yönetici (`ADMIN`)** | AWES MADNİE | `admin` | `1234` | Filo, istasyon, şarj ve bakım yönetim paneli |
