package gui;

import java.awt.BorderLayout;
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
import dao.DatabaseConnection;
import exception.DataAccessException;
import exception.ValidasiException;
import model.User;
import service.AuthService;

/**
 * Kerangka halaman setelah login: header, tombol ubah password dan logout.
 * Isi halaman dibuat oleh subclass di initComponents().
 */
public abstract class DashboardPage extends JFrame {

    protected final User currentUser;
    protected final AuthService authService;
    protected final JPanel contentPanel = new JPanel(new BorderLayout());

    protected DashboardPage(User user, AuthService authService) {
        super("SiUjian - " + user.getRole().getLabel());
        this.currentUser = user;
        this.authService = authService;

        JLabel lblUser = new JLabel("SiUjian  |  " + user.getNama() + "  (" + user.getRole().getLabel() + ")");
        lblUser.setFont(lblUser.getFont().deriveFont(Font.BOLD, 14f));
        lblUser.setForeground(java.awt.Color.WHITE);

        JButton btnPassword = new JButton("Ubah Password");
        btnPassword.addActionListener(e -> ubahPassword());
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(btnPassword);
        kanan.add(btnLogout);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiUtil.WARNA_UTAMA);
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        header.add(lblUser, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);

        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        getContentPane().setLayout(new BorderLayout());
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
        setSize(1050, 650);
        setLocationRelativeTo(null);
        // initComponents() dipanggil di akhir constructor subclass,
        // karena field milik subclass belum terisi saat constructor ini berjalan.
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
