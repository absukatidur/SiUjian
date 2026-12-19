package gui;

import dao.DatabaseConnection;
import exception.DataAccessException;
import exception.ValidasiException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import model.User;
import service.AuthService;

/**
 * Kerangka halaman setelah login dengan tema Navy & Emerald (Option D).
 * Isi halaman dibuat oleh subclass di initComponents().
 */
public abstract class DashboardPage extends JFrame {

    protected final User currentUser;
    protected final AuthService authService;
    protected final JPanel contentPanel = new JPanel(new BorderLayout());

    protected DashboardPage(User user, AuthService authService) {
        super("SiUjian — " + user.getRole().getLabel());
        this.currentUser = user;
        this.authService = authService;

        // Kiri Header: Brand + Badge Peran + Nama User
        JPanel kiriHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiriHeader.setOpaque(false);

        JLabel lblApp = new JLabel("SiUjian");
        lblApp.setFont(lblApp.getFont().deriveFont(Font.BOLD, 17f));
        lblApp.setForeground(Color.WHITE);

        JLabel lblSep = new JLabel("|");
        lblSep.setForeground(new Color(148, 163, 184));

        JLabel lblUser = new JLabel(user.getNama());
        lblUser.setFont(lblUser.getFont().deriveFont(Font.BOLD, 13.5f));
        lblUser.setForeground(new Color(226, 232, 240));

        JLabel badgeRole = UiUtil.badge(user.getRole().getLabel(),
                UiUtil.WARNA_EMERALD_GELAP, Color.WHITE);

        kiriHeader.add(lblApp);
        kiriHeader.add(lblSep);
        kiriHeader.add(lblUser);
        kiriHeader.add(badgeRole);

        // Kanan Header: Tombol Ubah Password & Logout
        JButton btnPassword = UiUtil.styledButton("Ubah Password",
                new Color(30, 64, 175), Color.WHITE, new Color(59, 130, 246));
        btnPassword.addActionListener(e -> ubahPassword());

        JButton btnLogout = UiUtil.dangerButton("Logout");
        btnLogout.addActionListener(e -> logout());

        JPanel kananHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananHeader.setOpaque(false);
        kananHeader.add(btnPassword);
        kananHeader.add(btnLogout);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiUtil.WARNA_NAVY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UiUtil.WARNA_EMERALD),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        header.add(kiriHeader, BorderLayout.WEST);
        header.add(kananHeader, BorderLayout.EAST);

        contentPanel.setBackground(UiUtil.WARNA_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(UiUtil.WARNA_BG);
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(contentPanel, BorderLayout.CENTER);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (bolehKeluar()) {
                    DatabaseConnection.getInstance().closeConnection();
                    System.exit(0);
                }
            }
        });
        setSize(1120, 700);
        setLocationRelativeTo(null);
    }

    /** Membangun isi halaman (diisi oleh tiap subclass). */
    protected abstract void initComponents();

    /** Hook sebelum keluar/logout. Subclass bisa menolak, misalnya saat ujian berjalan. */
    protected boolean bolehKeluar() {
        return true;
    }

    public void ubahPassword() {
        JPasswordField lama = new JPasswordField(18);
        JPasswordField baru = new JPasswordField(18);
        JPasswordField ulang = new JPasswordField(18);
        JPanel form = UiUtil.form("Password lama", lama, "Password baru", baru, "Ulangi password baru", ulang);
        while (UiUtil.dialogForm(this, "Ubah Password", form)) {
            String pBaru = new String(baru.getPassword());
            if (!pBaru.equals(new String(ulang.getPassword()))) {
                UiUtil.error(this, "Konfirmasi password baru tidak sama.");
                continue;
            }
            try {
                authService.ubahPassword(currentUser, new String(lama.getPassword()), pBaru);
                UiUtil.info(this, "Password berhasil diubah.");
                return;
            } catch (ValidasiException | DataAccessException e) {
                UiUtil.error(this, e.getMessage());
            }
        }
    }

    public void logout() {
        if (!UiUtil.konfirmasi(this, "Yakin ingin logout?") || !bolehKeluar()) {
            return;
        }
        authService.logout();
        dispose();
        new LoginPage().tampilkanLogin();
    }
}