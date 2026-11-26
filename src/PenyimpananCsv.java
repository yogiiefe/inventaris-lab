import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PenyimpananCsv {
    private static final String HEADER = "kode,nama,lokasi,jumlah";
    private final Path file;

    public PenyimpananCsv(Path file) {
        this.file = file.toAbsolutePath();
    }

    public List<Barang> baca() throws IOException {
        List<Barang> hasil = new ArrayList<>();
        Set<String> daftarKode = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            if (!HEADER.equals(reader.readLine())) {
                throw new IOException("Judul kolom pada inventaris.csv tidak sesuai.");
            }
            String baris;
            int nomor = 1;
            while ((baris = reader.readLine()) != null) {
                nomor++;
                try {
                    List<String> kolom = pisahkanKolom(baris);
                    if (kolom.size() != 4) {
                        throw new IllegalArgumentException("Diperlukan empat kolom.");
                    }
                    Barang barang = new Barang(kolom.get(0), kolom.get(1), kolom.get(2),
                            Integer.parseInt(kolom.get(3)));
                    if (!daftarKode.add(barang.kode())) {
                        throw new IllegalArgumentException("Kode barang muncul lebih dari sekali.");
                    }
                    hasil.add(barang);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Periksa inventaris.csv pada baris " + nomor + ". " + e.getMessage(), e);
                }
            }
        } catch (NoSuchFileException e) {
            return hasil;
        }
        return hasil;
    }

    public void simpan(List<Barang> sebelumnya, List<Barang> daftar) throws IOException {
        Files.createDirectories(file.getParent());
        try (FileChannel kanal = FileChannel.open(file.resolveSibling("inventaris.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock kunci = kanal.lock()) {
            if (!sebelumnya.equals(baca())) {
                throw new IOException("Data telah diubah di luar jendela ini. Buka kembali aplikasi untuk memuat data terbaru.");
            }
            tulis(daftar);
        }
    }

    private void tulis(List<Barang> daftar) throws IOException {
        Path sementara = Files.createTempFile(file.getParent(), "inventaris-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(sementara, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Barang barang : daftar) {
                    writer.write(String.join(",", barang.kode(), kutip(barang.nama()),
                            kutip(barang.lokasi()), Integer.toString(barang.jumlah())));
                    writer.newLine();
                }
            }
            try {
                Files.move(sementara, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(sementara, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(sementara);
        }
    }

    private static String kutip(String teks) {
        return "\"" + teks.replace("\"", "\"\"") + "\"";
    }

    private static List<String> pisahkanKolom(String baris) {
        List<String> hasil = new ArrayList<>();
        StringBuilder isi = new StringBuilder();
        boolean dalamKutip = false;
        boolean selesaiKutip = false;
        for (int i = 0; i < baris.length(); i++) {
            char huruf = baris.charAt(i);
            if (dalamKutip && huruf == '"') {
                if (i + 1 < baris.length() && baris.charAt(i + 1) == '"') {
                    isi.append('"');
                    i++;
                } else {
                    dalamKutip = false;
                    selesaiKutip = true;
                }
            } else if (!dalamKutip && huruf == ',') {
                hasil.add(isi.toString());
                isi.setLength(0);
                selesaiKutip = false;
            } else if (selesaiKutip || (huruf == '"' && isi.length() > 0)) {
                throw new IllegalArgumentException("Tanda petik CSV tidak sesuai.");
            } else if (huruf == '"') {
                dalamKutip = true;
            } else {
                isi.append(huruf);
            }
        }
        if (dalamKutip) {
            throw new IllegalArgumentException("Tanda petik CSV belum ditutup.");
        }
        hasil.add(isi.toString());
        return hasil;
    }
}
