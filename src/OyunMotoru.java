import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/**
 * Seçilen {@link Bitki} nesnesini bileşim (Composition) ilişkisiyle yöneten,
 * zamanlayıcı ve kullanıcı kontrolü olmak üzere 2 thread üzerinden gerçek zamanlı
 * hayatta kalma döngüsünü yürüten oyun motoru.
 */
public class OyunMotoru {

    private static final int TIK_SURESI_MS = 1000;
    private static final int HIZ_ARTIS_ARALIGI_SN = 5;
    private static final double HIZ_ARTIS_MIKTARI = 0.25;
    private static final int GUVENLI_PUAN_ARTISI = 10;
    private static final int TEHLIKE_PUAN_CEZASI = 5;

    private final Bitki secilenBitki;
    private final Scanner scanner;

    private int gecenSure;
    private int puan;
    private double hizCarpani;
    private volatile boolean oyunDevamEdiyor;
    private boolean oyunSonuGosterildi;

    /**
     * Varsayılan {@code System.in} tarayıcısı ile yeni bir oyun motoru oluşturur.
     *
     * @param secilenBitki oyunda yönetilecek bitki
     */
    public OyunMotoru(Bitki secilenBitki) {
        this(secilenBitki, new Scanner(System.in, StandardCharsets.UTF_8));
    }

    /**
     * Dışarıdan paylaşılan bir {@link Scanner} ile yeni bir oyun motoru oluşturur.
     *
     * @param secilenBitki oyunda yönetilecek bitki
     * @param scanner      kullanıcı girdisi okuyacak tarayıcı
     */
    public OyunMotoru(Bitki secilenBitki, Scanner scanner) {
        this.secilenBitki = Objects.requireNonNull(secilenBitki, "Seçilen bitki null olamaz.");
        this.scanner = Objects.requireNonNull(scanner, "Scanner null olamaz.");
        this.hizCarpani = 1.0;
    }

