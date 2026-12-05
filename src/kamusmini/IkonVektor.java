package kamusmini;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

/**
 * Penghasil ikon vektor ringan berbasis Java 2D (tanpa aset gambar eksternal
 * atau karakter emoji yang bergantung pada font sistem).
 */
public final class IkonVektor {

    public enum Jenis {
        BUKU,
        CARI,
        ACAK,
        BERSIHKAN,
        SALIN,
        BINTANG_KOSONG,
        BINTANG_ISI,
        RIWAYAT,
        DAFTAR,
        HAPUS,
        INFO
    }

    private IkonVektor() {
        // Kelas utilitas statis
    }

    public static Icon buat(Jenis jenis, int ukuran, Color warna) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.isEnabled() ? warna : new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 120));
                g2.translate(x, y);
                gambarIkon(g2, jenis, ukuran);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return ukuran;
            }

            @Override
            public int getIconHeight() {
                return ukuran;
            }
        };
    }

    private static void gambarIkon(Graphics2D g2, Jenis jenis, int s) {
        g2.setStroke(new BasicStroke(Math.max(1.5f, s / 9.5f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (jenis) {
            case BUKU -> {
                int m = s / 6;
                g2.drawRoundRect(m, m / 2 + 1, s - 2 * m, s - m - 2, 4, 4);
                g2.drawLine(m + s / 5, m / 2 + 1, m + s / 5, s - m / 2 - 1);
                g2.drawLine(s / 2, s / 3 + 1, s - m - 3, s / 3 + 1);
                g2.drawLine(s / 2, s / 2 + 2, s - m - 3, s / 2 + 2);
            }
            case CARI -> {
                int d = (int) (s * 0.54);
                int pad = (int) (s * 0.14);
                g2.drawOval(pad, pad, d, d);
                int mulai = pad + (int) (d * 0.82);
                g2.drawLine(mulai, mulai, s - pad, s - pad);
            }
            case ACAK -> {
                int k = (int) (s * 0.18);
                int kanan = (int) (s * 0.82);
                int atas = (int) (s * 0.28);
                int bawah = (int) (s * 0.72);
                g2.drawLine(k, atas, kanan, bawah);
                g2.drawLine(k, bawah, kanan, atas);
                g2.drawLine(kanan - 3, atas, kanan, atas);
                g2.drawLine(kanan, atas, kanan, atas + 3);
                g2.drawLine(kanan - 3, bawah, kanan, bawah);
                g2.drawLine(kanan, bawah - 3, kanan, bawah);
            }
            case BERSIHKAN -> {
                int p = (int) (s * 0.22);
                int q = (int) (s * 0.78);
                g2.drawLine(p, p, q, q);
                g2.drawLine(q, p, p, q);
            }
            case SALIN -> {
                int p = (int) (s * 0.16);
                int w = (int) (s * 0.50);
                g2.drawRoundRect(p + 3, p + 3, w, w + 2, 3, 3);
                g2.drawLine(p, p + w, p, p);
                g2.drawLine(p, p, p + w, p);
            }
            case BINTANG_KOSONG, BINTANG_ISI -> {
                Polygon bintang = buatBintang(s / 2.0, s / 2.0, s * 0.44, s * 0.20);
                if (jenis == Jenis.BINTANG_ISI) {
                    g2.fillPolygon(bintang);
                }
                g2.drawPolygon(bintang);
            }
            case RIWAYAT -> {
                int p = (int) (s * 0.14);
                int d = s - 2 * p;
                g2.drawOval(p, p, d, d);
                g2.drawLine(s / 2, s / 2, s / 2, (int) (s * 0.28));
                g2.drawLine(s / 2, s / 2, (int) (s * 0.68), (int) (s * 0.58));
            }
            case DAFTAR -> {
                int x1 = (int) (s * 0.18);
                int x2 = (int) (s * 0.34);
                int x3 = (int) (s * 0.84);
                for (int i = 0; i < 3; i++) {
                    int y = (int) (s * (0.26 + i * 0.24));
                    g2.drawLine(x1, y, x1 + 1, y);
                    g2.drawLine(x2, y, x3, y);
                }
            }
            case HAPUS -> {
                int x1 = (int) (s * 0.24);
                int x2 = (int) (s * 0.76);
                g2.drawLine((int) (s * 0.18), (int) (s * 0.26), (int) (s * 0.82), (int) (s * 0.26));
                g2.drawLine((int) (s * 0.38), (int) (s * 0.15), (int) (s * 0.62), (int) (s * 0.15));
                g2.drawRect(x1, (int) (s * 0.28), x2 - x1, (int) (s * 0.56));
                g2.drawLine(s / 2 - 2, (int) (s * 0.42), s / 2 - 2, (int) (s * 0.72));
                g2.drawLine(s / 2 + 2, (int) (s * 0.42), s / 2 + 2, (int) (s * 0.72));
            }
            case INFO -> {
                int p = (int) (s * 0.12);
                g2.drawOval(p, p, s - 2 * p, s - 2 * p);
                g2.drawLine(s / 2, (int) (s * 0.30), s / 2, (int) (s * 0.32));
                g2.drawLine(s / 2, (int) (s * 0.46), s / 2, (int) (s * 0.72));
            }
        }
    }

    private static Polygon buatBintang(double cx, double cy, double rLuar, double rDalam) {
        Polygon p = new Polygon();
        for (int i = 0; i < 10; i++) {
            double sudut = Math.toRadians(-90 + i * 36);
            double r = (i % 2 == 0) ? rLuar : rDalam;
            p.addPoint((int) Math.round(cx + r * Math.cos(sudut)),
                    (int) Math.round(cy + r * Math.sin(sudut)));
        }
        return p;
    }
}
