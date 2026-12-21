package com.kampus.scooter.controller;

import com.kampus.scooter.config.AuthInterceptor;
import com.kampus.scooter.model.Kullanici;
import com.kampus.scooter.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginSayfasi(HttpSession session, Model model) {
        Object kullaniciId = session.getAttribute(AuthInterceptor.SESSION_KULLANICI_ID);
        if (kullaniciId != null) {
            Object rol = session.getAttribute(AuthInterceptor.SESSION_ROL);
            return "ADMIN".equals(rol) ? "redirect:/admin" : "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String loginIslemi(@RequestParam String kullaniciAdi,
                              @RequestParam String sifre,
                              HttpSession session,
                              Model model) {
        try {
            Kullanici kullanici = authService.girisYap(kullaniciAdi, sifre);
            session.setAttribute(AuthInterceptor.SESSION_KULLANICI_ID, kullanici.getId());
            session.setAttribute(AuthInterceptor.SESSION_ROL, kullanici.getRol());
            session.setAttribute("OTURUM_AD_SOYAD", kullanici.getAdSoyad());

            return kullanici.yoneticiMi() ? "redirect:/admin" : "redirect:/";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("hata", ex.getMessage());
            model.addAttribute("sonKullaniciAdi", kullaniciAdi);
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logoutPost(HttpSession session) {
        session.invalidate();
        return "redirect:/login?cikis=1";
    }

    @GetMapping("/logout")
    public String logoutGet(HttpSession session) {
        session.invalidate();
        return "redirect:/login?cikis=1";
    }

    @GetMapping("/yetkisiz")
    public String yetkisizSayfasi() {
        return "yetkisiz";
    }
}
