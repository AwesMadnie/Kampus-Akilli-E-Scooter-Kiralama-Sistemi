package com.kampus.scooter.model;

/**
 * Ogrenci kullanici sinifi: cuzdan bakiyesi tasir ve tum kiralamalarda %20 ogrenci indirimi uygular.
 */
public class Ogrenci extends Kullanici {

    public static final double OGRENCI_INDIRIM_ORANI = 0.20;

    private double bakiye;

    public Ogrenci() {
        setRol("OGRENCI");
    }

    public Ogrenci(int id, String kullaniciAdi, String sifre, String adSoyad, double bakiye) {
        super(id, kullaniciAdi, sifre, adSoyad, "OGRENCI");
        setBakiye(bakiye);
    }

    @Override
    public double indirimliUcretHesapla(double hamUcret) {
        if (hamUcret < 0) {
            throw new IllegalArgumentException("Ücret negatif olamaz.");
        }
        double indirimli = hamUcret * (1.0 - OGRENCI_INDIRIM_ORANI);
        return Math.round(indirimli * 100.0) / 100.0;
    }

    @Override
    public int getIndirimYuzdesi() {
        return (int) (OGRENCI_INDIRIM_ORANI * 100);
    }

    public void bakiyeEkle(double tutar) {
        if (tutar <= 0) {
            throw new IllegalArgumentException("Yüklenecek tutar 0'dan büyük olmalıdır.");
        }
        this.bakiye = Math.round((this.bakiye + tutar) * 100.0) / 100.0;
    }

    public void bakiyeDus(double tutar) {
        if (tutar < 0) {
            throw new IllegalArgumentException("Düşülecek tutar negatif olamaz.");
        }
        if (this.bakiye < tutar) {
            throw new IllegalStateException("Yetersiz bakiye! Mevcut bakiye: "
                    + String.format("%.2f", this.bakiye) + " TL, Gerekli: " + String.format("%.2f", tutar) + " TL.");
        }
        this.bakiye = Math.round((this.bakiye - tutar) * 100.0) / 100.0;
    }

    public double getBakiye() {
        return bakiye;
    }

    public void setBakiye(double bakiye) {
        if (bakiye < 0) {
            throw new IllegalArgumentException("Bakiye negatif olamaz.");
        }
        this.bakiye = Math.round(bakiye * 100.0) / 100.0;
    }
}
