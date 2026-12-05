package kamusmini;

import java.util.HashMap;

/**
 * Kelas penyimpan data kosakata Kamus Mini (Bahasa Inggris -> Bahasa Indonesia)
 * menggunakan struktur data java.util.HashMap.
 *
 * Key   : Kosakata Bahasa Inggris (disimpan dalam huruf kecil / lowercase)
 * Value : Terjemahan Bahasa Indonesia
 */
public class KamusData {

    // Deklarasi HashMap dengan Key bertipe String dan Value bertipe String
    private final HashMap<String, String> dataKamus;

    /**
     * Konstruktor untuk menginisialisasi HashMap dan mengisi kosakata awal.
     */
    public KamusData() {
        this.dataKamus = new HashMap<>();
        isiDataKosakata();
    }

    /**
     * Mengisi minimal 100 pasangan kosakata Inggris -> Indonesia ke dalam HashMap
     * menggunakan method put(key, value). Total data di sini adalah 120 kata.
     */
    private void isiDataKosakata() {
        // 1. Buah, Makanan, dan Minuman (15 kata)
        dataKamus.put("apple", "apel");
        dataKamus.put("banana", "pisang");
        dataKamus.put("orange", "jeruk");
        dataKamus.put("mango", "mangga");
        dataKamus.put("grape", "anggur");
        dataKamus.put("watermelon", "semangka");
        dataKamus.put("pineapple", "nanas");
        dataKamus.put("strawberry", "stroberi");
        dataKamus.put("bread", "roti");
        dataKamus.put("rice", "nasi / beras");
        dataKamus.put("egg", "telur");
        dataKamus.put("milk", "susu");
        dataKamus.put("coffee", "kopi");
        dataKamus.put("tea", "teh");
        dataKamus.put("water", "air");

        // 2. Hewan (15 kata)
        dataKamus.put("cat", "kucing");
        dataKamus.put("dog", "anjing");
        dataKamus.put("bird", "burung");
        dataKamus.put("fish", "ikan");
        dataKamus.put("cow", "sapi");
        dataKamus.put("goat", "kambing");
        dataKamus.put("horse", "kuda");
        dataKamus.put("chicken", "ayam");
        dataKamus.put("duck", "bebek");
        dataKamus.put("rabbit", "kelinci");
        dataKamus.put("elephant", "gajah");
        dataKamus.put("tiger", "harimau");
        dataKamus.put("lion", "singa");
        dataKamus.put("monkey", "monyet");
        dataKamus.put("butterfly", "kupu-kupu");

        // 3. Alam dan Lingkungan (15 kata)
        dataKamus.put("sun", "matahari");
        dataKamus.put("moon", "bulan");
        dataKamus.put("star", "bintang");
        dataKamus.put("sky", "langit");
        dataKamus.put("cloud", "awan");
        dataKamus.put("rain", "hujan");
        dataKamus.put("wind", "angin");
        dataKamus.put("fire", "api");
        dataKamus.put("earth", "bumi");
        dataKamus.put("mountain", "gunung");
        dataKamus.put("river", "sungai");
        dataKamus.put("sea", "laut");
        dataKamus.put("forest", "hutan");
        dataKamus.put("tree", "pohon");
        dataKamus.put("flower", "bunga");

        // 4. Pendidikan dan Teknologi Informatika (20 kata)
        dataKamus.put("book", "buku");
        dataKamus.put("pen", "pulpen");
        dataKamus.put("pencil", "pensil");
        dataKamus.put("paper", "kertas");
        dataKamus.put("school", "sekolah");
        dataKamus.put("university", "universitas");
        dataKamus.put("student", "mahasiswa / siswa");
        dataKamus.put("teacher", "guru / dosen");
        dataKamus.put("library", "perpustakaan");
        dataKamus.put("knowledge", "pengetahuan");
        dataKamus.put("computer", "komputer");
        dataKamus.put("software", "perangkat lunak");
        dataKamus.put("hardware", "perangkat keras");
        dataKamus.put("network", "jaringan");
        dataKamus.put("database", "basis data");
        dataKamus.put("screen", "layar");
        dataKamus.put("keyboard", "papan ketik");
        dataKamus.put("password", "kata sandi");
        dataKamus.put("language", "bahasa");
        dataKamus.put("dictionary", "kamus");

        // 5. Benda Sehari-hari dan Transportasi (15 kata)
        dataKamus.put("house", "rumah");
        dataKamus.put("room", "ruangan");
        dataKamus.put("door", "pintu");
        dataKamus.put("window", "jendela");
        dataKamus.put("table", "meja");
        dataKamus.put("chair", "kursi");
        dataKamus.put("bed", "tempat tidur");
        dataKamus.put("bag", "tas");
        dataKamus.put("shoes", "sepatu");
        dataKamus.put("clothes", "pakaian");
        dataKamus.put("clock", "jam");
        dataKamus.put("key", "kunci");
        dataKamus.put("car", "mobil");
        dataKamus.put("bicycle", "sepeda");
        dataKamus.put("road", "jalan");

        // 6. Kata Kerja Umum (20 kata)
        dataKamus.put("read", "membaca");
        dataKamus.put("write", "menulis");
        dataKamus.put("study", "belajar");
        dataKamus.put("teach", "mengajar");
        dataKamus.put("speak", "berbicara");
        dataKamus.put("listen", "mendengarkan");
        dataKamus.put("see", "melihat");
        dataKamus.put("eat", "makan");
        dataKamus.put("drink", "minum");
        dataKamus.put("sleep", "tidur");
        dataKamus.put("walk", "berjalan");
        dataKamus.put("run", "berlari");
        dataKamus.put("work", "bekerja");
        dataKamus.put("play", "bermain");
        dataKamus.put("think", "berpikir");
        dataKamus.put("know", "mengetahui");
        dataKamus.put("search", "mencari");
        dataKamus.put("open", "membuka");
        dataKamus.put("close", "menutup");
        dataKamus.put("help", "membantu");

        // 7. Kata Sifat dan Waktu (20 kata)
        dataKamus.put("good", "baik");
        dataKamus.put("bad", "buruk");
        dataKamus.put("big", "besar");
        dataKamus.put("small", "kecil");
        dataKamus.put("fast", "cepat");
        dataKamus.put("slow", "lambat");
        dataKamus.put("new", "baru");
        dataKamus.put("old", "lama / tua");
        dataKamus.put("happy", "bahagia");
        dataKamus.put("sad", "sedih");
        dataKamus.put("easy", "mudah");
        dataKamus.put("difficult", "sulit");
        dataKamus.put("clean", "bersih");
        dataKamus.put("dirty", "kotor");
        dataKamus.put("morning", "pagi");
        dataKamus.put("afternoon", "siang / sore");
        dataKamus.put("night", "malam");
        dataKamus.put("today", "hari ini");
        dataKamus.put("tomorrow", "besok");
        dataKamus.put("yesterday", "kemarin");
    }

    /**
     * Mengembalikan referensi HashMap yang menyimpan seluruh pasangan kosakata.
     *
     * @return HashMap berisi pasangan kata Inggris (Key) dan Indonesia (Value)
     */
    public HashMap<String, String> getDataKamus() {
        return dataKamus;
    }

    /**
     * Mengembalikan jumlah total kosakata yang tersimpan menggunakan method size().
     *
     * @return jumlah pasangan kata dalam HashMap
     */
    public int getJumlahKosakata() {
        return dataKamus.size();
    }
}
