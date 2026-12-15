/**
 * Kullanıcının rolüne göre yetkisi olmayan bir işlemi
 * gerçekleştirmeye çalışması durumunda fırlatılan özel sınıftır.
 */
public class YetkisizIslemException extends Exception {

    /**
     * Hata mesajı ile YetkisizIslemException nesnesi oluşturur.
     *
     * @param mesaj Hatayı açıklayan mesaj
     */
    public YetkisizIslemException(String mesaj) {
        super(mesaj);
    }
}
