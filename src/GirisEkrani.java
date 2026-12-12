import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Giriş ekranı: kullanıcı adı ve şifre kontrol edilir, rol hesaptan belirlenir.
public class GirisEkrani implements ActionListener {

    // Form bileşenleri (GirisEkrani.form)
    private JPanel anaPanel;
    private JTextField kullaniciAdiAlani;
    private JPasswordField sifreAlani;
    private JButton girisButonu;

    private final AnaPencere pencere;
    private final VeriDeposu veriDeposu;

    public GirisEkrani(AnaPencere pencere, VeriDeposu veriDeposu) {
        this.pencere = pencere;
        this.veriDeposu = veriDeposu;
        girisButonu.addActionListener(this);
        kullaniciAdiAlani.addActionListener(this); // Enter tuşu
        sifreAlani.addActionListener(this);        // Enter tuşu
    }

    public JPanel getAnaPanel() {
        return anaPanel;
    }

    // Çıkış yapılıp giriş ekranına dönülünce alanlar temizlenir
    public void ekranAcildi() {
        kullaniciAdiAlani.setText("");
        sifreAlani.setText("");
        kullaniciAdiAlani.requestFocusInWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        girisYap();
    }

    private void girisYap() {
        String kullaniciAdi = kullaniciAdiAlani.getText().trim();
        String sifre = new String(sifreAlani.getPassword());

        if (kullaniciAdi.isEmpty() || sifre.isEmpty()) {
            uyariGoster("Kullanıcı adı ve şifre boş bırakılamaz.");
            return;
        }

        Kullanici kullanici = veriDeposu.kullaniciBul(kullaniciAdi, sifre);
        if (kullanici == null) {
            uyariGoster("Kullanıcı adı veya şifre hatalı.");
            sifreAlani.setText("");
            sifreAlani.requestFocusInWindow();
            return;
        }
        pencere.girisYapildi(kullanici);
    }

    private void uyariGoster(String mesaj) {
        JOptionPane.showMessageDialog(anaPanel, mesaj, "Giriş", JOptionPane.WARNING_MESSAGE);
    }
}
