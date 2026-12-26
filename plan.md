# Botaniq — Bitki Hayatta Kalma Simülatörü (OOP Final Projesi)

## 1. Proje Özeti ve Amacı

**Botaniq**, kullanıcının seçtiği bir bitkiyi gerçek zamanlı olarak hayatta tutmaya çalıştığı, konsol tabanlı bir hayatta kalma (survival) oyunudur. 

Her bitkinin hayatta kalmak için ihtiyaç duyduğu **farklı bir kritik etkeni** ve kullanıcının bu etkene müdahale etmek için kullandığı **farklı bir aracı** vardır. Zaman ilerledikçe bitkinin kritik değeri daha hızlı düşmeye başlar. Kullanıcı zamanında müdahale ettikçe puan kazanır, gecikirse bitki sağlık ve puan kaybeder. Bitki öldüğünde oyun biter; toplam yaşam süresi ve final puanı ekrana basılır.

## 2. Bitkiler, Kritik Etkenler ve Araçlar

| Bitki (Alt Sınıf) | Kritik Etken | Kullanıcının Aracı | Oynanış ve Zorluk Karakteri |
| :--- | :--- | :--- | :--- |
| **`Kaktus`** | Su Seviyesi (Kuraklık) | Su Hortumu | Yavaş kurur (`-4` birim/sn), ancak su `%20` altına inerse canı hızlı düşer. Müdahalede `+25` su kazanır. |
| **`Orkide`** | Ortam Sıcaklığı (Soğuma) | Isıtıcı | Orta hızda soğur (`-6` birim/sn). Sıcaklık `%30` altına inerse sağlık kaybeder. Müdahalede `+20` sıcaklık kazanır. |
| **`Aycicegi`** | Güneş Işığı (Karanlık) | UV Lamba | Hızlı kararır (`-8` birim/sn), en yüksek refleks gerektirir. Müdahalede `+22` ışık kazanır. |

## 3. Kullanılan OOP Prensipleri ve Mimari Karşılıkları

| OOP Prensibi | Projedeki Karşılığı | Açıklama ve Videoda Kanıt Noktası |
| :--- | :--- | :--- |
| **Abstraction (Soyutlama)** | `Bitki` (Abstract Class) | Doğrudan `new Bitki()` üretilemez. Ortak verileri tutar; zamanın etkisi (`zamanIlerlet`) ve araç kullanımı (`mudahaleEt`) alt sınıflara bırakılır. |
| **Inheritance (Kalıtım)** | `Kaktus`, `Orkide`, `Aycicegi` | Tüm bitkiler `ad`, `saglik`, `kritikDeger`, `etkenAdi`, `aracAdi` alanlarını `Bitki` sınıfından miras alır. |
| **Encapsulation (Kapsülleme)** | `private` alanlar ve kontrollü Setter'lar | `saglik` ve `kritikDeger` değişkenlerinin `0`'ın altına düşmesi veya `100`'ün üstüne çıkması setter metotlarıyla engellenir. |
| **Polymorphism (Çok Biçimlilik)** | `zamanIlerlet()` ve `mudahaleEt()` | `OyunMotoru`, kullanıcının hangi bitkiyi seçtiğini `if-else` ile kontrol etmez; tek bir `Bitki` referansı üzerinden bu metotları çağırır. |
| **Interface (Arayüz)** | `HayattaKalabilir` | Oyundaki her bitkinin zamana tepki vermesini, müdahale kabul etmesini ve yaşam durumunu bildirmesini zorunlu kılar. |
| **Composition (Bileşim)** | `OyunMotoru` -> `Bitki` | Oyun motoru içinde aktif bir `Bitki` nesnesi barındırır (*Has-A* ilişkisi). |

## 4. Sınıf Diyagramı (UML Taslağı)

