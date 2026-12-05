package gameHub.service;

import gameHub.model.User;
import gameHub.model.Customer;
import gameHub.model.Developer;
import java.util.ArrayList;

public class AuthService {
    private ArrayList<User> daftarUser;
    
    public AuthService(){
        daftarUser = new ArrayList<>();
    }
    
    public void tambahUser(User user){
        daftarUser.add(user);
    }
    
    public User login(String username, String password){
        for(User user : daftarUser){
            if(user.getUsername().equals(username) && user.verifikasiPassword(password)){
                return user;
            }
        }
        return null;
    }
    
    
    public boolean usernameSudahdiGunakan(String username) {
        for (User user : daftarUser) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }

        return false;
    }
    
    public boolean emailSudahDigunakan(String email) {

    for (User user : daftarUser) {
        if (user.getEmail().equalsIgnoreCase(email)) {
            return true;
        }
    }

    return false;
    }
    
    public boolean registerCustomer(String id, String username, String email, String password){
        if(usernameSudahdiGunakan(username) || emailSudahDigunakan(email)){
            return false;
        }
        
        Customer customer = new Customer(id, username, email, password);
        
        daftarUser.add(customer);
        return true;
    }
    
    public boolean registerDeveloper(String id, String username, String email, String password, String namaStudio){
        if(usernameSudahdiGunakan(username) || emailSudahDigunakan(email)){
            return false;
        }
        
        Developer developer = new Developer(id, username, email, password, namaStudio);
        
        daftarUser.add(developer);
        return true;
    }
}
