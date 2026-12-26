import java.util.Locale;

/**
 * Tüm bitkilerin ortak durum verilerini ve kapsülleme kurallarını barındıran
 * soyut temel sınıf.
 * Doğrudan {@code new Bitki(...)} ile nesne üretilemez; zaman etkisi, müdahale
 * davranışı
 * ve tehlike eşiği alt sınıflar tarafından tanımlanır.
 */
public abstract class Bitki implements HayattaKalabilir {

    private static final int MIN_SAGLIK = 0;
    private static final int MAX_SAGLIK = 100;
    private static final double MIN_KRITIK_DEGER = 0.0;
    private static final double MAX_KRITIK_DEGER = 100.0;
    private static final double BASLANGIC_KRITIK_DEGER = 60.0;

    private String ad;
    private int saglik;
    private double kritikDeger;
    private String etkenAdi;
    private String aracAdi;
    private String olumSebebi;

    /**
     * Yeni bir bitki nesnesini tam sağlık ve güvenli aralıktaki başlangıç etkeniyle
     * başlatır.
     *
     * @param ad       bitki adı
     * @param etkenAdi bitki için kritik çevresel etken adı
     * @param aracAdi  müdahale için kullanılan araç adı
     */
    public Bitki(String ad, String etkenAdi, String aracAdi) {
        this.ad = ad;
        this.etkenAdi = etkenAdi;
        this.aracAdi = aracAdi;
        setSaglik(MAX_SAGLIK);
        setKritikDeger(BASLANGIC_KRITIK_DEGER);
    }

    public String getAd() {
        return ad;
    }

    public int getSaglik() {
        return saglik;
    }

    /**
     * Sağlık değerini 0 ile 100 aralığında sınırlandırarak günceller.
     *
     * @param saglik yeni sağlık değeri
     */
    public void setSaglik(int saglik) {
        if (saglik < MIN_SAGLIK) {
            this.saglik = MIN_SAGLIK;
            return;
        }
        if (saglik > MAX_SAGLIK) {
            this.saglik = MAX_SAGLIK;
            return;
        }
        this.saglik = saglik;
    }

    public double getKritikDeger() {
        return kritikDeger;
    }

    /**
     * Kritik etken değerini 0.0 ile 100.0 aralığında sınırlandırarak günceller.
     *
     * @param deger yeni kritik etken seviyesi
     */
    public void setKritikDeger(double deger) {
        if (deger < MIN_KRITIK_DEGER) {
            this.kritikDeger = MIN_KRITIK_DEGER;
            return;
        }
        if (deger > MAX_KRITIK_DEGER) {
            this.kritikDeger = MAX_KRITIK_DEGER;
            return;
        }
        this.kritikDeger = deger;
    }

    public String getEtkenAdi() {
        return etkenAdi;
    }

    public String getAracAdi() {
        return aracAdi;
    }

    public String getOlumSebebi() {
        return olumSebebi;
    }

    /**
     * Bitkinin sağlığını belirtilen miktarda azaltır ve yaşamı sona ererse ölüm
     * sebebini kaydeder.
     *
     * @param miktar azaltılacak sağlık puanı
     * @param sebep  bu hasar sonucu bitki ölürse kaydedilecek ölüm sebebi
     */
    protected void saglikDusur(int miktar, String sebep) {
        if (miktar <= 0 || !yasiyorMu()) {
            return;
        }
        setSaglik(getSaglik() - miktar);
        if (!yasiyorMu() && this.olumSebebi == null) {
            this.olumSebebi = sebep;
        }
    }

    @Override
    public boolean yasiyorMu() {
        return this.saglik > MIN_SAGLIK;
    }

    /**
     * Kritik değerin alt tehlike eşiğinin altında olup olmadığını kontrol eder.
     *
     * @return kritik değer alt eşiğin altındaysa {@code true}
     */
    public boolean altTehlikedeMi() {
        return this.kritikDeger < getAltTehlikeEsigi();
    }

    /*
     * Kritik değerin üst tehlike eşiğinin üzerinde olup olmadığını kontrol eder.
     *
     * @return kritik değer üst eşiğin üzerindeyse {@code true}
     */
    public boolean ustTehlikedeMi() {
        return this.kritikDeger > getUstTehlikeEsigi();
    }

    /*
     * Kritik değerin güvenli aralığın dışında (alt veya üst tehlike) olup
     * olmadığını kontrol eder.
     *
     * @return kritik değer alt eşiğin altında veya üst eşiğin üzerindeyse {@code
     * true}
     */
    public boolean tehlikedeMi() {
        return altTehlikedeMi() || ustTehlikedeMi();
    }

    /*
     * Yüzdelik değeri 10 karakterlik pure-ASCII ilerleme çubuğuna dönüştürür.
     *
     * @param yuzde 0 ile 100 arasında değer
     * 
     * @return örn. {@code "[########--]"}
     */
    public static String barOlustur(double yuzde) {
        double sinirli = Math.max(0.0, Math.min(100.0, yuzde));
        int dolu = (int) Math.round(sinirli / 10.0);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 10; i++) {
            sb.append(i < dolu ? '#' : '-');
        }
        sb.append(']');
        return sb.toString();
    }

    /**
     * Konsolda her saniye güncellenen ASCII çubuklu tek satırlık bitki durum
     * özetini döndürür.
     *
     * @return biçimlendirilmiş durum satırı
     */
    public String durumGetir() {
        String ozet = String.format(
                Locale.US,
                "[%s] Can:%s %%%d | %s:%s %%%.1f",
                ad, barOlustur(saglik), saglik, etkenAdi, barOlustur(kritikDeger), kritikDeger);
        if (altTehlikedeMi()) {
            return ozet + " [!] " + getAltTehlikeMesaji();
        }
        if (ustTehlikedeMi()) {
            return ozet + " [!] " + getUstTehlikeMesaji();
        }
        return ozet;
    }

    @Override
    public abstract void zamanIlerlet(double hizCarpani);

    @Override
    public abstract void mudahaleEt();

    /**
     * Bitkinin sağlık kaybına uğramaya başladığı alt kritik etken eşiğini döndürür.
     *
     * @return alt tehlike eşiği yüzdesi
     */
    public abstract double getAltTehlikeEsigi();

    /**
     * Bitkinin aşırılık nedeniyle sağlık kaybetmeye başladığı üst kritik etken
     * eşiğini döndürür.
     *
     * @return üst tehlike eşiği yüzdesi
     */
    public abstract double getUstTehlikeEsigi();

    /**
     * Alt eşik ihlalinde gösterilecek kısa tehlike etiketini döndürür.
     *
     * @return alt tehlike mesajı
     */
    public abstract String getAltTehlikeMesaji();

    /**
     * Üst eşik ihlalinde gösterilecek kısa tehlike etiketini döndürür.
     *
     * @return üst tehlike mesajı
     */
    public abstract String getUstTehlikeMesaji();

    /**
     * Alt eşik ihlalinden kaynaklanan ölüm sebebini döndürür.
     *
     * @return alt sınır ölüm açıklaması
     */
    public abstract String getAltOlumSebebi();

    /**
     * Üst eşik ihlalinden (aşırı müdahale) kaynaklanan ölüm sebebini döndürür.
     *
     * @return üst sınır ölüm açıklaması
     */
    public abstract String getUstOlumSebebi();

    /**
     * Bitkinin güncel yaşam ve tehlike durumuna uygun pure-ASCII çizimini döndürür.
     *
     * @return çok satırlı ASCII sanat metni
     */
    public abstract String asciiArtGetir();
}
