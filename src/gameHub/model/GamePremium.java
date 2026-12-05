package gameHub.model;

public class GamePremium extends Game{
    private double diskon;
    
    public GamePremium(String idGame, String namaGame, String genre, Developer developer, double harga, String deskripsi, double diskon){
        super(idGame,namaGame,genre,developer,harga,deskripsi);
        this.diskon = diskon;   
    }
    
    public double getdiskon(){
        return diskon;
    }
    
    public void setDiskon(double diskon) {
        if (diskon >= 0 && diskon <= 100) {
            this.diskon = diskon;
        }
    }
    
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
