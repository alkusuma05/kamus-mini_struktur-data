package kamusmini;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Locale;

/**
 * Pengujian terintegrasi untuk memverifikasi seluruh fitur wajib dan fitur tambahan,
 * penerapan HashMap, identitas mahasiswa, serta konsistensi tema biru soft.
 */
public class KamusTest {

    private static int jumlahLulus = 0;
    private static int jumlahGagal = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== PENGUJIAN APLIKASI KAMUS MINI (REDESAIN) ===");

        KamusData data = new KamusData();
        KamusService service = new KamusService(data);

        periksa("Jumlah kosakata HashMap minimal 100 (aktual: " + data.getJumlahKosakata() + ")",
                data.getJumlahKosakata() >= 100);

        ujiService(service);

        if (!GraphicsEnvironment.isHeadless()) {
            ujiGUI(service);
        } else {
            System.out.println("[INFO] Lingkungan headless terdeteksi, pengujian GUI dilewati.");
        }

        System.out.println("------------------------------------------------");
        System.out.println("Total Lulus: " + jumlahLulus + " | Total Gagal: " + jumlahGagal);
        if (jumlahGagal > 0) {
            System.exit(1);
        }
    }

    private static void ujiService(KamusService service) {
        System.out.println("\n--- 1. Uji KamusService & HashMap ---");

        try {
            periksa("Kata tersedia ('computer' -> 'komputer')",
                    "komputer".equals(service.cariTerjemahan("computer")));
            periksa("Case-insensitive huruf kapital ('APPLE' -> 'apel')",
                    "apel".equals(service.cariTerjemahan("APPLE")));
            periksa("Case-insensitive huruf kecil ('apple' -> 'apel')",
                    "apel".equals(service.cariTerjemahan("apple")));
            periksa("Normalisasi spasi ('   Apple   ' -> 'apel')",
                    "apel".equals(service.cariTerjemahan("   Apple   ")));
        } catch (Exception e) {
            periksa("Pencarian kata tersedia tanpa exception", false);
        }

        try {
            service.cariTerjemahan("astronaut");
            periksa("Kata tidak ditemukan harus melempar exception", false);
        } catch (KataTidakDitemukanException e) {
            periksa("Kata tidak ditemukan melempar 'Kata tidak ada di kamus'",
                    "Kata tidak ada di kamus".equals(e.getMessage()));
        }

        try {
            service.cariTerjemahan("   ");
            periksa("Input kosong harus ditangani dengan IllegalArgumentException", false);
        } catch (IllegalArgumentException e) {
            periksa("Input kosong menampilkan pesan validasi",
                    "Masukkan kata Bahasa Inggris terlebih dahulu.".equals(e.getMessage()));
        } catch (Exception e) {
            periksa("Input kosong tidak boleh melempar exception lain", false);
        }

        EntriKamus acak = service.ambilKataAcak();
        try {
            periksa("Kata acak valid dan cocok dengan HashMap.get()",
                    acak != null && acak.getTerjemahan().equals(service.cariTerjemahan(acak.getKataInggris())));
        } catch (Exception e) {
            periksa("Kata acak valid", false);
        }

        List<EntriKamus> semua = service.ambilSemuaKosakata("");
        List<EntriKamus> filterKomputer = service.ambilSemuaKosakata("komputer");
        periksa("Daftar seluruh kosakata berjumlah 120", semua.size() == 120);
        periksa("Filter kosakata ('komputer') menemukan 'computer'",
                filterKomputer.stream().anyMatch(e -> "computer".equals(e.getKataInggris())));
    }

    private static void ujiGUI(KamusService service) throws Exception {
        System.out.println("\n--- 2. Uji Fitur GUI, Shortcut, Identitas & Tema ---");

        SwingUtilities.invokeAndWait(() -> {
            RiwayatFavoritService koleksi = new RiwayatFavoritService();
            KamusFrame frame = new KamusFrame(service, koleksi);
            try {
                // 1. Pencarian kata tersedia
                frame.getTxtKata().setText("book");
                frame.getBtnTerjemahkan().doClick();
                periksa("GUI Kata tersedia ('book' -> 'buku')",
                        "buku".equals(frame.getTxtTerjemahan().getText()));

                // 2. Pencarian kata tidak tersedia
                frame.getTxtKata().setText("galaxy");
                frame.getBtnTerjemahkan().doClick();
                periksa("GUI Kata tidak tersedia ('Kata tidak ada di kamus')",
                        frame.getTxtTerjemahan().getText().isEmpty()
                                && "Kata tidak ada di kamus".equals(frame.getLblPeringatan().getText()));

                // 3. Input kosong
                frame.getTxtKata().setText("   ");
                frame.getBtnTerjemahkan().doClick();
                periksa("GUI Input kosong ditangani aman",
                        frame.getTxtTerjemahan().getText().isEmpty()
                                && "Masukkan kata Bahasa Inggris terlebih dahulu.".equals(frame.getLblPeringatan().getText()));

                // 4. Riwayat pencarian
                frame.getTxtKata().setText("Apple");
                frame.getBtnTerjemahkan().doClick();
                periksa("Riwayat menyimpan pencarian valid ('apple', 'book') dan mengabaikan kata gagal",
                        frame.getListRiwayat().getModel().getSize() == 2
                                && "apple".equals(frame.getListRiwayatRingkas().getModel().getElementAt(0).getKataInggris()));

                // 5. Penambahan dan penghapusan favorit
                frame.getBtnFavorit().doClick();
                periksa("Favorit bertambah ('apple' tersimpan di list favorit)",
                        frame.getListFavorit().getModel().getSize() == 1
                                && "apple".equals(frame.getListFavorit().getModel().getElementAt(0).getKataInggris()));
                frame.getListFavorit().setSelectedIndex(0);
                frame.getBtnHapusFavorit().doClick();
                periksa("Favorit terhapus melalui tombol Hapus Favorit",
                        frame.getListFavorit().getModel().getSize() == 0);

                // 6. Tampilan & filter seluruh kosakata
                frame.pilihHalaman(KamusFrame.HALAMAN_KOSAKATA);
                periksa("Tabel kosakata memuat seluruh 120 entri",
                        frame.getTblKosakata().getRowCount() == 120);
                frame.getTxtFilterKosakata().setText("pisang");
                periksa("Filter tabel kosakata menyaring terjemahan ('pisang' -> 'banana')",
                        frame.getTblKosakata().getRowCount() == 1
                                && "banana".equals(frame.getTblKosakata().getValueAt(0, 1)));
                frame.getTxtFilterKosakata().setText("");

                // 7. Fitur kata acak
                frame.getBtnKataAcak().doClick();
                periksa("Fitur Kata Acak mengisi input dan terjemahan",
                        !frame.getTxtKata().getText().isEmpty()
                                && !frame.getTxtTerjemahan().getText().isEmpty());

                // 8. Fitur salin terjemahan
                String teksSalin = frame.getTxtTerjemahan().getText();
                frame.getBtnSalin().doClick();
                boolean salinOk = frame.getLblPeringatan().getText().contains("disalin");
                try {
                    String isiClipboard = (String) Toolkit.getDefaultToolkit()
                            .getSystemClipboard().getData(DataFlavor.stringFlavor);
                    salinOk = salinOk && teksSalin.equals(isiClipboard);
                } catch (Exception ignored) {
                    // Tetap cek notifikasi jika clipboard dikunci proses lain
                }
                periksa("Fitur Salin menyalin terjemahan & menampilkan notifikasi", salinOk);

                // 9. Tombol Bersihkan
                frame.getBtnBersihkan().doClick();
                periksa("Tombol Bersihkan mengosongkan input dan hasil",
                        frame.getTxtKata().getText().isEmpty()
                                && frame.getTxtTerjemahan().getText().isEmpty());

                // Hapus riwayat
                frame.getBtnHapusRiwayat().doClick();
                periksa("Tombol Hapus Riwayat mengosongkan daftar riwayat",
                        frame.getListRiwayat().getModel().getSize() == 0);

                // 10. Pintasan keyboard
                Object kunciTab2 = frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                        .get(KeyStroke.getKeyStroke(KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK));
                if (kunciTab2 != null) {
                    frame.getRootPane().getActionMap().get(kunciTab2)
                            .actionPerformed(new ActionEvent(frame.getRootPane(), ActionEvent.ACTION_PERFORMED, "test"));
                }
                Object kunciAcak = frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                        .get(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
                if (kunciAcak != null) {
                    frame.getRootPane().getActionMap().get(kunciAcak)
                            .actionPerformed(new ActionEvent(frame.getRootPane(), ActionEvent.ACTION_PERFORMED, "test"));
                }
                periksa("Pintasan Ctrl+2 dan Ctrl+R berfungsi penuh",
                        KamusFrame.HALAMAN_TERJEMAHKAN.equals(frame.getHalamanAktif())
                                && !frame.getTxtTerjemahan().getText().isEmpty());

                // 11 & 12. Identitas mahasiswa & bebas kata "kelompok"
                StringBuilder semuaTeks = new StringBuilder();
                kumpulkanTeks(frame.getContentPane(), semuaTeks);
                String teksGabungan = semuaTeks.toString();
                boolean adaFajar = teksGabungan.contains("Fajar Aisyah Al Kusuma")
                        && teksGabungan.contains("202510370110236");
                boolean adaAnabela = teksGabungan.contains("Anabela Salmaa Niafah")
                        && teksGabungan.contains("202510370110295");
                boolean bebasKelompok = !teksGabungan.toLowerCase(Locale.ROOT).contains("kelompok");

                periksa("Identitas Fajar Aisyah Al Kusuma & Anabela Salmaa Niafah lengkap dan benar",
                        adaFajar && adaAnabela);
                periksa("Tidak ada kata 'kelompok' di seluruh tampilan GUI", bebasKelompok);

                // 13. Konsistensi warna (tidak ada komponen opaque berlatar putih polos)
                boolean adaLatarPutih = cekAdaBackgroundPutih(frame.getContentPane());
                periksa("Tidak ada background putih polos (#FFFFFF) di seluruh komponen GUI", !adaLatarPutih);
            } finally {
                frame.dispose();
            }
        });
    }

    private static void kumpulkanTeks(Component comp, StringBuilder sb) {
        if (comp instanceof JLabel lbl && lbl.getText() != null) {
            sb.append(lbl.getText()).append('\n');
        } else if (comp instanceof AbstractButton btn && btn.getText() != null) {
            sb.append(btn.getText()).append('\n');
        }
        if (comp instanceof Container cont) {
            for (Component child : cont.getComponents()) {
                kumpulkanTeks(child, sb);
            }
        }
    }

    private static boolean cekAdaBackgroundPutih(Component comp) {
        if (comp.isOpaque() && Color.WHITE.equals(comp.getBackground())) {
            return true;
        }
        if (comp instanceof Container cont) {
            for (Component child : cont.getComponents()) {
                if (cekAdaBackgroundPutih(child)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void periksa(String namaUji, boolean kondisi) {
        if (kondisi) {
            jumlahLulus++;
            System.out.println("[LULUS] " + namaUji);
        } else {
            jumlahGagal++;
            System.out.println("[GAGAL] " + namaUji);
        }
    }
}
