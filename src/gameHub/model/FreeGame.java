package gameHub.model;

public class FreeGame extends Game {
    public FreeGame(String idGame, String namaGame, String genre, Developer developer, String deskripsi){
        super(idGame,namaGame,genre,developer,0,deskripsi);
    }
    
    @Override
    public double getHarga(){
        return 0;
    }
    
    @Override
    public void tampilkanDetail(){
        super.tampilkanDetail();
        System.out.println("Tipe : Free to Play");
    }
}
