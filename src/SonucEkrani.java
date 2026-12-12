import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.text.SimpleDateFormat;
import java.util.Date;

// Hem normal çalışma oturumunun hem de zorlu oyunun sonucunu gösterir.
// Sonuç, JFileChooser ile seçilen bir TXT dosyasına kaydedilebilir.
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
    private JButton txtKaydetButonu;
    private JButton ogrenciEkraninaDonButonu;

    private final AnaPencere pencere;
    private final VeriDeposu veriDeposu;

    // Gösterilen son sonucun bilgileri (TXT raporu için saklanır)
    private Ders ders;
    private boolean oyunMu;
    private int dogru;
    private int yanlis;
    private int bos;
    private int basariYuzdesi;
    private Date tarih;

    public SonucEkrani(AnaPencere pencere, VeriDeposu veriDeposu) {
        this.pencere = pencere;
        this.veriDeposu = veriDeposu;
        tekrarButonu.addActionListener(this);
        txtKaydetButonu.addActionListener(this);
        ogrenciEkraninaDonButonu.addActionListener(this);
    }

    public JPanel getAnaPanel() {
        return anaPanel;
    }

    // bos: normal modda puanlanmayan kart sayısı (oyunda 0)
    public void sonucuGoster(String baslik, Ders ders, boolean oyunMu, int dogru, int yanlis, int bos) {
        this.ders = ders;
        this.oyunMu = oyunMu;
        this.dogru = dogru;
        this.yanlis = yanlis;
        this.bos = bos;
        this.tarih = new Date();

        int toplam = dogru + yanlis + bos;
        basariYuzdesi = 0;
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
        } else if (kaynak == txtKaydetButonu) {
            txtOlarakKaydet();
        } else if (kaynak == ogrenciEkraninaDonButonu) {
            pencere.ogrenciEkraniniAc();
        }
    }

    // ---- TXT dışa aktarma ----

    // Kullanıcıya kayıt yeri sordurur ve sonucu oraya yazar
    private void txtOlarakKaydet() {
        JFileChooser dosyaSecici = new JFileChooser();
        dosyaSecici.setDialogTitle("Sonucu TXT Olarak Kaydet");
        dosyaSecici.setFileFilter(new FileNameExtensionFilter("Metin dosyası (*.txt)", "txt"));
        dosyaSecici.setSelectedFile(new File(varsayilanDosyaAdi()));

        if (dosyaSecici.showSaveDialog(anaPanel) != JFileChooser.APPROVE_OPTION) {
            return; // İptal'e basıldı
        }

        File dosya = dosyaSecici.getSelectedFile();
        if (!dosya.getName().toLowerCase().endsWith(".txt")) {
            dosya = new File(dosya.getParentFile(), dosya.getName() + ".txt");
        }
        if (dosya.exists()) {
            int cevap = JOptionPane.showConfirmDialog(anaPanel,
                    dosya.getName() + " zaten var. Üzerine yazılsın mı?",
                    "Dosya Var", JOptionPane.YES_NO_OPTION);
            if (cevap != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dosyayaKaydet(dosya);
    }

    // Raporu dosyaya yazar; hata türüne göre anlaşılır mesaj gösterir
    private void dosyayaKaydet(File dosya) {
        try {
            veriDeposu.metinDosyasinaYaz(dosya.toPath(), raporMetniOlustur());
            JOptionPane.showMessageDialog(anaPanel, "Sonuç kaydedildi:\n" + dosya.getAbsolutePath(),
                    "Kaydedildi", JOptionPane.INFORMATION_MESSAGE);
        } catch (AccessDeniedException ex) {
            hataGoster("Bu konuma yazma izniniz yok. Lütfen başka bir klasör seçiniz.");
        } catch (NoSuchFileException ex) {
            hataGoster("Seçilen klasör bulunamadı. Lütfen başka bir klasör seçiniz.");
        } catch (IOException ex) {
            hataGoster("Dosya kaydedilemedi:\n" + ex.getMessage());
        }
    }

    // TXT dosyasına yazılacak sonuç metni
    private String raporMetniOlustur() {
        String tarihMetni = new SimpleDateFormat("dd.MM.yyyy HH:mm").format(tarih);
        Kullanici kullanici = pencere.getAktifKullanici();
        String kullaniciAdi = kullanici == null ? "-" : kullanici.getKullaniciAdi();

        StringBuilder metin = new StringBuilder();
        metin.append("DERS ÇALIŞMA KARTLARI - SONUÇ RAPORU\n");
        metin.append("====================================\n");
        metin.append("Tarih          : ").append(tarihMetni).append('\n');
        metin.append("Kullanıcı      : ").append(kullaniciAdi).append('\n');
        metin.append("Çalışma türü   : ").append(oyunMu ? "Zorlu Oyun" : "Normal Çalışma").append('\n');
        metin.append("Ders           : ").append(ders.getAd()).append('\n');
        metin.append("Toplam         : ").append(dogru + yanlis + bos).append('\n');
        metin.append("Doğru          : ").append(dogru).append('\n');
        metin.append("Yanlış         : ").append(yanlis).append('\n');
        if (!oyunMu) {
            metin.append("Puanlanmayan   : ").append(bos).append('\n');
        }
        metin.append("Başarı oranı   : %").append(basariYuzdesi).append('\n');
        return metin.toString();
    }

    // Örnek: sonuc_Matematik_2026-12-12_14-30.txt
    private String varsayilanDosyaAdi() {
        String dersAdi = ders.getAd().replaceAll("[^\\p{L}\\p{N}]+", "_");
        String zaman = new SimpleDateFormat("yyyy-MM-dd_HH-mm").format(tarih);
        return "sonuc_" + dersAdi + "_" + zaman + ".txt";
    }

    private void hataGoster(String mesaj) {
        JOptionPane.showMessageDialog(anaPanel, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }
}
