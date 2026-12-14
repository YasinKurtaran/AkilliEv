import java.util.ArrayList;

/**
 * 3. Kişi Görevi (TAM KOD)
 * Akıllı evdeki bir odayı, odadaki akıllı cihazları ve odaya ait sensörü yöneten sınıf.
 * İçerisinde odaya sıkı sıkıya bağlı olan non-static {@link RoomSensor} iç sınıfını barındırır.
 */
public class Room {

    // =========================================================================
    // ALANLAR (Fields) - Kapsülleme (Encapsulation) için tümü private tanımlıdır
    // =========================================================================

    /** Odanın adı (Örn: "Salon", "Mutfak") */
    private String odaAdi;

    /** Odada bulunan akıllı cihazların tutulduğu dinamik liste (Polimorfizm: SmartDevice) */
    private ArrayList<SmartDevice> cihazlar;

    /** Bu odaya ait dahili sensör nesnesi */
    private RoomSensor sensor;

    /** Sistemde oluşturulan toplam oda sayısını takip eden sınıf düzeyi (static) sayaç */
    private static int toplamOdaSayisi = 0;

    // =========================================================================
    // KURUCU METOT (Constructor)
    // =========================================================================

    /**
     * Yeni bir oda oluşturur, cihaz listesini ve oda sensörünü başlatır,
     * ayrıca toplam oda sayacını bir artırır.
     *
     * @param odaAdi Oluşturulacak odanın adı
     */
    public Room(String odaAdi) {
        // Oda adı boş veya null gelirse varsayılan bir isim atanır
        if (odaAdi == null || odaAdi.trim().isEmpty()) {
            this.odaAdi = "Adsız Oda " + (toplamOdaSayisi + 1);
        } else {
            this.odaAdi = odaAdi.trim();
        }

        // Odaya ait cihaz listesi boş olarak başlatılır
        this.cihazlar = new ArrayList<>();

        // Non-static inner class olan RoomSensor örneği bu Room nesnesine bağlı olarak oluşturulur
        this.sensor = new RoomSensor();

        // Her yeni Room nesnesi üretildiğinde static sayaç 1 artırılır
        toplamOdaSayisi++;
    }

    // =========================================================================
    // ODA YÖNETİM METOTLARI
    // =========================================================================

    /**
     * Odaya yeni bir akıllı cihaz ekler.
     * Null kontrolü ve aynı isimde cihaz olup olmadığı kontrolü yapılır.
     *
     * @param cihaz Odaya eklenecek SmartDevice nesnesi
     */
    public void cihazEkle(SmartDevice cihaz) {
        // Geçersiz (null) cihaz eklenmesini engelle
        if (cihaz == null) {
            System.out.println("[" + odaAdi + "] Hata: Null cihaz odaya eklenemez.");
            return;
        }

        // Aynı isimde bir cihaz zaten odada varsa tekrar ekleme
        if (cihazBul(cihaz.getCihazAdi()) != null) {
            System.out.println("[" + odaAdi + "] Uyarı: '" + cihaz.getCihazAdi() + "' isimli cihaz zaten bu odada mevcut.");
            return;
        }

        cihazlar.add(cihaz);
        System.out.println("[" + odaAdi + "] '" + cihaz.getCihazAdi() + "' odaya başarıyla eklendi.");
    }

    /**
     * Verilen cihaz adına göre odadaki cihazlar arasında büyük/küçük harf duyarsız arama yapar.
     *
     * @param cihazAdi Aranacak cihazın adı
     * @return Bulunan SmartDevice nesnesi; bulunamazsa null
     */
    public SmartDevice cihazBul(String cihazAdi) {
        if (cihazAdi == null || cihazAdi.trim().isEmpty()) {
            return null;
        }

        String arananAd = cihazAdi.trim();
        for (SmartDevice cihaz : cihazlar) {
            // Büyük/küçük harf farkını göz ardı ederek karşılaştır
            if (cihaz.getCihazAdi().equalsIgnoreCase(arananAd)) {
                return cihaz;
            }
        }
        return null;
    }

