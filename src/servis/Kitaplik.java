package servis;

import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

public class Kitaplik {

    private final List<Kitap> kitaplar = new ArrayList<>();
    private final List<OkumaOturumu> oturumlar = new ArrayList<>();

    public Kitaplik() {
    }

    public Kitaplik(List<Kitap> baslangicKitaplari, List<OkumaOturumu> baslangicOturumlari) {
        if (baslangicKitaplari != null) {
            kitaplar.addAll(baslangicKitaplari);
        }
        if (baslangicOturumlari != null) {
            oturumlar.addAll(baslangicOturumlari);
        }
    }

    public void kitapEkle(Kitap kitap) {
        if (kitap == null) {
            throw new IllegalArgumentException("Eklenecek kitap boş olamaz");
        }
        if (kitapBulVeyaNull(kitap.getKitapKodu()) != null) {
            throw new IllegalArgumentException("Bu kitap kodu zaten kayıtlı: " + kitap.getKitapKodu());
        }
        kitaplar.add(kitap);
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        if (kosul == null) {
            throw new IllegalArgumentException("Filtre koşulu boş olamaz");
        }
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar) {
            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }
        }
        return sonuc;
    }

    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        if (siralama == null) {
            throw new IllegalArgumentException("Sıralama ölçütü boş olamaz");
        }
        List<Kitap> kopya = new ArrayList<>(kitaplar);
        kopya.sort(siralama);
        return kopya;
    }

    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Durumu BITTI olan kitaba oturum eklenemez: " + kitap.getKitapKodu());
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı pozitif olmalı: " + okunanSayfa);
        }

        int mevcutOkunan = toplamOkunanSayfa(kitap.getKitapKodu());
        int yeniToplam = mevcutOkunan + okunanSayfa;
        if (yeniToplam > kitap.getSayfaSayisi()) {
            throw new IllegalArgumentException("Toplam okunan sayfa kitabın sayfa sayısını aşamaz (şu ana kadar: "
                    + mevcutOkunan + ", kitap: " + kitap.getSayfaSayisi() + " sayfa)");
        }

        OkumaOturumu yeniOturum = new OkumaOturumu(kitap.getKitapKodu(), tarih, okunanSayfa);
        oturumlar.add(yeniOturum);

        if (yeniToplam == kitap.getSayfaSayisi()) {
            kitap.setDurum(OkumaDurumu.BITTI);
        } else if (kitap.getDurum() == OkumaDurumu.OKUNACAK) {
            kitap.setDurum(OkumaDurumu.OKUNUYOR);
        }
    }

    public void kitapSil(String kitapKodu) {
        String arananKod = (kitapKodu == null) ? "" : kitapKodu.trim();
        boolean silindi = kitaplar.removeIf(kitap -> kitap.getKitapKodu().equals(arananKod));
        if (!silindi) {
            throw new IllegalArgumentException("Silinecek kitap bulunamadı: " + kitapKodu);
        }
        oturumlar.removeIf(oturum -> oturum.kitapKodu().equals(arananKod));
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> sonuc = new TreeMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            Kitap kitap = kitapBulVeyaNull(oturum.kitapKodu());
            if (kitap != null) {
                sonuc.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum);
            }
        }
        return sonuc;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> sonuc = new TreeMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            sonuc.computeIfAbsent(oturum.kitapKodu(), kitapKodu -> new ArrayList<>()).add(oturum);
        }
        return sonuc;
    }

    public void puanVer(String kitapKodu, int puan) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap.getDurum() != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca bitmiş kitaplara puan verilebilir ("
                    + kitap.getKitapKodu() + " durumu: " + kitap.getDurum() + ")");
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Puan 1 ile 5 arasında olmalı: " + puan);
        }
        kitap.setPuan(puan);
    }

    public Kitap kitapBul(String kitapKodu) {
        Kitap kitap = kitapBulVeyaNull(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Bu koda sahip kitap bulunamadı: " + kitapKodu);
        }
        return kitap;
    }

    public int toplamOkunanSayfa(String kitapKodu) {
        String arananKod = (kitapKodu == null) ? "" : kitapKodu.trim();
        int toplam = 0;
        for (OkumaOturumu oturum : oturumlar) {
            if (oturum.kitapKodu().equals(arananKod)) {
                toplam += oturum.okunanSayfa();
            }
        }
        return toplam;
    }

    public int toplamKitapSayisi() {
        return kitaplar.size();
    }

    public Map<OkumaDurumu, Integer> durumSayilari() {
        Map<OkumaDurumu, Integer> sonuc = new TreeMap<>();
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            sonuc.put(durum, 0);
        }
        kitaplar.forEach(kitap -> sonuc.merge(kitap.getDurum(), 1, Integer::sum));
        return sonuc;
    }

    public Kitap enCokSayfaOkunanKitap() {
        Map<String, List<OkumaOturumu>> gruplar = kitapBazindaOturumlar();
        Kitap enCokOkunan = null;
        int enYuksekSayfa = 0;

        for (Map.Entry<String, List<OkumaOturumu>> giris : gruplar.entrySet()) {
            Kitap kitap = kitapBulVeyaNull(giris.getKey());
            if (kitap == null) {
                continue;
            }
            int toplamSayfa = 0;
            for (OkumaOturumu oturum : giris.getValue()) {
                toplamSayfa += oturum.okunanSayfa();
            }
            if (toplamSayfa > enYuksekSayfa) {
                enYuksekSayfa = toplamSayfa;
                enCokOkunan = kitap;
            }
        }
        return enCokOkunan;
    }

    public int puanliKitapSayisi() {
        int sayac = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.bittiMi() && kitap.getPuan() > 0) {
                sayac++;
            }
        }
        return sayac;
    }

    public double ortalamaPuan() {
        int toplamPuan = 0;
        int puanliAdet = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.bittiMi() && kitap.getPuan() > 0) {
                toplamPuan += kitap.getPuan();
                puanliAdet++;
            }
        }
        if (puanliAdet == 0) {
            return 0.0;
        }
        return (double) toplamPuan / puanliAdet;
    }

    public List<Kitap> tumKitaplar() {
        return new ArrayList<>(kitaplar);
    }

    public List<OkumaOturumu> tumOturumlar() {
        return new ArrayList<>(oturumlar);
    }

    private Kitap kitapBulVeyaNull(String kitapKodu) {
        if (kitapKodu == null) {
            return null;
        }
        String arananKod = kitapKodu.trim();
        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapKodu().equals(arananKod)) {
                return kitap;
            }
        }
        return null;
    }
}
