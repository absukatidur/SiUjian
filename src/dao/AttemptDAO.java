package dao;

import java.util.List;

import model.Attempt;

public class AttemptDAO implements BaseDAO<Attempt> {

    private static final String SELECT_BASE =
            "SELECT a.*, u.nama, u.username, m.nim, q.judul, q.durasi_menit, q.status AS status_quiz "
            + "FROM attempts a "
            + "JOIN mahasiswa m ON m.id_user = a.id_mahasiswa "
            + "JOIN users u ON u.id_user = a.id_mahasiswa "
            + "JOIN quizzes q ON q.id_quiz = a.id_quiz ";

     @Override
    public Attempt findById(int id) {
        List<Attempt> list = findMany(SELECT_BASE + "WHERE a.id_attempt = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Attempt> findAll() {
        return findMany(SELECT_BASE + "ORDER BY a.waktu_mulai DESC");
    }

    public List<Attempt> findByMahasiswa(int idMahasiswa) {
        return findMany(SELECT_BASE + "WHERE a.id_mahasiswa = ? ORDER BY a.waktu_mulai DESC", idMahasiswa);
    }

    public List<Attempt> findByQuiz(int idQuiz) {
        return findMany(SELECT_BASE + "WHERE a.id_quiz = ? ORDER BY m.nim", idQuiz);
    }

    public Attempt findByUserAndQuiz(int idMahasiswa, int idQuiz) {
        List<Attempt> list = findMany(SELECT_BASE + "WHERE a.id_mahasiswa = ? AND a.id_quiz = ?",
                idMahasiswa, idQuiz);
        return list.isEmpty() ? null : list.get(0);
    }
}