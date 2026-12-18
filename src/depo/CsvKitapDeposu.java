package depo;

import model.Kitap;
import model.OkumaOturumu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {

    private static final String KITAPLAR_BASLIK = "kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan";
    private static final String OTURUMLAR_BASLIK = "kitapKodu;tarih;okunanSayfa";

    private final Path kitaplarDosyasi;
    private final Path oturumlarDosyasi;

    public CsvKitapDeposu() {
        this.kitaplarDosyasi = Path.of("veri", "kitaplar.csv");
        this.oturumlarDosyasi = Path.of("veri", "oturumlar.csv");
    }

    public CsvKitapDeposu(Path kitaplarDosyasi, Path oturumlarDosyasi) {
        this.kitaplarDosyasi = kitaplarDosyasi;
        this.oturumlarDosyasi = oturumlarDosyasi;
    }

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        ustKlasoruOlustur(kitaplarDosyasi);
        try (BufferedWriter yazici = Files.newBufferedWriter(kitaplarDosyasi, StandardCharsets.UTF_8)) {
            yazici.write(KITAPLAR_BASLIK);
            yazici.newLine();
            for (Kitap kitap : kitaplar) {
                yazici.write(kitap.csvSatirinaCevir());
                yazici.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> kitaplar = new ArrayList<>();
        if (!Files.exists(kitaplarDosyasi)) {
            System.out.println(kitaplarDosyasi.getFileName() + " bulunamadı, boş liste ile başlanıyor.");
            return kitaplar;
        }

        int satirNumarasi = 0;
        int atlananSayisi = 0;
        try (BufferedReader okuyucu = Files.newBufferedReader(kitaplarDosyasi, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirNumarasi++;
                if (satirNumarasi == 1 && satir.startsWith("\uFEFF")) {
                    satir = satir.substring(1);
                }
                if (satir.isBlank()) {
                    continue;
                }
                if (satirNumarasi == 1 && satir.trim().equals(KITAPLAR_BASLIK)) {
                    continue;
                }
                try {
                    kitaplar.add(Kitap.csvSatirindanOlustur(satir));
                } catch (IllegalArgumentException hata) {
                    atlananSayisi++;
                    System.out.println(kitaplarDosyasi.getFileName() + " " + satirNumarasi
                            + ". satır atlandı: " + hata.getMessage());
                }
            }
        }

        System.out.println(kitaplarDosyasi.getFileName() + ": " + kitaplar.size()
                + " kitap yüklendi, " + atlananSayisi + " satır atlandı.");
        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        ustKlasoruOlustur(oturumlarDosyasi);
        try (BufferedWriter yazici = Files.newBufferedWriter(oturumlarDosyasi, StandardCharsets.UTF_8)) {
            yazici.write(OTURUMLAR_BASLIK);
            yazici.newLine();
            for (OkumaOturumu oturum : oturumlar) {
                yazici.write(oturum.csvSatirinaCevir());
                yazici.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        if (!Files.exists(oturumlarDosyasi)) {
            System.out.println(oturumlarDosyasi.getFileName() + " bulunamadı, boş liste ile başlanıyor.");
            return oturumlar;
        }

        int satirNumarasi = 0;
        int atlananSayisi = 0;
        try (BufferedReader okuyucu = Files.newBufferedReader(oturumlarDosyasi, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirNumarasi++;
                if (satirNumarasi == 1 && satir.startsWith("\uFEFF")) {
                    satir = satir.substring(1);
                }
                if (satir.isBlank()) {
                    continue;
                }
                if (satirNumarasi == 1 && satir.trim().equals(OTURUMLAR_BASLIK)) {
                    continue;
                }
                try {
                    oturumlar.add(OkumaOturumu.csvSatirindanOlustur(satir));
                } catch (IllegalArgumentException hata) {
                    atlananSayisi++;
                    System.out.println(oturumlarDosyasi.getFileName() + " " + satirNumarasi
                            + ". satır atlandı: " + hata.getMessage());
                }
            }
        }

        System.out.println(oturumlarDosyasi.getFileName() + ": " + oturumlar.size()
                + " oturum yüklendi, " + atlananSayisi + " satır atlandı.");
        return oturumlar;
    }

    private void ustKlasoruOlustur(Path dosyaYolu) throws IOException {
        Path ustKlasor = dosyaYolu.getParent();
        if (ustKlasor != null) {
            Files.createDirectories(ustKlasor);
        }
    }
}
