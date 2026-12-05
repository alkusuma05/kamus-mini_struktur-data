package kamusmini;

import javax.swing.BorderFactory;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;

/**
 * Pusat konfigurasi palet warna biru soft, tipografi, dan helper border
 * agar seluruh halaman aplikasi memiliki identitas visual yang konsisten
 * tanpa latar belakang putih polos.
 */
public final class TemaBiru {

    // Palet utama bernuansa biru lembut (soft blue)
    public static final Color LATAR_UTAMA = new Color(0xDC, 0xEB, 0xFA);       // #DCEBFA - Background utama
    public static final Color LATAR_GRADASI_BAWAH = new Color(0xCE, 0xE2, 0xF7); // #CEE2F7 - Gradasi bawah lembut
    public static final Color PANEL_UTAMA = new Color(0xC5, 0xDD, 0xF5);       // #C5DDF5 - Kartu & panel utama
    public static final Color PANEL_SEKUNDER = new Color(0xB4, 0xD1, 0xEF);    // #B4D1EF - Panel sekunder & area hasil
    public static final Color PANEL_BARIS_GENAP = new Color(0xCF, 0xE3, 0xF8); // #CFE3F8 - Baris tabel/list
    public static final Color PANEL_BARIS_GANJIL = new Color(0xC0, 0xDA, 0xF4);// #C0DAF4 - Baris selang-seling
    public static final Color PANEL_INPUT = new Color(0xE3, 0xF0, 0xFC);       // #E3F0FC - Kolom input (ice blue, bukan putih)

    // Warna navy, aksen, dan tombol
    public static final Color NAVY_GELAP = new Color(0x24, 0x47, 0x6B);        // #24476B - Header & teks aksen
    public static final Color NAVY_GRADASI = new Color(0x36, 0x69, 0x9E);      // #36699E - Gradasi header
    public static final Color BADGE_HEADER = new Color(0x2D, 0x5B, 0x88);      // #2D5B88 - Lencana header
    public static final Color TEKS_SUBJUDUL_HEADER = new Color(0xC8, 0xE1, 0xFA); // #C8E1FA
    public static final Color GARIS_TABEL = new Color(0xA6, 0xC8, 0xE8);       // #A6C8E8 - Pemisah tabel/list
    public static final Color FAVORIT_AKTIF_BG = new Color(0xF6, 0xE7, 0xC8);  // #F6E7C8 - Tombol favorit aktif
    public static final Color FAVORIT_AKTIF_HOVER = new Color(0xED, 0xD8, 0xAD);
    public static final Color TOMBOL_UTAMA = new Color(0x4A, 0x90, 0xE2);      // #4A90E2 - Tombol utama
    public static final Color TOMBOL_UTAMA_HOVER = new Color(0x38, 0x7A, 0xC9);
    public static final Color AKSEN_BIRU = new Color(0x6B, 0xAD, 0xE8);        // #6BADE8 - Aksen & fokus
    public static final Color TOMBOL_AKSEN = new Color(0x3B, 0x7C, 0xBD);      // #3B7CBD - Tombol Kata Acak
    public static final Color TOMBOL_AKSEN_HOVER = new Color(0x2E, 0x67, 0xA3);
    public static final Color TOMBOL_SEKUNDER = new Color(0x9C, 0xC2, 0xE8);   // #9CC2E8 - Tombol sekunder
    public static final Color TOMBOL_SEKUNDER_HOVER = new Color(0x84, 0xB2, 0xDF);
    public static final Color TOMBOL_BAHAYA_SOFT = new Color(0xE8, 0xC6, 0xCD);// Merah pastel lembut untuk hapus
    public static final Color TOMBOL_BAHAYA_HOVER = new Color(0xDC, 0xB0, 0xBA);

    // Warna teks kontras
    public static final Color TEKS_UTAMA = new Color(0x18, 0x36, 0x53);        // #183653 - Teks utama kontras tinggi
    public static final Color TEKS_SEKUNDER = new Color(0x39, 0x5B, 0x7D);     // #395B7D - Teks subjudul/label sekunder
    public static final Color TEKS_TERANG = new Color(0xEC, 0xF5, 0xFF);       // #ECF5FF - Teks di atas navy/tombol utama
    public static final Color TEKS_BAHAYA = new Color(0x7F, 0x1D, 0x2A);       // #7F1D2A - Teks error kontras

    // Garis tepi & aksen favorit
    public static final Color GARIS_HALUS = new Color(0x8F, 0xB7, 0xDF);       // #8FB7DF
    public static final Color GARIS_FOKUS = new Color(0x4A, 0x90, 0xE2);       // #4A90E2
    public static final Color BINTANG_FAVORIT = new Color(0xD9, 0x8A, 0x18);   // Emas hangat harmonis

    // Warna hasil terjemahan & banner status (semua bernuansa pastel, bukan putih)
    public static final Color HASIL_SUKSES_BG = new Color(0xBC, 0xE2, 0xEB);   // #BCE2EB - Aqua soft saat ketemu
    public static final Color HASIL_SUKSES_GARIS = new Color(0x3D, 0x99, 0xA6);

    public static final Color STATUS_INFO_BG = new Color(0xCF, 0xE3, 0xF7);
    public static final Color STATUS_INFO_GARIS = new Color(0x86, 0xB3, 0xE0);

    public static final Color STATUS_SUKSES_BG = new Color(0xC3, 0xE6, 0xE2);
    public static final Color STATUS_SUKSES_GARIS = new Color(0x42, 0x98, 0x8E);
    public static final Color STATUS_SUKSES_TEKS = new Color(0x12, 0x4D, 0x46);

    public static final Color STATUS_WARN_BG = new Color(0xF6, 0xE7, 0xC8);
    public static final Color STATUS_WARN_GARIS = new Color(0xCE, 0x96, 0x3A);
    public static final Color STATUS_WARN_TEKS = new Color(0x6E, 0x45, 0x0A);

    public static final Color STATUS_ERROR_BG = new Color(0xF5, 0xD3, 0xD8);
    public static final Color STATUS_ERROR_GARIS = new Color(0xCF, 0x62, 0x70);
    public static final Color STATUS_ERROR_TEKS = new Color(0x87, 0x1B, 0x28);

    // Tipografi modern (Segoe UI standar Windows dengan fallback SansSerif)
    public static final Font FONT_JUDUL = new Font("Segoe UI", Font.BOLD, 25);
    public static final Font FONT_SUBJUDUL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 16);
    public static final Font FONT_HASIL = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_TOMBOL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TAB = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_ISI = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_KECIL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_KECIL_BOLD = new Font("Segoe UI", Font.BOLD, 11);

    private TemaBiru() {
        // Kelas utilitas statis
    }

    /**
     * Membuat padding dalam komponen tanpa garis luar.
     */
    public static Border padding(int atas, int kiri, int bawah, int kanan) {
        return BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan);
    }
}
