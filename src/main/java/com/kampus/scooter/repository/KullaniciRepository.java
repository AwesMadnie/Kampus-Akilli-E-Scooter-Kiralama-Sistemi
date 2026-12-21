package com.kampus.scooter.repository;

import com.kampus.scooter.model.Kullanici;
import com.kampus.scooter.model.Ogrenci;
import com.kampus.scooter.model.Yonetici;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class KullaniciRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Kullanici> kullaniciRowMapper = (rs, rowNum) -> {
        int id = rs.getInt("id");
        String kullaniciAdi = rs.getString("kullanici_adi");
        String sifre = rs.getString("sifre");
        String adSoyad = rs.getString("ad_soyad");
        String rol = rs.getString("rol");
        double bakiye = rs.getDouble("bakiye");

        if ("ADMIN".equals(rol)) {
            return new Yonetici(id, kullaniciAdi, sifre, adSoyad);
        }
        return new Ogrenci(id, kullaniciAdi, sifre, adSoyad, bakiye);
    };

    public KullaniciRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Kullanici> findByKullaniciAdi(String kullaniciAdi) {
        List<Kullanici> sonuc = jdbcTemplate.query(
                "SELECT id, kullanici_adi, sifre, ad_soyad, rol, bakiye FROM kullanicilar WHERE kullanici_adi = ?",
                kullaniciRowMapper,
                kullaniciAdi
        );
        return sonuc.stream().findFirst();
    }

    public Optional<Kullanici> findById(int id) {
        List<Kullanici> sonuc = jdbcTemplate.query(
                "SELECT id, kullanici_adi, sifre, ad_soyad, rol, bakiye FROM kullanicilar WHERE id = ?",
                kullaniciRowMapper,
                id
        );
        return sonuc.stream().findFirst();
    }

    public List<Kullanici> findAll() {
        return jdbcTemplate.query(
                "SELECT id, kullanici_adi, sifre, ad_soyad, rol, bakiye FROM kullanicilar ORDER BY id",
                kullaniciRowMapper
        );
    }

    public void updateBakiye(int kullaniciId, double yeniBakiye) {
        jdbcTemplate.update(
                "UPDATE kullanicilar SET bakiye = ? WHERE id = ?",
                yeniBakiye, kullaniciId
        );
    }
}
