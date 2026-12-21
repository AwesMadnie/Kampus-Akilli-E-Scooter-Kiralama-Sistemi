package com.kampus.scooter.service;

import com.kampus.scooter.model.Kullanici;
import com.kampus.scooter.repository.KullaniciRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final KullaniciRepository kullaniciRepository;

    public AuthService(KullaniciRepository kullaniciRepository) {
        this.kullaniciRepository = kullaniciRepository;
    }

    public Kullanici girisYap(String kullaniciAdi, String sifre) {
        if (kullaniciAdi == null || kullaniciAdi.isBlank() || sifre == null || sifre.isBlank()) {
            throw new IllegalArgumentException("Kullanıcı adı ve şifre boş bırakılamaz.");
        }

        Kullanici kullanici = kullaniciRepository.findByKullaniciAdi(kullaniciAdi.trim())
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı adı veya şifre hatalı."));

        if (!kullanici.getSifre().equals(sifre)) {
            throw new IllegalArgumentException("Kullanıcı adı veya şifre hatalı.");
        }
        return kullanici;
    }

    public Kullanici kullaniciGetir(int id) {
        return kullaniciRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı bulunamadı."));
    }
}
