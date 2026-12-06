package gameHub.model;

/** Game gratis (free to play); harga selalu 0. */
public class FreeGame extends Game {
    public FreeGame(String idGame, String namaGame, String genre, Developer developer, String deskripsi){
        super(idGame,namaGame,genre,developer,0,deskripsi);
    }
    
    /** Game gratis tidak pernah memungut biaya, jadi harga final selalu 0. */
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
