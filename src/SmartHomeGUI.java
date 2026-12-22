import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.ArrayList;

/**
 * Akıllı Ev Sistemi - Masaüstü Grafik Arayüzü (Java Swing).
 * Mevcut SmartDevice, SmartLight, Thermostat, SecurityCamera, Room, User ve
 * Exception sınıflarını doğrudan kullanarak görsel kontrol paneli sunar.
 */
public class SmartHomeGUI extends JFrame {

    private final ArrayList<Room> odalar = new ArrayList<>();
    private User aktifKullanici;

    // Arayüz bileşenleri
    private final DefaultListModel<String> odaListeModeli = new DefaultListModel<>();
    private final JList<String> odaListesi = new JList<>(odaListeModeli);

    private final DefaultListModel<String> cihazListeModeli = new DefaultListModel<>();
    private final JList<String> cihazListesi = new JList<>(cihazListeModeli);

    private final JLabel kullaniciLabel = new JLabel();
    private final JLabel toplamTuketimLabel = new JLabel();
    private final JLabel sensorDurumLabel = new JLabel("Sensör verisi için bir oda seçin.");

    private final JTextField sicaklikAlani = new JTextField("22.0", 6);
    private final JCheckBox hareketKutusu = new JCheckBox("Hareket Var");
    private final JTextArea logAlani = new JTextArea(6, 40);

    public SmartHomeGUI() {
        super("Akıllı Ev Kontrol Paneli");
        varsayilanEviKur();

        // Açılışta kullanıcı girişi al; iptal edilirse uygulamayı kapat
        aktifKullanici = kullaniciGirisiDialog(true);
        if (aktifKullanici == null) {
            System.exit(0);
        }

        arayuzuKur();
        odalarListesiniYenile();
        if (!odalar.isEmpty()) {
            odaListesi.setSelectedIndex(0);
        }
        ustBilgiyiGuncelle();
        logEkle("Sistem başlatıldı. Hoş geldiniz, " + aktifKullanici.getKullaniciAdi()
                + " (" + aktifKullanici.getRol() + ").");
    }

