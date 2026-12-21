package com.kampus.scooter.service;

import com.kampus.scooter.model.Istasyon;
import com.kampus.scooter.model.Kiralama;
import com.kampus.scooter.model.Kullanici;
import com.kampus.scooter.model.MikroArac;
import com.kampus.scooter.model.Ogrenci;
import com.kampus.scooter.repository.AracRepository;
import com.kampus.scooter.repository.IstasyonRepository;
import com.kampus.scooter.repository.KiralamaRepository;
import com.kampus.scooter.repository.KullaniciRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class KiralamaService {

    private static final DateTimeFormatter TARIH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final KullaniciRepository kullaniciRepository;
    private final IstasyonRepository istasyonRepository;
    private final AracRepository aracRepository;
    private final KiralamaRepository kiralamaRepository;

    public record KiralamaSonucu(
            String aracKodu,
            int dakika,
            double hamUcret,
            double sonUcret,
            int indirimYuzdesi,
            int tuketilenBatarya,
            int kalanBatarya,
            String yeniDurum,
            String bitisIstasyonAdi
    ) {
    }

    public KiralamaService(KullaniciRepository kullaniciRepository,
                           IstasyonRepository istasyonRepository,
                           AracRepository aracRepository,
                           KiralamaRepository kiralamaRepository) {
        this.kullaniciRepository = kullaniciRepository;
        this.istasyonRepository = istasyonRepository;
        this.aracRepository = aracRepository;
        this.kiralamaRepository = kiralamaRepository;
    }

    public List<Istasyon> tumIstasyonlar() {
        return istasyonRepository.findAll();
    }

    public List<MikroArac> araclariListele(Integer istasyonId) {
        if (istasyonId != null && istasyonId > 0) {
            return aracRepository.findByIstasyonId(istasyonId);
        }
        return aracRepository.findAll();
    }

    public Optional<Kiralama> aktifKiralamaGetir(int kullaniciId) {
        return kiralamaRepository.findAktifByKullaniciId(kullaniciId);
    }

    public List<Kiralama> kullaniciKiralamalari(int kullaniciId) {
        return kiralamaRepository.findByKullaniciId(kullaniciId);
    }

    public MikroArac aracGetir(int aracId) {
        return aracRepository.findById(aracId)
                .orElseThrow(() -> new IllegalArgumentException("Araç bulunamadı."));
    }

    public MikroArac aracGetirByKod(String aracKodu) {
        return aracRepository.findByAracKodu(aracKodu)
                .orElseThrow(() -> new IllegalArgumentException("Araç kodu bulunamadı: " + aracKodu));
    }

    @Transactional
    public void kiralamayiBaslat(int kullaniciId, int aracId) {
        if (kiralamaRepository.findAktifByKullaniciId(kullaniciId).isPresent()) {
            throw new IllegalStateException("Zaten aktif bir kiralamanız bulunuyor. Önce mevcut sürüşü sonlandırın.");
        }

        Kullanici kullanici = kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunamadı."));
        MikroArac arac = aracRepository.findById(aracId)
                .orElseThrow(() -> new IllegalArgumentException("Seçilen araç bulunamadı."));

        if (arac.getMevcutIstasyonId() == null) {
            throw new IllegalStateException("Aracın başlangıç istasyonu tanımlı değil.");
        }

        if (kullanici instanceof Ogrenci ogrenci) {
            double minimumAcilis = ogrenci.indirimliUcretHesapla(arac.getAcilisUcreti());
            if (ogrenci.getBakiye() < minimumAcilis) {
                throw new IllegalStateException("Yetersiz bakiye! Bu araç için en az "
                        + String.format("%.2f", minimumAcilis) + " TL açılış bakiyesi gereklidir.");
            }
        }

        int baslangicIstasyonId = arac.getMevcutIstasyonId();
        arac.kiralamayiBaslat();
        aracRepository.update(arac);

        Kiralama kiralama = new Kiralama();
        kiralama.setKullaniciId(kullaniciId);
        kiralama.setAracId(aracId);
        kiralama.setBaslangicIstasyonId(baslangicIstasyonId);
        kiralama.setDurum("Aktif");
        kiralama.setTarih(LocalDateTime.now().format(TARIH_FORMAT));
        kiralamaRepository.kiralamaBaslatKaydet(kiralama);
    }

    @Transactional
    public KiralamaSonucu kiralamayiBitir(int kullaniciId, int kiralamaId, int bitisIstasyonId, int dakika) {
        if (dakika <= 0 || dakika > 600) {
            throw new IllegalArgumentException("Sürüş süresi 1 ile 600 dakika arasında olmalıdır.");
        }

        Kiralama kiralama = kiralamaRepository.findById(kiralamaId)
                .orElseThrow(() -> new IllegalArgumentException("Kiralama kaydı bulunamadı."));

        if (kiralama.getKullaniciId() != kullaniciId) {
            throw new IllegalStateException("Bu kiralama kaydına erişim yetkiniz yok.");
        }
        if (!"Aktif".equals(kiralama.getDurum())) {
            throw new IllegalStateException("Bu kiralama zaten tamamlanmış.");
        }

        Istasyon bitisIstasyon = istasyonRepository.findById(bitisIstasyonId)
                .orElseThrow(() -> new IllegalArgumentException("Seçilen bitiş istasyonu bulunamadı."));

        Kullanici kullanici = kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunamadı."));
        MikroArac arac = aracRepository.findById(kiralama.getAracId())
                .orElseThrow(() -> new IllegalArgumentException("Araç bulunamadı."));

        // Cok bicimli (Polymorphic) ucret ve indirim hesaplamasi
        double hamUcret = arac.ucretHesapla(dakika);
        double sonUcret = kullanici.indirimliUcretHesapla(hamUcret);

        if (kullanici instanceof Ogrenci ogrenci) {
            ogrenci.bakiyeDus(sonUcret);
            kullaniciRepository.updateBakiye(ogrenci.getId(), ogrenci.getBakiye());
        }

        // Cok bicimli batarya tuketimi ve istasyon teslimi
        int tuketilenBatarya = arac.bataryaTuket(dakika);
        arac.setMevcutIstasyonId(bitisIstasyonId);
        arac.kiralamayiBitir();
        aracRepository.update(arac);

        kiralama.setBitisIstasyonId(bitisIstasyonId);
        kiralama.setDakika(dakika);
        kiralama.setToplamUcret(sonUcret);
        kiralama.setDurum("Tamamlandı");
        kiralamaRepository.kiralamaBitirKaydet(kiralama);

        return new KiralamaSonucu(
                arac.getAracKodu(),
                dakika,
                hamUcret,
                sonUcret,
                kullanici.getIndirimYuzdesi(),
                tuketilenBatarya,
                arac.getBataryaYuzdesi(),
                arac.getDurum(),
                bitisIstasyon.getIstasyonAdi()
        );
    }

    @Transactional
    public double bakiyeYukle(int kullaniciId, double tutar) {
        if (tutar <= 0 || tutar > 5000) {
            throw new IllegalArgumentException("Yüklenecek tutar 1 TL ile 5.000 TL arasında olmalıdır.");
        }
        Kullanici kullanici = kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunamadı."));

        if (!(kullanici instanceof Ogrenci ogrenci)) {
            throw new IllegalStateException("Sadece öğrenci hesaplarına bakiye yüklenebilir.");
        }
        ogrenci.bakiyeEkle(tutar);
        kullaniciRepository.updateBakiye(ogrenci.getId(), ogrenci.getBakiye());
        return ogrenci.getBakiye();
    }
}
