package com.kampus.scooter;

import com.kampus.scooter.model.EBisiklet;
import com.kampus.scooter.model.EScooter;
import com.kampus.scooter.model.HizliScooter;
import com.kampus.scooter.model.Kiralanabilir;
import com.kampus.scooter.model.MikroArac;
import com.kampus.scooter.model.Ogrenci;
import com.kampus.scooter.model.SarjEdilebilir;
import com.kampus.scooter.model.Yonetici;
import com.kampus.scooter.repository.AracRepository;
import com.kampus.scooter.repository.KiralamaRepository;
import com.kampus.scooter.repository.KullaniciRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:target/test_kampus_scooter.db")
class KampusScooterSistemiTests {

    @Autowired
    private WebApplicationContext wac;

    @Autowired
    private AracRepository aracRepository;

    @Autowired
    private KiralamaRepository kiralamaRepository;

    @Autowired
    private KullaniciRepository kullaniciRepository;

    @Test
    void oopPolimorfizmVeKapsullemeTesti() {
        MikroArac scooter = new EScooter(1, "KMP-1", 80, "Müsait", 1);
        MikroArac bisiklet = new EBisiklet(2, "KMP-2", 80, "Müsait", 1);
        MikroArac sport = new HizliScooter(3, "KMP-3", 80, "Müsait", 1);

        assertInstanceOf(Kiralanabilir.class, scooter);
        assertInstanceOf(SarjEdilebilir.class, scooter);

        assertEquals(30.0, scooter.ucretHesapla(10), 0.01);
        assertEquals(38.0, bisiklet.ucretHesapla(10), 0.01);
        assertEquals(50.0, sport.ucretHesapla(10), 0.01);

        int bisikletTuketim = bisiklet.bataryaTuket(10);
        int scooterTuketim = scooter.bataryaTuket(10);
        int sportTuketim = sport.bataryaTuket(10);
        assertTrue(bisikletTuketim < scooterTuketim);
        assertTrue(scooterTuketim < sportTuketim);

        assertThrows(IllegalArgumentException.class, () -> scooter.setBataryaYuzdesi(105));
        assertThrows(IllegalArgumentException.class, () -> scooter.setBataryaYuzdesi(-1));

        Ogrenci ogrenci = new Ogrenci(1, "ogrenci1", "1234", "MUHAMMED NUR ELAMMAR", 150.0);
        Yonetici yonetici = new Yonetici(2, "admin", "1234", "AWES MADNİE");
        assertEquals(24.0, ogrenci.indirimliUcretHesapla(30.0), 0.01);
        assertEquals(30.0, yonetici.indirimliUcretHesapla(30.0), 0.01);

        MikroArac dusukBatarya = new HizliScooter(4, "KMP-4", 10, "Şarjda", 2);
        assertThrows(IllegalStateException.class, dusukBatarya::kiralamayiBaslat);
        dusukBatarya.bataryaDoldur();
        assertEquals(100, dusukBatarya.getBataryaYuzdesi());
        assertEquals("Müsait", dusukBatarya.getDurum());
    }

    @Test
    void oturumRolQrKampusVeSurusAkisiTesti() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();

