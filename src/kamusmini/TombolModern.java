package kamusmini;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Tombol modern dengan sudut membulat, ikon vektor opsional,
 * dan efek warna hover serta tekan yang responsif.
 */
public class TombolModern extends JButton {

    private Color warnaNormal;
    private Color warnaHover;
    private Color warnaGaris;
    private int radius;
    private boolean sedangHover;
    private boolean sedangDitekan;

    public TombolModern(String teks, Icon ikon, Color warnaNormal, Color warnaHover, Color warnaTeks, Font font, int radius) {
        super(teks, ikon);
        this.warnaNormal = warnaNormal;
        this.warnaHover = warnaHover;
        this.radius = radius;

        setFont(font);
        setForeground(warnaTeks);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setIconTextGap(7);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    sedangHover = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                sedangHover = false;
                sedangDitekan = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    sedangDitekan = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                sedangDitekan = false;
                repaint();
            }
        });
    }

    public void setSkemaWarna(Color warnaNormal, Color warnaHover, Color warnaTeks, Color warnaGaris) {
        this.warnaNormal = warnaNormal;
        this.warnaHover = warnaHover;
        this.warnaGaris = warnaGaris;
        setForeground(warnaTeks);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color warnaIsi = warnaNormal;
        if (!isEnabled()) {
            warnaIsi = new Color(
                    Math.min(255, warnaNormal.getRed() + 25),
                    Math.min(255, warnaNormal.getGreen() + 20),
                    Math.min(255, warnaNormal.getBlue() + 15),
                    160
            );
        } else if (sedangDitekan) {
            warnaIsi = warnaHover.darker();
        } else if (sedangHover) {
            warnaIsi = warnaHover;
        }

        RoundRectangle2D.Float bentuk = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius, radius);
        g2.setColor(warnaIsi);
        g2.fill(bentuk);

        if (warnaGaris != null) {
            g2.setColor(warnaGaris);
            g2.draw(bentuk);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
