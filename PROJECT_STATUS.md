# Proje Durumu

Son güncelleme: 2026-12-12

## Geliştirme aşamaları

| # | Aşama | Commit | Durum |
|---|---|---|---|
| 0 | Mevcut proje incelendi, plan çıkarıldı | `84ac461` | ✅ |
| 1 | Kullanıcı adı + şifreyle giriş, kitap simgesi, Çıkış Yap | `ad90113` | ✅ |
| 2 | Sonuçları TXT'ye aktarma (JFileChooser, BufferedWriter) | `7c35814` | ✅ |
| 3 | Dosya okuma ve hata yönetimi (try-with-resources, istisna türleri) | `cc971c2` | ✅ |
| 4 | Öğretmen ekranında arama ve sıralama (TableRowSorter, RowFilter) | `3b10917` | ✅ |
| 5 | Son kontroller, README, durum dosyası | bu commit | ✅ |

Başlangıç noktası: orijinal depodaki `f969143` commit'i (6 form, 50 örnek soru). Soru verileri değiştirilmedi.

## Gerçekleştirilen testler (konteyner ortamında)

- **Derleme:** IntelliJ GUI Designer'ın form derleyicisi `javac2` (7.0.3, Maven Central) ile; tüm formlar ve
  binding'ler hatasız. Java 8 hedefli (`-source 8 -target 8`), JDK 21 ile derlendi.
- **Otomatik arayüz testi:** uygulama sanal ekranda (xvfb) gerçekten açılıp düğmelere basılarak 136 kontrol
  yapıldı, **136'sı geçti**. Kapsam:
  - Giriş: boş alan, hatalı şifre, doğru hesaplar, rol yönlendirme, çıkış ve tekrar giriş, kullanıcı dosyası
    (yok / elle yazılmış / bozuk).
  - Öğretmen: kart ekle / güncelle / sil, boş alan engeli, yeni ders, aynı adlı ders engeli; arama (Türkçe büyük
    harf, cevapta arama, özel karakter); sıralı ve filtreli tabloda doğru kartın güncellenmesi ve silinmesi.
  - Öğrenci: tüm gezinme düğmeleri, tek puanlama kuralı, rastgele kart (60 deneme), oturum sonu.
  - Oyun: doğru cevap (boşluk ve büyük harf farkıyla), yanlış cevap, boş cevap, süre dolması, gerçek Timer geri
    sayımı, soru tekrarı olmaması, Oyundan Çık.
  - Sonuç: TXT kaydetme (JFileChooser), `.txt` uzantısının eklenmesi, üzerine yazma onayı (Evet/Hayır), iptal,
    olmayan klasör hatası, UTF-8 içerik.
  - Dosya: UTF-8 ve özel karakterlerin korunması, BOM, bozuk satırlar, geçersiz UTF-8, boş dosya, eksik dosya.
- **İzin hataları:** okuma ve yazma izni olmayan dosyalar ayrı bir yetkisiz kullanıcıyla (`nobody`) denendi;
  `AccessDeniedException` doğru yakalandı ve mesaj üretildi.
- **Gerçek veri:** depodaki `kartlar.txt` okundu: 5 ders × 10 soru = 50 kart.

## Yapılamayan testler

- Uygulama **IntelliJ IDEA'nın içinde** çalıştırılmadı ve formlar **UI Designer'da görsel olarak açılmadı**
  (bu ortamda IntelliJ yok). Kullanılan `javac2` sürümü eski olduğu için IntelliJ'in güncel form derleyicisinden
  farklı davranabilir.
- Windows ortamı ve Windows'taki `JFileChooser` görünümü denenmedi (testler Linux'ta yapıldı).
- İzin hatalarının JOptionPane pencereleri arayüz üzerinden değil, `VeriDeposu` düzeyinde denendi.

## Bekleyen işler

- [ ] Kullanıcı: IntelliJ'de açıp çalıştırma ve aşağıdaki kontrol listesini uygulama.
- [ ] Rapor (Word), sunum (15–20 slayt), afiş, çalışma rehberi: yazılım onaylandıktan sonra.

## IntelliJ'de yapılması gerekenler (kullanıcı)

1. Projeyi açın, **Build > Rebuild Project**, `Main`'i çalıştırın.
2. Her `.form` dosyasını çift tıklayıp UI Designer'da açın; hata ya da kırmızı uyarı olmadığını kontrol edin.
   IntelliJ formları açarken küçük biçim değişiklikleri yapabilir; bu normaldir.
3. Kontrol listesi:
   - [ ] Giriş ekranında kitap simgesi görünüyor mu?
   - [ ] `ogretmen/1234` öğretmen ekranını, `ogrenci/1234` öğrenci ekranını açıyor mu? Yanlış şifre uyarı veriyor mu?
   - [ ] Öğretmen ekranında "Ara:" kutusu filtreliyor mu, sütun başlığına tıklayınca sıralıyor mu?
   - [ ] Sonuç ekranında "Sonucu TXT Olarak Kaydet" ile Masaüstü'ne kayıt yapılıp Türkçe karakterler doğru görünüyor mu?
   - [ ] Uygulamayı kapatıp açınca eklenen kartlar duruyor mu?
4. Rapor için ekran görüntüleri: hem çalışan uygulamadan hem de UI Designer'dan (palet ve bileşen ağacı) alın.

## Palet üzerinden eklenen bileşenler (yeniden yapmak isterseniz)

Bu bileşenler `.form` dosyalarında hazır olarak bulunur. Hocaya göstermek ya da kendiniz yapmak için UI Designer'da:

| Form | Paletten sürüklenen | Field name (binding) | Özellikler |
|---|---|---|---|
| GirisEkrani | JLabel | (yok) | `icon`: `kitap.png`, `text`: boş |
| GirisEkrani | JLabel ×2 | (yok) | "Kullanıcı adı:", "Şifre:" |
| GirisEkrani | JTextField | `kullaniciAdiAlani` | |
| GirisEkrani | JPasswordField | `sifreAlani` | |
| GirisEkrani | JButton | `girisButonu` | `text`: Giriş Yap |
| GirisEkrani | Vertical Spacer ×2 | — | içeriği dikeyde ortalamak için en üst ve en alt satıra |
| SonucEkrani | JButton | `txtKaydetButonu` | `text`: Sonucu TXT Olarak Kaydet |
| OgretmenEkrani | JLabel + JTextField | `aramaAlani` | `columns`: 15, "Ara:" etiketi |

Yeniden adlandırılan düğmeler: Öğretmen/Öğrenci `anaMenuButonu` → `cikisButonu` ("Çıkış Yap"),
Oyun `anaMenuButonu` → `oyundanCikButonu` ("Oyundan Çık"), Sonuç `anaMenuButonu` → `ogrenciEkraninaDonButonu`.
Field name, Property Inspector'daki **field name** kutusundan değiştirilir ve Java sınıfındaki alan adıyla aynı olmalıdır.
