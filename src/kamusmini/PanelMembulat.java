package kamusmini;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel khusus dengan sudut membulat (rounded corners) yang mendukung
 * warna solid maupun gradasi biru lembut secara halus (anti-aliasing).
 */
public class PanelMembulat extends JPanel {

    private int radius;
    private Color warnaLatar;
    private Color warnaGradasiAkhir;
    private Color warnaGaris;
    private boolean pakaiGradasi;

    public PanelMembulat(LayoutManager layout, int radius, Color warnaLatar, Color warnaGaris) {
        super(layout);
        this.radius = radius;
        this.warnaLatar = warnaLatar;
        this.warnaGaris = warnaGaris;
        this.pakaiGradasi = false;
        setOpaque(false);
    }

    public PanelMembulat(LayoutManager layout, int radius, Color warnaAwal, Color warnaAkhir, Color warnaGaris) {
        super(layout);
        this.radius = radius;
        this.warnaLatar = warnaAwal;
        this.warnaGradasiAkhir = warnaAkhir;
        this.warnaGaris = warnaGaris;
        this.pakaiGradasi = true;
        setOpaque(false);
    }

    public void setWarnaPanel(Color warnaLatar, Color warnaGaris) {
        this.warnaLatar = warnaLatar;
        this.warnaGaris = warnaGaris;
        this.pakaiGradasi = false;
        repaint();
    }

    public void setWarnaGaris(Color warnaGaris) {
        this.warnaGaris = warnaGaris;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D.Float bentuk = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius);

        if (pakaiGradasi && warnaGradasiAkhir != null) {
            g2.setPaint(new GradientPaint(0, 0, warnaLatar, w, h, warnaGradasiAkhir));
        } else {
            g2.setColor(warnaLatar);
        }
        g2.fill(bentuk);

        if (warnaGaris != null) {
            g2.setColor(warnaGaris);
            g2.draw(bentuk);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
