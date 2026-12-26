import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Botaniq — Bitki Hayatta Kalma Simülatörü giriş noktası ve bitki seçim menüsü.
 */
public class Main {

    public static void main(String[] args) {
        secimMenusunuYazdir();

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            Bitki secilen = bitkiSec(scanner);
            if (secilen == null) {
                System.out.println("Girdi akışı sonlandı. Program kapatılıyor.");
                return;
            }

            OyunMotoru motor = new OyunMotoru(secilen, scanner);
            motor.oyunuBaslat();
        }
    }

    private static void secimMenusunuYazdir() {
        System.out.println("+======================================================================+");
        System.out.println("|   ____   ___ _____  _    _   _ ___ ___                               |");
        System.out.println("|  | __ ) / _ \\_   _|/ \\  | \\ | |_ _/ _ \\                              |");
        System.out.println("|  |  _ \\| | | || | / _ \\ |  \\| || | | | |                             |");
        System.out.println("|  | |_) | |_| || |/ ___ \\| |\\  || | |_| |                             |");
        System.out.println("|  |____/ \\___/ |_/_/   \\_\\_| \\_|___\\__\\_\\                             |");
        System.out.println("|                                                                      |");
        System.out.printf("| %-68s |%n", "          BİTKİ HAYATTA KALMA SİMÜLATÖRÜ (OOP)");
        System.out.println("+======================================================================+");
        System.out.printf("| %-68s |%n", "Hayatta tutmak istediğiniz bitkiyi seçin:");
        System.out.printf("| %-68s |%n", "[1] Kaktüs   | Su (-4/sn)       | Aralık: %20-%90 | Su Hortumu (+25)");
        System.out.printf("| %-68s |%n", "[2] Orkide   | Sıcaklık (-6/sn) | Aralık: %30-%85 | Isıtıcı (+20)");
        System.out.printf("| %-68s |%n", "[3] Ayçiçeği | Işık (-8/sn)     | Aralık: %25-%90 | UV Lamba (+22)");
        System.out.println("+======================================================================+");
    }

    private static Bitki bitkiSec(Scanner scanner) {
        while (true) {
            System.out.print("Seçiminiz (1-3): ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String secim = scanner.nextLine().trim();
            switch (secim) {
                case "1":
                    return new Kaktus();
                case "2":
                    return new Orkide();
                case "3":
                    return new Aycicegi();
                default:
                    System.out.println("[UYARI] Geçersiz seçim! Lütfen 1, 2 veya 3 girin.");
                    break;
            }
        }
    }
}
