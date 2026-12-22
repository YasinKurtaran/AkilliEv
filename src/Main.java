import java.util.ArrayList;
import java.util.Scanner;

/**
 * 5. Kişi Görevi (TAM KOD)
 * Akıllı Ev Sistemi uygulamasının terminal tabanlı etkileşimli giriş noktası.
 * Tüm cihaz türlerini, oda/sensör otomasyonlarını, kullanıcı yetkilerini ve
 * özel istisnaları (YetkisizIslemException, GecersizDegerException) birleştirir.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ArrayList<Room> odalar = new ArrayList<>();
    private static User aktifKullanici;

    public static void main(String[] args) {
        ekranBasligiYazdir("AKILLI EV SİSTEMİNE HOŞ GELDİNİZ");

        // Sunum ve test kolaylığı için varsayılan odalar ve cihazlar yüklenir
        varsayilanEviKur();

        // Kullanıcı girişi
        aktifKullanici = kullaniciGirisiYap();
        if (aktifKullanici == null) {
            System.out.println("Giriş iptal edildi. Sistem kapatılıyor...");
            return;
        }

        // Ana menü döngüsü
        boolean devam = true;
        while (devam) {
            anaMenuyuYazdir();
            String secim = scanner.nextLine().trim();

            try {
                switch (secim) {
                    case "1":
                        odaRaporuMenusu();
                        break;
                    case "2":
                        yeniOdaEkle();
                        break;
                    case "3":
                        cihazYonetimMenusu();
                        break;
                    case "4":
                        cihazKontrolMenusu();
                        break;
                    case "5":
                        sensorOtomasyonMenusu();
                        break;
                    case "6":
                        enerjiSimulasyonu();
                        break;
                    case "7":
                        hazirSenaryolarMenusu();
                        break;
                    case "8":
                        User yeni = kullaniciGirisiYap();
                        if (yeni != null) {
                            aktifKullanici = yeni;
                            System.out.println("[BİLGİ] Aktif kullanıcı değiştirildi: "
                                    + aktifKullanici.getKullaniciAdi() + " (" + aktifKullanici.getRol() + ")");
                        }
                        break;
                    case "0":
                        devam = false;
                        System.out.println("\nAkıllı Ev Sisteminden çıkılıyor. İyi günler!");
                        break;
                    default:
                        throw new GecersizDegerException("Geçersiz menü seçimi! Lütfen 0-8 arası bir değer girin.");
                }
            } catch (YetkisizIslemException e) {
                System.out.println("\n[YETKİ HATASI] " + e.getMessage());
            } catch (GecersizDegerException e) {
                System.out.println("\n[GEÇERSİZ DEĞER] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[BEKLENMEYEN HATA] " + e.getMessage());
            }
        }

        scanner.close();
    }

    // =========================================================================
    // BAŞLANGIÇ KURULUMU & KULLANICI GİRİŞİ
    // =========================================================================

    private static void varsayilanEviKur() {
        try {
            Room salon = new Room("Salon");
            salon.cihazEkle(new SmartLight("Salon Avize", 18.0, 70, "Sıcak Beyaz"));
            salon.cihazEkle(new Thermostat("Salon Termostat", 1200.0, 22.0));
            salon.cihazEkle(new SecurityCamera("Salon Kamera", 12.0));

            Room mutfak = new Room("Mutfak");
            mutfak.cihazEkle(new SmartLight("Mutfak LED", 12.0));

            Room giris = new Room("Giriş");
            giris.cihazEkle(new SecurityCamera("Kapı Kamerası", 15.0));
            giris.cihazEkle(new SmartLight("Antre Lambası", 10.0));

            odalar.add(salon);
            odalar.add(mutfak);
            odalar.add(giris);
            System.out.println("[SİSTEM] Varsayılan ev kurulumu tamamlandı (" + Room.getToplamOdaSayisi() + " oda).\n");
        } catch (GecersizDegerException e) {
            System.out.println("[KURULUM HATASI] " + e.getMessage());
        }
    }

    private static User kullaniciGirisiYap() {
        while (true) {
            try {
                System.out.print("Kullanıcı Adınız: ");
                if (!scanner.hasNextLine()) return null;
                String ad = scanner.nextLine().trim();
                if (ad.isEmpty()) {
                    throw new GecersizDegerException("Kullanıcı adı boş bırakılamaz!");
                }

                System.out.print("Rolünüz (Admin / Misafir): ");
                if (!scanner.hasNextLine()) return null;
                String rol = scanner.nextLine().trim();
                User.rolDogrula(rol);

                return new User(ad, rol);
            } catch (GecersizDegerException e) {
                System.out.println("[HATA] " + e.getMessage() + " Lütfen tekrar deneyin.\n");
            }
        }
    }

    // =========================================================================
    // MENÜ EKRANLARI
    // =========================================================================

    private static void anaMenuyuYazdir() {
        System.out.println("\n==================================================");
        System.out.println("  ANA MENÜ | Kullanıcı: " + aktifKullanici.getKullaniciAdi()
                + " [" + aktifKullanici.getRol() + "]");
        System.out.println("==================================================");
        System.out.println("  1 - Oda & Ev Raporlarını Görüntüle");
        System.out.println("  2 - Yeni Oda Ekle (Admin)");
        System.out.println("  3 - Odaya Cihaz Ekle / Sil (Admin)");
        System.out.println("  4 - Cihaz Kontrol Et (Aç / Kapat / Ayarla)");
        System.out.println("  5 - Sensör Verisi Güncelle & Otomasyon Tetikle");
        System.out.println("  6 - Enerji Tüketim Simülasyonu");
        System.out.println("  7 - Hazır Senaryolar (Gece Modu / Tasarruf Modu)");
        System.out.println("  8 - Kullanıcı Değiştir (Admin / Misafir)");
        System.out.println("  0 - Çıkış");
        System.out.println("--------------------------------------------------");
        System.out.print("Seçiminiz: ");
    }

    // 1 - ODA RAPORLARI
    private static void odaRaporuMenusu() {
        System.out.println("\n1 - Tek Oda Raporu");
        System.out.println("2 - Tüm Ev Raporu");
        System.out.print("Seçiminiz: ");
        String secim = scanner.nextLine().trim();

        if ("1".equals(secim)) {
            Room oda = odaSec();
            if (oda != null) {
                oda.odaRaporu();
            }
        } else if ("2".equals(secim)) {
            double toplamEvTuketimi = 0.0;
            for (Room oda : odalar) {
                oda.odaRaporu();
                toplamEvTuketimi += oda.toplamTuketimHesapla();
            }
            System.out.println("Toplam Oda Sayısı: " + Room.getToplamOdaSayisi());
            System.out.printf("TÜM EV ANLIK GÜÇ TÜKETİMİ: %.2f W%n", toplamEvTuketimi);
        } else {
            System.out.println("[UYARI] Geçersiz seçim.");
        }
    }

    // 2 - YENİ ODA EKLE
    private static void yeniOdaEkle() throws YetkisizIslemException, GecersizDegerException {
        aktifKullanici.yetkiKontrolEt("Yeni Oda Ekleme");

        System.out.print("Yeni odanın adı: ");
        String odaAdi = scanner.nextLine().trim();
        if (odaAdi.isEmpty()) {
            throw new GecersizDegerException("Oda adı boş olamaz!");
        }

        // Aynı isimde ikinci bir oda eklenmesini engelle
        for (Room mevcutOda : odalar) {
            if (mevcutOda.getOdaAdi().equalsIgnoreCase(odaAdi)) {
                throw new GecersizDegerException("'" + odaAdi + "' isimli oda sistemde zaten mevcut!");
            }
        }

        Room yeniOda = new Room(odaAdi);
        odalar.add(yeniOda);
        System.out.println("[BAŞARILI] '" + yeniOda.getOdaAdi() + "' eklendi. Toplam oda: " + Room.getToplamOdaSayisi());
    }

    // 3 - CİHAZ EKLE / SİL
    private static void cihazYonetimMenusu() throws YetkisizIslemException, GecersizDegerException {
        aktifKullanici.yetkiKontrolEt("Cihaz Ekleme/Silme");

        Room oda = odaSec();
        if (oda == null) return;

        System.out.println("\n1 - Cihaz Ekle");
        System.out.println("2 - Cihaz Sil");
        System.out.print("Seçiminiz: ");
        String islem = scanner.nextLine().trim();

        if ("1".equals(islem)) {
            System.out.println("Cihaz Türü: 1-SmartLight | 2-Thermostat | 3-SecurityCamera");
            System.out.print("Tür seçiniz: ");
            String tur = scanner.nextLine().trim();

            System.out.print("Cihaz Adı: ");
            String ad = scanner.nextLine().trim();
            double watt = ondalikOku("Güç Tüketimi (Watt): ");

            switch (tur) {
                case "1":
                    int parlaklik = tamSayiOku("Başlangıç Parlaklığı (0-100): ");
                    System.out.print("Renk (Örn: Beyaz, Gün Işığı): ");
                    String renk = scanner.nextLine().trim();
                    oda.cihazEkle(new SmartLight(ad, watt, parlaklik, renk));
                    break;
                case "2":
                    double sicaklik = ondalikOku("Başlangıç Sıcaklığı (10-35 °C): ");
                    oda.cihazEkle(new Thermostat(ad, watt, sicaklik));
                    break;
                case "3":
                    oda.cihazEkle(new SecurityCamera(ad, watt));
                    break;
                default:
                    throw new GecersizDegerException("Geçersiz cihaz türü seçildi.");
            }
        } else if ("2".equals(islem)) {
            System.out.print("Silinecek cihazın adı: ");
            String silinecekAd = scanner.nextLine().trim();
            oda.cihazSil(silinecekAd);
        } else {
            throw new GecersizDegerException("Geçersiz işlem seçimi.");
        }
    }

    // 4 - CİHAZ KONTROL ET
    private static void cihazKontrolMenusu() throws YetkisizIslemException, GecersizDegerException {
        Room oda = odaSec();
        if (oda == null) return;

        SmartDevice cihaz = cihazSec(oda);
        if (cihaz == null) return;

        System.out.println("\nSeçilen Cihaz: " + cihaz);
        System.out.println("1 - Aç");
        System.out.println("2 - Süreli Aç (Dakika)");
        System.out.println("3 - Kapat");

        if (cihaz instanceof SmartLight) {
            System.out.println("4 - Parlaklık Ayarla");
            System.out.println("5 - Parlaklık ve Renk Ayarla");
        } else if (cihaz instanceof Thermostat) {
            System.out.println("4 - Sıcaklık Ayarla");
            System.out.println("5 - Sıcaklık ve Mod Ayarla (standart / eko)");
        } else if (cihaz instanceof SecurityCamera) {
            System.out.println("4 - Kayıt Başlat");
            System.out.println("5 - Kayıt Durdur (Admin)");
        }

        System.out.print("İşlem seçiniz: ");
        String islem = scanner.nextLine().trim();

        switch (islem) {
            case "1":
                cihaz.ac();
                break;
            case "2":
                int dk = tamSayiOku("Kaç dakika açık kalsın?: ");
                if (dk <= 0) throw new GecersizDegerException("Süre pozitif olmalıdır!");
                cihaz.ac(dk); // Overloading
                break;
            case "3":
                if (cihaz instanceof SecurityCamera) {
                    // Güvenlik kamerası kapatmada yetki kontrollü overloaded metot kullanılır
                    ((SecurityCamera) cihaz).kapat(aktifKullanici);
                } else {
                    cihaz.kapat();
                }
                break;
            case "4":
                if (cihaz instanceof SmartLight) {
                    int p = tamSayiOku("Yeni parlaklık (0-100): ");
                    ((SmartLight) cihaz).parlaklikAyarla(p);
                    System.out.println("Parlaklık güncellendi: %" + p);
                } else if (cihaz instanceof Thermostat) {
                    double s = ondalikOku("Hedef sıcaklık (10-35 °C): ");
                    ((Thermostat) cihaz).sicaklikAyarla(s);
                } else if (cihaz instanceof SecurityCamera) {
                    ((SecurityCamera) cihaz).kayitBaslat();
                }
                break;
            case "5":
                if (cihaz instanceof SmartLight) {
                    int p = tamSayiOku("Yeni parlaklık (0-100): ");
                    System.out.print("Yeni renk: ");
                    String renk = scanner.nextLine().trim();
                    ((SmartLight) cihaz).parlaklikAyarla(p, renk); // Overloading
                    System.out.println("Parlaklık ve renk güncellendi.");
                } else if (cihaz instanceof Thermostat) {
                    double s = ondalikOku("Hedef sıcaklık (10-35 °C): ");
                    System.out.print("Mod (standart / eko): ");
                    String mod = scanner.nextLine().trim();
                    ((Thermostat) cihaz).sicaklikAyarla(s, mod); // Overloading
                } else if (cihaz instanceof SecurityCamera) {
                    aktifKullanici.yetkiKontrolEt("Kamera Kaydını Durdurma");
                    ((SecurityCamera) cihaz).kayitDurdur();
                }
                break;
            default:
                throw new GecersizDegerException("Geçersiz cihaz işlemi.");
        }
    }

    // 5 - SENSÖR & OTOMASYON
    private static void sensorOtomasyonMenusu() {
        Room oda = odaSec();
        if (oda == null) return;

        System.out.println("\nMevcut Sensör Durumu:");
        oda.getSensor().veriOku(); // Overloading (parametresiz)

        double yeniSicaklik = ondalikOku("Yeni sıcaklık değeri (°C): ");
        System.out.print("Odada hareket var mı? (E/H): ");
        boolean hareket = scanner.nextLine().trim().equalsIgnoreCase("E");

        // Overloading (parametreli) - otomasyonları otomatik tetikler
        oda.getSensor().veriOku(yeniSicaklik, hareket);
    }

    // 6 - ENERJİ SİMÜLASYONU (POLİMORFİZM)
    private static void enerjiSimulasyonu() throws GecersizDegerException {
        int saat = tamSayiOku("Kaç saatlik enerji tüketimi hesaplansın?: ");
        if (saat <= 0) {
            throw new GecersizDegerException("Saat değeri 0'dan büyük olmalıdır.");
        }

        double genelToplamWh = 0.0;
        System.out.println("\n--- " + saat + " SAATLİK ENERJİ TÜKETİM RAPORU ---");
        for (Room oda : odalar) {
            double odaToplam = 0.0;
            for (SmartDevice cihaz : oda.getCihazlar()) {
                odaToplam += cihaz.tuketimHesapla(saat);
            }
            genelToplamWh += odaToplam;
            System.out.printf("  %-15s : %.2f Wh%n", oda.getOdaAdi(), odaToplam);
        }
        System.out.println("-------------------------------------------");
        System.out.printf("  TOPLAM TÜKETİM  : %.2f Wh (%.3f kWh)%n", genelToplamWh, genelToplamWh / 1000.0);
    }

    // 7 - HAZIR SENARYOLAR
    private static void hazirSenaryolarMenusu() throws YetkisizIslemException, GecersizDegerException {
        System.out.println("\n1 - Gece Modu (Admin) -> Tüm ışıkları kapat, kameraları aç ve kayda başla");
        System.out.println("2 - Tasarruf Modu     -> Açık termostatları 20 °C Eko moda al");
        System.out.println("3 - Tüm Evin Cihazlarını Kapat (Admin)");
        System.out.print("Senaryo seçiniz: ");
        String secim = scanner.nextLine().trim();

        switch (secim) {
            case "1":
                aktifKullanici.yetkiKontrolEt("Gece Modu");
                for (Room oda : odalar) {
                    for (SmartDevice cihaz : oda.getCihazlar()) {
                        if (cihaz instanceof SmartLight && cihaz.isAcikMi()) {
                            cihaz.kapat();
                        } else if (cihaz instanceof SecurityCamera) {
                            SecurityCamera cam = (SecurityCamera) cihaz;
                            if (!cam.isAcikMi()) cam.ac();
                            if (!cam.isKayitYapiliyorMu()) cam.kayitBaslat();
                        }
                    }
                }
                System.out.println("[BAŞARILI] Gece modu aktif edildi.");
                break;
            case "2":
                int guncellenenTermostat = 0;
                for (Room oda : odalar) {
                    for (SmartDevice cihaz : oda.getCihazlar()) {
                        if (cihaz instanceof Thermostat && cihaz.isAcikMi()) {
                            ((Thermostat) cihaz).sicaklikAyarla(20.0, "eko");
                            guncellenenTermostat++;
                        }
                    }
                }
                if (guncellenenTermostat == 0) {
                    System.out.println("[BİLGİ] Evde şu an açık termostat bulunmuyor.");
                } else {
                    System.out.println("[BAŞARILI] " + guncellenenTermostat + " açık termostat için tasarruf modu uygulandı.");
                }
                break;
            case "3":
                aktifKullanici.yetkiKontrolEt("Tüm Cihazları Kapatma");
                for (Room oda : odalar) {
                    oda.tumCihazlariKapat();
                }
                break;
            default:
                throw new GecersizDegerException("Geçersiz senaryo seçimi.");
        }
    }

    // =========================================================================
    // YARDIMCI METOTLAR
    // =========================================================================

    private static Room odaSec() {
        if (odalar.isEmpty()) {
            System.out.println("[BİLGİ] Sistemde kayıtlı oda bulunmuyor.");
            return null;
        }
        System.out.println("\n--- Odalar ---");
        for (int i = 0; i < odalar.size(); i++) {
            System.out.println((i + 1) + " - " + odalar.get(i).getOdaAdi()
                    + " (" + odalar.get(i).getCihazlar().size() + " cihaz)");
        }
        int secim = tamSayiOku("Oda numarası seçin: ");
        if (secim < 1 || secim > odalar.size()) {
            System.out.println("[UYARI] Geçersiz oda numarası.");
            return null;
        }
        return odalar.get(secim - 1);
    }

    private static SmartDevice cihazSec(Room oda) {
        ArrayList<SmartDevice> liste = oda.getCihazlar();
        if (liste.isEmpty()) {
            System.out.println("[BİLGİ] Bu odada cihaz bulunmuyor.");
            return null;
        }
        System.out.println("\n--- " + oda.getOdaAdi() + " Cihazları ---");
        for (int i = 0; i < liste.size(); i++) {
            System.out.println((i + 1) + " - " + liste.get(i).toString());
        }
        int secim = tamSayiOku("Cihaz numarası seçin: ");
        if (secim < 1 || secim > liste.size()) {
            System.out.println("[UYARI] Geçersiz cihaz numarası.");
            return null;
        }
        return liste.get(secim - 1);
    }

    private static int tamSayiOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[UYARI] Lütfen geçerli bir tam sayı girin.");
            }
        }
    }

    private static double ondalikOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                // Virgül girilirse noktaya çevirerek kullanım kolaylığı sağlar
                String girdi = scanner.nextLine().trim().replace(',', '.');
                return Double.parseDouble(girdi);
            } catch (NumberFormatException e) {
                System.out.println("[UYARI] Lütfen geçerli bir sayısal değer girin.");
            }
        }
    }

    private static void ekranBasligiYazdir(String baslik) {
        System.out.println("==================================================");
        System.out.println("          " + baslik);
        System.out.println("==================================================");
    }
}
