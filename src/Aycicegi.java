import java.util.Locale;

/**
 * Güneş ışığı %25'in altına düştüğünde karanlıktan solan,
 * %90'ın üzerine çıktığında ise aşırı UV ışığından yanan Ayçiçeği bitkisini temsil eder.
 */
public class Aycicegi extends Bitki {

    private static final double DUSUS_HIZI = 8.0;
    private static final double ALT_TEHLIKE_ESIGI = 25.0;
    private static final double UST_TEHLIKE_ESIGI = 90.0;
    private static final int ALT_SAGLIK_KAYBI = 12;
    private static final int UST_SAGLIK_KAYBI = 15;
    private static final double MUDAHALE_ARTISI = 22.0;

    /**
     * Ayçiçeği nesnesini varsayılan etken ("Güneş Işığı") ve araç ("UV Lamba") ile oluşturur.
     */
    public Aycicegi() {
        super("Ayçiçeği", "Güneş Işığı", "UV Lamba");
    }

    @Override
    public double getAltTehlikeEsigi() {
        return ALT_TEHLIKE_ESIGI;
    }

    @Override
    public double getUstTehlikeEsigi() {
        return UST_TEHLIKE_ESIGI;
    }

    @Override
    public String getAltTehlikeMesaji() {
        return "KARANLIK!";
    }

    @Override
    public String getUstTehlikeMesaji() {
        return "AŞIRI UV!";
    }

    @Override
    public String getAltOlumSebebi() {
        return "Karanlıktan soldu (Yetersiz Güneş Işığı)";
    }

    @Override
    public String getUstOlumSebebi() {
        return "Aşırı UV ışığından yandı (Güneş Yanığı)";
    }

    @Override
    public void zamanIlerlet(double hizCarpani) {
        setKritikDeger(getKritikDeger() - (DUSUS_HIZI * hizCarpani));
        if (altTehlikedeMi()) {
            saglikDusur(ALT_SAGLIK_KAYBI, getAltOlumSebebi());
        } else if (ustTehlikedeMi()) {
            saglikDusur(UST_SAGLIK_KAYBI, getUstOlumSebebi());
        }
    }

    @Override
    public void mudahaleEt() {
        setKritikDeger(getKritikDeger() + MUDAHALE_ARTISI);
        System.out.printf(
                Locale.US,
                ">>> \\o/ %s \\o/ %s arttı: %s %%%.1f%n",
                getAracAdi(), getEtkenAdi(), barOlustur(getKritikDeger()), getKritikDeger()
        );
        if (ustTehlikedeMi()) {
            saglikDusur(UST_SAGLIK_KAYBI, getUstOlumSebebi());
            System.out.printf(
                    Locale.US,
                    "!!! [AŞIRI MÜDAHALE - %s] %s hasar aldı! Can:%s %%%d%n",
                    getUstTehlikeMesaji(), getAd(), barOlustur(getSaglik()), getSaglik()
            );
        }
    }

    @Override
    public String asciiArtGetir() {
        if (!yasiyorMu()) {
            return "      .---.\n"
                 + "     ( x_x )\n"
                 + "       \\|/\n"
                 + "        |\n"
                 + "     ___|___\n"
                 + "    |__RIP__|";
        }
        if (ustTehlikedeMi()) {
            return "    \\\\\\ | ///\n"
                 + "   '= \\ | / ='\n"
                 + "  == ( >_< ) ==  (!) ASIRI UV!\n"
                 + "   '= / | \\ ='\n"
                 + "    /// | \\\\\\\n"
                 + "        |  _/\n"
                 + "       \\|/\n"
                 + "     ___|___\n"
                 + "    |_______|";
        }
        if (altTehlikedeMi()) {
            return "     .  |  .\n"
                 + "   '. \\ | / .'\n"
                 + "  -- ( o_o ) --  (!) KARANLIK!\n"
                 + "   .' / | \\ '.\n"
                 + "     .  |  .\n"
                 + "        |  _/\n"
                 + "       \\|/\n"
                 + "     ___|___\n"
                 + "    |_______|";
        }
        return "     \\  |  /\n"
             + "   '. \\ | / .'\n"
             + "  -- ( ^_^ ) --\n"
             + "   .' / | \\ '.\n"
             + "     /  |  \\\n"
             + "        |  _/\n"
             + "       \\|/\n"
             + "     ___|___\n"
             + "    |_______|";
    }
}
