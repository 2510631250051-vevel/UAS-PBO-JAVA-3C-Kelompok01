-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 30 Nov 2026 pada 16.40
-- Versi server: 10.11.19-MariaDB
-- Versi PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Basis data: `laundryvera`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `tb_transaksi`
--

CREATE TABLE `tb_transaksi` (
  `id_transaksi` varchar(20) NOT NULL,
  `nama_pelanggan` varchar(100) NOT NULL,
  `tipe_layanan` varchar(30) NOT NULL,
  `jenis_item` varchar(100) NOT NULL,
  `rincian_pesanan` varchar(100) NOT NULL,
  `status_pengerjaan` varchar(30) NOT NULL,
  `status_pembayaran` varchar(20) NOT NULL DEFAULT 'Belum Lunas',
  `total_biaya` double NOT NULL,
  `waktu_masuk` datetime NOT NULL,
  `estimasi_selesai` datetime NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `tb_transaksi`
--

INSERT INTO `tb_transaksi` (`id_transaksi`, `nama_pelanggan`, `tipe_layanan`, `jenis_item`, `rincian_pesanan`, `status_pengerjaan`, `status_pembayaran`, `total_biaya`, `waktu_masuk`, `estimasi_selesai`) VALUES
('L001', 'vera', 'Kiloan', 'pakaian', '3.0 kg', 'Selesai', 'Lunas', 21000, '2026-11-24 16:45:48', '2026-11-25 16:45:48'),
('L002', 'rara', 'Satuan', 'jaket', '3 pcs', 'Selesai', 'Lunas', 45000, '2026-11-24 16:46:27', '2026-11-25 16:46:27'),
('L003', 'karno', 'Satuan', 'bedcover', '2 pcs', 'Selesai', 'Lunas', 30000, '2026-11-25 23:41:28', '2026-11-27 23:41:28'),
('L004', 'rafa', 'Kiloan', 'baju', '2.0 kg', 'Selesai', 'Lunas', 14000, '2026-11-26 14:59:35', '2026-11-28 14:59:35');

-- --------------------------------------------------------

--
-- Struktur dari tabel `tb_users`
--

CREATE TABLE `tb_users` (
  `username` varchar(50) NOT NULL,
  `password` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `tb_users`
--

INSERT INTO `tb_users` (`username`, `password`) VALUES
('admin', '12345'),
('vera', '12345');

--
-- Indeks untuk tabel yang dibuang
--

--
-- Indeks untuk tabel `tb_transaksi`
--
ALTER TABLE `tb_transaksi`
  ADD PRIMARY KEY (`id_transaksi`);

--
-- Indeks untuk tabel `tb_users`
--
ALTER TABLE `tb_users`
  ADD PRIMARY KEY (`username`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
