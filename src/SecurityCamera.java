// SmartDevice'tan türeyen güvenlik kamerası sınıfı.
public class SecurityCamera extends SmartDevice {

    private boolean kayitYapiliyorMu; // kayıt şu an açık mı

    public SecurityCamera(String ad, double watt) {
        super(ad, false, watt);
        kayitYapiliyorMu = false; // kamera kayıtsız başlar
    }

    // Cihaz türünü döndürür.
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

    // Overloading: Yetki kontrollü kapatma (Misafir kamerayı kapatmak isterse YetkisizIslemException fırlatır).
    public void kapat(User user) throws YetkisizIslemException {
        if (user == null) {
            throw new YetkisizIslemException("Geçersiz kullanıcı! Güvenlik kamerası kapatılamaz.");
        }
        user.yetkiKontrolEt("Güvenlik kamerasını kapatma");
        this.kapat();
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
        if (!getDurum() || saat <= 0) {
            return 0.0;
        }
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
