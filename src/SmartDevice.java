/**
 * 1. Kişi Görevi (İskelet)
 * Tüm akıllı ev cihazlarının türetileceği soyut (abstract) temel sınıf.
 */
public abstract class SmartDevice {
    protected String cihazAdi;
    protected boolean acikMi;
    protected double gucTuketimi; // Watt cinsinden

    public SmartDevice(String cihazAdi, double gucTuketimi) {
        this.cihazAdi = cihazAdi;
        this.gucTuketimi = gucTuketimi;
        this.acikMi = false; // Varsayılan olarak cihaz kapalı başlar
    }

    public void ac() {
        this.acikMi = true;
        System.out.println(cihazAdi + " açıldı.");
    }

    public void kapat() {
        this.acikMi = false;
        System.out.println(cihazAdi + " kapatıldı.");
    }

    public String getCihazAdi() {
        return cihazAdi;
    }

    public boolean isAcikMi() {
        return acikMi;
    }

    public double getGucTuketimi() {
        return gucTuketimi;
    }

    // TODO: 1. Kişi - Alt sınıfların kendine özgü güç tüketimi hesaplaması için bu metodu genişletebilirsiniz.
    public abstract double anlikTuketimHesapla();

    // TODO: 1. Kişi - Cihaz bilgilerini biçimlendiren toString() veya durumRaporu() metotlarını detaylandırın.
    @Override
    public String toString() {
        return cihazAdi + " [Durum: " + (acikMi ? "Açık" : "Kapalı") + ", Anlık Tüketim: " + anlikTuketimHesapla() + " W]";
    }
}
