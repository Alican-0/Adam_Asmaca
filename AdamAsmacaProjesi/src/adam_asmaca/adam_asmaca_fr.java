package adam_asmaca;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Adam Asmaca oyunu.
 * Odevde istenen dosyalar sabit olarak C:\\P2Oyun altinda kullanilir.
 * Hoca sadece C:\\P2Oyun\\TXTDosyalar icindeki txt dosyalarini degistirerek test edebilir.
 */
public class adam_asmaca_fr extends JFrame {

    // PDF sartina uygun sabit dosya yollari - kod icinde baska yere bagli degildir.
    private static final String ANA_KLASOR = "C:\\P2Oyun";
    private static final String RESIMLER_KLASORU = ANA_KLASOR + "\\Resimler";
    private static final String TXT_KLASORU = ANA_KLASOR + "\\TXTDosyalar";
    private static final String KELIMELER_DOSYASI = TXT_KLASORU + "\\kelimeler.txt";
    private static final String LOG_DOSYASI = TXT_KLASORU + "\\log.txt";
    private static final String OYUNLAR_DOSYASI = TXT_KLASORU + "\\oyunlar.txt";
    private static final String SIFRE_DOSYASI = TXT_KLASORU + "\\sifre.txt";

    private static final DateTimeFormatter TARIH_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final Random random = new Random();
    private final List<JLabel> harfKutulari = new ArrayList<>();
    private final Set<String> denenmisHarfler = new HashSet<>();

    private JTabbedPane tabbedPane;
    private JPanel kelimePanel;
    private JPanel harfButonPanel;
    private JLabel lblResim;
    private JLabel lblSure;
    private JLabel lblHata;
    private JLabel lblDurum;
    private JLabel lblDenenenHarfler;
    private JTextField txtHarfTahmin;
    private JTextField txtKelimeTahmin;
    private JTable tblSkorlar;
    private JTable tblLoglar;

    private String secilenKelime = "";
    private int hataSayisi = 0;
    private int sureSaniye = 0;
    private boolean oyunAktif = false;
    private Timer sureTimer;

    public adam_asmaca_fr() {
        try {
            hazirliklariYap();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Dosya hazirliklari yapilamadi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }

        boolean girisBasarili = sifreKontrolEkrani();
        if (!girisBasarili) {
            System.exit(0);
        }

        initComponents();
        setLocationRelativeTo(null);
        yeniOyunBaslat();
        skorTablosunuYukle();
        logTablosunuYukle();
    }

    private static void hazirliklariYap() throws IOException {
        Files.createDirectories(Paths.get(RESIMLER_KLASORU));
        Files.createDirectories(Paths.get(TXT_KLASORU));
        dosyaYoksaOlustur(KELIMELER_DOSYASI);
        dosyaYoksaOlustur(LOG_DOSYASI);
        dosyaYoksaOlustur(OYUNLAR_DOSYASI);
        dosyaYoksaOlustur(SIFRE_DOSYASI);
        varsayilanKelimeleriYaz();
        resimDosyalariniHazirla();
    }

    private static void dosyaYoksaOlustur(String dosya) throws IOException {
        Path path = Paths.get(dosya);
        if (!Files.exists(path)) {
            Files.createFile(path);
        }
    }

