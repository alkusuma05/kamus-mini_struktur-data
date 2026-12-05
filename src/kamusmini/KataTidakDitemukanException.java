package kamusmini;

/**
 * Exception khusus yang dilempar ketika kata yang dicari
 * tidak ditemukan di dalam HashMap kamus (hasil get(k) bernilai null).
 */
public class KataTidakDitemukanException extends Exception {

    /**
     * Membuat exception dengan pesan default sesuai spesifikasi tugas.
     */
    public KataTidakDitemukanException() {
        super("Kata tidak ada di kamus");
    }

    /**
     * Membuat exception dengan pesan khusus.
     *
     * @param message pesan kesalahan yang akan ditampilkan ke pengguna
     */
    public KataTidakDitemukanException(String message) {
        super(message);
    }
}
