## 🧺 Vera Laundry Management System 🧺

Aplikasi desktop manajemen operasional dan kasir laundry berbasis Java Swing dan MySQL (JDBC) yang dirancang dengan pendekatan antarmuka modern serta menerapkan empat pilar utama Pemrograman Berorientasi Objek (PBO) dan pola desain DAO (Data Access Object).

## 👱🏻‍♀️ Identitas Kelompok 👩🏻‍🦰

Kelas		:3C
Kelompok	:Kelompok 01
Anggota 	:1. Velove Putri Adema (2510631250051)
  		 2. Wulan Ramadhani (2510631250003)
Tema Proyek	:Sistem Informasi Manajemen Operasional dan Kasir Jasa Laundry

## 📄 Deskripsi Singkat Aplikasi 📄

Vera Laundry Management System merupakan aplikasi desktop yang mendigitalisasi alur operasional kasir laundry secara real-time dengan menerapkan konsep Pemrograman Berorientasi Objek (Encapsulation, Inheritance, Polymorphism, Abstraction) serta pola desain DAO (Data Access Object). Aplikasi ini mendukung tiga jenis layanan utama yaitu Satuan, Kiloan, dan Campuran dengan perhitungan biaya otomatis, pembaruan status pengerjaan, manajemen pembayaran, pembuatan struk bukti pembayaran berformat JPG, pengarsipan riwayat pesanan selesai, dan laporan pendapatan mingguan.


## 🔗 Kebutuhan Sistem 🔗
- Java Development Kit (JDK)		: JDK 17 atau versi lebih baru (minimal JDK 8)
- Database Management System (DBMS)	: MySQL / MariaDB (XAMPP / Laragon / MySQL Server)
- Library Eksternal					: MySQL Connector/J (mysql-connector-j)


## 🗂️ Struktur Folder Repositori 🗂️
- README.md 	: Informasi utama repositori dan panduan penggunaan
- /src 			: Kode sumber program Java dalam package LAUNDRY
- /database 	: File skrip SQL untuk struktur tabel dan data awal
- /docs 		: Dokumen laporan akhir PDF dan gambar Class Diagram
- /release 		: File aplikasi executable JAR beserta library pendukung


## 🔎 Langkah-Langkah Menjalankan Program 📌

1. Jalankan layanan MySQL melalui XAMPP Control Panel atau MySQL Server.
2. Buat database baru dengan nama `laundryvera` melalui phpMyAdmin atau klien MySQL.
3. Impor file skrip SQL (`laundryvera.sql`) yang tersedia di folder `/database` ke dalam database `laundryvera`.
4. Sesuaikan konfigurasi URL, username, dan password database pada file `src/LAUNDRY/KoneksiDB.java` jika diperlukan.
5. Buka terminal pada folder `/release` dan jalankan perintah:
   `java -jar UAS_PBO.jar`
6. Masuk ke aplikasi menggunakan akun yang terdaftar pada tabel `tb_users`, yaitu:
   - Username: `vera`
   - Password: `12345`
