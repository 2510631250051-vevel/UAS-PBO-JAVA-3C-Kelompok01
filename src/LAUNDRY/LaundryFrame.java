package LAUNDRY;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class LaundryFrame extends JFrame {
    private LaundryDAO dao = new LaundryDAO();
    private SistemLaundry sistem = new SistemLaundry();

    private CardLayout rootCardLayout = new CardLayout();
    private JPanel rootPanel = new JPanel(rootCardLayout);

    private CardLayout menuCardLayout = new CardLayout();

    // Area konten dengan latar kanvas biru muda + gelembung sabun lembut
    private JPanel menuContentPanel = new JPanel(menuCardLayout) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0xE3F3FD), 0, h, new Color(0xF2FAFF)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(255, 255, 255, 150));
            g2.fill(new Ellipse2D.Float(w - 230, -90, 330, 330));
            g2.setColor(new Color(255, 255, 255, 120));
            g2.fill(new Ellipse2D.Float(-100, h - 210, 310, 310));
            g2.setColor(new Color(255, 255, 255, 90));
            g2.fill(new Ellipse2D.Float(w * 0.58f, h - 100, 130, 130));
            g2.fill(new Ellipse2D.Float(w * 0.30f, 14, 60, 60));
            g2.dispose();
        }
    };
 
    // Palet Biru Muda Laundry
    private static final String FONT = "Segoe UI";

    // Surface
    private static final Color BG_CANVAS = new Color(0xEAF6FD);
    private static final Color SURFACE_LOWEST = Color.WHITE;
    private static final Color SURFACE_CONTAINER = new Color(0xDDEFFB);
    private static final Color SURFACE_HIGH = new Color(0xCBE5F7);
    private static final Color FIELD_FILL = new Color(0xF0F8FE);

    // Primary (sky blue)
    private static final Color PRIMARY = new Color(0x1E88D6);
    private static final Color PRIMARY_HOVER = new Color(0x1670B3);
    private static final Color PRIMARY_CONTAINER = new Color(0xCFE8FB);
    private static final Color ON_PRIMARY_CONTAINER = new Color(0x001E33);

    // Secondary (navigasi aktif / chip)
    private static final Color SECONDARY_CONTAINER = new Color(0xBFE0F8);
    private static final Color ON_SECONDARY_CONTAINER = new Color(0x0A2540);

    // Tertiary (lavender lembut)
    private static final Color TERTIARY_CONTAINER = new Color(0xE3E1FF);
    private static final Color ON_TERTIARY_CONTAINER = new Color(0x1B1B4A);

    // Sukses / Peringatan / Bahaya
    private static final Color SUCCESS = new Color(0x2E7D4F);
    private static final Color SUCCESS_HOVER = new Color(0x1F633C);
    private static final Color SUCCESS_CONTAINER = new Color(0xC8F0D6);
    private static final Color ON_SUCCESS_CONTAINER = new Color(0x0B3A1E);

    private static final Color WARNING = new Color(0xD98200);
    private static final Color WARNING_HOVER = new Color(0xB36B00);
    private static final Color WARNING_CONTAINER = new Color(0xFFE6B8);
    private static final Color ON_WARNING_CONTAINER = new Color(0x4A2900);

    private static final Color DANGER = new Color(0xBA1A1A);
    private static final Color DANGER_CONTAINER = new Color(0xFFDAD6);
    private static final Color DANGER_CONTAINER_HOVER = new Color(0xF8C4BE);
    private static final Color ON_DANGER_CONTAINER = new Color(0x410002);

    // Teks & garis
    private static final Color TEXT_DARK = new Color(0x10212E);
    private static final Color TEXT_MUTED = new Color(0x46596A);
    private static final Color TEXT_HINT = new Color(0x7A8D9C);
    private static final Color OUTLINE_VARIANT = new Color(0xB7CCDC);
    private static final Color BORDER_SOFT = new Color(0xD2E3F0);

    private static final Color ROW_ALT = new Color(0xF5FAFE);

    // Tombol Navigasi Sidebar (untuk indikator aktif)
    private NavButton navBuat, navAktif, navRiwayat, navLaporan;

    // Komponen Menu 1: Buat Pesanan
    private JLabel lblAutoId, lblEstimasiBiayaLive;
    private JTextField txtNamaPelanggan, txtJenisItem, txtInputPcs, txtInputKg, txtCampurPcs, txtCampurKg, txtDurasiJam;
    private JComboBox<String> cbTipeLayanan, cbStatusBayarAwal;
    private JPanel panelDinamisRincian;
    private CardLayout rincianCardLayout = new CardLayout();

    // Komponen Menu 2: Pesanan Aktif
    private JTable tblAktif;
    private DefaultTableModel modelAktif;
    private JTextField txtCariAktif, txtIdTerpilih;
    private JComboBox<String> cbUpdateStatus, cbUpdateBayar;

    // Komponen Menu 3: Riwayat Selesai
    private JTable tblSelesai;
    private DefaultTableModel modelSelesai;

    // Komponen Menu 4: Ringkasan & Laporan
    private JTable tblLaporan;
    private DefaultTableModel modelLaporan;
    private JLabel lblTotalPendapatanCard, lblTotalAktifCard, lblTotalSelesaiCard;

    public LaundryFrame() {
        setTitle("Vera Laundry Management System");
        setSize(1260, 740);
        setMinimumSize(new Dimension(1080, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        rootPanel.add(createLoginScreen(), "LOGIN");
        rootPanel.add(createMainDashboard(), "DASHBOARD");

        add(rootPanel);
        rootCardLayout.show(rootPanel, "LOGIN");
    }

    // Helper: campur dua warna
    private static Color blend(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl);
    }

    // LOGIN
    private JPanel createLoginScreen() {
        JPanel bgPanel = new JPanel(new GridBagLayout()) {
            private final double[][] BUBBLES = {
                {0.08, 0.16, 130}, {0.20, 0.78, 70}, {0.86, 0.18, 170},
                {0.91, 0.70, 90}, {0.62, 0.90, 54}, {0.34, 0.09, 42}, {0.74, 0.50, 30}, {0.12, 0.50, 36}
            };
            private double phase = 0;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();

                g2.setPaint(new GradientPaint(0, 0, new Color(0x4AAEEF), w, h, new Color(0xBFE6FB)));
                g2.fillRect(0, 0, w, h);

                for (int i = 0; i < BUBBLES.length; i++) {
                    double[] b = BUBBLES[i];
                    float d = (float) b[2];
                    float x = (float) (b[0] * w - d / 2 + Math.cos(phase * 0.8 + i) * 8);
                    float y = (float) (b[1] * h - d / 2 + Math.sin(phase + i * 1.3) * 14);
                    g2.setColor(new Color(255, 255, 255, 60));
                    g2.fill(new Ellipse2D.Float(x, y, d, d));
                    g2.setColor(new Color(255, 255, 255, 140));
                    g2.setStroke(new BasicStroke(1.6f));
                    g2.draw(new Ellipse2D.Float(x, y, d, d));
                    g2.setColor(new Color(255, 255, 255, 190));
                    g2.fill(new Ellipse2D.Float(x + d * 0.2f, y + d * 0.18f, d * 0.16f, d * 0.16f));
                }

                for (int layer = 0; layer < 3; layer++) {
                    Path2D wave = new Path2D.Double();
                    wave.moveTo(0, h);
                    for (int x = 0; x <= w; x += 8) {
                        double y = h * (0.84 + layer * 0.05)
                                + Math.sin(x / (90.0 + layer * 40) + layer * 2 + phase * (1 + layer * 0.4)) * (16 - layer * 3);
                        wave.lineTo(x, y);
                    }
                    wave.lineTo(w, h);
                    wave.closePath();
                    g2.setColor(new Color(255, 255, 255, 50 + layer * 35));
                    g2.fill(wave);
                }
                g2.dispose();
            }
        };

        RoundedPanel loginCard = new RoundedPanel(32, SURFACE_LOWEST, null, true);
        loginCard.setLayout(new BorderLayout(0, 20));
        loginCard.setPreferredSize(new Dimension(460, 480));
        loginCard.setBorder(new EmptyBorder(36, 44, 42, 44));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JPanel badgeIcon = new RoundedPanel(26, PRIMARY_CONTAINER, null);
        badgeIcon.setPreferredSize(new Dimension(68, 68));
        badgeIcon.setMaximumSize(new Dimension(68, 68));
        badgeIcon.setLayout(new GridBagLayout());
        WashIcon washIcon = new WashIcon(PRIMARY, Color.WHITE, PRIMARY_CONTAINER);
        washIcon.setPreferredSize(new Dimension(44, 44));
        badgeIcon.add(washIcon);
        badgeIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("VERA LAUNDRY");
        title.setFont(new Font(FONT, Font.BOLD, 24));
        title.setForeground(PRIMARY_HOVER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sistem Manajemen Operasional & Kasir");
        subtitle.setFont(new Font(FONT, Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(badgeIcon);
        header.add(Box.createVerticalStrut(12));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JPanel form = new JPanel(new GridLayout(4, 1, 0, 6));
        form.setOpaque(false);
        JTextField txtUser = createModernTextField("Masukkan username...");
        JPasswordField txtPass = createModernPasswordField();

        form.add(createFieldLabel("Username"));
        form.add(txtUser);
        form.add(createFieldLabel("Password"));
        form.add(txtPass);

        ModernButton btnLogin = new ModernButton("MASUK", PRIMARY, PRIMARY_HOVER);
        btnLogin.setPreferredSize(new Dimension(0, 48));
        btnLogin.setFont(new Font(FONT, Font.BOLD, 14));

        Runnable aksiLogin = () -> {
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword()).trim();

            if (dao.cekLogin(user, pass)) {
                txtPass.setText("");
                refreshAllData();
                setActiveNav(navBuat);
                menuCardLayout.show(menuContentPanel, "BUAT");
                rootCardLayout.show(rootPanel, "DASHBOARD");
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        };

        btnLogin.addActionListener(e -> aksiLogin.run());
        txtPass.addActionListener(e -> aksiLogin.run());

        loginCard.add(header, BorderLayout.NORTH);
        loginCard.add(form, BorderLayout.CENTER);
        loginCard.add(btnLogin, BorderLayout.SOUTH);

        bgPanel.add(loginCard);
        return bgPanel;
    }

    // DASHBOARD UTAMA
    private JPanel createMainDashboard() {
        JPanel dashboard = new JPanel(new BorderLayout());

        JPanel sidebar = new JPanel(new BorderLayout(0, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, new Color(0xF6FBFF), 0, h, new Color(0xCFE7F9)));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(255, 255, 255, 140));
                g2.fill(new Ellipse2D.Float(w - 90, h - 270, 150, 150));
                g2.setColor(new Color(255, 255, 255, 110));
                g2.fill(new Ellipse2D.Float(-40, h - 190, 110, 110));
                g2.setColor(new Color(255, 255, 255, 90));
                g2.fill(new Ellipse2D.Float(w * 0.5f, h - 330, 44, 44));
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_SOFT),
                new EmptyBorder(24, 16, 24, 16)));

        JPanel brandBox = new JPanel(new BorderLayout(12, 0));
        brandBox.setOpaque(false);
        brandBox.setBorder(new EmptyBorder(0, 6, 14, 6));

        RoundedPanel miniLogo = new RoundedPanel(18, PRIMARY, null);
        miniLogo.setPreferredSize(new Dimension(46, 46));
        miniLogo.setLayout(new GridBagLayout());
        WashIcon miniIcon = new WashIcon(Color.WHITE, PRIMARY, PRIMARY_CONTAINER);
        miniIcon.setPreferredSize(new Dimension(30, 30));
        miniLogo.add(miniIcon);

        JPanel brandText = new JPanel(new GridLayout(2, 1));
        brandText.setOpaque(false);
        JLabel lblBrand = new JLabel("VERA LAUNDRY");
        lblBrand.setFont(new Font(FONT, Font.BOLD, 15));
        lblBrand.setForeground(PRIMARY_HOVER);
        JLabel lblRole = new JLabel("Admin Kasir");
        lblRole.setFont(new Font(FONT, Font.PLAIN, 12));
        lblRole.setForeground(TEXT_MUTED);
        brandText.add(lblBrand);
        brandText.add(lblRole);

        brandBox.add(miniLogo, BorderLayout.WEST);
        brandBox.add(brandText, BorderLayout.CENTER);

        JPanel navWrapper = new JPanel(new BorderLayout());
        navWrapper.setOpaque(false);

        JPanel navList = new JPanel(new GridLayout(4, 1, 0, 8));
        navList.setOpaque(false);

        navBuat = new NavButton("Pesanan Baru", "+");
        navAktif = new NavButton("Daftar Pesanan", "≡");
        navRiwayat = new NavButton("Riwayat Selesai", "✓");
        navLaporan = new NavButton("Ringkasan & Laporan", "▤");

        navBuat.addActionListener(e -> {
            setActiveNav(navBuat);
            lblAutoId.setText(dao.generateNextId());
            menuCardLayout.show(menuContentPanel, "BUAT");
        });
        navAktif.addActionListener(e -> {
            setActiveNav(navAktif);
            loadTabelAktif("");
            menuCardLayout.show(menuContentPanel, "AKTIF");
        });
        navRiwayat.addActionListener(e -> {
            setActiveNav(navRiwayat);
            loadTabelSelesai();
            menuCardLayout.show(menuContentPanel, "RIWAYAT");
        });
        navLaporan.addActionListener(e -> {
            setActiveNav(navLaporan);
            loadLaporanMingguan();
            menuCardLayout.show(menuContentPanel, "LAPORAN");
        });

        navList.add(navBuat);
        navList.add(navAktif);
        navList.add(navRiwayat);
        navList.add(navLaporan);
        navWrapper.add(navList, BorderLayout.NORTH);

        ModernButton btnLogout = new ModernButton("Keluar (Logout)", DANGER_CONTAINER, DANGER_CONTAINER_HOVER);
        btnLogout.setForeground(ON_DANGER_CONTAINER);
        btnLogout.setPreferredSize(new Dimension(0, 44));
        btnLogout.addActionListener(e -> rootCardLayout.show(rootPanel, "LOGIN"));

        sidebar.add(brandBox, BorderLayout.NORTH);
        sidebar.add(navWrapper, BorderLayout.CENTER);
        sidebar.add(btnLogout, BorderLayout.SOUTH);

        menuContentPanel.setBackground(BG_CANVAS);
        menuContentPanel.setBorder(new EmptyBorder(24, 30, 24, 30));

        menuContentPanel.add(createMenuBuatPesanan(), "BUAT");
        menuContentPanel.add(createMenuPesananAktif(), "AKTIF");
        menuContentPanel.add(createMenuRiwayatSelesai(), "RIWAYAT");
        menuContentPanel.add(createMenuLaporan(), "LAPORAN");

        setActiveNav(navBuat);

        dashboard.add(sidebar, BorderLayout.WEST);
        dashboard.add(menuContentPanel, BorderLayout.CENTER);
        return dashboard;
    }

    private void setActiveNav(NavButton selected) {
        NavButton[] all = {navBuat, navAktif, navRiwayat, navLaporan};
        for (NavButton btn : all) {
            if (btn != null) btn.setActive(btn == selected);
        }
    }

    // MENU 1: BUAT PESANAN
    private JPanel createMenuBuatPesanan() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);

        wrapper.add(createPageHeader("Buat Pesanan Laundry Baru", "Input detail cucian pelanggan"), BorderLayout.NORTH);

        RoundedPanel card = createWhiteCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 12, 6, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        RoundedPanel idBadge = new RoundedPanel(18, PRIMARY_CONTAINER, null);
        idBadge.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 8));
        lblAutoId = new JLabel(dao.generateNextId());
        lblAutoId.setFont(new Font(FONT, Font.BOLD, 14));
        lblAutoId.setForeground(ON_PRIMARY_CONTAINER);
        idBadge.add(lblAutoId);

        txtNamaPelanggan = createModernTextField("Masukan Nama Pelanggan");
        txtJenisItem = createModernTextField("Contoh: Kemeja, Celana, Bedcover");
        txtDurasiJam = createModernTextField("48");
        txtDurasiJam.setText("48");

        cbTipeLayanan = createModernComboBox(new String[]{"Satuan", "Kiloan", "Campuran"});
        cbStatusBayarAwal = createModernComboBox(new String[]{"Belum Lunas", "Lunas"});

        panelDinamisRincian = new JPanel(rincianCardLayout);
        panelDinamisRincian.setOpaque(false);

        txtInputPcs = createModernTextField("0");
        txtInputKg = createModernTextField("0");
        txtCampurPcs = createModernTextField("0");
        txtCampurKg = createModernTextField("0");

        JPanel pSatuan = new JPanel(new BorderLayout(10, 0));
        pSatuan.setOpaque(false);
        pSatuan.add(txtInputPcs, BorderLayout.CENTER);
        pSatuan.add(createUnitBadge("pcs  •  Rp 15.000 / pcs"), BorderLayout.EAST);

        JPanel pKiloan = new JPanel(new BorderLayout(10, 0));
        pKiloan.setOpaque(false);
        pKiloan.add(txtInputKg, BorderLayout.CENTER);
        pKiloan.add(createUnitBadge("kg  •  Rp 7.000 / kg"), BorderLayout.EAST);

        JPanel pCampuran = new JPanel(new GridLayout(1, 4, 8, 0));
        pCampuran.setOpaque(false);
        pCampuran.add(txtCampurPcs);
        pCampuran.add(createUnitBadge("pcs (15rb)  +"));
        pCampuran.add(txtCampurKg);
        pCampuran.add(createUnitBadge("kg (7rb)"));

        panelDinamisRincian.add(pSatuan, "Satuan");
        panelDinamisRincian.add(pKiloan, "Kiloan");
        panelDinamisRincian.add(pCampuran, "Campuran");

        RoundedPanel biayaPreviewBox = new RoundedPanel(24, new Color(0xDCEFFC), null);
        biayaPreviewBox.setLayout(new BorderLayout());
        biayaPreviewBox.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel lblTitleBiaya = new JLabel("Estimasi Total Biaya:");
        lblTitleBiaya.setFont(new Font(FONT, Font.BOLD, 13));
        lblTitleBiaya.setForeground(TEXT_MUTED);
        lblEstimasiBiayaLive = new JLabel("Rp 0");
        lblEstimasiBiayaLive.setFont(new Font(FONT, Font.BOLD, 20));
        lblEstimasiBiayaLive.setForeground(PRIMARY);
        biayaPreviewBox.add(lblTitleBiaya, BorderLayout.WEST);
        biayaPreviewBox.add(lblEstimasiBiayaLive, BorderLayout.EAST);

        DocumentListener hitungOtomatisListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateLiveBiaya(); }
            public void removeUpdate(DocumentEvent e) { updateLiveBiaya(); }
            public void changedUpdate(DocumentEvent e) { updateLiveBiaya(); }
        };
        txtInputPcs.getDocument().addDocumentListener(hitungOtomatisListener);
        txtInputKg.getDocument().addDocumentListener(hitungOtomatisListener);
        txtCampurPcs.getDocument().addDocumentListener(hitungOtomatisListener);
        txtCampurKg.getDocument().addDocumentListener(hitungOtomatisListener);

        cbTipeLayanan.addActionListener(e -> {
            rincianCardLayout.show(panelDinamisRincian, cbTipeLayanan.getSelectedItem().toString());
            updateLiveBiaya();
        });

        gbc.weightx = 0.25;
        gbc.gridx = 0; gbc.gridy = 0; card.add(createFieldLabel("ID Transaksi"), gbc);
        gbc.weightx = 0.75;
        gbc.gridx = 1; card.add(idBadge, gbc);

        gbc.gridx = 0; gbc.gridy = 1; card.add(createFieldLabel("Nama Pelanggan"), gbc);
        gbc.gridx = 1; card.add(txtNamaPelanggan, gbc);

        gbc.gridx = 0; gbc.gridy = 2; card.add(createFieldLabel("Tipe Layanan"), gbc);
        gbc.gridx = 1; card.add(cbTipeLayanan, gbc);

        gbc.gridx = 0; gbc.gridy = 3; card.add(createFieldLabel("Jenis Item Cucian"), gbc);
        gbc.gridx = 1; card.add(txtJenisItem, gbc);

        gbc.gridx = 0; gbc.gridy = 4; card.add(createFieldLabel("Rincian Kuantitas"), gbc);
        gbc.gridx = 1; card.add(panelDinamisRincian, gbc);

        gbc.gridx = 0; gbc.gridy = 5; card.add(createFieldLabel("Estimasi Selesai (Jam)"), gbc);
        gbc.gridx = 1; card.add(txtDurasiJam, gbc);

        gbc.gridx = 0; gbc.gridy = 6; card.add(createFieldLabel("Status Pembayaran"), gbc);
        gbc.gridx = 1; card.add(cbStatusBayarAwal, gbc);

        gbc.gridx = 1; gbc.gridy = 7; card.add(biayaPreviewBox, gbc);

        ModernButton btnSimpan = new ModernButton("Simpan", PRIMARY, PRIMARY_HOVER);
        btnSimpan.setPreferredSize(new Dimension(0, 48));
        btnSimpan.setFont(new Font(FONT, Font.BOLD, 14));
        gbc.gridx = 1; gbc.gridy = 8;
        card.add(btnSimpan, gbc);

        btnSimpan.addActionListener(e -> {
            String id = dao.generateNextId();
            String nama = txtNamaPelanggan.getText().trim();
            String tipe = cbTipeLayanan.getSelectedItem().toString();
            String item = txtJenisItem.getText().trim();
            String statusBayar = cbStatusBayarAwal.getSelectedItem().toString();

            if (nama.isEmpty() || item.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama pelanggan dan jenis item wajib diisi!", "Data Belum Lengkap", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int jamEstimasi = Integer.parseInt(txtDurasiJam.getText().trim());
                LocalDateTime waktuMasuk = LocalDateTime.now();
                LocalDateTime estimasiSelesai = waktuMasuk.plusHours(jamEstimasi);
                String statusAwal = "PROSES";

                LayananLaundry pesanan;
                if (tipe.equals("Satuan")) {
                    int pcs = Integer.parseInt(txtInputPcs.getText().trim());
                    pesanan = new LaundrySatuan(id, nama, item, statusAwal, statusBayar, waktuMasuk, estimasiSelesai, pcs);
                } else if (tipe.equals("Kiloan")) {
                    double kg = Double.parseDouble(txtInputKg.getText().trim());
                    pesanan = new LaundryKiloan(id, nama, item, statusAwal, statusBayar, waktuMasuk, estimasiSelesai, kg);
                } else {
                    int pcs = Integer.parseInt(txtCampurPcs.getText().trim());
                    double kg = Double.parseDouble(txtCampurKg.getText().trim());
                    pesanan = new LaundryCampuran(id, nama, item, statusAwal, statusBayar, waktuMasuk, estimasiSelesai, pcs, kg);
                }

                if (dao.insertData(pesanan)) {
                    txtNamaPelanggan.setText("");
                    txtJenisItem.setText("");
                    txtInputPcs.setText("");
                    txtInputKg.setText("");
                    txtCampurPcs.setText("");
                    txtCampurKg.setText("");
                    lblEstimasiBiayaLive.setText("Rp 0");
                    lblAutoId.setText(dao.generateNextId());
                    loadTabelAktif("");

                    if (statusBayar.equalsIgnoreCase("Lunas")) {
                        tampilkanDanUnduhStrukJPG(pesanan);
                    } else {
                        JOptionPane.showMessageDialog(this, "Pesanan " + id + " berhasil disimpan (Status: Belum Lunas).");
                    }
                    setActiveNav(navAktif);
                    menuCardLayout.show(menuContentPanel, "AKTIF");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Pastikan rincian jumlah (pcs/kg) dan estimasi jam berupa angka valid!", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            }
        });

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private void updateLiveBiaya() {
        try {
            String tipe = cbTipeLayanan.getSelectedItem().toString();
            double total = 0;
            if (tipe.equals("Satuan") && !txtInputPcs.getText().trim().isEmpty()) {
                total = Integer.parseInt(txtInputPcs.getText().trim()) * 15000.0;
            } else if (tipe.equals("Kiloan") && !txtInputKg.getText().trim().isEmpty()) {
                total = Double.parseDouble(txtInputKg.getText().trim()) * 7000.0;
            } else if (tipe.equals("Campuran")) {
                int pcs = txtCampurPcs.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtCampurPcs.getText().trim());
                double kg = txtCampurKg.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtCampurKg.getText().trim());
                total = (pcs * 15000.0) + (kg * 7000.0);
            }
            lblEstimasiBiayaLive.setText("Rp " + String.format("%,.0f", total));
        } catch (NumberFormatException ignored) {
            lblEstimasiBiayaLive.setText("Rp 0");
        }
    }

    // MENU 2: PESANAN AKTIF
    private JPanel createMenuPesananAktif() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);

        wrapper.add(createPageHeader("Monitoring Pesanan Aktif", "Klik baris pesanan untuk memperbarui progres cucian, pelunasan, atau menyelesaikan pesanan"), BorderLayout.NORTH);

        RoundedPanel card = createWhiteCard();
        card.setLayout(new BorderLayout(0, 14));

        // Bar Pencarian
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);
        txtCariAktif = createModernTextField("Ketik ID transaksi atau nama pelanggan...");
        ModernButton btnCari = new ModernButton("Cari", PRIMARY, PRIMARY_HOVER);
        btnCari.setPreferredSize(new Dimension(90, 38));

        txtCariAktif.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadTabelAktif(txtCariAktif.getText().trim());
            }
        });
        btnCari.addActionListener(e -> loadTabelAktif(txtCariAktif.getText().trim()));

        searchBar.add(createFieldLabel("Pencarian:"), BorderLayout.WEST);
        searchBar.add(txtCariAktif, BorderLayout.CENTER);
        searchBar.add(btnCari, BorderLayout.EAST);
        card.add(searchBar, BorderLayout.NORTH);

        // Tabel Pesanan Aktif
        String[] kolom = {"ID", "Pelanggan", "Tipe & Item", "Rincian", "Status", "Pembayaran", "Total Biaya", "Masuk", "Estimasi Selesai"};
        modelAktif = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAktif = new JTable(modelAktif);
        styleModernTable(tblAktif, true);

        tblAktif.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblAktif.getSelectedRow();
                if (row != -1) {
                    txtIdTerpilih.setText(modelAktif.getValueAt(row, 0).toString());
                    cbUpdateStatus.setSelectedItem(modelAktif.getValueAt(row, 4).toString());
                    cbUpdateBayar.setSelectedItem(modelAktif.getValueAt(row, 5).toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblAktif);
        styleScrollPane(scrollPane);
        card.add(scrollPane, BorderLayout.CENTER);

        // Panel Kontrol Bawah — Tata letak simetris 3 grup seimbang + 2 tombol aksi seragam
        RoundedPanel controlBar = new RoundedPanel(24, new Color(0xE6F3FD), BORDER_SOFT);
        controlBar.setLayout(new BoxLayout(controlBar, BoxLayout.Y_AXIS));
        controlBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        // Baris 1: 3 Grup Kontrol (Kiri: ID Terpilih | Tengah: Progres | Kanan: Pembayaran)
        JPanel rowKontrol1 = new JPanel(new GridBagLayout());
        rowKontrol1.setOpaque(false);
        rowKontrol1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        txtIdTerpilih = createModernTextField("-");
        txtIdTerpilih.setPreferredSize(new Dimension(76, 36));
        txtIdTerpilih.setMinimumSize(new Dimension(76, 36));
        txtIdTerpilih.setHorizontalAlignment(SwingConstants.CENTER);
        txtIdTerpilih.setFont(new Font(FONT, Font.BOLD, 13));
        txtIdTerpilih.setForeground(PRIMARY);
        txtIdTerpilih.setEditable(false);

        cbUpdateStatus = createModernComboBox(new String[]{"PROSES", "Cuci", "Kering", "Setrika", "Diantar"});
        cbUpdateStatus.setPreferredSize(new Dimension(132, 36));
        cbUpdateStatus.setMinimumSize(new Dimension(132, 36));

        cbUpdateBayar = createModernComboBox(new String[]{"Belum Lunas", "Lunas"});
        cbUpdateBayar.setPreferredSize(new Dimension(148, 36));
        cbUpdateBayar.setMinimumSize(new Dimension(148, 36));

        ModernButton btnUpdateStatus = new ModernButton("Update Progres", WARNING, WARNING_HOVER);
        btnUpdateStatus.setPreferredSize(new Dimension(138, 36));
        btnUpdateStatus.setMinimumSize(new Dimension(138, 36));

        ModernButton btnUpdateBayar = new ModernButton("Simpan Bayar", PRIMARY, PRIMARY_HOVER);
        btnUpdateBayar.setPreferredSize(new Dimension(138, 36));
        btnUpdateBayar.setMinimumSize(new Dimension(138, 36));

        JPanel groupId = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        groupId.setOpaque(false);
        groupId.add(createFieldLabel("ID:"));
        groupId.add(txtIdTerpilih);

        JPanel groupProgres = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        groupProgres.setOpaque(false);
        groupProgres.add(createFieldLabel("Progres:"));
        groupProgres.add(cbUpdateStatus);
        groupProgres.add(btnUpdateStatus);

        JPanel groupBayar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        groupBayar.setOpaque(false);
        groupBayar.add(createFieldLabel("Pembayaran:"));
        groupBayar.add(cbUpdateBayar);
        groupBayar.add(btnUpdateBayar);

        GridBagConstraints gRow1 = new GridBagConstraints();
        gRow1.gridy = 0;
        gRow1.fill = GridBagConstraints.NONE;

        gRow1.gridx = 0;
        gRow1.weightx = 0.0;
        gRow1.anchor = GridBagConstraints.WEST;
        rowKontrol1.add(groupId, gRow1);

        gRow1.gridx = 1;
        gRow1.weightx = 1.0;
        gRow1.anchor = GridBagConstraints.CENTER;
        rowKontrol1.add(groupProgres, gRow1);

        gRow1.gridx = 2;
        gRow1.weightx = 0.0;
        gRow1.anchor = GridBagConstraints.EAST;
        rowKontrol1.add(groupBayar, gRow1);

        // Garis pemisah halus antar baris kontrol
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(new Color(0xCBE3F5));
        divider.setPreferredSize(new Dimension(0, 1));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // Baris 2: Keterangan di kiri + 2 Tombol Aksi Utama berukuran identik di kanan
        JPanel rowKontrol2 = new JPanel(new BorderLayout(12, 0));
        rowKontrol2.setOpaque(false);
        rowKontrol2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        ModernButton btnTandaiSelesai = new ModernButton("Selesai", SUCCESS, SUCCESS_HOVER);
        btnTandaiSelesai.setPreferredSize(new Dimension(148, 36));
        btnTandaiSelesai.setMinimumSize(new Dimension(148, 36));

        ModernButton btnHapus = new ModernButton("Hapus Pesanan", DANGER, new Color(0x93000A));
        btnHapus.setPreferredSize(new Dimension(148, 36));
        btnHapus.setMinimumSize(new Dimension(148, 36));

        btnUpdateStatus.addActionListener(e -> {
            String id = txtIdTerpilih.getText().trim();
            if (id.isEmpty() || id.equals("-")) {
                JOptionPane.showMessageDialog(this, "Klik baris pesanan pada tabel terlebih dahulu!");
                return;
            }
            if (dao.updateStatus(id, cbUpdateStatus.getSelectedItem().toString())) {
                JOptionPane.showMessageDialog(this, "Status pengerjaan " + id + " diperbarui!");
                loadTabelAktif(txtCariAktif.getText().trim());
            }
        });

        btnUpdateBayar.addActionListener(e -> {
            String id = txtIdTerpilih.getText().trim();
            if (id.isEmpty() || id.equals("-")) {
                JOptionPane.showMessageDialog(this, "Klik baris pesanan pada tabel terlebih dahulu!");
                return;
            }
            String statusBayarBaru = cbUpdateBayar.getSelectedItem().toString();
            if (dao.updateStatusPembayaran(id, statusBayarBaru)) {
                loadTabelAktif(txtCariAktif.getText().trim());
                if (statusBayarBaru.equalsIgnoreCase("Lunas")) {
                    LayananLaundry pesanan = dao.getTransaksiById(id);
                    if (pesanan != null) {
                        tampilkanDanUnduhStrukJPG(pesanan);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Status pembayaran " + id + " diubah menjadi Belum Lunas.");
                }
            }
        });

        btnTandaiSelesai.addActionListener(e -> {
            String id = txtIdTerpilih.getText().trim();
            if (id.isEmpty() || id.equals("-")) {
                JOptionPane.showMessageDialog(this, "Pilih baris pesanan pada tabel terlebih dahulu!");
                return;
            }
            LayananLaundry pesanan = dao.getTransaksiById(id);
            if (pesanan == null) {
                JOptionPane.showMessageDialog(this, "Data pesanan tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!pesanan.getStatusPembayaran().equalsIgnoreCase("Lunas")) {
                int konfirmLunas = JOptionPane.showConfirmDialog(this,
                        "Pesanan " + id + " masih berstatus BELUM LUNAS.\n" +
                        "Apakah Anda ingin menandai LUNAS sekaligus SELESAI sekarang?",
                        "Konfirmasi Pelunasan & Selesai", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (konfirmLunas != JOptionPane.YES_OPTION) {
                    return;
                }
                dao.updateStatusPembayaran(id, "Lunas");
            }
            if (dao.updateStatus(id, "Selesai")) {
                txtCariAktif.setText("");
                txtIdTerpilih.setText("-");
                refreshAllData();
                JOptionPane.showMessageDialog(this,
                        "Pesanan " + id + " telah SELESAI!\nData otomatis dipindahkan ke Riwayat Selesai dan direkap di Ringkasan & Laporan.");
            }
        });

        btnHapus.addActionListener(e -> {
            String id = txtIdTerpilih.getText().trim();
            if (id.isEmpty() || id.equals("-")) {
                JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan dihapus!");
                return;
            }
            int konfirm = JOptionPane.showConfirmDialog(this, "Hapus permanen pesanan " + id + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (konfirm == JOptionPane.YES_OPTION && dao.deleteData(id)) {
                txtIdTerpilih.setText("-");
                refreshAllData();
            }
        });

        JPanel panelAksiUtama = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelAksiUtama.setOpaque(false);
        panelAksiUtama.add(btnTandaiSelesai);
        panelAksiUtama.add(btnHapus);

        JLabel lblInfoSelesai = new JLabel("Pilih baris pesanan pada tabel, lalu klik Tandai Selesai untuk memindahkan ke Riwayat & Laporan");
        lblInfoSelesai.setFont(new Font(FONT, Font.ITALIC, 12));
        lblInfoSelesai.setForeground(TEXT_MUTED);
        lblInfoSelesai.setBorder(new EmptyBorder(0, 6, 0, 0));

        rowKontrol2.add(lblInfoSelesai, BorderLayout.WEST);
        rowKontrol2.add(panelAksiUtama, BorderLayout.EAST);

        controlBar.add(rowKontrol1);
        controlBar.add(Box.createVerticalStrut(10));
        controlBar.add(divider);
        controlBar.add(Box.createVerticalStrut(10));
        controlBar.add(rowKontrol2);

        card.add(controlBar, BorderLayout.SOUTH);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    // MENU 3: RIWAYAT SELESAI
    private JPanel createMenuRiwayatSelesai() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);

        wrapper.add(createPageHeader("Riwayat Pesanan Selesai", "Arsip seluruh transaksi yang telah selesai dikerjakan dan berstatus Lunas"), BorderLayout.NORTH);

        RoundedPanel card = createWhiteCard();
        card.setLayout(new BorderLayout());

        String[] kolom = {"ID", "Pelanggan", "Tipe & Item", "Rincian", "Status", "Pembayaran", "Total Biaya", "Masuk", "Estimasi Selesai"};
        modelSelesai = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSelesai = new JTable(modelSelesai);
        styleModernTable(tblSelesai, true);

        JScrollPane scrollPane = new JScrollPane(tblSelesai);
        styleScrollPane(scrollPane);
        card.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    // MENU 4: RINGKASAN & LAPORAN MINGGUAN
    private JPanel createMenuLaporan() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);

        wrapper.add(createPageHeader("Ringkasan & Laporan Mingguan", "Pantau performa omzet keseluruhan dan rekapitulasi transaksi tiap minggu"), BorderLayout.NORTH);

        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 18, 0));
        statsGrid.setOpaque(false);

        lblTotalPendapatanCard = new JLabel("Rp 0");
        lblTotalAktifCard = new JLabel("0 Pesanan");
        lblTotalSelesaiCard = new JLabel("0 Pesanan");

        statsGrid.add(createStatCard("Total Pendapatan Keseluruhan", "Akumulasi seluruh transaksi", lblTotalPendapatanCard, PRIMARY_CONTAINER, ON_PRIMARY_CONTAINER));
        statsGrid.add(createStatCard("Pesanan Sedang Diproses", "Menunggu selesai / pelunasan", lblTotalAktifCard, WARNING_CONTAINER, ON_WARNING_CONTAINER));
        statsGrid.add(createStatCard("Pesanan Selesai (Lunas)", "Transaksi tuntas terarsip", lblTotalSelesaiCard, SUCCESS_CONTAINER, ON_SUCCESS_CONTAINER));

        RoundedPanel cardTable = createWhiteCard();
        cardTable.setLayout(new BorderLayout(0, 12));
        JLabel subTitle = new JLabel("Rekapitulasi Pesanan & Pendapatan per Minggu");
        subTitle.setFont(new Font(FONT, Font.BOLD, 16));
        subTitle.setForeground(PRIMARY_HOVER);
        cardTable.add(subTitle, BorderLayout.NORTH);

        String[] kolom = {"Periode Minggu", "Rentang Tanggal", "Jumlah Pesanan", "Total Pendapatan Mingguan"};
        modelLaporan = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLaporan = new JTable(modelLaporan);
        styleModernTable(tblLaporan, false);

        JScrollPane scrollPane = new JScrollPane(tblLaporan);
        styleScrollPane(scrollPane);
        cardTable.add(scrollPane, BorderLayout.CENTER);

        JPanel centerContainer = new JPanel(new BorderLayout(0, 18));
        centerContainer.setOpaque(false);
        centerContainer.add(statsGrid, BorderLayout.NORTH);
        centerContainer.add(cardTable, BorderLayout.CENTER);

        wrapper.add(centerContainer, BorderLayout.CENTER);
        return wrapper;
    }

    // GENERATOR STRUK & UNDUH
    private BufferedImage generateStrukImage(LayananLaundry item) {
        int width = 440;
        int height = 560;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        g.setPaint(new GradientPaint(0, 0, new Color(0x2A8FD8), width, 96, new Color(0x7CC8F5)));
        g.fillRect(0, 0, width, 96);
        g.setColor(new Color(255, 255, 255, 50));
        g.fill(new Ellipse2D.Float(width - 90, -30, 120, 120));
        g.fill(new Ellipse2D.Float(18, 52, 64, 64));
        g.fill(new Ellipse2D.Float(width - 170, 56, 34, 34));
        Path2D wave = new Path2D.Double();
        wave.moveTo(0, 96);
        for (int x = 0; x <= width; x += 6) {
            wave.lineTo(x, 88 + Math.sin(x / 28.0) * 4);
        }
        wave.lineTo(width, 96);
        wave.closePath();
        g.setColor(Color.WHITE);
        g.fill(wave);

        g.setColor(Color.WHITE);
        g.setFont(new Font(FONT, Font.BOLD, 22));
        FontMetrics fm = g.getFontMetrics();
        String judul = "VERA LAUNDRY";
        g.drawString(judul, (width - fm.stringWidth(judul)) / 2, 40);
        g.setColor(new Color(0xEAF6FF));
        g.setFont(new Font(FONT, Font.PLAIN, 12));
        fm = g.getFontMetrics();
        String sub = "Struk Bukti Pembayaran";
        g.drawString(sub, (width - fm.stringWidth(sub)) / 2, 62);

        g.setColor(OUTLINE_VARIANT);
        Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0);
        g.setStroke(dashed);
        g.drawLine(25, 118, width - 25, 118);

        int y = 148;
        int gap = 32;

        drawStrukRow(g, "ID Pesanan", item.getIdTransaksi(), y); y += gap;
        drawStrukRow(g, "Nama Pelanggan", item.getNamaPelanggan(), y); y += gap;
        drawStrukRow(g, "Tipe Layanan", item.getTipeLayanan(), y); y += gap;
        drawStrukRow(g, "Jenis Item", item.getJenisItem(), y); y += gap;
        drawStrukRow(g, "Rincian", item.getRincianPesanan(), y); y += gap;
        drawStrukRow(g, "Waktu Masuk", item.getWaktuMasukFormatted(), y); y += gap;
        drawStrukRow(g, "Estimasi Selesai", item.getEstimasiSelesaiFormatted(), y); y += gap;

        g.setColor(OUTLINE_VARIANT);
        g.drawLine(25, y - 8, width - 25, y - 8);
        y += 34;

        g.setColor(PRIMARY_CONTAINER);
        g.fillRoundRect(25, y - 28, width - 50, 46, 22, 22);
        g.setColor(ON_PRIMARY_CONTAINER);
        g.setFont(new Font(FONT, Font.BOLD, 15));
        g.drawString("TOTAL BIAYA", 42, y);
        String total = "Rp " + String.format("%,.0f", item.hitungTotalHarga());
        g.drawString(total, width - 42 - g.getFontMetrics().stringWidth(total), y);
        y += 52;

        g.setColor(SUCCESS_CONTAINER);
        g.fillRoundRect((width - 200) / 2, y - 24, 200, 36, 36, 36);
        g.setColor(ON_SUCCESS_CONTAINER);
        g.setFont(new Font(FONT, Font.BOLD, 15));
        String lunas = "STATUS: LUNAS";
        g.drawString(lunas, (width - g.getFontMetrics().stringWidth(lunas)) / 2, y);

        g.setColor(TEXT_HINT);
        g.setFont(new Font(FONT, Font.ITALIC, 11));
        String footer = "Terima kasih telah menggunakan jasa kami, selamat bertemu kembali!";
        g.drawString(footer, (width - g.getFontMetrics().stringWidth(footer)) / 2, height - 35);

        g.dispose();
        return img;
    }

    private void drawStrukRow(Graphics2D g, String label, String value, int y) {
        g.setFont(new Font(FONT, Font.PLAIN, 13));
        g.setColor(TEXT_MUTED);
        g.drawString(label, 30, y);

        g.setFont(new Font(FONT, Font.BOLD, 13));
        g.setColor(TEXT_DARK);
        g.drawString(":  " + value, 170, y);
    }

    private void tampilkanDanUnduhStrukJPG(LayananLaundry item) {
        BufferedImage strukImg = generateStrukImage(item);

        JDialog dialog = new JDialog(this, "Struk Pembayaran Lunas — " + item.getIdTransaksi(), true);
        dialog.setLayout(new BorderLayout(0, 10));
        dialog.getContentPane().setBackground(BG_CANVAS);

        JLabel lblPreview = new JLabel(new ImageIcon(strukImg));
        lblPreview.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        btnPanel.setBackground(SURFACE_LOWEST);

        ModernButton btnDownload = new ModernButton("⬇ Unduh Struk (.JPG)", SUCCESS, SUCCESS_HOVER);
        ModernButton btnTutup = new ModernButton("Tutup", PRIMARY, PRIMARY_HOVER);

        btnDownload.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Simpan Struk Pembayaran sebagai JPG");
            chooser.setSelectedFile(new File("Struk_" + item.getIdTransaksi() + "_" + item.getNamaPelanggan().replaceAll("\\s+", "_") + ".jpg"));

            if (chooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File fileTujuan = chooser.getSelectedFile();
                if (!fileTujuan.getName().toLowerCase().endsWith(".jpg")) {
                    fileTujuan = new File(fileTujuan.getAbsolutePath() + ".jpg");
                }
                try {
                    ImageIO.write(strukImg, "jpg", fileTujuan);
                    JOptionPane.showMessageDialog(dialog, "Struk berhasil diunduh ke:\n" + fileTujuan.getAbsolutePath());
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(dialog, "Gagal menyimpan gambar struk: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnTutup.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnDownload);
        btnPanel.add(btnTutup);

        dialog.add(new JScrollPane(lblPreview), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // SINKRONISASI DATA KE TABEL & KARTU
    private void refreshAllData() {
        loadTabelAktif("");
        loadTabelSelesai();
        loadLaporanMingguan();
    }

    private void loadTabelAktif(String keyword) {
        modelAktif.setRowCount(0);
        List<LayananLaundry> daftar = dao.getTransaksiByKategori(false, keyword);
        sistem.setDaftarTransaksi(daftar);
        for (LayananLaundry item : daftar) {
            modelAktif.addRow(new Object[]{
                item.getIdTransaksi(),
                item.getNamaPelanggan(),
                item.getTipeLayanan() + " - " + item.getJenisItem(),
                item.getRincianPesanan(),
                item.getStatusPengerjaan(),
                item.getStatusPembayaran(),
                "Rp " + String.format("%,.0f", item.hitungTotalHarga()),
                item.getWaktuMasukFormatted(),
                item.getEstimasiSelesaiFormatted()
            });
        }
    }

    private void loadTabelSelesai() {
        modelSelesai.setRowCount(0);
        List<LayananLaundry> daftar = dao.getTransaksiByKategori(true, "");
        for (LayananLaundry item : daftar) {
            modelSelesai.addRow(new Object[]{
                item.getIdTransaksi(),
                item.getNamaPelanggan(),
                item.getTipeLayanan() + " - " + item.getJenisItem(),
                item.getRincianPesanan(),
                item.getStatusPengerjaan(),
                item.getStatusPembayaran(),
                "Rp " + String.format("%,.0f", item.hitungTotalHarga()),
                item.getWaktuMasukFormatted(),
                item.getEstimasiSelesaiFormatted()
            });
        }
    }

    private void loadLaporanMingguan() {
        modelLaporan.setRowCount(0);
        for (Object[] row : dao.getLaporanMingguan()) {
            modelLaporan.addRow(row);
        }
        lblTotalPendapatanCard.setText("Rp " + String.format("%,.0f", dao.getTotalPendapatanKeseluruhan()));
        lblTotalAktifCard.setText(dao.getTransaksiByKategori(false, "").size() + " Pesanan");
        lblTotalSelesaiCard.setText(dao.getTransaksiByKategori(true, "").size() + " Pesanan");
    }

    // KOMPONEN CUSTOM UI
    private JPanel createPageHeader(String judul, String subjudul) {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 30, 30);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x3AA0E6), w, h, new Color(0x8FD0F8)));
                g2.fill(shape);
                g2.clip(shape);
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fill(new Ellipse2D.Float(w - 140, -50, 170, 170));
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fill(new Ellipse2D.Float(w - 270, h - 36, 84, 84));
                g2.setColor(new Color(255, 255, 255, 70));
                g2.fill(new Ellipse2D.Float(w - 330, 12, 26, 26));
                g2.setColor(new Color(255, 255, 255, 90));
                g2.setStroke(new BasicStroke(1.4f));
                g2.draw(new Ellipse2D.Float(w - 330, 12, 26, 26));
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(12, 24, 12, 24));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font(FONT, Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel(subjudul);
        lblSub.setFont(new Font(FONT, Font.PLAIN, 13));
        lblSub.setForeground(new Color(0xEAF6FF));

        header.add(lblTitle);
        header.add(lblSub);
        return header;
    }

    private RoundedPanel createWhiteCard() {
        RoundedPanel p = new RoundedPanel(30, SURFACE_LOWEST, null, true);
        p.setBorder(new EmptyBorder(22, 28, 26, 28));
        return p;
    }

    private RoundedPanel createStatCard(String judul, String keterangan, JLabel lblNilai, Color container, Color onContainer) {
        RoundedPanel card = new RoundedPanel(30, container, null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.clip(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 30, 30));
                g2.setColor(new Color(255, 255, 255, 110));
                g2.fill(new Ellipse2D.Float(getWidth() - 90, -34, 124, 124));
                g2.setColor(new Color(255, 255, 255, 80));
                g2.fill(new Ellipse2D.Float(getWidth() - 44, getHeight() - 40, 70, 70));
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel content = new JPanel(new GridLayout(3, 1, 0, 4));
        content.setOpaque(false);

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font(FONT, Font.BOLD, 12));
        lblTitle.setForeground(onContainer);

        lblNilai.setFont(new Font(FONT, Font.BOLD, 26));
        lblNilai.setForeground(onContainer);

        JLabel lblDesc = new JLabel(keterangan);
        lblDesc.setFont(new Font(FONT, Font.PLAIN, 12));
        lblDesc.setForeground(onContainer);

        content.add(lblTitle);
        content.add(lblNilai);
        content.add(lblDesc);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JLabel createUnitBadge(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SECONDARY_CONTAINER);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(new Font(FONT, Font.BOLD, 12));
        lbl.setForeground(ON_SECONDARY_CONTAINER);
        lbl.setOpaque(false);
        lbl.setBorder(new EmptyBorder(6, 14, 6, 14));
        return lbl;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(FONT, Font.BOLD, 12));
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    private JTextField createModernTextField(String placeholder) {
        JTextField tf = new JTextField() {
            private boolean focused = false;
            {
                addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                    @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(!isEditable() ? SURFACE_HIGH : (focused ? Color.WHITE : FIELD_FILL));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
                if (getText().isEmpty() && !focused && isEditable() && placeholder != null) {
                    Graphics2D gHint = (Graphics2D) g.create();
                    gHint.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    gHint.setColor(TEXT_HINT);
                    gHint.setFont(getFont());
                    FontMetrics fm = gHint.getFontMetrics();
                    gHint.drawString(placeholder, 16, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                    gHint.dispose();
                }
            }
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(focused ? PRIMARY : OUTLINE_VARIANT);
                g2.setStroke(new BasicStroke(focused ? 2f : 1f));
                g2.drawRoundRect(focused ? 1 : 0, focused ? 1 : 0, getWidth() - (focused ? 3 : 1), getHeight() - (focused ? 3 : 1), 20, 20);
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setFont(new Font(FONT, Font.PLAIN, 13));
        tf.setForeground(TEXT_DARK);
        tf.setCaretColor(PRIMARY);
        tf.setSelectionColor(PRIMARY_CONTAINER);
        tf.setSelectedTextColor(ON_PRIMARY_CONTAINER);
        tf.setPreferredSize(new Dimension(0, 38));
        tf.setBorder(new EmptyBorder(6, 16, 6, 16));
        return tf;
    }

    private JPasswordField createModernPasswordField() {
        JPasswordField pf = new JPasswordField() {
            private boolean focused = false;
            {
                addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                    @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(focused ? Color.WHITE : FIELD_FILL);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(focused ? PRIMARY : OUTLINE_VARIANT);
                g2.setStroke(new BasicStroke(focused ? 2f : 1f));
                g2.drawRoundRect(focused ? 1 : 0, focused ? 1 : 0, getWidth() - (focused ? 3 : 1), getHeight() - (focused ? 3 : 1), 20, 20);
                g2.dispose();
            }
        };
        pf.setOpaque(false);
        pf.setFont(new Font(FONT, Font.PLAIN, 13));
        pf.setForeground(TEXT_DARK);
        pf.setCaretColor(PRIMARY);
        pf.setSelectionColor(PRIMARY_CONTAINER);
        pf.setSelectedTextColor(ON_PRIMARY_CONTAINER);
        pf.setPreferredSize(new Dimension(0, 38));
        pf.setBorder(new EmptyBorder(6, 16, 6, 16));
        return pf;
    }

    private JComboBox<String> createModernComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<String>(items) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_FILL);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(OUTLINE_VARIANT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        cb.setUI(new ModernComboUI());
        cb.setOpaque(false);
        cb.setFont(new Font(FONT, Font.PLAIN, 13));
        cb.setForeground(TEXT_DARK);
        cb.setPreferredSize(new Dimension(0, 38));
        cb.setBorder(new EmptyBorder(0, 10, 0, 4));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(8, 12, 8, 12));
                l.setFont(new Font(FONT, Font.PLAIN, 13));
                l.setForeground(TEXT_DARK);
                if (index == -1) {
                    l.setOpaque(false);
                } else {
                    l.setOpaque(true);
                    l.setBackground(isSelected ? SECONDARY_CONTAINER : SURFACE_LOWEST);
                }
                return l;
            }
        });
        return cb;
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
    }

    private void styleModernTable(JTable table, boolean hasStatusBadges) {
        table.setFont(new Font(FONT, Font.PLAIN, 13));
        table.setRowHeight(46);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xE6F0F8));
        table.setSelectionBackground(SECONDARY_CONTAINER);
        table.setSelectionForeground(TEXT_DARK);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font(FONT, Font.BOLD, 12));
        header.setBackground(SURFACE_CONTAINER);
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, false, false, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(SURFACE_CONTAINER);
                lbl.setForeground(PRIMARY_HOVER);
                lbl.setFont(new Font(FONT, Font.BOLD, 12));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT),
                        new EmptyBorder(0, 12, 0, 12)));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }
                if (col == 0) {
                    lbl.setFont(new Font(FONT, Font.BOLD, 12));
                    lbl.setForeground(PRIMARY);
                } else {
                    lbl.setForeground(TEXT_DARK);
                }
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        if (hasStatusBadges && table.getColumnCount() > 5) {
            table.getColumnModel().getColumn(4).setCellRenderer(new PillBadgeRenderer(false));
            table.getColumnModel().getColumn(5).setCellRenderer(new PillBadgeRenderer(true));
        }
    }

    private class PillBadgeRenderer extends DefaultTableCellRenderer {
        private final boolean isPayment;

        public PillBadgeRenderer(boolean isPayment) {
            this.isPayment = isPayment;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JPanel cellPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            cellPanel.setBackground(isSelected ? SECONDARY_CONTAINER : (row % 2 == 0 ? Color.WHITE : ROW_ALT));

            String text = value != null ? value.toString() : "";
            Color bgPill, fgPill;

            if (isPayment) {
                if (text.equalsIgnoreCase("Lunas")) {
                    bgPill = SUCCESS_CONTAINER;
                    fgPill = ON_SUCCESS_CONTAINER;
                } else {
                    bgPill = DANGER_CONTAINER;
                    fgPill = new Color(0x93000A);
                }
            } else {
                if (text.equalsIgnoreCase("Selesai")) {
                    bgPill = SUCCESS_CONTAINER;
                    fgPill = ON_SUCCESS_CONTAINER;
                } else if (text.equalsIgnoreCase("Diantar")) {
                    bgPill = TERTIARY_CONTAINER;
                    fgPill = ON_TERTIARY_CONTAINER;
                } else {
                    bgPill = WARNING_CONTAINER;
                    fgPill = ON_WARNING_CONTAINER;
                }
            }

            RoundedPanel pill = new RoundedPanel(26, bgPill, null);
            pill.setLayout(new GridBagLayout());
            pill.setBorder(new EmptyBorder(3, 12, 3, 12));

            JLabel lbl = new JLabel(text);
            lbl.setFont(new Font(FONT, Font.BOLD, 11));
            lbl.setForeground(fgPill);
            pill.add(lbl);

            cellPanel.add(pill);
            return cellPanel;
        }
    }

    private static class WashIcon extends JComponent {
        private final Color body, detail, glass;

        WashIcon(Color body, Color detail, Color glass) {
            this.body = body;
            this.detail = detail;
            this.glass = glass;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float s = Math.min(getWidth(), getHeight());
            g2.translate((getWidth() - s) / 2f, (getHeight() - s) / 2f);

            g2.setColor(body);
            g2.fill(new RoundRectangle2D.Float(0, 0, s, s, s * 0.28f, s * 0.28f));

            g2.setColor(detail);
            g2.fill(new Ellipse2D.Float(s * 0.14f, s * 0.11f, s * 0.10f, s * 0.10f));
            g2.fill(new Ellipse2D.Float(s * 0.29f, s * 0.11f, s * 0.10f, s * 0.10f));
            g2.fill(new RoundRectangle2D.Float(s * 0.56f, s * 0.12f, s * 0.30f, s * 0.08f, s * 0.08f, s * 0.08f));

            float cx = s * 0.5f, cy = s * 0.60f;
            float rOuter = s * 0.29f, rInner = s * 0.22f;
            g2.setColor(detail);
            g2.fill(new Ellipse2D.Float(cx - rOuter, cy - rOuter, rOuter * 2, rOuter * 2));
            Ellipse2D inner = new Ellipse2D.Float(cx - rInner, cy - rInner, rInner * 2, rInner * 2);
            g2.setColor(glass);
            g2.fill(inner);

            Shape oldClip = g2.getClip();
            g2.clip(inner);
            Path2D water = new Path2D.Float();
            water.moveTo(cx - rInner, cy + rInner);
            for (float x = cx - rInner; x <= cx + rInner; x += 1.5f) {
                water.lineTo(x, cy + (float) Math.sin((x - cx) / (s * 0.07)) * s * 0.035f);
            }
            water.lineTo(cx + rInner, cy + rInner);
            water.closePath();
            g2.setColor(new Color(body.getRed(), body.getGreen(), body.getBlue(), 110));
            g2.fill(water);
            g2.setClip(oldClip);

            g2.setColor(detail);
            g2.fill(new Ellipse2D.Float(cx - rInner * 0.45f, cy - rInner * 0.55f, s * 0.07f, s * 0.07f));
            g2.fill(new Ellipse2D.Float(cx + rInner * 0.15f, cy - rInner * 0.25f, s * 0.045f, s * 0.045f));
            g2.dispose();
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;
        private final boolean shadow;

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this(radius, bgColor, borderColor, false);
        }

        public RoundedPanel(int radius, Color bgColor, Color borderColor, boolean shadow) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            this.shadow = shadow;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (shadow) {
                float bx = 4, by = 2, bw = getWidth() - 8, bh = getHeight() - 10;
                for (int i = 1; i <= 4; i++) {
                    g2.setColor(new Color(30, 110, 170, 13));
                    g2.fill(new RoundRectangle2D.Float(bx - i, by - i + 3, bw + 2 * i, bh + 2 * i, radius + i * 2, radius + i * 2));
                }
                if (bgColor != null) {
                    g2.setColor(bgColor);
                    g2.fill(new RoundRectangle2D.Float(bx, by, bw, bh, radius, radius));
                }
                if (borderColor != null) {
                    g2.setColor(borderColor);
                    g2.draw(new RoundRectangle2D.Float(bx, by, bw, bh, radius, radius));
                }
            } else {
                if (bgColor != null) {
                    g2.setColor(bgColor);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
                }
                if (borderColor != null) {
                    g2.setColor(borderColor);
                    g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ModernButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private boolean hovered = false;
        private float progress = 0f;
        private final javax.swing.Timer anim;

        public ModernButton(String text, Color normalBg, Color hoverBg) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            setFont(new Font(FONT, Font.BOLD, 12));
            setForeground(Color.GREEN);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 16, 8, 16));

            anim = new javax.swing.Timer(16, e -> {
                progress += hovered ? 0.2f : -0.2f;
                if (progress >= 1f) { progress = 1f; ((javax.swing.Timer) e.getSource()).stop(); }
                if (progress <= 0f) { progress = 0f; ((javax.swing.Timer) e.getSource()).stop(); }
                repaint();
            });

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; anim.start(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; anim.start(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(blend(normalBg, hoverBg, progress));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class NavButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;

        public NavButton(String text, String iconSymbol) {
            super("  " + iconSymbol + "   " + text);
            setFont(new Font(FONT, Font.BOLD, 13));
            setForeground(TEXT_MUTED);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(12, 18, 12, 18));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? PRIMARY_HOVER : TEXT_MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (active) {
                g2.setColor(new Color(30, 110, 170, 22));
                g2.fill(new RoundRectangle2D.Float(1, 3, w - 2, h - 3, h, h));
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h - 2, h, h));
                g2.setColor(PRIMARY);
                g2.fill(new Ellipse2D.Float(w - 26, h / 2f - 4, 8, 8));
            } else if (hovered) {
                g2.setColor(new Color(255, 255, 255, 170));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h - 2, h, h));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ModernComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(PRIMARY);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(32, 32));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        }
    }

    private static class ModernScrollBarUI extends BasicScrollBarUI {
        private JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(12, 12);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(Color.WHITE);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? new Color(0x7FB6E0) : new Color(0xA9D0EE));
            g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 10, 10));
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        System.setProperty("sun.java2d.d3d", "false");

        UIManager.put("OptionPane.background", SURFACE_LOWEST);
        UIManager.put("Panel.background", SURFACE_LOWEST);
        UIManager.put("OptionPane.messageForeground", TEXT_DARK);
        UIManager.put("OptionPane.messageFont", new Font(FONT, Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font(FONT, Font.BOLD, 12));

        SwingUtilities.invokeLater(() -> new LaundryFrame().setVisible(true));
    }
}
