package com.mycompany.sistemmanajemenstudiofoto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private StudioFoto studio;
    private Runnable aksiLogoutCallback;
    private final ArrayList<LayananFoto> layananTertampil = new ArrayList<>();

    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatistik;
    @FXML private Label lblStatusBar;
    @FXML private Label lblKhusus;

    @FXML private RadioButton rbStudio;
    @FXML private RadioButton rbOutdoor;
    @FXML private RadioButton rbDokumentasi;

    @FXML private TextField tfNamaPaket;
    @FXML private ComboBox<String> cbKategori;
    @FXML private TextField tfHarga;
    @FXML private TextField tfDurasi;
    @FXML private TextField tfKhusus;
    @FXML private DatePicker dpTanggalRilis;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCari;
    @FXML private ListView<String> lvDaftarLayanan;

    @FXML private TextField tfIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private TextField tfEmailPelanggan;
    @FXML private ComboBox<String> cbPilihPelanggan;
    @FXML private ComboBox<String> cbPilihLayanan;
    @FXML private DatePicker dpTanggalBooking;
    @FXML private ListView<String> lvDaftarPelanggan;

    @FXML
    public void initialize() {
        cbKategori.setItems(FXCollections.observableArrayList(
                "Wisuda & Kelulusan", "Keluarga & Grup", "Prewedding", "Wedding & Event", "Produk & Komersial"));
        cbKategori.setValue("Wisuda & Kelulusan");
        dpTanggalRilis.setValue(LocalDate.now());
        dpTanggalBooking.setValue(LocalDate.now());
    }

    public void initData(StudioFoto studio, String namaPetugas, Runnable aksiLogoutCallback) {
        this.studio = studio;
        this.aksiLogoutCallback = aksiLogoutCallback;
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        perbaruiSemuaTampilan();
    }

    private void perbaruiSemuaTampilan() {
        if (studio == null) return;
        String kataKunci = (tfCari != null && tfCari.getText() != null)
                ? tfCari.getText().trim().toLowerCase() : "";
        layananTertampil.clear();
        ObservableList<String> itemLayanan = FXCollections.observableArrayList();

        for (LayananFoto l : studio.getDaftarLayanan()) {
            if (kataKunci.isEmpty() || l.getNamaPaket().toLowerCase().contains(kataKunci)) {
                layananTertampil.add(l);
                String statusTeks = l.isTersedia() ? "[Tersedia]" : "[Penuh]";
                itemLayanan.add(String.format("%s %s | Rp %.0f | %d Jam (%s)",
                        statusTeks, l.getNamaPaket(), l.getHarga(), l.getDurasiJam(), l.getKategori()));
            }
        }
        lvDaftarLayanan.setItems(itemLayanan);
        ObservableList<String> opsiPaket = FXCollections.observableArrayList();
        for (LayananFoto l : studio.getDaftarLayanan()) {
            opsiPaket.add(l.getNamaPaket());
        }
        cbPilihLayanan.setItems(opsiPaket);

        ObservableList<String> opsiPelanggan = FXCollections.observableArrayList();
        ObservableList<String> itemPelanggan = FXCollections.observableArrayList();
        for (Pelanggan p : studio.getDaftarPelanggan()) {
            String label = p.getIdPelanggan() + " - " + p.getNama();
            opsiPelanggan.add(label);
            itemPelanggan.add(label + " | Email: " + p.getEmail());
        }
        cbPilihPelanggan.setItems(opsiPelanggan);
        lvDaftarPelanggan.setItems(itemPelanggan);

        lblStatistik.setText(
                "Studio : " + studio.getNamaStudio() + "\n"
              + "Paket Layanan  : " + studio.getJumlahLayanan() + "\n"
              + "Total Pelanggan: " + studio.getJumlahPelanggan()
        );
    }

    @FXML
    public void handleUbahJenisLayanan() {
        if (rbStudio.isSelected()) {
            lblKhusus.setText("Nama Backdrop:");
            tfKhusus.setPromptText("Contoh: Vintage Wood");
        } else if (rbOutdoor.isSelected()) {
            lblKhusus.setText("Biaya Transpor (Rp):");
            tfKhusus.setPromptText("Contoh: 150000");
        } else {
            lblKhusus.setText("Jumlah Kamera:");
            tfKhusus.setPromptText("Contoh: 3");
        }
    }

    @FXML
    public void handleTambahLayanan() {
        String namaPaket = tfNamaPaket.getText().trim();
        String strHarga = tfHarga.getText().trim();
        String strDurasi = tfDurasi.getText().trim();
        String strKhusus = tfKhusus.getText().trim();
        LocalDate tglRilis = dpTanggalRilis.getValue();

        if (namaPaket.isEmpty() || strHarga.isEmpty() || strDurasi.isEmpty() || strKhusus.isEmpty()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Input",
                    "Data Belum Lengkap", "Nama paket, harga, durasi, dan atribut khusus wajib diisi!");
            return;
        }
        if (namaPaket.length() < 3) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Input",
                    "Nama Paket Terlalu Pendek", "Nama paket minimal terdiri dari 3 karakter.");
            return;
        }
        if (tglRilis == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Input",
                    "Tanggal Belum Dipilih", "Silakan pilih tanggal rilis paket layanan.");
            return;
        }
        double harga;
        int durasi;
        try {
            harga = Double.parseDouble(strHarga);
            durasi = Integer.parseInt(strDurasi);
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Format Angka",
                    "Harga atau Durasi Tidak Valid", "Harga dan durasi jam harus berupa angka valid.");
            return;
        }
        if (harga < 50000 || harga > 100000000) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Rentang",
                    "Harga Di Luar Batas", "Harga paket harus antara Rp 50.000 hingga Rp 100.000.000.");
            return;
        }
        if (durasi < 1 || durasi > 24) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Rentang",
                    "Durasi Tidak Logis", "Durasi sesi foto harus antara 1 hingga 24 jam.");
            return;
        }
        try {
            LayananFoto layananBaru;
            if (rbStudio.isSelected()) {
                layananBaru = new LayananStudio(namaPaket, harga, durasi, strKhusus);
            } else if (rbOutdoor.isSelected()) {
                double transpor = Double.parseDouble(strKhusus);
                if (transpor < 0) {
                    DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Rentang",
                            "Biaya Transpor Negatif", "Biaya transportasi tidak boleh kurang dari 0.");
                    return;
                }
                layananBaru = new LayananOutdoor(namaPaket, harga, durasi, transpor);
            } else {
                int kamera = Integer.parseInt(strKhusus);
                if (kamera < 1 || kamera > 10) {
                    DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Rentang",
                            "Jumlah Kamera Tidak Valid", "Jumlah kamera dokumentasi harus 1 sampai 10 unit.");
                    return;
                }
                layananBaru = new LayananDokumentasi(namaPaket, harga, durasi, kamera);
            }
            layananBaru.setKategori(cbKategori.getValue());
            layananBaru.setTanggalRilis(tglRilis);
            layananBaru.setCatatan(taCatatan.getText().trim());
            layananBaru.setTersedia(chkTersedia.isSelected());

            studio.tambahLayanan(layananBaru);
            tfNamaPaket.clear();
            tfHarga.clear();
            tfDurasi.clear();
            tfKhusus.clear();
            taCatatan.clear();
            chkTersedia.setSelected(true);
            perbaruiSemuaTampilan();
            lblStatusBar.setText("Sukses: Paket \"" + namaPaket + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Paket Layanan Ditambahkan", "Paket \"" + namaPaket + "\" berhasil disimpan ke sistem.");
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Format Angka",
                    "Atribut Khusus Tidak Valid", "Biaya transpor atau jumlah kamera harus berupa angka.");
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menambah Layanan",
                    "Terjadi Kesalahan Bisnis", e.getMessage());
        }
    }

    @FXML
    public void handleLiveSearch() {
        perbaruiSemuaTampilan();
        lblStatusBar.setText("Filter pencarian aktif: \"" + tfCari.getText().trim() + "\"");
    }
    @FXML
    public void handleLihatDetailTerpilih() {
        int idx = lvDaftarLayanan.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= layananTertampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan",
                    "Pilih Paket Layanan", "Klik salah satu paket layanan pada daftar terlebih dahulu.");
            return;
        }
        LayananFoto terpilih = layananTertampil.get(idx);
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Paket Layanan",
                terpilih.getNamaPaket(), terpilih.getDetailLengkap()); }
    @FXML
    public void handleKlikListLayanan(MouseEvent event) {
        if (event.getClickCount() == 2) {
            handleLihatDetailTerpilih();}}
    @FXML
    public void handleHapusLayanan() {
        int idxTampil = lvDaftarLayanan.getSelectionModel().getSelectedIndex();
        if (idxTampil < 0 || idxTampil >= layananTertampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan",
                    "Pilih Paket yang Akan Dihapus", "Silakan pilih item layanan pada daftar terlebih dahulu.");
            return;}
        LayananFoto target = layananTertampil.get(idxTampil);
        boolean konfirmasi = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus",
                "Hapus Paket \"" + target.getNamaPaket() + "\"?",
                "Data paket yang dihapus tidak dapat dikembalikan. Lanjutkan?");
        if (konfirmasi) {
            int idxAsli = studio.getDaftarLayanan().indexOf(target);
            if (idxAsli >= 0) {
                studio.hapusLayanan(idxAsli);
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Paket \"" + target.getNamaPaket() + "\" telah dihapus.");
            }}}
    @FXML
    public void handleTambahPelanggan() {
        String id = tfIdPelanggan.getText().trim().toUpperCase();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmailPelanggan.getText().trim();

        if (id.isEmpty() || nama.isEmpty() || email.isEmpty()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan",
                    "Data Pelanggan Belum Lengkap", "ID Pelanggan, Nama, dan Email wajib diisi!");
            return;}
        if (!id.matches("^PLG\\d{3}$")) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Format ID Salah",
                    "Format ID Pelanggan Tidak Sesuai", "Gunakan format PLG diikuti 3 angka (contoh: PLG004).");
            return;}
        if (studio.isIdPelangganTerdaftar(id)) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Duplikasi ID",
                    "ID Pelanggan Sudah Terdaftar", "ID " + id + " sudah digunakan pelanggan lain.");
            return;}
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Format Email Salah",
                    "Alamat Email Tidak Valid", "Masukkan alamat email yang benar (contoh: user@domain.com).");
            return;
        }
        studio.tambahPelanggan(new Pelanggan(id, nama, email));
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        tfEmailPelanggan.clear();
        perbaruiSemuaTampilan();
        lblStatusBar.setText("Pelanggan baru " + nama + " (" + id + ") berhasil didaftarkan.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Registrasi Berhasil",
                "Pelanggan Terdaftar", "Pelanggan " + nama + " (" + id + ") berhasil disimpan.");}
    @FXML
    public void handleProsesTransaksi() {
        String pilihanPlg = cbPilihPelanggan.getValue();
        String pilihanPaket = cbPilihLayanan.getValue();
        LocalDate tglBooking = dpTanggalBooking.getValue();
        if (pilihanPlg == null || pilihanPaket == null || tglBooking == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Transaksi",
                    "Data Transaksi Belum Lengkap", "Pilih pelanggan, paket layanan, dan tanggal booking!");
            return;}
        if (tglBooking.isBefore(LocalDate.now())) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Tanggal Tidak Valid",
                    "Tanggal Booking Sudah Berlalu", "Tanggal booking minimal hari ini atau ke depan.");
            return;}
        try {
            String idPlg = pilihanPlg.split(" - ")[0].trim();
            Pelanggan pemesan = null;
            for (Pelanggan p : studio.getDaftarPelanggan()) {
                if (p.getIdPelanggan().equalsIgnoreCase(idPlg)) {
                    pemesan = p;
                    break;
                }}
            if (pemesan == null) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Pelanggan Tidak Ditemukan",
                        "Data Pelanggan Hilang", "Pelanggan dengan ID " + idPlg + " tidak ditemukan.");
                return;
            }
            LayananFoto paket = studio.cariLayananObjek(pilihanPaket);
            if (!paket.isTersedia()) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Paket Tidak Tersedia",
                        "Paket Sedang Penuh / Nonaktif", "Paket \"" + paket.getNamaPaket() + "\" sedang tidak tersedia.");
                return;}
            String struk = TransaksiPemesanan.prosesPinjamGUI(pemesan, paket, tglBooking);
            lblStatusBar.setText("Transaksi sukses: " + pemesan.getNama() + " memesan " + paket.getNamaPaket());
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pemesanan Studio",
                    "Reservasi Berhasil Diproses", struk);
        } catch (LayananTidakDitemukanException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Layanan Tidak Ditemukan",
                    "Gagal Memproses Transaksi", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Transaksi",
                    "Terjadi Kesalahan Sistem", e.getMessage());
        }}
    @FXML
    public void handleSimpanData() {
        studio.simpanDataKeFile();
        lblStatusBar.setText("Data layanan & pelanggan disimpan ke data_studio.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Simpan Data",
                "Penyimpanan Berhasil", "Seluruh data studio berhasil disimpan ke file data_studio.dat.");}
    @FXML
    public void handleRefresh() {
        tfCari.clear();
        perbaruiSemuaTampilan();
        lblStatusBar.setText("Seluruh tampilan data berhasil disegarkan.");}
    @FXML
    public void handleLihatLog() {
        String isiLog = studio.bacaLogTransaksiTeks();
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Riwayat Log Transaksi",
                "Isi File log_transaksi.txt", isiLog);}
    @FXML
    public void handleUbahNamaStudio() {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Pengaturan Studio",
                "Ubah Nama Studio Foto",
                "Masukkan nama studio baru:",
                studio.getNamaStudio());
        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Tidak Valid",
                        "Nama Studio Terlalu Pendek", "Nama studio minimal 3 karakter.");
            } else {
                studio.setNamaStudio(namaBaru.trim());
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Nama studio diperbarui menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleLogout() {
        boolean yakin = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard?",
                "Data akan disimpan otomatis sebelum kembali ke halaman login.");
        if (yakin && aksiLogoutCallback != null) {
            studio.simpanDataKeFile();
            aksiLogoutCallback.run();
        }
    }
}