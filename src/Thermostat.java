// SmartDevice'tan türeyen termostat sınıfı.
public class Thermostat extends SmartDevice {

    private static final double MIN_SICAKLIK = 10.0;
    private static final double MAX_SICAKLIK = 35.0;

    private double sicaklik; // şu anki ayarlı sıcaklık

    public Thermostat(String ad, double watt, double sicaklik) throws GecersizDegerException {
        super(ad, false, watt);
        // Başlangıç değeri de sınırların içinde olmalı, yoksa nesne hiç oluşmasın.
        sicaklikDogrula(sicaklik);
        this.sicaklik = sicaklik;
    }

    // Cihaz türünü döndürür.
    @Override
    public String cihazTuru() {
        return "Thermostat";
    }

    // Geçerli sıcaklık aralığını (10-35 °C) kontrol eden yardımcı metot.
    private void sicaklikDogrula(double derece) throws GecersizDegerException {
        if (derece < MIN_SICAKLIK || derece > MAX_SICAKLIK) {
            throw new GecersizDegerException(
                    "Sıcaklık " + MIN_SICAKLIK + " ile " + MAX_SICAKLIK + " derece arasında olmalıdır."
            );
        }
    }

    // Sıcaklığı ayarlar. Geçerli aralık 10-35 derece.
    public void sicaklikAyarla(double derece) throws GecersizDegerException {
        sicaklikDogrula(derece);
        sicaklik = derece;
        System.out.println(getAd() + " sıcaklığı " + sicaklik + " °C olarak ayarlandı.");
    }

    // Aynı metodun mod seçebilen hali (overloading). Mod "eko" ise 2 derece düşük çalışır.
    public void sicaklikAyarla(double derece, String mod) throws GecersizDegerException {
        sicaklikDogrula(derece);
        String aktifMod = (mod == null || mod.isBlank()) ? "standart" : mod.trim();
        double hedef = derece;

        if ("eko".equalsIgnoreCase(aktifMod)) {
            hedef = derece - 2;
            // Eko modda da alt sınırın (10 °C) altına inmesin.
            if (hedef < MIN_SICAKLIK) {
                hedef = MIN_SICAKLIK;
            }
        }

        sicaklik = hedef;
        System.out.println(getAd() + " " + aktifMod + " modunda " + sicaklik + " °C'ye ayarlandı.");
    }

    // Cihaz kapalıysa veya süre geçersizse 0 döndürür; açıkken watt x saat hesaplar.
    @Override
    public double tuketimHesapla(int saat) {
        if (!getDurum() || saat <= 0) {
            return 0.0;
        }
        return getWatt() * saat;
    }

    public double getSicaklik() {
        return sicaklik;
    }

    @Override
    public String toString() {
        return super.toString() + " | Sıcaklık: " + sicaklik + " °C";
    }
}
