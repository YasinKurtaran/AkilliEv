/**
 * 1. Kişi Görevi (İskelet)
 * Akıllı aydınlatma cihazını temsil eden sınıf.
 */
public class SmartLight extends SmartDevice {
    private int parlaklik; // 0 - 100 arası değer

    public SmartLight(String cihazAdi, double gucTuketimi) {
        super(cihazAdi, gucTuketimi);
        this.parlaklik = 100;
    }

    public int getParlaklik() {
        return parlaklik;
    }

    public void setParlaklik(int parlaklik) {
        // TODO: 1. Kişi - 0-100 aralığı dışında değer gelirse GecersizDegerException fırlatılacak şekilde güncelleyin.
        this.parlaklik = parlaklik;
    }

    @Override
    public double anlikTuketimHesapla() {
        // TODO: 1. Kişi - Parlaklık oranına göre dinamik güç tüketimi hesaplaması yapın.
        return acikMi ? gucTuketimi * (parlaklik / 100.0) : 0.0;
    }
}
