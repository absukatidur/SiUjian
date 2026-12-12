package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import exception.DataAccessException;
import exception.UjianTidakTersediaException;
import exception.WaktuHabisException;
import model.Answer;
import model.Attempt;
import model.Mahasiswa;
import model.PilihanGanda;
import model.Question;
import model.QuestionOption;
import model.Quiz;
import model.StatusAttempt;
import service.AuthService;
import service.ExamService;
import service.QuizTimer;
import service.TimerListener;

/** Halaman mahasiswa: daftar ujian, pengerjaan ujian dengan timer, riwayat nilai. */
public class MahasiswaPage extends DashboardPage implements TimerListener {

    private static final String CARD_DASHBOARD = "dashboard";
    private static final String CARD_UJIAN = "ujian";

    private final Mahasiswa mahasiswa;
    private final ExamService examService = new ExamService();
    private QuizTimer timer;
    private Attempt attemptAktif;

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    // --- dashboard ---
    private final DefaultTableModel modelTersedia =
            UiUtil.tableModel("Judul", "Dosen", "Durasi", "Dibuka", "Ditutup", "Jumlah Soal");
    private final JTable tblTersedia = UiUtil.table(modelTersedia);
    private List<Quiz> daftarTersedia = new ArrayList<>();
    private final DefaultTableModel modelRiwayat =
            UiUtil.tableModel("Ujian", "Mulai", "Selesai", "Status", "Nilai");

    // --- pengerjaan ujian ---
    private final JLabel lblJudul = new JLabel();
    private final JLabel lblTimer = new JLabel();
    private final JLabel lblNomor = new JLabel();
    private final JTextArea txtPertanyaan = new JTextArea(5, 40);
    private final JPanel panelOpsi = new JPanel();
    private final JPanel panelNavigasi = new JPanel(new GridLayout(0, 5, 4, 4));
    private final JButton btnSebelumnya = new JButton("< Sebelumnya");
    private final JButton btnBerikutnya = new JButton("Berikutnya >");
    private final JButton btnKumpulkan = new JButton("Kumpulkan Jawaban");
    private final List<JButton> tombolNomor = new ArrayList<>();
    private final Map<Integer, List<QuestionOption>> urutanOpsi = new HashMap<>();
    private List<Question> soal = new ArrayList<>();
    private int indexAktif;

    public MahasiswaPage(Mahasiswa mahasiswa, AuthService authService) {
        super(mahasiswa, authService);
        this.mahasiswa = mahasiswa;
        initComponents();
        tampilkanUjianTersedia();
        tampilkanRiwayatNilai();
    }

    @Override
    protected void initComponents() {
        cardPanel.add(buatPanelDashboard(), CARD_DASHBOARD);
        cardPanel.add(buatPanelUjian(), CARD_UJIAN);
        contentPanel.add(cardPanel, BorderLayout.CENTER);
    }

