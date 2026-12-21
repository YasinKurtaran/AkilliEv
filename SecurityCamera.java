// SmartDevice'tan türeyen güvenlik kamerası sınıfı.
public class SecurityCamera extends SmartDevice {

    private boolean kayitYapiliyorMu; // kayıt şu an açık mı

    public SecurityCamera(String ad, double watt) {
        super(ad, false, watt);
        kayitYapiliyorMu = false; // kamera kayıtsız başlar
    }

    // SmartDevice'ta abstract olduğu için burada yazmak zorundayız.
    @Override
    public String cihazTuru() {
        return "SecurityCamera";
    }

    // Kamera kapanınca kayıt da durmalı, o yüzden kapat()'ı biraz genişlettim.
    @Override
    public void kapat() {
        super.kapat();
        kayitYapiliyorMu = false;
    }

    // Kamera kapalıysa veya zaten kayıttaysa bir şey yapmaz.
    public void kayitBaslat() {
        if (!getDurum()) {
            System.out.println(getAd() + " kamerasi kapali, once acmalisin");
            return;
        }
        if (kayitYapiliyorMu) {
            System.out.println("Zaten kayit yapiliyor");
            return;
        }
        kayitYapiliyorMu = true;
        System.out.println(getAd() + " kamerasi kayda basladi");
    }

    public void kayitDurdur() {
        if (!kayitYapiliyorMu) {
            System.out.println("Zaten kayit yapilmiyor");
            return;
        }
        kayitYapiliyorMu = false;
        System.out.println(getAd() + " kamerasi kaydi durdurdu");
    }

    // Kayıt sırasında disk yazma işi olduğu için tüketimi iki katı aldım.
    @Override
    public double tuketimHesapla(int saat) {
        double tuketim = getWatt() * saat;
        if (kayitYapiliyorMu) {
            tuketim = tuketim * 2;
        }
        return tuketim;
    }

    public boolean isKayitYapiliyorMu() {
        return kayitYapiliyorMu;
    }

    @Override
    public String toString() {
        return super.toString() + " | Kayit: " + (kayitYapiliyorMu ? "Var" : "Yok");
    }
}
