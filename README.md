# Akıllı Ev Sistemi (Smart Home System)


## Klasör ve Dosya Yapısı

```text
.
├── .gitignore
├── README.md
└── src/
    ├── SmartDevice.java            # 1. Kişi (Tamamlandı)
    ├── SmartLight.java             # 1. Kişi (Tamamlandı)
    ├── Thermostat.java             # 2. Kişi (Tamamlandı)
    ├── SecurityCamera.java         # 2. Kişi (Tamamlandı)
    ├── Room.java                   # 3. Kişi (Tamamlandı)
    ├── User.java                   # 4. Kişi (Tamamlandı)
    ├── YetkisizIslemException.java # 4. Kişi (Tamamlandı)
    ├── GecersizDegerException.java # 4. Kişi (Tamamlandı)
    └── Main.java                   # 5. Kişi (Tamamlandı)
```

## Ekip Görev Dağılımı

| Ekip Üyesi | Sorumlu Olduğu Dosyalar | Durum |
| :--- | :--- | :--- |
| **1. Kişi** | `SmartDevice.java`, `SmartLight.java` | Tamamlandı |
| **2. Kişi** | `Thermostat.java`, `SecurityCamera.java` | Tamamlandı |
| **3. Kişi** | `Room.java` (içinde `RoomSensor` inner class) | Tamamlandı |
| **4. Kişi** | `User.java`, `YetkisizIslemException.java`, `GecersizDegerException.java` | Tamamlandı |
| **5. Kişi** | `Main.java` | Tamamlandı |

## Derleme ve Çalıştırma

Tüm Java dosyaları varsayılan pakette (`package` satırı olmadan) yer almaktadır. Proje kök dizininden aşağıdaki komutlarla derleyip çalıştırabilirsiniz:

```bash
javac -d out src/*.java
java -cp out Main
```