    private JPanel buatPanelDashboard() {
        // Tab ujian tersedia
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> tampilkanUjianTersedia());
        JButton btnMulai = new JButton("Mulai / Lanjutkan Ujian");
        btnMulai.addActionListener(e -> mulaiUjianTerpilih());
        tblTersedia.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    mulaiUjianTerpilih();
                }
            }
        });
        JPanel aksiTersedia = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksiTersedia.add(btnRefresh);
        aksiTersedia.add(btnMulai);
        JPanel tabTersedia = new JPanel(new BorderLayout(0, 8));
        tabTersedia.add(new JLabel("Pilih ujian lalu klik \"Mulai\". Timer langsung berjalan setelah ujian dimulai."),
                BorderLayout.NORTH);
        tabTersedia.add(new JScrollPane(tblTersedia), BorderLayout.CENTER);
        tabTersedia.add(aksiTersedia, BorderLayout.SOUTH);

        // Tab riwayat & nilai
        JButton btnRefreshRiwayat = new JButton("Refresh");
        btnRefreshRiwayat.addActionListener(e -> tampilkanRiwayatNilai());
        JPanel aksiRiwayat = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksiRiwayat.add(btnRefreshRiwayat);
        JPanel tabRiwayat = new JPanel(new BorderLayout(0, 8));
        tabRiwayat.add(new JScrollPane(UiUtil.table(modelRiwayat)), BorderLayout.CENTER);
        tabRiwayat.add(aksiRiwayat, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Ujian Tersedia", UiUtil.padding(tabTersedia, 8));
        tabs.addTab("Riwayat & Nilai", UiUtil.padding(tabRiwayat, 8));
        JPanel p = new JPanel(new BorderLayout());
        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatPanelUjian() {
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 18f));
        lblTimer.setFont(lblTimer.getFont().deriveFont(Font.BOLD, 22f));
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(lblJudul, BorderLayout.WEST);
        atas.add(lblTimer, BorderLayout.EAST);
        atas.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        lblNomor.setFont(lblNomor.getFont().deriveFont(Font.BOLD));
        txtPertanyaan.setEditable(false);
        txtPertanyaan.setLineWrap(true);
        txtPertanyaan.setWrapStyleWord(true);
        txtPertanyaan.setFont(txtPertanyaan.getFont().deriveFont(15f));
        panelOpsi.setLayout(new BoxLayout(panelOpsi, BoxLayout.Y_AXIS));

        JPanel kepalaSoal = new JPanel(new BorderLayout(0, 6));
        kepalaSoal.add(lblNomor, BorderLayout.NORTH);
        kepalaSoal.add(new JScrollPane(txtPertanyaan), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.add(kepalaSoal, BorderLayout.NORTH);
        tengah.add(new JScrollPane(panelOpsi), BorderLayout.CENTER);

        JPanel navWrapper = new JPanel(new BorderLayout());
        navWrapper.setBorder(BorderFactory.createTitledBorder("Nomor Soal"));
        navWrapper.add(panelNavigasi, BorderLayout.NORTH);
        navWrapper.setPreferredSize(new Dimension(260, 0));

        btnSebelumnya.addActionListener(e -> tampilkanSoal(soal.get(indexAktif - 1)));
        btnBerikutnya.addActionListener(e -> tampilkanSoal(soal.get(indexAktif + 1)));
        btnKumpulkan.addActionListener(e -> kumpulkanJawaban());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnSebelumnya);
        bawah.add(btnBerikutnya);
        bawah.add(btnKumpulkan);

        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.add(atas, BorderLayout.NORTH);
        p.add(tengah, BorderLayout.CENTER);
        p.add(navWrapper, BorderLayout.EAST);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    // ===================================================================
    // Dashboard
    // ===================================================================

    public void tampilkanUjianTersedia() {
        try {
            daftarTersedia = examService.getUjianTersedia(mahasiswa);
            modelTersedia.setRowCount(0);
            for (Quiz q : daftarTersedia) {
                modelTersedia.addRow(new Object[]{q.getJudul(), q.getDosen().getNama(),
                    q.getDurasiMenit() + " menit", UiUtil.format(q.getWaktuBuka()),
                    UiUtil.format(q.getWaktuTutup()), q.getJumlahSoal()});
            }
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
    }

    public void tampilkanRiwayatNilai() {
        try {
            modelRiwayat.setRowCount(0);
            for (Attempt a : examService.getRiwayat(mahasiswa)) {
                modelRiwayat.addRow(new Object[]{a.getQuiz().getJudul(), UiUtil.format(a.getWaktuMulai()),
                    UiUtil.format(a.getWaktuSelesai()), UiUtil.label(a.getStatus()),
                    UiUtil.formatNilai(a.getNilai())});
            }
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
        }
    }

    private void mulaiUjianTerpilih() {
        int row = tblTersedia.getSelectedRow();
        if (row < 0) {
            UiUtil.info(this, "Pilih ujian terlebih dahulu.");
            return;
        }
        mulaiUjian(daftarTersedia.get(row));
    }

    // ===================================================================
    // Pengerjaan ujian
    // ===================================================================

    public void mulaiUjian(Quiz quiz) {
        if (!UiUtil.konfirmasi(this, "Mulai ujian \"" + quiz.getJudul() + "\"?\n"
                + "Durasi " + quiz.getDurasiMenit() + " menit. Timer langsung berjalan "
                + "dan tetap berjalan walaupun aplikasi ditutup.")) {
            return;
        }
        try {
            attemptAktif = examService.mulaiUjian(mahasiswa, quiz);
        } catch (UjianTidakTersediaException e) {
            UiUtil.error(this, e.getMessage());
            tampilkanUjianTersedia();
            tampilkanRiwayatNilai();
            return;
        } catch (DataAccessException e) {
            UiUtil.error(this, e.getMessage());
            return;
        }

        soal = attemptAktif.getQuiz().getQuestions();
        urutanOpsi.clear();
        for (Question q : soal) {
            urutanOpsi.put(q.getIdQuestion(), q.getOpsiUntukDitampilkan());
        }
        buatTombolNavigasi();
        lblJudul.setText(attemptAktif.getQuiz().getJudul());
        onTick(attemptAktif.getSisaDetik());
        tampilkanSoal(soal.get(0));
        cards.show(cardPanel, CARD_UJIAN);

        timer = new QuizTimer(attemptAktif.getSisaDetik(), this);
        timer.start();
    }

    private void buatTombolNavigasi() {
        panelNavigasi.removeAll();
        tombolNomor.clear();
        for (int i = 0; i < soal.size(); i++) {
            Question q = soal.get(i);
            JButton b = new JButton(String.valueOf(i + 1));
            b.setMargin(new java.awt.Insets(2, 2, 2, 2));
            b.addActionListener(e -> tampilkanSoal(q));
            tombolNomor.add(b);
            panelNavigasi.add(b);
        }
        panelNavigasi.revalidate();
    }

    public void tampilkanSoal(Question question) {
        indexAktif = soal.indexOf(question);
        lblNomor.setText("Soal " + (indexAktif + 1) + " dari " + soal.size()
                + "   |   " + question.getTipe() + "   |   Bobot " + question.getBobot());
        txtPertanyaan.setText(question.getPertanyaan());
        txtPertanyaan.setCaretPosition(0);

        panelOpsi.removeAll();
        ButtonGroup group = new ButtonGroup();
        Answer jawaban = attemptAktif.getAnswer(question);
        char huruf = 'A';
        for (QuestionOption opsi : urutanOpsi.get(question.getIdQuestion())) {
            String teks = question instanceof PilihanGanda ? huruf++ + ".  " + opsi.getTeksPilihan()
                    : opsi.getTeksPilihan();
            JRadioButton rb = new JRadioButton(teks);
            rb.setFont(rb.getFont().deriveFont(15f));
            rb.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
            rb.setSelected(jawaban != null && jawaban.getSelectedOption() == opsi);
            rb.addActionListener(e -> pilihJawaban(question, opsi));
            group.add(rb);
            panelOpsi.add(rb);
        }
        panelOpsi.revalidate();
        panelOpsi.repaint();

        btnSebelumnya.setEnabled(indexAktif > 0);
        btnBerikutnya.setEnabled(indexAktif < soal.size() - 1);
        perbaruiNavigasi();
    }

    public void pilihJawaban(Question question, QuestionOption option) {
        try {
            examService.simpanJawaban(attemptAktif, new Answer(question, option));
            perbaruiNavigasi();
        } catch (WaktuHabisException e) {
            selesaikanUjian(StatusAttempt.TIMEOUT, e.getMessage());
        } catch (DataAccessException e) {
            UiUtil.error(this, "Jawaban gagal disimpan. " + e.getMessage());
            tampilkanSoal(question);
        }
    }

    private void perbaruiNavigasi() {
        for (int i = 0; i < tombolNomor.size(); i++) {
            JButton b = tombolNomor.get(i);
            boolean dijawab = attemptAktif.isDijawab(soal.get(i));
            boolean aktif = i == indexAktif;
            // hijau = sudah dijawab, teks biru tebal = soal yang sedang dibuka
            b.setBackground(dijawab ? UiUtil.WARNA_SUKSES : null);
            b.setForeground(dijawab ? Color.WHITE : (aktif ? UiUtil.WARNA_UTAMA : Color.BLACK));
            b.setFont(b.getFont().deriveFont(aktif ? Font.BOLD : Font.PLAIN, aktif ? 15f : 12f));
        }
    }

    public void kumpulkanJawaban() {
        long belum = soal.stream().filter(q -> !attemptAktif.isDijawab(q)).count();
        String pesan = belum > 0
                ? "Masih ada " + belum + " soal yang belum dijawab.\nTetap kumpulkan jawaban?"
                : "Kumpulkan jawaban sekarang?";
        if (UiUtil.konfirmasi(this, pesan)) {
            selesaikanUjian(StatusAttempt.SUBMITTED, null);
        }
    }

    private void selesaikanUjian(StatusAttempt status, String pesanAwal) {
        if (attemptAktif == null) {
            return;
        }
        if (timer != null) {
            timer.stop();
        }
        try {
            double nilai = examService.submitUjian(attemptAktif, status);
            String judul = attemptAktif.getQuiz().getJudul();
            attemptAktif = null;
            cards.show(cardPanel, CARD_DASHBOARD);
            tampilkanUjianTersedia();
            tampilkanRiwayatNilai();
            UiUtil.info(this, (pesanAwal == null ? "" : pesanAwal + "\n\n")
                    + "Ujian \"" + judul + "\" selesai.\nNilai Anda: " + UiUtil.formatNilai(nilai));
        } catch (DataAccessException e) {
            UiUtil.error(this, "Gagal mengumpulkan jawaban: " + e.getMessage()
                    + "\nSilakan klik \"Kumpulkan Jawaban\" lagi.");
        }
    }

    // ===================================================================
    // TimerListener (dipanggil dari thread timer -> pindah ke thread GUI)
    // ===================================================================

    @Override
    public void onTick(long sisaDetik) {
        SwingUtilities.invokeLater(() -> {
            lblTimer.setText("Sisa waktu  " + UiUtil.formatDurasi(sisaDetik));
            lblTimer.setForeground(sisaDetik <= 60 ? UiUtil.WARNA_BAHAYA : UiUtil.WARNA_UTAMA);
        });
    }

    @Override
    public void onTimeUp() {
        SwingUtilities.invokeLater(() -> selesaikanUjian(StatusAttempt.TIMEOUT,
                "Waktu ujian habis. Jawaban Anda dikumpulkan otomatis."));
    }

    @Override
    protected boolean bolehKeluar() {
        if (attemptAktif == null) {
            return true;
        }
        boolean keluar = UiUtil.konfirmasi(this, "Ujian sedang berlangsung.\n"
                + "Jika keluar, waktu tetap berjalan. Anda bisa melanjutkan selama waktu masih ada.\n"
                + "Tetap keluar?");
        if (keluar && timer != null) {
            timer.stop();
        }
        return keluar;
    }
}
