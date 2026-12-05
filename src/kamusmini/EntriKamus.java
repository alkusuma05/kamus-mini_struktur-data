package kamusmini;

/**
 * Representasi pasangan kosakata Bahasa Inggris dan terjemahan Bahasa Indonesia.
 * Digunakan untuk menampilkan item pada riwayat pencarian, daftar favorit,
 * kata acak, serta daftar seluruh kosakata.
 */
public final class EntriKamus {

    private final String kataInggris;
    private final String terjemahan;

    public EntriKamus(String kataInggris, String terjemahan) {
        this.kataInggris = kataInggris;
        this.terjemahan = terjemahan;
    }

    public String getKataInggris() {
        return kataInggris;
    }

    public String getTerjemahan() {
        return terjemahan;
    }

    @Override
    public String toString() {
        return kataInggris + "  \u2192  " + terjemahan;
    }
}
