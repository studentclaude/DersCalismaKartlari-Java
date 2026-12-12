import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.nio.file.AccessDeniedException;

// Öğretmen ekranı: ders seçme, yeni ders ekleme, kart ekleme / düzenleme / silme.
// Her değişiklikten sonra veriler otomatik olarak dosyaya kaydedilir.
public class OgretmenEkrani implements ActionListener, ListSelectionListener {

    // Form bileşenleri (OgretmenEkrani.form)
    private JPanel anaPanel;
    private JComboBox<Ders> dersKutusu;
    private JButton yeniDersButonu;
    private JLabel kartSayisiEtiketi;
    private JTable kartTablosu;
    private JTextField soruGirisAlani;
    private JTextField cevapGirisAlani;
    private JButton kartEkleButonu;
    private JButton kartGuncelleButonu;
    private JButton kartSilButonu;
    private JButton formuTemizleButonu;
    private JButton cikisButonu;
    private JLabel durumEtiketi;

    private final AnaPencere pencere;
    private final VeriDeposu veriDeposu;
    private final DefaultTableModel tabloModeli;

    // Liste/tablo program tarafından doldurulurken olayların çalışmaması için
    private boolean listeYukleniyor = false;

    public OgretmenEkrani(AnaPencere pencere, VeriDeposu veriDeposu) {
        this.pencere = pencere;
        this.veriDeposu = veriDeposu;

        // Tablo yalnızca gösterim içindir; hücreler doğrudan düzenlenemez
        tabloModeli = new DefaultTableModel(new String[]{"No", "Soru", "Cevap"}, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        kartTablosu.setModel(tabloModeli);
        kartTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        kartTablosu.getColumnModel().getColumn(0).setMaxWidth(50);

        kartTablosu.getSelectionModel().addListSelectionListener(this);
        dersKutusu.addActionListener(this);
        yeniDersButonu.addActionListener(this);
        kartEkleButonu.addActionListener(this);
        kartGuncelleButonu.addActionListener(this);
        kartSilButonu.addActionListener(this);
        formuTemizleButonu.addActionListener(this);
        cikisButonu.addActionListener(this);
    }

    public JPanel getAnaPanel() {
        return anaPanel;
    }

    // Ekran her açıldığında ders listesi ve kart tablosu yenilenir
    public void ekranAcildi() {
        dersListesiniYenile((Ders) dersKutusu.getSelectedItem());
        tabloyuYenile();
        formuTemizle();
        durumEtiketi.setText(" ");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (listeYukleniyor) {
            return;
        }
        Object kaynak = e.getSource();
        if (kaynak == dersKutusu) {
            tabloyuYenile();
            formuTemizle();
        } else if (kaynak == yeniDersButonu) {
            yeniDersEkle();
        } else if (kaynak == kartEkleButonu) {
            kartEkle();
        } else if (kaynak == kartGuncelleButonu) {
            kartGuncelle();
        } else if (kaynak == kartSilButonu) {
            kartSil();
        } else if (kaynak == formuTemizleButonu) {
            formuTemizle();
        } else if (kaynak == cikisButonu) {
            pencere.cikisYap();
        }
    }

    // Tablodan bir kart seçilince soru ve cevap kutuları dolar
    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting() || listeYukleniyor) {
            return;
        }
        Ders ders = secilenDers();
        int satir = kartTablosu.getSelectedRow();
        if (ders != null && satir >= 0 && satir < ders.kartSayisi()) {
            CalismaKarti kart = ders.getKartlar().get(satir);
            soruGirisAlani.setText(kart.getSoru());
            cevapGirisAlani.setText(kart.getCevap());
        }
    }

    private void yeniDersEkle() {
        String ad = JOptionPane.showInputDialog(anaPanel, "Yeni dersin adını giriniz:",
                "Yeni Ders", JOptionPane.PLAIN_MESSAGE);
        if (ad == null) {
            return; // İptal'e basıldı
        }
        ad = ad.trim();
        if (ad.isEmpty()) {
            uyariGoster("Ders adı boş bırakılamaz!");
            return;
        }
        if (veriDeposu.dersBul(ad) != null) {
            uyariGoster("Bu isimde bir ders zaten var.");
            return;
        }

        Ders yeniDers = veriDeposu.dersEkle(ad);
        dersListesiniYenile(yeniDers);
        tabloyuYenile();
        formuTemizle();
        dosyayaKaydet("\"" + ad + "\" dersi eklendi.");
    }

    private void kartEkle() {
        Ders ders = secilenDers();
        if (ders == null) {
            uyariGoster("Önce bir ders seçiniz.");
            return;
        }
        String soru = soruGirisAlani.getText().trim();
        String cevap = cevapGirisAlani.getText().trim();
        if (soru.isEmpty() || cevap.isEmpty()) {
            uyariGoster("Soru ve cevap alanları boş bırakılamaz!");
            return;
        }

        ders.kartEkle(new CalismaKarti(soru, cevap));
        tabloyuYenile();
        formuTemizle();
        dosyayaKaydet("Kart eklendi.");
    }

    private void kartGuncelle() {
        Ders ders = secilenDers();
        int satir = kartTablosu.getSelectedRow();
        if (ders == null || satir < 0) {
            uyariGoster("Güncellemek için tablodan bir kart seçiniz.");
            return;
        }
        String soru = soruGirisAlani.getText().trim();
        String cevap = cevapGirisAlani.getText().trim();
        if (soru.isEmpty() || cevap.isEmpty()) {
            uyariGoster("Soru ve cevap alanları boş bırakılamaz!");
            return;
        }

        ders.kartDegistir(satir, new CalismaKarti(soru, cevap));
        tabloyuYenile();
        formuTemizle();
        dosyayaKaydet("Kart güncellendi.");
    }

    private void kartSil() {
        Ders ders = secilenDers();
        int satir = kartTablosu.getSelectedRow();
        if (ders == null || satir < 0) {
            uyariGoster("Silmek için tablodan bir kart seçiniz.");
            return;
        }
        int cevap = JOptionPane.showConfirmDialog(anaPanel, "Seçili kart silinsin mi?",
                "Silme Onayı", JOptionPane.YES_NO_OPTION);
        if (cevap != JOptionPane.YES_OPTION) {
            return;
        }

        ders.kartSil(satir);
        tabloyuYenile();
        formuTemizle();
        dosyayaKaydet("Kart silindi.");
    }

    private void dosyayaKaydet(String mesaj) {
        try {
            veriDeposu.kaydet();
            durumEtiketi.setText(mesaj + " (Dosyaya kaydedildi)");
        } catch (AccessDeniedException ex) {
            durumEtiketi.setText("Dosyaya kaydedilemedi!");
            JOptionPane.showMessageDialog(anaPanel,
                    "kartlar.txt dosyasına yazma izni yok.\nDeğişiklikler yalnızca uygulama açıkken geçerli olacak.",
                    "Hata", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            durumEtiketi.setText("Dosyaya kaydedilemedi!");
            JOptionPane.showMessageDialog(anaPanel,
                    "Veriler dosyaya yazılamadı:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Ders secilenDers() {
        return (Ders) dersKutusu.getSelectedItem();
    }

    // Combo listesini yeniden doldurur; secilecek ders listede varsa onu seçili yapar
    private void dersListesiniYenile(Ders secilecek) {
        listeYukleniyor = true;
        dersKutusu.removeAllItems();
        for (Ders ders : veriDeposu.getDersler()) {
            dersKutusu.addItem(ders);
        }
        if (secilecek != null && veriDeposu.getDersler().contains(secilecek)) {
            dersKutusu.setSelectedItem(secilecek);
        }
        listeYukleniyor = false;
    }

    // Seçili dersin kartlarını tabloya yazar
    private void tabloyuYenile() {
        listeYukleniyor = true;
        tabloModeli.setRowCount(0);
        Ders ders = secilenDers();
        if (ders != null) {
            int no = 1;
            for (CalismaKarti kart : ders.getKartlar()) {
                tabloModeli.addRow(new Object[]{no, kart.getSoru(), kart.getCevap()});
                no++;
            }
            kartSayisiEtiketi.setText("Kart sayısı: " + ders.kartSayisi());
        } else {
            kartSayisiEtiketi.setText("");
        }
        listeYukleniyor = false;
    }

    private void formuTemizle() {
        soruGirisAlani.setText("");
        cevapGirisAlani.setText("");
        kartTablosu.clearSelection();
    }

    private void uyariGoster(String mesaj) {
        JOptionPane.showMessageDialog(anaPanel, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }
}
