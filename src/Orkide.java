import java.util.Locale;

/**
 * Ortam sıcaklığı %30'un altına düştüğünde üşüyen,
 * %85'in üzerine çıktığında ise aşırı sıcaktan kavrulan Orkide bitkisini temsil eder.
 */
public class Orkide extends Bitki {

    private static final double DUSUS_HIZI = 6.0;
    private static final double ALT_TEHLIKE_ESIGI = 30.0;
    private static final double UST_TEHLIKE_ESIGI = 85.0;
    private static final int ALT_SAGLIK_KAYBI = 10;
    private static final int UST_SAGLIK_KAYBI = 15;
    private static final double MUDAHALE_ARTISI = 20.0;

    /**
     * Orkide nesnesini varsayılan etken ("Ortam Sıcaklığı") ve araç ("Isıtıcı") ile oluşturur.
     */
    public Orkide() {
        super("Orkide", "Ortam Sıcaklığı", "Isıtıcı");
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
        return "SOĞUK!";
    }

    @Override
    public String getUstTehlikeMesaji() {
        return "AŞIRI SICAK!";
    }

    @Override
    public String getAltOlumSebebi() {
        return "Soğuktan dondu (Düşük Ortam Sıcaklığı)";
    }

    @Override
    public String getUstOlumSebebi() {
        return "Aşırı sıcaktan kavruldu (Aşırı Isınma)";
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
                ">>> *~ %s ~* %s arttı: %s %%%.1f%n",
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
            return "       .---.\n"
                 + "      / x x \\\n"
                 + "      \\  ~  /\n"
                 + "    ___\\_|_/___\n"
                 + "   |____RIP____|";
        }
        if (ustTehlikedeMi()) {
            return "      ^ .-. ^\n"
                 + "    .'  (!)  '.  (!) ASIRI SICAK!\n"
                 + "     '.  ^  .'\n"
                 + "      '-.|.-'\n"
                 + "      \\  |  /\n"
                 + "       '-|-'\n"
                 + "     ____|____\n"
                 + "    |_________|";
        }
        if (altTehlikedeMi()) {
            return "      .-'''-.\n"
                 + "    .'  (x)  '.  (!) SOGUK!\n"
                 + "     '.  ~  .'\n"
                 + "      '-.|.-'\n"
                 + "      \\  |  /\n"
                 + "       '-|-'\n"
                 + "     ____|____\n"
                 + "    |_________|";
        }
        return "      .-'''-.\n"
             + "    .'  (*)  '.\n"
             + "    '.  '-'  .'\n"
             + "      '-.|.-'\n"
             + "     \\  \\|/  /\n"
             + "      '--|--'\n"
             + "     ____|____\n"
             + "    |_________|";
    }
}
