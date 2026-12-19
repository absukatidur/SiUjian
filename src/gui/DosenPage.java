package gui;

import exception.DataAccessException;
import exception.ValidasiException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import model.Attempt;
import model.BenarSalah;
import model.Dosen;
import model.PilihanGanda;
import model.Question;
import model.QuestionOption;
import model.Quiz;
import model.StatusAttempt;
import model.StatusQuiz;
import model.TipeSoal;
import service.AuthService;
import service.ExamService;
import service.QuizService;

/** Halaman dosen bergaya Emerald & Navy Card-Based. */
public class DosenPage extends DashboardPage {

    private final Dosen dosen;
    private final QuizService quizService = new QuizService();
    private final ExamService examService = new ExamService();
    private final DefaultTableModel model =
            UiUtil.tableModel("Judul", "Status", "Durasi (menit)", "Dibuka", "Ditutup", "Jumlah Soal");
    private final JTable tabel = UiUtil.table(model);
    private List<Quiz> daftar = new ArrayList<>();

    private final JLabel lblStatTotal = new JLabel("0");
    private final JLabel lblStatAktif = new JLabel("0");
    private final JLabel lblStatDraft = new JLabel("0");

    public DosenPage(Dosen dosen, AuthService authService) {
        super(dosen, authService);
        this.dosen = dosen;
        initComponents();
        kelolaUjian();
    }

