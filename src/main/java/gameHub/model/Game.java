package gameHub.model;

/**
 * Kelas dasar semua game GameHub.
 * Menyimpan data umum game (ID, nama, genre, developer, status) dan mewajibkan
 * subclass menentukan cara menghitung harga lewat getHarga().
 */
public abstract class Game {
    private String idGame;
    private String namaGame;
    private String genre;
    private Developer developer;
    private double harga;
    private String deskripsi;
    private GameStatus status;
    
    public Game(String idGame, String namaGame, String genre, Developer developer, double harga, String deskripsi){
        this.idGame = idGame;
        this.namaGame = namaGame;
        this.genre = genre;
        this.developer = developer;
        this.harga = harga;
        this.deskripsi = deskripsi;
        this.status = GameStatus.PENDING;
    }

    public String getIdGame() {
        return idGame;
    }

    public void setIdGame(String idGame) {
        this.idGame = idGame;
    }

    public String getNamaGame() {
        return namaGame;
    }

    public void setNamaGame(String namaGame) {
        if(namaGame != null && !namaGame.trim().isEmpty()){
            this.namaGame = namaGame;
        }
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Developer getDeveloper() {
        return developer;
    }

    public void setDeveloper(Developer developer) {
        this.developer = developer;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }
    
    /** Harga dasar sebelum diskon; hanya bisa diakses subclass (FreeGame/GamePremium). */
    protected double getHargaDasar(){
        return harga;
    }
    
    /** Harga final game yang dibayar pembeli; wajib diimplementasikan tiap subclass. */
    public abstract double getHarga();
    
    public GameStatus getStatus() {
        return status;
    }
    
    public void tampilkanDetail() {
        System.out.println("ID Game   : " + idGame);
        System.out.println("Nama      : " + namaGame);
        System.out.println("Genre     : " + genre);
        System.out.println("Developer : " + developer.getNamaPengguna());
        System.out.println("Harga     : Rp" + getHarga());
        System.out.println("Deskripsi : " + deskripsi);
    }

    /** Mengubah status review game (PENDING, APPROVED, atau REJECTED). */
    public void setStatus(GameStatus status) {
        this.status = status;
    }
    
}
