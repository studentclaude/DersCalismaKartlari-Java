import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;

// Uygulamanın tek penceresi. anaPanel (CardLayout) içinde tüm ekranlar üst üste durur,
// aynı anda yalnızca biri görünür. Ekranlar arası geçişi bu sınıf yapar.
public class AnaPencere {

    // Form bileşeni (AnaPencere.form)
    private JPanel anaPanel;

    // CardLayout içindeki ekranların adları
    private static final String GIRIS = "giris";
    private static final String OGRETMEN = "ogretmen";
    private static final String OGRENCI = "ogrenci";
    private static final String OYUN = "oyun";
    private static final String SONUC = "sonuc";

    private final JFrame pencere;
    private final VeriDeposu veriDeposu;
    private final boolean veriDosyasiOkundu;
    private final boolean kullaniciDosyasiOkundu;
    private Kullanici aktifKullanici; // giriş yapan hesap (çıkışta null)

    private final GirisEkrani girisEkrani;
    private final OgretmenEkrani ogretmenEkrani;
    private final OgrenciEkrani ogrenciEkrani;
    private final OyunEkrani oyunEkrani;
    private final SonucEkrani sonucEkrani;

    public AnaPencere() {
        // Önce kayıtlı dersler ve kartlar dosyadan yüklenir
        veriDeposu = new VeriDeposu();
        veriDosyasiOkundu = veriDeposu.yukle();
        kullaniciDosyasiOkundu = veriDeposu.kullanicilariYukle();

        girisEkrani = new GirisEkrani(this, veriDeposu);
        ogretmenEkrani = new OgretmenEkrani(this, veriDeposu);
        ogrenciEkrani = new OgrenciEkrani(this, veriDeposu);
        oyunEkrani = new OyunEkrani(this);
        sonucEkrani = new SonucEkrani(this, veriDeposu);

        anaPanel.add(girisEkrani.getAnaPanel(), GIRIS);
        anaPanel.add(ogretmenEkrani.getAnaPanel(), OGRETMEN);
        anaPanel.add(ogrenciEkrani.getAnaPanel(), OGRENCI);
        anaPanel.add(oyunEkrani.getAnaPanel(), OYUN);
        anaPanel.add(sonucEkrani.getAnaPanel(), SONUC);

        pencere = new JFrame("Ders Çalışma Kartları");
        pencere.setContentPane(anaPanel);
        pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pencere.setSize(900, 620);
        pencere.setLocationRelativeTo(null);
    }

    public void goster() {
        pencere.setVisible(true);
        if (!veriDosyasiOkundu) {
            JOptionPane.showMessageDialog(pencere,
                    "Veri dosyası (kartlar.txt) okunamadı. Varsayılan dersler yüklendi.\n"
                            + "Eski dosyanın yedeği kartlar.txt.yedek adıyla saklandı.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
        if (!kullaniciDosyasiOkundu) {
            JOptionPane.showMessageDialog(pencere,
                    "Kullanıcı dosyası (kullanicilar.txt) okunamadı.\n"
                            + "Örnek hesaplarla giriş yapabilirsiniz.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }

    // Giriş başarılıysa rolüne göre öğretmen ya da öğrenci ekranı açılır
    public void girisYapildi(Kullanici kullanici) {
        aktifKullanici = kullanici;
        pencere.setTitle("Ders Çalışma Kartları - " + kullanici.getKullaniciAdi());
        if (kullanici.ogretmenMi()) {
            ogretmenEkraniniAc();
        } else {
            ogrenciEkraniniAc();
        }
    }

    public void cikisYap() {
        aktifKullanici = null;
        pencere.setTitle("Ders Çalışma Kartları");
        girisEkrani.ekranAcildi();
        ekraniGoster(GIRIS);
    }

    public void ogretmenEkraniniAc() {
        ogretmenEkrani.ekranAcildi();
        ekraniGoster(OGRETMEN);
    }

    public void ogrenciEkraniniAc() {
        ogrenciEkrani.ekranAcildi();
        ekraniGoster(OGRENCI);
    }

    public void oyunBaslat(Ders ders) {
        oyunEkrani.oyunuBaslat(ders);
        ekraniGoster(OYUN);
    }

    public void sonucGoster(String baslik, Ders ders, boolean oyunMu, int dogru, int yanlis, int bos) {
        sonucEkrani.sonucuGoster(baslik, ders, oyunMu, dogru, yanlis, bos);
        ekraniGoster(SONUC);
    }

    private void ekraniGoster(String ekranAdi) {
        CardLayout duzen = (CardLayout) anaPanel.getLayout();
        duzen.show(anaPanel, ekranAdi);
    }
}
