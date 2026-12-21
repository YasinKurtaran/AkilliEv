public class SmartLight extends SmartDevice {
    private int parlaklik; // 0 - 100 arası değer
    private String renk;

    public SmartLight(String ad, double watt) {
        super(ad, watt);
        this.parlaklik = 50;
        this.renk = "Beyaz";
    }

    public SmartLight(String ad, double watt, int parlaklik, String renk) throws GecersizDegerException {
        super(ad, watt);
        this.renk = (renk != null && !renk.isBlank()) ? renk.trim() : "Beyaz";
        parlaklikAyarla(parlaklik);
    }

    @Override
    public String cihazTuru() {
        return "SmartLight";
    }

    public void parlaklikAyarla(int seviye) throws GecersizDegerException {
        if (seviye < 0 || seviye > 100) {
            throw new GecersizDegerException("Parlaklık değeri 0 ile 100 arasında olmalıdır. Girilen değer: " + seviye);
        }
        this.parlaklik = seviye;
    }

    public void parlaklikAyarla(int seviye, String renk) throws GecersizDegerException {
        parlaklikAyarla(seviye);
        if (renk != null && !renk.isBlank()) {
            this.renk = renk.trim();
        }
    }

    @Override
    public double tuketimHesapla(int saat) {
        if (!isAcikMi() || saat <= 0) {
            return 0.0;
        }
        return getWatt() * saat * (this.parlaklik / 100.0);
    }

    @Override
    public double anlikTuketimHesapla() {
        return tuketimHesapla(1);
    }

    public int getParlaklik() {
        return parlaklik;
    }

    public String getRenk() {
        return renk;
    }

    @Override
    public String toString() {
        return super.toString() + " | Parlaklık: %" + parlaklik + " | Renk: " + renk;
    }
}