        // Giris yapmayan kullanici /login'e yonlendirilir
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/kampus"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/qr"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // Ogrenci girisi
        MvcResult ogrenciGiris = mockMvc.perform(post("/login")
                        .param("kullaniciAdi", "ogrenci1")
                        .param("sifre", "1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession ogrenciSession = (MockHttpSession) ogrenciGiris.getRequest().getSession(false);
        assertNotNull(ogrenciSession);

        // Ogrenci /admin'e erisemez (403 Forbidden)
        mockMvc.perform(get("/admin").session(ogrenciSession))
                .andExpect(status().isForbidden());

        // /kampus istasyon kartlari ve arac detaylari gorunur
        mockMvc.perform(get("/kampus").session(ogrenciSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MUHAMMED NUR ELAMMAR")))
                .andExpect(content().string(containsString("Mühendislik Fakültesi")))
                .andExpect(content().string(containsString("KMP-SP-302")))
                .andExpect(content().string(containsString("Bakiye Yükle (+50 TL)")));

        // %10 bataryali KMP-SP-302 (id=6) kiralanamaz, Turkce uyari ile /kampus'a doner
        mockMvc.perform(post("/kiralama/baslat")
                        .param("aracId", "6")
                        .param("kaynak", "/kampus")
                        .session(ogrenciSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/kampus"))
                .andExpect(flash().attribute("hata", containsString("Batarya seviyesi çok düşük")));

        // /qr merkezi ve PNG uretimi
        mockMvc.perform(get("/qr").session(ogrenciSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/arac/KMP-SC-101")));

        mockMvc.perform(get("/qr/img/KMP-SC-101").session(ogrenciSession))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        // /arac/{aracKodu} detay sayfasi
        mockMvc.perform(get("/arac/KMP-SC-101").session(ogrenciSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("KMP-SC-101")))
                .andExpect(content().string(containsString("Tek Tuşla Sürüşü Başlat")));

        // Ogrenci 1 nolu araci (EScooter, %92 batarya) kiralar -> /surus'e yonlendirilir
        mockMvc.perform(post("/kiralama/baslat")
                        .param("aracId", "1")
                        .param("kaynak", "/arac/KMP-SC-101")
                        .session(ogrenciSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/surus"));

        // Aktif surusu olan ogrenci / veya /kampus'a giderse otomatik /surus'e yonlendirilir
        mockMvc.perform(get("/").session(ogrenciSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/surus"));
        mockMvc.perform(get("/kampus").session(ogrenciSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/surus"));

        // /surus ekrani canli kronometre ve +10 dk test butonunu icerir
        mockMvc.perform(get("/surus").session(ogrenciSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hızlı Test: +10 Dk İlerle")))
                .andExpect(content().string(containsString("Sürüşü Bitir ve Kilitle")));

        int aktifKiralamaId = kiralamaRepository.findAktifByKullaniciId(1).orElseThrow().getId();

        // 10 dk surus sonrasi 3 nolu istasyona (Yemekhane) birakir -> /kampus'a doner
        mockMvc.perform(post("/kiralama/bitir")
                        .param("kiralamaId", String.valueOf(aktifKiralamaId))
                        .param("bitisIstasyonId", "3")
                        .param("dakika", "10")
                        .session(ogrenciSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/kampus"));

        MikroArac teslimEdilenArac = aracRepository.findById(1).orElseThrow();
        assertEquals("Müsait", teslimEdilenArac.getDurum());
        assertEquals(3, teslimEdilenArac.getMevcutIstasyonId());
        assertEquals(82, teslimEdilenArac.getBataryaYuzdesi());

        Ogrenci guncelOgrenci = (Ogrenci) kullaniciRepository.findById(1).orElseThrow();
        assertEquals(126.0, guncelOgrenci.getBakiye(), 0.01);

        // Admin girisi ve %10 bataryali araci (id=6) sarj etme
        MvcResult adminGiris = mockMvc.perform(post("/login")
                        .param("kullaniciAdi", "admin")
                        .param("sifre", "1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"))
                .andReturn();

        MockHttpSession adminSession = (MockHttpSession) adminGiris.getRequest().getSession(false);
        assertNotNull(adminSession);

        mockMvc.perform(get("/admin").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Toplam Araç")))
                .andExpect(content().string(containsString("Aktif Sürüş")))
                .andExpect(content().string(containsString("Düşük Bataryalı Araç")))
                .andExpect(content().string(containsString("Toplam Ciro")))
                .andExpect(content().string(containsString("Bakıma Al")))
                .andExpect(content().string(containsString("KMP-SP-302")));

        // 1 nolu araci bakima al -> Sarjda olur, sonra tekrar Aktif Et -> Musait olur
        mockMvc.perform(post("/admin/arac/bakim-durum")
                        .param("aracId", "1")
                        .session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
        assertEquals("Şarjda", aracRepository.findById(1).orElseThrow().getDurum());

        mockMvc.perform(post("/admin/arac/bakim-durum")
                        .param("aracId", "1")
                        .session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
        assertEquals("Müsait", aracRepository.findById(1).orElseThrow().getDurum());

        mockMvc.perform(post("/admin/arac/sarj-et")
                        .param("aracId", "6")
                        .session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));

        MikroArac sarjEdilenArac = aracRepository.findById(6).orElseThrow();
        assertEquals(100, sarjEdilenArac.getBataryaYuzdesi());
        assertEquals("Müsait", sarjEdilenArac.getDurum());
    }
}
