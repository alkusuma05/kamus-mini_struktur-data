package kamusmini;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Antarmuka grafis (GUI) Java Swing modern untuk aplikasi Kamus Mini
 * dengan tema biru soft, fitur pencarian, riwayat, seluruh kosakata,
 * kata favorit, kata acak, salin terjemahan, dan pintasan keyboard.
 */
public class KamusFrame extends JFrame {

    // Nama kartu halaman pada CardLayout
    public static final String HALAMAN_TERJEMAHKAN = "TERJEMAHKAN";
    public static final String HALAMAN_KOSAKATA = "KOSAKATA";
    public static final String HALAMAN_RIWAYAT = "RIWAYAT";
    public static final String HALAMAN_FAVORIT = "FAVORIT";
    public static final String HALAMAN_TENTANG = "TENTANG";

    // Layanan logika kamus dan sesi
    private final KamusService kamusService;
    private final RiwayatFavoritService riwayatFavoritService;

    // Navigasi antar halaman
    private final CardLayout cardLayout = new CardLayout();
    private JPanel pnlKonten;
    private final Map<String, TombolModern> tombolNavigasi = new LinkedHashMap<>();
    private final Map<String, IkonVektor.Jenis> ikonNavigasi = new LinkedHashMap<>();
    private String halamanAktif = HALAMAN_TERJEMAHKAN;

    // Komponen Halaman Utama (Terjemahkan)
    private JTextField txtKata;
    private JTextField txtTerjemahan;
    private PanelMembulat pnlInputKata;
    private PanelMembulat pnlHasilKartu;
    private JLabel lblKataTerpilih;
    private TombolModern btnTerjemahkan;
    private TombolModern btnKataAcak;
    private TombolModern btnBersihkan;
    private TombolModern btnSalin;
    private TombolModern btnFavorit;
    private PanelMembulat pnlPesan;
    private JLabel lblPeringatan;
    private String kataAktifSaatIni = "";

    // Komponen Sidebar Riwayat Ringkas
    private DefaultListModel<EntriKamus> modelRiwayatRingkas;
    private JList<EntriKamus> listRiwayatRingkas;
    private JLabel lblJumlahRiwayatRingkas;
    private TombolModern btnLihatSemuaRiwayat;
    private TombolModern btnHapusRiwayatRingkas;

    // Komponen Halaman Daftar Kosakata
    private JTextField txtFilterKosakata;
    private JLabel lblInfoKosakata;
    private DefaultTableModel modelTabelKosakata;
    private JTable tblKosakata;
    private TombolModern btnGunakanKosakata;
    private TombolModern btnFavoritDariTabel;

    // Komponen Halaman Riwayat Lengkap
    private JLabel lblInfoRiwayat;
    private DefaultListModel<EntriKamus> modelRiwayatLengkap;
    private JList<EntriKamus> listRiwayat;
    private TombolModern btnCariDariRiwayat;
    private TombolModern btnHapusRiwayat;

    // Komponen Halaman Kata Favorit
    private JLabel lblInfoFavorit;
    private DefaultListModel<EntriKamus> modelFavorit;
    private JList<EntriKamus> listFavorit;
    private TombolModern btnCariDariFavorit;
    private TombolModern btnHapusFavorit;
    private TombolModern btnHapusSemuaFavorit;

    // Label statistik di halaman Tentang
    private JLabel lblStatistikSesi;

    public KamusFrame(KamusService kamusService) {
        this(kamusService, new RiwayatFavoritService());
    }

    public KamusFrame(KamusService kamusService, RiwayatFavoritService riwayatFavoritService) {
        this.kamusService = kamusService;
        this.riwayatFavoritService = riwayatFavoritService;
        inisialisasiKomponen();
        aturEventListener();
        aturPintasanKeyboard();
        perbaruiSemuaTampilanKoleksi();
        pilihHalaman(HALAMAN_TERJEMAHKAN);
    }

