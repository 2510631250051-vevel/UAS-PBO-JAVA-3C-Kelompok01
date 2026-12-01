package LAUNDRY;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Abstract Superclass (Encapsulation & Abstraction)
abstract class LayananLaundry {
    private String idTransaksi;
    private String namaPelanggan;
    private String jenisItem;
    private String statusPengerjaan;
    private String statusPembayaran;
    private LocalDateTime waktuMasuk;
    private LocalDateTime estimasiSelesai;

    public static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public LayananLaundry(String idTransaksi, String namaPelanggan, String jenisItem,
                          String statusPengerjaan, String statusPembayaran,
                          LocalDateTime waktuMasuk, LocalDateTime estimasiSelesai) {
        this.idTransaksi = idTransaksi;
        this.namaPelanggan = namaPelanggan;
        this.jenisItem = jenisItem;
        this.statusPengerjaan = statusPengerjaan;
        this.statusPembayaran = statusPembayaran;
        this.waktuMasuk = waktuMasuk;
        this.estimasiSelesai = estimasiSelesai;
    }

    public String getIdTransaksi() { return idTransaksi; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getJenisItem() { return jenisItem; }
    public String getStatusPengerjaan() { return statusPengerjaan; }
    public void setStatusPengerjaan(String statusPengerjaan) { this.statusPengerjaan = statusPengerjaan; }
    public String getStatusPembayaran() { return statusPembayaran; }
    public void setStatusPembayaran(String statusPembayaran) { this.statusPembayaran = statusPembayaran; }
    public LocalDateTime getWaktuMasuk() { return waktuMasuk; }
    public LocalDateTime getEstimasiSelesai() { return estimasiSelesai; }

    public String getWaktuMasukFormatted() { return waktuMasuk.format(FORMAT_WAKTU); }
    public String getEstimasiSelesaiFormatted() { return estimasiSelesai.format(FORMAT_WAKTU); }

    public abstract String getTipeLayanan();
    public abstract String getRincianPesanan();
    public abstract double hitungTotalHarga();
}

// Subclass 1: Laundry Kiloan
class LaundryKiloan extends LayananLaundry {
    private double beratKg;
    private final double HARGA_PER_KG = 7000;

    public LaundryKiloan(String id, String nama, String item, String status, String statusBayar,
                         LocalDateTime masuk, LocalDateTime selesai, double beratKg) {
        super(id, nama, item, status, statusBayar, masuk, selesai);
        this.beratKg = beratKg;
    }

    @Override
    public String getTipeLayanan() { return "Kiloan"; }

    @Override
    public String getRincianPesanan() { return beratKg + " kg"; }

    @Override
    public double hitungTotalHarga() { return beratKg * HARGA_PER_KG; }
}

// Subclass 2: Laundry Satuan
class LaundrySatuan extends LayananLaundry {
    private int jumlahPcs;
    private final double HARGA_PER_PCS = 15000;

    public LaundrySatuan(String id, String nama, String item, String status, String statusBayar,
                         LocalDateTime masuk, LocalDateTime selesai, int jumlahPcs) {
        super(id, nama, item, status, statusBayar, masuk, selesai);
        this.jumlahPcs = jumlahPcs;
    }

    @Override
    public String getTipeLayanan() { return "Satuan"; }

    @Override
    public String getRincianPesanan() { return jumlahPcs + " pcs"; }

    @Override
    public double hitungTotalHarga() { return jumlahPcs * HARGA_PER_PCS; }
}

// Subclass 3: Laundry Campuran (Kombinasi Pcs & Kg)
class LaundryCampuran extends LayananLaundry {
    private int jumlahPcs;
    private double beratKg;
    private final double HARGA_PER_PCS = 15000;
    private final double HARGA_PER_KG = 7000;

    public LaundryCampuran(String id, String nama, String item, String status, String statusBayar,
                           LocalDateTime masuk, LocalDateTime selesai, int jumlahPcs, double beratKg) {
        super(id, nama, item, status, statusBayar, masuk, selesai);
        this.jumlahPcs = jumlahPcs;
        this.beratKg = beratKg;
    }

    @Override
    public String getTipeLayanan() { return "Campuran"; }

    @Override
    public String getRincianPesanan() { return jumlahPcs + " pcs & " + beratKg + " kg"; }

    @Override
    public double hitungTotalHarga() {
        return (jumlahPcs * HARGA_PER_PCS) + (beratKg * HARGA_PER_KG);
    }
}

// Collection Manager
public class SistemLaundry {
    private List<LayananLaundry> daftarTransaksi = new ArrayList<>();

    public void setDaftarTransaksi(List<LayananLaundry> list) {
        this.daftarTransaksi = list;
    }

    public List<LayananLaundry> getDaftarTransaksi() {
        return daftarTransaksi;
    }
}