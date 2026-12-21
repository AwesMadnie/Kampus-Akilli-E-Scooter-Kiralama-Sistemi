package com.kampus.scooter.controller;

import com.kampus.scooter.config.AuthInterceptor;
import com.kampus.scooter.model.Istasyon;
import com.kampus.scooter.model.Kiralama;
import com.kampus.scooter.model.Kullanici;
import com.kampus.scooter.model.MikroArac;
import com.kampus.scooter.model.Ogrenci;
import com.kampus.scooter.service.AuthService;
import com.kampus.scooter.service.KiralamaService;
import com.kampus.scooter.service.QrKodService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class QrController {

    private final AuthService authService;
    private final KiralamaService kiralamaService;
    private final QrKodService qrKodService;

    public QrController(AuthService authService, KiralamaService kiralamaService, QrKodService qrKodService) {
        this.authService = authService;
        this.kiralamaService = kiralamaService;
        this.qrKodService = qrKodService;
    }

    @GetMapping("/qr")
    public String qrMerkeziSayfasi(HttpServletRequest request, HttpSession session, Model model) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        Kullanici kullanici = authService.kullaniciGetir(kullaniciId);
        List<Istasyon> istasyonlar = kiralamaService.tumIstasyonlar();
        Map<Integer, String> istasyonAdlari = istasyonlar.stream()
                .collect(Collectors.toMap(Istasyon::getId, Istasyon::getIstasyonAdi));
        List<MikroArac> araclar = kiralamaService.araclariListele(null);
        Optional<Kiralama> aktifKiralama = kiralamaService.aktifKiralamaGetir(kullaniciId);

        model.addAttribute("kullanici", kullanici);
        model.addAttribute("ogrenciMi", kullanici instanceof Ogrenci);
        model.addAttribute("bakiye", kullanici instanceof Ogrenci ogrenci ? ogrenci.getBakiye() : 0.0);
        model.addAttribute("araclar", araclar);
        model.addAttribute("istasyonAdlari", istasyonAdlari);
        model.addAttribute("aktifKiralama", aktifKiralama.orElse(null));
        model.addAttribute("temelUrl", temelUrlOlustur(request));
        model.addAttribute("aktifSayfa", "qr");
        return "qr";
    }

    @GetMapping("/qr/img/{aracKodu}")
    public ResponseEntity<byte[]> qrResmiGetir(@PathVariable String aracKodu,
                                               @RequestParam(required = false, defaultValue = "false") boolean indir,
                                               HttpServletRequest request) {
        MikroArac arac = kiralamaService.aracGetirByKod(aracKodu);
        String hedefUrl = temelUrlOlustur(request) + "/arac/" + arac.getAracKodu();
        byte[] png = qrKodService.qrPngUret(hedefUrl, 260);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        if (indir) {
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename("QR-" + arac.getAracKodu() + ".png")
                    .build());
        }
        return ResponseEntity.ok().headers(headers).body(png);
    }

    @GetMapping("/arac/{aracKodu}")
    public String aracDetaySayfasi(@PathVariable String aracKodu,
                                   HttpSession session,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        int kullaniciId = (int) session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        Kullanici kullanici = authService.kullaniciGetir(kullaniciId);

        MikroArac arac;
        try {
            arac = kiralamaService.aracGetirByKod(aracKodu);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("hata", ex.getMessage());
            return "redirect:/qr";
        }

        List<Istasyon> istasyonlar = kiralamaService.tumIstasyonlar();
        Istasyon mevcutIstasyon = arac.getMevcutIstasyonId() == null ? null : istasyonlar.stream()
                .filter(i -> i.getId() == arac.getMevcutIstasyonId())
                .findFirst()
                .orElse(null);

        Optional<Kiralama> aktifKiralamaOpt = kiralamaService.aktifKiralamaGetir(kullaniciId);

        String kiralamaEngelMesaji = null;
        if (aktifKiralamaOpt.isPresent()) {
            kiralamaEngelMesaji = "Zaten devam eden bir sürüşünüz bulunuyor. Yeni araç kiralamadan önce mevcut sürüşü bitirin.";
        } else if ("Kullanımda".equals(arac.getDurum())) {
            kiralamaEngelMesaji = "Bu araç şu anda başka bir öğrenci tarafından kullanılıyor.";
        } else if (arac.getBataryaYuzdesi() < MikroArac.MINIMUM_KIRALAMA_BATARYASI) {
            kiralamaEngelMesaji = "Batarya seviyesi çok düşük (%" + arac.getBataryaYuzdesi()
                    + "). Kiralama için en az %" + MikroArac.MINIMUM_KIRALAMA_BATARYASI + " şarj gereklidir.";
        } else if (!"Müsait".equals(arac.getDurum())) {
            kiralamaEngelMesaji = "Araç şu anda kiralanmaya uygun değil (Durum: " + arac.getDurum() + ").";
        } else if (kullanici instanceof Ogrenci ogrenci) {
            double minAcilis = ogrenci.indirimliUcretHesapla(arac.getAcilisUcreti());
            if (ogrenci.getBakiye() < minAcilis) {
                kiralamaEngelMesaji = String.format("Yetersiz bakiye! Bu araç için en az %.2f TL açılış bakiyesi gereklidir.", minAcilis);
            }
        }

        model.addAttribute("kullanici", kullanici);
        model.addAttribute("ogrenciMi", kullanici instanceof Ogrenci);
        model.addAttribute("bakiye", kullanici instanceof Ogrenci ogrenci ? ogrenci.getBakiye() : 0.0);
        model.addAttribute("arac", arac);
        model.addAttribute("istasyon", mevcutIstasyon);
        model.addAttribute("aktifKiralama", aktifKiralamaOpt.orElse(null));
        model.addAttribute("kiralamaEngelMesaji", kiralamaEngelMesaji);
        model.addAttribute("aktifSayfa", "qr");
        return "arac-detay";
    }

    private String temelUrlOlustur(HttpServletRequest request) {
        String scheme = request.getScheme();
        String host = request.getServerName();
        int port = request.getServerPort();
        boolean standartPort = ("http".equalsIgnoreCase(scheme) && port == 80)
                || ("https".equalsIgnoreCase(scheme) && port == 443);
        return scheme + "://" + host + (standartPort ? "" : ":" + port);
    }
}
