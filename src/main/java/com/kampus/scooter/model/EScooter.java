package com.kampus.scooter.model;

/**
 * Standart kampüs elektrikli scooter sinifi.
 * Acilis: 5 TL, Dakika basi: 2.5 TL, Standart batarya tuketimi.
 */
public class EScooter extends MikroArac {

    public static final double ACILIS_UCRETI = 5.0;
    public static final double DAKIKA_UCRETI = 2.5;

    public EScooter() {
    }

    public EScooter(int id, String aracKodu, int bataryaYuzdesi, String durum, Integer mevcutIstasyonId) {
        super(id, aracKodu, bataryaYuzdesi, durum, mevcutIstasyonId);
    }

    @Override
    public double ucretHesapla(int dakika) {
        if (dakika <= 0) {
            throw new IllegalArgumentException("Kiralama süresi en az 1 dakika olmalıdır.");
        }
        return ACILIS_UCRETI + (dakika * DAKIKA_UCRETI);
    }

    @Override
    public int bataryaTuket(int dakika) {
        if (dakika <= 0) {
            throw new IllegalArgumentException("Süre en az 1 dakika olmalıdır.");
        }
        int tuketilen = Math.max(1, dakika);
        setBataryaYuzdesi(Math.max(0, getBataryaYuzdesi() - tuketilen));
        return tuketilen;
    }

    @Override
    public String getTip() {
        return "SCOOTER";
    }

    @Override
    public String getTipAdi() {
        return "E-Scooter";
    }

    @Override
    public double getAcilisUcreti() {
        return ACILIS_UCRETI;
    }

    @Override
    public double getDakikaUcreti() {
        return DAKIKA_UCRETI;
    }

    @Override
    public String getTuketimSeviyesi() {
        return "Standart (%1/dk)";
    }
}
