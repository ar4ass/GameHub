package gameHub.model;

/** Game berbayar yang mendukung diskon 0-100% di atas harga dasar. */
public class GamePremium extends Game{
    private double diskon;
    
    public GamePremium(String idGame, String namaGame, String genre, Developer developer, double harga, String deskripsi, double diskon){
        super(idGame,namaGame,genre,developer,harga,deskripsi);
        this.diskon = diskon;   
    }
    
    public double getDiskon() {
        return diskon;
    }
    
    /** Menetapkan diskon hanya jika nilainya wajar (0-100%). */
    public void setDiskon(double diskon) {
        if (diskon >= 0 && diskon <= 100) {
            this.diskon = diskon;
        }
    }
    
    /** Harga final = harga dasar dikurangi diskon, misalnya 100.000 dengan diskon 20% menjadi 80.000. */
    @Override
    public double getHarga(){
        return getHargaDasar() * (1 - diskon / 100);
    }
    
    @Override
    public void tampilkanDetail(){
        super.tampilkanDetail();
        System.out.println("Diskon : " + diskon + "%");
    }
}
