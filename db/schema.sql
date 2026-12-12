-- =====================================================================
-- SiUjian - struktur database (MySQL 8 / MariaDB 10.4+)
-- Sesuai ERD relasional hasil pemetaan EERD:
--   * User      -> table per subclass (users + mahasiswa / dosen / admin)
--   * Question  -> single table (kolom tipe_soal)
--   * Answer    -> weak entity, PK gabungan (id_attempt, id_question)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS siujian CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE siujian;

-- Matikan sementara cek foreign key agar tabel lama bisa dihapus
-- walaupun masih ada tabel lain (dari versi sebelumnya) yang merujuknya.
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS answers;
DROP TABLE IF EXISTS attempts;
DROP TABLE IF EXISTS question_options;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS quizzes;
DROP TABLE IF EXISTS admin;
DROP TABLE IF EXISTS dosen;
DROP TABLE IF EXISTS mahasiswa;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Superclass USER
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id_user       INT AUTO_INCREMENT PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('ADMIN','DOSEN','MAHASISWA') NOT NULL
) ENGINE=InnoDB;

-- Subclass (IS-A): PK sekaligus FK ke users
CREATE TABLE mahasiswa (
    id_user INT PRIMARY KEY,
    nim     VARCHAR(20) NOT NULL UNIQUE,
    CONSTRAINT fk_mahasiswa_user FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE dosen (
    id_user INT PRIMARY KEY,
    nip     VARCHAR(20) NOT NULL UNIQUE,
    CONSTRAINT fk_dosen_user FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE admin (
    id_user INT PRIMARY KEY,
    CONSTRAINT fk_admin_user FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Ujian dan soal
-- ---------------------------------------------------------------------
CREATE TABLE quizzes (
    id_quiz      INT AUTO_INCREMENT PRIMARY KEY,
    id_dosen     INT NOT NULL,
    judul        VARCHAR(150) NOT NULL,
    deskripsi    TEXT,
    durasi_menit INT NOT NULL,
    waktu_buka   DATETIME NOT NULL,
    waktu_tutup  DATETIME NOT NULL,
    status       ENUM('DRAFT','PUBLISHED','CLOSED') NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_quiz_dosen FOREIGN KEY (id_dosen) REFERENCES dosen(id_user) ON DELETE RESTRICT,
    CONSTRAINT chk_quiz_durasi CHECK (durasi_menit > 0),
    CONSTRAINT chk_quiz_jadwal CHECK (waktu_tutup > waktu_buka)
) ENGINE=InnoDB;

CREATE TABLE questions (
    id_question INT AUTO_INCREMENT PRIMARY KEY,
    id_quiz     INT NOT NULL,
    pertanyaan  TEXT NOT NULL,
    tipe_soal   ENUM('PILIHAN_GANDA','BENAR_SALAH') NOT NULL,
    bobot       INT NOT NULL DEFAULT 1,
    urutan      INT NOT NULL,
    acak_opsi   BOOLEAN NOT NULL DEFAULT FALSE,   -- khusus PILIHAN_GANDA
    CONSTRAINT fk_question_quiz FOREIGN KEY (id_quiz) REFERENCES quizzes(id_quiz) ON DELETE CASCADE,
    CONSTRAINT chk_question_bobot CHECK (bobot > 0)
) ENGINE=InnoDB;

CREATE TABLE question_options (
    id_option    INT AUTO_INCREMENT PRIMARY KEY,
    id_question  INT NOT NULL,
    teks_pilihan VARCHAR(255) NOT NULL,
    is_correct   BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_option_question FOREIGN KEY (id_question) REFERENCES questions(id_question) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Pengerjaan ujian
-- ---------------------------------------------------------------------
CREATE TABLE attempts (
    id_attempt    INT AUTO_INCREMENT PRIMARY KEY,
    id_mahasiswa  INT NOT NULL,
    id_quiz       INT NOT NULL,
    waktu_mulai   DATETIME NOT NULL,
    batas_waktu   DATETIME NOT NULL,
    waktu_selesai DATETIME NULL,
    nilai         DECIMAL(5,2) NULL,
    status        ENUM('IN_PROGRESS','SUBMITTED','TIMEOUT') NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT uq_attempt UNIQUE (id_mahasiswa, id_quiz),
    CONSTRAINT fk_attempt_mahasiswa FOREIGN KEY (id_mahasiswa) REFERENCES mahasiswa(id_user) ON DELETE RESTRICT,
    CONSTRAINT fk_attempt_quiz FOREIGN KEY (id_quiz) REFERENCES quizzes(id_quiz) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Weak entity: diidentifikasi oleh attempt + question
CREATE TABLE answers (
    id_attempt  INT NOT NULL,
    id_question INT NOT NULL,
    id_option   INT NULL,   -- NULL = tidak dijawab
    PRIMARY KEY (id_attempt, id_question),
    CONSTRAINT fk_answer_attempt FOREIGN KEY (id_attempt) REFERENCES attempts(id_attempt) ON DELETE CASCADE,
    CONSTRAINT fk_answer_question FOREIGN KEY (id_question) REFERENCES questions(id_question) ON DELETE RESTRICT,
    CONSTRAINT fk_answer_option FOREIGN KEY (id_option) REFERENCES question_options(id_option) ON DELETE SET NULL
) ENGINE=InnoDB;