    @Override
    protected void initComponents() {
        // --- 3 Kartu Metrik Atas ---
        JPanel statRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statRow.setOpaque(false);
        statRow.add(UiUtil.statCard("Total Ujian", lblStatTotal, "Seluruh paket kuis & ujian", UiUtil.WARNA_NAVY));
        statRow.add(UiUtil.statCard("Dipublikasikan", lblStatAktif, "Tersedia untuk mahasiswa", UiUtil.WARNA_EMERALD));
        statRow.add(UiUtil.statCard("Draft / Selesai", lblStatDraft, "Perlu kelola soal atau ditutup", UiUtil.WARNA_PERINGATAN));

        // --- Kartu Utama ---
        JPanel mainCard = UiUtil.card(16, 18);

        JPanel headerCard = new JPanel(new BorderLayout(0, 4));
        headerCard.setOpaque(false);
        headerCard.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JLabel judul = new JLabel("Daftar Ujian Saya");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));
        judul.setForeground(UiUtil.WARNA_NAVY_GELAP);

        JLabel petunjuk = new JLabel("Alur: Tambah ujian (Draft) → Kelola Soal → Publikasikan → Tutup Ujian → Lihat Hasil.");
        petunjuk.setFont(petunjuk.getFont().deriveFont(12f));
        petunjuk.setForeground(UiUtil.WARNA_MUTED);

        JButton btnRefresh = UiUtil.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> kelolaUjian());

        JPanel judulKiri = new JPanel(new BorderLayout(0, 2));
        judulKiri.setOpaque(false);
        judulKiri.add(judul, BorderLayout.NORTH);
        judulKiri.add(petunjuk, BorderLayout.SOUTH);

        headerCard.add(judulKiri, BorderLayout.WEST);
        headerCard.add(btnRefresh, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(UiUtil.WARNA_BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        aksi.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        aksi.add(tombol(UiUtil.navyButton("+ Tambah"), this::tambahUjian));
        aksi.add(tombol(UiUtil.secondaryButton("Ubah"), () -> denganTerpilih(this::ubahUjian)));
        aksi.add(tombol(UiUtil.secondaryButton("Kelola Soal"), () -> denganTerpilih(this::kelolaSoal)));
        aksi.add(tombol(UiUtil.primaryButton("Publikasikan"), () -> denganTerpilih(this::publikasikanUjian)));
        aksi.add(tombol(UiUtil.warningButton("Tutup Ujian"), () -> denganTerpilih(this::tutupUjian)));
        aksi.add(tombol(UiUtil.navyButton("Lihat Hasil"), () -> denganTerpilih(this::lihatHasilUjian)));
        aksi.add(tombol(UiUtil.dangerButton("Hapus"), () -> denganTerpilih(this::hapusUjian)));

        mainCard.add(headerCard, BorderLayout.NORTH);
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

    private void denganTerpilih(java.util.function.Consumer<Quiz> aksi) {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            UiUtil.info(this, "Pilih ujian pada tabel terlebih dahulu.");
            return;
        }
        aksi.accept(daftar.get(row));
    }

    // ===================================================================
    // Ujian
    // ===================================================================

    public void kelolaUjian() {
        try {
            daftar = quizService.getQuizByDosen(dosen);
            model.setRowCount(0);
            long aktif = 0;
            for (Quiz q : daftar) {
                if (q.getStatus() == StatusQuiz.PUBLISHED) {
                    aktif++;
                }
                model.addRow(new Object[]{q.getJudul(), UiUtil.label(q.getStatus()), q.getDurasiMenit(),
                    UiUtil.format(q.getWaktuBuka()), UiUtil.format(q.getWaktuTutup()), q.getJumlahSoal()});
            }
            lblStatTotal.setText(daftar.size() + " Ujian");
            lblStatAktif.setText(aktif + " Aktif");
            lblStatDraft.setText((daftar.size() - aktif) + " Lainnya");
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
    }

    private void tambahUjian() {
        Quiz q = new Quiz();
        q.setDosen(dosen);
        q.setDurasiMenit(60);
        LocalDateTime buka = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).plusHours(1);
        q.setWaktuBuka(buka);
        q.setWaktuTutup(buka.plusDays(7));
        formUjian(q, "Tambah Ujian");
    }

    private void ubahUjian(Quiz q) {
        formUjian(q, "Ubah Ujian");
    }

    private void formUjian(Quiz q, String judulDialog) {
        JTextField txtJudul = UiUtil.textField(30);
        txtJudul.setText(q.getJudul() == null ? "" : q.getJudul());
        JTextArea txtDeskripsi = new JTextArea(q.getDeskripsi() == null ? "" : q.getDeskripsi(), 4, 30);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        JSpinner spDurasi = new JSpinner(new SpinnerNumberModel(q.getDurasiMenit(), 1, 600, 5));
        JSpinner spBuka = UiUtil.dateSpinner(q.getWaktuBuka());
        JSpinner spTutup = UiUtil.dateSpinner(q.getWaktuTutup());
        JPanel form = UiUtil.form("Judul", txtJudul, "Deskripsi", new JScrollPane(txtDeskripsi),
                "Durasi (menit)", spDurasi, "Waktu dibuka", spBuka, "Waktu ditutup", spTutup);

        while (UiUtil.dialogForm(this, judulDialog, form)) {
            q.setJudul(txtJudul.getText().trim());
            q.setDeskripsi(txtDeskripsi.getText().trim());
            q.setDurasiMenit((Integer) spDurasi.getValue());
            q.setWaktuBuka(UiUtil.nilaiSpinner(spBuka));
            q.setWaktuTutup(UiUtil.nilaiSpinner(spTutup));
            try {
                quizService.simpanQuiz(q);
                break;
            } catch (ValidasiException | DataAccessException e) {
                UiUtil.error(this, e.getMessage());
            }
        }
        kelolaUjian();
    }

    private void hapusUjian(Quiz q) {
        if (!UiUtil.konfirmasi(this, "Hapus ujian \"" + q.getJudul() + "\" beserta semua soalnya?")) {
            return;
        }
        try {
            quizService.hapusQuiz(q);
        } catch (ValidasiException | DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
        kelolaUjian();
    }

    public void publikasikanUjian(Quiz q) {
        if (!UiUtil.konfirmasi(this, "Publikasikan \"" + q.getJudul() + "\"?\n"
                + "Setelah dipublikasikan, soal tidak bisa diubah lagi.")) {
            return;
        }
        try {
            quizService.publikasikan(q);
            UiUtil.info(this, "Ujian dipublikasikan. Mahasiswa bisa mengerjakan sesuai jadwal.");
        } catch (ValidasiException | DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
        kelolaUjian();
    }

    public void tutupUjian(Quiz q) {
        if (!UiUtil.konfirmasi(this, "Tutup ujian \"" + q.getJudul() + "\"?\n"
                + "Mahasiswa yang sedang mengerjakan akan dinilai dengan jawaban yang sudah tersimpan.")) {
            return;
        }
        try {
            quizService.tutup(q);
        } catch (ValidasiException | DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
        kelolaUjian();
    }

    // ===================================================================
    // Soal
    // ===================================================================

    public void kelolaSoal(Quiz quiz) {
        JDialog dlg = new JDialog(this, "Kelola Soal - " + quiz.getJudul(), true);
        DefaultTableModel m = UiUtil.tableModel("No", "Tipe", "Pertanyaan", "Bobot", "Kunci Jawaban");
        JTable t = UiUtil.table(m);
        t.getColumnModel().getColumn(0).setMaxWidth(50);
        t.getColumnModel().getColumn(3).setMaxWidth(70);
        List<Question> soal = new ArrayList<>();

        Runnable muat = () -> {
            try {
                soal.clear();
                soal.addAll(quizService.getSoal(quiz));
                m.setRowCount(0);
                int no = 1;
                for (Question q : soal) {
                    QuestionOption kunci = q.getKunciJawaban();
                    m.addRow(new Object[]{no++, q.getTipe(), UiUtil.ringkas(q.getPertanyaan(), 70), q.getBobot(),
                        kunci == null ? "-" : UiUtil.ringkas(kunci.getTeksPilihan(), 30)});
                }
            } catch (DataAccessException e) {
                UiUtil.error(dlg, e.getMessage());
            }
        };

        boolean bisaUbah = quiz.getStatus() == StatusQuiz.DRAFT;
        JButton btnTambah = UiUtil.primaryButton("+ Tambah Soal");
        btnTambah.addActionListener(e -> {
            if (formSoal(dlg, quiz, null)) {
                muat.run();
            }
        });
        JButton btnUbah = UiUtil.navyButton("Ubah");
        btnUbah.addActionListener(e -> {
            int row = t.getSelectedRow();
            if (row >= 0 && formSoal(dlg, quiz, soal.get(row))) {
                muat.run();
            }
        });
        JButton btnHapus = UiUtil.dangerButton("Hapus");
        btnHapus.addActionListener(e -> {
            int row = t.getSelectedRow();
            if (row >= 0 && UiUtil.konfirmasi(dlg, "Hapus soal nomor " + (row + 1) + "?")) {
                try {
                    quizService.hapusSoal(quiz, soal.get(row));
                } catch (ValidasiException | DataAccessException ex) {
                    UiUtil.error(dlg, ex.getMessage());
                }
                muat.run();
            }
        });
        JButton btnTutup = UiUtil.secondaryButton("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        btnTambah.setEnabled(bisaUbah);
        btnUbah.setEnabled(bisaUbah);
        btnHapus.setEnabled(bisaUbah);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(btnTambah);
        aksi.add(btnUbah);
        aksi.add(btnHapus);
        aksi.add(btnTutup);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setBackground(UiUtil.WARNA_BG);
        if (!bisaUbah) {
            JLabel info = new JLabel("Ujian sudah dipublikasikan/ditutup, soal hanya bisa dilihat.");
            info.setForeground(UiUtil.WARNA_BAHAYA);
            info.setFont(info.getFont().deriveFont(Font.BOLD));
            isi.add(info, BorderLayout.NORTH);
        }
        isi.add(new JScrollPane(t), BorderLayout.CENTER);
        isi.add(aksi, BorderLayout.SOUTH);
        dlg.setContentPane(UiUtil.padding(isi, 14));
        dlg.setSize(880, 500);
        dlg.setLocationRelativeTo(this);
        muat.run();
        dlg.setVisible(true);
        kelolaUjian();
    }

    /** @return true jika soal berhasil disimpan */
    private boolean formSoal(Component parent, Quiz quiz, Question existing) {
        JComboBox<TipeSoal> cbTipe = new JComboBox<>(TipeSoal.values());
        JTextArea txtPertanyaan = new JTextArea(4, 40);
        txtPertanyaan.setLineWrap(true);
        txtPertanyaan.setWrapStyleWord(true);
        JSpinner spBobot = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        JCheckBox cbAcak = new JCheckBox("Acak urutan pilihan untuk tiap mahasiswa");

        JTextField[] txtOpsi = new JTextField[PilihanGanda.MAKS_OPSI];
        JRadioButton[] rbKunci = new JRadioButton[PilihanGanda.MAKS_OPSI];
        ButtonGroup grupPG = new ButtonGroup();
        JPanel panelPG = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < txtOpsi.length; i++) {
            rbKunci[i] = new JRadioButton(String.valueOf((char) ('A' + i)));
            grupPG.add(rbKunci[i]);
            txtOpsi[i] = UiUtil.textField(35);
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            panelPG.add(rbKunci[i], c);
            c.gridx = 1;
            c.weightx = 1;
            panelPG.add(txtOpsi[i], c);
        }
        c.gridy = txtOpsi.length;
        c.gridx = 0;
        c.gridwidth = 2;
        panelPG.add(new JLabel("Pilih huruf untuk kunci jawaban. Kosongkan pilihan yang tidak dipakai "
                + "(minimal " + PilihanGanda.MIN_OPSI + ")."), c);
        rbKunci[0].setSelected(true);

        JRadioButton rbBenar = new JRadioButton("Pernyataan di atas BENAR", true);
        JRadioButton rbSalah = new JRadioButton("Pernyataan di atas SALAH");
        ButtonGroup grupBS = new ButtonGroup();
        grupBS.add(rbBenar);
        grupBS.add(rbSalah);
        JPanel panelBS = new JPanel(new GridBagLayout());
        c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        panelBS.add(rbBenar, c);
        c.gridy = 1;
        panelBS.add(rbSalah, c);

        CardLayout cardOpsi = new CardLayout();
        JPanel panelOpsi = new JPanel(cardOpsi);
        panelOpsi.add(panelPG, TipeSoal.PILIHAN_GANDA.name());
        panelOpsi.add(panelBS, TipeSoal.BENAR_SALAH.name());
        panelOpsi.setBorder(BorderFactory.createTitledBorder("Pilihan Jawaban & Kunci"));
        cbTipe.addActionListener(e -> {
            TipeSoal tipe = (TipeSoal) cbTipe.getSelectedItem();
            cardOpsi.show(panelOpsi, tipe.name());
            cbAcak.setEnabled(tipe == TipeSoal.PILIHAN_GANDA);
        });

        if (existing != null) {
            cbTipe.setSelectedItem(existing.getTipe());
            cbTipe.setEnabled(false);
            txtPertanyaan.setText(existing.getPertanyaan());
            spBobot.setValue(existing.getBobot());
            if (existing instanceof PilihanGanda pg) {
                cbAcak.setSelected(pg.isAcakOpsi());
                List<QuestionOption> opsi = pg.getOptions();
                for (int i = 0; i < opsi.size() && i < txtOpsi.length; i++) {
                    txtOpsi[i].setText(opsi.get(i).getTeksPilihan());
                    rbKunci[i].setSelected(opsi.get(i).isCorrect());
                }
            } else {
                QuestionOption kunci = existing.getKunciJawaban();
                boolean benar = kunci != null && BenarSalah.TEKS_BENAR.equals(kunci.getTeksPilihan());
                rbBenar.setSelected(benar);
                rbSalah.setSelected(!benar);
            }
        }

        JPanel atas = UiUtil.form("Tipe soal", cbTipe, "Pertanyaan", new JScrollPane(txtPertanyaan),
                "Bobot", spBobot, "", cbAcak);
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(panelOpsi, BorderLayout.CENTER);

        String judul = existing == null ? "Tambah Soal" : "Ubah Soal";
        while (UiUtil.dialogForm(parent, judul, isi)) {
            TipeSoal tipe = (TipeSoal) cbTipe.getSelectedItem();
            Question q = Question.create(tipe);
            if (existing != null) {
                q.setIdQuestion(existing.getIdQuestion());
            }
            q.setPertanyaan(txtPertanyaan.getText().trim());
            q.setBobot((Integer) spBobot.getValue());

            if (q instanceof PilihanGanda pg) {
                pg.setAcakOpsi(cbAcak.isSelected());
                boolean kunciKosong = false;
                for (int i = 0; i < txtOpsi.length; i++) {
                    String teks = txtOpsi[i].getText().trim();
                    if (!teks.isEmpty()) {
                        pg.addOption(new QuestionOption(teks, rbKunci[i].isSelected()));
                    } else if (rbKunci[i].isSelected()) {
                        kunciKosong = true;
                    }
                }
                if (kunciKosong) {
                    UiUtil.error(parent, "Kunci jawaban menunjuk pilihan yang masih kosong.");
                    continue;
                }
            } else if (q instanceof BenarSalah bs) {
                bs.setKunci(rbBenar.isSelected());
            }

            try {
                quizService.simpanSoal(quiz, q);
                return true;
            } catch (ValidasiException | DataAccessException e) {
                UiUtil.error(parent, e.getMessage());
            }
        }
        return false;
    }

    // ===================================================================
    // Hasil ujian
    // ===================================================================

    public void lihatHasilUjian(Quiz quiz) {
        List<Attempt> hasil;
        try {
            hasil = examService.getHasilUjian(quiz);
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
            return;
        }
        DefaultTableModel m = UiUtil.tableModel("NIM", "Nama", "Mulai", "Selesai", "Status", "Nilai");
        for (Attempt a : hasil) {
            m.addRow(new Object[]{a.getMahasiswa().getNim(), a.getMahasiswa().getNama(),
                UiUtil.format(a.getWaktuMulai()), UiUtil.format(a.getWaktuSelesai()),
                UiUtil.label(a.getStatus()), UiUtil.formatNilai(a.getNilai())});
        }

        List<Double> nilai = hasil.stream()
                .filter(a -> a.getStatus() != StatusAttempt.IN_PROGRESS && a.getNilai() != null)
                .map(Attempt::getNilai).toList();
        OptionalDouble rata = nilai.stream().mapToDouble(Double::doubleValue).average();
        String ringkasan = "Peserta: " + hasil.size() + "   |   Selesai: " + nilai.size();
        if (rata.isPresent()) {
            ringkasan += String.format("   |   Rata-rata: %.2f   |   Tertinggi: %.2f   |   Terendah: %.2f",
                    rata.getAsDouble(),
                    nilai.stream().mapToDouble(Double::doubleValue).max().getAsDouble(),
                    nilai.stream().mapToDouble(Double::doubleValue).min().getAsDouble());
        }

        JDialog dlg = new JDialog(this, "Hasil Ujian - " + quiz.getJudul(), true);
        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setBackground(UiUtil.WARNA_BG);
        JLabel lbl = new JLabel(ringkasan);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 13f));
        lbl.setForeground(UiUtil.WARNA_NAVY);
        isi.add(lbl, BorderLayout.NORTH);
        isi.add(new JScrollPane(UiUtil.table(m)), BorderLayout.CENTER);
        JButton btnTutup = UiUtil.secondaryButton("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setOpaque(false);
        bawah.add(btnTutup);
        isi.add(bawah, BorderLayout.SOUTH);
        dlg.setContentPane(UiUtil.padding(isi, 14));
        dlg.setSize(880, 460);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }
}