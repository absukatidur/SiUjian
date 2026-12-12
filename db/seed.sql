-- =====================================================================
-- SiUjian - data contoh. Jalankan SETELAH schema.sql.
--   admin  / admin123   (Administrator)
--   dosen1 / dosen123   (Dosen)
--   mhs1   / mhs123     (Mahasiswa)
--   mhs2   / mhs123     (Mahasiswa)
-- =====================================================================
USE siujian;

INSERT INTO users (id_user, nama, username, password_hash, role) VALUES
 (1, 'Administrator', 'admin',  'pbkdf2$65536$t36GZBE/b4SPsI1hls5OrA==$cYK0Qz/LrEzCd1kY/ivqqPZIQQFcg3fXm/JPQbky0dE=', 'ADMIN'),
 (2, 'Budi Santoso',  'dosen1', 'pbkdf2$65536$5SR7vtzmqaLtiKTYcaVJDQ==$vGLXsBbDHF0aXiVMaJIL7o3ynMoOn6Y0SXm5BAo8gqg=', 'DOSEN'),
 (3, 'Andi Pratama',  'mhs1',   'pbkdf2$65536$ZhmWLotRkX7B5XyHnsOgwQ==$GKXaxKMCH7HMVxg4hrkyI91yyKdwr/d4iYHcYyw1LmA=', 'MAHASISWA'),
 (4, 'Siti Rahma',    'mhs2',   'pbkdf2$65536$ZhmWLotRkX7B5XyHnsOgwQ==$GKXaxKMCH7HMVxg4hrkyI91yyKdwr/d4iYHcYyw1LmA=', 'MAHASISWA');

INSERT INTO admin (id_user) VALUES (1);
INSERT INTO dosen (id_user, nip) VALUES (2, '198501012010011001');
INSERT INTO mahasiswa (id_user, nim) VALUES (3, 'H071221001'), (4, 'H071221002');

-- Ujian contoh yang sedang dibuka (kemarin s/d 30 hari ke depan)
INSERT INTO quizzes (id_quiz, id_dosen, judul, deskripsi, durasi_menit, waktu_buka, waktu_tutup, status) VALUES
 (1, 2, 'Kuis 1 - Dasar OOP Java', 'Materi class, object, inheritance, dan polymorphism.', 15,
  NOW() - INTERVAL 1 DAY, NOW() + INTERVAL 30 DAY, 'PUBLISHED'),
 (2, 2, 'UTS Pemrograman Berorientasi Objek', 'Masih disusun.', 90,
  NOW() + INTERVAL 7 DAY, NOW() + INTERVAL 8 DAY, 'DRAFT');

INSERT INTO questions (id_question, id_quiz, pertanyaan, tipe_soal, bobot, urutan, acak_opsi) VALUES
 (1, 1, 'Kata kunci Java untuk mewarisi sebuah class adalah ...', 'PILIHAN_GANDA', 1, 1, TRUE),
 (2, 1, 'Konsep menyembunyikan data dengan access modifier private disebut ...', 'PILIHAN_GANDA', 1, 2, TRUE),
 (3, 1, 'Sebuah interface di Java dapat memiliki method default sejak Java 8.', 'BENAR_SALAH', 1, 3, FALSE),
 (4, 1, 'Method overriding adalah contoh dari ...', 'PILIHAN_GANDA', 2, 4, FALSE),
 (5, 1, 'Abstract class bisa dibuat objeknya secara langsung dengan new.', 'BENAR_SALAH', 1, 5, FALSE);

INSERT INTO question_options (id_question, teks_pilihan, is_correct) VALUES
 (1, 'implements', FALSE), (1, 'extends', TRUE), (1, 'inherits', FALSE), (1, 'super', FALSE),
 (2, 'Inheritance', FALSE), (2, 'Polymorphism', FALSE), (2, 'Encapsulation', TRUE), (2, 'Abstraction', FALSE),
 (3, 'Benar', TRUE), (3, 'Salah', FALSE),
 (4, 'Polymorphism (runtime)', TRUE), (4, 'Encapsulation', FALSE), (4, 'Overloading', FALSE),
 (5, 'Benar', FALSE), (5, 'Salah', TRUE);
