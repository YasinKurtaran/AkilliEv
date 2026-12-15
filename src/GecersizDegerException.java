/**
 * Sisteme veya akıllı ev cihazlarına geçersiz bir değer girildiğinde
 * (örneğin aralık dışı parlaklık/sıcaklık, negatif süre, boş kullanıcı adı veya hatalı rol)
 * fırlatılan özel sınıftır.
 */
public class GecersizDegerException extends Exception {

    /**
     * Hata mesajı ile GecersizDegerException nesnesi oluşturur.
     *
     * mesaj Hatayı açıklayan mesaj
     */
    public GecersizDegerException(String mesaj) {
        super(mesaj);
    }
}
