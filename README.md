# Botaniq — Bitki Hayatta Kalma Simülatörü

Mehmet Akif Ersoy Üniversitesi — **Nesneye Dayalı Programlama** dersi final projesi.

**Öğrenci:** Salih Alsaleh (2515502201)  
**Bölüm:** Bilişim Sistemleri Mühendisliği  
**Öğretim Üyesi:** Dr. Öğr. Üyesi Nuri KORHAN

## Proje Hakkında

Botaniq, kullanıcının seçtiği bir bitkiyi konsol ortamında gerçek zamanlı olarak hayatta tutmaya çalıştığı Java tabanlı bir simülasyon oyunudur. Her bitkinin kendine özgü bir kritik çevresel etkeni, düşüş hızı, alt/üst tehlike eşikleri ve müdahale aracı bulunur.

## Bitkiler ve Parametreler

| Bitki | Kritik Etken | Düşüş / sn | Güvenli Aralık | Araç (Müdahale) | Can Kaybı (Alt / Üst) |
| :--- | :--- | :---: | :---: | :--- | :--- |
| **Kaktüs** | Su Seviyesi | -4,0 | %20 – %90 | Su Hortumu (+25) | -15 / -15 |
| **Orkide** | Ortam Sıcaklığı | -6,0 | %30 – %85 | Isıtıcı (+20) | -10 / -15 |
| **Ayçiçeği** | Güneş Işığı | -8,0 | %25 – %90 | UV Lamba (+22) | -12 / -15 |

Tüm bitkiler `%100` sağlık ve `%60.0` başlangıç kritik değeri ile başlar. Her 5 saniyede bir hız çarpanı `+0.25x` artar.

## Sınıf Yapısı (`src/`)

- `HayattaKalabilir.java` — `interface` (`zamanIlerlet`, `mudahaleEt`, `yasiyorMu`)
- `Bitki.java` — `abstract class` (ortak alanlar, 0–100 kapsülleme, ASCII çubuğu ve durum özeti)
- `Kaktus.java`, `Orkide.java`, `Aycicegi.java` — `Bitki` alt sınıfları (kalıtım ve çok biçimlilik)
- `OyunMotoru.java` — Bileşim (*Composition*) ve çift iş parçacıklı (*multithreading*) oyun döngüsü
- `Main.java` — Giriş noktası ve seçim menüsü

## Çalıştırma

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

- Müdahale: `Enter`
- Erken çıkış: `q` + `Enter`
