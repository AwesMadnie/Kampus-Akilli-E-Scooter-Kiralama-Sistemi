package com.kampus.scooter.service;

import com.kampus.scooter.model.EBisiklet;
import com.kampus.scooter.model.EScooter;
import com.kampus.scooter.model.HizliScooter;
import com.kampus.scooter.model.Istasyon;
import com.kampus.scooter.model.Kiralama;
import com.kampus.scooter.model.Kullanici;
import com.kampus.scooter.model.MikroArac;
import com.kampus.scooter.repository.AracRepository;
import com.kampus.scooter.repository.IstasyonRepository;
import com.kampus.scooter.repository.KiralamaRepository;
import com.kampus.scooter.repository.KullaniciRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class YonetimService {

    private final AracRepository aracRepository;
    private final IstasyonRepository istasyonRepository;
    private final KiralamaRepository kiralamaRepository;
    private final KullaniciRepository kullaniciRepository;

    public YonetimService(AracRepository aracRepository,
                          IstasyonRepository istasyonRepository,
                          KiralamaRepository kiralamaRepository,
                          KullaniciRepository kullaniciRepository) {
        this.aracRepository = aracRepository;
        this.istasyonRepository = istasyonRepository;
        this.kiralamaRepository = kiralamaRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    public List<MikroArac> tumAraclar() {
        return aracRepository.findAll();
    }

    public List<Istasyon> tumIstasyonlar() {
        return istasyonRepository.findAll();
    }

    public List<Kiralama> tumKiralamalar() {
        return kiralamaRepository.findAllDetayli();
    }

    public List<Kullanici> tumKullanicilar() {
        return kullaniciRepository.findAll();
    }

    @Transactional
    public void bataryaDoldur(int aracId) {
        MikroArac arac = aracRepository.findById(aracId)
                .orElseThrow(() -> new IllegalArgumentException("Araç bulunamadı."));
        if ("Kullanımda".equals(arac.getDurum())) {
            throw new IllegalStateException("Kullanımda olan bir araç şarj edilemez.");
        }
        arac.bataryaDoldur();
        aracRepository.update(arac);
    }

    @Transactional
    public String bakimDurumuDegistir(int aracId) {
        MikroArac arac = aracRepository.findById(aracId)
                .orElseThrow(() -> new IllegalArgumentException("Araç bulunamadı."));
        if ("Kullanımda".equals(arac.getDurum())) {
            throw new IllegalStateException("Aktif sürüşte olan araç bakıma alınamaz.");
        }
        if ("Müsait".equals(arac.getDurum())) {
            arac.setDurum("Şarjda");
            aracRepository.update(arac);
            return arac.getAracKodu() + " bakıma / şarja alındı.";
        }
        if (arac.getBataryaYuzdesi() < MikroArac.MINIMUM_KIRALAMA_BATARYASI) {
            throw new IllegalStateException("Bataryası %" + MikroArac.MINIMUM_KIRALAMA_BATARYASI
                    + " altında olan araç aktif edilemez. Önce şarj edin.");
        }
        arac.setDurum("Müsait");
        aracRepository.update(arac);
        return arac.getAracKodu() + " aktif (Müsait) duruma geçirildi.";
    }

    @Transactional
    public void aracDurumVeIstasyonGuncelle(int aracId, String durum, int istasyonId) {
        MikroArac arac = aracRepository.findById(aracId)
                .orElseThrow(() -> new IllegalArgumentException("Araç bulunamadı."));
        if ("Kullanımda".equals(arac.getDurum())) {
            throw new IllegalStateException("Aktif sürüşteki aracın durumu veya istasyonu değiştirilemez.");
        }
        istasyonRepository.findById(istasyonId)
                .orElseThrow(() -> new IllegalArgumentException("Geçersiz istasyon seçimi."));

        if ("Müsait".equals(durum) && arac.getBataryaYuzdesi() < MikroArac.MINIMUM_KIRALAMA_BATARYASI) {
            throw new IllegalStateException("Bataryası %" + MikroArac.MINIMUM_KIRALAMA_BATARYASI
                    + " altında olan araç Müsait yapılamaz. Önce şarj edin.");
        }

        arac.setDurum(durum);
        arac.setMevcutIstasyonId(istasyonId);
        aracRepository.update(arac);
    }

    @Transactional
    public void yeniAracEkle(String aracKodu, String tip, int bataryaYuzdesi, int istasyonId) {
        istasyonRepository.findById(istasyonId)
                .orElseThrow(() -> new IllegalArgumentException("Geçersiz istasyon seçimi."));

        String baslangicDurumu = bataryaYuzdesi < MikroArac.MINIMUM_KIRALAMA_BATARYASI ? "Şarjda" : "Müsait";
        MikroArac yeniArac = switch (tip) {
            case "SCOOTER" -> new EScooter(0, aracKodu, bataryaYuzdesi, baslangicDurumu, istasyonId);
            case "BISIKLET" -> new EBisiklet(0, aracKodu, bataryaYuzdesi, baslangicDurumu, istasyonId);
            case "SPORT" -> new HizliScooter(0, aracKodu, bataryaYuzdesi, baslangicDurumu, istasyonId);
            default -> throw new IllegalArgumentException("Geçersiz araç tipi: " + tip);
        };

        try {
            aracRepository.save(yeniArac);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Bu araç kodu zaten kayıtlı veya geçersiz: " + yeniArac.getAracKodu());
        }
    }

    @Transactional
    public void aracSil(int aracId) {
        MikroArac arac = aracRepository.findById(aracId)
                .orElseThrow(() -> new IllegalArgumentException("Araç bulunamadı."));
        if ("Kullanımda".equals(arac.getDurum())) {
            throw new IllegalStateException("Kullanımda olan araç silinemez.");
        }
        if (aracRepository.countKiralamalarByAracId(aracId) > 0) {
            throw new IllegalStateException("Geçmiş kiralama kaydı bulunan araç silinemez.");
        }
        aracRepository.deleteById(aracId);
    }

    @Transactional
    public void yeniIstasyonEkle(String istasyonAdi, String konumAciklama, int kapasite) {
        if (istasyonAdi == null || istasyonAdi.isBlank() || konumAciklama == null || konumAciklama.isBlank()) {
            throw new IllegalArgumentException("İstasyon adı ve konum açıklaması boş olamaz.");
        }
        if (kapasite <= 0 || kapasite > 100) {
            throw new IllegalArgumentException("Kapasite 1 ile 100 arasında olmalıdır.");
        }
        Istasyon istasyon = new Istasyon(0, istasyonAdi.trim(), konumAciklama.trim(), kapasite);
        try {
            istasyonRepository.save(istasyon);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Bu istasyon adı zaten mevcut.");
        }
    }
}
