public abstract class SmartDevice {

    // --- ALANLAR (FIELDS) ---
    // Kapsülleme (Encapsulation) ilkesi gereği tüm değişkenler private tanımlanır.
    // Dışarıdan doğrudan değiştirilemez, sadece metotlar üzerinden kontrollü erişim sağlanır.
    private String ad;      // Cihazın adı (ör. "Salon Lambası", "Giriş Kamerası")
    private boolean durum;  // Cihazın çalışma durumu (true: Açık, false: Kapalı)
    private double watt;    // Cihazın saatlik elektrik gücü (Watt cinsinden)

    // --- KURUCU METOTLAR (CONSTRUCTORS - OVERLOADING) ---

    /**
     * 2 parametreli kurucu metot: Cihazı varsayılan olarak kapalı (false) durumda başlatır.
     * "this(...)" ifadesiyle aşağıdaki 3 parametreli kurucu metodu çağırarak kod tekrarını önler.
     */
    public SmartDevice(String ad, double watt) {
        this(ad, false, watt);
    }

    /**
     * 3 parametreli kurucu metot (Constructor Overloading):
     * Cihazın adını, başlangıç durumunu ve watt değerini güvenli kontrollerle atar.
     */
    public SmartDevice(String ad, boolean durum, double watt) {
        // Cihaz adı null veya sadece boşluktan oluşuyorsa varsayılan olarak "Adsız Cihaz" atanır.
        this.ad = (ad != null && !ad.isBlank()) ? ad.trim() : "Adsız Cihaz";
        this.durum = durum;
        // Negatif watt değeri girilmesini engellemek için 0.0 ile karşılaştırıp büyük olanı alır.
        this.watt = Math.max(0.0, watt);
    }

    // --- GENEL CİHAZ DAVRANIŞLARI ---

    /**
     * Cihazın sınıf adını (türünü) döndürür.
     * Alt sınıflar isterse bu metodu @Override ederek kendi özel tür adını verebilir.
     */
    public String cihazTuru() {
        return getClass().getSimpleName();
    }

    /**
     * Cihazı açar (durumu true yapar) ve kullanıcıyı konsolda bilgilendirir.
     */
    public void ac() {
        this.durum = true;
        System.out.println(ad + " açıldı.");
    }

    /**
     * Metot Overloading (Aşırı Yükleme):
     * Cihazı belirli bir dakika süresi boyunca çalışacak şekilde açar.
     */
    public void ac(int dk) {
        this.durum = true;
        System.out.println(ad + " " + dk + " dakika süreyle açıldı.");
    }

    /**
     * Cihazı kapatır (durumu false yapar) ve konsola bilgi yazdırır.
     * Alt sınıflar (ör. SecurityCamera) kapanırken ekstra işlem yapmak için bu metodu override edebilir.
     */
    public void kapat() {
        this.durum = false;
        System.out.println(ad + " kapatıldı.");
    }

    // --- ENERJİ TÜKETİMİ HESAPLAMA (POLİMORFİZM) ---

    /**
     * Verilen saat süresi için cihazın tüketeceği toplam enerjiyi (Watt-saat) hesaplar.
     * Alt sınıflar (SmartLight parlaklığa göre, SecurityCamera kayıt durumuna göre) bu metodu
     * @Override ederek kendi tüketim formülünü uygular (Polymorphism).
     */
    public double tuketimHesapla(int saat) {
        // Cihaz kapalıysa veya geçersiz (0 ya da negatif) saat girildiyse tüketim 0 döner.
        if (!durum || saat <= 0) {
            return 0.0;
        }
        return watt * saat;
    }

    /**
     * Cihazın 1 saatlik (anlık) enerji tüketimini döndürür.
     * Room sınıfındaki toplamTuketimHesapla() metodu bu metodu çağırır;
     * içeride tuketimHesapla(1) çağrıldığı için her alt sınıfın kendi hesaplaması otomatik çalışır.
     */
    public double anlikTuketimHesapla() {
        return tuketimHesapla(1);
    }

    // --- GETTER METOTLARI ---
    // Private alanların dış sınıflardan (Room, Main vb.) güvenli şekilde okunmasını sağlar.

    /** Cihazın adını döndürür (Room sınıfıyla uyumluluk için). */
    public String getCihazAdi() {
        return ad;
    }

    /** Cihazın adını döndürür (alt sınıflar ve Main ile uyumluluk için). */
    public String getAd() {
        return ad;
    }

    /** Cihazın açık olup olmadığını döndürür (Room sınıfıyla uyumluluk için). */
    public boolean isAcikMi() {
        return durum;
    }

    /** Cihazın açık/kapalı durumunu döndürür. */
    public boolean getDurum() {
        return durum;
    }

    /** Cihazın saatlik watt değerini döndürür. */
    public double getWatt() {
        return watt;
    }

    /**
     * Object sınıfından gelen toString() metodunu override eder.
     * Cihaz nesnesi doğrudan yazdırıldığında okunaklı bir özet metni üretir.
     */
    @Override
    public String toString() {
        return cihazTuru() + " | " + ad + " | " + (durum ? "Açık" : "Kapalı") + " | " + watt + " W";
    }
}
