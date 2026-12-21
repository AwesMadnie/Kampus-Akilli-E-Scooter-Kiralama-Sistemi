package com.kampus.scooter.model;

/**
 * Yuksek performansli spor scooter sinifi.
 * Acilis: 10 TL, Dakika basi: 4.0 TL, Yuksek batarya tuketimi.
 */
public class HizliScooter extends MikroArac {

    public static final double ACILIS_UCRETI = 10.0;
    public static final double DAKIKA_UCRETI = 4.0;

    public HizliScooter() {
    }

    public HizliScooter(int id, String aracKodu, int bataryaYuzdesi, String durum, Integer mevcutIstasyonId) {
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
        int tuketilen = Math.max(2, dakika * 2);
        setBataryaYuzdesi(Math.max(0, getBataryaYuzdesi() - tuketilen));
        return tuketilen;
    }

    @Override
    public String getTip() {
        return "SPORT";
    }

    @Override
    public String getTipAdi() {
        return "Hızlı Scooter";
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
        return "Yüksek (%2/dk)";
    }
}
