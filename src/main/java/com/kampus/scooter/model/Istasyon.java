package com.kampus.scooter.model;

/**
 * Kampus icindeki park ve sarj istasyonu modeli.
 */
public class Istasyon {

    private int id;
    private String istasyonAdi;
    private String konumAciklama;
    private int kapasite;
    private int musaitAracSayisi;

    public Istasyon() {
    }

    public Istasyon(int id, String istasyonAdi, String konumAciklama, int kapasite) {
        this.id = id;
        this.istasyonAdi = istasyonAdi;
        this.konumAciklama = konumAciklama;
        this.kapasite = kapasite;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getIstasyonAdi() {
        return istasyonAdi;
    }

    public void setIstasyonAdi(String istasyonAdi) {
        this.istasyonAdi = istasyonAdi;
    }

    public String getKonumAciklama() {
        return konumAciklama;
    }

    public void setKonumAciklama(String konumAciklama) {
        this.konumAciklama = konumAciklama;
    }

    public int getKapasite() {
        return kapasite;
    }

    public void setKapasite(int kapasite) {
        this.kapasite = kapasite;
    }

    public int getMusaitAracSayisi() {
        return musaitAracSayisi;
    }

    public void setMusaitAracSayisi(int musaitAracSayisi) {
        this.musaitAracSayisi = musaitAracSayisi;
    }
}
