CREATE DATABASE IF NOT EXISTS scoladaydb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE scoladaydb;

DROP TABLE IF EXISTS notes;

CREATE TABLE notes (
    id INT(10) UNSIGNED NOT NULL AUTO_INCREMENT,
    type VARCHAR(20) NOT NULL,
    title VARCHAR(150) NOT NULL,
    note TEXT NOT NULL,
    subject VARCHAR(100) NOT NULL DEFAULT '-',
    category VARCHAR(30) NOT NULL,
    due_date VARCHAR(20) NOT NULL DEFAULT '',
    is_marked TINYINT(1) NOT NULL DEFAULT 0,
    is_done TINYINT(1) NOT NULL DEFAULT 0,
    image_url VARCHAR(255) NOT NULL DEFAULT '',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO notes (type, title, note, subject, category, due_date, is_marked, is_done, image_url) VALUES
('DAILY', 'Review materi kuliah', 'Baca ulang slide Week 9 dan Week 11 sebelum mulai coding proyek UAS.', '-', 'Morning', '29 Nov 2026', 1, 0, ''),
('DAILY', 'Olahraga pagi', 'Olahraga ringan selama 20 menit agar fokus kuliah tetap terjaga.', '-', 'Morning', '29 Nov 2026', 1, 0, ''),
('DAILY', 'Beli buku baru', 'Membeli buku catatan dan referensi Kotlin untuk ringkasan semester 5.', '-', 'Afternoon', '29 Nov 2026', 1, 1, 'https://picsum.photos/id/24/300/300'),
('ACADEMIC', 'Menyelesaikan Project SIMOBILE', 'Pastikan semua endpoint PHP dan Volley berjalan lancar.', 'Mobile Programming', 'Urgent', '04 Dec 2026', 1, 0, ''),
('ACADEMIC', 'Kuis Kecerdasan Buatan', 'Pelajari materi heuristic search dan decision tree sebelum Quiz besok.', 'Artificial Intelligence', 'Important', '30 Nov 2026', 0, 0, ''),
('ACADEMIC', 'Binary Tree Assignment', 'Implementasi traversal preorder, inorder, postorder dan verifikasi test case.', 'Data Structures', 'Normal', '02 Dec 2026', 0, 1, '');