    private void inisialisasiKomponen() {
        setTitle("Kamus Mini - Inggris ke Indonesia");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Panel latar utama dengan gradasi biru soft agar bebas dari warna putih polos
        JPanel rootPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                        0, 0, TemaBiru.LATAR_UTAMA,
                        0, getHeight(), TemaBiru.LATAR_GRADASI_BAWAH
                ));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        setContentPane(rootPanel);

        // Bagian Atas: Header + Bar Navigasi
        JPanel pnlAtas = new JPanel(new BorderLayout());
        pnlAtas.setOpaque(false);
        pnlAtas.add(buatHeader(), BorderLayout.NORTH);
        pnlAtas.add(buatBarNavigasi(), BorderLayout.SOUTH);
        rootPanel.add(pnlAtas, BorderLayout.NORTH);

        // Bagian Tengah: Halaman Multi-View dengan CardLayout
        pnlKonten = new JPanel(cardLayout);
        pnlKonten.setOpaque(false);
        pnlKonten.setBorder(TemaBiru.padding(14, 20, 14, 20));

        pnlKonten.add(buatHalamanUtama(), HALAMAN_TERJEMAHKAN);
        pnlKonten.add(buatHalamanKosakata(), HALAMAN_KOSAKATA);
        pnlKonten.add(buatHalamanRiwayat(), HALAMAN_RIWAYAT);
        pnlKonten.add(buatHalamanFavorit(), HALAMAN_FAVORIT);
        pnlKonten.add(buatHalamanTentang(), HALAMAN_TENTANG);

        rootPanel.add(pnlKonten, BorderLayout.CENTER);

        // Bagian Bawah: Footer Identitas Mahasiswa
        rootPanel.add(buatFooter(), BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnTerjemahkan);

        setPreferredSize(new Dimension(900, 660));
        setMinimumSize(new Dimension(800, 600));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buatHeader() {
        JPanel pnlHeader = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(
                        0, 0, TemaBiru.NAVY_GELAP,
                        getWidth(), getHeight(), TemaBiru.NAVY_GRADASI
                ));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        pnlHeader.setBorder(TemaBiru.padding(16, 22, 16, 22));

        // Kiri: Ikon Kamus + Judul & Subjudul
        JPanel pnlIdentitasApp = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlIdentitasApp.setOpaque(false);

        PanelMembulat badgeIkon = new PanelMembulat(new BorderLayout(), 14, TemaBiru.TOMBOL_UTAMA, TemaBiru.AKSEN_BIRU);
        badgeIkon.setPreferredSize(new Dimension(46, 46));
        badgeIkon.add(new JLabel(IkonVektor.buat(IkonVektor.Jenis.BUKU, 24, TemaBiru.TEKS_TERANG), SwingConstants.CENTER), BorderLayout.CENTER);

        JPanel pnlTeksJudul = new JPanel(new GridLayout(2, 1, 0, 2));
        pnlTeksJudul.setOpaque(false);

        JLabel lblJudul = new JLabel("Kamus Mini");
        lblJudul.setFont(TemaBiru.FONT_JUDUL);
        lblJudul.setForeground(TemaBiru.TEKS_TERANG);

        JLabel lblSubjudul = new JLabel("Penerjemah Kosakata Bahasa Inggris \u2192 Indonesia Berbasis HashMap");
        lblSubjudul.setFont(TemaBiru.FONT_SUBJUDUL);
        lblSubjudul.setForeground(TemaBiru.TEKS_SUBJUDUL_HEADER);

        pnlTeksJudul.add(lblJudul);
        pnlTeksJudul.add(lblSubjudul);

        pnlIdentitasApp.add(badgeIkon);
        pnlIdentitasApp.add(pnlTeksJudul);

        // Kanan: Lencana Jumlah Kosakata
        PanelMembulat badgeJumlah = new PanelMembulat(new FlowLayout(FlowLayout.CENTER, 10, 6), 16,
                TemaBiru.BADGE_HEADER, TemaBiru.AKSEN_BIRU);
        JLabel lblBadgeKosakata = new JLabel(
                kamusService.getJumlahKosakata() + " Kosakata Tersedia",
                IkonVektor.buat(IkonVektor.Jenis.DAFTAR, 14, TemaBiru.TEKS_TERANG),
                SwingConstants.CENTER
        );
        lblBadgeKosakata.setFont(TemaBiru.FONT_TAB);
        lblBadgeKosakata.setForeground(TemaBiru.TEKS_TERANG);
        badgeJumlah.add(lblBadgeKosakata);

        JPanel pnlKananHeader = new JPanel(new GridBagLayout());
        pnlKananHeader.setOpaque(false);
        pnlKananHeader.add(badgeJumlah);

        pnlHeader.add(pnlIdentitasApp, BorderLayout.WEST);
        pnlHeader.add(pnlKananHeader, BorderLayout.EAST);
        return pnlHeader;
    }

    private JPanel buatBarNavigasi() {
        JPanel pnlNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlNav.setBackground(TemaBiru.PANEL_SEKUNDER);
        pnlNav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaBiru.GARIS_HALUS),
                TemaBiru.padding(0, 12, 0, 12)
        ));

        tambahTombolNavigasi(pnlNav, HALAMAN_TERJEMAHKAN, "Terjemahkan", IkonVektor.Jenis.CARI, "Halaman utama penerjemah (Ctrl+1)");
        tambahTombolNavigasi(pnlNav, HALAMAN_KOSAKATA, "Daftar Kosakata", IkonVektor.Jenis.DAFTAR, "Lihat semua kosakata (Ctrl+2)");
        tambahTombolNavigasi(pnlNav, HALAMAN_RIWAYAT, "Riwayat", IkonVektor.Jenis.RIWAYAT, "Riwayat pencarian kata (Ctrl+3)");
        tambahTombolNavigasi(pnlNav, HALAMAN_FAVORIT, "Favorit", IkonVektor.Jenis.BINTANG_ISI, "Daftar kata favorit (Ctrl+4)");
        tambahTombolNavigasi(pnlNav, HALAMAN_TENTANG, "Tentang", IkonVektor.Jenis.INFO, "Informasi HashMap, pintasan & penyusun (Ctrl+5)");

        return pnlNav;
    }

    private void tambahTombolNavigasi(JPanel wadah, String kunciHalaman, String teks, IkonVektor.Jenis jenisIkon, String tooltip) {
        Icon ikon = IkonVektor.buat(jenisIkon, 14, TemaBiru.TEKS_UTAMA);
        TombolModern btn = new TombolModern(teks, ikon, TemaBiru.PANEL_UTAMA, TemaBiru.AKSEN_BIRU, TemaBiru.TEKS_UTAMA, TemaBiru.FONT_TAB, 12);
        btn.setBorder(TemaBiru.padding(8, 14, 8, 14));
        btn.setToolTipText(tooltip);
        btn.addActionListener(e -> pilihHalaman(kunciHalaman));
        tombolNavigasi.put(kunciHalaman, btn);
        ikonNavigasi.put(kunciHalaman, jenisIkon);
        wadah.add(btn);
    }

    private JPanel buatHalamanUtama() {
        JPanel halaman = new JPanel(new GridBagLayout());
        halaman.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Kiri: Kartu Penerjemah Utama
        PanelMembulat kartuUtama = new PanelMembulat(new BorderLayout(0, 14), 18, TemaBiru.PANEL_UTAMA, TemaBiru.GARIS_HALUS);
        kartuUtama.setBorder(TemaBiru.padding(20, 22, 18, 22));

        // Judul section
        JPanel pnlHeaderKartu = new JPanel(new BorderLayout());
        pnlHeaderKartu.setOpaque(false);
        JLabel lblSection = new JLabel("Pencarian Kosakata");
        lblSection.setFont(TemaBiru.FONT_SECTION);
        lblSection.setForeground(TemaBiru.NAVY_GELAP);
        JLabel lblHintEnter = new JLabel("Tekan Enter untuk langsung menerjemahkan");
        lblHintEnter.setFont(TemaBiru.FONT_KECIL);
        lblHintEnter.setForeground(TemaBiru.TEKS_SEKUNDER);
        pnlHeaderKartu.add(lblSection, BorderLayout.WEST);
        pnlHeaderKartu.add(lblHintEnter, BorderLayout.EAST);
        kartuUtama.add(pnlHeaderKartu, BorderLayout.NORTH);

        // Isi tengah kartu utama
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;

        // Label Input Kata
        JLabel lblKata = new JLabel("Kata (Bahasa Inggris)");
        lblKata.setFont(TemaBiru.FONT_LABEL);
        lblKata.setForeground(TemaBiru.TEKS_UTAMA);
        c.gridy = 0;
        c.insets = new Insets(0, 0, 6, 0);
        pnlForm.add(lblKata, c);

        // Kotak Input Membulat (biru ice lembut, bukan putih)
        pnlInputKata = new PanelMembulat(new BorderLayout(), 14, TemaBiru.PANEL_INPUT, TemaBiru.GARIS_HALUS);
        pnlInputKata.setBorder(TemaBiru.padding(6, 12, 6, 12));

        txtKata = new JTextField();
        txtKata.setFont(TemaBiru.FONT_INPUT);
        txtKata.setForeground(TemaBiru.TEKS_UTAMA);
        txtKata.setCaretColor(TemaBiru.NAVY_GELAP);
        txtKata.setOpaque(false);
        txtKata.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        txtKata.setToolTipText("Masukkan kosakata Bahasa Inggris (contoh: apple, computer, study)");
        pnlInputKata.add(txtKata, BorderLayout.CENTER);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 12, 0);
        pnlForm.add(pnlInputKata, c);

        // Baris Tombol Aksi Utama
        JPanel pnlTombolUtama = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlTombolUtama.setOpaque(false);

        btnTerjemahkan = new TombolModern(
                "Terjemahkan",
                IkonVektor.buat(IkonVektor.Jenis.CARI, 15, TemaBiru.TEKS_TERANG),
                TemaBiru.TOMBOL_UTAMA,
                TemaBiru.TOMBOL_UTAMA_HOVER,
                TemaBiru.TEKS_TERANG,
                TemaBiru.FONT_TOMBOL,
                12
        );
        btnTerjemahkan.setToolTipText("Cari terjemahan di HashMap (Enter)");

        btnKataAcak = new TombolModern(
                "Kata Acak",
                IkonVektor.buat(IkonVektor.Jenis.ACAK, 15, TemaBiru.TEKS_TERANG),
                TemaBiru.TOMBOL_AKSEN,
                TemaBiru.TOMBOL_AKSEN_HOVER,
                TemaBiru.TEKS_TERANG,
                TemaBiru.FONT_TOMBOL,
                12
        );
        btnKataAcak.setToolTipText("Tampilkan kosakata acak dari kamus (Ctrl+R)");

        btnBersihkan = new TombolModern(
                "Bersihkan",
                IkonVektor.buat(IkonVektor.Jenis.BERSIHKAN, 14, TemaBiru.TEKS_UTAMA),
                TemaBiru.TOMBOL_SEKUNDER,
                TemaBiru.TOMBOL_SEKUNDER_HOVER,
                TemaBiru.TEKS_UTAMA,
                TemaBiru.FONT_TOMBOL,
                12
        );
        btnBersihkan.setToolTipText("Kosongkan input dan hasil (Ctrl+L atau Esc)");

        pnlTombolUtama.add(btnTerjemahkan);
        pnlTombolUtama.add(btnKataAcak);
        pnlTombolUtama.add(btnBersihkan);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 14, 0);
        pnlForm.add(pnlTombolUtama, c);

        // Kartu Hasil Terjemahan (visual berbeda & jelas dari panel input)
        pnlHasilKartu = new PanelMembulat(new BorderLayout(0, 8), 16, TemaBiru.PANEL_SEKUNDER, TemaBiru.GARIS_HALUS);
        pnlHasilKartu.setBorder(TemaBiru.padding(14, 16, 16, 16));

        JPanel pnlHeaderHasil = new JPanel(new BorderLayout());
        pnlHeaderHasil.setOpaque(false);

        JPanel pnlLabelHasil = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlLabelHasil.setOpaque(false);
        JLabel lblTerjemahan = new JLabel("Terjemahan (Bahasa Indonesia)");
        lblTerjemahan.setFont(TemaBiru.FONT_LABEL);
        lblTerjemahan.setForeground(TemaBiru.NAVY_GELAP);

        lblKataTerpilih = new JLabel("");
        lblKataTerpilih.setFont(TemaBiru.FONT_KECIL_BOLD);
        lblKataTerpilih.setForeground(TemaBiru.TEKS_SEKUNDER);

        pnlLabelHasil.add(lblTerjemahan);
        pnlLabelHasil.add(lblKataTerpilih);

        JPanel pnlAksiHasil = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlAksiHasil.setOpaque(false);

        btnSalin = new TombolModern(
                "Salin",
                IkonVektor.buat(IkonVektor.Jenis.SALIN, 13, TemaBiru.TEKS_UTAMA),
                TemaBiru.PANEL_UTAMA,
                TemaBiru.AKSEN_BIRU,
                TemaBiru.TEKS_UTAMA,
                TemaBiru.FONT_KECIL_BOLD,
                10
        );
        btnSalin.setBorder(TemaBiru.padding(6, 11, 6, 11));
        btnSalin.setToolTipText("Salin terjemahan ke clipboard (Ctrl+Shift+C)");

        btnFavorit = new TombolModern(
                "Favorit",
                IkonVektor.buat(IkonVektor.Jenis.BINTANG_KOSONG, 14, TemaBiru.NAVY_GELAP),
                TemaBiru.PANEL_UTAMA,
                TemaBiru.AKSEN_BIRU,
                TemaBiru.TEKS_UTAMA,
                TemaBiru.FONT_KECIL_BOLD,
                10
        );
        btnFavorit.setBorder(TemaBiru.padding(6, 11, 6, 11));
        btnFavorit.setToolTipText("Simpan atau hapus dari daftar favorit (Ctrl+D)");

        pnlAksiHasil.add(btnSalin);
        pnlAksiHasil.add(btnFavorit);

        pnlHeaderHasil.add(pnlLabelHasil, BorderLayout.WEST);
        pnlHeaderHasil.add(pnlAksiHasil, BorderLayout.EAST);

        txtTerjemahan = new JTextField();
        txtTerjemahan.setFont(TemaBiru.FONT_HASIL);
        txtTerjemahan.setEditable(false);
        txtTerjemahan.setOpaque(false);
        txtTerjemahan.setForeground(TemaBiru.TEKS_UTAMA);
        txtTerjemahan.setBorder(TemaBiru.padding(6, 2, 4, 2));
        txtTerjemahan.setToolTipText("Hasil terjemahan Bahasa Indonesia");

        pnlHasilKartu.add(pnlHeaderHasil, BorderLayout.NORTH);
        pnlHasilKartu.add(txtTerjemahan, BorderLayout.CENTER);

        c.gridy = 3;
        c.weighty = 1.0;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 12, 0);
        pnlForm.add(pnlHasilKartu, c);

        // Panel Notifikasi / Peringatan
        pnlPesan = new PanelMembulat(new BorderLayout(), 12, TemaBiru.STATUS_INFO_BG, TemaBiru.STATUS_INFO_GARIS);
        pnlPesan.setPreferredSize(new Dimension(420, 44));
        pnlPesan.setBorder(TemaBiru.padding(6, 12, 6, 12));
        lblPeringatan = new JLabel("", SwingConstants.CENTER);
        lblPeringatan.setFont(TemaBiru.FONT_ISI);
        pnlPesan.add(lblPeringatan, BorderLayout.CENTER);
        setStatusNetral("Masukkan kata Bahasa Inggris lalu tekan Terjemahkan.");

        c.gridy = 4;
        c.weighty = 0.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 0);
        pnlForm.add(pnlPesan, c);

        kartuUtama.add(pnlForm, BorderLayout.CENTER);

        // Kanan: Sidebar Riwayat Pencarian Terbaru
        PanelMembulat kartuRiwayat = new PanelMembulat(new BorderLayout(0, 10), 18, TemaBiru.PANEL_UTAMA, TemaBiru.GARIS_HALUS);
        kartuRiwayat.setBorder(TemaBiru.padding(18, 16, 16, 16));
        kartuRiwayat.setPreferredSize(new Dimension(250, 0));

        JPanel pnlHeaderRiwayat = new JPanel(new BorderLayout());
        pnlHeaderRiwayat.setOpaque(false);
        JLabel lblJudulRiwayat = new JLabel(
                "Riwayat Terbaru",
                IkonVektor.buat(IkonVektor.Jenis.RIWAYAT, 15, TemaBiru.NAVY_GELAP),
                SwingConstants.LEFT
        );
        lblJudulRiwayat.setFont(TemaBiru.FONT_SECTION);
        lblJudulRiwayat.setForeground(TemaBiru.NAVY_GELAP);

        lblJumlahRiwayatRingkas = new JLabel("0 item");
        lblJumlahRiwayatRingkas.setFont(TemaBiru.FONT_KECIL_BOLD);
        lblJumlahRiwayatRingkas.setForeground(TemaBiru.TEKS_SEKUNDER);
        pnlHeaderRiwayat.add(lblJudulRiwayat, BorderLayout.WEST);
        pnlHeaderRiwayat.add(lblJumlahRiwayatRingkas, BorderLayout.EAST);

        modelRiwayatRingkas = new DefaultListModel<>();
        listRiwayatRingkas = new JList<>(modelRiwayatRingkas);
        listRiwayatRingkas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listRiwayatRingkas.setCellRenderer(new RendererEntriKamus(true));
        listRiwayatRingkas.setBackground(TemaBiru.PANEL_BARIS_GENAP);
        listRiwayatRingkas.setToolTipText("Klik kata pada riwayat untuk mencari kembali");

        JScrollPane scrollRiwayatRingkas = buatScrollPaneBiru(listRiwayatRingkas);

        JPanel pnlAksiRiwayatRingkas = new JPanel(new GridLayout(1, 2, 8, 0));
        pnlAksiRiwayatRingkas.setOpaque(false);

        btnLihatSemuaRiwayat = new TombolModern(
                "Semua",
                IkonVektor.buat(IkonVektor.Jenis.DAFTAR, 13, TemaBiru.TEKS_UTAMA),
                TemaBiru.PANEL_SEKUNDER,
                TemaBiru.AKSEN_BIRU,
                TemaBiru.TEKS_UTAMA,
                TemaBiru.FONT_KECIL_BOLD,
                10
        );
        btnLihatSemuaRiwayat.setBorder(TemaBiru.padding(7, 8, 7, 8));

        btnHapusRiwayatRingkas = new TombolModern(
                "Hapus",
                IkonVektor.buat(IkonVektor.Jenis.HAPUS, 13, TemaBiru.TEKS_BAHAYA),
                TemaBiru.TOMBOL_BAHAYA_SOFT,
                TemaBiru.TOMBOL_BAHAYA_HOVER,
                TemaBiru.TEKS_BAHAYA,
                TemaBiru.FONT_KECIL_BOLD,
                10
        );
        btnHapusRiwayatRingkas.setBorder(TemaBiru.padding(7, 8, 7, 8));

        pnlAksiRiwayatRingkas.add(btnLihatSemuaRiwayat);
        pnlAksiRiwayatRingkas.add(btnHapusRiwayatRingkas);

        kartuRiwayat.add(pnlHeaderRiwayat, BorderLayout.NORTH);
        kartuRiwayat.add(scrollRiwayatRingkas, BorderLayout.CENTER);
        kartuRiwayat.add(pnlAksiRiwayatRingkas, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.68;
        gbc.insets = new Insets(0, 0, 0, 14);
        halaman.add(kartuUtama, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.32;
        gbc.insets = new Insets(0, 0, 0, 0);
        halaman.add(kartuRiwayat, gbc);

        return halaman;
    }

    private JPanel buatHalamanKosakata() {
        PanelMembulat kartu = new PanelMembulat(new BorderLayout(0, 12), 18, TemaBiru.PANEL_UTAMA, TemaBiru.GARIS_HALUS);
        kartu.setBorder(TemaBiru.padding(18, 20, 18, 20));

        // Baris atas: Judul + Filter + Tombol Aksi
        JPanel pnlAtas = new JPanel(new BorderLayout(0, 10));
        pnlAtas.setOpaque(false);

        JPanel pnlJudul = new JPanel(new BorderLayout());
        pnlJudul.setOpaque(false);
        JLabel lblJudul = new JLabel("Daftar Seluruh Kosakata (Inggris \u2192 Indonesia)");
        lblJudul.setFont(TemaBiru.FONT_SECTION);
        lblJudul.setForeground(TemaBiru.NAVY_GELAP);

        lblInfoKosakata = new JLabel("Menampilkan 120 dari 120 kosakata");
        lblInfoKosakata.setFont(TemaBiru.FONT_KECIL_BOLD);
        lblInfoKosakata.setForeground(TemaBiru.TEKS_SEKUNDER);

        pnlJudul.add(lblJudul, BorderLayout.WEST);
        pnlJudul.add(lblInfoKosakata, BorderLayout.EAST);

        JPanel pnlFilterBar = new JPanel(new BorderLayout(10, 0));
        pnlFilterBar.setOpaque(false);

        PanelMembulat pnlKotakFilter = new PanelMembulat(new BorderLayout(8, 0), 12, TemaBiru.PANEL_INPUT, TemaBiru.GARIS_HALUS);
        pnlKotakFilter.setBorder(TemaBiru.padding(5, 10, 5, 10));
        JLabel lblIkonFilter = new JLabel(
                "Filter:",
                IkonVektor.buat(IkonVektor.Jenis.CARI, 14, TemaBiru.NAVY_GELAP),
                SwingConstants.LEFT
        );
        lblIkonFilter.setFont(TemaBiru.FONT_KECIL_BOLD);
        lblIkonFilter.setForeground(TemaBiru.TEKS_SEKUNDER);
        txtFilterKosakata = new JTextField();
        txtFilterKosakata.setFont(TemaBiru.FONT_ISI);
        txtFilterKosakata.setForeground(TemaBiru.TEKS_UTAMA);
        txtFilterKosakata.setCaretColor(TemaBiru.NAVY_GELAP);
        txtFilterKosakata.setOpaque(false);
        txtFilterKosakata.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        txtFilterKosakata.setToolTipText("Ketik kata Inggris atau Indonesia untuk menyaring daftar kosakata");
        pnlKotakFilter.add(lblIkonFilter, BorderLayout.WEST);
        pnlKotakFilter.add(txtFilterKosakata, BorderLayout.CENTER);

        JPanel pnlTombolTabel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlTombolTabel.setOpaque(false);

        btnGunakanKosakata = new TombolModern(
                "Terjemahkan",
                IkonVektor.buat(IkonVektor.Jenis.CARI, 13, TemaBiru.TEKS_TERANG),
                TemaBiru.TOMBOL_UTAMA,
                TemaBiru.TOMBOL_UTAMA_HOVER,
                TemaBiru.TEKS_TERANG,
                TemaBiru.FONT_KECIL_BOLD,
                10
        );
        btnGunakanKosakata.setBorder(TemaBiru.padding(8, 12, 8, 12));

        btnFavoritDariTabel = new TombolModern(
                "Toggle Favorit",
                IkonVektor.buat(IkonVektor.Jenis.BINTANG_ISI, 13, TemaBiru.TEKS_UTAMA),
                TemaBiru.PANEL_SEKUNDER,
                TemaBiru.AKSEN_BIRU,
                TemaBiru.TEKS_UTAMA,
                TemaBiru.FONT_KECIL_BOLD,
                10
        );
        btnFavoritDariTabel.setBorder(TemaBiru.padding(8, 12, 8, 12));

        pnlTombolTabel.add(btnGunakanKosakata);
        pnlTombolTabel.add(btnFavoritDariTabel);

        pnlFilterBar.add(pnlKotakFilter, BorderLayout.CENTER);
        pnlFilterBar.add(pnlTombolTabel, BorderLayout.EAST);

        pnlAtas.add(pnlJudul, BorderLayout.NORTH);
        pnlAtas.add(pnlFilterBar, BorderLayout.SOUTH);

        // Tabel kosakata bernuansa biru soft
        String[] kolom = {"No", "Kata (Inggris)", "Terjemahan (Indonesia)", "Status"};
        modelTabelKosakata = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKosakata = new JTable(modelTabelKosakata);
        tblKosakata.setRowHeight(32);
        tblKosakata.setFont(TemaBiru.FONT_ISI);
        tblKosakata.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKosakata.setBackground(TemaBiru.PANEL_BARIS_GENAP);
        tblKosakata.setGridColor(TemaBiru.GARIS_TABEL);
        tblKosakata.setShowVerticalLines(false);
        tblKosakata.setIntercellSpacing(new Dimension(0, 1));
        tblKosakata.setFillsViewportHeight(true);

        // Atur lebar kolom proporsional
        tblKosakata.getColumnModel().getColumn(0).setMaxWidth(55);
        tblKosakata.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblKosakata.getColumnModel().getColumn(3).setMaxWidth(110);
        tblKosakata.getColumnModel().getColumn(3).setPreferredWidth(95);

        // Renderer header navy lembut
        JTableHeader headerTabel = tblKosakata.getTableHeader();
        headerTabel.setReorderingAllowed(false);
        headerTabel.setPreferredSize(new Dimension(0, 34));
        headerTabel.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(TemaBiru.NAVY_GELAP);
                lbl.setForeground(TemaBiru.TEKS_TERANG);
                lbl.setFont(TemaBiru.FONT_TAB);
                lbl.setHorizontalAlignment(column == 0 || column == 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
                lbl.setBorder(TemaBiru.padding(0, 10, 0, 10));
                lbl.setOpaque(true);
                return lbl;
            }
        });

        // Renderer sel bernuansa biru pastel
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(TemaBiru.padding(0, 10, 0, 10));
                lbl.setHorizontalAlignment(column == 0 || column == 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
                lbl.setFont(column == 1 ? TemaBiru.FONT_LABEL : TemaBiru.FONT_ISI);

                if (isSelected) {
                    lbl.setBackground(TemaBiru.TOMBOL_UTAMA);
                    lbl.setForeground(TemaBiru.TEKS_TERANG);
                } else {
                    lbl.setBackground((row % 2 == 0) ? TemaBiru.PANEL_BARIS_GENAP : TemaBiru.PANEL_BARIS_GANJIL);
                    if (column == 3 && "Favorit".equals(String.valueOf(value))) {
                        lbl.setForeground(TemaBiru.BINTANG_FAVORIT);
                        lbl.setFont(TemaBiru.FONT_KECIL_BOLD);
                    } else {
                        lbl.setForeground(TemaBiru.TEKS_UTAMA);
                    }
                }
                return lbl;
            }
        };
        for (int i = 0; i < tblKosakata.getColumnCount(); i++) {
            tblKosakata.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        JScrollPane scrollTabel = buatScrollPaneBiru(tblKosakata);

        JLabel lblPetunjukTabel = new JLabel("Klik ganda pada baris kosakata untuk langsung membuka terjemahannya.");
        lblPetunjukTabel.setFont(TemaBiru.FONT_KECIL);
        lblPetunjukTabel.setForeground(TemaBiru.TEKS_SEKUNDER);

        kartu.add(pnlAtas, BorderLayout.NORTH);
        kartu.add(scrollTabel, BorderLayout.CENTER);
        kartu.add(lblPetunjukTabel, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatHalamanRiwayat() {
        PanelMembulat kartu = new PanelMembulat(new BorderLayout(0, 12), 18, TemaBiru.PANEL_UTAMA, TemaBiru.GARIS_HALUS);
        kartu.setBorder(TemaBiru.padding(18, 20, 18, 20));

        JPanel pnlAtas = new JPanel(new BorderLayout());
        pnlAtas.setOpaque(false);

        JPanel pnlJudul = new JPanel(new GridLayout(2, 1, 0, 2));
        pnlJudul.setOpaque(false);
        JLabel lblJudul = new JLabel("Riwayat Pencarian Kosakata");
        lblJudul.setFont(TemaBiru.FONT_SECTION);
        lblJudul.setForeground(TemaBiru.NAVY_GELAP);
        lblInfoRiwayat = new JLabel("Total riwayat: 0 kata");
        lblInfoRiwayat.setFont(TemaBiru.FONT_KECIL);
        lblInfoRiwayat.setForeground(TemaBiru.TEKS_SEKUNDER);
        pnlJudul.add(lblJudul);
        pnlJudul.add(lblInfoRiwayat);

        JPanel pnlTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlTombol.setOpaque(false);

        btnCariDariRiwayat = new TombolModern(
                "Cari Kembali",
                IkonVektor.buat(IkonVektor.Jenis.CARI, 14, TemaBiru.TEKS_TERANG),
                TemaBiru.TOMBOL_UTAMA,
                TemaBiru.TOMBOL_UTAMA_HOVER,
                TemaBiru.TEKS_TERANG,
                TemaBiru.FONT_TOMBOL,
                10
        );

        btnHapusRiwayat = new TombolModern(
                "Hapus Riwayat",
                IkonVektor.buat(IkonVektor.Jenis.HAPUS, 14, TemaBiru.TEKS_BAHAYA),
                TemaBiru.TOMBOL_BAHAYA_SOFT,
                TemaBiru.TOMBOL_BAHAYA_HOVER,
                TemaBiru.TEKS_BAHAYA,
                TemaBiru.FONT_TOMBOL,
                10
        );

        pnlTombol.add(btnCariDariRiwayat);
        pnlTombol.add(btnHapusRiwayat);

        pnlAtas.add(pnlJudul, BorderLayout.WEST);
        pnlAtas.add(pnlTombol, BorderLayout.EAST);

        modelRiwayatLengkap = new DefaultListModel<>();
        listRiwayat = new JList<>(modelRiwayatLengkap);
        listRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listRiwayat.setCellRenderer(new RendererEntriKamus(false));
        listRiwayat.setBackground(TemaBiru.PANEL_BARIS_GENAP);

        JScrollPane scroll = buatScrollPaneBiru(listRiwayat);

        JLabel lblInfoKlik = new JLabel("Pilih item lalu klik 'Cari Kembali' atau klik ganda untuk melihat terjemahan di halaman utama.");
        lblInfoKlik.setFont(TemaBiru.FONT_KECIL);
        lblInfoKlik.setForeground(TemaBiru.TEKS_SEKUNDER);

        kartu.add(pnlAtas, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);
        kartu.add(lblInfoKlik, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatHalamanFavorit() {
        PanelMembulat kartu = new PanelMembulat(new BorderLayout(0, 12), 18, TemaBiru.PANEL_UTAMA, TemaBiru.GARIS_HALUS);
        kartu.setBorder(TemaBiru.padding(18, 20, 18, 20));

        JPanel pnlAtas = new JPanel(new BorderLayout());
        pnlAtas.setOpaque(false);

        JPanel pnlJudul = new JPanel(new GridLayout(2, 1, 0, 2));
        pnlJudul.setOpaque(false);
        JLabel lblJudul = new JLabel("Daftar Kata Favorit");
        lblJudul.setFont(TemaBiru.FONT_SECTION);
        lblJudul.setForeground(TemaBiru.NAVY_GELAP);
        lblInfoFavorit = new JLabel("Total favorit: 0 kata");
        lblInfoFavorit.setFont(TemaBiru.FONT_KECIL);
        lblInfoFavorit.setForeground(TemaBiru.TEKS_SEKUNDER);
        pnlJudul.add(lblJudul);
        pnlJudul.add(lblInfoFavorit);

        JPanel pnlTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlTombol.setOpaque(false);

        btnCariDariFavorit = new TombolModern(
                "Buka di Kamus",
                IkonVektor.buat(IkonVektor.Jenis.CARI, 14, TemaBiru.TEKS_TERANG),
                TemaBiru.TOMBOL_UTAMA,
                TemaBiru.TOMBOL_UTAMA_HOVER,
                TemaBiru.TEKS_TERANG,
                TemaBiru.FONT_TOMBOL,
                10
        );

        btnHapusFavorit = new TombolModern(
                "Hapus Terpilih",
                IkonVektor.buat(IkonVektor.Jenis.HAPUS, 14, TemaBiru.TEKS_BAHAYA),
                TemaBiru.TOMBOL_BAHAYA_SOFT,
                TemaBiru.TOMBOL_BAHAYA_HOVER,
                TemaBiru.TEKS_BAHAYA,
                TemaBiru.FONT_TOMBOL,
                10
        );

        btnHapusSemuaFavorit = new TombolModern(
                "Hapus Semua",
                IkonVektor.buat(IkonVektor.Jenis.BERSIHKAN, 13, TemaBiru.TEKS_UTAMA),
                TemaBiru.TOMBOL_SEKUNDER,
                TemaBiru.TOMBOL_SEKUNDER_HOVER,
                TemaBiru.TEKS_UTAMA,
                TemaBiru.FONT_TOMBOL,
                10
        );

        pnlTombol.add(btnCariDariFavorit);
        pnlTombol.add(btnHapusFavorit);
        pnlTombol.add(btnHapusSemuaFavorit);

        pnlAtas.add(pnlJudul, BorderLayout.WEST);
        pnlAtas.add(pnlTombol, BorderLayout.EAST);

        modelFavorit = new DefaultListModel<>();
        listFavorit = new JList<>(modelFavorit);
        listFavorit.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listFavorit.setCellRenderer(new RendererEntriKamus(false));
        listFavorit.setBackground(TemaBiru.PANEL_BARIS_GENAP);

        JScrollPane scroll = buatScrollPaneBiru(listFavorit);

        JLabel lblInfo = new JLabel("Simpan kata favorit melalui tombol bintang pada halaman Terjemahkan atau Daftar Kosakata.");
        lblInfo.setFont(TemaBiru.FONT_KECIL);
        lblInfo.setForeground(TemaBiru.TEKS_SEKUNDER);

        kartu.add(pnlAtas, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);
        kartu.add(lblInfo, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatHalamanTentang() {
        JPanel halaman = new JPanel(new GridLayout(1, 2, 14, 0));
        halaman.setOpaque(false);

        // Kartu Kiri: Informasi Aplikasi & Struktur Data HashMap
        PanelMembulat kartuHashMap = new PanelMembulat(new BorderLayout(0, 10), 18, TemaBiru.PANEL_UTAMA, TemaBiru.GARIS_HALUS);
        kartuHashMap.setBorder(TemaBiru.padding(18, 18, 18, 18));

        JLabel lblJudulKiri = new JLabel(
                "Tentang Aplikasi & HashMap",
                IkonVektor.buat(IkonVektor.Jenis.BUKU, 16, TemaBiru.NAVY_GELAP),
                SwingConstants.LEFT
        );
        lblJudulKiri.setFont(TemaBiru.FONT_SECTION);
        lblJudulKiri.setForeground(TemaBiru.NAVY_GELAP);

        JPanel pnlIsiKiri = new JPanel(new GridBagLayout());
        pnlIsiKiri.setOpaque(false);
        GridBagConstraints ck = new GridBagConstraints();
        ck.gridx = 0;
        ck.weightx = 1.0;
        ck.fill = GridBagConstraints.BOTH;

        ck.gridy = 0;
        ck.weighty = 0.41;
        ck.insets = new Insets(0, 0, 10, 0);
        pnlIsiKiri.add(buatKartuInfoTeks(
                "Penerapan java.util.HashMap",
                "<html>Menyimpan <b>" + kamusService.getJumlahKosakata()
                        + " kosakata</b> di <b>HashMap&lt;String, String&gt;</b>.<br>"
                        + "&bull; <b>Key</b>: Kosakata Inggris (huruf kecil)<br>"
                        + "&bull; <b>Value</b>: Terjemahan Bahasa Indonesia</html>"
        ), ck);

        ck.gridy = 1;
        ck.weighty = 0.33;
        ck.insets = new Insets(0, 0, 10, 0);
        pnlIsiKiri.add(buatKartuInfoTeks(
                "Operasi Utama Map",
                "<html>&bull; <b>put(k, v)</b>: Mengisi 120 pasangan kata saat mulai.<br>"
                        + "&bull; <b>get(k)</b>: Mencari arti secara instan O(1).<br>"
                        + "&bull; <b>Cek null</b>: Menampilkan <i>\"Kata tidak ada di kamus\"</i>.</html>"
        ), ck);

        PanelMembulat boxStat = new PanelMembulat(new BorderLayout(0, 5), 12, TemaBiru.PANEL_SEKUNDER, TemaBiru.GARIS_HALUS);
        boxStat.setBorder(TemaBiru.padding(10, 14, 10, 14));
        JLabel lblJudulStat = new JLabel("Statistik Kamus Saat Ini");
        lblJudulStat.setFont(TemaBiru.FONT_LABEL);
        lblJudulStat.setForeground(TemaBiru.NAVY_GELAP);
        lblStatistikSesi = new JLabel();
        lblStatistikSesi.setFont(TemaBiru.FONT_ISI);
        lblStatistikSesi.setForeground(TemaBiru.TEKS_UTAMA);
        lblStatistikSesi.setVerticalAlignment(SwingConstants.TOP);
        boxStat.add(lblJudulStat, BorderLayout.NORTH);
        boxStat.add(lblStatistikSesi, BorderLayout.CENTER);
        ck.gridy = 2;
        ck.weighty = 0.26;
        ck.insets = new Insets(0, 0, 0, 0);
        pnlIsiKiri.add(boxStat, ck);

        kartuHashMap.add(lblJudulKiri, BorderLayout.NORTH);
        kartuHashMap.add(pnlIsiKiri, BorderLayout.CENTER);

        // Kartu Kanan: Pintasan Keyboard + Identitas Mahasiswa
        PanelMembulat kartuKanan = new PanelMembulat(new BorderLayout(0, 10), 18, TemaBiru.PANEL_UTAMA, TemaBiru.GARIS_HALUS);
        kartuKanan.setBorder(TemaBiru.padding(18, 18, 18, 18));

        JLabel lblJudulKanan = new JLabel(
                "Pintasan & Identitas Penyusun",
                IkonVektor.buat(IkonVektor.Jenis.INFO, 16, TemaBiru.NAVY_GELAP),
                SwingConstants.LEFT
        );
        lblJudulKanan.setFont(TemaBiru.FONT_SECTION);
        lblJudulKanan.setForeground(TemaBiru.NAVY_GELAP);

        JPanel pnlIsiKanan = new JPanel(new GridBagLayout());
        pnlIsiKanan.setOpaque(false);
        GridBagConstraints cr = new GridBagConstraints();
        cr.gridx = 0;
        cr.weightx = 1.0;
        cr.fill = GridBagConstraints.BOTH;

        cr.gridy = 0;
        cr.weighty = 0.56;
        cr.insets = new Insets(0, 0, 10, 0);
        pnlIsiKanan.add(buatKartuInfoTeks(
                "Pintasan Keyboard",
                "<html>&bull; <b>Enter</b>: Terjemahkan kata<br>"
                        + "&bull; <b>Ctrl + R</b>: Tampilkan kata acak<br>"
                        + "&bull; <b>Ctrl + Shift + C</b>: Salin hasil terjemahan<br>"
                        + "&bull; <b>Ctrl + D</b>: Tambah / hapus kata favorit<br>"
                        + "&bull; <b>Ctrl + L / Esc</b>: Bersihkan input &amp; hasil<br>"
                        + "&bull; <b>Ctrl + 1..5</b>: Pindah halaman menu</html>"
        ), cr);

        cr.gridy = 1;
        cr.weighty = 0.44;
        cr.insets = new Insets(0, 0, 0, 0);
        pnlIsiKanan.add(buatKartuInfoTeks(
                "Identitas Mahasiswa (Informatika UMM)",
                "<html><b>1. Fajar Aisyah Al Kusuma</b><br>"
                        + "NIM: 202510370110236<br><br>"
                        + "<b>2. Anabela Salmaa Niafah</b><br>"
                        + "NIM: 202510370110295</html>"
        ), cr);

        kartuKanan.add(lblJudulKanan, BorderLayout.NORTH);
        kartuKanan.add(pnlIsiKanan, BorderLayout.CENTER);

        halaman.add(kartuHashMap);
        halaman.add(kartuKanan);
        return halaman;
    }

    private PanelMembulat buatKartuInfoTeks(String judul, String isiHtml) {
        PanelMembulat kotak = new PanelMembulat(new BorderLayout(0, 6), 12, TemaBiru.PANEL_SEKUNDER, TemaBiru.GARIS_HALUS);
        kotak.setBorder(TemaBiru.padding(12, 14, 12, 14));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(TemaBiru.FONT_LABEL);
        lblJudul.setForeground(TemaBiru.NAVY_GELAP);

        JLabel lblIsi = new JLabel(isiHtml);
        lblIsi.setFont(TemaBiru.FONT_ISI);
        lblIsi.setForeground(TemaBiru.TEKS_UTAMA);
        lblIsi.setVerticalAlignment(SwingConstants.TOP);

        kotak.add(lblJudul, BorderLayout.NORTH);
        kotak.add(lblIsi, BorderLayout.CENTER);
        return kotak;
    }

    private JPanel buatFooter() {
        JPanel pnlFooter = new JPanel(new BorderLayout(12, 0));
        pnlFooter.setBackground(TemaBiru.PANEL_SEKUNDER);
        pnlFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, TemaBiru.GARIS_HALUS),
                TemaBiru.padding(10, 20, 10, 20)
        ));

        JLabel lblKiri = new JLabel("Struktur Data (HashMap) \u2022 Program Studi Informatika UMM");
        lblKiri.setFont(TemaBiru.FONT_KECIL_BOLD);
        lblKiri.setForeground(TemaBiru.NAVY_GELAP);

        JLabel lblMahasiswa = new JLabel(
                "Fajar Aisyah Al Kusuma (202510370110236)  |  Anabela Salmaa Niafah (202510370110295)"
        );
        lblMahasiswa.setFont(TemaBiru.FONT_KECIL);
        lblMahasiswa.setForeground(TemaBiru.TEKS_UTAMA);

        pnlFooter.add(lblKiri, BorderLayout.WEST);
        pnlFooter.add(lblMahasiswa, BorderLayout.EAST);
        return pnlFooter;
    }

    private JScrollPane buatScrollPaneBiru(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBackground(TemaBiru.PANEL_SEKUNDER);
        scroll.getViewport().setBackground(TemaBiru.PANEL_BARIS_GENAP);
        scroll.setBorder(BorderFactory.createLineBorder(TemaBiru.GARIS_HALUS, 1));
        scroll.getVerticalScrollBar().setUI(buatScrollBarBiru());
        scroll.getHorizontalScrollBar().setUI(buatScrollBarBiru());
        if (view instanceof JTable) {
            JPanel sudutKanan = new JPanel();
            sudutKanan.setBackground(TemaBiru.NAVY_GELAP);
            scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, sudutKanan);
        }
        return scroll;
    }

    private BasicScrollBarUI buatScrollBarBiru() {
        return new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = TemaBiru.AKSEN_BIRU;
                this.trackColor = TemaBiru.PANEL_SEKUNDER;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return tombolScrollKosong();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return tombolScrollKosong();
            }

            private JButton tombolScrollKosong() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        };
    }

    private void aturEventListener() {
        btnTerjemahkan.addActionListener(e -> prosesTerjemahan());
        btnKataAcak.addActionListener(e -> tampilkanKataAcak());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        btnSalin.addActionListener(e -> salinTerjemahan());
        btnFavorit.addActionListener(e -> toggleFavoritAktif());

        // Highlight border fokus pada kolom input
        txtKata.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                pnlInputKata.setWarnaGaris(TemaBiru.GARIS_FOKUS);
            }

            @Override
            public void focusLost(FocusEvent e) {
                pnlInputKata.setWarnaGaris(TemaBiru.GARIS_HALUS);
            }
        });

        // Sidebar Riwayat Ringkas
        listRiwayatRingkas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                EntriKamus dipilih = listRiwayatRingkas.getSelectedValue();
                if (dipilih != null) {
                    cariDariEntri(dipilih);
                }
            }
        });
        btnLihatSemuaRiwayat.addActionListener(e -> pilihHalaman(HALAMAN_RIWAYAT));
        btnHapusRiwayatRingkas.addActionListener(e -> hapusSemuaRiwayat());

        // Halaman Daftar Kosakata: filter real-time & klik ganda
        txtFilterKosakata.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { muatTabelKosakata(); }
            @Override
            public void removeUpdate(DocumentEvent e) { muatTabelKosakata(); }
            @Override
            public void changedUpdate(DocumentEvent e) { muatTabelKosakata(); }
        });

        tblKosakata.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    gunakanKosakataTerpilih();
                }
            }
        });
        btnGunakanKosakata.addActionListener(e -> gunakanKosakataTerpilih());
        btnFavoritDariTabel.addActionListener(e -> toggleFavoritDariTabel());

        // Halaman Riwayat Lengkap
        listRiwayat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    bukaDariListRiwayat();
                }
            }
        });
        btnCariDariRiwayat.addActionListener(e -> bukaDariListRiwayat());
        btnHapusRiwayat.addActionListener(e -> hapusSemuaRiwayat());

        // Halaman Kata Favorit
        listFavorit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    bukaDariListFavorit();
                }
            }
        });
        btnCariDariFavorit.addActionListener(e -> bukaDariListFavorit());
        btnHapusFavorit.addActionListener(e -> hapusFavoritTerpilih());
        btnHapusSemuaFavorit.addActionListener(e -> hapusSemuaFavorit());
    }

    private void aturPintasanKeyboard() {
        JComponent root = getRootPane();
        int ctrl = InputEvent.CTRL_DOWN_MASK;

        daftarShortcut(root, "bersihkanCtrlL", KeyStroke.getKeyStroke(KeyEvent.VK_L, ctrl), this::bersihkanForm);
        daftarShortcut(root, "bersihkanEsc", KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), this::bersihkanForm);
        daftarShortcut(root, "kataAcak", KeyStroke.getKeyStroke(KeyEvent.VK_R, ctrl), this::tampilkanKataAcak);
        daftarShortcut(root, "salinHasil", KeyStroke.getKeyStroke(KeyEvent.VK_C, ctrl | InputEvent.SHIFT_DOWN_MASK), this::salinTerjemahan);
        daftarShortcut(root, "toggleFavorit", KeyStroke.getKeyStroke(KeyEvent.VK_D, ctrl), this::toggleFavoritAktif);

        daftarShortcut(root, "tab1", KeyStroke.getKeyStroke(KeyEvent.VK_1, ctrl), () -> pilihHalaman(HALAMAN_TERJEMAHKAN));
        daftarShortcut(root, "tab2", KeyStroke.getKeyStroke(KeyEvent.VK_2, ctrl), () -> pilihHalaman(HALAMAN_KOSAKATA));
        daftarShortcut(root, "tab3", KeyStroke.getKeyStroke(KeyEvent.VK_3, ctrl), () -> pilihHalaman(HALAMAN_RIWAYAT));
        daftarShortcut(root, "tab4", KeyStroke.getKeyStroke(KeyEvent.VK_4, ctrl), () -> pilihHalaman(HALAMAN_FAVORIT));
        daftarShortcut(root, "tab5", KeyStroke.getKeyStroke(KeyEvent.VK_5, ctrl), () -> pilihHalaman(HALAMAN_TENTANG));
    }

    private void daftarShortcut(JComponent root, String nama, KeyStroke keyStroke, Runnable aksi) {
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(keyStroke, nama);
        root.getActionMap().put(nama, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aksi.run();
            }
        });
    }

    /**
     * Berpindah antar halaman navigasi dan memperbarui gaya tombol aktif.
     */
    public void pilihHalaman(String namaHalaman) {
        this.halamanAktif = namaHalaman;
        cardLayout.show(pnlKonten, namaHalaman);

        for (Map.Entry<String, TombolModern> entry : tombolNavigasi.entrySet()) {
            boolean aktif = entry.getKey().equals(namaHalaman);
            TombolModern btn = entry.getValue();
            IkonVektor.Jenis jenis = ikonNavigasi.get(entry.getKey());
            if (aktif) {
                btn.setIcon(IkonVektor.buat(jenis, 14, TemaBiru.TEKS_TERANG));
                btn.setSkemaWarna(TemaBiru.TOMBOL_UTAMA, TemaBiru.TOMBOL_UTAMA_HOVER, TemaBiru.TEKS_TERANG, TemaBiru.NAVY_GELAP);
            } else {
                btn.setIcon(IkonVektor.buat(jenis, 14, TemaBiru.TEKS_UTAMA));
                btn.setSkemaWarna(TemaBiru.PANEL_UTAMA, TemaBiru.AKSEN_BIRU, TemaBiru.TEKS_UTAMA, TemaBiru.GARIS_HALUS);
            }
        }

        if (HALAMAN_TERJEMAHKAN.equals(namaHalaman)) {
            txtKata.requestFocusInWindow();
        } else if (HALAMAN_KOSAKATA.equals(namaHalaman)) {
            muatTabelKosakata();
        }
    }

    /**
     * Menjalankan pencarian terjemahan melalui KamusService (HashMap.get),
     * memperbarui riwayat, dan menangani Exception untuk input kosong atau null.
     */
    public void prosesTerjemahan() {
        String kataInput = txtKata.getText();

        try {
            String kataKunci = kamusService.normalisasiKata(kataInput);
            String arti = kamusService.cariTerjemahan(kataInput);

            tampilkanHasilBerhasil(kataKunci, arti, "Terjemahan ditemukan untuk \"" + kataKunci + "\".");
            riwayatFavoritService.tambahRiwayat(kataKunci, arti);
            perbaruiSemuaTampilanKoleksi();
        } catch (IllegalArgumentException ex) {
            resetKotakTerjemahan();
            setStatusPeringatan(ex.getMessage());
            txtKata.requestFocusInWindow();
        } catch (KataTidakDitemukanException ex) {
            // Penanganan wajib ketika hasil HashMap.get(k) bernilai null
            resetKotakTerjemahan();
            setStatusError(ex.getMessage());
            txtKata.requestFocusInWindow();
        } catch (Exception ex) {
            resetKotakTerjemahan();
            setStatusError("Terjadi kesalahan saat memproses pencarian.");
        }
    }

    /**
     * Menampilkan satu pasangan kosakata acak dari HashMap.
     */
    public void tampilkanKataAcak() {
        pilihHalaman(HALAMAN_TERJEMAHKAN);
        EntriKamus acak = kamusService.ambilKataAcak();
        txtKata.setText(acak.getKataInggris());
        tampilkanHasilBerhasil(
                acak.getKataInggris(),
                acak.getTerjemahan(),
                "Kata acak ditampilkan: \"" + acak.getKataInggris() + "\" \u2192 \"" + acak.getTerjemahan() + "\"."
        );
        riwayatFavoritService.tambahRiwayat(acak.getKataInggris(), acak.getTerjemahan());
        perbaruiSemuaTampilanKoleksi();
    }

    /**
     * Menyalin teks hasil terjemahan ke clipboard sistem dan menampilkan notifikasi.
     */
    public void salinTerjemahan() {
        String hasil = txtTerjemahan.getText();
        if (hasil == null || hasil.trim().isEmpty()) {
            setStatusPeringatan("Belum ada hasil terjemahan untuk disalin.");
            return;
        }
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(hasil), null);
            setStatusSukses("Terjemahan \"" + hasil + "\" berhasil disalin ke clipboard.");
        } catch (Exception ex) {
            setStatusPeringatan("Clipboard sistem tidak tersedia pada lingkungan ini.");
        }
    }

    /**
     * Menambah atau menghapus kata yang sedang ditampilkan ke daftar favorit.
     */
    public void toggleFavoritAktif() {
        String arti = txtTerjemahan.getText();
        if (kataAktifSaatIni.isEmpty() || arti == null || arti.trim().isEmpty()) {
            setStatusPeringatan("Terjemahkan kata terlebih dahulu sebelum menambahkannya ke favorit.");
            return;
        }

        boolean jadiFavorit = riwayatFavoritService.toggleFavorit(kataAktifSaatIni, arti);
        perbaruiTombolFavorit();
        perbaruiSemuaTampilanKoleksi();

        if (jadiFavorit) {
            setStatusSukses("\"" + kataAktifSaatIni + "\" ditambahkan ke daftar favorit.");
        } else {
            setStatusNetral("\"" + kataAktifSaatIni + "\" dihapus dari daftar favorit.");
        }
    }

    /**
     * Mengosongkan input, hasil terjemahan, dan mengembalikan banner ke kondisi awal.
     */
    public void bersihkanForm() {
        txtKata.setText("");
        resetKotakTerjemahan();
        setStatusNetral("Masukkan kata Bahasa Inggris lalu tekan Terjemahkan.");
        txtKata.requestFocusInWindow();
    }

    public void hapusSemuaRiwayat() {
        riwayatFavoritService.hapusSemuaRiwayat();
        perbaruiSemuaTampilanKoleksi();
        setStatusNetral("Seluruh riwayat pencarian telah dihapus.");
    }

    private void cariDariEntri(EntriKamus entri) {
        if (entri == null) {
            return;
        }
        pilihHalaman(HALAMAN_TERJEMAHKAN);
        txtKata.setText(entri.getKataInggris());
        prosesTerjemahan();
    }

    private void gunakanKosakataTerpilih() {
        int baris = tblKosakata.getSelectedRow();
        if (baris < 0) {
            return;
        }
        String kata = String.valueOf(modelTabelKosakata.getValueAt(baris, 1));
        pilihHalaman(HALAMAN_TERJEMAHKAN);
        txtKata.setText(kata);
        prosesTerjemahan();
    }

    private void toggleFavoritDariTabel() {
        int baris = tblKosakata.getSelectedRow();
        if (baris < 0) {
            return;
        }
        String kata = String.valueOf(modelTabelKosakata.getValueAt(baris, 1));
        String arti = String.valueOf(modelTabelKosakata.getValueAt(baris, 2));
        riwayatFavoritService.toggleFavorit(kata, arti);
        perbaruiTombolFavorit();
        perbaruiSemuaTampilanKoleksi();
    }

    private void bukaDariListRiwayat() {
        EntriKamus dipilih = listRiwayat.getSelectedValue();
        if (dipilih != null) {
            cariDariEntri(dipilih);
        }
    }

    private void bukaDariListFavorit() {
        EntriKamus dipilih = listFavorit.getSelectedValue();
        if (dipilih != null) {
            cariDariEntri(dipilih);
        }
    }

    private void hapusFavoritTerpilih() {
        EntriKamus dipilih = listFavorit.getSelectedValue();
        if (dipilih == null) {
            return;
        }
        riwayatFavoritService.hapusFavorit(dipilih.getKataInggris());
        perbaruiTombolFavorit();
        perbaruiSemuaTampilanKoleksi();
    }

    private void hapusSemuaFavorit() {
        riwayatFavoritService.hapusSemuaFavorit();
        perbaruiTombolFavorit();
        perbaruiSemuaTampilanKoleksi();
    }

    private void tampilkanHasilBerhasil(String kataKunci, String arti, String pesanStatus) {
        this.kataAktifSaatIni = kataKunci;
        lblKataTerpilih.setText("(" + kataKunci + ")");
        txtTerjemahan.setText(arti);
        pnlHasilKartu.setWarnaPanel(TemaBiru.HASIL_SUKSES_BG, TemaBiru.HASIL_SUKSES_GARIS);
        perbaruiTombolFavorit();
        setStatusSukses(pesanStatus);
    }

    private void resetKotakTerjemahan() {
        this.kataAktifSaatIni = "";
        lblKataTerpilih.setText("");
        txtTerjemahan.setText("");
        pnlHasilKartu.setWarnaPanel(TemaBiru.PANEL_SEKUNDER, TemaBiru.GARIS_HALUS);
        perbaruiTombolFavorit();
    }

    private void perbaruiTombolFavorit() {
        boolean sudahFavorit = !kataAktifSaatIni.isEmpty() && riwayatFavoritService.isFavorit(kataAktifSaatIni);
        if (sudahFavorit) {
            btnFavorit.setIcon(IkonVektor.buat(IkonVektor.Jenis.BINTANG_ISI, 14, TemaBiru.BINTANG_FAVORIT));
            btnFavorit.setText("Tersimpan");
            btnFavorit.setSkemaWarna(TemaBiru.FAVORIT_AKTIF_BG, TemaBiru.FAVORIT_AKTIF_HOVER, TemaBiru.TEKS_UTAMA, TemaBiru.STATUS_WARN_GARIS);
        } else {
            btnFavorit.setIcon(IkonVektor.buat(IkonVektor.Jenis.BINTANG_KOSONG, 14, TemaBiru.NAVY_GELAP));
            btnFavorit.setText("Favorit");
            btnFavorit.setSkemaWarna(TemaBiru.PANEL_UTAMA, TemaBiru.AKSEN_BIRU, TemaBiru.TEKS_UTAMA, TemaBiru.GARIS_HALUS);
        }
    }

    private void perbaruiSemuaTampilanKoleksi() {
        muatListRiwayat();
        muatListFavorit();
        muatTabelKosakata();
        perbaruiStatistikTentang();
    }

    private void muatListRiwayat() {
        List<EntriKamus> daftar = riwayatFavoritService.getDaftarRiwayat();
        modelRiwayatRingkas.clear();
        modelRiwayatLengkap.clear();
        for (EntriKamus item : daftar) {
            modelRiwayatRingkas.addElement(item);
            modelRiwayatLengkap.addElement(item);
        }
        lblJumlahRiwayatRingkas.setText(daftar.size() + " item");
        lblInfoRiwayat.setText("Total riwayat pencarian: " + daftar.size() + " kata");
        btnHapusRiwayatRingkas.setEnabled(!daftar.isEmpty());
        btnHapusRiwayat.setEnabled(!daftar.isEmpty());
    }

    private void muatListFavorit() {
        List<EntriKamus> daftar = riwayatFavoritService.getDaftarFavorit();
        modelFavorit.clear();
        for (EntriKamus item : daftar) {
            modelFavorit.addElement(item);
        }
        lblInfoFavorit.setText("Total kata favorit tersimpan: " + daftar.size() + " kata");
        boolean adaFavorit = !daftar.isEmpty();
        btnHapusFavorit.setEnabled(adaFavorit);
        btnHapusSemuaFavorit.setEnabled(adaFavorit);
        btnCariDariFavorit.setEnabled(adaFavorit);
    }

    private void muatTabelKosakata() {
        String filter = (txtFilterKosakata == null) ? "" : txtFilterKosakata.getText();
        List<EntriKamus> daftar = kamusService.ambilSemuaKosakata(filter);
        modelTabelKosakata.setRowCount(0);

        int nomor = 1;
        for (EntriKamus entri : daftar) {
            String status = riwayatFavoritService.isFavorit(entri.getKataInggris()) ? "Favorit" : "-";
            modelTabelKosakata.addRow(new Object[]{
                    nomor++,
                    entri.getKataInggris(),
                    entri.getTerjemahan(),
                    status
            });
        }
        lblInfoKosakata.setText("Menampilkan " + daftar.size() + " dari " + kamusService.getJumlahKosakata() + " kosakata");
    }

    private void perbaruiStatistikTentang() {
        if (lblStatistikSesi == null) {
            return;
        }
        lblStatistikSesi.setText("<html>Total Kosakata HashMap: <b>" + kamusService.getJumlahKosakata() + " kata</b><br>"
                + "Riwayat Pencarian Sesi: <b>" + riwayatFavoritService.getJumlahRiwayat() + " kata</b><br>"
                + "Kata Favorit Tersimpan: <b>" + riwayatFavoritService.getJumlahFavorit() + " kata</b></html>");
    }

    private void setStatusNetral(String pesan) {
        pnlPesan.setWarnaPanel(TemaBiru.STATUS_INFO_BG, TemaBiru.STATUS_INFO_GARIS);
        lblPeringatan.setFont(TemaBiru.FONT_ISI);
        lblPeringatan.setForeground(TemaBiru.TEKS_UTAMA);
        lblPeringatan.setText(pesan);
    }

    private void setStatusSukses(String pesan) {
        pnlPesan.setWarnaPanel(TemaBiru.STATUS_SUKSES_BG, TemaBiru.STATUS_SUKSES_GARIS);
        lblPeringatan.setFont(TemaBiru.FONT_LABEL);
        lblPeringatan.setForeground(TemaBiru.STATUS_SUKSES_TEKS);
        lblPeringatan.setText(pesan);
    }

    private void setStatusPeringatan(String pesan) {
        pnlPesan.setWarnaPanel(TemaBiru.STATUS_WARN_BG, TemaBiru.STATUS_WARN_GARIS);
        lblPeringatan.setFont(TemaBiru.FONT_LABEL);
        lblPeringatan.setForeground(TemaBiru.STATUS_WARN_TEKS);
        lblPeringatan.setText(pesan);
    }

    private void setStatusError(String pesan) {
        pnlPesan.setWarnaPanel(TemaBiru.STATUS_ERROR_BG, TemaBiru.STATUS_ERROR_GARIS);
        lblPeringatan.setFont(TemaBiru.FONT_LABEL);
        lblPeringatan.setForeground(TemaBiru.STATUS_ERROR_TEKS);
        lblPeringatan.setText(pesan);
    }

    // Getter untuk kebutuhan pengujian otomatis
    public String getHalamanAktif() { return halamanAktif; }
    public JTextField getTxtKata() { return txtKata; }
    public JTextField getTxtTerjemahan() { return txtTerjemahan; }
    public JButton getBtnTerjemahkan() { return btnTerjemahkan; }
    public JButton getBtnKataAcak() { return btnKataAcak; }
    public JButton getBtnBersihkan() { return btnBersihkan; }
    public JButton getBtnSalin() { return btnSalin; }
    public JButton getBtnFavorit() { return btnFavorit; }
    public JLabel getLblPeringatan() { return lblPeringatan; }
    public JList<EntriKamus> getListRiwayatRingkas() { return listRiwayatRingkas; }
    public JList<EntriKamus> getListRiwayat() { return listRiwayat; }
    public JList<EntriKamus> getListFavorit() { return listFavorit; }
    public JButton getBtnHapusRiwayat() { return btnHapusRiwayat; }
    public JButton getBtnHapusFavorit() { return btnHapusFavorit; }
    public JTextField getTxtFilterKosakata() { return txtFilterKosakata; }
    public JTable getTblKosakata() { return tblKosakata; }
    public JLabel getLblInfoKosakata() { return lblInfoKosakata; }
}
