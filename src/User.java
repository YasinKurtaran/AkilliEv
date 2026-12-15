import java.util.Scanner;

/**
 * Akıllı ev sistemindeki kullanıcıyı ve rol tabanlı yetki kontrolünü temsil eder.
 * Roller: Admin (tam yetki) ve Misafir (kısıtlı yetki).
 */
public class User {

    public static final String ROL_ADMIN = "Admin";
    public static final String ROL_MISAFIR = "Misafir";

    private String kullaniciAdi;
    private String rol;

    /**
     * Belirtilen kullanıcı adı ve rol ile yeni bir User oluşturur.
     *
     *
     * kullaniciAdi Kullanıcının adı
     * rol     Kullanıcının rolü ("Admin" veya "Misafir")
     */
    public User(String kullaniciAdi, String rol) {
        this.kullaniciAdi = (kullaniciAdi == null) ? "" : kullaniciAdi.trim();
        this.rol = roluDuzenle(rol);
    }

    /**
     * Kullanıcının rolünü döndürür.
     */
    public String getRol() {
        return rol;
    }

    /**
     * Kullanıcının adını döndürür.
     */
    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    /**
     * Kullanıcının Admin rolüne sahip olup olmadığını kontrol eder.
     *
     * Rol "Admin" ise true, değilse false
     */
    public boolean adminMi() {
        return ROL_ADMIN.equalsIgnoreCase(this.rol);
    }

    /**
     * Kullanıcının Admin yetkisine sahip olup olmadığını doğrular.
     * Yetkisi yoksa YetkisizIslemException fırlatır.
     *
     * @throws YetkisizIslemException Kullanıcı Admin değilse
     */
    public void yetkiKontrolEt() throws YetkisizIslemException {
        yetkiKontrolEt("Bu işlem");
    }

    /**
     * Belirli bir işlem için kullanıcının Admin yetkisini doğrular.
     * Yetkisi yoksa işlem adını içeren YetkisizIslemException fırlatır.
     *
     * @param islemAdi Yapılmak istenen işlemin adı (ör. "Cihaz Ekleme")
     * @throws YetkisizIslemException Kullanıcı Admin değilse
     */
    public void yetkiKontrolEt(String islemAdi) throws YetkisizIslemException {
        if (!adminMi()) {
            String islem = (islemAdi == null || islemAdi.trim().isEmpty())
                    ? "Bu işlem"
                    : islemAdi.trim();
            String mevcutRol = this.rol.isEmpty() ? "Tanımsız" : this.rol;
            throw new YetkisizIslemException(
                    islem + " için Admin yetkisi gereklidir! Mevcut rol: " + mevcutRol
            );
        }
    }

    /**
     * Girilen rol değerinin geçerli ("Admin" veya "Misafir") olup olmadığını doğrular.
     *
     * @param rol Kontrol edilecek rol metni
     * @throws GecersizDegerException Rol boşsa veya Admin/Misafir dışında bir değerse
     */
    public static void rolDogrula(String rol) throws GecersizDegerException {
        if (rol == null || rol.trim().isEmpty()) {
            throw new GecersizDegerException("Rol boş olamaz! Geçerli roller: Admin, Misafir");
        }
        String duzenliRol = roluDuzenle(rol);
        if (!ROL_ADMIN.equals(duzenliRol) && !ROL_MISAFIR.equals(duzenliRol)) {
            throw new GecersizDegerException(
                    "Geçersiz rol: '" + rol + "'. Sadece 'Admin' veya 'Misafir' olabilir."
            );
        }
    }

    private static String roluDuzenle(String rol) {
        if (rol == null) {
            return "";
        }
        String temizRol = rol.trim().replace('İ', 'I').replace('ı', 'i');
        if (ROL_ADMIN.equalsIgnoreCase(temizRol)) {
            return ROL_ADMIN;
        }
        if (ROL_MISAFIR.equalsIgnoreCase(temizRol)) {
            return ROL_MISAFIR;
        }
        return rol.trim();
    }

