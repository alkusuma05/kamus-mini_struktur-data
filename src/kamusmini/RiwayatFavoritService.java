package kamusmini;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

/**
 * Mengelola daftar riwayat pencarian dan daftar kata favorit pengguna
 * selama sesi aplikasi berjalan tanpa memerlukan database eksternal.
 */
public class RiwayatFavoritService {

    private static final int BATAS_RIWAYAT = 50;

    private final List<EntriKamus> daftarRiwayat;
    private final LinkedHashMap<String, EntriKamus> daftarFavorit;

    public RiwayatFavoritService() {
        this.daftarRiwayat = new ArrayList<>();
        this.daftarFavorit = new LinkedHashMap<>();
    }

    /**
     * Menambahkan kata ke urutan paling atas riwayat pencarian.
     * Jika kata yang sama sudah pernah dicari, posisinya dipindah ke teratas.
     */
    public void tambahRiwayat(String kataInggris, String terjemahan) {
        if (kataInggris == null || terjemahan == null) {
            return;
        }
        String kunci = kataInggris.trim().toLowerCase(Locale.ROOT);
        daftarRiwayat.removeIf(item -> item.getKataInggris().equalsIgnoreCase(kunci));
        daftarRiwayat.add(0, new EntriKamus(kunci, terjemahan));

        if (daftarRiwayat.size() > BATAS_RIWAYAT) {
            daftarRiwayat.remove(daftarRiwayat.size() - 1);
        }
    }

    public List<EntriKamus> getDaftarRiwayat() {
        return new ArrayList<>(daftarRiwayat);
    }

    public int getJumlahRiwayat() {
        return daftarRiwayat.size();
    }

    public void hapusSemuaRiwayat() {
        daftarRiwayat.clear();
    }

    /**
     * Menambahkan kata ke daftar favorit.
     */
    public void tambahFavorit(String kataInggris, String terjemahan) {
        if (kataInggris == null || terjemahan == null) {
            return;
        }
        String kunci = kataInggris.trim().toLowerCase(Locale.ROOT);
        daftarFavorit.put(kunci, new EntriKamus(kunci, terjemahan));
    }

    /**
     * Menghapus satu kata dari daftar favorit.
     *
     * @return true jika kata sebelumnya ada dan berhasil dihapus
     */
    public boolean hapusFavorit(String kataInggris) {
        if (kataInggris == null) {
            return false;
        }
        String kunci = kataInggris.trim().toLowerCase(Locale.ROOT);
        return daftarFavorit.remove(kunci) != null;
    }

    /**
     * Mengubah status favorit (tambah jika belum ada, hapus jika sudah ada).
     *
     * @return true jika kata sekarang berstatus favorit, false jika dihapus
     */
    public boolean toggleFavorit(String kataInggris, String terjemahan) {
        if (isFavorit(kataInggris)) {
            hapusFavorit(kataInggris);
            return false;
        }
        tambahFavorit(kataInggris, terjemahan);
        return true;
    }

    public boolean isFavorit(String kataInggris) {
        if (kataInggris == null || kataInggris.trim().isEmpty()) {
            return false;
        }
        return daftarFavorit.containsKey(kataInggris.trim().toLowerCase(Locale.ROOT));
    }

    public List<EntriKamus> getDaftarFavorit() {
        return new ArrayList<>(daftarFavorit.values());
    }

    public int getJumlahFavorit() {
        return daftarFavorit.size();
    }

    public void hapusSemuaFavorit() {
        daftarFavorit.clear();
    }
}
