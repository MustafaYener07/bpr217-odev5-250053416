import depo.CsvKitapDeposu;
import depo.KitapDeposu;
import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;
import servis.Kitaplik;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final Locale TURKCE = Locale.forLanguageTag("tr-TR");
    private static final Scanner klavye = new Scanner(System.in, StandardCharsets.UTF_8);

    public static void main(String[] args) {
        System.out.println("BPR217 Ödev 5 | Mustafa Yener Şahin | 250053416");
        System.out.println();

        KitapDeposu depo = new CsvKitapDeposu();
        List<Kitap> yuklenenKitaplar;
        List<OkumaOturumu> yuklenenOturumlar;

        try {
            yuklenenKitaplar = depo.kitaplariYukle();
            yuklenenOturumlar = depo.oturumlariYukle();
        } catch (IOException hata) {
            System.out.println("Veriler yüklenemedi: " + hata.getMessage());
            System.out.println("Mevcut dosyaları korumak için program kapatılıyor.");
            return;
        }

        Kitaplik kitaplik = new Kitaplik(yuklenenKitaplar, yuklenenOturumlar);
        boolean devamEdiyor = true;

        while (devamEdiyor) {
            menuyuYazdir();
            if (!klavye.hasNextLine()) {
                break;
            }
            String secim = klavye.nextLine().trim();

            switch (secim) {
                case "1":
                    kitapEkleAkisi(kitaplik);
                    break;
                case "2":
                    kitaplariListeleAkisi(kitaplik);
                    break;
                case "3":
                    kitaplariFiltreleAkisi(kitaplik);
                    break;
                case "4":
                    oturumEkleAkisi(kitaplik);
                    break;
                case "5":
                    puanVerAkisi(kitaplik);
                    break;
                case "6":
                    istatistikleriYazdir(kitaplik);
                    break;
                case "7":
                    kitapSilAkisi(kitaplik);
                    break;
                case "8":
                    verileriKaydet(kitaplik, depo);
                    break;
                case "0":
                    verileriKaydet(kitaplik, depo);
                    devamEdiyor = false;
                    break;
                default:
                    System.out.println("Geçersiz seçim. Lütfen 0-8 arasında bir numara girin.");
            }
        }

        System.out.println("Görüşmek üzere!");
    }

    private static void menuyuYazdir() {
        System.out.println();
        System.out.println("=== Okuma Günlüğü Menüsü ===");
        System.out.println("1) Kitap ekle");
        System.out.println("2) Kitapları listele");
        System.out.println("3) Kitapları filtrele");
        System.out.println("4) Okuma oturumu ekle");
        System.out.println("5) Puan ver");
        System.out.println("6) İstatistikler");
        System.out.println("7) Kitap sil");
        System.out.println("8) Kaydet");
        System.out.println("0) Kaydet ve çık");
        System.out.print("Seçiminiz: ");
        System.out.flush();
    }

    private static void kitapEkleAkisi(Kitaplik kitaplik) {
        try {
            String kitapKodu = satirOku("Kitap kodu (ör. KT-007): ").trim();
            String baslik = satirOku("Başlık: ");
            String yazar = satirOku("Yazar: ");
            Tur tur = turSec();
            int sayfaSayisi = tamSayiOku("Sayfa sayısı (1-3000): ",
                    "Sayfa sayısı geçerli bir tam sayı olmalı");

            Kitap yeniKitap = new Kitap(kitapKodu, baslik, yazar, tur, sayfaSayisi);
            kitaplik.kitapEkle(yeniKitap);
            System.out.println("Kitap eklendi: " + yeniKitap);
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private static void kitaplariListeleAkisi(Kitaplik kitaplik) {
        if (kitaplik.toplamKitapSayisi() == 0) {
            System.out.println("Kayıtlı kitap bulunmuyor.");
            return;
        }

        System.out.println("Sıralama ölçütü:");
        System.out.println("1) Başlığa göre (A-Z)");
        System.out.println("2) Önce türe sonra başlığa göre");
        System.out.println("3) Sayfa sayısına göre (büyükten küçüğe)");
        String secim = satirOku("Seçiminiz: ").trim();

        List<Kitap> siraliListe;
        switch (secim) {
            case "1":
                siraliListe = kitaplik.sirala(Comparator.comparing(Kitap::getBaslik));
                break;
            case "2":
                siraliListe = kitaplik.sirala(
                        Comparator.comparing(Kitap::getTur).thenComparing(Kitap::getBaslik));
                break;
            case "3":
                siraliListe = kitaplik.sirala(
                        Comparator.comparingInt(Kitap::getSayfaSayisi).reversed());
                break;
            default:
                System.out.println("Geçersiz sıralama seçimi.");
                return;
        }

        siraliListe.forEach(System.out::println);
    }

    private static void kitaplariFiltreleAkisi(Kitaplik kitaplik) {
        System.out.println("Filtre seçin:");
        System.out.println("1) Bitenler");
        System.out.println("2) 300 sayfadan uzunlar");
        System.out.println("3) Seçilen türdekiler");
        System.out.println("4) Yazar adına göre ara");
        String secim = satirOku("Seçiminiz: ").trim();

        try {
            List<Kitap> filtrelenenler;
            switch (secim) {
                case "1":
                    filtrelenenler = kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
                    break;
                case "2":
                    filtrelenenler = kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
                    break;
                case "3":
                    Tur secilenTur = turSec();
                    filtrelenenler = kitaplik.filtrele(kitap -> kitap.getTur() == secilenTur);
                    break;
                case "4":
                    String arananMetin = satirOku("Yazar adında aranacak metin: ").trim().toLowerCase(TURKCE);
                    if (arananMetin.isBlank()) {
                        System.out.println("Hata: Arama metni boş olamaz.");
                        return;
                    }
                    filtrelenenler = kitaplik.filtrele(
                            kitap -> kitap.getYazar().toLowerCase(TURKCE).contains(arananMetin));
                    break;
                default:
                    System.out.println("Geçersiz filtre seçimi.");
                    return;
            }

            if (filtrelenenler.isEmpty()) {
                System.out.println("Bu kritere uyan kitap bulunamadı.");
            } else {
                filtrelenenler.forEach(kitap -> System.out.println("  " + kitap));
            }
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private static void oturumEkleAkisi(Kitaplik kitaplik) {
        try {
            String kitapKodu = satirOku("Kitap kodu: ").trim();
            String tarihGirdisi = satirOku("Tarih (yyyy-aa-gg, boş bırakırsanız bugün): ").trim();
            LocalDate tarih = tarihGirdisi.isEmpty() ? LocalDate.now() : LocalDate.parse(tarihGirdisi);
            int okunanSayfa = tamSayiOku("Okunan sayfa sayısı: ",
                    "Okunan sayfa sayısı geçerli bir tam sayı olmalı");

            kitaplik.oturumEkle(kitapKodu, tarih, okunanSayfa);
            Kitap guncelKitap = kitaplik.kitapBul(kitapKodu);
            int toplamOkunan = kitaplik.toplamOkunanSayfa(guncelKitap.getKitapKodu());
            System.out.println("Oturum eklendi: " + guncelKitap.getKitapKodu()
                    + " | Tarih: " + tarih
                    + " | Toplam okunan: " + toplamOkunan + "/" + guncelKitap.getSayfaSayisi()
                    + " | Yeni durum: " + guncelKitap.getDurum());
        } catch (DateTimeParseException hata) {
            System.out.println("Hata: Tarih yyyy-aa-gg biçiminde olmalı (ör. 2026-12-18).");
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private static void puanVerAkisi(Kitaplik kitaplik) {
        try {
            String kitapKodu = satirOku("Puan verilecek kitap kodu: ").trim();
            int puan = tamSayiOku("Puan (1-5): ", "Puan 1 ile 5 arasında bir tam sayı olmalı");

            kitaplik.puanVer(kitapKodu, puan);
            Kitap kitap = kitaplik.kitapBul(kitapKodu);
            System.out.println("Puan kaydedildi: " + kitap.getBaslik() + " -> " + kitap.getPuan() + "/5");
        } catch (IllegalArgumentException | IllegalStateException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private static void istatistikleriYazdir(Kitaplik kitaplik) {
        System.out.println("=== İstatistikler ===");
        System.out.println("Toplam kitap sayısı: " + kitaplik.toplamKitapSayisi());

        System.out.println("Duruma göre kitap sayıları:");
        kitaplik.durumSayilari().forEach(
                (durum, adet) -> System.out.println("  " + durum + ": " + adet));

        Map<Tur, Integer> turSayfalari = kitaplik.turBazindaOkunanSayfa();
        System.out.println("Tür bazında okunan sayfa:");
        if (turSayfalari.isEmpty()) {
            System.out.println("  Henüz kayıtlı okuma oturumu yok.");
        } else {
            turSayfalari.forEach(
                    (tur, sayfa) -> System.out.println("  " + tur.getGorunenAd() + ": " + sayfa + " sayfa"));
        }

        Kitap enCokOkunan = kitaplik.enCokSayfaOkunanKitap();
        if (enCokOkunan == null) {
            System.out.println("En çok sayfa okunan kitap: Henüz okuma oturumu girilmedi.");
        } else {
            int okunanSayfa = kitaplik.toplamOkunanSayfa(enCokOkunan.getKitapKodu());
            System.out.println("En çok sayfa okunan kitap: " + enCokOkunan.getBaslik()
                    + " (" + enCokOkunan.getKitapKodu() + ") - " + okunanSayfa + " sayfa");
        }

        int puanliAdet = kitaplik.puanliKitapSayisi();
        if (puanliAdet == 0) {
            System.out.println("Ortalama puan: Henüz puan verilmiş bitmiş kitap yok.");
        } else {
            System.out.println(String.format(TURKCE, "Ortalama puan: %.2f / 5 (%d bitmiş kitap)",
                    kitaplik.ortalamaPuan(), puanliAdet));
        }
    }

    private static void kitapSilAkisi(Kitaplik kitaplik) {
        try {
            String kitapKodu = satirOku("Silinecek kitap kodu: ").trim();
            kitaplik.kitapSil(kitapKodu);
            System.out.println("Kitap ve ilgili okuma oturumları silindi: " + kitapKodu);
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private static void verileriKaydet(Kitaplik kitaplik, KitapDeposu depo) {
        try {
            depo.kitaplariKaydet(kitaplik.tumKitaplar());
            depo.oturumlariKaydet(kitaplik.tumOturumlar());
            System.out.println("Veriler kaydedildi (" + kitaplik.toplamKitapSayisi()
                    + " kitap, " + kitaplik.tumOturumlar().size() + " oturum).");
        } catch (IOException hata) {
            System.out.println("Kaydetme hatası: " + hata.getMessage());
        }
    }

    private static Tur turSec() {
        Tur[] turler = Tur.values();
        for (int sira = 0; sira < turler.length; sira++) {
            System.out.println((sira + 1) + ") " + turler[sira].getGorunenAd());
        }
        int numara = tamSayiOku("Tür numarası: ", "Tür numarası geçerli bir tam sayı olmalı");
        if (numara < 1 || numara > turler.length) {
            throw new IllegalArgumentException("Geçersiz tür numarası: " + numara);
        }
        return turler[numara - 1];
    }

    private static String satirOku(String istem) {
        System.out.print(istem);
        System.out.flush();
        if (!klavye.hasNextLine()) {
            return "";
        }
        return klavye.nextLine();
    }

    private static int tamSayiOku(String istem, String hataMesaji) {
        String girdi = satirOku(istem).trim();
        try {
            return Integer.parseInt(girdi);
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException(hataMesaji + " (girilen: " + girdi + ")");
        }
    }
}
