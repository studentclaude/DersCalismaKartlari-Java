import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;

// Öğrenci ekranı - normal çalışma modu.
// Seçilen dersin kartları gezilir; öğrenci cevabı görüp kendini "Doğru / Yanlış" diye değerlendirir.
public class OgrenciEkrani implements ActionListener {

    // Form bileşenleri (OgrenciEkrani.form)
    private JPanel anaPanel;
    private JComboBox<Ders> dersKutusu;
    private JLabel kartNoEtiketi;
    private JTextArea soruAlani;
    private JTextArea cevapAlani;
    private JLabel dogruEtiketi;
    private JLabel yanlisEtiketi;
    private JButton oncekiButonu;
    private JButton cevapGosterButonu;
    private JButton sonrakiButonu;
    private JButton rastgeleButonu;
    private JButton dogruButonu;
    private JButton yanlisButonu;
    private JButton oturumuBitirButonu;
    private JButton yeniOturumButonu;
    private JButton zorluOyunButonu;
    private JButton cikisButonu;

    private final AnaPencere pencere;
    private final VeriDeposu veriDeposu;
    private final Random random = new Random();

    // Oturum bilgileri
    private int aktifKart = -1;
    private boolean cevapGorunuyor = false;
    private int dogruSayisi = 0;
    private int yanlisSayisi = 0;
    private final ArrayList<Integer> puanlananKartlar = new ArrayList<>();

    // Combo program tarafından doldurulurken olayların çalışmaması için
    private boolean listeYukleniyor = false;

    public OgrenciEkrani(AnaPencere pencere, VeriDeposu veriDeposu) {
        this.pencere = pencere;
        this.veriDeposu = veriDeposu;

        dersKutusu.addActionListener(this);
        oncekiButonu.addActionListener(this);
        cevapGosterButonu.addActionListener(this);
        sonrakiButonu.addActionListener(this);
        rastgeleButonu.addActionListener(this);
        dogruButonu.addActionListener(this);
        yanlisButonu.addActionListener(this);
        oturumuBitirButonu.addActionListener(this);
        yeniOturumButonu.addActionListener(this);
        zorluOyunButonu.addActionListener(this);
        cikisButonu.addActionListener(this);
    }

    public JPanel getAnaPanel() {
        return anaPanel;
    }

    // Ekran her açıldığında ders listesi yenilenir ve yeni bir çalışma oturumu başlar
    public void ekranAcildi() {
        listeYukleniyor = true;
        Ders onceki = secilenDers();
        dersKutusu.removeAllItems();
        for (Ders ders : veriDeposu.getDersler()) {
            dersKutusu.addItem(ders);
        }
        if (onceki != null && veriDeposu.getDersler().contains(onceki)) {
            dersKutusu.setSelectedItem(onceki);
        }
        listeYukleniyor = false;
        yeniOturumBaslat();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (listeYukleniyor) {
            return;
        }
        Object kaynak = e.getSource();
        if (kaynak == dersKutusu || kaynak == yeniOturumButonu) {
            yeniOturumBaslat();
        } else if (kaynak == oncekiButonu) {
            aktifKart--;
            kartGoster();
        } else if (kaynak == sonrakiButonu) {
            aktifKart++;
            kartGoster();
        } else if (kaynak == rastgeleButonu) {
            rastgeleKartSec();
        } else if (kaynak == cevapGosterButonu) {
            cevabiGosterGizle();
        } else if (kaynak == dogruButonu) {
            puanVer(true);
        } else if (kaynak == yanlisButonu) {
            puanVer(false);
        } else if (kaynak == oturumuBitirButonu) {
            oturumuBitir();
        } else if (kaynak == zorluOyunButonu) {
            zorluOyunuBaslat();
        } else if (kaynak == cikisButonu) {
            pencere.cikisYap();
        }
    }

    // Sayaçları sıfırlar ve seçili dersin ilk kartını gösterir
    private void yeniOturumBaslat() {
        dogruSayisi = 0;
        yanlisSayisi = 0;
        puanlananKartlar.clear();
        sayaclariYaz();

        if (kartSayisi() == 0) {
            aktifKart = -1;
            cevapGorunuyor = false;
            kartNoEtiketi.setText("Kart yok");
            soruAlani.setText("Bu derste henüz kart yok.\n"
                    + "Kartları öğretmen ekranından ekleyebilirsiniz.");
            cevapAlani.setText("");
            cevapGosterButonu.setText("Cevabı Göster");
            butonlariGuncelle();
            return;
        }
        aktifKart = 0;
        kartGoster();
    }

