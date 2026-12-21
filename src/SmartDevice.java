public abstract class SmartDevice {
    private String ad;
    private boolean durum;
    private double watt;

    public SmartDevice(String ad, double watt) {
        this(ad, false, watt);
    }

    public SmartDevice(String ad, boolean durum, double watt) {
        this.ad = (ad != null && !ad.isBlank()) ? ad.trim() : "Adsız Cihaz";
        this.durum = durum;
        this.watt = Math.max(0.0, watt);
    }

    public String cihazTuru() {
        return getClass().getSimpleName();
    }

    public void ac() {
        this.durum = true;
        System.out.println(ad + " açıldı.");
    }

    public void ac(int dk) {
        this.durum = true;
        System.out.println(ad + " " + dk + " dakika süreyle açıldı.");
    }

    public void kapat() {
        this.durum = false;
        System.out.println(ad + " kapatıldı.");
    }

    public double tuketimHesapla(int saat) {
        if (!durum || saat <= 0) {
            return 0.0;
        }
        return watt * saat;
    }

    public double anlikTuketimHesapla() {
        return tuketimHesapla(1);
    }

    public String getCihazAdi() {
        return ad;
    }

    public String getAd() {
        return ad;
    }

    public boolean isAcikMi() {
        return durum;
    }

    public boolean getDurum() {
        return durum;
    }

    public double getWatt() {
        return watt;
    }

    @Override
    public String toString() {
        return cihazTuru() + " | " + ad + " | " + (durum ? "Açık" : "Kapalı") + " | " + watt + " W";
    }
}
