/**
 * Oyundaki bitkilerin zamanla değişimini, kullanıcı müdahalesine tepkisini
 * ve hayatta kalma durumunu standartlaştıran arayüz.
 */
public interface HayattaKalabilir {

    /**
     * Geçen zamana ve zorluk hız çarpanına göre bitkinin durumunu günceller.
     *
     * @param hizCarpani mevcut zaman hız çarpanı
     */
    void zamanIlerlet(double hizCarpani);

    /**
     * Bitkiye özgü bakım aracıyla müdahale ederek kritik etken seviyesini artırır.
     */
    void mudahaleEt();

    /**
     * Bitkinin halen hayatta olup olmadığını bildirir.
     *
     * @return sağlık 0'dan büyükse {@code true}, aksi halde {@code false}
     */
    boolean yasiyorMu();
}
