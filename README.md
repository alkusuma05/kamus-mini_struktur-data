# Kamus Mini – Inggris Indonesia

## 1. Deskripsi Aplikasi
**Kamus Mini** merupakan aplikasi desktop interaktif berbasis **Java Swing GUI** dengan tema **biru soft (soft blue)** yang berfungsi menerjemahkan kosakata Bahasa Inggris ke Bahasa Indonesia. Aplikasi ini menerapkan `java.util.HashMap` sebagai struktur data utama untuk menyimpan 120 pasangan kosakata dengan pencarian cepat $O(1)$, dilengkapi fitur riwayat pencarian, daftar seluruh kosakata beserta filter, kata favorit, kata acak, salin terjemahan, serta pintasan keyboard.

## 2. Tujuan Pembuatan Aplikasi
- Menerapkan struktur data `java.util.HashMap` dalam bahasa pemrograman Java sesuai materi Pertemuan 12.
- Memahami konsep penyimpanan data berpasangan **Key** dan **Value**.
- Mengimplementasikan operasi `put()`, `get()`, `keySet()`, `entrySet()`, dan `size()` pada `HashMap`.
- Membangun aplikasi GUI Java Swing profesional yang nyaman digunakan dengan penanganan *exception* ketika hasil `get(k)` bernilai `null`.

## 3. Teknologi yang Digunakan
- **Bahasa Pemrograman**: Java (OpenJDK 25 / kompatibel Java 17+)
- **Antarmuka GUI**: Java Swing (`javax.swing.*`) & Java 2D Graphics
- **Struktur Data Utama**: `java.util.HashMap`
- **IDE**: IntelliJ IDEA

## 4. Struktur Folder Proyek
```text
tugas struktur data 3/
├── .gitignore
├── README.md
├── docs/
│   └── screenshots/
│       └── .gitkeep
├── src/
│   └── kamusmini/
│       ├── Main.java
│       ├── KamusData.java
│       ├── KamusService.java
│       ├── KataTidakDitemukanException.java
│       ├── EntriKamus.java
│       ├── RiwayatFavoritService.java
│       ├── TemaBiru.java
│       ├── PanelMembulat.java
│       ├── TombolModern.java
│       ├── IkonVektor.java
│       ├── RendererEntriKamus.java
│       └── KamusFrame.java
└── test/
    └── kamusmini/
        └── KamusTest.java
```

## 5. Penerapan Struktur Data `HashMap`
Aplikasi menggunakan `HashMap<String, String>` sebagai penyimpanan utama kamus:
- **Key (`String`)**: Kosakata Bahasa Inggris (huruf kecil untuk mendukung pencarian *case-insensitive*).
- **Value (`String`)**: Terjemahan Bahasa Indonesia.

Operasi utama `HashMap` yang digunakan:
1. **Deklarasi**:
   ```java
   private final HashMap<String, String> dataKamus = new HashMap<>();
   ```
2. **Pengisian Data (`put`)** di kelas `KamusData`:
   ```java
   dataKamus.put("apple", "apel");
   dataKamus.put("computer", "komputer");
   ```
3. **Pencarian Terjemahan (`get`) & Penanganan `null`** di kelas `KamusService`:
   ```java
   String terjemahan = kamus.get(kataKunci);
   if (terjemahan == null) {
       throw new KataTidakDitemukanException("Kata tidak ada di kamus");
   }
   ```
4. **Pengambilan Daftar & Kata Acak**:
   Menggunakan `entrySet()`, `keySet()`, `get()`, dan `size()`.

## 6. Fitur Aplikasi
### Fitur Utama
1. **Pencarian Kosakata Bahasa Inggris**: Pencarian *case-insensitive* serta aman terhadap input kosong dan spasi berlebih.
2. **Hasil Terjemahan Bahasa Indonesia**: Ditampilkan pada panel khusus yang kontras dengan area input.
3. **Penanganan Kata Tidak Ditemukan**: Menampilkan peringatan persis **`Kata tidak ada di kamus`** apabila hasil `get(k)` bernilai `null`.
4. **120 Kosakata Tersedia**: Melebihi ketentuan minimal 100 pasangan kosakata.

