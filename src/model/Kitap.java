package model;

import java.util.Locale;

public class Kitap {

    public static final String CSV_AYIRICI = ";";

    private final String kitapKodu;
    private final String baslik;
    private final String yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi,
                 OkumaDurumu durum, int puan) {
        if (kitapKodu == null || !kitapKodu.trim().matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu (KT-000 biçiminde olmalı): " + kitapKodu);
        }
        if (baslik == null || baslik.isBlank()) {
            throw new IllegalArgumentException("Kitap başlığı boş olamaz");
        }
        if (baslik.contains(CSV_AYIRICI)) {
            throw new IllegalArgumentException("Kitap başlığında ';' karakteri kullanılamaz");
        }
        if (yazar == null || yazar.isBlank()) {
            throw new IllegalArgumentException("Yazar adı boş olamaz");
        }
        if (yazar.contains(CSV_AYIRICI)) {
            throw new IllegalArgumentException("Yazar adında ';' karakteri kullanılamaz");
        }
        if (tur == null) {
            throw new IllegalArgumentException("Kitap türü boş olamaz");
        }
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException("Sayfa sayısı 1 ile 3000 arasında olmalı: " + sayfaSayisi);
        }
        if (durum == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz");
        }
        if (puan < 0 || puan > 5) {
            throw new IllegalArgumentException("Puan 0 ile 5 arasında olmalı: " + puan);
        }
        if (puan > 0 && durum != OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("1-5 arası puan yalnızca durumu BITTI olan kitaplarda geçerlidir");
        }

        this.kitapKodu = kitapKodu.trim();
        this.baslik = baslik.trim();
        this.yazar = yazar.trim();
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = durum;
        this.puan = puan;
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public int getPuan() {
        return puan;
    }

    public boolean bittiMi() {
        return durum == OkumaDurumu.BITTI;
    }

    public void setDurum(OkumaDurumu yeniDurum) {
        if (yeniDurum == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz");
        }
        if (yeniDurum != OkumaDurumu.BITTI && this.puan > 0) {
            throw new IllegalArgumentException("Puan verilmiş bitmiş bir kitabın durumu geri alınamaz");
        }
        this.durum = yeniDurum;
    }

    public void setPuan(int yeniPuan) {
        if (this.durum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca bitmiş kitaplara puan verilebilir");
        }
        if (yeniPuan < 1 || yeniPuan > 5) {
            throw new IllegalArgumentException("Puan 1 ile 5 arasında olmalı: " + yeniPuan);
        }
        this.puan = yeniPuan;
    }

    public String csvSatirinaCevir() {
        return String.join(CSV_AYIRICI,
                kitapKodu,
                baslik,
                yazar,
                tur.name(),
                Integer.toString(sayfaSayisi),
                durum.name(),
                Integer.toString(puan));
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("boş satır");
        }
        String[] parcalar = satir.split(CSV_AYIRICI, -1);
        if (parcalar.length != 7) {
            throw new IllegalArgumentException("eksik veya fazla alan (7 bekleniyor, " + parcalar.length + " var)");
        }

        String kod = parcalar[0].trim();
        String kitapBaslik = parcalar[1].trim();
        String kitapYazar = parcalar[2].trim();

        Tur kitapTuru;
        try {
            kitapTuru = Tur.valueOf(parcalar[3].trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException("bilinmeyen tür (" + parcalar[3].trim() + ")");
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[4].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("sayfa sayısı sayı değil (" + parcalar[4].trim() + ")");
        }

        OkumaDurumu okumaDurumu;
        try {
            okumaDurumu = OkumaDurumu.valueOf(parcalar[5].trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException("bilinmeyen okuma durumu (" + parcalar[5].trim() + ")");
        }

        int kitapPuani;
        try {
            kitapPuani = Integer.parseInt(parcalar[6].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("puan sayı değil (" + parcalar[6].trim() + ")");
        }

        return new Kitap(kod, kitapBaslik, kitapYazar, kitapTuru, sayfa, okumaDurumu, kitapPuani);
    }

    @Override
    public String toString() {
        String puanMetni = (puan == 0) ? "Puan yok" : puan + "/5";
        return kitapKodu + " | " + baslik + " | " + yazar + " | " + tur.getGorunenAd()
                + " | " + sayfaSayisi + " sayfa | " + durum + " | " + puanMetni;
    }
}
