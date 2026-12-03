# SIAKAD

Sistem informasi akademik sederhana.
Teknologi: Java (Swing), MySQL, pola MVVM dengan DAO.
Database: `siakad_db` (file `siakad_db.sql`).

## Role dan Fitur

### Admin
- Login
- CRUD Mahasiswa (sekaligus membuat akun)
- CRUD Dosen (sekaligus membuat akun)
- CRUD Data Master: Fakultas, Program Studi, Ruangan
- CRUD Mata Kuliah
- CRUD Jadwal: menentukan mata kuliah, dosen pengajar, ruang, semester, hari, dan jam, serta buka/tutup registrasi kelas

### Dosen
Menu: Jadwal, Tugas, Nilai
- **Jadwal**: melihat daftar kelas yang diajar (kelas ditentukan oleh admin)
- **Tugas**: memilih kelas (dropdown), CRUD tugas untuk kelas tersebut, melihat status pengumpulan dan mengisi skor tugas mahasiswa
- **Nilai**: memilih kelas (dropdown), lalu mengisi nilai akhir mahasiswa

### Mahasiswa
- Login
- Registrasi: mengambil atau membatalkan kelas yang dibuka
- Melihat KRS dan nilai
- Melihat tugas dan mengumpulkannya

## Alur Program

1. Pengguna login dengan username (NIM atau kode dosen) dan password.
2. Aplikasi membaca role, lalu menampilkan menu sesuai role.

### Alur Registrasi
1. Admin membuat jadwal dan menentukan dosen pengajar (status registrasi: tertutup).
2. Admin membuka registrasi jadwal.
3. Mahasiswa mengambil kelas yang terbuka.
4. Admin menutup registrasi.

### Alur Tugas dan Nilai (Dosen)
1. Dosen memilih kelas lewat dropdown di tab Tugas.
2. Dosen membuat tugas untuk kelas tersebut.
3. Mahasiswa kelas itu melihat tugas dan mengumpulkannya.
4. Dosen memilih salah satu tugas, melihat status pengumpulan, dan mengisi skor.
5. Di tab Nilai, dosen memilih kelas lalu mengisi nilai akhir mahasiswa.

## Struktur Proyek

- `model`: kelas entitas (Student, Lecturer, Schedule, dan lainnya)
- `dao`: akses database (JDBC)
- `viewmodel`: state dan aksi tiap layar
- `view`: tampilan (Swing)
- `ConnectionDatabase`: koneksi ke MySQL

Alur: View → ViewModel → DAO → MySQL

## Catatan
- Password disimpan sebagai hash, bukan teks asli.
- Data semester diisi langsung lewat SQL.
- Akun admin dibuat langsung di tabel `Users` dengan role `admin`
- Akun students dan lecturers dibuat di CRUDnya masing-masing; username adalah kode mereka (NIM), dan passwordnya diinput saat CRUD. Optional, password bisa diganti.