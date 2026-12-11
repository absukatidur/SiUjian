package gui;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import exception.DataAccessException;
import exception.LoginGagalException;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;
import model.User;
import service.AuthService;

public class LoginPage extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);

    public LoginPage() {
        super("SiUjian - Login");
        initComponents();
    }

    private void initComponents() {
        JLabel judul = new JLabel("SiUjian", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 26f));
        judul.setForeground(UiUtil.WARNA_UTAMA);
        JLabel sub = new JLabel("Sistem Ujian Online", SwingConstants.CENTER);

        JPanel header = new JPanel(new BorderLayout());
        header.add(judul, BorderLayout.CENTER);
        header.add(sub, BorderLayout.SOUTH);

        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> prosesLogin());

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.add(header, BorderLayout.NORTH);
        root.add(UiUtil.form("Username", txtUsername, "Password", txtPassword), BorderLayout.CENTER);
        root.add(btnLogin, BorderLayout.SOUTH);
        setContentPane(UiUtil.padding(root, 24));

        getRootPane().setDefaultButton(btnLogin);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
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
