package com.mycompany.sistemmanajemenstudiofoto;
public class LayananDokumentasi extends LayananFoto implements DapatDinilai {
    private int jumlahKamera;

    public LayananDokumentasi(String namaPaket, double harga, int durasiJam, int jumlahKamera) throws Exception {
        super(namaPaket, harga, durasiJam);
        if (jumlahKamera <= 0) {
            throw new Exception("Jumlah kamera dokumentasi minimal 1 unit!");
        }
        this.jumlahKamera = jumlahKamera;
    }

    public int getJumlahKamera() {
        return this.jumlahKamera;
    }

    public void setJumlahKamera(int jumlahKamera) {
        if (jumlahKamera > 0) {
            this.jumlahKamera = jumlahKamera;
        } else {
            System.out.println("[Peringatan] Jumlah kamera minimal 1! Diatur ke default 1.");
            this.jumlahKamera = 1;
        }
    }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[Dokumentasi Event] Nama: %-16s | Harga: Rp %-10.2f | Durasi: %d Jam | Kamera: %d Unit\n",
                getNamaPaket(), getHarga(), getDurasiJam(), this.jumlahKamera);
    }

    @Override
    public void cetakKetentuan() {
        System.out.println("-> Ketentuan Dokumentasi: Meliputi foto & video. File mentah diserahkan via Flashdisk/Drive.");
    }
    
    @Override
    public void hitungBiayaLayanan() {
        System.out.printf("-> Total Rincian Biaya Dokumentasi: Rp %.2f (Termasuk %d unit kamera & perlengkapan)\n", 
                getHarga(), this.jumlahKamera);
    }
    
    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [RATING DOKUMENTASI] Layanan dokumentasi mendapat rating " + bintang + "/5 Bintang.");
    }
    
    @Override
    public String getInfoTeks() {
        return String.format("[Dokumentasi] %s | Harga: Rp %.0f | Durasi: %d Jam | Kamera: %d Unit",
                getNamaPaket(), getHarga(), getDurasiJam(), this.jumlahKamera);
    }
}