### Fitur Tambahan
- **Riwayat Pencarian**: Menyimpan daftar kata beserta terjemahannya, dapat diklik untuk mencari ulang, serta tombol hapus riwayat.
- **Daftar Seluruh Kosakata**: Tabel interaktif berisi seluruh 120 kosakata dengan fitur filter *real-time* (Inggris/Indonesia).
- **Kata Favorit**: Menambah atau menghapus kata favorit langsung dari halaman utama maupun tabel kosakata.
- **Kata Acak (Random Word)**: Menampilkan kosakata secara acak beserta artinya.
- **Salin Terjemahan**: Menyalin hasil terjemahan ke *clipboard* sistem dengan notifikasi konfirmasi.
- **Tombol Bersihkan**: Mengembalikan input, hasil, dan status ke kondisi awal.
- **Pintasan Keyboard**: `Enter` (terjemahkan), `Ctrl+R` (kata acak), `Ctrl+Shift+C` (salin), `Ctrl+D` (favorit), `Ctrl+L` / `Esc` (bersihkan), serta `Ctrl+1..5` (pindah menu).
- **Halaman Tentang Aplikasi**: Menampilkan jumlah kosakata, penjelasan `HashMap`, daftar pintasan, dan identitas penyusun.

## 7. Cara Instalasi dan Menjalankan Program

### A. Melalui IntelliJ IDEA
1. Buka folder `d:\tugas struktur data 3` di IntelliJ IDEA.
2. Pastikan Project SDK mengarah ke **OpenJDK 25** (atau JDK 17+) dan folder `src` bertanda **Sources Root**.
3. Buka file `src/kamusmini/Main.java`, lalu klik tombol **Run**.

### B. Melalui Terminal (Windows PowerShell)
```powershell
cd "d:\tugas struktur data 3"
javac -encoding UTF-8 -d out src\kamusmini\*.java
java -cp out kamusmini.Main
```

Menjalankan pengujian otomatis:
```powershell
javac -encoding UTF-8 -cp out -d out test\kamusmini\*.java
java -cp out kamusmini.KamusTest
```

## 8. Screenshot Aplikasi

### Tampilan Utama & Hasil Pencarian
![Tampilan Utama dan Hasil Pencarian Kamus Mini](docs/screenshots/tampilan%20terjemahan.jpeg)

### Peringatan Kata Tidak Ditemukan
![Peringatan Kata Tidak Ditemukan](docs/screenshots/tampilan%20kosakata%20yang%20tidak%20ada%20di%20daftar%20kosakata.jpeg)

### Daftar Seluruh Kosakata & Filter
![Daftar Seluruh Kosakata](docs/screenshots/tampilan%20daftar%20kosakata.jpeg)

### Riwayat Pencarian
![Riwayat Pencarian](docs/screenshots/tampilan%20riwayat.jpeg)

### Kata Favorit
![Kata Favorit](docs/screenshots/tampilan%20favorit.jpeg)

### Halaman Tentang Aplikasi
![Tentang Aplikasi](docs/screenshots/tampilan%20tentang.jpeg)

### Video Demo Penggunaan *(Opsional)*
- [Lihat Video Demo Aplikasi](docs/screenshots/tampilan%20jika%20digunakan.mp4)

## 9. Identitas Mahasiswa
- **Fajar Aisyah Al Kusuma** — NIM `202510370110236`
- **Anabela Salmaa Niafah** — NIM `202510370110295`

## 10. Mata Kuliah
**Struktur Data – Pertemuan 12 (HashMap)**  
Program Studi Informatika  
Fakultas Teknik – Universitas Muhammadiyah Malang
