package com.kampus.scooter.controller;

import com.kampus.scooter.config.AuthInterceptor;
import com.kampus.scooter.model.Istasyon;
import com.kampus.scooter.model.Kiralama;
import com.kampus.scooter.model.Kullanici;
import com.kampus.scooter.model.MikroArac;
import com.kampus.scooter.model.Ogrenci;
import com.kampus.scooter.service.AuthService;
import com.kampus.scooter.service.KiralamaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class OgrenciController {

    private final AuthService authService;
    private final KiralamaService kiralamaService;

    public OgrenciController(AuthService authService, KiralamaService kiralamaService) {
        this.authService = authService;
        this.kiralamaService = kiralamaService;
    }

    @GetMapping("/")
    public String panelSayfasi(@RequestParam(required = false) Integer istasyonId,
                               HttpSession session,
                               Model model) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        Optional<Kiralama> aktifKiralamaOpt = kiralamaService.aktifKiralamaGetir(kullaniciId);
        if (aktifKiralamaOpt.isPresent()) {
            return "redirect:/surus";
        }

        Kullanici kullanici = authService.kullaniciGetir(kullaniciId);
        List<Istasyon> istasyonlar = kiralamaService.tumIstasyonlar();
        Map<Integer, String> istasyonAdlari = istasyonlar.stream()
                .collect(Collectors.toMap(Istasyon::getId, Istasyon::getIstasyonAdi));

        List<MikroArac> araclar = kiralamaService.araclariListele(istasyonId);
        List<Kiralama> gecmisKiralamalar = kiralamaService.kullaniciKiralamalari(kullaniciId);

        ortakModelEkle(model, kullanici);
        model.addAttribute("istasyonlar", istasyonlar);
        model.addAttribute("istasyonAdlari", istasyonAdlari);
        model.addAttribute("seciliIstasyonId", istasyonId);
        model.addAttribute("araclar", araclar);
        model.addAttribute("aktifKiralama", null);
        model.addAttribute("gecmisKiralamalar", gecmisKiralamalar);
        model.addAttribute("aktifSayfa", "panel");
        return "dashboard";
    }

    @GetMapping("/kampus")
    public String kampusHaritasiSayfasi(HttpSession session, Model model) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        Optional<Kiralama> aktifKiralamaOpt = kiralamaService.aktifKiralamaGetir(kullaniciId);
        if (aktifKiralamaOpt.isPresent()) {
            return "redirect:/surus";
        }

        Kullanici kullanici = authService.kullaniciGetir(kullaniciId);
        List<Istasyon> istasyonlar = kiralamaService.tumIstasyonlar();
        List<MikroArac> tumAraclar = kiralamaService.araclariListele(null);

        Map<Integer, List<MikroArac>> istasyonAraclari = new LinkedHashMap<>();
        for (Istasyon ist : istasyonlar) {
            istasyonAraclari.put(ist.getId(),
                    tumAraclar.stream()
                            .filter(a -> a.getMevcutIstasyonId() != null && a.getMevcutIstasyonId() == ist.getId())
                            .toList());
        }

        ortakModelEkle(model, kullanici);
        model.addAttribute("istasyonlar", istasyonlar);
        model.addAttribute("istasyonAraclari", istasyonAraclari);
        model.addAttribute("gecmisKiralamalar", kiralamaService.kullaniciKiralamalari(kullaniciId));
        model.addAttribute("aktifSayfa", "kampus");
        return "kampus";
    }

    @GetMapping("/surus")
    public String canliSurusSayfasi(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        Optional<Kiralama> aktifKiralamaOpt = kiralamaService.aktifKiralamaGetir(kullaniciId);
        if (aktifKiralamaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("bilgi", "Şu anda aktif bir sürüşünüz bulunmuyor. Kiralama için bir araç seçin.");
            return "redirect:/kampus";
        }

        Kullanici kullanici = authService.kullaniciGetir(kullaniciId);
        Kiralama aktifKiralama = aktifKiralamaOpt.get();
        MikroArac aktifArac = kiralamaService.aracGetir(aktifKiralama.getAracId());
        List<Istasyon> istasyonlar = kiralamaService.tumIstasyonlar();

        ortakModelEkle(model, kullanici);
        model.addAttribute("aktifKiralama", aktifKiralama);
        model.addAttribute("aktifArac", aktifArac);
        model.addAttribute("istasyonlar", istasyonlar);
        model.addAttribute("aktifSayfa", "surus");
        return "surus";
    }

    @PostMapping("/kiralama/baslat")
    public String kiralamayiBaslat(@RequestParam int aracId,
                                   @RequestParam(required = false, defaultValue = "/") String kaynak,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        try {
            kiralamaService.kiralamayiBaslat(kullaniciId, aracId);
            redirectAttributes.addFlashAttribute("basari", "Sürüş başlatıldı! Canlı sürüş ekranına yönlendirildiniz.");
            return "redirect:/surus";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
            return "redirect:" + guvenliYonlendirmeYolu(kaynak);
        }
    }

    @PostMapping("/kiralama/bitir")
    public String kiralamayiBitir(@RequestParam int kiralamaId,
                                  @RequestParam int bitisIstasyonId,
                                  @RequestParam int dakika,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        try {
            KiralamaService.KiralamaSonucu sonuc = kiralamaService.kiralamayiBitir(
                    kullaniciId, kiralamaId, bitisIstasyonId, dakika
            );
            String indirimMetni = sonuc.indirimYuzdesi() > 0
                    ? String.format(" (%%%d öğrenci indirimi uygulandı: %.2f TL -> %.2f TL)",
                    sonuc.indirimYuzdesi(), sonuc.hamUcret(), sonuc.sonUcret())
                    : String.format(" (Toplam: %.2f TL)", sonuc.sonUcret());
            redirectAttributes.addFlashAttribute("basari",
                    String.format("%s aracı %d dk sürüş sonunda %s durağına kilitlendi.%s | Tüketilen batarya: %%%d, Kalan batarya: %%%d (%s).",
                            sonuc.aracKodu(), sonuc.dakika(), sonuc.bitisIstasyonAdi(), indirimMetni,
                            sonuc.tuketilenBatarya(), sonuc.kalanBatarya(), sonuc.yeniDurum()));
            return "redirect:/kampus";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
            return "redirect:/surus";
        }
    }

    @PostMapping("/bakiye/yukle")
    public String bakiyeYukle(@RequestParam double tutar,
                              @RequestParam(required = false, defaultValue = "/") String kaynak,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        try {
            double yeniBakiye = kiralamaService.bakiyeYukle(kullaniciId, tutar);
            redirectAttributes.addFlashAttribute("basari",
                    String.format("%.2f TL cüzdana yüklendi. Güncel bakiyeniz: %.2f TL", tutar, yeniBakiye));
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
        }
        return "redirect:" + guvenliYonlendirmeYolu(kaynak);
    }

    private void ortakModelEkle(Model model, Kullanici kullanici) {
        model.addAttribute("kullanici", kullanici);
        model.addAttribute("ogrenciMi", kullanici instanceof Ogrenci);
        model.addAttribute("bakiye", kullanici instanceof Ogrenci ogrenci ? ogrenci.getBakiye() : 0.0);
    }

    private String guvenliYonlendirmeYolu(String kaynak) {
        if (kaynak == null || !kaynak.startsWith("/") || kaynak.startsWith("//")) {
            return "/";
        }
        return kaynak;
    }
}
