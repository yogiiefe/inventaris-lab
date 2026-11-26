# Inventaris Lab

Tugas Pemrograman Berorientasi Objek oleh **Yogi Eka Febrian**, NIM **L0125071**, Kelas **C**.

Inventaris Lab adalah aplikasi desktop Java Swing untuk mencatat peralatan laboratorium komputer. Setiap barang memiliki kode unik, nama, lokasi penyimpanan, dan jumlah unit. Tabel dapat diurutkan dengan mengeklik judul kolom atau disaring berdasarkan kode, nama, dan lokasi melalui kolom **Cari**.

## Menjalankan program

Gunakan JDK 17 atau lebih baru. Jalankan perintah berikut dari folder proyek.

```sh
javac -encoding UTF-8 -d out src/Barang.java src/PenyimpananCsv.java src/InventarisLab.java
java -cp out InventarisLab
```

Klik **Tambah barang** untuk membuat catatan. Untuk mengubah atau menghapus barang, pilih barisnya di tabel, lalu klik **Ubah** atau **Hapus**. Perubahan langsung disimpan ke `data/inventaris.csv` dan dimuat kembali saat program dibuka dari folder yang sama.

## Penerapan materi

| Materi | Penggunaan |
| --- | --- |
| File I/O | Membaca dan menulis CSV berformat UTF-8 dengan `BufferedReader` dan `BufferedWriter`. |
| Exception | Menangani jumlah yang tidak valid, kode ganda, serta kesalahan saat membaca atau menyimpan file. |
| Operasi string | Menghapus spasi di tepi isian dan mengubah kode barang menjadi huruf kapital. |
| Collections | Menyimpan daftar barang dalam `ArrayList` dan memeriksa keunikan kode saat membaca CSV dengan `HashSet`. |

## Tampilan aplikasi

### Daftar barang

![Tabel inventaris berisi kode, nama barang, lokasi penyimpanan, dan jumlah unit](gambar/daftar-barang.png)

### Mengubah barang

![Formulir untuk mengubah data barang yang dipilih dari tabel](gambar/ubah-barang.png)