```text
+------------------------------------------+
|  <<interface>>                           |
|  HayattaKalabilir                        |
+------------------------------------------+
| + zamanIlerlet(hizCarpani: double): void |
| + mudahaleEt(): void                     |
| + yasiyorMu(): boolean                   |
+------------------------------------------+
                     ^
                     | implements
+------------------------------------------+
|  <<abstract>>                            |
|  Bitki                                   |
+------------------------------------------+
| - ad: String                             |
| - saglik: int                            |
| - kritikDeger: double                    |
| - etkenAdi: String                       |
| - aracAdi: String                        |
+------------------------------------------+
| + durumGetir(): String                   |
| + yasiyorMu(): boolean                   |
| + {abstract} zamanIlerlet(double): void  |
| + {abstract} mudahaleEt(): void          |
| + Getter / Setter Metotları              |
+------------------------------------------+
        ^             ^             ^
        |             |             | extends
  +----------+  +----------+  +----------+
  |  Kaktus  |  |  Orkide  |  | Aycicegi |
  +----------+  +----------+  +----------+

+------------------------------------------+
|  OyunMotoru                              |
+------------------------------------------+
| - secilenBitki: Bitki                    |
| - gecenSure: int                         |
| - puan: int                              |
| - hizCarpani: double                     |
| - oyunDevamEdiyor: boolean               |
+------------------------------------------+
| + oyunuBaslat(): void                    |
| - zamanlayiciyiCalistir(): void          |
| - oyunSonuEkraniGoster(): void           |
+------------------------------------------+
```

## 5. Dosya ve Sınıf Detayları (Toplam 7 Dosya)

### 5.1. `HayattaKalabilir.java` (Interface)
* `void zamanIlerlet(double hizCarpani);`
* `void mudahaleEt();`
* `boolean yasiyorMu();`

### 5.2. `Bitki.java` (Abstract Class)
`HayattaKalabilir` arayüzünü uygular (`implements`).
* **Alanlar (`private`):**
  * `String ad`
  * `int saglik` *(Başlangıç: `100`)*
  * `double kritikDeger` *(Başlangıç: `100.0`)*
  * `String etkenAdi` *(Örn: `"Su Seviyesi"`)*
  * `String aracAdi` *(Örn: `"Su Hortumu"`)*
* **Encapsulation Kuralları:**
  * `setSaglik(int saglik)`: Değer `< 0` ise `0`, `> 100` ise `100` olarak sınırlar.
  * `setKritikDeger(double deger)`: Değer `< 0` ise `0`, `> 100` ise `100` olarak sınırlar.
* **Somut Metotlar:**
  * `@Override public boolean yasiyorMu()`: `return this.saglik > 0;`
  * `public String durumGetir()`: Konsolda her saniye güncellenecek tek satırlık özet bilgiyi döndürür.
    * *Örnek:* `[Kaktüs] Sağlık: %85 | Su Seviyesi: %32.0 | Araç: Su Hortumu`
* **Soyut Metotlar:**
  * `@Override public abstract void zamanIlerlet(double hizCarpani);`
  * `@Override public abstract void mudahaleEt();`

### 5.3. `Kaktus.java`, `Orkide.java`, `Aycicegi.java` (Alt Sınıflar)
Her biri `Bitki` sınıfından kalıtım alır (`extends Bitki`).
* **Constructor:** `super(...)` ile bitkinin adını, etken adını ve araç adını üst sınıfa gönderir.
* **`zamanIlerlet(double hizCarpani)`:**
  * `kritikDeger` değerini bitkiye özel düşüş hızı $\times$ `hizCarpani` kadar azaltır.
  * Eğer `kritikDeger` kritik eşiğin altındaysa (örn. `< 25`), `saglik` değerini azaltır.
* **`mudahaleEt()`:**
  * Bitkiye özel artış miktarını `kritikDeger` üzerine ekler ve konsola aracın kullanıldığını yazar *(Örn: ">>> Su Hortumu kullanıldı! Su seviyesi arttı.")*.

