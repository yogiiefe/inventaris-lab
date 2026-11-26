import java.util.Locale;

public record Barang(String kode, String nama, String lokasi, int jumlah) {
    public Barang {
        kode = kode.strip().toUpperCase(Locale.ROOT);
        nama = nama.strip();
        lokasi = lokasi.strip();
        if (!kode.matches("[A-Z0-9][A-Z0-9-]{0,19}")) {
            throw new IllegalArgumentException("Kode harus berisi 1–20 huruf, angka, atau tanda hubung dan diawali huruf atau angka.");
        }
        if (nama.isBlank() || lokasi.isBlank()) {
            throw new IllegalArgumentException("Nama barang dan lokasi wajib diisi.");
        }
        if (nama.lines().count() > 1 || lokasi.lines().count() > 1) {
            throw new IllegalArgumentException("Nama barang dan lokasi harus ditulis dalam satu baris.");
        }
        if (jumlah < 0) {
            throw new IllegalArgumentException("Jumlah barang minimal 0.");
        }
    }
}
