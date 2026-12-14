/**
 * 4. Kişi Görevi (İskelet)
 * Sisteme erişen kullanıcıları ve yetki kontrollerini temsil eden sınıf.
 */
public class User {
    private String kullaniciAdi;
    private String rol; // Örn: "ADMIN", "MISAFIR"

    public User(String kullaniciAdi, String rol) {
        this.kullaniciAdi = kullaniciAdi;
        this.rol = rol;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getRol() {
        return rol;
    }

    // TODO: 4. Kişi - Yetki kontrolü yapan ve gerekirse YetkisizIslemException fırlatan metotları yazın.
    public void yetkiKontrol(String islemAdi) throws YetkisizIslemException {
        // İskelet: İleride rol bazlı detaylı kontrol eklenecek.
        if (!"ADMIN".equalsIgnoreCase(this.rol)) {
            throw new YetkisizIslemException(kullaniciAdi + " kullanıcısının '" + islemAdi + "' işlemi için yetkisi yok!");
        }
    }
}
