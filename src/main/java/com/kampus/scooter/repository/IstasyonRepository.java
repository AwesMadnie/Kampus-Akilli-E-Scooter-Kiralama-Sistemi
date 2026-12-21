package com.kampus.scooter.repository;

import com.kampus.scooter.model.Istasyon;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class IstasyonRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Istasyon> istasyonRowMapper = (rs, rowNum) -> {
        Istasyon istasyon = new Istasyon(
                rs.getInt("id"),
                rs.getString("istasyon_adi"),
                rs.getString("konum_aciklama"),
                rs.getInt("kapasite")
        );
        istasyon.setMusaitAracSayisi(rs.getInt("musait_arac_sayisi"));
        return istasyon;
    };

    public IstasyonRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Istasyon> findAll() {
        String sql = """
                SELECT i.id, i.istasyon_adi, i.konum_aciklama, i.kapasite,
                       COUNT(CASE WHEN a.durum = 'Müsait' THEN 1 END) AS musait_arac_sayisi
                FROM istasyonlar i
                LEFT JOIN araclar a ON a.istasyon_id = i.id
                GROUP BY i.id, i.istasyon_adi, i.konum_aciklama, i.kapasite
                ORDER BY i.id
                """;
        return jdbcTemplate.query(sql, istasyonRowMapper);
    }

    public Optional<Istasyon> findById(int id) {
        String sql = """
                SELECT i.id, i.istasyon_adi, i.konum_aciklama, i.kapasite,
                       COUNT(CASE WHEN a.durum = 'Müsait' THEN 1 END) AS musait_arac_sayisi
                FROM istasyonlar i
                LEFT JOIN araclar a ON a.istasyon_id = i.id
                WHERE i.id = ?
                GROUP BY i.id, i.istasyon_adi, i.konum_aciklama, i.kapasite
                """;
        return jdbcTemplate.query(sql, istasyonRowMapper, id).stream().findFirst();
    }

    public void save(Istasyon istasyon) {
        jdbcTemplate.update(
                "INSERT INTO istasyonlar (istasyon_adi, konum_aciklama, kapasite) VALUES (?, ?, ?)",
                istasyon.getIstasyonAdi(), istasyon.getKonumAciklama(), istasyon.getKapasite()
        );
    }
}
