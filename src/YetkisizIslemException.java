/**
 * 4. Kişi Görevi (İskelet)
 * Yetkisiz bir işlem yapılmak istendiğinde fırlatılacak özel istisna sınıfı.
 */
public class YetkisizIslemException extends Exception {

    public YetkisizIslemException(String mesaj) {
        super(mesaj);
    }

    // TODO: 4. Kişi - Gerekirse ek kurucu metotlar (ör. Throwable cause alan) ve özel alanlar ekleyin.
}
