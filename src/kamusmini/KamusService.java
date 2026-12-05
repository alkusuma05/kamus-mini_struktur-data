package kamusmini;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Kelas layanan (service) yang menangani proses pencarian terjemahan
 * menggunakan HashMap beserta normalisasi input, validasi exception,
 * pengambilan kata acak, dan pemfilteran seluruh kosakata.
 */
public class KamusService {

    private final HashMap<String, String> kamus;
    private final Random random;

    /**
     * Membuat instance KamusService menggunakan data dari KamusData.
     *
     * @param kamusData objek penyedia HashMap kosakata
     */
    public KamusService(KamusData kamusData) {
        if (kamusData == null) {
            throw new IllegalArgumentException("KamusData tidak boleh null.");
        }
        this.kamus = kamusData.getDataKamus();
        this.random = new Random();
    }

    /**
     * Membersihkan spasi berlebih dan mengubah input menjadi huruf kecil
     * agar pencarian di HashMap bersifat case-insensitive.
     *
     * @param inputKata teks mentah dari pengguna
     * @return kata kunci yang telah dinormalisasi
     * @throws IllegalArgumentException jika input null atau kosong
     */
    public String normalisasiKata(String inputKata) {
        if (inputKata == null || inputKata.trim().isEmpty()) {
            throw new IllegalArgumentException("Masukkan kata Bahasa Inggris terlebih dahulu.");
        }
        return inputKata.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /**
     * Mencari terjemahan Bahasa Indonesia dari kata Bahasa Inggris.
     * Pencarian bersifat case-insensitive dan mengabaikan spasi berlebih.
     *
     * @param inputKata kata Bahasa Inggris yang dimasukkan pengguna
     * @return arti kata dalam Bahasa Indonesia
     * @throws IllegalArgumentException jika input kosong atau hanya berisi spasi
     * @throws KataTidakDitemukanException jika hasil HashMap.get(k) bernilai null
     */
    public String cariTerjemahan(String inputKata) throws KataTidakDitemukanException {
        String kataKunci = normalisasiKata(inputKata);

        // Cari terjemahan pada HashMap menggunakan method get(k)
        String terjemahan = kamus.get(kataKunci);

        // Wajib periksa apakah hasil get(k) bernilai null
        if (terjemahan == null) {
            throw new KataTidakDitemukanException("Kata tidak ada di kamus");
        }

        return terjemahan;
    }

    /**
     * Mengambil satu pasangan kosakata secara acak dari HashMap.
     *
     * @return EntriKamus acak berisi kata Inggris dan terjemahan Indonesia
     */
    public EntriKamus ambilKataAcak() {
        List<String> daftarKunci = new ArrayList<>(kamus.keySet());
        if (daftarKunci.isEmpty()) {
            throw new IllegalStateException("Data kamus masih kosong.");
        }
        String kataAcak = daftarKunci.get(random.nextInt(daftarKunci.size()));
        String terjemahan = kamus.get(kataAcak);
        return new EntriKamus(kataAcak, terjemahan);
    }

    /**
     * Mengambil daftar seluruh kosakata dari HashMap (terurut alfabetis)
     * dan memfilternya berdasarkan kata kunci pencarian jika diisi.
     *
     * @param kataFilter teks filter opsional (mencocokkan kata Inggris atau Indonesia)
     * @return daftar EntriKamus yang cocok dan terurut
     */
    public List<EntriKamus> ambilSemuaKosakata(String kataFilter) {
        String filterBersih = (kataFilter == null)
                ? ""
                : kataFilter.trim().toLowerCase(Locale.ROOT);

        List<EntriKamus> hasil = new ArrayList<>();
        for (Map.Entry<String, String> entry : kamus.entrySet()) {
            String inggris = entry.getKey();
            String indonesia = entry.getValue();
            if (filterBersih.isEmpty()
                    || inggris.toLowerCase(Locale.ROOT).contains(filterBersih)
                    || indonesia.toLowerCase(Locale.ROOT).contains(filterBersih)) {
                hasil.add(new EntriKamus(inggris, indonesia));
            }
        }
        hasil.sort(Comparator.comparing(EntriKamus::getKataInggris));
        return hasil;
    }

    /**
     * Mengembalikan jumlah total kosakata yang tersedia di dalam HashMap.
     *
     * @return jumlah entri kosakata
     */
    public int getJumlahKosakata() {
        return kamus.size();
    }
}
