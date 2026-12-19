package gui;

import exception.DataAccessException;
import exception.UjianTidakTersediaException;
import exception.WaktuHabisException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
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

/** Halaman mahasiswa bergaya Emerald & Navy Card-Based (tanpa HashMap). */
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
    private final JLabel lblStatTersedia = new JLabel("0");
    private final JLabel lblStatRiwayat = new JLabel("0");
    private final JLabel lblStatRata = new JLabel("-");

    private JButton btnTabTersedia;
    private JButton btnTabRiwayat;
    private final CardLayout tabCards = new CardLayout();
    private final JPanel tabContent = new JPanel(tabCards);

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
    private final JLabel lblTipeBobot = new JLabel();
    private final JTextArea txtPertanyaan = new JTextArea(5, 40);
    private final JPanel panelOpsi = new JPanel();
    private final JPanel panelNavigasi = new JPanel(new GridLayout(0, 5, 6, 6));
    private final JButton btnSebelumnya = UiUtil.secondaryButton("← Sebelumnya");
    private final JButton btnBerikutnya = UiUtil.navyButton("Berikutnya →");
    private final JButton btnKumpulkan = UiUtil.primaryButton("Kumpulkan Jawaban");
    private final List<JButton> tombolNomor = new ArrayList<>();
    private final List<List<QuestionOption>> urutanOpsi = new ArrayList<>();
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
        cardPanel.setOpaque(false);
        cardPanel.add(buatPanelDashboard(), CARD_DASHBOARD);
        cardPanel.add(buatPanelUjian(), CARD_UJIAN);
        contentPanel.add(cardPanel, BorderLayout.CENTER);
    }

    private JPanel buatPanelDashboard() {
        // --- 3 Kartu Metrik ---
        JPanel statRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statRow.setOpaque(false);
        statRow.add(UiUtil.statCard("Ujian Tersedia", lblStatTersedia, "Siap dikerjakan sekarang", UiUtil.WARNA_EMERALD));
        statRow.add(UiUtil.statCard("Riwayat Pengerjaan", lblStatRiwayat, "Total sesi ujian diikuti", UiUtil.WARNA_NAVY));
        statRow.add(UiUtil.statCard("Rata-Rata Nilai", lblStatRata, "Akumulasi ujian selesai", UiUtil.WARNA_PERINGATAN));

        // --- Kartu Utama Tab Pill ---
        JPanel mainCard = UiUtil.card(16, 18);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JPanel pillGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pillGroup.setOpaque(false);
        btnTabTersedia = UiUtil.primaryButton("Ujian Tersedia");
        btnTabRiwayat = UiUtil.secondaryButton("Riwayat & Nilai");
        btnTabTersedia.addActionListener(e -> pilihTab(true));
        btnTabRiwayat.addActionListener(e -> pilihTab(false));
        pillGroup.add(btnTabTersedia);
        pillGroup.add(btnTabRiwayat);

        JButton btnRefresh = UiUtil.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> {
            tampilkanUjianTersedia();
            tampilkanRiwayatNilai();
        });

        topBar.add(pillGroup, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);

        // Panel Tab 1: Ujian Tersedia
        JButton btnMulai = UiUtil.primaryButton("Mulai / Lanjutkan Ujian  →");
        btnMulai.addActionListener(e -> mulaiUjianTerpilih());
        tblTersedia.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    mulaiUjianTerpilih();
                }
            }
        });
        JPanel aksiTersedia = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        aksiTersedia.setOpaque(false);
        aksiTersedia.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        aksiTersedia.add(btnMulai);

        JLabel infoTersedia = new JLabel("Pilih ujian pada tabel lalu klik Mulai. Timer langsung berjalan setelah ujian dibuka.");
        infoTersedia.setFont(infoTersedia.getFont().deriveFont(12f));
        infoTersedia.setForeground(UiUtil.WARNA_MUTED);
        infoTersedia.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel tabTersedia = new JPanel(new BorderLayout());
        tabTersedia.setOpaque(false);
        tabTersedia.add(infoTersedia, BorderLayout.NORTH);
        tabTersedia.add(new JScrollPane(tblTersedia), BorderLayout.CENTER);
        tabTersedia.add(aksiTersedia, BorderLayout.SOUTH);

        // Panel Tab 2: Riwayat & Nilai
        JPanel tabRiwayat = new JPanel(new BorderLayout());
        tabRiwayat.setOpaque(false);
        tabRiwayat.add(new JScrollPane(UiUtil.table(modelRiwayat)), BorderLayout.CENTER);

        tabContent.setOpaque(false);
        tabContent.add(tabTersedia, "tersedia");
        tabContent.add(tabRiwayat, "riwayat");

        mainCard.add(topBar, BorderLayout.NORTH);
        mainCard.add(tabContent, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);
        wrapper.add(statRow, BorderLayout.NORTH);
        wrapper.add(mainCard, BorderLayout.CENTER);
        return wrapper;
    }

    private void pilihTab(boolean tersedia) {
        tabCards.show(tabContent, tersedia ? "tersedia" : "riwayat");
        btnTabTersedia.setBackground(tersedia ? UiUtil.WARNA_EMERALD_GELAP : Color.WHITE);
        btnTabTersedia.setForeground(tersedia ? Color.WHITE : UiUtil.WARNA_TEKS);
        btnTabRiwayat.setBackground(!tersedia ? UiUtil.WARNA_EMERALD_GELAP : Color.WHITE);
        btnTabRiwayat.setForeground(!tersedia ? Color.WHITE : UiUtil.WARNA_TEKS);
    }

    private JPanel buatPanelUjian() {
        // --- Header Ujian & Timer Pill ---
        JPanel atasCard = UiUtil.card(12, 18);
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 18f));
        lblJudul.setForeground(UiUtil.WARNA_NAVY_GELAP);

        lblTimer.setFont(lblTimer.getFont().deriveFont(Font.BOLD, 17f));
        lblTimer.setOpaque(true);
        lblTimer.setBackground(UiUtil.WARNA_MINT_BG);
        lblTimer.setForeground(UiUtil.WARNA_EMERALD_GELAP);
        lblTimer.setBorder(BorderFactory.createCompoundBorder(
                new UiUtil.RoundedLineBorder(UiUtil.WARNA_EMERALD, 1, 10),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));

        atasCard.add(lblJudul, BorderLayout.WEST);
        atasCard.add(lblTimer, BorderLayout.EAST);

        // --- Kartu Soal & Pilihan ---
        JPanel soalCard = UiUtil.card(18, 22);

        JPanel barMetaSoal = new JPanel(new BorderLayout());
        barMetaSoal.setOpaque(false);
        barMetaSoal.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        lblNomor.setFont(lblNomor.getFont().deriveFont(Font.BOLD, 13.5f));
        lblNomor.setForeground(UiUtil.WARNA_NAVY);

        lblTipeBobot.setFont(lblTipeBobot.getFont().deriveFont(Font.BOLD, 12f));
        lblTipeBobot.setForeground(UiUtil.WARNA_EMERALD_GELAP);

        barMetaSoal.add(lblNomor, BorderLayout.WEST);
        barMetaSoal.add(lblTipeBobot, BorderLayout.EAST);

        txtPertanyaan.setEditable(false);
        txtPertanyaan.setLineWrap(true);
        txtPertanyaan.setWrapStyleWord(true);
        txtPertanyaan.setBackground(UiUtil.WARNA_ZEBRA);
        txtPertanyaan.setForeground(UiUtil.WARNA_TEKS);
        txtPertanyaan.setFont(txtPertanyaan.getFont().deriveFont(15f));
        txtPertanyaan.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JScrollPane scrollPertanyaan = new JScrollPane(txtPertanyaan);
        scrollPertanyaan.setBorder(new UiUtil.RoundedLineBorder(UiUtil.WARNA_BORDER, 1, 10));

        JPanel kepalaSoal = new JPanel(new BorderLayout(0, 6));
        kepalaSoal.setOpaque(false);
        kepalaSoal.add(barMetaSoal, BorderLayout.NORTH);
        kepalaSoal.add(scrollPertanyaan, BorderLayout.CENTER);

        panelOpsi.setLayout(new BoxLayout(panelOpsi, BoxLayout.Y_AXIS));
        panelOpsi.setOpaque(false);
        panelOpsi.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JScrollPane scrollOpsi = new JScrollPane(panelOpsi);
        scrollOpsi.setBorder(null);
        scrollOpsi.getViewport().setBackground(Color.WHITE);

        soalCard.add(kepalaSoal, BorderLayout.NORTH);
        soalCard.add(scrollOpsi, BorderLayout.CENTER);

        // --- Kartu Navigasi Nomor Kanan ---
        JPanel navCard = UiUtil.card(16, 16);
        navCard.setPreferredSize(new Dimension(270, 0));

        JLabel lblNavTitle = new JLabel("Navigasi Nomor Soal");
        lblNavTitle.setFont(lblNavTitle.getFont().deriveFont(Font.BOLD, 14f));
        lblNavTitle.setForeground(UiUtil.WARNA_NAVY_GELAP);
        lblNavTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        panelNavigasi.setOpaque(false);
        JPanel navTop = new JPanel(new BorderLayout());
        navTop.setOpaque(false);
        navTop.add(lblNavTitle, BorderLayout.NORTH);
        navTop.add(panelNavigasi, BorderLayout.CENTER);

        JLabel legenda = new JLabel("<html><font color='#10B981'>■</font> Sudah dijawab &nbsp;&nbsp;"
                + "<font color='#1E3A8A'>■</font> Aktif</html>");
        legenda.setFont(legenda.getFont().deriveFont(11.5f));
        legenda.setForeground(UiUtil.WARNA_MUTED);

        navCard.add(navTop, BorderLayout.NORTH);
        navCard.add(legenda, BorderLayout.SOUTH);

        // --- Bar Tombol Bawah ---
        btnSebelumnya.addActionListener(e -> tampilkanSoal(soal.get(indexAktif - 1)));
        btnBerikutnya.addActionListener(e -> tampilkanSoal(soal.get(indexAktif + 1)));
        btnKumpulkan.addActionListener(e -> kumpulkanJawaban());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JPanel navStep = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        navStep.setOpaque(false);
        navStep.add(btnSebelumnya);
        navStep.add(btnBerikutnya);

        bawah.add(navStep, BorderLayout.WEST);
        bawah.add(btnKumpulkan, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(14, 12));
        p.setOpaque(false);
        p.add(atasCard, BorderLayout.NORTH);
        p.add(soalCard, BorderLayout.CENTER);
        p.add(navCard, BorderLayout.EAST);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    // ===================================================================
    // Dashboard
    // ===================================================================

    public void tampilkanUjianTersedia() {
        try {
            daftarTersedia = examService.getUjianTersedia(mahasiswa);
            lblStatTersedia.setText(daftarTersedia.size() + " Ujian");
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
            List<Attempt> riwayat = examService.getRiwayat(mahasiswa);
            lblStatRiwayat.setText(riwayat.size() + " Sesi");
            modelRiwayat.setRowCount(0);
            double total = 0;
            int selesai = 0;
            for (Attempt a : riwayat) {
                if (a.getNilai() != null && a.getStatus() != StatusAttempt.IN_PROGRESS) {
                    total += a.getNilai();
                    selesai++;
                }
                modelRiwayat.addRow(new Object[]{a.getQuiz().getJudul(), UiUtil.format(a.getWaktuMulai()),
                    UiUtil.format(a.getWaktuSelesai()), UiUtil.label(a.getStatus()),
                    UiUtil.formatNilai(a.getNilai())});
            }
            lblStatRata.setText(selesai == 0 ? "-" : String.format("%.2f", total / selesai));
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
            urutanOpsi.add(q.getOpsiUntukDitampilkan());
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
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setPreferredSize(new Dimension(42, 36));
            b.addActionListener(e -> tampilkanSoal(q));
            tombolNomor.add(b);
            panelNavigasi.add(b);
        }
        panelNavigasi.revalidate();
    }

    public void tampilkanSoal(Question question) {
        indexAktif = soal.indexOf(question);
        lblNomor.setText("Soal " + (indexAktif + 1) + " dari " + soal.size());
        lblTipeBobot.setText(question.getTipe() + "  •  Bobot " + question.getBobot());
        txtPertanyaan.setText(question.getPertanyaan());
        txtPertanyaan.setCaretPosition(0);

        panelOpsi.removeAll();
        ButtonGroup group = new ButtonGroup();
        Answer jawaban = attemptAktif.getAnswer(question);
        char huruf = 'A';
        for (QuestionOption opsi : urutanOpsi.get(indexAktif)) {
            boolean terpilih = jawaban != null && jawaban.getSelectedOption() == opsi;
            String teks = question instanceof PilihanGanda ? huruf++ + ".   " + opsi.getTeksPilihan()
                    : opsi.getTeksPilihan();

            JPanel boxOpsi = new JPanel(new BorderLayout());
            boxOpsi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            boxOpsi.setBackground(terpilih ? UiUtil.WARNA_MINT_BG : UiUtil.WARNA_ZEBRA);
            boxOpsi.setBorder(BorderFactory.createCompoundBorder(
                    new UiUtil.RoundedLineBorder(terpilih ? UiUtil.WARNA_EMERALD : UiUtil.WARNA_BORDER,
                            terpilih ? 2 : 1, 10),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)));

            JRadioButton rb = new JRadioButton(teks);
            rb.setOpaque(false);
            rb.setFocusPainted(false);
            rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rb.setFont(rb.getFont().deriveFont(terpilih ? Font.BOLD : Font.PLAIN, 14f));
            rb.setForeground(terpilih ? UiUtil.WARNA_NAVY_GELAP : UiUtil.WARNA_TEKS);
            rb.setSelected(terpilih);
            rb.addActionListener(e -> pilihJawaban(question, opsi));

            group.add(rb);
            boxOpsi.add(rb, BorderLayout.CENTER);
            panelOpsi.add(boxOpsi);
            panelOpsi.add(Box.createVerticalStrut(8));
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
            tampilkanSoal(question);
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
            if (dijawab) {
                b.setBackground(UiUtil.WARNA_EMERALD);
                b.setForeground(Color.WHITE);
            } else if (aktif) {
                b.setBackground(new Color(219, 234, 254));
                b.setForeground(UiUtil.WARNA_NAVY);
            } else {
                b.setBackground(Color.WHITE);
                b.setForeground(UiUtil.WARNA_TEKS);
            }
            b.setBorder(new UiUtil.RoundedLineBorder(
                    aktif ? UiUtil.WARNA_NAVY : (dijawab ? UiUtil.WARNA_EMERALD_GELAP : UiUtil.WARNA_BORDER),
                    aktif ? 2 : 1, 8));
            b.setFont(b.getFont().deriveFont(aktif || dijawab ? Font.BOLD : Font.PLAIN, 13f));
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
            lblTimer.setText("Sisa Waktu: " + UiUtil.formatDurasi(sisaDetik));
            if (sisaDetik <= 60) {
                lblTimer.setBackground(new Color(254, 242, 242));
                lblTimer.setForeground(UiUtil.WARNA_BAHAYA);
                lblTimer.setBorder(BorderFactory.createCompoundBorder(
                        new UiUtil.RoundedLineBorder(UiUtil.WARNA_BAHAYA, 1, 10),
                        BorderFactory.createEmptyBorder(6, 14, 6, 14)));
            } else {
                lblTimer.setBackground(UiUtil.WARNA_MINT_BG);
                lblTimer.setForeground(UiUtil.WARNA_EMERALD_GELAP);
            }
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