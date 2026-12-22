CREATE DATABASE IF NOT EXISTS expense_db;
USE expense_db;

CREATE TABLE IF NOT EXISTS expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_item VARCHAR(100) NOT NULL,
    nominal BIGINT NOT NULL,
    tanggal DATE NOT NULL
);

-- Data contoh (INSERT IGNORE agar tidak dobel jika diimport ulang)
INSERT IGNORE INTO expenses (id, nama_item, nominal, tanggal) VALUES
(1, 'Nasi goreng', 15000, '2026-12-20'),
(2, 'Bensin motor', 25000, '2026-12-21'),
(3, 'Fotokopi tugas', 8000, '2026-12-22');
