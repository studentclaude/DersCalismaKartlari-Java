# Ders Çalışma Kartları Uygulaması

Görsel Programlama dersi final projesi (10 numaralı proje). İlkokul ve ortaokul öğrencilerinin derslere
çalışmasını kolaylaştıran, öğretmenlerin derslere göre soru-cevap kartları hazırladığı bir Java Swing uygulaması.

- **IDE:** IntelliJ IDEA
- **Dil:** Java (JDK 8 ve üzeri)
- **Arayüz:** IntelliJ Swing UI Designer (GUI Form, `.form` dosyaları). Bileşenler Java koduyla oluşturulmaz.
- **Veri:** UTF-8 metin dosyaları (`kartlar.txt`, `kullanicilar.txt`); veritabanı ve harici kütüphane yok.

## Özellikler

| Ekran | Özellikler |
|---|---|
| Giriş | Kitap simgesi, kullanıcı adı + şifre, rol hesaba göre otomatik (öğretmen / öğrenci) |
| Öğretmen | Ders seçme, yeni ders, kart ekle / güncelle / sil, kart tablosu, **arama** ve **sütuna göre sıralama**, boş alan engeli, otomatik kayıt, Çıkış Yap |
| Öğrenci (normal mod) | Ders seçme, önceki / sonraki / rastgele kart, cevabı göster-gizle, kendini Doğru/Yanlış değerlendirme (kart başına bir kez), sayaçlar, kart numarası, yeni oturum, sonuç |
| Zorlu Oyun | Rastgele sıra, tekrar yok, cevabı yazma, 30 sn süre (`javax.swing.Timer`), büyük-küçük harf/boşluk duyarsız kontrol, yanlışta doğru cevap |
| Sonuç | Doğru / yanlış / başarı oranı, **sonucu TXT dosyasına kaydetme** (`JFileChooser`) |

Örnek hesaplar (eğitim amaçlı): `ogretmen / 1234`, `ogrenci / 1234`.
`kartlar.txt` içinde 5 ders ve 50 örnek soru vardır.

## Proje yapısı

```
kartlar.txt          dersler ve kartlar (UTF-8, TAB ayrımlı)
kullanicilar.txt     kullanıcı hesapları (UTF-8, TAB ayrımlı)
src/
  Main.java                    başlangıç
  AnaPencere.java/.form        tek pencere, CardLayout ile ekran geçişleri
  GirisEkrani.java/.form       kullanıcı adı + şifre girişi
  OgretmenEkrani.java/.form    ders ve kart yönetimi
  OgrenciEkrani.java/.form     normal çalışma modu
  OyunEkrani.java/.form        zorlu oyun modu
  SonucEkrani.java/.form       sonuç ve TXT dışa aktarma
  CalismaKarti.java            soru-cevap kartı
  Ders.java                    ders ve kart listesi
  Kullanici.java               kullanıcı hesabı ve rolü
  VeriDeposu.java              dosya okuma/yazma, hata yönetimi
  kitap.png                    giriş ekranı simgesi
```

## IntelliJ IDEA'da çalıştırma

1. Depoyu klonlayın ya da ZIP olarak indirip IntelliJ'de **File > Open** ile proje klasörünü açın.
2. `src` klasörü **Sources Root** olmalı (sağ tık > Mark Directory as > Sources Root).
3. **File > Project Structure > Project SDK**: JDK 8 veya üzeri.
4. **Settings > Editor > GUI Designer > Generate GUI into: Binary class files** (varsayılan).
5. **Settings > Editor > File Encodings**: UTF-8.
6. **Build > Rebuild Project**, ardından `Main` sınıfını çalıştırın.

Çalışma klasörü proje kök klasörü olmalıdır (IntelliJ'in varsayılanı); `kartlar.txt` ve `kullanicilar.txt`
oradan okunur. Dosyalar yoksa uygulama çökmez: varsayılan dersler ve örnek hesaplarla açılır.

## Dosya biçimleri

```
kartlar.txt       DERS<TAB>Matematik
                  KART<TAB>Matematik<TAB>7 + 8 kaçtır?<TAB>15
kullanicilar.txt  ogretmen<TAB>1234<TAB>OGRETMEN
```
Soru/cevaptaki `\`, TAB ve satır sonu dosyaya `\\`, `\t`, `\n` olarak yazılır; dosya yapısı bozulmaz.

## Bilinen sınırlar

- Şifreler düz metin olarak saklanır (eğitim amaçlı örnek hesaplar; kayıt olma / şifre değiştirme yok).
- Zorlu oyunda cevap, kartın cevabıyla (büyük-küçük harf ve baştaki/sondaki boşluk dışında) aynı olmalıdır.
- Ders silme / yeniden adlandırma yoktur.
