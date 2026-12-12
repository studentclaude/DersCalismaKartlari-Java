import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Hem normal çalışma oturumunun hem de zorlu oyunun sonucunu gösterir.
public class SonucEkrani implements ActionListener {

    // Form bileşenleri (SonucEkrani.form)
    private JPanel anaPanel;
    private JLabel baslikEtiketi;
    private JLabel dersEtiketi;
    private JLabel toplamEtiketi;
    private JLabel dogruEtiketi;
    private JLabel yanlisEtiketi;
    private JLabel bosEtiketi;
    private JLabel basariEtiketi;
    private JButton tekrarButonu;
    private JButton ogrenciEkraninaDonButonu;

    private final AnaPencere pencere;
    private Ders ders;
    private boolean oyunMu;

    public SonucEkrani(AnaPencere pencere) {
        this.pencere = pencere;
        tekrarButonu.addActionListener(this);
        ogrenciEkraninaDonButonu.addActionListener(this);
    }

    public JPanel getAnaPanel() {
        return anaPanel;
    }

    // bos: normal modda puanlanmayan kart sayısı (oyunda 0)
    public void sonucuGoster(String baslik, Ders ders, boolean oyunMu, int dogru, int yanlis, int bos) {
        this.ders = ders;
        this.oyunMu = oyunMu;

        int toplam = dogru + yanlis + bos;
        int basariYuzdesi = 0;
        if (toplam > 0) {
            basariYuzdesi = (int) Math.round(100.0 * dogru / toplam);
        }

        baslikEtiketi.setText(baslik);
        dersEtiketi.setText("Ders: " + ders.getAd());
        toplamEtiketi.setText((oyunMu ? "Toplam soru: " : "Toplam kart: ") + toplam);
        dogruEtiketi.setText("Doğru: " + dogru);
        yanlisEtiketi.setText("Yanlış: " + yanlis);
        bosEtiketi.setText(oyunMu ? "" : "Puanlanmayan kart: " + bos);
        basariEtiketi.setText("Başarı oranı: %" + basariYuzdesi);


        tekrarButonu.setText(oyunMu ? "Tekrar Oyna" : "Yeni Çalışma Oturumu");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object kaynak = e.getSource();
        if (kaynak == tekrarButonu) {
            if (oyunMu) {
                pencere.oyunBaslat(ders);
            } else {
                pencere.ogrenciEkraniniAc();
            }
        } else if (kaynak == ogrenciEkraninaDonButonu) {
            pencere.ogrenciEkraniniAc();
        }
    }
}
