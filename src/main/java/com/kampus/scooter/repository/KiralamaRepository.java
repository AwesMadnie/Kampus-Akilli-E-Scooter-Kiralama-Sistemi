package com.kampus.scooter.repository;

import com.kampus.scooter.model.Kiralama;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class KiralamaRepository {

    private static final String DETAYLI_SELECT = """
            SELECT k.id, k.kullanici_id, k.arac_id, k.baslangic_istasyon_id, k.bitis_istasyon_id,
                   k.dakika, k.toplam_ucret, k.durum, k.tarih,
                   u.ad_soyad AS kullanici_ad_soyad,
                   a.arac_kodu AS arac_kodu,
                   a.tip AS arac_tip,
                   i1.istasyon_adi AS baslangic_istasyon_adi,
                   i2.istasyon_adi AS bitis_istasyon_adi
            FROM kiralamalar k
            JOIN kullanicilar u ON u.id = k.kullanici_id
            JOIN araclar a ON a.id = k.arac_id
            JOIN istasyonlar i1 ON i1.id = k.baslangic_istasyon_id
            LEFT JOIN istasyonlar i2 ON i2.id = k.bitis_istasyon_id
            """;

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Kiralama> kiralamaRowMapper = (rs, rowNum) -> {
        Kiralama k = new Kiralama();
        k.setId(rs.getInt("id"));
        k.setKullaniciId(rs.getInt("kullanici_id"));
        k.setAracId(rs.getInt("arac_id"));
        k.setBaslangicIstasyonId(rs.getInt("baslangic_istasyon_id"));
        int bitisObj = rs.getInt("bitis_istasyon_id");
        k.setBitisIstasyonId(rs.wasNull() ? null : bitisObj);
        k.setDakika(rs.getInt("dakika"));
        k.setToplamUcret(rs.getDouble("toplam_ucret"));
        k.setDurum(rs.getString("durum"));
        k.setTarih(rs.getString("tarih"));
        k.setKullaniciAdSoyad(rs.getString("kullanici_ad_soyad"));
        k.setAracKodu(rs.getString("arac_kodu"));
        k.setAracTip(rs.getString("arac_tip"));
        k.setBaslangicIstasyonAdi(rs.getString("baslangic_istasyon_adi"));
        k.setBitisIstasyonAdi(rs.getString("bitis_istasyon_adi"));
        return k;
    };

    public KiralamaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Kiralama> findAktifByKullaniciId(int kullaniciId) {
        String sql = DETAYLI_SELECT + " WHERE k.kullanici_id = ? AND k.durum = 'Aktif' ORDER BY k.id DESC LIMIT 1";
        return jdbcTemplate.query(sql, kiralamaRowMapper, kullaniciId).stream().findFirst();
    }

    public Optional<Kiralama> findById(int id) {
        String sql = DETAYLI_SELECT + " WHERE k.id = ?";
        return jdbcTemplate.query(sql, kiralamaRowMapper, id).stream().findFirst();
    }

    public List<Kiralama> findByKullaniciId(int kullaniciId) {
        String sql = DETAYLI_SELECT + " WHERE k.kullanici_id = ? ORDER BY k.id DESC";
        return jdbcTemplate.query(sql, kiralamaRowMapper, kullaniciId);
    }

    public List<Kiralama> findAllDetayli() {
        String sql = DETAYLI_SELECT + " ORDER BY k.id DESC";
        return jdbcTemplate.query(sql, kiralamaRowMapper);
    }

    public void kiralamaBaslatKaydet(Kiralama kiralama) {
        jdbcTemplate.update(
                "INSERT INTO kiralamalar (kullanici_id, arac_id, baslangic_istasyon_id, bitis_istasyon_id, dakika, toplam_ucret, durum, tarih) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                kiralama.getKullaniciId(),
                kiralama.getAracId(),
                kiralama.getBaslangicIstasyonId(),
                null,
                0,
                0.0,
                "Aktif",
                kiralama.getTarih()
        );
    }

    public void kiralamaBitirKaydet(Kiralama kiralama) {
        jdbcTemplate.update(
                "UPDATE kiralamalar SET bitis_istasyon_id = ?, dakika = ?, toplam_ucret = ?, durum = ? WHERE id = ?",
                kiralama.getBitisIstasyonId(),
                kiralama.getDakika(),
                kiralama.getToplamUcret(),
                kiralama.getDurum(),
                kiralama.getId()
        );
    }
}
