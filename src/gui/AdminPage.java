package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import exception.DataAccessException;
import exception.ValidasiException;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;
import model.Role;
import model.User;
import service.AuthService;
import service.UserService;

/** Halaman administrator: kelola akun mahasiswa dan dosen. */
public class AdminPage extends DashboardPage {

    private final UserService userService = new UserService();
    private final JComboBox<Role> cbRole = new JComboBox<>(new Role[]{Role.MAHASISWA, Role.DOSEN});
    private final DefaultTableModel model = UiUtil.tableModel("Nama", "Username", "NIM");
    private final JTable tabel = UiUtil.table(model);
    private List<User> daftar = new ArrayList<>();

    public AdminPage(Admin admin, AuthService authService) {
        super(admin, authService);
        initComponents();
        tampilkanDaftarAkun(Role.MAHASISWA);
    }

    @Override
    protected void initComponents() {
        cbRole.addActionListener(e -> tampilkanDaftarAkun(roleTerpilih()));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Jenis akun:"));
        atas.add(cbRole);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksi.add(tombol("Tambah", this::tambahAkun));
        aksi.add(tombol("Ubah", this::ubahAkun));
        aksi.add(tombol("Hapus", this::hapusAkun));
        aksi.add(tombol("Reset Password", this::resetPassword));
        aksi.add(tombol("Refresh", () -> tampilkanDaftarAkun(roleTerpilih())));

        contentPanel.add(atas, BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        contentPanel.add(aksi, BorderLayout.SOUTH);
    }

    private JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private Role roleTerpilih() {
        return (Role) cbRole.getSelectedItem();
    }

    private String labelNomorInduk(Role role) {
        return role == Role.MAHASISWA ? "NIM" : "NIP";
    }

    private User terpilih() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            UiUtil.info(this, "Pilih akun pada tabel terlebih dahulu.");
            return null;
        }
        return daftar.get(row);
    }

    public void tampilkanDaftarAkun(Role role) {
        try {
            daftar = userService.getAkunByRole(role);
            model.setColumnIdentifiers(new Object[]{"Nama", "Username", labelNomorInduk(role)});
            model.setRowCount(0);
            for (User u : daftar) {
                model.addRow(new Object[]{u.getNama(), u.getUsername(), u.getNomorInduk()});
            }
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
    }

    public void tambahAkun() {
        Role role = roleTerpilih();
        JTextField txtNama = new JTextField(25);
        JTextField txtUsername = new JTextField(25);
        JTextField txtNomor = new JTextField(25);
        JPasswordField txtPassword = new JPasswordField(25);
        JPanel form = UiUtil.form("Nama", txtNama, "Username", txtUsername,
                labelNomorInduk(role), txtNomor, "Password awal", txtPassword);

        while (UiUtil.dialogForm(this, "Tambah Akun " + role.getLabel(), form)) {
            String nama = txtNama.getText().trim();
            String username = txtUsername.getText().trim();
            String nomor = txtNomor.getText().trim();
            User baru = role == Role.MAHASISWA
                    ? new Mahasiswa(0, nama, username, nomor)
                    : new Dosen(0, nama, username, nomor);
            try {
                userService.tambahAkun(baru, new String(txtPassword.getPassword()));
                UiUtil.info(this, "Akun berhasil ditambahkan.");
                break;
            } catch (ValidasiException | DataAccessException e) {
                UiUtil.error(this, e.getMessage());
            }
        }
        tampilkanDaftarAkun(role);
    }

    public void ubahAkun() {
        User user = terpilih();
        if (user == null) {
            return;
        }
        JTextField txtNama = new JTextField(user.getNama(), 25);
        JTextField txtUsername = new JTextField(user.getUsername(), 25);
        JTextField txtNomor = new JTextField(user.getNomorInduk(), 25);
        JPanel form = UiUtil.form("Nama", txtNama, "Username", txtUsername,
                labelNomorInduk(user.getRole()), txtNomor);

        while (UiUtil.dialogForm(this, "Ubah Akun", form)) {
            user.setNama(txtNama.getText().trim());
            user.setUsername(txtUsername.getText().trim());
            if (user instanceof Mahasiswa m) {
                m.setNim(txtNomor.getText().trim());
            } else if (user instanceof Dosen d) {
                d.setNip(txtNomor.getText().trim());
            }
            try {
                userService.ubahAkun(user);
                break;
            } catch (ValidasiException | DataAccessException e) {
                UiUtil.error(this, e.getMessage());
            }
        }
        tampilkanDaftarAkun(roleTerpilih());
    }

    public void hapusAkun() {
        User user = terpilih();
        if (user == null || !UiUtil.konfirmasi(this, "Hapus akun " + user.getNama() + "?")) {
            return;
        }
        try {
            userService.hapusAkun(user);
        } catch (ValidasiException | DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
        tampilkanDaftarAkun(roleTerpilih());
    }

    public void resetPassword() {
        User user = terpilih();
        if (user == null || !UiUtil.konfirmasi(this, "Reset password akun " + user.getNama() + "?")) {
            return;
        }
        try {
            String baru = userService.resetPassword(user);
            JTextField tampil = new JTextField(baru);
            tampil.setEditable(false);
            JOptionPane.showMessageDialog(this, new Object[]{
                "Password baru untuk " + user.getUsername() + ":", tampil,
                "Berikan password ini ke pemilik akun."}, "Reset Password", JOptionPane.INFORMATION_MESSAGE);
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
    }
}
