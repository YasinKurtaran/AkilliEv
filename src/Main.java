/**
 * 5. Kişi Görevi (İskelet)
 * Akıllı Ev Sistemi uygulamasının giriş noktası (Main sınıfı).
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=== Akıllı Ev Sistemi Başlatılıyor ===");

        // Örnek kullanım iskeleti (Room.java ile entegrasyon testi)
        Room salon = new Room("Salon");
        SmartLight salonLambasi = new SmartLight("Salon Avize", 15.0);
        Thermostat salonTermostat = new Thermostat("Salon Termostat", 1200.0);

        salon.cihazEkle(salonLambasi);
        salon.cihazEkle(salonTermostat);

        // Sensör verisi okuma ve otomasyonu tetikleme
        salon.getSensor().veriOku();
        salon.getSensor().veriOku(17.5, true);

        // Oda raporu yazdırma
        salon.odaRaporu();

        System.out.println("Toplam Oluşturulan Oda Sayısı: " + Room.getToplamOdaSayisi());

        // TODO: 5. Kişi - Kullanıcı etkileşimli menü (Scanner), User yetki kontrolleri ve tüm senaryoları ekleyin.
    }
}
