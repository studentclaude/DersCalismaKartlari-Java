import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;

// Zorlu oyun modu: sorular rastgele sırayla gelir, her soru yalnızca bir kez sorulur.
// Öğrenci cevabı yazar, her soru için 30 saniyesi vardır (javax.swing.Timer ile sayılır).
public class OyunEkrani implements ActionListener {

    // Form bileşenleri (OyunEkrani.form)
    private JPanel anaPanel;
    private JLabel ilerlemeEtiketi;
    private JLabel sureEtiketi;
    private JTextArea soruAlani;
    private JTextField cevapGirisAlani;
    private JTextArea geriBildirimAlani;
    private JLabel dogruEtiketi;
    private JLabel yanlisEtiketi;
    private JButton gonderButonu;
    private JButton oyundanCikButonu;

    private static final int SURE_SANIYE = 30;

    private final AnaPencere pencere;
    private final Timer zamanlayici; // her 1 saniyede bir çalışır

    private Ders ders;
    private ArrayList<CalismaKarti> sorular;
    private int siradakiSoru;
    private int kalanSure;
    private int dogruSayisi;
    private int yanlisSayisi;
    private boolean cevapBekleniyor; // true: soru cevap bekliyor, false: geri bildirim gösteriliyor

    public OyunEkrani(AnaPencere pencere) {
        this.pencere = pencere;
        zamanlayici = new Timer(1000, this);

        gonderButonu.addActionListener(this);
        cevapGirisAlani.addActionListener(this); // Enter tuşu
        oyundanCikButonu.addActionListener(this);
    }

    public JPanel getAnaPanel() {
        return anaPanel;
    }

    // Seçilen dersin kartlarını karıştırarak yeni bir oyun başlatır
    public void oyunuBaslat(Ders ders) {
        this.ders = ders;
        sorular = new ArrayList<>(ders.getKartlar());
        Collections.shuffle(sorular); // rastgele sıra; her kart listede bir kez olduğu için tekrar etmez
        siradakiSoru = 0;
        dogruSayisi = 0;
        yanlisSayisi = 0;
        sayaclariYaz();
        soruyuSor();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object kaynak = e.getSource();
        if (kaynak == zamanlayici) {
            sureyiAzalt();
        } else if (kaynak == gonderButonu || kaynak == cevapGirisAlani) {
            if (cevapBekleniyor) {
                cevabiDegerlendir();
            } else {
                sonrakiAdim();
            }
        } else if (kaynak == oyundanCikButonu) {
            zamanlayici.stop();
            pencere.ogrenciEkraniniAc();
        }
    }

    private void soruyuSor() {
        CalismaKarti kart = sorular.get(siradakiSoru);
        soruAlani.setText(kart.getSoru());
        ilerlemeEtiketi.setText("Soru " + (siradakiSoru + 1) + " / " + sorular.size());
        geriBildirimAlani.setText("");

        cevapGirisAlani.setText("");
        cevapGirisAlani.setEditable(true);
        cevapGirisAlani.requestFocusInWindow();
        gonderButonu.setText("Cevabı Gönder");

        cevapBekleniyor = true;
        kalanSure = SURE_SANIYE;
        sureyiYaz();
        zamanlayici.restart();
    }

    private void sureyiAzalt() {
        if (!cevapBekleniyor) {
            return;
        }
        kalanSure--;
        sureyiYaz();
        if (kalanSure <= 0) {
            zamanlayici.stop();
            yanlisSayisi++;
            turuBitir("Süre doldu! Doğru cevap: " + sorular.get(siradakiSoru).getCevap());
        }
    }

    private void cevabiDegerlendir() {
        String yazilan = cevapGirisAlani.getText();
        if (yazilan.trim().isEmpty()) {
            geriBildirimAlani.setText("Lütfen önce cevabınızı yazınız.");
            return;
        }

        zamanlayici.stop();
        CalismaKarti kart = sorular.get(siradakiSoru);
        if (kart.cevapDogruMu(yazilan)) {
            dogruSayisi++;
            turuBitir("Doğru! Tebrikler.");
        } else {
            yanlisSayisi++;
            turuBitir("Yanlış. Doğru cevap: " + kart.getCevap());
        }
    }

    // Cevap verildi ya da süre doldu: geri bildirimi göster, sonraki adıma geçmeyi bekle
    private void turuBitir(String geriBildirim) {
        cevapBekleniyor = false;
        geriBildirimAlani.setText(geriBildirim);
        cevapGirisAlani.setEditable(false);
        sayaclariYaz();

        boolean sonSoru = siradakiSoru == sorular.size() - 1;
        gonderButonu.setText(sonSoru ? "Sonucu Gör" : "Sonraki Soru");
        gonderButonu.requestFocusInWindow();
    }

    private void sonrakiAdim() {
        siradakiSoru++;
        if (siradakiSoru >= sorular.size()) {
            pencere.sonucGoster("Oyun Sonucu", ders, true, dogruSayisi, yanlisSayisi, 0);
        } else {
            soruyuSor();
        }
    }

    private void sureyiYaz() {
        sureEtiketi.setText("Kalan süre: " + kalanSure);
    }

    private void sayaclariYaz() {
        dogruEtiketi.setText("Doğru: " + dogruSayisi);
        yanlisEtiketi.setText("Yanlış: " + yanlisSayisi);
    }
}
