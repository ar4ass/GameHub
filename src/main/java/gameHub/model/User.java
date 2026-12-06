package gameHub.model;

public abstract class User {

    private String idUser;
    private String username;
    private String email;
    private String password;
    private double saldo;

    public User(String idUser, String username, String email, String password) {

        this.idUser = idUser;
        this.username = username;
        this.email = email;
        this.password = password;
        this.saldo = 0;
    }

    public String getIdUser() {
        return idUser;
    }

    /** Mengembalikan nama pengguna (username) akun. */
    public String getNamaPengguna() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setNamaPengguna(String username) {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username;
        }
    }

    public void setEmail(String email) {
        if (email != null && email.contains("@")) {
            this.email = email;
        }
    }

    /** Memeriksa apakah kata sandi yang dimasukkan cocok dengan akun ini. */
    public boolean periksaKataSandi(String password) {
        return this.password.equals(password);
    }

    /** Menambah saldo pengguna (dipakai untuk top up). */
    public void tambahSaldo(double jumlah) {

        if (jumlah > 0) {
            saldo += jumlah;

            System.out.println("\nTop up berhasil!");
            System.out.println("Saldo sekarang: Rp" + saldo);

        } else {
            System.out.println("Jumlah top up tidak valid!");
        }
    }
    
    
    public boolean kurangiSaldo(double jumlah) {

        if (jumlah <= 0) {
            System.out.println("Jumlah pembayaran tidak valid!");
            return false;
        }

        if (saldo < jumlah) {
            System.out.println("Saldo tidak mencukupi!");
            return false;
        }

        saldo -= jumlah;

        System.out.println("Pembayaran berhasil!");
        System.out.println("Sisa saldo: Rp" + saldo);

        return true;
    }


    public void tampilkanProfil() {

        System.out.println("ID User  : " + idUser);
        System.out.println("Username : " + username);
        System.out.println("Email    : " + email);
        System.out.println("Saldo    : Rp" + saldo);
    }
    
    public abstract void tampilkanMenu();
    
}
