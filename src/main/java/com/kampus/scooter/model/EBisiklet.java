package com.kampus.scooter.model;

/**
 * Uzun menzilli elektrikli bisiklet sinifi.
 * Acilis: 8 TL, Dakika basi: 3.0 TL, Dusuk batarya tuketimi.
 */
public class EBisiklet extends MikroArac {

    public static final double ACILIS_UCRETI = 8.0;
    public static final double DAKIKA_UCRETI = 3.0;

    public EBisiklet() {
    }

    public EBisiklet(int id, String aracKodu, int bataryaYuzdesi, String durum, Integer mevcutIstasyonId) {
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
        int tuketilen = Math.max(1, (int) Math.ceil(dakika * 0.5));
        setBataryaYuzdesi(Math.max(0, getBataryaYuzdesi() - tuketilen));
        return tuketilen;
    }

    @Override
    public String getTip() {
        return "BISIKLET";
    }

    @Override
    public String getTipAdi() {
        return "E-Bisiklet";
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
        return "Düşük (%0.5/dk)";
    }
}
