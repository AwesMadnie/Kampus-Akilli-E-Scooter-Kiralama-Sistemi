package com.kampus.scooter.repository;

import com.kampus.scooter.model.EBisiklet;
import com.kampus.scooter.model.EScooter;
import com.kampus.scooter.model.HizliScooter;
import com.kampus.scooter.model.MikroArac;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AracRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<MikroArac> aracRowMapper = (rs, rowNum) -> {
        int id = rs.getInt("id");
        String aracKodu = rs.getString("arac_kodu");
        String tip = rs.getString("tip");
        int batarya = rs.getInt("batarya_yuzdesi");
        String durum = rs.getString("durum");
        int istasyonObj = rs.getInt("istasyon_id");
        Integer istasyonId = rs.wasNull() ? null : istasyonObj;

        return switch (tip) {
            case "SCOOTER" -> new EScooter(id, aracKodu, batarya, durum, istasyonId);
            case "BISIKLET" -> new EBisiklet(id, aracKodu, batarya, durum, istasyonId);
            case "SPORT" -> new HizliScooter(id, aracKodu, batarya, durum, istasyonId);
            default -> throw new IllegalStateException("Bilinmeyen araç tipi: " + tip);
        };
    };

    public AracRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MikroArac> findAll() {
        return jdbcTemplate.query(
                "SELECT id, arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id FROM araclar ORDER BY id",
                aracRowMapper
        );
    }

    public List<MikroArac> findByIstasyonId(int istasyonId) {
        return jdbcTemplate.query(
                "SELECT id, arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id FROM araclar WHERE istasyon_id = ? ORDER BY id",
                aracRowMapper,
                istasyonId
        );
    }

    public Optional<MikroArac> findById(int id) {
        return jdbcTemplate.query(
                "SELECT id, arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id FROM araclar WHERE id = ?",
                aracRowMapper,
                id
        ).stream().findFirst();
    }

    public Optional<MikroArac> findByAracKodu(String aracKodu) {
        if (aracKodu == null || aracKodu.isBlank()) {
            return Optional.empty();
        }
        return jdbcTemplate.query(
                "SELECT id, arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id FROM araclar WHERE UPPER(arac_kodu) = ?",
                aracRowMapper,
                aracKodu.trim().toUpperCase()
        ).stream().findFirst();
    }

    public void save(MikroArac arac) {
        jdbcTemplate.update(
                "INSERT INTO araclar (arac_kodu, tip, batarya_yuzdesi, durum, istasyon_id) VALUES (?, ?, ?, ?, ?)",
                arac.getAracKodu(), arac.getTip(), arac.getBataryaYuzdesi(), arac.getDurum(), arac.getMevcutIstasyonId()
        );
    }

    public void update(MikroArac arac) {
        jdbcTemplate.update(
                "UPDATE araclar SET arac_kodu = ?, tip = ?, batarya_yuzdesi = ?, durum = ?, istasyon_id = ? WHERE id = ?",
                arac.getAracKodu(), arac.getTip(), arac.getBataryaYuzdesi(), arac.getDurum(), arac.getMevcutIstasyonId(), arac.getId()
        );
    }

    public int countKiralamalarByAracId(int aracId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM kiralamalar WHERE arac_id = ?",
                Integer.class,
                aracId
        );
        return count != null ? count : 0;
    }

    public void deleteById(int aracId) {
        jdbcTemplate.update("DELETE FROM araclar WHERE id = ?", aracId);
    }
}
