package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {

    public static final String CSV_AYIRICI = ";";

    public OkumaOturumu {
        if (kitapKodu == null || !kitapKodu.trim().matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu (KT-000 biçiminde olmalı): " + kitapKodu);
        }
        if (tarih == null) {
            throw new IllegalArgumentException("Oturum tarihi boş olamaz");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı pozitif olmalı: " + okunanSayfa);
        }
        kitapKodu = kitapKodu.trim();
    }

    public String csvSatirinaCevir() {
        return String.join(CSV_AYIRICI,
                kitapKodu,
                tarih.toString(),
                Integer.toString(okunanSayfa));
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("boş satır");
        }
        String[] parcalar = satir.split(CSV_AYIRICI, -1);
        if (parcalar.length != 3) {
            throw new IllegalArgumentException("eksik veya fazla alan (3 bekleniyor, " + parcalar.length + " var)");
        }

        String kod = parcalar[0].trim();

        LocalDate oturumTarihi;
        try {
            oturumTarihi = LocalDate.parse(parcalar[1].trim());
        } catch (DateTimeParseException hata) {
            throw new IllegalArgumentException("geçersiz tarih (" + parcalar[1].trim() + ")");
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[2].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("okunan sayfa sayı değil (" + parcalar[2].trim() + ")");
        }

        return new OkumaOturumu(kod, oturumTarihi, sayfa);
    }

    @Override
    public String toString() {
        return kitapKodu + " | " + tarih + " | " + okunanSayfa + " sayfa";
    }
}
