public class BookingTurunan {
    private int id_booking;
    private String nama;
    private String alamat;
    private String barang;
    private String Tanggal;
    private String kerusakan;
    
    public BookingTurunan() { 
    }
    
    public BookingTurunan(String nama, String alamat, String barang, String hariTanggal, String kerusakan) {
        this.nama = nama;
        this.alamat = alamat;
        this.barang = barang;
        this.Tanggal = hariTanggal;
        this.kerusakan = kerusakan;
    }
    
    public BookingTurunan(int id_booking, String nama, String alamat, String barang, String hariTanggal, String kerusakan) {
        this.id_booking = id_booking;
        this.nama = nama;
        this.alamat = alamat;
        this.barang = barang;
        this.Tanggal = hariTanggal;
        this.kerusakan = kerusakan;
    }
    
    // Getter dan Setter untuk id_booking
    public int getId_booking() {
        return id_booking;
    }
    
    public void setId_booking(int id_booking) {
        this.id_booking = id_booking;
    }
    
    // Getter dan Setter untuk nama
    public String getNama() {
        return nama;
    }
    
    public void setNama(String nama) {
        this.nama = nama;
    }
    
    // Getter dan Setter untuk alamat
    public String getAlamat() {
        return alamat;
    }
    
    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
    
    // Getter dan Setter untuk barang
    public String getBarang() {
        return barang;
    }
    
    public void setBarang(String barang) {
        this.barang = barang;
    }
    
    // Getter dan Setter untuk hariTanggal
    public String getHariTanggal() {
        return Tanggal;
    }
    
    public void setHariTanggal(String hariTanggal) {
        this.Tanggal = hariTanggal;
    }
    
    // Getter dan Setter untuk kerusakan
    public String getKerusakan() {
        return kerusakan;
    }
    
    public void setKerusakan(String kerusakan) {
        this.kerusakan = kerusakan;
    }
}