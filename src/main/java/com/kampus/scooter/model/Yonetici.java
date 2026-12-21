package com.kampus.scooter.model;

/**
 * Sistem yoneticisi (Admin) sinifi: filo, istasyon, batarya sarj ve kiralama yonetim yetkisine sahiptir.
 */
public class Yonetici extends Kullanici {

    public Yonetici() {
        setRol("ADMIN");
    }

    public Yonetici(int id, String kullaniciAdi, String sifre, String adSoyad) {
        super(id, kullaniciAdi, sifre, adSoyad, "ADMIN");
    }

    @Override
    public double indirimliUcretHesapla(double hamUcret) {
        if (hamUcret < 0) {
            throw new IllegalArgumentException("Ücret negatif olamaz.");
        }
        return Math.round(hamUcret * 100.0) / 100.0;
    }

    @Override
    public int getIndirimYuzdesi() {
        return 0;
    }

    public boolean filoYonetebilirMi() {
        return true;
    }
}