    /**
     * Verilen isimdeki cihazı odadan kaldırır.
     *
     * @param cihazAdi Silinecek cihazın adı
     * @return Cihaz bulunup silindiyse true, bulunamadıysa false
     */
    public boolean cihazSil(String cihazAdi) {
        SmartDevice silinecekCihaz = cihazBul(cihazAdi);
        if (silinecekCihaz == null) {
            System.out.println("[" + odaAdi + "] '" + cihazAdi + "' isimli cihaz odada bulunamadı.");
            return false;
        }

        cihazlar.remove(silinecekCihaz);
        System.out.println("[" + odaAdi + "] '" + silinecekCihaz.getCihazAdi() + "' odadan kaldırıldı.");
        return true;
    }

    /**
     * Odadaki tüm cihazların anlık güç tüketimlerini (Watt) toplar.
     * Polimorfizm sayesinde her cihaz kendi anlikTuketimHesapla() metodunu çalıştırır.
     *
     * @return Odadaki toplam anlık güç tüketimi (Watt)
     */
    public double toplamTuketimHesapla() {
        double toplamTuketim = 0.0;
        for (SmartDevice cihaz : cihazlar) {
            toplamTuketim += cihaz.anlikTuketimHesapla();
        }
        return toplamTuketim;
    }

    /**
     * Odadaki açık olan tüm cihazları tek seferde kapatır.
     */
    public void tumCihazlariKapat() {
        System.out.println("[" + odaAdi + "] Odadaki tüm cihazlar kapatılıyor...");
        if (cihazlar.isEmpty()) {
            System.out.println("[" + odaAdi + "] Odada kapatılacak cihaz bulunmuyor.");
            return;
        }

        for (SmartDevice cihaz : cihazlar) {
            // Yalnızca açık durumdaki cihazları kapatarak gereksiz çıktıyı önle
            if (cihaz.isAcikMi()) {
                cihaz.kapat();
            }
        }
    }

    /**
     * Odanın mevcut sensör verilerini, kayıtlı cihazların durumlarını ve
     * toplam enerji tüketimini düzenli bir rapor halinde ekrana yazdırır.
     */
    public void odaRaporu() {
        System.out.println("==================================================");
        System.out.println("ODA RAPORU: " + odaAdi);
        System.out.println("--------------------------------------------------");
        System.out.println("Sensör Durumu -> Sıcaklık: " + sensor.getAnlikSicaklik() + " °C | Hareket: "
                + (sensor.isHareketVarMi() ? "Var" : "Yok"));
        System.out.println("Cihaz Sayısı  -> " + cihazlar.size());
        System.out.println("Cihaz Listesi :");

        if (cihazlar.isEmpty()) {
            System.out.println("  (Bu odada henüz cihaz bulunmuyor.)");
        } else {
            for (int i = 0; i < cihazlar.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + cihazlar.get(i).toString());
            }
        }

