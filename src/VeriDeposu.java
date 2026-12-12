import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Dersleri ve kartları bellekte tutar, UTF-8 metin dosyasına kaydeder / dosyadan yükler.
//
// Dosya biçimi (her satırda alanlar TAB karakteriyle ayrılır):
//   DERS <TAB> dersAdi
//   KART <TAB> dersAdi <TAB> soru <TAB> cevap
// Soru/cevap içindeki \ , TAB ve satır sonu karakterleri dosyaya \\ , \t , \n olarak yazılır,
// böylece özel karakterler dosya yapısını bozmaz.
public class VeriDeposu {

    private static final String DOSYA_ADI = "kartlar.txt";
    private static final String KULLANICI_DOSYASI = "kullanicilar.txt";
    private static final String[] VARSAYILAN_DERSLER =
            {"Matematik", "Türkçe", "Fen Bilimleri", "Sosyal Bilgiler", "İngilizce"};

    private final Path dosyaYolu;
    private final Path kullaniciDosyasi;
    private final ArrayList<Ders> dersler = new ArrayList<>();
    private final ArrayList<Kullanici> kullanicilar = new ArrayList<>();

    public VeriDeposu() {
        this(Paths.get(DOSYA_ADI), Paths.get(KULLANICI_DOSYASI));
    }

    public VeriDeposu(Path dosyaYolu, Path kullaniciDosyasi) {
        this.dosyaYolu = dosyaYolu;
        this.kullaniciDosyasi = kullaniciDosyasi;
    }

    public ArrayList<Ders> getDersler() {
        return dersler;
    }

    // Aynı adlı ders varsa onu, yoksa null döndürür.
    public Ders dersBul(String ad) {
        for (Ders ders : dersler) {
            if (ders.adiAyniMi(ad)) {
                return ders;
            }
        }
        return null;
    }

    public Ders dersEkle(String ad) {
        Ders yeniDers = new Ders(ad.trim());
        dersler.add(yeniDers);
        return yeniDers;
    }

    // kartlar.txt dosyasını okur. Uygulama hiçbir durumda çökmez:
    // dosya yoksa ya da okunamazsa varsayılan dersler yüklenir.
    // Sorun yoksa null, okuma hatası olduysa kullanıcıya gösterilecek mesajı döndürür.
    public String yukle() {
        dersler.clear();
        String hataMesaji = null;

        try {
            for (String satir : satirlariOku(dosyaYolu)) {
                satiriIsle(satir);
            }
        } catch (NoSuchFileException e) {
            // İlk çalıştırma: dosya henüz yok, bu bir hata sayılmaz
        } catch (AccessDeniedException e) {
            hataMesaji = "kartlar.txt dosyasını okuma izni yok.";
            dersler.clear();
        } catch (IOException e) {
            hataMesaji = "kartlar.txt okunamadı (dosya bozuk ya da UTF-8 değil).\n"
                    + "Eski dosyanın yedeği kartlar.txt.yedek adıyla saklandı.";
            dersler.clear();
            bozukDosyayiYedekle();
        }

        if (dersler.isEmpty()) {
            for (String ad : VARSAYILAN_DERSLER) {
                dersler.add(new Ders(ad));
            }
        }
        return hataMesaji;
    }

    // Dosyanın tüm satırlarını UTF-8 olarak okur.
    // try-with-resources: okuyucu, hata olsa bile blok sonunda otomatik kapatılır.
    private List<String> satirlariOku(Path dosya) throws IOException {
        ArrayList<String> satirlar = new ArrayList<>();
        try (BufferedReader okuyucu = Files.newBufferedReader(dosya, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satirlar.add(satir);
            }
        }
        return satirlar;
    }

