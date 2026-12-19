package gui;

import exception.DataAccessException;
import exception.ValidasiException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Admin;
import model.Dosen;
import model.Mahasiswa;
import model.Role;
import model.User;
import service.AuthService;
import service.UserService;

/** Halaman administrator bergaya Emerald & Navy Card-Based. */
public class AdminPage extends DashboardPage {

    private final UserService userService = new UserService();
    private Role roleAktif = Role.MAHASISWA;
    private JButton btnTabMahasiswa;
    private JButton btnTabDosen;

    private final JLabel lblStatAktif = new JLabel("0");
    private final JLabel lblStatMhs = new JLabel("0");
    private final JLabel lblStatDosen = new JLabel("0");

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
        // --- 3 Kartu Metrik Atas ---
        JPanel statRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statRow.setOpaque(false);
        statRow.add(UiUtil.statCard("Kategori Ditampilkan", lblStatAktif, "Data aktif pada tabel", UiUtil.WARNA_EMERALD));
        statRow.add(UiUtil.statCard("Total Akun Mahasiswa", lblStatMhs, "Peserta ujian terdaftar", UiUtil.WARNA_NAVY));
        statRow.add(UiUtil.statCard("Total Akun Dosen", lblStatDosen, "Pengampu & pembuat soal", UiUtil.WARNA_PERINGATAN));

        // --- Kartu Utama Tabel & Filter ---
        JPanel mainCard = UiUtil.card(16, 18);

        JPanel filterBar = new JPanel(new BorderLayout());
        filterBar.setOpaque(false);
        filterBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JPanel pillGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pillGroup.setOpaque(false);
        JLabel lblFilter = new JLabel("Manajemen Akun:");
        lblFilter.setFont(lblFilter.getFont().deriveFont(Font.BOLD, 14f));
        lblFilter.setForeground(UiUtil.WARNA_NAVY_GELAP);

        btnTabMahasiswa = UiUtil.primaryButton("Mahasiswa");
        btnTabDosen = UiUtil.secondaryButton("Dosen");
        btnTabMahasiswa.addActionListener(e -> tampilkanDaftarAkun(Role.MAHASISWA));
        btnTabDosen.addActionListener(e -> tampilkanDaftarAkun(Role.DOSEN));

        pillGroup.add(lblFilter);
        pillGroup.add(btnTabMahasiswa);
        pillGroup.add(btnTabDosen);

        JButton btnRefresh = UiUtil.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> tampilkanDaftarAkun(roleAktif));

        filterBar.add(pillGroup, BorderLayout.WEST);
        filterBar.add(btnRefresh, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(UiUtil.WARNA_BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        aksi.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        aksi.add(tombol(UiUtil.primaryButton("+ Tambah Akun"), this::tambahAkun));
        aksi.add(tombol(UiUtil.navyButton("Ubah"), this::ubahAkun));
        aksi.add(tombol(UiUtil.warningButton("Reset Password"), this::resetPassword));
        aksi.add(tombol(UiUtil.dangerButton("Hapus"), this::hapusAkun));

        mainCard.add(filterBar, BorderLayout.NORTH);
        mainCard.add(scroll, BorderLayout.CENTER);
        mainCard.add(aksi, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);
        wrapper.add(statRow, BorderLayout.NORTH);
        wrapper.add(mainCard, BorderLayout.CENTER);
        contentPanel.add(wrapper, BorderLayout.CENTER);
    }

    private JButton tombol(JButton b, Runnable aksi) {
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private void perbaruiGayaTab() {
        boolean isMhs = roleAktif == Role.MAHASISWA;
        btnTabMahasiswa.setBackground(isMhs ? UiUtil.WARNA_EMERALD_GELAP : Color.WHITE);
        btnTabMahasiswa.setForeground(isMhs ? Color.WHITE : UiUtil.WARNA_TEKS);
        btnTabDosen.setBackground(!isMhs ? UiUtil.WARNA_EMERALD_GELAP : Color.WHITE);
        btnTabDosen.setForeground(!isMhs ? Color.WHITE : UiUtil.WARNA_TEKS);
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
        this.roleAktif = role;
        perbaruiGayaTab();
        try {
            List<User> listMhs = userService.getAkunByRole(Role.MAHASISWA);
            List<User> listDosen = userService.getAkunByRole(Role.DOSEN);
            daftar = role == Role.MAHASISWA ? listMhs : listDosen;

            lblStatAktif.setText(daftar.size() + " " + role.getLabel());
            lblStatMhs.setText(listMhs.size() + " Akun");
            lblStatDosen.setText(listDosen.size() + " Akun");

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
        Role role = roleAktif;
        JTextField txtNama = UiUtil.textField(25);
        JTextField txtUsername = UiUtil.textField(25);
        JTextField txtNomor = UiUtil.textField(25);
        JPasswordField txtPassword = UiUtil.passwordField(25);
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
        JTextField txtNama = UiUtil.textField(25);
        txtNama.setText(user.getNama());
        JTextField txtUsername = UiUtil.textField(25);
        txtUsername.setText(user.getUsername());
        JTextField txtNomor = UiUtil.textField(25);
        txtNomor.setText(user.getNomorInduk());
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
        tampilkanDaftarAkun(roleAktif);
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
        tampilkanDaftarAkun(roleAktif);
    }

    public void resetPassword() {
        User user = terpilih();
        if (user == null || !UiUtil.konfirmasi(this, "Reset password akun " + user.getNama() + "?")) {
            return;
        }
        try {
            String baru = userService.resetPassword(user);
            JTextField tampil = UiUtil.textField(18);
            tampil.setText(baru);
            tampil.setEditable(false);
            JOptionPane.showMessageDialog(this, new Object[]{
                "Password baru untuk " + user.getUsername() + ":", tampil,
                "Berikan password ini ke pemilik akun."}, "Reset Password", JOptionPane.INFORMATION_MESSAGE);
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
    }
}