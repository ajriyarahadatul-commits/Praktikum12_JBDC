CREATE DATABASE IF NOT EXISTS praktikum_pbo
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE praktikum_pbo;

CREATE TABLE mahasiswa (
    nim VARCHAR(15) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    jurusan VARCHAR(10) NOT NULL,
    ipk DECIMAL(3,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO mahasiswa (nim, nama, jurusan, ipk) VALUES
('2023001', 'Ajriya Rahadatul Aisy', 'SI', 3.45),
('2023002', 'Azkia Maulida', 'TI', 3.78),
('2023003', 'Alina Husna Rumaisya', 'SK', 3.20),
('2023004', 'Muhammad Najmi Ramatulloh', 'SI', 3.62),
('2023005', 'Wijdan Fathurohman', 'TI', 3.10);

SELECT * FROM mahasiswa;