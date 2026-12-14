/**
 * 2. Kişi Görevi (İskelet)
 * Akıllı güvenlik kamerası cihazını temsil eden sınıf.
 */
public class SecurityCamera extends SmartDevice {
    private boolean kayitAktifMi;

    public SecurityCamera(String cihazAdi, double gucTuketimi) {
        super(cihazAdi, gucTuketimi);
        this.kayitAktifMi = false;
    }

    public boolean isKayitAktifMi() {
        return kayitAktifMi;
    }

    public void kayitBaslat() {
        // TODO: 2. Kişi - Cihaz kapalıysa otomatik açma veya hata fırlatma mantığı ekleyin.
        this.kayitAktifMi = true;
    }

    public void kayitDurdur() {
        this.kayitAktifMi = false;
    }

    @Override
    public double anlikTuketimHesapla() {
        // TODO: 2. Kişi - Kayıt aktifken ek güç tüketimi hesabı ekleyin.
        return acikMi ? gucTuketimi : 0.0;
    }
}
