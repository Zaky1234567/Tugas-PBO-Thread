# Tugas-PBO-Thread

**Nama:** Zaky 
**NIM:** F1D02410143  
**Kelas:** C

## Deskripsi Proyek
Aplikasi desktop Java Swing untuk manajemen inventaris produk yang mengintegrasikan operasi CRUD database MySQL menggunakan pola **Data Access Object (DAO)** serta pemrosesan asinkron menggunakan **Java Multithreading** agar antarmuka pengguna (GUI) tetap responsif (*non-blocking*).

## Implementasi Teknis

1. **Koneksi Database & Library (`DatabaseConnection.java`)**
   * Menggunakan driver `mysql-connector-j` yang diimpor ke dalam *Referenced Libraries* proyek.
   * Menghubungkan aplikasi Java ke database MySQL (`InventoryApp`) melalui `DriverManager.getConnection()`.

2. **Operasi CRUD & Pola DAO (`ProdukDAO.java` & `Produk.java`)**
   * **PreparedStatement:** Mencegah *SQL Injection* dengan parameter terikat (`?`) pada query `INSERT`, `SELECT`, `UPDATE`, dan `DELETE`.
   * **Database Transaction:** Menggunakan `conn.setAutoCommit(false)`, `conn.commit()`, dan `conn.rollback()` di dalam blok `try-catch` untuk menjamin integritas data jika terjadi kegagalan query di tengah transaksi.
   * **ResultSet:** Membaca hasil query `SELECT` baris demi baris untuk dipetakan menjadi objek model `Produk`.

3. **Arsitektur Multithreading & GUI (`MainApp.java`)**
   * Menerapkan alur: **Click Handler $\rightarrow$ Disable Button & Status `"Saving..."` $\rightarrow$ Eksekusi DB di Worker Thread (`new Thread()`) $\rightarrow$ `SwingUtilities.invokeLater()` $\rightarrow$ Update UI & Enable Button**.
   * Pemisahan *worker thread* mencegah *Event Dispatch Thread (EDT)* membeku (*freeze*) saat menunggu respons query database.

4. **Cara Compile & Run Lewat Terminal (Dengan Library .jar)**
   **menyertakan -cp ".;lib/*" agar Java membaca driver MySQL di folder lib/**
   * javac -cp ".;lib/*" *.java
   * java -cp ".;lib/*" MainApp

## Screenshot Aplikasi InventoryApp

### 1. Proses Penyimpanan Data
![Proses Saving](screenshot/saving.png)

### 2. Data Berhasil Disimpan & Ditampilkan di Tabel
![Hasil CRUD](screenshot/hasil.png)