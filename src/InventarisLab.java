import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;

public class InventarisLab extends JPanel {
    private static final Color BIRU = new Color(30, 66, 90);
    private static final Color LATAR = new Color(245, 248, 250);
    private final PenyimpananCsv file;
    private List<Barang> daftar;
    private final ModelBarang model = new ModelBarang();
    private final JTable tabel = new JTable(model);
    private final TableRowSorter<ModelBarang> urutan = new TableRowSorter<>(model);
    private final CardLayout halaman = new CardLayout();
    private final JPanel konten = new JPanel(halaman);
    private final JLabel ringkasan = new JLabel();
    private final JLabel status = new JLabel(" ");
    private final JLabel judulForm = new JLabel();
    private final JLabel pesanForm = new JLabel(" ");
    private final JTextField cari = new JTextField(16);
    private final JTextField kode = new JTextField();
    private final JTextField nama = new JTextField();
    private final JTextField lokasi = new JTextField();
    private final JTextField jumlah = new JTextField();
    private final JButton ubah = new JButton("Ubah");
    private final JButton hapus = new JButton("Hapus");
    private int indeksEdit = -1;

    public InventarisLab(PenyimpananCsv file) throws IOException {
        super(new BorderLayout());
        this.file = file;
        daftar = file.baca();

        JLabel judul = new JLabel("Inventaris Lab");
        judul.setOpaque(true);
        judul.setBackground(BIRU);
        judul.setForeground(Color.WHITE);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 26f));
        judul.setBorder(new EmptyBorder(17, 24, 17, 24));
        add(judul, BorderLayout.NORTH);
        konten.add(halamanDaftar(), "daftar");
        konten.add(halamanForm(), "form");
        add(konten, BorderLayout.CENTER);
        filter();
    }

    private JPanel halamanDaftar() {
        JPanel panel = halamanDasar();
        JPanel atas = new JPanel(new BorderLayout(12, 0));
        atas.setOpaque(false);
        atas.add(subjudul("Daftar barang"), BorderLayout.WEST);
        JPanel alat = barisTombol();
        JLabel labelCari = new JLabel("Cari");
        labelCari.setLabelFor(cari);
        alat.add(labelCari);
        alat.add(cari);
        JButton tambah = new JButton("Tambah barang");
        tambah.addActionListener(e -> bukaForm(-1));
        alat.add(tambah);
        atas.add(alat, BorderLayout.EAST);
        panel.add(atas, BorderLayout.NORTH);

        tabel.setRowSorter(urutan);
        tabel.setRowHeight(34);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFillsViewportHeight(true);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(new Color(221, 229, 234));
        tabel.setSelectionBackground(new Color(208, 233, 242));
        tabel.setSelectionForeground(BIRU);
        tabel.setIntercellSpacing(new Dimension(8, 1));
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tabel.getTableHeader().setFont(tabel.getFont().deriveFont(Font.BOLD));
        int[] lebar = {105, 285, 200, 90};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tabel.getSelectionModel().addListSelectionListener(e -> {
            boolean terpilih = tabel.getSelectedRow() >= 0;
            ubah.setEnabled(terpilih);
            hapus.setEnabled(terpilih);
        });
        ubah.setEnabled(false);
        hapus.setEnabled(false);
        ubah.addActionListener(e -> bukaForm(indeksPilihan()));
        hapus.addActionListener(e -> hapusBarang());
        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        info.add(ringkasan);
        status.setForeground(BIRU);
        info.add(status);
        bawah.add(info, BorderLayout.WEST);
        JPanel aksi = barisTombol();
        aksi.add(ubah);
        aksi.add(hapus);
        bawah.add(aksi, BorderLayout.EAST);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel halamanForm() {
        JPanel panel = halamanDasar();
        judulForm.setFont(subjudul("").getFont());
        panel.add(judulForm, BorderLayout.NORTH);
        JPanel isian = new JPanel(new GridLayout(2, 2, 20, 18));
        isian.setOpaque(false);
        isian.add(isian("Kode barang", kode));
        isian.add(isian("Nama barang", nama));
        isian.add(isian("Lokasi penyimpanan", lokasi));
        isian.add(isian("Jumlah unit", jumlah));
        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.setOpaque(false);
        tengah.add(isian, BorderLayout.NORTH);
        pesanForm.setForeground(new Color(153, 46, 41));
        pesanForm.setVerticalAlignment(SwingConstants.TOP);
        tengah.add(pesanForm, BorderLayout.CENTER);
        panel.add(tengah, BorderLayout.CENTER);
        JPanel aksi = barisTombol();
        JButton batal = new JButton("Batal");
        batal.addActionListener(e -> halaman.show(konten, "daftar"));
        JButton simpan = new JButton("Simpan");
        simpan.addActionListener(e -> simpanForm());
        aksi.add(batal);
        aksi.add(simpan);
        panel.add(aksi, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel halamanDasar() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBorder(new EmptyBorder(20, 24, 18, 24));
        panel.setBackground(LATAR);
        return panel;
    }

    private static JLabel subjudul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        return label;
    }

    private static JPanel barisTombol() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        panel.setOpaque(false);
        return panel;
    }

    private static JPanel isian(String teks, JTextField kotak) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JLabel label = new JLabel(teks);
        label.setLabelFor(kotak);
        kotak.setPreferredSize(new Dimension(100, 32));
        panel.add(label, BorderLayout.NORTH);
        panel.add(kotak, BorderLayout.CENTER);
        return panel;
    }

    private void filter() {
        String kata = cari.getText().strip();
        urutan.setRowFilter(kata.isEmpty() ? null : RowFilter.regexFilter(
                "(?iu)" + java.util.regex.Pattern.quote(kata), 0, 1, 2));
        long unit = daftar.stream().mapToLong(Barang::jumlah).sum();
        ringkasan.setText(daftar.size() + " jenis barang  ·  " + unit + " unit");
        if (!kata.isEmpty()) {
            status.setText(tabel.getRowCount() + " hasil pencarian");
        } else {
            status.setText(daftar.isEmpty() ? "Klik Tambah barang untuk mengisi inventaris." : " ");
        }
    }

    private int indeksPilihan() {
        return tabel.convertRowIndexToModel(tabel.getSelectedRow());
    }

    private void bukaForm(int indeks) {
        indeksEdit = indeks;
        Barang barang = indeks < 0 ? null : daftar.get(indeks);
        judulForm.setText(barang == null ? "Tambah barang" : "Ubah barang");
        kode.setText(barang == null ? "" : barang.kode());
        nama.setText(barang == null ? "" : barang.nama());
        lokasi.setText(barang == null ? "" : barang.lokasi());
        jumlah.setText(barang == null ? "" : String.valueOf(barang.jumlah()));
        pesanForm.setText(" ");
        halaman.show(konten, "form");
        kode.requestFocusInWindow();
    }

    private void simpanForm() {
        try {
            Barang barang = new Barang(kode.getText(), nama.getText(), lokasi.getText(),
                    Integer.parseInt(jumlah.getText().strip()));
            for (int i = 0; i < daftar.size(); i++) {
                if (i != indeksEdit && daftar.get(i).kode().equals(barang.kode())) {
                    throw new IllegalArgumentException("Kode " + barang.kode() + " sudah digunakan.");
                }
            }
            List<Barang> baru = new ArrayList<>(daftar);
            if (indeksEdit < 0) {
                baru.add(barang);
            } else {
                baru.set(indeksEdit, barang);
            }
            terapkan(baru);
            cari.setText("");
            int posisi = tabel.convertRowIndexToView(baru.indexOf(barang));
            tabel.setRowSelectionInterval(posisi, posisi);
            tabel.scrollRectToVisible(tabel.getCellRect(posisi, 0, true));
            status.setText("Barang " + barang.kode() + " tersimpan.");
            halaman.show(konten, "daftar");
        } catch (NumberFormatException e) {
            pesanForm.setText("Isi jumlah unit dengan bilangan bulat antara 0 dan 2147483647.");
        } catch (IllegalArgumentException | IOException e) {
            pesanForm.setText(e.getMessage());
            pesanForm.setToolTipText(e.getMessage());
        }
    }

    private void hapusBarang() {
        int indeks = indeksPilihan();
        Barang barang = daftar.get(indeks);
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus " + barang.kode() + " (" + barang.nama() + ") dari inventaris?",
                "Hapus barang", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (pilihan == JOptionPane.OK_OPTION) {
            List<Barang> baru = new ArrayList<>(daftar);
            baru.remove(indeks);
            try {
                terapkan(baru);
                status.setText("Barang " + barang.kode() + " dihapus.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void terapkan(List<Barang> baru) throws IOException {
        file.simpan(daftar, baru);
        daftar = baru;
        model.fireTableDataChanged();
        filter();
    }

    private class ModelBarang extends AbstractTableModel {
        private final String[] kolom = {"Kode", "Nama barang", "Lokasi", "Jumlah"};

        public int getRowCount() { return daftar == null ? 0 : daftar.size(); }
        public int getColumnCount() { return kolom.length; }
        public String getColumnName(int i) { return kolom[i]; }
        public Class<?> getColumnClass(int i) { return i == 3 ? Integer.class : String.class; }

        public Object getValueAt(int baris, int kolom) {
            Barang barang = daftar.get(baris);
            return switch (kolom) {
                case 0 -> barang.kode();
                case 1 -> barang.nama();
                case 2 -> barang.lokasi();
                case 3 -> barang.jumlah();
                default -> throw new IndexOutOfBoundsException(kolom);
            };
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                InventarisLab aplikasi = new InventarisLab(new PenyimpananCsv(Path.of("data", "inventaris.csv")));
                JFrame jendela = new JFrame("Inventaris Lab");
                jendela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                jendela.setContentPane(aplikasi);
                jendela.setSize(800, 510);
                jendela.setMinimumSize(new Dimension(680, 420));
                jendela.setLocationRelativeTo(null);
                jendela.setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Gagal memuat inventaris", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
