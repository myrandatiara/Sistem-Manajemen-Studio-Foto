package com.mycompany.sistemmanajemenstudiofoto;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiPemesanan {
public static void prosesPinjam(Pelanggan pemesan, LayananFoto item) {
        prosesPinjamGUI(pemesan, item, LocalDate.now());
    }

    public static String prosesPinjamGUI(Pelanggan pemesan, LayananFoto item, LocalDate tanggalPesan) {
        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pemesan.getNama()).append(" (").append(pemesan.getIdPelanggan()).append(")\n");
        struk.append("Paket     : ").append(item.getNamaPaket()).append("\n");
        struk.append("Tanggal   : ").append(tanggalPesan).append("\n");
        struk.append("Harga     : Rp ").append(String.format("%.0f", item.getHarga())).append("\n");
        struk.append("Status    : Berhasil dicatat di sistem.\n");

        item.hitungBiayaLayanan();
        if (item instanceof DapatDireservasi) {
            ((DapatDireservasi) item).prosesReservasi(tanggalPesan.toString());
            struk.append("Catatan   : Jadwal & slot reservasi telah dikunci.");
        } else {
            struk.append("Catatan   : Layanan dokumentasi siap dijadwalkan.");
        }

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "[" + tanggalPesan + "] Pelanggan: " + pemesan.getNama()
                    + " (" + pemesan.getIdPelanggan() + ") | Paket: " + item.getNamaPaket()
                    + " | Harga: Rp " + String.format("%.0f", item.getHarga()) + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}