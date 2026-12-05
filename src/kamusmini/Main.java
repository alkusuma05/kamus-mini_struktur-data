package kamusmini;

import javax.swing.BorderFactory;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk utama (Entry Point) aplikasi desktop Kamus Mini.
 */
public class Main {

    public static void main(String[] args) {
        // Konfigurasi tooltip agar serasi dengan tema biru soft
        UIManager.put("ToolTip.background", TemaBiru.NAVY_GELAP);
        UIManager.put("ToolTip.foreground", TemaBiru.TEKS_TERANG);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(TemaBiru.AKSEN_BIRU, 1));
        UIManager.put("ToolTip.font", TemaBiru.FONT_KECIL);

        // Jalankan pembuatan GUI pada Event Dispatch Thread (EDT) sesuai standar Swing
        SwingUtilities.invokeLater(() -> {
            KamusData kamusData = new KamusData();
            KamusService kamusService = new KamusService(kamusData);
            RiwayatFavoritService riwayatFavoritService = new RiwayatFavoritService();
            KamusFrame frame = new KamusFrame(kamusService, riwayatFavoritService);
            frame.setVisible(true);
        });
    }
}
