package com.kampus.scooter.model;

/**
 * Kiralama islemi kayit modeli.
 */
public class Kiralama {

    private int id;
    private int kullaniciId;
    private int aracId;
    private int baslangicIstasyonId;
    private Integer bitisIstasyonId;
    private int dakika;
    private double toplamUcret;
    private String durum;
    private String tarih;

    // Arayuz gosterimi icin ek alanlar
    private String kullaniciAdSoyad;
    private String aracKodu;
    private String aracTip;
    private String baslangicIstasyonAdi;
    private String bitisIstasyonAdi;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(int kullaniciId) {
        this.kullaniciId = kullaniciId;
    }

    public int getAracId() {
        return aracId;
    }

    public void setAracId(int aracId) {
        this.aracId = aracId;
    }

    public int getBaslangicIstasyonId() {
        return baslangicIstasyonId;
    }

    public void setBaslangicIstasyonId(int baslangicIstasyonId) {
        this.baslangicIstasyonId = baslangicIstasyonId;
    }

    public Integer getBitisIstasyonId() {
        return bitisIstasyonId;
    }

    public void setBitisIstasyonId(Integer bitisIstasyonId) {
        this.bitisIstasyonId = bitisIstasyonId;
    }

    public int getDakika() {
        return dakika;
    }

    public void setDakika(int dakika) {
        this.dakika = dakika;
    }

    public double getToplamUcret() {
        return toplamUcret;
    }

    public void setToplamUcret(double toplamUcret) {
        this.toplamUcret = toplamUcret;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }

    public String getTarih() {
        return tarih;
    }

    public void setTarih(String tarih) {
        this.tarih = tarih;
    }

    public String getKullaniciAdSoyad() {
        return kullaniciAdSoyad;
    }

    public void setKullaniciAdSoyad(String kullaniciAdSoyad) {
        this.kullaniciAdSoyad = kullaniciAdSoyad;
    }

    public String getAracKodu() {
        return aracKodu;
    }

    public void setAracKodu(String aracKodu) {
        this.aracKodu = aracKodu;
    }

    public String getAracTip() {
        return aracTip;
    }

    public void setAracTip(String aracTip) {
        this.aracTip = aracTip;
    }

    public String getBaslangicIstasyonAdi() {
        return baslangicIstasyonAdi;
    }

    public void setBaslangicIstasyonAdi(String baslangicIstasyonAdi) {
        this.baslangicIstasyonAdi = baslangicIstasyonAdi;
    }

    public String getBitisIstasyonAdi() {
        return bitisIstasyonAdi;
    }

    public void setBitisIstasyonAdi(String bitisIstasyonAdi) {
        this.bitisIstasyonAdi = bitisIstasyonAdi;
    }
}
