package dao;


public class AttemptDAO implements BaseDAO<Attempt> {

    private static final String SELECT_BASE =
            "SELECT a.*, u.nama, u.username, m.nim, q.judul, q.durasi_menit, q.status AS status_quiz "
            + "FROM attempts a "
            + "JOIN mahasiswa m ON m.id_user = a.id_mahasiswa "
            + "JOIN users u ON u.id_user = a.id_mahasiswa "
            + "JOIN quizzes q ON q.id_quiz = a.id_quiz ";
}