    @Override
    public String toString() {
        return "User{kullaniciAdi='" + kullaniciAdi + "', rol='" + rol + "'}";
    }

    /**
     * Kullanıcıdan klavye ile kullanıcı adı ve rol bilgisi alarak geçerli bir
     * User nesnesi oluşturur; hatalı değerlerde GecersizDegerException yakalar.
     */
    private static User kullaniciOlustur(Scanner scanner) {
        while (true) {
            try {
                System.out.print("Kullanıcı adınızı girin: ");
                if (!scanner.hasNextLine()) {
                    return null;
                }
                String ad = scanner.nextLine().trim();
                if (ad.isEmpty()) {
                    throw new GecersizDegerException("Kullanıcı adı boş bırakılamaz!");
                }

                System.out.print("Rolünüzü girin (Admin / Misafir): ");
                if (!scanner.hasNextLine()) {
                    return null;
                }
                String girilenRol = scanner.nextLine();
                User.rolDogrula(girilenRol);

                return new User(ad, girilenRol);
            } catch (GecersizDegerException e) {
                System.out.println("[GEÇERSİZ DEĞER] " + e.getMessage());
                System.out.println("Lütfen tekrar deneyin.\n");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== AKILLI EV SİSTEMİ - KULLANICI & YETKİ KONTROLÜ ===");

        User aktifKullanici = kullaniciOlustur(scanner);
        if (aktifKullanici == null) {
            scanner.close();
            return;
        }

        boolean devam = true;
        while (devam) {
            System.out.println("\n--- Menü (Aktif Kullanıcı: " + aktifKullanici.getKullaniciAdi()
                    + " | Rol: " + aktifKullanici.getRol() + ") ---");
            System.out.println("1 - Cihaz Ekle (Admin Yetkisi Gerekir)");
            System.out.println("2 - Gece Modunu Aç (Admin Yetkisi Gerekir)");
            System.out.println("3 - Oda Raporunu Görüntüle (Herkes Erişebilir)");
            System.out.println("4 - Kullanıcı Değiştir");
            System.out.println("0 - Çıkış");
            System.out.print("Seçiminiz: ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String secim = scanner.nextLine().trim();

            try {
                switch (secim) {
                    case "1":
                        aktifKullanici.yetkiKontrolEt("Cihaz Ekleme");
                        System.out.println("[BAŞARILI] Yeni akıllı cihaz odaya eklendi.");
                        break;
                    case "2":
                        aktifKullanici.yetkiKontrolEt("Gece Modu");
                        System.out.println("[BAŞARILI] Gece modu aktif edildi (ışıklar kapatıldı, kamera açıldı).");
                        break;
                    case "3":
                        System.out.println("[BİLGİ] Oda Raporu: Salon 22.5°C, Işıklar Açık. (Erişen: "
                                + aktifKullanici.getKullaniciAdi() + " - " + aktifKullanici.getRol() + ")");
                        break;
                    case "4":
                        User yeniKullanici = kullaniciOlustur(scanner);
                        if (yeniKullanici == null) {
                            devam = false;
                        } else {
                            aktifKullanici = yeniKullanici;
                            System.out.println("[BİLGİ] Kullanıcı değiştirildi.");
                        }
                        break;
                    case "0":
                        devam = false;
                        System.out.println("Sistemden çıkılıyor. İyi günler!");
                        break;
                    default:
                        throw new GecersizDegerException(
                                "Geçersiz menü seçimi: '" + secim + "'. Lütfen 0-4 arası bir sayı girin."
                        );
                }
            } catch (YetkisizIslemException e) {
                System.out.println("[YETKİ HATASI] " + e.getMessage());
            } catch (GecersizDegerException e) {
                System.out.println("[GEÇERSİZ DEĞER] " + e.getMessage());
            }
        }

        scanner.close();
    }
}
