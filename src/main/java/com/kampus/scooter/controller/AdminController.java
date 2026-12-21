package com.kampus.scooter.controller;

import com.kampus.scooter.config.AuthInterceptor;
import com.kampus.scooter.model.Istasyon;
import com.kampus.scooter.model.Kiralama;
import com.kampus.scooter.model.Kullanici;
import com.kampus.scooter.model.MikroArac;
import com.kampus.scooter.service.AuthService;
import com.kampus.scooter.service.YonetimService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AuthService authService;
    private final YonetimService yonetimService;

    public AdminController(AuthService authService, YonetimService yonetimService) {
        this.authService = authService;
        this.yonetimService = yonetimService;
    }

    @GetMapping
    public String adminPaneli(HttpSession session, Model model) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        Kullanici yonetici = authService.kullaniciGetir(kullaniciId);

        List<MikroArac> araclar = yonetimService.tumAraclar();
        List<Istasyon> istasyonlar = yonetimService.tumIstasyonlar();
        List<Kiralama> kiralamalar = yonetimService.tumKiralamalar();
        List<Kullanici> kullanicilar = yonetimService.tumKullanicilar();

        Map<Integer, String> istasyonAdlari = istasyonlar.stream()
                .collect(Collectors.toMap(Istasyon::getId, Istasyon::getIstasyonAdi));

        long musaitSayisi = araclar.stream().filter(a -> "Müsait".equals(a.getDurum())).count();
        long aktifSurusSayisi = araclar.stream().filter(a -> "Kullanımda".equals(a.getDurum())).count();
        long dusukBataryaSayisi = araclar.stream()
                .filter(a -> a.getBataryaYuzdesi() < MikroArac.MINIMUM_KIRALAMA_BATARYASI || "Şarjda".equals(a.getDurum()))
                .count();
        double toplamCiro = kiralamalar.stream()
                .filter(k -> "Tamamlandı".equals(k.getDurum()))
                .mapToDouble(Kiralama::getToplamUcret)
                .sum();

        model.addAttribute("yonetici", yonetici);
        model.addAttribute("araclar", araclar);
        model.addAttribute("istasyonlar", istasyonlar);
        model.addAttribute("istasyonAdlari", istasyonAdlari);
        model.addAttribute("kiralamalar", kiralamalar);
        model.addAttribute("kullanicilar", kullanicilar);
        model.addAttribute("toplamArac", araclar.size());
        model.addAttribute("musaitSayisi", musaitSayisi);
        model.addAttribute("aktifSurusSayisi", aktifSurusSayisi);
        model.addAttribute("dusukBataryaSayisi", dusukBataryaSayisi);
        model.addAttribute("toplamCiro", toplamCiro);
        return "admin";
    }

    @PostMapping("/arac/sarj-et")
    public String aracSarjEt(@RequestParam int aracId, RedirectAttributes redirectAttributes) {
        try {
            yonetimService.bataryaDoldur(aracId);
            redirectAttributes.addFlashAttribute("basari", "Araç bataryası %100 dolduruldu ve Müsait durumuna geçirildi.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/arac/bakim-durum")
    public String aracBakimDurumuDegistir(@RequestParam int aracId, RedirectAttributes redirectAttributes) {
        try {
            String mesaj = yonetimService.bakimDurumuDegistir(aracId);
            redirectAttributes.addFlashAttribute("basari", mesaj);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/arac/guncelle")
    public String aracGuncelle(@RequestParam int aracId,
                               @RequestParam String durum,
                               @RequestParam int istasyonId,
                               RedirectAttributes redirectAttributes) {
        try {
            yonetimService.aracDurumVeIstasyonGuncelle(aracId, durum, istasyonId);
            redirectAttributes.addFlashAttribute("basari", "Araç durumu ve istasyon bilgisi güncellendi.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/arac/ekle")
    public String yeniAracEkle(@RequestParam String aracKodu,
                               @RequestParam String tip,
                               @RequestParam int bataryaYuzdesi,
                               @RequestParam int istasyonId,
                               RedirectAttributes redirectAttributes) {
        try {
            yonetimService.yeniAracEkle(aracKodu, tip, bataryaYuzdesi, istasyonId);
            redirectAttributes.addFlashAttribute("basari", aracKodu.toUpperCase() + " kodlu yeni araç filoya eklendi.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/arac/sil")
    public String aracSil(@RequestParam int aracId, RedirectAttributes redirectAttributes) {
        try {
            yonetimService.aracSil(aracId);
            redirectAttributes.addFlashAttribute("basari", "Araç filodan silindi.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/istasyon/ekle")
    public String yeniIstasyonEkle(@RequestParam String istasyonAdi,
                                   @RequestParam String konumAciklama,
                                   @RequestParam int kapasite,
                                   RedirectAttributes redirectAttributes) {
        try {
            yonetimService.yeniIstasyonEkle(istasyonAdi, konumAciklama, kapasite);
            redirectAttributes.addFlashAttribute("basari", istasyonAdi + " istasyonu eklendi.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
        }
        return "redirect:/admin";
    }
}
