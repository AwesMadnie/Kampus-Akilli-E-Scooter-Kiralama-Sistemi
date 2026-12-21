package com.kampus.scooter.model;

import java.util.Set;

/**
 * Tum kampüs mikro mobilite araclarinin ortak soyut ust sinifi.
 * Kiralanabilir ve SarjEdilebilir arayuzlerini uygular, kapsulleme ve cok bicimlilik saglar.
 */
public abstract class MikroArac implements Kiralanabilir, SarjEdilebilir {

    public static final int MINIMUM_KIRALAMA_BATARYASI = 15;
    private static final Set<String> GECERLI_DURUMLAR = Set.of("Müsait", "Kullanımda", "Şarjda");

    private int id;
    private String aracKodu;
    private int bataryaYuzdesi;
    private String durum;
    private Integer mevcutIstasyonId;

    protected MikroArac() {
    }

    protected MikroArac(int id, String aracKodu, int bataryaYuzdesi, String durum, Integer mevcutIstasyonId) {
        setId(id);
        setAracKodu(aracKodu);
        setBataryaYuzdesi(bataryaYuzdesi);
        setDurum(durum);
        setMevcutIstasyonId(mevcutIstasyonId);
    }

    public abstract double ucretHesapla(int dakika);

    public abstract int bataryaTuket(int dakika);

    public abstract String getTip();

    public abstract String getTipAdi();

    public abstract double getAcilisUcreti();

    public abstract double getDakikaUcreti();

    public abstract String getTuketimSeviyesi();

    @Override
    public void kiralamayiBaslat() {
        if ("Kullanımda".equals(this.durum)) {
            throw new IllegalStateException("Bu araç şu anda başka bir sürüşte kullanılıyor.");
        }
        if (this.bataryaYuzdesi < MINIMUM_KIRALAMA_BATARYASI) {
            throw new IllegalStateException("Batarya seviyesi çok düşük (%" + this.bataryaYuzdesi
                    + "). Kiralama için en az %" + MINIMUM_KIRALAMA_BATARYASI + " şarj gereklidir.");
        }
        if (!"Müsait".equals(this.durum)) {
            throw new IllegalStateException("Araç şu anda kiralanmaya uygun değil (Durum: " + this.durum + ").");
        }
        setDurum("Kullanımda");
    }

    @Override
    public void kiralamayiBitir() {
        if (!"Kullanımda".equals(this.durum)) {
            throw new IllegalStateException("Sadece kullanımda olan araçların kiralaması bitirilebilir.");
        }
        if (this.bataryaYuzdesi <= 15) {
            setDurum("Şarjda");
        } else {
            setDurum("Müsait");
        }
    }

    @Override
    public void bataryaDoldur() {
        setBataryaYuzdesi(100);
        if ("Şarjda".equals(this.durum)) {
            setDurum("Müsait");
        }
    }

    public boolean kiralanabilirMi() {
        return "Müsait".equals(this.durum) && this.bataryaYuzdesi >= MINIMUM_KIRALAMA_BATARYASI;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Araç ID negatif olamaz.");
        }
        this.id = id;
    }

    public String getAracKodu() {
        return aracKodu;
    }

    public void setAracKodu(String aracKodu) {
        if (aracKodu == null || aracKodu.isBlank()) {
            throw new IllegalArgumentException("Araç kodu boş olamaz.");
        }
        this.aracKodu = aracKodu.trim().toUpperCase();
    }

    public int getBataryaYuzdesi() {
        return bataryaYuzdesi;
    }

    public void setBataryaYuzdesi(int bataryaYuzdesi) {
        if (bataryaYuzdesi < 0 || bataryaYuzdesi > 100) {
            throw new IllegalArgumentException("Batarya yüzdesi 0 ile 100 arasında olmalıdır (Girilen: " + bataryaYuzdesi + ").");
        }
        this.bataryaYuzdesi = bataryaYuzdesi;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        if (durum == null || !GECERLI_DURUMLAR.contains(durum)) {
            throw new IllegalArgumentException("Geçersiz araç durumu: " + durum);
        }
        this.durum = durum;
    }

    public Integer getMevcutIstasyonId() {
        return mevcutIstasyonId;
    }

    public void setMevcutIstasyonId(Integer mevcutIstasyonId) {
        this.mevcutIstasyonId = mevcutIstasyonId;
    }
}
