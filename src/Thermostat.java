/**
 * 2. Kişi Görevi (İskelet)
 * Akıllı termostat cihazını temsil eden sınıf.
 */
public class Thermostat extends SmartDevice {
    private double hedefSicaklik;

    public Thermostat(String cihazAdi, double gucTuketimi) {
        super(cihazAdi, gucTuketimi);
        this.hedefSicaklik = 22.0; // Varsayılan konfor sıcaklığı
    }

    public double getHedefSicaklik() {
        return hedefSicaklik;
    }

    public void setHedefSicaklik(double hedefSicaklik) {
        // TODO: 2. Kişi - Geçerli sıcaklık aralığı (ör. 10-35°C) kontrolü ve GecersizDegerException ekleyin.
        this.hedefSicaklik = hedefSicaklik;
    }

    @Override
    public double anlikTuketimHesapla() {
        // TODO: 2. Kişi - Hedef sıcaklığa göre tüketim hesaplamasını detaylandırın.
        return acikMi ? gucTuketimi : 0.0;
    }
}