    // Seçili kartın sorusunu gösterir, cevabı gizler
    private void kartGoster() {
        CalismaKarti kart = kartlar().get(aktifKart);
        soruAlani.setText("Soru: " + kart.getSoru());
        cevapAlani.setText("Cevabı görmek için \"Cevabı Göster\" düğmesine basınız.");
        cevapGorunuyor = false;
        cevapGosterButonu.setText("Cevabı Göster");
        butonlariGuncelle();
    }

    // Mevcut kart dışında rastgele bir kart seçer
    private void rastgeleKartSec() {
        if (kartSayisi() > 1) {
            int yeniSira = random.nextInt(kartSayisi() - 1);
            if (yeniSira >= aktifKart) {
                yeniSira++;
            }
            aktifKart = yeniSira;
            kartGoster();
        }
    }

    private void cevabiGosterGizle() {
        if (aktifKart < 0) {
            return;
        }
        cevapGorunuyor = !cevapGorunuyor;
        if (cevapGorunuyor) {
            cevapAlani.setText("Cevap: " + kartlar().get(aktifKart).getCevap());
            cevapGosterButonu.setText("Cevabı Gizle");
        } else {
            cevapAlani.setText("Cevabı görmek için \"Cevabı Göster\" düğmesine basınız.");
            cevapGosterButonu.setText("Cevabı Göster");
        }
        butonlariGuncelle();
    }

    // Her kart bir oturumda yalnızca bir kez, cevap görüldükten sonra puanlanabilir
    private void puanVer(boolean dogru) {
        if (aktifKart < 0 || !cevapGorunuyor || puanlananKartlar.contains(aktifKart)) {
            return;
        }
        puanlananKartlar.add(aktifKart);
        if (dogru) {
            dogruSayisi++;
        } else {
            yanlisSayisi++;
        }
        sayaclariYaz();
        butonlariGuncelle();

        // Tüm kartlar puanlandıysa çalışma kendiliğinden biter
        if (puanlananKartlar.size() == kartSayisi()) {
            oturumuBitir();
        }
    }

    private void oturumuBitir() {
        Ders ders = secilenDers();
        if (ders == null || ders.kartSayisi() == 0) {
            JOptionPane.showMessageDialog(anaPanel, "Bu derste çalışılacak kart yok.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int puanlanmayan = ders.kartSayisi() - dogruSayisi - yanlisSayisi;
        pencere.sonucGoster("Çalışma Sonucu", ders, false, dogruSayisi, yanlisSayisi, puanlanmayan);
    }

    private void zorluOyunuBaslat() {
        Ders ders = secilenDers();
        if (ders == null || ders.kartSayisi() == 0) {
            JOptionPane.showMessageDialog(anaPanel, "Oyun için bu derste en az bir kart olmalı.",
                    "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        pencere.oyunBaslat(ders);
    }

    private Ders secilenDers() {
        return (Ders) dersKutusu.getSelectedItem();
    }

    private ArrayList<CalismaKarti> kartlar() {
        return secilenDers().getKartlar();
    }

    private int kartSayisi() {
        Ders ders = secilenDers();
        return ders == null ? 0 : ders.kartSayisi();
    }

    private void sayaclariYaz() {
        dogruEtiketi.setText("Doğru: " + dogruSayisi);
        yanlisEtiketi.setText("Yanlış: " + yanlisSayisi);
    }

    // Düğmelerin açık/kapalı durumunu ve kart numarası etiketini günceller
    private void butonlariGuncelle() {
        int toplam = kartSayisi();
        boolean kartVar = aktifKart >= 0;
        boolean puanlandi = kartVar && puanlananKartlar.contains(aktifKart);

        oncekiButonu.setEnabled(kartVar && aktifKart > 0);
        sonrakiButonu.setEnabled(kartVar && aktifKart < toplam - 1);
        rastgeleButonu.setEnabled(toplam > 1);
        cevapGosterButonu.setEnabled(kartVar);
        dogruButonu.setEnabled(kartVar && cevapGorunuyor && !puanlandi);
        yanlisButonu.setEnabled(kartVar && cevapGorunuyor && !puanlandi);
        oturumuBitirButonu.setEnabled(kartVar);
        zorluOyunButonu.setEnabled(toplam > 0);

        if (kartVar) {
            String metin = "Kart " + (aktifKart + 1) + " / " + toplam;
            if (puanlandi) {
                metin += " (puanlandı)";
            }
            kartNoEtiketi.setText(metin);
        }
    }
}
