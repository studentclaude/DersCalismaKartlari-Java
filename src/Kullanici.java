// Uygulamaya giriş yapabilen bir hesap (eğitim amaçlı örnek hesaplar).
// Rol, giriş yapan kullanıcının hangi ekranı göreceğini belirler.
public class Kullanici {

    public static final String OGRETMEN = "OGRETMEN";
    public static final String OGRENCI = "OGRENCI";

    private final String kullaniciAdi;
    private final String sifre;
    private final String rol;

    public Kullanici(String kullaniciAdi, String sifre, String rol) {
        this.kullaniciAdi = kullaniciAdi;
        this.sifre = sifre;
        this.rol = rol;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getRol() {
        return rol;
    }

    public boolean ogretmenMi() {
        return OGRETMEN.equals(rol);
    }

    // Girilen kullanıcı adı ve şifre bu hesaba ait mi?
    public boolean bilgilerDogruMu(String girilenAd, String girilenSifre) {
        return kullaniciAdi.equals(girilenAd) && sifre.equals(girilenSifre);
    }
}
