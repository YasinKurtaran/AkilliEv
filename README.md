# Akıllı Ev Sistemi (Smart Home System)

Java Nesne Yönelimli Programlama (OOP) prensipleri kullanılarak 5 kişilik ekip için hazırlanmış **Akıllı Ev Sistemi** proje iskeleti.

## Klasör ve Dosya Yapısı

```text
.
├── .gitignore
├── README.md
└── src/
    ├── SmartDevice.java            # 1. Kişi (İskelet)
    ├── SmartLight.java             # 1. Kişi (İskelet)
    ├── Thermostat.java             # 2. Kişi (İskelet)
    ├── SecurityCamera.java         # 2. Kişi (İskelet)
    ├── Room.java                   # 3. Kişi (Tam Kod + RoomSensor inner class)
    ├── User.java                   # 4. Kişi (İskelet)
    ├── YetkisizIslemException.java # 4. Kişi (İskelet)
    ├── GecersizDegerException.java # 4. Kişi (İskelet)
    └── Main.java                   # 5. Kişi (İskelet)
```

## Ekip Görev Dağılımı

| Ekip Üyesi | Sorumlu Olduğu Dosyalar | Durum |
| :--- | :--- | :--- |
| **1. Kişi** | `SmartDevice.java`, `SmartLight.java` | İskelet |
| **2. Kişi** | `Thermostat.java`, `SecurityCamera.java` | İskelet |
| **3. Kişi** | `Room.java` (içinde `RoomSensor` inner class) | Tamamlandı |
| **4. Kişi** | `User.java`, `YetkisizIslemException.java`, `GecersizDegerException.java` | İskelet |
| **5. Kişi** | `Main.java` | İskelet |

## Derleme ve Çalıştırma

Tüm Java dosyaları varsayılan pakette (`package` satırı olmadan) yer almaktadır. Proje kök dizininden aşağıdaki komutlarla derleyip çalıştırabilirsiniz:

```bash
javac -d out src/*.java
java -cp out Main
```