        System.out.printf("Toplam Anlık Güç Tüketimi: %.2f W%n", toplamTuketimHesapla());
        System.out.println("==================================================");
    }

    // =========================================================================
    // GETTER METOTLARI
    // =========================================================================

    /**
     * @return Odanın adını döndürür
     */
    public String getOdaAdi() {
        return odaAdi;
    }

    /**
     * @return Odadaki cihazların listesini döndürür
     */
    public ArrayList<SmartDevice> getCihazlar() {
        return cihazlar;
    }

    /**
     * @return Odaya ait RoomSensor nesnesini döndürür
     */
    public RoomSensor getSensor() {
        return sensor;
    }

    /**
     * @return Şimdiye kadar oluşturulan toplam oda sayısını döndürür
     */
    public static int getToplamOdaSayisi() {
        return toplamOdaSayisi;
    }

    // =========================================================================
    // İÇ SINIF (Non-Static Inner Class): RoomSensor
    // =========================================================================

    /**
     * Bir odaya ait sıcaklık ve hareket sensörünü temsil eden non-static iç sınıf.
     * Non-static olduğu için dış sınıf olan {@link Room} içindeki {@code cihazlar}
     * listesine ve {@code odaAdi} alanına doğrudan erişebilir.
     */
    public class RoomSensor {

        /** Sensörün ölçtüğü anlık sıcaklık değeri (varsayılan: 22.0 °C) */
        private double anlikSicaklik = 22.0;

        /** Odada hareket algılanıp algılanmadığı bilgisi (varsayılan: false) */
        private boolean hareketVarMi = false;

        /**
         * Overloading (1): Parametresiz veriOku() metodu.
         * Sensörün o anki sıcaklık ve hareket durumunu ekrana yazdırır.
         */
        public void veriOku() {
            System.out.println("[" + odaAdi + " - Sensör] Mevcut Sıcaklık: " + anlikSicaklik
                    + " °C | Hareket Algılandı mı?: " + (hareketVarMi ? "Evet" : "Hayır"));
        }

        /**
         * Overloading (2): Parametreli veriOku(double, boolean) metodu.
         * Sensör değerlerini günceller, yeni durumu ekrana yazdırır ve
         * ilgili oda otomasyonlarını otomatik olarak tetikler.
         *
         * @param yeniSicaklik Sensörden gelen yeni sıcaklık değeri (°C)
         * @param hareket      Odada hareket olup olmadığı
         */
        public void veriOku(double yeniSicaklik, boolean hareket) {
            this.anlikSicaklik = yeniSicaklik;
            this.hareketVarMi = hareket;

            System.out.println("[" + odaAdi + " - Sensör] Veriler güncellendi.");
            // Güncellenen değerleri yazdırmak için parametresiz overloaded metot çağrılır
            veriOku();

            // Sensör verisi değiştikten sonra otomasyon kuralları çalıştırılır
            hareketOtomasyonuCalistir();
            sicaklikOtomasyonuCalistir();
        }

        /**
         * Hareket sensörü verisine göre odadaki akıllı aydınlatmaları yönetir.
         * Dış sınıfın {@code cihazlar} listesindeki nesneleri {@code instanceof} ile
         * kontrol ederek yalnızca {@link SmartLight} türündeki cihazlara müdahale eder.
         * Hareket varsa kapalı ışıkları açar; hareket yoksa açık ışıkları kapatır.
         */
        public void hareketOtomasyonuCalistir() {
            System.out.println("[" + odaAdi + " - Otomasyon] Hareket otomasyonu kontrol ediliyor...");
            boolean isikBulundu = false;

            // Non-static inner class olduğumuz için dış sınıfın 'cihazlar' listesine doğrudan erişiyoruz
            for (SmartDevice cihaz : cihazlar) {
                if (cihaz instanceof SmartLight) {
                    isikBulundu = true;
                    SmartLight lamba = (SmartLight) cihaz;

                    if (hareketVarMi) {
                        // Hareket algılandıysa ve lamba kapalıysa aç
                        if (!lamba.isAcikMi()) {
                            System.out.println("[" + odaAdi + " - Otomasyon] Hareket algılandı -> "
                                    + lamba.getCihazAdi() + " açılıyor.");
                            lamba.ac();
                        }
                    } else {
                        // Hareket yoksa ve lamba açıksa enerji tasarrufu için kapat
                        if (lamba.isAcikMi()) {
                            System.out.println("[" + odaAdi + " - Otomasyon] Hareket yok -> "
                                    + lamba.getCihazAdi() + " kapatılıyor.");
                            lamba.kapat();
                        }
                    }
                }
            }

            if (!isikBulundu) {
                System.out.println("[" + odaAdi + " - Otomasyon] Odada akıllı aydınlatma cihazı bulunamadı.");
            }
        }

        /**
         * Sıcaklık sensörü verisine göre odadaki termostat cihazlarını kontrol eder.
         * Sıcaklık konfor aralığının (18.0 °C - 26.0 °C) dışındaysa odadaki
         * {@link Thermostat} cihazlarını devreye alır.
         */
        public void sicaklikOtomasyonuCalistir() {
            for (SmartDevice cihaz : cihazlar) {
                if (cihaz instanceof Thermostat) {
                    Thermostat termostat = (Thermostat) cihaz;
                    if (anlikSicaklik < 18.0 || anlikSicaklik > 26.0) {
                        if (!termostat.isAcikMi()) {
                            System.out.println("[" + odaAdi + " - Otomasyon] Sıcaklık (" + anlikSicaklik
                                    + " °C) konfor aralığı dışında -> " + termostat.getCihazAdi() + " açılıyor.");
                            termostat.ac();
                        }
                    }
                }
            }
        }

        /**
         * @return Sensörün ölçtüğü anlık sıcaklığı döndürür
         */
        public double getAnlikSicaklik() {
            return anlikSicaklik;
        }

        /**
         * @return Odada hareket olup olmadığını döndürür
         */
        public boolean isHareketVarMi() {
            return hareketVarMi;
        }
    }
}
