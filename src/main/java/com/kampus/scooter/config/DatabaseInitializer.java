package com.kampus.scooter.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Uygulama baslangicinda SQLite tablolarini olusturur ve ornek kampüs verilerini yukler.
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        tablolariOlustur();
        baslangicVerileriniYukle();
    }

    private void tablolariOlustur() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS kullanicilar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kullanici_adi TEXT NOT NULL UNIQUE,
                    sifre TEXT NOT NULL,
                    ad_soyad TEXT NOT NULL,
                    rol TEXT NOT NULL CHECK (rol IN ('OGRENCI', 'ADMIN')),
                    bakiye REAL NOT NULL DEFAULT 0
                )
                """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS istasyonlar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    istasyon_adi TEXT NOT NULL UNIQUE,
                    konum_aciklama TEXT NOT NULL,
                    kapasite INTEGER NOT NULL DEFAULT 10
                )
                """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS araclar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    arac_kodu TEXT NOT NULL UNIQUE,
                    tip TEXT NOT NULL CHECK (tip IN ('SCOOTER', 'BISIKLET', 'SPORT')),
                    batarya_yuzdesi INTEGER NOT NULL CHECK (batarya_yuzdesi >= 0 AND batarya_yuzdesi <= 100),
                    durum TEXT NOT NULL CHECK (durum IN ('Müsait', 'Kullanımda', 'Şarjda')),
                    istasyon_id INTEGER,
                    FOREIGN KEY (istasyon_id) REFERENCES istasyonlar(id)
                )
                """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS kiralamalar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kullanici_id INTEGER NOT NULL,
                    arac_id INTEGER NOT NULL,
                    baslangic_istasyon_id INTEGER NOT NULL,
                    bitis_istasyon_id INTEGER,
                    dakika INTEGER DEFAULT 0,
                    toplam_ucret REAL DEFAULT 0,
                    durum TEXT NOT NULL CHECK (durum IN ('Aktif', 'Tamamlandı')),
                    tarih TEXT NOT NULL,
                    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar(id),
                    FOREIGN KEY (arac_id) REFERENCES araclar(id),
                    FOREIGN KEY (baslangic_istasyon_id) REFERENCES istasyonlar(id),
                    FOREIGN KEY (bitis_istasyon_id) REFERENCES istasyonlar(id)
                )
                """);
    }

    private void baslangicVerileriniYukle() {
        Integer kullaniciSayisi = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM kullanicilar", Integer.class);
        if (kullaniciSayisi != null && kullaniciSayisi == 0) {
            jdbcTemplate.update(
                    "INSERT INTO kullanicilar (kullanici_adi, sifre, ad_soyad, rol, bakiye) VALUES (?, ?, ?, ?, ?)",
                    "ogrenci1", "1234", "MUHAMMED NUR ELAMMAR", "OGRENCI", 150.0
            );
            jdbcTemplate.update(
                    "INSERT INTO kullanicilar (kullanici_adi, sifre, ad_soyad, rol, bakiye) VALUES (?, ?, ?, ?, ?)",
                    "admin", "1234", "AWES MADNİE", "ADMIN", 0.0
            );
        } else {
            jdbcTemplate.update(
                    "UPDATE kullanicilar SET ad_soyad = ? WHERE kullanici_adi = ?",
                    "MUHAMMED NUR ELAMMAR", "ogrenci1"
            );
            jdbcTemplate.update(
                    "UPDATE kullanicilar SET ad_soyad = ? WHERE kullanici_adi = ?",
                    "AWES MADNİE", "admin"
            );
        }

        Integer istasyonSayisi = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM istasyonlar", Integer.class);
        if (istasyonSayisi != null && istasyonSayisi == 0) {
            jdbcTemplate.update(
                    "INSERT INTO istasyonlar (istasyon_adi, konum_aciklama, kapasite) VALUES (?, ?, ?)",
                    "Mühendislik Fakültesi", "A Blok Ana Giriş Önü Şarj İstasyonu", 12
            );
            jdbcTemplate.update(
                    "INSERT INTO istasyonlar (istasyon_adi, konum_aciklama, kapasite) VALUES (?, ?, ?)",
                    "Merkez Kütüphane", "Kütüphane Meydanı Kuzey Park Alanı", 14
            );
            jdbcTemplate.update(
                    "INSERT INTO istasyonlar (istasyon_adi, konum_aciklama, kapasite) VALUES (?, ?, ?)",
                    "Yemekhane", "Merkez Öğrenci Yemekhanesi Güney Çıkışı", 10
            );
            jdbcTemplate.update(
                    "INSERT INTO istasyonlar (istasyon_adi, konum_aciklama, kapasite) VALUES (?, ?, ?)",
                    "KYK Yurtları", "Yurtlar Bölgesi Ana Kavşak Durağı", 16
            );
        }

        Integer aracSayisi = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM araclar", Integer.class);
        if (aracSayisi != null && aracSayisi == 0) {
            // En az 8 ornek arac (biri %10 dusuk bataryali)
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-SC-101", "SCOOTER", 92, "Müsait", 1);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-BS-201", "BISIKLET", 88, "Müsait", 1);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-SP-301", "SPORT", 76, "Müsait", 1);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-SC-102", "SCOOTER", 65, "Müsait", 2);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-BS-202", "BISIKLET", 94, "Müsait", 2);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-SP-302", "SPORT", 10, "Şarjda", 2);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-SC-103", "SCOOTER", 81, "Müsait", 3);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-BS-203", "BISIKLET", 54, "Müsait", 3);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-SP-303", "SPORT", 90, "Müsait", 4);
            jdbcTemplate.update("INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                    "KMP-SC-104", "SCOOTER", 72, "Müsait", 4);
        }

        Integer kiralamaSayisi = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM kiralamalar", Integer.class);
        if (kiralamaSayisi != null && kiralamaSayisi == 0) {
            jdbcTemplate.update(
                    "INSERT INTO kiralamalar (kullanici_id, arac_id, baslangic_istasyon_id, bitis_istasyon_id, dakika, toplam_ucret, durum, tarih) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    1, 1, 4, 1, 10, 24.0, "Tamamlandı", "2026-12-14 09:15"
            );
            jdbcTemplate.update(
                    "INSERT INTO kiralamalar (kullanici_id, arac_id, baslangic_istasyon_id, bitis_istasyon_id, dakika, toplam_ucret, durum, tarih) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    1, 5, 1, 2, 8, 25.6, "Tamamlandı", "2026-12-14 14:30"
            );
        }
    }
}
