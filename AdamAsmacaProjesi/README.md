# Adam Asmaca 

Bu proje Java Swing ile hazırlanmış Adam Asmaca oyunudur.

## Özellikler

- Şifre belirleme ve şifre kontrol sistemi
- 3 hatalı şifre denemesinde programı kapatma
- Her giriş ve şifre denemesini log.txt dosyasına yazma
- JMenuBar menüsü
- JTabbedPane ile Oyun Oynama, Eski Skorlar ve Loglar sekmeleri
- Rastgele kelime seçimi
- Harf sayısı kadar dinamik JLabel oluşturma
- Harf tahmini ve kelime tahmini
- 11 yanlış tahmine göre resim değiştirme
- Saniye bazlı süre sayacı
- Oyun sonucu, süre, tarih ve kelime bilgisini oyunlar.txt dosyasına kaydetme
- Eski skorları ve logları JTable ile görüntüleme
- Şifre ile skor/log temizleme

## Dosya Yapısı

Program PDF şartına uygun olarak şu klasörleri kullanır:

```text
C:\P2Oyun\Resimler
C:\P2Oyun\TXTDosyalar
```

Teslim paketinde de aynı dosya yapısı vardır:

```text
Odev_2321032041_Perfect_v9
├── AdamAsmacaProjesi
└── P2Oyun
    ├── Resimler
    └── TXTDosyalar
```

Resimler sadece `P2Oyun/Resimler` klasöründe tutulur. Kodun içine veya src klasörüne resim gömülmemiştir.

Program çalışırken teslim paketindeki `P2Oyun/Resimler` içeriğini `C:\P2Oyun\Resimler` klasörüne kopyalar. Böylece eski/yanlış resimler kalmış olsa bile doğru 11 adam asmaca resmi kullanılır.

## Kelime Dosyası

`kelimeler.txt` içinde 30 adet, en az 6 harfli, Türkçe karakter içermeyen Türkçe kelime vardır.
