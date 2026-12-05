package kamusmini;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import java.awt.BorderLayout;
import java.awt.Component;

/**
 * Renderer khusus untuk item JList (riwayat dan favorit) agar tampil rapi,
 * bernuansa biru soft, dan bebas dari latar belakang putih polos.
 */
public class RendererEntriKamus extends JPanel implements ListCellRenderer<EntriKamus> {

    private final JLabel lblInggris;
    private final JLabel lblIndonesia;
    private final boolean modeRingkas;

    public RendererEntriKamus(boolean modeRingkas) {
        this.modeRingkas = modeRingkas;
        setLayout(new BorderLayout(8, 2));
        setOpaque(true);

        lblInggris = new JLabel();
        lblIndonesia = new JLabel();

        if (modeRingkas) {
            lblInggris.setFont(TemaBiru.FONT_LABEL);
            lblIndonesia.setFont(TemaBiru.FONT_KECIL);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, TemaBiru.GARIS_TABEL),
                    BorderFactory.createEmptyBorder(7, 10, 7, 10)
            ));
            add(lblInggris, BorderLayout.NORTH);
            add(lblIndonesia, BorderLayout.SOUTH);
        } else {
            lblInggris.setFont(TemaBiru.FONT_LABEL);
            lblIndonesia.setFont(TemaBiru.FONT_ISI);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, TemaBiru.GARIS_TABEL),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
            ));
            add(lblInggris, BorderLayout.WEST);
            add(lblIndonesia, BorderLayout.EAST);
        }
    }

    @Override
    public Component getListCellRendererComponent(
            JList<? extends EntriKamus> list,
            EntriKamus value,
            int index,
            boolean isSelected,
            boolean cellHasFocus) {

        if (value != null) {
            lblInggris.setText(value.getKataInggris());
            lblIndonesia.setText(modeRingkas ? value.getTerjemahan() : "\u2192  " + value.getTerjemahan());
        }

        if (isSelected) {
            setBackground(TemaBiru.TOMBOL_UTAMA);
            lblInggris.setForeground(TemaBiru.TEKS_TERANG);
            lblIndonesia.setForeground(TemaBiru.TEKS_TERANG);
        } else {
            setBackground((index % 2 == 0) ? TemaBiru.PANEL_BARIS_GENAP : TemaBiru.PANEL_BARIS_GANJIL);
            lblInggris.setForeground(TemaBiru.TEKS_UTAMA);
            lblIndonesia.setForeground(TemaBiru.TEKS_SEKUNDER);
        }

        return this;
    }
}