    // Tüm dersleri ve kartları dosyaya yazar. Önce geçici dosyaya yazılır, sonra asıl dosyanın üzerine taşınır.
    public void kaydet() throws IOException {
        ArrayList<String> satirlar = new ArrayList<>();
        satirlar.add("# Ders Çalışma Kartları veri dosyası (UTF-8). Alanlar TAB ile ayrılır.");
        for (Ders ders : dersler) {
            satirlar.add("DERS\t" + kacir(ders.getAd()));
        }
        for (Ders ders : dersler) {
            for (CalismaKarti kart : ders.getKartlar()) {
                satirlar.add("KART\t" + kacir(ders.getAd()) + "\t"
                        + kacir(kart.getSoru()) + "\t" + kacir(kart.getCevap()));
            }
        }

        Path gecici = Paths.get(dosyaYolu.toString() + ".tmp");
        try {
            Files.write(gecici, satirlar, StandardCharsets.UTF_8);
            Files.move(gecici, dosyaYolu, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            // Yazma yarıda kalırsa geçici dosya ortada kalmasın
            try {
                Files.deleteIfExists(gecici);
            } catch (IOException e) {
                // Silinemezse bir sonraki kayıtta üzerine yazılır
            }
        }
    }

    // Dosyadaki tek bir satırı yorumlar; bozuk satırlar sessizce atlanır.
    private void satiriIsle(String satir) {
        if (satir.startsWith("﻿")) {
            satir = satir.substring(1); // Not Defteri'nin eklediği BOM işareti
        }
        if (satir.trim().isEmpty() || satir.startsWith("#")) {
            return;
        }

        String[] parcalar = satir.split("\t", -1);
        if (parcalar[0].equals("DERS") && parcalar.length == 2) {
            dersGetirVeyaEkle(coz(parcalar[1]));
        } else if (parcalar[0].equals("KART") && parcalar.length == 4) {
            Ders ders = dersGetirVeyaEkle(coz(parcalar[1]));
            if (ders != null) {
                ders.kartEkle(new CalismaKarti(coz(parcalar[2]), coz(parcalar[3])));
            }
        }
    }

    private Ders dersGetirVeyaEkle(String ad) {
        if (ad.trim().isEmpty()) {
            return null;
        }
        Ders ders = dersBul(ad);
        if (ders == null) {
            ders = dersEkle(ad);
        }
        return ders;
    }

    // Okunamayan dosyanın üzerine yazılıp veri kaybolmasın diye kopyası alınır.
    private void bozukDosyayiYedekle() {
        try {
            Path yedek = Paths.get(dosyaYolu.toString() + ".yedek");
            Files.copy(dosyaYolu, yedek, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // Yedek alınamazsa yapılacak bir şey yok; uygulama çalışmaya devam eder.
        }
    }

    // ---- Dışa aktarma ----

    // Verilen metni UTF-8 olarak dosyaya yazar (sonuç raporu için).
    // try-with-resources: blok bitince yazıcı hata olsa bile otomatik kapatılır.
    // Hatalar (AccessDeniedException, NoSuchFileException, IOException) çağırana iletilir.
    public void metinDosyasinaYaz(Path dosya, String metin) throws IOException {
        try (BufferedWriter yazici = Files.newBufferedWriter(dosya, StandardCharsets.UTF_8)) {
            for (String satir : metin.split("\n")) {
                yazici.write(satir);
                yazici.newLine();
            }
        }
    }

    // ---- Kullanıcı hesapları ----

    // kullanicilar.txt dosyasını okur. Satır biçimi: kullaniciAdi <TAB> sifre <TAB> rol
    // Dosya yoksa örnek hesaplarla oluşturulur. Okunamazsa örnek hesaplarla giriş yapılabilir.
    // Sorun yoksa null, okuma hatası olduysa kullanıcıya gösterilecek mesajı döndürür.
    public String kullanicilariYukle() {
        kullanicilar.clear();
        String hataMesaji = null;
        boolean dosyaYok = false;

        try {
            for (String satir : satirlariOku(kullaniciDosyasi)) {
                kullaniciSatiriniIsle(satir);
            }
        } catch (NoSuchFileException e) {
            dosyaYok = true;
        } catch (AccessDeniedException e) {
            hataMesaji = "kullanicilar.txt dosyasını okuma izni yok.";
            kullanicilar.clear();
        } catch (IOException e) {
            hataMesaji = "kullanicilar.txt okunamadı (dosya bozuk ya da UTF-8 değil).";
            kullanicilar.clear();
        }

        if (kullanicilar.isEmpty()) {
            kullanicilar.add(new Kullanici("ogretmen", "1234", Kullanici.OGRETMEN));
            kullanicilar.add(new Kullanici("ogrenci", "1234", Kullanici.OGRENCI));
            if (dosyaYok) {
                ornekKullaniciDosyasiOlustur();
            }
        }
        return hataMesaji;
    }

    // Kullanıcı adı ve şifre doğruysa hesabı, değilse null döndürür.
    public Kullanici kullaniciBul(String kullaniciAdi, String sifre) {
        for (Kullanici kullanici : kullanicilar) {
            if (kullanici.bilgilerDogruMu(kullaniciAdi, sifre)) {
                return kullanici;
            }
        }
        return null;
    }

    private void kullaniciSatiriniIsle(String satir) {
        if (satir.startsWith("\uFEFF")) {
            satir = satir.substring(1);
        }
        if (satir.trim().isEmpty() || satir.startsWith("#")) {
            return;
        }
        String[] parcalar = satir.split("\t", -1);
        if (parcalar.length == 3) {
            String ad = parcalar[0].trim();
            String sifre = parcalar[1];
            String rol = parcalar[2].trim().toUpperCase(Locale.ROOT);
            boolean rolGecerli = rol.equals(Kullanici.OGRETMEN) || rol.equals(Kullanici.OGRENCI);
            if (!ad.isEmpty() && !sifre.isEmpty() && rolGecerli) {
                kullanicilar.add(new Kullanici(ad, sifre, rol));
            }
        }
    }

    private void ornekKullaniciDosyasiOlustur() {
        ArrayList<String> satirlar = new ArrayList<>();
        satirlar.add("# Ders Çalışma Kartları - kullanıcı hesapları (UTF-8). Alanlar TAB ile ayrılır.");
        satirlar.add("# Eğitim amaçlı örnek hesaplardır. Biçim: kullaniciAdi<TAB>sifre<TAB>rol (OGRETMEN / OGRENCI)");
        satirlar.add("ogretmen\t1234\t" + Kullanici.OGRETMEN);
        satirlar.add("ogrenci\t1234\t" + Kullanici.OGRENCI);
        try {
            Files.write(kullaniciDosyasi, satirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // Dosya oluşturulamasa da örnek hesaplar bellekte olduğu için giriş yapılabilir.
        }
    }

    // ---- Kaçış işlemleri ----

    // Özel karakterleri dosyaya yazılabilir hâle getirir.
    static String kacir(String metin) {
        StringBuilder sonuc = new StringBuilder();
        for (char c : metin.toCharArray()) {
            if (c == '\\') {
                sonuc.append("\\\\");
            } else if (c == '\t') {
                sonuc.append("\\t");
            } else if (c == '\n') {
                sonuc.append("\\n");
            } else if (c == '\r') {
                sonuc.append("\\r");
            } else {
                sonuc.append(c);
            }
        }
        return sonuc.toString();
    }

    // kacir() işleminin tersi.
    static String coz(String metin) {
        StringBuilder sonuc = new StringBuilder();
        for (int i = 0; i < metin.length(); i++) {
            char c = metin.charAt(i);
            if (c == '\\' && i + 1 < metin.length()) {
                char sonraki = metin.charAt(++i);
                if (sonraki == 't') {
                    sonuc.append('\t');
                } else if (sonraki == 'n') {
                    sonuc.append('\n');
                } else if (sonraki == 'r') {
                    sonuc.append('\r');
                } else {
                    sonuc.append(sonraki);
                }
            } else {
                sonuc.append(c);
            }
        }
        return sonuc.toString();
    }
}
