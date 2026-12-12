# Geliştirme Planı

Esas alınan kaynak: `Taka-source14/DersCalismaKartlari---Java-Projesi`, `main` dalı, commit `f969143`
(2026-12-11). Geliştirme bu depodan kopyalanan yeni depoda yapılır; orijinal depo değiştirilmez.

## Başlangıç durumu (f969143)

- 6 GUI Form (`AnaPencere`, `GirisEkrani`, `OgretmenEkrani`, `OgrenciEkrani`, `OyunEkrani`, `SonucEkrani`),
  varsayılan Swing yazı tipleri ve renkleri.
- `kartlar.txt`: 5 ders, 50 örnek soru (korunacak).
- Çalışan özellikler: öğretmen ekranı (ders ekle, kart ekle/güncelle/sil, tablo), öğrenci normal modu,
  Zorlu Oyun (30 sn, rastgele, tekrar yok), sonuç ekranı, UTF-8 dosya saklama.
- Konteynerde IntelliJ form derleyicisi (javac2) ile derlendi; 96 otomatik kontrol geçti.

## Hoca gereksinimleriyle karşılaştırma

| Gereksinim | Tür | Başlangıç | Aşama |
|---|---|---|---|
| Kullanıcı adı + şifreli giriş ekranı, proje adı/görseli | Zorunlu | Yok (iki düğme) | 1 |
| Öğretmen / öğrenci rolü, ders seçimi | Zorunlu | Var | — |
| Oyunlaştırma | Zorunlu | Var (Zorlu Oyun) | korunur |
| UI Designer ile arayüz, olaylar kodda | Zorunlu | Var | — |
| JFileChooser + sonuçları TXT'ye aktarma | Zorunlu | Yok | 2 |
| UTF-8, Path/Files | Zorunlu | Var | — |
| try-with-resources, NoSuchFile/AccessDenied/IOException, JOptionPane uyarıları | Zorunlu | Kısmen | 3 |
| JTable sıralama + RowFilter ile arama | Derste örnek | Yok | 4 |
| JList, JMenuBar, SwingWorker, NumberFormatException | Derste örnek | Yok | Eklenmeyecek (gerek yok / JMenuBar paletten eklenemiyor) |

## Aşamalar (her biri ayrı commit) — hepsi tamamlandı, ayrıntı: PROJECT_STATUS.md

1. **Giriş ekranı:** kitap simgesi, `JTextField` kullanıcı adı, `JPasswordField` şifre, Giriş düğmesi.
   Hesaplar `kullanicilar.txt` (ogretmen/1234, ogrenci/1234); rol hesaptan belirlenir. Ekranlarda "Çıkış Yap".
2. **TXT dışa aktarma:** Sonuç ekranında "Sonucu TXT Olarak Kaydet"; `JFileChooser`, `BufferedWriter`, UTF-8.
3. **Dosya ve hata yönetimi:** `BufferedReader` ile try-with-resources, istisna türüne göre anlaşılır mesajlar.
4. **Öğretmen ekranında arama ve sıralama:** `TableRowSorter` + `RowFilter`.
5. **Son kontroller ve dokümanlar** (README, PROJECT_STATUS).

Kapsam dışı: kayıt olma, şifre değiştirme, şifreleme, veritabanı, harici kütüphane.
