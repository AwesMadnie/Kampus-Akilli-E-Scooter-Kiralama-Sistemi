package com.kampus.scooter.model;

/**
 * Sistemdeki tum kullanicilarin ortak ust sinifi.
 */
public abstract class Kullanici {

    private int id;
    private String kullaniciAdi;
    private String sifre;
    private String adSoyad;
    private String rol;

    protected Kullanici() {
    }

    protected Kullanici(int id, String kullaniciAdi, String sifre, String adSoyad, String rol) {
        this.id = id;
        setKullaniciAdi(kullaniciAdi);
        setSifre(sifre);
        setAdSoyad(adSoyad);
        setRol(rol);
    }

    public abstract double indirimliUcretHesapla(double hamUcret);

    public abstract int getIndirimYuzdesi();

    public boolean yoneticiMi() {
        return "ADMIN".equals(this.rol);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        if (kullaniciAdi == null || kullaniciAdi.isBlank()) {
            throw new IllegalArgumentException("Kullanıcı adı boş olamaz.");
        }
        this.kullaniciAdi = kullaniciAdi.trim();
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        if (sifre == null || sifre.isBlank()) {
            throw new IllegalArgumentException("Şifre boş olamaz.");
        }
        this.sifre = sifre;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.isBlank()) {
            throw new IllegalArgumentException("Ad soyad boş olamaz.");
        }
        this.adSoyad = adSoyad.trim();
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        if (!"OGRENCI".equals(rol) && !"ADMIN".equals(rol)) {
            throw new IllegalArgumentException("Geçersiz kullanıcı rolü: " + rol);
        }
        this.rol = rol;
    }
}
