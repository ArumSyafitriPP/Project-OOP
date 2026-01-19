// kelas dua inherits kelas satu
public class BookingLanjut extends BookingTurunan {
 
    public BookingLanjut() {
        super();
    }

    public BookingLanjut(String nama, String alamat, String barang, String hariTanggal, String kerusakan) {
        super(nama, alamat, barang, hariTanggal, kerusakan);
    }

    public BookingLanjut(int id_booking, String nama, String alamat, String barang, String hariTanggal, String kerusakan) {
        super(id_booking, nama, alamat, barang, hariTanggal, kerusakan);
    }

    public void kategori() {
        System.out.println("Kategori Booking: Servis Elektronik");
    }

    public String getKategori() {
        return "Kategori Booking: Servis Elektronik";
    }

    public String getInfoLengkap() {
        StringBuilder info = new StringBuilder();
        info.append("=== INFORMASI BOOKING ===\n");
        info.append("ID Booking: ").append(getId_booking()).append("\n");
        info.append("Nama: ").append(getNama()).append("\n");
        info.append("Alamat: ").append(getAlamat()).append("\n");
        info.append("Tanggal: ").append(getHariTanggal()).append("\n");
        info.append("Barang: ").append(getBarang()).append("\n");
        info.append("Kerusakan: ").append(getKerusakan()).append("\n");
        info.append(getKategori()).append("\n");
        return info.toString();
    }

    public double estimasiBiaya() {
        double biayaDasar = 0;
        
        // Biaya dasar berdasarkan jenis barang
        switch (getBarang()) {
            case "Mesin Cuci":
                biayaDasar = 150000;
                break;
            case "Kipas Angin":
                biayaDasar = 75000;
                break;
            case "Setrika":
                biayaDasar = 50000;
                break;
            case "Lampu":
                biayaDasar = 30000;
                break;
            default:
                biayaDasar = 50000;
        }
        
        // Tambahan biaya berdasarkan tingkat kerusakan
        if ("Berat".equals(getKerusakan())) {
            biayaDasar *= 1.5; // Tambah 50% untuk kerusakan berat
        }
        
        return biayaDasar;
    }

    public String getPrioritas() {
        if ("Berat".equals(getKerusakan())) {
            return "TINGGI";
        } else {
            return "NORMAL";
        }
    }
}