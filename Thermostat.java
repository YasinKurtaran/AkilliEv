// SmartDevice'tan türeyen termostat sınıfı.
public class Thermostat extends SmartDevice {

    private double sicaklik; // şu anki ayarlı sıcaklık

    public Thermostat(String ad, double watt, double sicaklik) throws GecersizDegerException {
        super(ad, false, watt);
        // Başlangıç değeri de sınırların içinde olmalı, yoksa nesne hiç oluşmasın.
        if (sicaklik < 16 || sicaklik > 30) {
            throw new GecersizDegerException("Baslangic sicakligi 16 ile 30 arasinda olmali");
        }
        this.sicaklik = sicaklik;
    }

    // SmartDevice'ta abstract olduğu için burada yazmak zorundayız.
    @Override
    public String cihazTuru() {
        return "Thermostat";
    }

    // Sıcaklığı ayarlar. Geçerli aralık 16-30 derece.
    public void sicaklikAyarla(double derece) throws GecersizDegerException {
        if (derece < 16 || derece > 30) {
            throw new GecersizDegerException("Sicaklik 16 ile 30 arasinda olmali");
        }
        sicaklik = derece;
        System.out.println(getAd() + " sicakligi " + sicaklik + " olarak ayarlandi");
    }

    // Aynı metodun mod seçebilen hali (overloading). Mod "eko" ise 2 derece düşük çalışır.
    public void sicaklikAyarla(double derece, String mod) throws GecersizDegerException {
        if (derece < 16 || derece > 30) {
            throw new GecersizDegerException("Sicaklik 16 ile 30 arasinda olmali");
        }
        double hedef = derece;
        if (mod.equals("eko")) {
            hedef = derece - 2;
            // Eko modda da alt sınırın altına inmesin.
            if (hedef < 16) {
                hedef = 16;
            }
        }
        sicaklik = hedef;
        System.out.println(getAd() + " " + mod + " modunda " + sicaklik + " dereceye ayarlandi");
    }

    // Watt x saat. Diğer cihazlarla aynı birimde kalsın diye 1000'e bölmedim.
    @Override
    public double tuketimHesapla(int saat) {
        return getWatt() * saat;
    }

    public double getSicaklik() {
        return sicaklik;
    }

    @Override
    public String toString() {
        return super.toString() + " | Sicaklik: " + sicaklik;
    }
}