### 5.4. `OyunMotoru.java` (Yönetim ve Oyun Döngüsü)
* **Alanlar (`private`):**
  * `Bitki secilenBitki`
  * `int gecenSure` *(Saniye)*
  * `int puan`
  * `double hizCarpani` *(Başlangıç: `1.0`)*
  * `volatile boolean oyunDevamEdiyor` *(Thread'ler arası güvenli durum paylaşımı için)*
* **Çalışma Mantığı (2 Thread Yapısı):**
  1. **Zamanlayıcı Thread'i:**
     * `while (oyunDevamEdiyor)` döngüsünde her `1000 ms` (1 saniye) bekler (`Thread.sleep(1000)`).
     * `gecenSure++` yapar. Her 5 saniyede bir `hizCarpani += 0.25` yaparak oyunu hızlandırır.
     * `secilenBitki.zamanIlerlet(hizCarpani)` çağırır.
     * Bitkinin kritik değeri güvenli aralıktaysa `puan += 10`, tehlike sınırındaysa `puan = Math.max(0, puan - 5)` uygular.
     * `secilenBitki.durumGetir()` ve güncel puan/hız bilgisini konsola basar.
     * `!secilenBitki.yasiyorMu()` olduğunda `oyunDevamEdiyor = false` yapar ve `oyunSonuEkraniGoster()` metodunu çağırır.
  2. **Kullanıcı Kontrolü (Ana Thread):**
     * `Scanner` ile kullanıcıdan `Enter` tuşunu bekler.
     * Kullanıcı her `Enter` bastığında (oyun devam ediyorsa) `secilenBitki.mudahaleEt()` metodunu tetikler.
* **`oyunSonuEkraniGoster()`:**
  * Bitkinin öldüğünü bildirir; **Seçilen Bitki**, **Hayatta Kalma Süresi (sn)** ve **Toplam Puan** bilgilerini özet tablo olarak ekrana basar.

### 5.5. `Main.java` (Giriş ve Seçim Menüsü)
1. Kullanıcıya 3 bitkiyi ve özelliklerini listeleyen bir menü sunar (`1: Kaktüs`, `2: Orkide`, `3: Ayçiçeği`).
2. Kullanıcının seçimine göre ilgili alt sınıf nesnesini üretip `Bitki secilen` referansına atar.
3. `OyunMotoru` nesnesini oluşturup `oyunuBaslat()` metodunu çağırır.

## 6. Kodlama Sırası (Adım Adım Plan)

1. **Adım 1:** `HayattaKalabilir` interface'ini oluştur.
2. **Adım 2:** `Bitki` abstract sınıfını ve `0-100` arası sınırlandırma yapan encapsulation setter'larını yaz.
3. **Adım 3:** `Kaktus`, `Orkide` ve `Aycicegi` sınıflarını oluşturup kendi düşüş ve müdahale formüllerini override et.
4. **Adım 4:** `OyunMotoru` sınıfında zamanlayıcı thread'ini, hızlanma mekaniğini ve `Scanner` ile `Enter` kontrolünü kur.
5. **Adım 5:** `Main` sınıfında seçim menüsünü yap ve oyunu çalıştırıp hızlanma/ölüm senaryosunu test et.

## 7. Video Kayıt Akışı (Önerilen 3 Dakikalık Plan)

* **00:00 - 00:30 | Proje Tanıtımı:** Oyunun amacını ve 7 dosyadan oluşan proje yapısını göster.
* **00:30 - 01:10 | Abstraction & Encapsulation:** `Bitki` sınıfını aç; `abstract` metotları ve `setSaglik` / `setKritikDeger` içindeki `0-100` korumasını anlat.
* **01:10 - 01:50 | Inheritance & Polymorphism:** Alt sınıfların farklı düşüş hızlarını ve `OyunMotoru` içinde `if-else` olmadan çalışan `secilenBitki.mudahaleEt()` çağrısını göster.
* **01:50 - 03:00 | Canlı Oynanış:** `Main` sınıfını çalıştır; bir bitki seç, birkaç kez `Enter` ile müdahale edip puan topla, ardından hız arttıkça bilerek müdahale etmeyip bitkinin ölmesini ve final skor ekranını göster.