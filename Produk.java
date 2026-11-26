public class Produk {
    private int id;
    private String kodeProduk;
    private String namaProduk;
    private int stok;
    private int harga;

    public Produk(int id, String kodeProduk, String namaProduk, int stok, int harga) {
        this.id = id;
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.stok = stok;
        this.harga = harga;
    }

    public Produk(String kodeProduk, String namaProduk, int stok, int harga) {
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.stok = stok;
        this.harga = harga;
    }

    public int getId() { return id; }
    public String getKodeProduk() { return kodeProduk; }
    public String getNamaProduk() { return namaProduk; }
    public int getStok() { return stok; }
    public int getHarga() { return harga; }
}