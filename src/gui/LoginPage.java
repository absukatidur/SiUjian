package gui;

import dao.DatabaseConnection;
import exception.DataAccessException;
import exception.LoginGagalException;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;
import model.User;
import service.AuthService;

public class LoginPage extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField txtUsername = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);
    private boolean tampilSandi = false;

    public LoginPage() {
        super("SiUjian — Portal Ujian Terpadu");
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buatPanelKiri());
        root.add(buatPanelKanan());
        setContentPane(root);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
    }

    /** Panel Kiri: Identitas SiUjian, Hero Title, & Kartu Status Sesi (Nuansa Mint-Emerald). */
    private JPanel buatPanelKiri() {
        JPanel kiri = new JPanel(new BorderLayout(0, 20));
        kiri.setBackground(UiUtil.WARNA_MINT_BG);
        kiri.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UiUtil.WARNA_MINT_BORDER),
                BorderFactory.createEmptyBorder(34, 42, 28, 42)));

        // --- Top Bar Logo + Pill Versi ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandBox.setOpaque(false);
        brandBox.add(buatIkonLogo());

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        JLabel lblBrand = new JLabel("SiUjian");
        lblBrand.setFont(lblBrand.getFont().deriveFont(Font.BOLD, 17f));
        lblBrand.setForeground(UiUtil.WARNA_NAVY);
        JLabel lblSubBrand = new JLabel("Sistem Evaluasi Akademik");
        lblSubBrand.setFont(lblSubBrand.getFont().deriveFont(12f));
        lblSubBrand.setForeground(UiUtil.WARNA_MUTED);
        brandText.add(lblBrand);
        brandText.add(lblSubBrand);
        brandBox.add(brandText);

        JLabel pillVersi = UiUtil.badge("JAVA CBT v2.0", new Color(209, 250, 229), UiUtil.WARNA_EMERALD_GELAP);
        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        pillWrap.setOpaque(false);
        pillWrap.add(pillVersi);

        topBar.add(brandBox, BorderLayout.WEST);
        topBar.add(pillWrap, BorderLayout.EAST);

        // --- Hero + Kartu Status Sesi ---
        JPanel centerBox = new JPanel();
        centerBox.setLayout(new BoxLayout(centerBox, BoxLayout.Y_AXIS));
        centerBox.setOpaque(false);

        JLabel heroTitle = new JLabel("<html>Portal Ujian<br>Terpadu Mahasiswa</html>");
        heroTitle.setFont(heroTitle.getFont().deriveFont(Font.BOLD, 34f));
        heroTitle.setForeground(UiUtil.WARNA_NAVY_GELAP);
        heroTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel heroDesc = new JLabel("<html>Lingkungan ujian terawasi untuk pelaksanaan Kuis, UTS, dan UAS "
                + "secara serentak dengan penyimpanan otomatis.</html>");
        heroDesc.setFont(heroDesc.getFont().deriveFont(13.5f));
        heroDesc.setForeground(new Color(71, 85, 105));
        heroDesc.setAlignmentX(LEFT_ALIGNMENT);

        centerBox.add(Box.createVerticalStrut(10));
        centerBox.add(heroTitle);
        centerBox.add(Box.createVerticalStrut(12));
        centerBox.add(heroDesc);
        centerBox.add(Box.createVerticalStrut(26));
        centerBox.add(buatKartuInfoSesi());

        // --- Footer Kiri ---
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiUtil.WARNA_MINT_BORDER),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)));
        JLabel lblKendala = new JLabel("Kendala akun? Hubungi Dosen Pengampu atau Admin.");
        lblKendala.setFont(lblKendala.getFont().deriveFont(11.5f));
        lblKendala.setForeground(UiUtil.WARNA_MUTED);
        JLabel lblExt = new JLabel("JDBC MySQL");
        lblExt.setFont(lblExt.getFont().deriveFont(Font.BOLD, 11.5f));
        lblExt.setForeground(UiUtil.WARNA_EMERALD_GELAP);
        footer.add(lblKendala, BorderLayout.WEST);
        footer.add(lblExt, BorderLayout.EAST);

        kiri.add(topBar, BorderLayout.NORTH);
        kiri.add(centerBox, BorderLayout.CENTER);
        kiri.add(footer, BorderLayout.SOUTH);
        return kiri;
    }

    /** Kartu putih informasi sesi aktif & aturan ujian pada panel kiri. */
    private JPanel buatKartuInfoSesi() {
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(Color.WHITE);
        kartu.setAlignmentX(LEFT_ALIGNMENT);
        kartu.setMaximumSize(new Dimension(460, 260));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        new UiUtil.RoundedLineBorder(UiUtil.WARNA_MINT_BORDER, 1, 14),
                        BorderFactory.createMatteBorder(0, 4, 0, 0, UiUtil.WARNA_EMERALD)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        // Baris 1: Sesi Berlangsung + Badge Server
        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        row1.setAlignmentX(LEFT_ALIGNMENT);

        JPanel sesiCol = new JPanel();
        sesiCol.setLayout(new BoxLayout(sesiCol, BoxLayout.Y_AXIS));
        sesiCol.setOpaque(false);
        JLabel lblTag = new JLabel("Sesi Berlangsung");
        lblTag.setFont(lblTag.getFont().deriveFont(11.5f));
        lblTag.setForeground(UiUtil.WARNA_MUTED);
        JLabel lblTahun = new JLabel("Tahun Akademik 2026/2027");
        lblTahun.setFont(lblTahun.getFont().deriveFont(Font.BOLD, 15f));
        lblTahun.setForeground(UiUtil.WARNA_NAVY);
        sesiCol.add(lblTag);
        sesiCol.add(Box.createVerticalStrut(2));
        sesiCol.add(lblTahun);

        JLabel badgeServer = UiUtil.badge("● Server Siap", UiUtil.WARNA_MINT_BG, UiUtil.WARNA_EMERALD_GELAP);
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(badgeServer);

        row1.add(sesiCol, BorderLayout.WEST);
        row1.add(badgeWrap, BorderLayout.EAST);

        // Baris 2: Node & Waktu Server
        JPanel row2 = new JPanel(new GridLayout(1, 2, 12, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(LEFT_ALIGNMENT);
        row2.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, UiUtil.WARNA_BORDER),
                BorderFactory.createEmptyBorder(10, 0, 10, 0)));

        String jamSekarang = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + " WITA";
        row2.add(buatKolomMeta("Node Server", "CBT-LOCAL-01"));
        row2.add(buatKolomMeta("Waktu Sistem", jamSekarang));

        // Baris 3: 3 Poin Aturan
        JPanel row3 = new JPanel(new GridLayout(3, 1, 0, 6));
        row3.setOpaque(false);
        row3.setAlignmentX(LEFT_ALIGNMENT);
        row3.add(buatItemAturan("✓  Timer berjalan otomatis setelah ujian dimulai"));
        row3.add(buatItemAturan("✓  Setiap pilihan jawaban langsung tersimpan ke database"));
        row3.add(buatItemAturan("✓  Pengumpulan otomatis saat batas waktu berakhir"));

        kartu.add(row1);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(row2);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(row3);
        return kartu;
    }

    private JPanel buatKolomMeta(String judul, String nilai) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel l1 = new JLabel(judul);
        l1.setFont(l1.getFont().deriveFont(11f));
        l1.setForeground(UiUtil.WARNA_MUTED);
        JLabel l2 = new JLabel(nilai);
        l2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        l2.setForeground(UiUtil.WARNA_TEKS);
        p.add(l1);
        p.add(Box.createVerticalStrut(2));
        p.add(l2);
        return p;
    }

    private JLabel buatItemAturan(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(12f));
        l.setForeground(new Color(51, 65, 85));
        return l;
    }

    /** Panel Kanan: Kartu Form Login Putih Terpusat. */
    private JPanel buatPanelKanan() {
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(UiUtil.WARNA_BG);

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Color.WHITE);
        formCard.setPreferredSize(new Dimension(410, 445));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                new UiUtil.RoundedLineBorder(UiUtil.WARNA_BORDER, 1, 16),
                BorderFactory.createEmptyBorder(30, 32, 26, 32)));

        JLabel lblMasuk = new JLabel("Masuk ke Sesi Ujian");
        lblMasuk.setFont(lblMasuk.getFont().deriveFont(Font.BOLD, 22f));
        lblMasuk.setForeground(UiUtil.WARNA_NAVY_GELAP);
        lblMasuk.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Masukkan username dan kata sandi akun Anda.");
        lblSub.setFont(lblSub.getFont().deriveFont(12.5f));
        lblSub.setForeground(UiUtil.WARNA_MUTED);
        lblSub.setAlignmentX(LEFT_ALIGNMENT);

        // Field Username
        JLabel lblUser = new JLabel("Username / NIM / NIP");
        lblUser.setFont(lblUser.getFont().deriveFont(Font.BOLD, 12.5f));
        lblUser.setForeground(UiUtil.WARNA_TEKS);
        lblUser.setAlignmentX(LEFT_ALIGNMENT);

        UiUtil.styleInput(txtUsername);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUsername.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblHintUser = new JLabel("Gunakan akun Mahasiswa, Dosen, atau Administrator");
        lblHintUser.setFont(lblHintUser.getFont().deriveFont(11f));
        lblHintUser.setForeground(UiUtil.WARNA_MUTED);
        lblHintUser.setAlignmentX(LEFT_ALIGNMENT);

        // Field Password + Toggle Lihat Sandi
        JPanel rowLabelPass = new JPanel(new BorderLayout());
        rowLabelPass.setOpaque(false);
        rowLabelPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        rowLabelPass.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("Kata sandi");
        lblPass.setFont(lblPass.getFont().deriveFont(Font.BOLD, 12.5f));
        lblPass.setForeground(UiUtil.WARNA_TEKS);

        JButton btnTogglePass = new JButton("Tampilkan");
        btnTogglePass.setFont(btnTogglePass.getFont().deriveFont(Font.BOLD, 11.5f));
        btnTogglePass.setForeground(UiUtil.WARNA_EMERALD_GELAP);
        btnTogglePass.setBorderPainted(false);
        btnTogglePass.setContentAreaFilled(false);
        btnTogglePass.setFocusPainted(false);
        btnTogglePass.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        char defaultEcho = txtPassword.getEchoChar();
        btnTogglePass.addActionListener(e -> {
            tampilSandi = !tampilSandi;
            txtPassword.setEchoChar(tampilSandi ? (char) 0 : defaultEcho);
            btnTogglePass.setText(tampilSandi ? "Sembunyikan" : "Tampilkan");
        });

        rowLabelPass.add(lblPass, BorderLayout.WEST);
        rowLabelPass.add(btnTogglePass, BorderLayout.EAST);

        UiUtil.styleInput(txtPassword);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);

        // Tombol Utama Masuk (Emerald)
        JButton btnLogin = UiUtil.primaryButton("Masuk ke Ujian  →");
        btnLogin.setFont(btnLogin.getFont().deriveFont(Font.BOLD, 14f));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnLogin);

        // Footer Kartu Login (Cek Koneksi DB)
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(UiUtil.WARNA_BORDER);

        JPanel rowBottom = new JPanel(new BorderLayout());
        rowBottom.setOpaque(false);
        rowBottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        rowBottom.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblCekInfo = new JLabel("Pastikan layanan MySQL aktif");
        lblCekInfo.setFont(lblCekInfo.getFont().deriveFont(11.5f));
        lblCekInfo.setForeground(UiUtil.WARNA_MUTED);

        JButton btnCekDb = UiUtil.secondaryButton("Cek Koneksi");
        btnCekDb.setFont(btnCekDb.getFont().deriveFont(Font.BOLD, 11.5f));
        btnCekDb.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btnCekDb.addActionListener(e -> cekKoneksiDatabase());

        rowBottom.add(lblCekInfo, BorderLayout.WEST);
        rowBottom.add(btnCekDb, BorderLayout.EAST);

        formCard.add(lblMasuk);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(lblSub);
        formCard.add(Box.createVerticalStrut(22));
        formCard.add(lblUser);
        formCard.add(Box.createVerticalStrut(6));
        formCard.add(txtUsername);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(lblHintUser);
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(rowLabelPass);
        formCard.add(Box.createVerticalStrut(6));
        formCard.add(txtPassword);
        formCard.add(Box.createVerticalStrut(22));
        formCard.add(btnLogin);
        formCard.add(Box.createVerticalStrut(20));
        formCard.add(sep);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(rowBottom);

        kanan.add(formCard, new GridBagConstraints());
        return kanan;
    }

    /** Ikon topi toga kustom berbasis Graphics2D (tanpa file gambar eksternal). */
    private JPanel buatIkonLogo() {
        JPanel ikon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiUtil.WARNA_EMERALD_GELAP);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                int[] xPts = {21, 33, 21, 9};
                int[] yPts = {12, 18, 24, 18};
                g2.drawPolygon(xPts, yPts, 4);
                g2.drawLine(14, 21, 14, 27);
                g2.drawLine(28, 21, 28, 27);
                g2.drawArc(14, 24, 14, 6, 180, 180);
                g2.dispose();
            }
        };
        ikon.setOpaque(false);
        ikon.setPreferredSize(new Dimension(42, 42));
        return ikon;
    }

    private void cekKoneksiDatabase() {
        try {
            DatabaseConnection.getInstance().getConnection();
            UiUtil.info(this, "Koneksi ke database MySQL SiUjian berhasil terhubung.");
        } catch (DataAccessException e) {
            UiUtil.error(this, "Gagal terhubung ke database:\n" + e.getMessage());
        }
    }

    public void tampilkanLogin() {
        setVisible(true);
        txtUsername.requestFocusInWindow();
    }

    public void prosesLogin() {
        try {
            User user = authService.login(txtUsername.getText(), new String(txtPassword.getPassword()));
            dispose();
            bukaDashboard(user);
        } catch (LoginGagalException e) {
            UiUtil.error(this, e.getMessage());
            txtPassword.setText("");
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
    }

    /** Halaman yang dibuka ditentukan oleh tipe objek user (subclass). */
    private void bukaDashboard(User user) {
        DashboardPage page;
        if (user instanceof Mahasiswa m) {
            page = new MahasiswaPage(m, authService);
        } else if (user instanceof Dosen d) {
            page = new DosenPage(d, authService);
        } else {
            page = new AdminPage((Admin) user, authService);
        }
        page.setVisible(true);
    }
}