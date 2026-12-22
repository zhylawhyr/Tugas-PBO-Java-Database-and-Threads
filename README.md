# 💰 Latihan Thread dan Database Java - Mini Expense Tracker

Latihan/case study materi **Thread dan Database** pada Java ☕ Program mencatat **pengeluaran harian** beserta totalnya, menggunakan GUI Swing dan database MySQL.

## 👤 Identitas

| Data | Keterangan |
|---|---|
| 👤 **Nama** | Zhylalan Wahyu Ramadhani |
| 🆔 **NIM** | F1D02510137 |
| 🏫 **Kelas** | 3B |
| 📘 **Mata Kuliah** | Pemrograman Berorientasi Objek (PBO) |
| 👨‍🏫 **Dosen Pengampu** | Rovana Afwani, S.T., M.T. |

## 📁 Isi Repositori

| Isi | Keterangan |
|---|---|
| 💻 **Kode** | Folder `src/` berisi 3 file Java |
| 🗄️ **Database** | `database.sql`, membuat database, tabel, dan 3 data contoh |
| 📝 **README** | `README.md`, informasi tentang kode |
| 📸 **Screenshot** | Folder `screenshots/` berisi tampilan dan contoh hasil |

```text
src/
 ├─ DatabaseConnection.java
 ├─ DBConnectTest.java
 └─ ExpenseApp.java
lib/
screenshots/
database.sql
README.md
```

## 🧩 Komponen Program

| No | Komponen | Class | Fungsi di program |
|:--:|---|---|---|
| 1️⃣ | 🔌 **Connection** | `DatabaseConnection` | Membuka koneksi ke MySQL |
| 2️⃣ | 🧪 **Tes Koneksi** | `DBConnectTest` | Mengecek apakah koneksi berhasil |
| 3️⃣ | 📦 **Model** | `Expense` | Menyimpan satu data pengeluaran |
| 4️⃣ | 🗃️ **DAO** | `ExpenseDAO` | CRUD ke database |
| 5️⃣ | 🖥️ **GUI** | `ExpenseApp` | Form, tabel, tombol, dan thread |

> 📝 `Expense`, `ExpenseDAO`, dan `ExpenseApp` berada dalam satu file `ExpenseApp.java`.

## 🗃️ Penerapan Database

- 📝 **PreparedStatement** → dipakai pada semua perintah SQL di `ExpenseDAO`
- 📋 **ResultSet** → membaca data pada `ambilSemua()`
- 🔁 **Transaction** → `tambah()` dan `hapusSemua()` memakai `commit()` dan `rollback()`

## 🧵 Penerapan Thread

Method `prosesDatabase()` menjalankan alur berikut:

```text
Klik tombol
     ▼
Tombol nonaktif + label "Saving..."
     ▼
Proses database di thread baru
     ▼
SwingUtilities.invokeLater
     ▼
GUI diperbarui, tombol aktif kembali
```

## ▶️ Cara Menjalankan

1. Start **MySQL** di XAMPP, lalu import `database.sql` lewat phpMyAdmin.
2. Tambahkan **MySQL Connector/J** (`.jar`) di Referenced Libraries.
3. Jalankan `DBConnectTest.java` untuk mengecek koneksi.
4. Jalankan `ExpenseApp.java`.

## 🕹️ Cara Pakai

1. ➕ **Tambah:** isi nama item, nominal, dan tanggal, lalu klik Tambah.
2. ✏️ **Ubah:** pilih data di tabel, perbaiki isinya, lalu klik Ubah.
3. 🗑️ **Hapus:** pilih data di tabel, lalu klik Hapus.
4. 🧹 **Hapus Semua:** klik Hapus Semua, lalu konfirmasi.

Total pengeluaran muncul di bagian bawah ✅
Kalau input salah, muncul pesan peringatan ⚠️

---

## 📷 Screenshot

**Tes koneksi database:**

![Tes Koneksi](screenshots/0-koneksi.png)

**Tampilan awal:**

![Tampilan Awal](screenshots/1-utama.png)

**Proses saving:**

![Saving](screenshots/2-saving.png)

**Tambah data:**

![Tambah](screenshots/3-tambah.png)

**Ubah data:**

![Ubah](screenshots/4-ubah.png)

**Hapus data:**

![Hapus](screenshots/5-hapus.png)

**Isi database:**

![Database](screenshots/6-database.png)

---

🎓 *Tugas 3B - Latihan Thread dan Database pada Java*
