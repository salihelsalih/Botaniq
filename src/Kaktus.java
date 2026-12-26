import java.util.Locale;

/**
 * Kuraklığa dayanıklı ancak su seviyesi %20'nin altına düştüğünde kuruyan,
 * %90'ın üzerine çıktığında ise fazla sudan kökleri çürüyen Kaktüs bitkisini temsil eder.
 */
public class Kaktus extends Bitki {

    private static final double DUSUS_HIZI = 4.0;
    private static final double ALT_TEHLIKE_ESIGI = 20.0;
    private static final double UST_TEHLIKE_ESIGI = 90.0;
    private static final int ALT_SAGLIK_KAYBI = 15;
    private static final int UST_SAGLIK_KAYBI = 15;
    private static final double MUDAHALE_ARTISI = 25.0;

    /**
     * Kaktüs nesnesini varsayılan etken ("Su Seviyesi") ve araç ("Su Hortumu") ile oluşturur.
     */
    public Kaktus() {
        super("Kaktüs", "Su Seviyesi", "Su Hortumu");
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
        return "SUSUZ!";
    }

    @Override
    public String getUstTehlikeMesaji() {
        return "FAZLA SU!";
    }

    @Override
    public String getAltOlumSebebi() {
        return "Susuzluktan kurudu (Düşük Su Seviyesi)";
    }

    @Override
    public String getUstOlumSebebi() {
        return "Fazla sudan kökleri çürüdü (Aşırı Sulama)";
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
                ">>> ~~ %s ~~ %s arttı: %s %%%.1f%n",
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
            return "      .   .\n"
                 + "     x     x\n"
                 + "   \\  _____  /\n"
                 + "    \\       /\n"
                 + "   __\\_____/__\n"
                 + "  |____RIP____|";
        }
        if (ustTehlikedeMi()) {
            return "     ~  ~  ~\n"
                 + "     | o_o |\n"
                 + "   ~ |  ~  | ~  (!) FAZLA SU!\n"
                 + "  | || | | || |\n"
                 + "  | ||_| |_|| |\n"
                 + "   \\___   ___/\n"
                 + "   ~ |  |  | ~\n"
                 + "  ~__|__|__|__~\n"
                 + "  |___________|";
        }
        if (altTehlikedeMi()) {
            return "      .   .\n"
                 + "     | ~ ~ |\n"
                 + "   . |  _  | .\n"
                 + "  | || | | || |\n"
                 + "  | ||_| |_|| |  (!) SUSUZ!\n"
                 + "   \\___   ___/\n"
                 + "     |  |  |\n"
                 + "   __|__|__|__\n"
                 + "  |___________|";
        }
        return "      _   _\n"
             + "     | |_| |\n"
             + "   _ |  _  | _\n"
             + "  | || | | || |\n"
             + "  | ||_| |_|| |\n"
             + "   \\___   ___/\n"
             + "     |  |  |\n"
             + "   __|__|__|__\n"
             + "  |___________|";
    }
}