    private void varsayilanEviKur() {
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
        } catch (GecersizDegerException e) {
            hataGoster("Kurulum Hatası", e.getMessage());
        }
    }

    private void arayuzuKur() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 650);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- ÜST PANEL (Başlık, Kullanıcı, Toplam Tüketim) ---
        JPanel ustPanel = new JPanel(new BorderLayout(10, 5));
        ustPanel.setBorder(new EmptyBorder(10, 12, 6, 12));
        ustPanel.setBackground(new Color(30, 41, 59));

        JLabel baslik = new JLabel("AKILLI EV SİSTEMİ");
        baslik.setForeground(Color.WHITE);
        baslik.setFont(new Font("SansSerif", Font.BOLD, 18));

        kullaniciLabel.setForeground(new Color(148, 163, 184));
        kullaniciLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel solUst = new JPanel(new GridLayout(2, 1));
        solUst.setOpaque(false);
        solUst.add(baslik);
        solUst.add(kullaniciLabel);

        toplamTuketimLabel.setForeground(new Color(74, 222, 128));
        toplamTuketimLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton kullaniciDegistirBtn = new JButton("Kullanıcı Değiştir");
        kullaniciDegistirBtn.addActionListener(e -> {
            User yeni = kullaniciGirisiDialog(false);
            if (yeni != null) {
                aktifKullanici = yeni;
                ustBilgiyiGuncelle();
                logEkle("Aktif kullanıcı değiştirildi: " + aktifKullanici.getKullaniciAdi()
                        + " [" + aktifKullanici.getRol() + "]");
            }
        });

        JPanel sagUst = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        sagUst.setOpaque(false);
        sagUst.add(toplamTuketimLabel);
        sagUst.add(kullaniciDegistirBtn);

        ustPanel.add(solUst, BorderLayout.WEST);
        ustPanel.add(sagUst, BorderLayout.EAST);
        add(ustPanel, BorderLayout.NORTH);

        // --- SOL PANEL (Odalar Listesi) ---
        JPanel solPanel = new JPanel(new BorderLayout(6, 6));
        solPanel.setBorder(new TitledBorder("Odalar"));
        solPanel.setPreferredSize(new Dimension(220, 0));

        odaListesi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        odaListesi.setFont(new Font("SansSerif", Font.PLAIN, 14));
        odaListesi.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seciliOdaEkraniniYenile();
            }
        });

        JButton odaEkleBtn = new JButton("+ Yeni Oda Ekle (Admin)");
        odaEkleBtn.addActionListener(e -> yeniOdaEkleIslem());

        solPanel.add(new JScrollPane(odaListesi), BorderLayout.CENTER);
        solPanel.add(odaEkleBtn, BorderLayout.SOUTH);

        // --- ORTA PANEL (Sensör + Cihazlar + Cihaz Kontrolleri) ---
        JPanel ortaPanel = new JPanel(new BorderLayout(8, 8));

        // Sensör & Otomasyon Kartı
        JPanel sensorPanel = new JPanel(new BorderLayout(6, 6));
        sensorPanel.setBorder(new TitledBorder("Oda Sensörü & Otomasyon (RoomSensor)"));
        sensorDurumLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel sensorKontrolSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        sensorKontrolSatiri.add(new JLabel("Yeni Sıcaklık (°C):"));
        sensorKontrolSatiri.add(sicaklikAlani);
        sensorKontrolSatiri.add(hareketKutusu);
        JButton sensorGuncelleBtn = new JButton("Sensörü Güncelle & Otomasyonu Tetikle");
        sensorGuncelleBtn.addActionListener(e -> sensorGuncelleIslem());
        sensorKontrolSatiri.add(sensorGuncelleBtn);

        sensorPanel.add(sensorDurumLabel, BorderLayout.NORTH);
        sensorPanel.add(sensorKontrolSatiri, BorderLayout.CENTER);

        // Cihaz Listesi
        JPanel cihazPanel = new JPanel(new BorderLayout(6, 6));
        cihazPanel.setBorder(new TitledBorder("Odadaki Akıllı Cihazlar"));
        cihazListesi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cihazListesi.setFont(new Font("Monospaced", Font.PLAIN, 13));
        cihazPanel.add(new JScrollPane(cihazListesi), BorderLayout.CENTER);

        // Cihaz Butonları
        JPanel cihazButonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton acBtn = new JButton("Aç");
        JButton sureliAcBtn = new JButton("Süreli Aç");
        JButton kapatBtn = new JButton("Kapat");
        JButton ayarlaBtn = new JButton("Cihaz Ayarları");
        JButton cihazEkleBtn = new JButton("+ Cihaz Ekle (Admin)");
        JButton cihazSilBtn = new JButton("Sil (Admin)");

        acBtn.addActionListener(e -> cihazAcIslem(false));
        sureliAcBtn.addActionListener(e -> cihazAcIslem(true));
        kapatBtn.addActionListener(e -> cihazKapatIslem());
        ayarlaBtn.addActionListener(e -> cihazAyarlaIslem());
        cihazEkleBtn.addActionListener(e -> cihazEkleIslem());
        cihazSilBtn.addActionListener(e -> cihazSilIslem());

        cihazButonPanel.add(acBtn);
        cihazButonPanel.add(sureliAcBtn);
        cihazButonPanel.add(kapatBtn);
        cihazButonPanel.add(ayarlaBtn);
        cihazButonPanel.add(cihazEkleBtn);
        cihazButonPanel.add(cihazSilBtn);
        cihazPanel.add(cihazButonPanel, BorderLayout.SOUTH);

        ortaPanel.add(sensorPanel, BorderLayout.NORTH);
        ortaPanel.add(cihazPanel, BorderLayout.CENTER);

        // Sol + Orta birleşimi
        JPanel anaIcerik = new JPanel(new BorderLayout(10, 10));
        anaIcerik.setBorder(new EmptyBorder(0, 10, 0, 10));
        anaIcerik.add(solPanel, BorderLayout.WEST);
        anaIcerik.add(ortaPanel, BorderLayout.CENTER);
        add(anaIcerik, BorderLayout.CENTER);

        // --- ALT PANEL (Hazır Senaryolar + Canlı Log) ---
        JPanel altPanel = new JPanel(new BorderLayout(6, 6));
        altPanel.setBorder(new EmptyBorder(0, 10, 10, 10));

        JPanel senaryoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        senaryoPanel.setBorder(new TitledBorder("Hazır Senaryolar & Enerji Simülasyonu"));

        JButton geceModuBtn = new JButton("Gece Modu (Admin)");
        JButton tasarrufBtn = new JButton("Tasarruf Modu");
        JButton tumunuKapatBtn = new JButton("Tüm Cihazları Kapat (Admin)");
        JButton enerjiBtn = new JButton("Enerji Simülasyonu");

        geceModuBtn.addActionListener(e -> geceModuIslem());
        tasarrufBtn.addActionListener(e -> tasarrufModuIslem());
        tumunuKapatBtn.addActionListener(e -> tumCihazlariKapatIslem());
        enerjiBtn.addActionListener(e -> enerjiSimulasyonuIslem());

        senaryoPanel.add(geceModuBtn);
        senaryoPanel.add(tasarrufBtn);
        senaryoPanel.add(tumunuKapatBtn);
        senaryoPanel.add(enerjiBtn);

        logAlani.setEditable(false);
        logAlani.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logAlani);
        logScroll.setBorder(new TitledBorder("İşlem Kayıtları"));

        altPanel.add(senaryoPanel, BorderLayout.NORTH);
        altPanel.add(logScroll, BorderLayout.CENTER);
        add(altPanel, BorderLayout.SOUTH);
    }

    // =========================================================================
    // KULLANICI İŞLEMLERİ
    // =========================================================================

    private User kullaniciGirisiDialog(boolean zorunlu) {
        JTextField adAlani = new JTextField("Yasin");
        JComboBox<String> rolSecimi = new JComboBox<>(new String[]{"Admin", "Misafir"});

        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("Kullanıcı Adı:"));
        panel.add(adAlani);
        panel.add(new JLabel("Rol:"));
        panel.add(rolSecimi);

        while (true) {
            int sonuc = JOptionPane.showConfirmDialog(
                    this, panel, "Kullanıcı Girişi",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );
            if (sonuc != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                String ad = adAlani.getText().trim();
                if (ad.isEmpty()) {
                    throw new GecersizDegerException("Kullanıcı adı boş bırakılamaz!");
                }
                String rol = (String) rolSecimi.getSelectedItem();
                User.rolDogrula(rol);
                return new User(ad, rol);
            } catch (GecersizDegerException e) {
                hataGoster("Geçersiz Giriş", e.getMessage());
                if (!zorunlu) return null;
            }
        }
    }

    private void yeniOdaEkleIslem() {
        try {
            aktifKullanici.yetkiKontrolEt("Yeni Oda Ekleme");
            String odaAdi = JOptionPane.showInputDialog(this, "Yeni oda adı:", "Oda Ekle", JOptionPane.PLAIN_MESSAGE);
            if (odaAdi == null) return;
            odaAdi = odaAdi.trim();
            if (odaAdi.isEmpty()) {
                throw new GecersizDegerException("Oda adı boş olamaz!");
            }
            for (Room r : odalar) {
                if (r.getOdaAdi().equalsIgnoreCase(odaAdi)) {
                    throw new GecersizDegerException("'" + odaAdi + "' isimli oda zaten mevcut!");
                }
            }
            Room yeni = new Room(odaAdi);
            odalar.add(yeni);
            odalarListesiniYenile();
            odaListesi.setSelectedIndex(odalar.size() - 1);
            logEkle("Yeni oda eklendi: " + yeni.getOdaAdi() + " (Toplam: " + Room.getToplamOdaSayisi() + ")");
        } catch (YetkisizIslemException | GecersizDegerException e) {
            hataGoster("İşlem Engellendi", e.getMessage());
        }
    }

    private void sensorGuncelleIslem() {
        Room oda = seciliOdayiGetir();
        if (oda == null) return;
        try {
            double sicaklik = Double.parseDouble(sicaklikAlani.getText().trim().replace(',', '.'));
            boolean hareket = hareketKutusu.isSelected();
            oda.getSensor().veriOku(sicaklik, hareket);
            seciliOdaEkraniniYenile();
            ustBilgiyiGuncelle();
            logEkle("[" + oda.getOdaAdi() + "] Sensör güncellendi -> "
                    + sicaklik + " °C, Hareket: " + (hareket ? "Var" : "Yok") + " (Otomasyon tetiklendi).");
        } catch (NumberFormatException e) {
            hataGoster("Hatalı Giriş", "Lütfen geçerli bir sayısal sıcaklık değeri girin.");
        }
    }

    private void cihazAcIslem(boolean sureli) {
        SmartDevice cihaz = seciliCihaziGetir();
        if (cihaz == null) return;
        try {
            if (sureli) {
                String girdi = JOptionPane.showInputDialog(this, "Kaç dakika açık kalsın?", "30");
                if (girdi == null) return;
                int dk = Integer.parseInt(girdi.trim());
                if (dk <= 0) throw new GecersizDegerException("Süre 0'dan büyük olmalıdır!");
                cihaz.ac(dk);
                logEkle(cihaz.getCihazAdi() + " " + dk + " dakika süreyle açıldı.");
            } else {
                cihaz.ac();
                logEkle(cihaz.getCihazAdi() + " açıldı.");
            }
            seciliOdaEkraniniYenile();
            ustBilgiyiGuncelle();
        } catch (NumberFormatException e) {
            hataGoster("Hatalı Giriş", "Lütfen geçerli bir tam sayı girin.");
        } catch (GecersizDegerException e) {
            hataGoster("Geçersiz Değer", e.getMessage());
        }
    }

    private void cihazKapatIslem() {
        SmartDevice cihaz = seciliCihaziGetir();
        if (cihaz == null) return;
        try {
            if (cihaz instanceof SecurityCamera) {
                ((SecurityCamera) cihaz).kapat(aktifKullanici);
            } else {
                cihaz.kapat();
            }
            logEkle(cihaz.getCihazAdi() + " kapatıldı.");
            seciliOdaEkraniniYenile();
            ustBilgiyiGuncelle();
        } catch (YetkisizIslemException e) {
            hataGoster("Yetki Hatası", e.getMessage());
            logEkle("[YETKİ HATASI] " + e.getMessage());
        }
    }

    private void cihazAyarlaIslem() {
        SmartDevice cihaz = seciliCihaziGetir();
        if (cihaz == null) return;

        try {
            if (cihaz instanceof SmartLight) {
                SmartLight lamba = (SmartLight) cihaz;
                JTextField pAlani = new JTextField(String.valueOf(lamba.getParlaklik()));
                JTextField rAlani = new JTextField(lamba.getRenk());
                JPanel p = new JPanel(new GridLayout(2, 2, 6, 6));
                p.add(new JLabel("Parlaklık (0-100):"));
                p.add(pAlani);
                p.add(new JLabel("Renk:"));
                p.add(rAlani);

                if (JOptionPane.showConfirmDialog(this, p, lamba.getCihazAdi() + " Ayarları",
                        JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    int yeniParlaklik = Integer.parseInt(pAlani.getText().trim());
                    lamba.parlaklikAyarla(yeniParlaklik, rAlani.getText().trim());
                    logEkle(lamba.getCihazAdi() + " güncellendi -> %" + lamba.getParlaklik() + ", " + lamba.getRenk());
                }
            } else if (cihaz instanceof Thermostat) {
                Thermostat t = (Thermostat) cihaz;
                JTextField sAlani = new JTextField(String.valueOf(t.getSicaklik()));
                JComboBox<String> modKutusu = new JComboBox<>(new String[]{"standart", "eko"});
                JPanel p = new JPanel(new GridLayout(2, 2, 6, 6));
                p.add(new JLabel("Sıcaklık (10-35 °C):"));
                p.add(sAlani);
                p.add(new JLabel("Mod:"));
                p.add(modKutusu);

                if (JOptionPane.showConfirmDialog(this, p, t.getCihazAdi() + " Ayarları",
                        JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    double derece = Double.parseDouble(sAlani.getText().trim().replace(',', '.'));
                    String mod = (String) modKutusu.getSelectedItem();
                    t.sicaklikAyarla(derece, mod);
                    logEkle(t.getCihazAdi() + " -> " + mod + " modunda " + t.getSicaklik() + " °C olarak ayarlandı.");
                }
            } else if (cihaz instanceof SecurityCamera) {
                SecurityCamera cam = (SecurityCamera) cihaz;
                Object[] secenekler = {"Kayıt Başlat", "Kayıt Durdur (Admin)", "İptal"};
                int sec = JOptionPane.showOptionDialog(this,
                        "Mevcut durum: " + (cam.isKayitYapiliyorMu() ? "Kayıt Yapılıyor" : "Kayıt Yok"),
                        cam.getCihazAdi() + " Kontrolü",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, secenekler, secenekler[0]);
                if (sec == 0) {
                    if (!cam.isAcikMi()) {
                        hataGoster("Uyarı", "Kamera kapalı! Kayıt başlatmadan önce kamerayı açın.");
                    } else {
                        cam.kayitBaslat();
                        logEkle(cam.getCihazAdi() + " kayda başladı.");
                    }
                } else if (sec == 1) {
                    aktifKullanici.yetkiKontrolEt("Kamera Kaydını Durdurma");
                    cam.kayitDurdur();
                    logEkle(cam.getCihazAdi() + " kaydı durdurdu.");
                }
            }
            seciliOdaEkraniniYenile();
            ustBilgiyiGuncelle();
        } catch (NumberFormatException e) {
            hataGoster("Hatalı Giriş", "Lütfen geçerli bir sayısal değer girin.");
        } catch (GecersizDegerException | YetkisizIslemException e) {
            hataGoster("İşlem Hatası", e.getMessage());
            logEkle("[HATA] " + e.getMessage());
        }
    }

    private void cihazEkleIslem() {
        Room oda = seciliOdayiGetir();
        if (oda == null) return;
        try {
            aktifKullanici.yetkiKontrolEt("Cihaz Ekleme");
            JComboBox<String> turKutusu = new JComboBox<>(new String[]{"SmartLight", "Thermostat", "SecurityCamera"});
            JTextField adAlani = new JTextField();
            JTextField wattAlani = new JTextField("15");
            JTextField ekstraAlani = new JTextField("50");

            JPanel p = new JPanel(new GridLayout(4, 2, 6, 6));
            p.add(new JLabel("Cihaz Türü:"));
            p.add(turKutusu);
            p.add(new JLabel("Cihaz Adı:"));
            p.add(adAlani);
            p.add(new JLabel("Watt:"));
            p.add(wattAlani);
            p.add(new JLabel("Parlaklık / Sıcaklık:"));
            p.add(ekstraAlani);

            if (JOptionPane.showConfirmDialog(this, p, oda.getOdaAdi() + " - Cihaz Ekle",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }

            String tur = (String) turKutusu.getSelectedItem();
            String ad = adAlani.getText().trim();
            if (ad.isEmpty()) throw new GecersizDegerException("Cihaz adı boş olamaz!");
            double watt = Double.parseDouble(wattAlani.getText().trim().replace(',', '.'));
            if (watt < 0) throw new GecersizDegerException("Watt değeri negatif olamaz!");

            if ("SmartLight".equals(tur)) {
                int parlaklik = Integer.parseInt(ekstraAlani.getText().trim());
                oda.cihazEkle(new SmartLight(ad, watt, parlaklik, "Beyaz"));
            } else if ("Thermostat".equals(tur)) {
                double sicaklik = Double.parseDouble(ekstraAlani.getText().trim().replace(',', '.'));
                oda.cihazEkle(new Thermostat(ad, watt, sicaklik));
            } else {
                oda.cihazEkle(new SecurityCamera(ad, watt));
            }

            odalarListesiniYenile();
            seciliOdaEkraniniYenile();
            logEkle("[" + oda.getOdaAdi() + "] Yeni cihaz eklendi: " + ad + " (" + tur + ")");
        } catch (NumberFormatException e) {
            hataGoster("Hatalı Giriş", "Lütfen sayısal alanlara geçerli değer girin.");
        } catch (YetkisizIslemException | GecersizDegerException e) {
            hataGoster("İşlem Engellendi", e.getMessage());
        }
    }

    private void cihazSilIslem() {
        Room oda = seciliOdayiGetir();
        SmartDevice cihaz = seciliCihaziGetir();
        if (oda == null || cihaz == null) return;
        try {
            aktifKullanici.yetkiKontrolEt("Cihaz Silme");
            String ad = cihaz.getCihazAdi();
            oda.cihazSil(ad);
            odalarListesiniYenile();
            seciliOdaEkraniniYenile();
            ustBilgiyiGuncelle();
            logEkle("[" + oda.getOdaAdi() + "] Cihaz silindi: " + ad);
        } catch (YetkisizIslemException e) {
            hataGoster("Yetki Hatası", e.getMessage());
        }
    }

    private void geceModuIslem() {
        try {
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
            seciliOdaEkraniniYenile();
            ustBilgiyiGuncelle();
            logEkle("Gece Modu aktif edildi: Işıklar kapatıldı, tüm kameralar kayda geçti.");
        } catch (YetkisizIslemException e) {
            hataGoster("Yetki Hatası", e.getMessage());
        }
    }

    private void tasarrufModuIslem() {
        try {
            int sayac = 0;
            for (Room oda : odalar) {
                for (SmartDevice cihaz : oda.getCihazlar()) {
                    if (cihaz instanceof Thermostat && cihaz.isAcikMi()) {
                        ((Thermostat) cihaz).sicaklikAyarla(20.0, "eko");
                        sayac++;
                    }
                }
            }
            seciliOdaEkraniniYenile();
            ustBilgiyiGuncelle();
            if (sayac == 0) {
                JOptionPane.showMessageDialog(this, "Evde şu an açık termostat bulunmuyor.", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
            } else {
                logEkle("Tasarruf Modu uygulandı: " + sayac + " açık termostat 18.0 °C (eko) oldu.");
            }
        } catch (GecersizDegerException e) {
            hataGoster("Hata", e.getMessage());
        }
    }

    private void tumCihazlariKapatIslem() {
        try {
            aktifKullanici.yetkiKontrolEt("Tüm Cihazları Kapatma");
            for (Room oda : odalar) {
                oda.tumCihazlariKapat();
            }
            seciliOdaEkraniniYenile();
            ustBilgiyiGuncelle();
            logEkle("Evdeki tüm cihazlar kapatıldı.");
        } catch (YetkisizIslemException e) {
            hataGoster("Yetki Hatası", e.getMessage());
        }
    }

    private void enerjiSimulasyonuIslem() {
        String girdi = JOptionPane.showInputDialog(this, "Kaç saatlik tüketim hesaplansın?", "4");
        if (girdi == null) return;
        try {
            int saat = Integer.parseInt(girdi.trim());
            if (saat <= 0) throw new GecersizDegerException("Saat değeri 0'dan büyük olmalıdır!");

            StringBuilder rapor = new StringBuilder(saat + " Saatlik Enerji Tüketim Raporu:\n\n");
            double toplamWh = 0.0;
            for (Room oda : odalar) {
                double odaWh = 0.0;
                for (SmartDevice c : oda.getCihazlar()) {
                    odaWh += c.tuketimHesapla(saat);
                }
                toplamWh += odaWh;
                rapor.append(String.format("• %-15s : %.2f Wh%n", oda.getOdaAdi(), odaWh));
            }
            rapor.append(String.format("%nTOPLAM: %.2f Wh (%.3f kWh)", toplamWh, toplamWh / 1000.0));
            JOptionPane.showMessageDialog(this, rapor.toString(), "Enerji Simülasyonu", JOptionPane.INFORMATION_MESSAGE);
            logEkle(saat + " saatlik enerji simülasyonu hesaplandı: " + String.format("%.2f Wh", toplamWh));
        } catch (NumberFormatException e) {
            hataGoster("Hatalı Giriş", "Lütfen geçerli bir tam sayı girin.");
        } catch (GecersizDegerException e) {
            hataGoster("Geçersiz Değer", e.getMessage());
        }
    }

    // =========================================================================
    // ARAYÜZ GÜNCELLEME YARDIMCILARI
    // =========================================================================

    private void odalarListesiniYenile() {
        int secili = odaListesi.getSelectedIndex();
        odaListeModeli.clear();
        for (Room oda : odalar) {
            odaListeModeli.addElement(oda.getOdaAdi() + " (" + oda.getCihazlar().size() + " cihaz)");
        }
        if (secili >= 0 && secili < odalar.size()) {
            odaListesi.setSelectedIndex(secili);
        }
    }

    private void seciliOdaEkraniniYenile() {
        Room oda = seciliOdayiGetir();
        cihazListeModeli.clear();
        if (oda == null) {
            sensorDurumLabel.setText("Sensör verisi için bir oda seçin.");
            return;
        }
        Room.RoomSensor s = oda.getSensor();
        sensorDurumLabel.setText(String.format(
                "%s Sensörü  |  Sıcaklık: %.1f °C  |  Hareket: %s  |  Oda Tüketimi: %.2f W",
                oda.getOdaAdi(), s.getAnlikSicaklik(), (s.isHareketVarMi() ? "VAR" : "YOK"), oda.toplamTuketimHesapla()
        ));
        sicaklikAlani.setText(String.valueOf(s.getAnlikSicaklik()));
        hareketKutusu.setSelected(s.isHareketVarMi());

        for (SmartDevice cihaz : oda.getCihazlar()) {
            cihazListeModeli.addElement(cihaz.toString());
        }
    }

    private void ustBilgiyiGuncelle() {
        kullaniciLabel.setText("Aktif Kullanıcı: " + aktifKullanici.getKullaniciAdi()
                + "  [" + aktifKullanici.getRol() + "]");
        double toplam = 0.0;
        for (Room oda : odalar) {
            toplam += oda.toplamTuketimHesapla();
        }
        toplamTuketimLabel.setText(String.format("Anlık Tüketim: %.2f W", toplam));
    }

    private Room seciliOdayiGetir() {
        int idx = odaListesi.getSelectedIndex();
        if (idx < 0 || idx >= odalar.size()) {
            JOptionPane.showMessageDialog(this, "Lütfen önce soldan bir oda seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return odalar.get(idx);
    }

    private SmartDevice seciliCihaziGetir() {
        Room oda = seciliOdayiGetir();
        if (oda == null) return null;
        int idx = cihazListesi.getSelectedIndex();
        if (idx < 0 || idx >= oda.getCihazlar().size()) {
            JOptionPane.showMessageDialog(this, "Lütfen listeden bir cihaz seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return oda.getCihazlar().get(idx);
    }

    private void logEkle(String mesaj) {
        logAlani.append("• " + mesaj + "\n");
        logAlani.setCaretPosition(logAlani.getDocument().getLength());
    }

    private void hataGoster(String baslik, String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, baslik, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new SmartHomeGUI().setVisible(true));
    }
}