    /**
     * Zamanlayıcı thread'ini başlatır ve ana thread üzerinden kullanıcı müdahalelerini dinler.
     */
    public void oyunuBaslat() {
        oyunDevamEdiyor = true;
        gecenSure = 0;
        puan = 0;
        hizCarpani = 1.0;
        oyunSonuGosterildi = false;

        System.out.println("\n+======================================================================+");
        System.out.println("|                   BOTANİQ HAYATTA KALMA BAŞLADI!                     |");
        System.out.println("+======================================================================+");
        System.out.println(secilenBitki.asciiArtGetir());
        System.out.println("+----------------------------------------------------------------------+");
        System.out.printf(
                Locale.US,
                "Bitki: %s | Kritik Etken: %s | Araç: %s | Güvenli Aralık: %%%.0f - %%%.0f%n",
                secilenBitki.getAd(),
                secilenBitki.getEtkenAdi(),
                secilenBitki.getAracAdi(),
                secilenBitki.getAltTehlikeEsigi(),
                secilenBitki.getUstTehlikeEsigi()
        );
        System.out.println("Kontroller: Müdahale için [ENTER], erken çıkış için [q] + [ENTER]");
        System.out.println("Dikkat: Üst sınırı aşacak kadar fazla müdahale ederseniz bitki zarar görür!");
        System.out.println("------------------------------------------------------------------------");
        System.out.printf(
                Locale.US,
                "[%02d sn] %s | Puan: %d | Hız: %.2fx%n",
                gecenSure, secilenBitki.durumGetir(), puan, hizCarpani
        );

        Thread zamanlayiciThread = new Thread(this::zamanlayiciyiCalistir, "Botaniq-Zamanlayici");
        zamanlayiciThread.start();

        while (oyunDevamEdiyor) {
            if (!scanner.hasNextLine()) {
                break;
            }
            String girdi = scanner.nextLine().trim();
            if (!oyunDevamEdiyor) {
                break;
            }
            if (girdi.equalsIgnoreCase("q")) {
                synchronized (secilenBitki) {
                    oyunDevamEdiyor = false;
                    zamanlayiciThread.interrupt();
                    oyunSonuEkraniGoster();
                }
                break;
            }
            synchronized (secilenBitki) {
                if (oyunDevamEdiyor && secilenBitki.yasiyorMu()) {
                    secilenBitki.mudahaleEt();
                    if (secilenBitki.ustTehlikedeMi() && secilenBitki.yasiyorMu()) {
                        puan = Math.max(0, puan - TEHLIKE_PUAN_CEZASI);
                    }
                    if (!secilenBitki.yasiyorMu()) {
                        oyunDevamEdiyor = false;
                        zamanlayiciThread.interrupt();
                        oyunSonuEkraniGoster();
                        break;
                    }
                }
            }
        }

        try {
            zamanlayiciThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void zamanlayiciyiCalistir() {
        int oncekiDurum = 0; // 0: güvenli, -1: alt tehlike, 1: üst tehlike

        while (oyunDevamEdiyor) {
            try {
                Thread.sleep(TIK_SURESI_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            synchronized (secilenBitki) {
                if (!oyunDevamEdiyor) {
                    break;
                }

                gecenSure++;
                if (gecenSure % HIZ_ARTIS_ARALIGI_SN == 0) {
                    hizCarpani += HIZ_ARTIS_MIKTARI;
                    System.out.printf(
                            Locale.US,
                            ">>> [HIZ ARTIŞI] Zorluk arttı! Yeni hız çarpanı: %.2fx%n",
                            hizCarpani
                    );
                }

                secilenBitki.zamanIlerlet(hizCarpani);

                int yeniDurum = secilenBitki.altTehlikedeMi()
                        ? -1
                        : (secilenBitki.ustTehlikedeMi() ? 1 : 0);

                if (yeniDurum == 0) {
                    puan += GUVENLI_PUAN_ARTISI;
                } else {
                    puan = Math.max(0, puan - TEHLIKE_PUAN_CEZASI);
                }

                System.out.printf(
                        Locale.US,
                        "[%02d sn] %s | Puan: %d | Hız: %.2fx%n",
                        gecenSure, secilenBitki.durumGetir(), puan, hizCarpani
                );

                if (!secilenBitki.yasiyorMu()) {
                    oyunDevamEdiyor = false;
                    oyunSonuEkraniGoster();
                    System.out.println("(Programı kapatmak için Enter tuşuna basın...)");
                    break;
                }

                if (yeniDurum != 0 && yeniDurum != oncekiDurum) {
                    String uyari = (yeniDurum == -1)
                            ? secilenBitki.getAltTehlikeMesaji()
                            : secilenBitki.getUstTehlikeMesaji();
                    System.out.println("!!! [TEHLİKE - " + uyari + "] Güvenli aralık dışında ("
                            + secilenBitki.getAracAdi() + ") !!!");
                    System.out.println(secilenBitki.asciiArtGetir());
                } else if (yeniDurum == 0 && oncekiDurum != 0) {
                    System.out.println(">>> [GÜVENLİ] Bitki güvenli aralığa döndü!");
                }
                oncekiDurum = yeniDurum;
            }
        }
    }

    private void oyunSonuEkraniGoster() {
        if (oyunSonuGosterildi) {
            return;
        }
        oyunSonuGosterildi = true;

        String baslik = secilenBitki.yasiyorMu()
                ? "OYUN KULLANICI TARAFINDAN SONLANDIRILDI"
                : "BİTKİ ÖLDÜ - OYUN BİTTİ!";

        System.out.println("\n+======================================================================+");
        System.out.printf("| %-68s |%n", baslik);
        System.out.println("+======================================================================+");
        System.out.println(secilenBitki.asciiArtGetir());
        System.out.println("+----------------------------------------------------------------------+");
        System.out.printf("| %-21s: %-45s |%n", "Seçilen Bitki", secilenBitki.getAd());
        System.out.printf("| %-21s: %-45s |%n",
                "Kritik Etken / Araç", secilenBitki.getEtkenAdi() + " / " + secilenBitki.getAracAdi());
        if (!secilenBitki.yasiyorMu() && secilenBitki.getOlumSebebi() != null) {
            System.out.printf("| %-21s: %-45s |%n", "Ölüm Sebebi", secilenBitki.getOlumSebebi());
        }
        System.out.printf("| %-21s: %-45s |%n", "Hayatta Kalma Süresi", gecenSure + " saniye");
        System.out.printf(Locale.US, "| %-21s: %-45s |%n",
                "Son Hız Çarpanı", String.format(Locale.US, "%.2fx", hizCarpani));
        System.out.printf("| %-21s: %-45s |%n", "Toplam Puan", puan + " puan");
        System.out.println("+======================================================================+");
    }
}