    private static void varsayilanKelimeleriYaz() throws IOException {
        Path path = Paths.get(KELIMELER_DOSYASI);
        List<String> mevcut = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (!mevcut.isEmpty()) {
            return;
        }

        List<String> varsayilan = new ArrayList<>();
        varsayilan.add("bilgisayar");
        varsayilan.add("program");
        varsayilan.add("klavye");
        varsayilan.add("telefon");
        varsayilan.add("kitaplik");
        varsayilan.add("ogrenci");
        varsayilan.add("sandvic");
        varsayilan.add("kahraman");
        varsayilan.add("macera");
        varsayilan.add("gezegen");
        varsayilan.add("yildirim");
        varsayilan.add("denizci");
        varsayilan.add("fabrika");
        varsayilan.add("kalemlik");
        varsayilan.add("pencere");
        varsayilan.add("ucurtma");
        varsayilan.add("hastane");
        varsayilan.add("arkadas");
        varsayilan.add("cikolata");
        varsayilan.add("muhendis");
        varsayilan.add("otomobil");
        varsayilan.add("kutuphane");
        varsayilan.add("baharat");
        varsayilan.add("semsiye");
        varsayilan.add("anahtar");
        varsayilan.add("yazilim");
        varsayilan.add("sandalye");
        varsayilan.add("televizyon");
        varsayilan.add("ayakkabi");
        varsayilan.add("portakal");
        Files.write(path, varsayilan, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static void resimDosyalariniHazirla() throws IOException {
        // Resimler PDF sartina uygun olarak sadece P2Oyun\Resimler klasorunde tutulur.
        // Program acilirken teslim paketindeki P2Oyun\Resimler klasorunden C:\P2Oyun\Resimler klasorune kopyalanir.
        Path kaynakKlasor = paketIcindenResimKlasoruBul();
        if (kaynakKlasor != null) {
            for (int i = 1; i <= 11; i++) {
                Path kaynak = kaynakKlasor.resolve(i + ".jpg");
                Path hedef = Paths.get(RESIMLER_KLASORU + "\\" + i + ".jpg");
                if (Files.exists(kaynak)) {
                    try {
                        if (Files.exists(hedef) && Files.isSameFile(kaynak, hedef)) {
                            continue;
                        }
                    } catch (IOException ignored) {
                    }
                    Files.copy(kaynak, hedef, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static Path paketIcindenResimKlasoruBul() {
        Path calismaKlasoru = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        Path[] olasiKlasorler = new Path[]{
            calismaKlasoru.resolve("P2Oyun").resolve("Resimler"),
            calismaKlasoru.resolve("..").resolve("P2Oyun").resolve("Resimler").normalize(),
            calismaKlasoru.resolve("..").resolve("..").resolve("P2Oyun").resolve("Resimler").normalize(),
            Paths.get("P2Oyun").resolve("Resimler").toAbsolutePath()
        };
        for (Path klasor : olasiKlasorler) {
            if (Files.isDirectory(klasor) && Files.exists(klasor.resolve("1.jpg")) && Files.exists(klasor.resolve("11.jpg"))) {
                return klasor;
            }
        }
        return null;
    }

    private boolean sifreKontrolEkrani() {
        try {
            List<String> satirlar = Files.readAllLines(Paths.get(SIFRE_DOSYASI), StandardCharsets.UTF_8);
            String kayitliSifre = satirlar.isEmpty() ? "" : satirlar.get(0).trim();

            if (kayitliSifre.isEmpty()) {
                String yeniSifre = JOptionPane.showInputDialog(null, "Ilk kullanim icin bir sifre belirleyin:", "Sifre Belirle", JOptionPane.QUESTION_MESSAGE);
                if (yeniSifre == null || yeniSifre.trim().isEmpty()) {
                    logYaz("Sifre belirleme iptal edildi");
                    return false;
                }
                Files.write(Paths.get(SIFRE_DOSYASI), yeniSifre.trim().getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING);
                logYaz("Yeni sifre belirlendi");
                kayitliSifre = yeniSifre.trim();
            }

            for (int hak = 1; hak <= 3; hak++) {
                String girilen = JOptionPane.showInputDialog(null, "Sifreyi girin (Hak: " + (4 - hak) + "):", "Sifre Kontrol", JOptionPane.QUESTION_MESSAGE);
                if (girilen == null) {
                    logYaz("Sifre ekrani kapatildi");
                    return false;
                }
                if (girilen.equals(kayitliSifre)) {
                    logYaz("Basarili giris yapildi");
                    return true;
                }
                logYaz("Hatali sifre denemesi " + hak);
                JOptionPane.showMessageDialog(null, "Sifre hatali!", "Uyari", JOptionPane.WARNING_MESSAGE);
            }
            logYaz("3 hatali deneme nedeniyle program sonlandirildi");
            JOptionPane.showMessageDialog(null, "3 kez hatali sifre girildi. Program kapanacak.", "Giris Basarisiz", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Sifre dosyasi okunamadi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void initComponents() {
        setTitle("Adam Asmaca - P2 Oyun");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 660));
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(241, 245, 249));

        JMenuBar menuBar = new JMenuBar();
        JMenu oyunMenu = new JMenu("Oyun");
        JMenuItem mnuYeni = new JMenuItem("Oyuna Basla / Yeniden Baslat");
        JMenuItem mnuCikis = new JMenuItem("Cikis");
        mnuYeni.addActionListener(e -> yeniOyunBaslat());
        mnuCikis.addActionListener(e -> System.exit(0));
        oyunMenu.add(mnuYeni);
        oyunMenu.addSeparator();
        oyunMenu.add(mnuCikis);

        JMenu gorunumMenu = new JMenu("Gorunum");
        JMenuItem mnuAcik = new JMenuItem("Acik Tema");
        JMenuItem mnuKoyu = new JMenuItem("Koyu Tema");
        mnuAcik.addActionListener(e -> temaUygula(false));
        mnuKoyu.addActionListener(e -> temaUygula(true));
        gorunumMenu.add(mnuAcik);
        gorunumMenu.add(mnuKoyu);

        menuBar.add(oyunMenu);
        menuBar.add(gorunumMenu);
        setJMenuBar(menuBar);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Oyun Oynama", oyunPaneliOlustur());
        tabbedPane.addTab("Eski Skorlar", skorPaneliOlustur());
        tabbedPane.addTab("Loglar", logPaneliOlustur());
        add(tabbedPane, BorderLayout.CENTER);

        pack();
    }

    private JPanel oyunPaneliOlustur() {
        JPanel ana = new JPanel(new BorderLayout(15, 15));
        ana.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        ana.setBackground(new Color(241, 245, 249));

        JPanel ustKart = kartPaneli();
        ustKart.setLayout(new BorderLayout(10, 10));
        JLabel baslik = new JLabel("Adam Asmaca Oyunu", SwingConstants.CENTER);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 26));
        baslik.setForeground(new Color(15, 23, 42));
        lblDurum = new JLabel("Oyuna baslandi. Harf veya kelime tahmini yapabilirsiniz.", SwingConstants.CENTER);
        lblDurum.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ustKart.add(baslik, BorderLayout.NORTH);
        ustKart.add(lblDurum, BorderLayout.SOUTH);
        ana.add(ustKart, BorderLayout.NORTH);

        JPanel orta = new JPanel(new GridLayout(1, 2, 15, 15));
        orta.setOpaque(false);

        JPanel solKart = kartPaneli();
        solKart.setLayout(new BorderLayout(10, 10));
        kelimePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        kelimePanel.setOpaque(false);
        solKart.add(kelimePanel, BorderLayout.NORTH);

        JPanel tahminPanel = new JPanel(new GridLayout(4, 1, 8, 8));
        tahminPanel.setOpaque(false);
        txtHarfTahmin = new JTextField();
        txtKelimeTahmin = new JTextField();
        JButton btnHarf = modernButon("Harf Tahmin Et");
        JButton btnKelime = modernButon("Kelime Tahmin Et");
        btnHarf.addActionListener(e -> harfTahminEt());
        btnKelime.addActionListener(e -> kelimeTahminEt());
        txtHarfTahmin.addActionListener(e -> harfTahminEt());
        txtKelimeTahmin.addActionListener(e -> kelimeTahminEt());
        tahminPanel.add(etiketliAlan("Harf Tahmini", txtHarfTahmin));
        tahminPanel.add(btnHarf);
        tahminPanel.add(etiketliAlan("Kelime Tahmini", txtKelimeTahmin));
        tahminPanel.add(btnKelime);
        solKart.add(tahminPanel, BorderLayout.CENTER);

        harfButonPanel = new JPanel(new GridLayout(3, 8, 6, 6));
        harfButonPanel.setOpaque(false);
        solKart.add(harfButonPanel, BorderLayout.SOUTH);

        JPanel sagKart = kartPaneli();
        sagKart.setLayout(new BorderLayout(10, 10));
        lblResim = new JLabel("Resim", SwingConstants.CENTER);
        lblResim.setPreferredSize(new Dimension(390, 300));
        lblResim.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        sagKart.add(lblResim, BorderLayout.CENTER);

        JPanel bilgiPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        bilgiPanel.setOpaque(false);
        lblSure = bilgiEtiketi("Sure: 0 saniye");
        lblHata = bilgiEtiketi("Yanlis: 0 / 11");
        lblDenenenHarfler = bilgiEtiketi("Denenen harfler: -");
        JButton btnYeniden = modernButon("Yeni Oyun");
        btnYeniden.addActionListener(e -> yeniOyunBaslat());
        bilgiPanel.add(lblSure);
        bilgiPanel.add(lblHata);
        bilgiPanel.add(lblDenenenHarfler);
        bilgiPanel.add(btnYeniden);
        sagKart.add(bilgiPanel, BorderLayout.SOUTH);

        orta.add(solKart);
        orta.add(sagKart);
        ana.add(orta, BorderLayout.CENTER);
        return ana;
    }

    private JPanel skorPaneliOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.setBackground(new Color(241, 245, 249));
        tblSkorlar = tabloOlustur(new String[]{"Tarih", "Sure", "Sonuc", "Kelime"});
        panel.add(new JScrollPane(tblSkorlar), BorderLayout.CENTER);
        JButton btnTemizle = modernButon("Skorlari Temizle");
        btnTemizle.addActionListener(e -> dosyaTemizleSifreli(OYUNLAR_DOSYASI, "skor"));
        panel.add(btnTemizle, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel logPaneliOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.setBackground(new Color(241, 245, 249));
        tblLoglar = tabloOlustur(new String[]{"Tarih", "Etiket / Islem"});
        panel.add(new JScrollPane(tblLoglar), BorderLayout.CENTER);
        JButton btnTemizle = modernButon("Loglari Temizle");
        btnTemizle.addActionListener(e -> dosyaTemizleSifreli(LOG_DOSYASI, "log"));
        panel.add(btnTemizle, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel kartPaneli() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        return p;
    }

    private JPanel etiketliAlan(String etiket, JTextField alan) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setOpaque(false);
        JLabel lbl = new JLabel(etiket);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        alan.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        alan.setForeground(new Color(15, 23, 42));
        alan.setCaretColor(new Color(15, 23, 42));
        alan.setBackground(Color.WHITE);
        p.add(lbl, BorderLayout.NORTH);
        p.add(alan, BorderLayout.CENTER);
        return p;
    }

    private JButton modernButon(String yazi) {
        JButton b = new JButton(yazi);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(219, 234, 254));
        b.setForeground(new Color(15, 23, 42));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(37, 99, 235), 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setDisabledIcon(null);
        b.setEnabled(true);
        return b;
    }

    private JLabel bilgiEtiketi(String yazi) {
        JLabel lbl = new JLabel(yazi);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(30, 41, 59));
        return lbl;
    }

    private JTable tabloOlustur(String[] kolonlar) {
        JTable tablo = new JTable(new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tablo.setRowHeight(28);
        tablo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        ((DefaultTableCellRenderer) tablo.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        return tablo;
    }

    private void yeniOyunBaslat() {
        try {
            List<String> kelimeler = kelimeleriOku();
            secilenKelime = kelimeler.get(random.nextInt(kelimeler.size())).toLowerCase();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Kelime yuklenemedi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        hataSayisi = 0;
        sureSaniye = 0;
        oyunAktif = true;
        denenmisHarfler.clear();
        harfKutulari.clear();
        txtHarfTahmin.setText("");
        txtKelimeTahmin.setText("");
        lblDurum.setText("Yeni oyun basladi. Bol sans!");
        lblHata.setText("Yanlis: 0 / 11");
        lblDenenenHarfler.setText("Denenen harfler: -");
        resmiGuncelle();

        kelimePanel.removeAll();
        kelimePanel.setLayout(new GridLayout(1, secilenKelime.length(), 6, 6));
        int kutuYaziBoyutu = secilenKelime.length() > 9 ? 19 : 24;
        for (int i = 0; i < secilenKelime.length(); i++) {
            JLabel lbl = new JLabel("*", SwingConstants.CENTER);
            lbl.setMinimumSize(new Dimension(28, 42));
            lbl.setPreferredSize(new Dimension(38, 42));
            lbl.setOpaque(true);
            lbl.setBackground(new Color(226, 232, 240));
            lbl.setForeground(new Color(15, 23, 42));
            lbl.setBorder(BorderFactory.createLineBorder(new Color(100, 116, 139), 1));
            lbl.setFont(new Font("Segoe UI", Font.BOLD, kutuYaziBoyutu));
            harfKutulari.add(lbl);
            kelimePanel.add(lbl);
        }
        kelimePanel.revalidate();
        kelimePanel.repaint();

        harfButonlariniOlustur();
        timerBaslat();
    }

    private List<String> kelimeleriOku() throws IOException {
        List<String> tumSatirlar = Files.readAllLines(Paths.get(KELIMELER_DOSYASI), StandardCharsets.UTF_8);
        List<String> uygun = new ArrayList<>();
        for (String satir : tumSatirlar) {
            String k = satir.trim().toLowerCase();
            if (k.length() >= 6 && k.matches("[a-z]+")) {
                uygun.add(k);
            }
        }
        if (uygun.isEmpty()) {
            throw new IOException("kelimeler.txt icinde en az 6 harfli uygun kelime yok.");
        }
        return uygun;
    }

    private void harfButonlariniOlustur() {
        harfButonPanel.removeAll();
        String alfabe = "abcdefghijklmnoprstuvyz";
        for (int i = 0; i < alfabe.length(); i++) {
            String harf = String.valueOf(alfabe.charAt(i));
            JButton btn = modernButon(harf.toUpperCase());
            btn.addActionListener((ActionEvent e) -> {
                txtHarfTahmin.setText(harf);
                btn.setEnabled(false);
                harfTahminEt();
            });
            harfButonPanel.add(btn);
        }
        for (int i = alfabe.length(); i < 24; i++) {
            harfButonPanel.add(Box.createGlue());
        }
        harfButonPanel.revalidate();
        harfButonPanel.repaint();
    }

    private void harfTahminEt() {
        if (!oyunAktif) {
            return;
        }
        String harf = txtHarfTahmin.getText().trim().toLowerCase();
        txtHarfTahmin.setText("");
        if (harf.length() != 1 || !harf.matches("[a-z]")) {
            JOptionPane.showMessageDialog(this, "Lutfen sadece bir harf girin. Turkce karakter kullanmayin.", "Uyari", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (denenmisHarfler.contains(harf)) {
            JOptionPane.showMessageDialog(this, "Bu harfi daha once denediniz.", "Uyari", JOptionPane.WARNING_MESSAGE);
            return;
        }
        denenmisHarfler.add(harf);
        lblDenenenHarfler.setText("Denenen harfler: " + String.join(", ", denenmisHarfler));

        boolean bulundu = false;
        for (int i = 0; i < secilenKelime.length(); i++) {
            if (String.valueOf(secilenKelime.charAt(i)).equals(harf)) {
                harfKutulari.get(i).setText(harf.toUpperCase());
                harfKutulari.get(i).setBackground(new Color(187, 247, 208));
                bulundu = true;
            }
        }

        if (bulundu) {
            lblDurum.setText("Dogru harf: " + harf.toUpperCase());
            if (tumHarflerAcildi()) {
                oyunuBitir(true);
            }
        } else {
            hataArttir("Yanlis harf tahmini: " + harf.toUpperCase());
        }
    }

    private void kelimeTahminEt() {
        if (!oyunAktif) {
            return;
        }
        String tahmin = txtKelimeTahmin.getText().trim().toLowerCase();
        txtKelimeTahmin.setText("");
        if (tahmin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kelime tahmini bos olamaz.", "Uyari", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (tahmin.equals(secilenKelime)) {
            for (int i = 0; i < secilenKelime.length(); i++) {
                harfKutulari.get(i).setText(String.valueOf(secilenKelime.charAt(i)).toUpperCase());
                harfKutulari.get(i).setBackground(new Color(187, 247, 208));
            }
            oyunuBitir(true);
        } else {
            hataArttir("Yanlis kelime tahmini: " + tahmin);
        }
    }

    private void hataArttir(String mesaj) {
        hataSayisi++;
        lblHata.setText("Yanlis: " + hataSayisi + " / 11");
        lblDurum.setText(mesaj);
        resmiGuncelle();
        if (hataSayisi >= 11) {
            oyunuBitir(false);
        }
    }

    private void resmiGuncelle() {
        int resimNo = hataSayisi <= 0 ? 1 : Math.min(hataSayisi, 11);
        Path resimYolu = Paths.get(RESIMLER_KLASORU + "\\" + resimNo + ".jpg");
        if (!Files.exists(resimYolu)) {
            lblResim.setIcon(null);
            lblResim.setText("Resim bulunamadi: " + resimNo + ".jpg");
            return;
        }
        ImageIcon orijinal = new ImageIcon(resimYolu.toString());
        lblResim.setIcon(new ImageIcon(orijinal.getImage().getScaledInstance(390, 300, java.awt.Image.SCALE_SMOOTH)));
        lblResim.setText("");
    }

    private boolean tumHarflerAcildi() {
        for (JLabel lbl : harfKutulari) {
            if ("*".equals(lbl.getText())) {
                return false;
            }
        }
        return true;
    }

    private void timerBaslat() {
        if (sureTimer != null) {
            sureTimer.stop();
        }
        lblSure.setText("Sure: 0 saniye");
        sureTimer = new Timer(1000, e -> {
            if (oyunAktif) {
                sureSaniye++;
                lblSure.setText("Sure: " + sureSaniye + " saniye");
            }
        });
        sureTimer.start();
    }

    private void oyunuBitir(boolean kazandi) {
        oyunAktif = false;
        if (sureTimer != null) {
            sureTimer.stop();
        }
        String sonuc = kazandi ? "Kazandi" : "Kaybetti";
        lblDurum.setText(sonuc + "! Kelime: " + secilenKelime);
        oyunKaydiYaz(sonuc);
        skorTablosunuYukle();
        JOptionPane.showMessageDialog(this, sonuc + "! Kelime: " + secilenKelime + "\nSure: " + sureSaniye + " saniye", "Oyun Bitti", JOptionPane.INFORMATION_MESSAGE);
    }

    private void oyunKaydiYaz(String sonuc) {
        String satir = simdi() + ";" + sureSaniye + " saniye;" + sonuc + ";" + secilenKelime;
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(OYUNLAR_DOSYASI), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            bw.write(satir);
            bw.newLine();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Oyun kaydi yazilamadi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void logYaz(String islem) {
        String satir = simdi() + ";" + islem;
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(LOG_DOSYASI), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            bw.write(satir);
            bw.newLine();
        } catch (IOException ignored) {
        }
    }

    private static String simdi() {
        return LocalDateTime.now().format(TARIH_FORMAT);
    }

    private void skorTablosunuYukle() {
        DefaultTableModel model = (DefaultTableModel) tblSkorlar.getModel();
        model.setRowCount(0);
        try {
            List<String> satirlar = Files.readAllLines(Paths.get(OYUNLAR_DOSYASI), StandardCharsets.UTF_8);
            for (String satir : satirlar) {
                String[] p = satir.split(";", -1);
                if (p.length >= 4) {
                    model.addRow(new Object[]{p[0], p[1], p[2], p[3]});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Skorlar okunamadi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logTablosunuYukle() {
        DefaultTableModel model = (DefaultTableModel) tblLoglar.getModel();
        model.setRowCount(0);
        try {
            List<String> satirlar = Files.readAllLines(Paths.get(LOG_DOSYASI), StandardCharsets.UTF_8);
            for (String satir : satirlar) {
                String[] p = satir.split(";", 2);
                if (p.length == 2) {
                    model.addRow(new Object[]{p[0], p[1]});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Loglar okunamadi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void dosyaTemizleSifreli(String dosya, String tur) {
        try {
            List<String> satirlar = Files.readAllLines(Paths.get(SIFRE_DOSYASI), StandardCharsets.UTF_8);
            String sifre = satirlar.isEmpty() ? "" : satirlar.get(0).trim();
            String girilen = JOptionPane.showInputDialog(this, tur + " dosyasini temizlemek icin sifre girin:", "Sifre Gerekli", JOptionPane.QUESTION_MESSAGE);
            if (girilen != null && girilen.equals(sifre)) {
                Files.write(Paths.get(dosya), new byte[0], StandardOpenOption.TRUNCATE_EXISTING);
                logYaz(tur + " dosyasi temizlendi");
                skorTablosunuYukle();
                logTablosunuYukle();
                JOptionPane.showMessageDialog(this, "Dosya temizlendi.");
            } else if (girilen != null) {
                logYaz(tur + " temizleme icin hatali sifre girildi");
                JOptionPane.showMessageDialog(this, "Sifre hatali.", "Uyari", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Dosya temizlenemedi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void temaUygula(boolean koyu) {
        Color arka = koyu ? new Color(15, 23, 42) : new Color(241, 245, 249);
        Color kart = koyu ? new Color(30, 41, 59) : Color.WHITE;
        Color yazi = koyu ? Color.WHITE : new Color(15, 23, 42);
        getContentPane().setBackground(arka);
        temaGez(getContentPane(), arka, kart, yazi);
        repaint();
    }

    private void temaGez(Component c, Color arka, Color kart, Color yazi) {
        if (c instanceof JPanel) {
            JPanel p = (JPanel) c;
            if (p.getBorder() != null) {
                p.setBackground(kart);
            } else {
                p.setBackground(arka);
            }
        }
        if (c instanceof JLabel) {
            c.setForeground(yazi);
        }
        if (c instanceof java.awt.Container) {
            for (Component alt : ((java.awt.Container) c).getComponents()) {
                temaGez(alt, arka, kart, yazi);
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Button.disabledText", new Color(15, 23, 42));
        SwingUtilities.invokeLater(() -> new adam_asmaca_fr().setVisible(true));
    }
}
