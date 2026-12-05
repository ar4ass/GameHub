package gameHub;

import gameHub.model.*;
import gameHub.service.*;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("================================");
        System.out.println("       GAMEHUB MODEL TEST");
        System.out.println("================================");

        // =================================
        // 1. MEMBUAT USER
        // =================================

        Admin admin = new Admin(
            "ADM001",
            "rasya_admin",
            "admin@gamehub.com",
            "admin123"
        );

        Customer customer = new Customer(
            "CUS001",
            "rasya_customer",
            "customer@email.com",
            "cus123"
        );

        Developer developer = new Developer(
            "DEV001",
            "rasya_dev",
            "developer@email.com",
            "dev123",
            "Rasya Studio"
        );

        System.out.println("\n[1] USER BERHASIL DIBUAT");

        admin.tampilkanProfil();
        customer.tampilkanProfil();
        developer.tampilkanProfil();

        // =================================
        // 2. MEMBUAT GAME
        // =================================

        Game game1 = new GamePremium(
            "GAME001",
            "Adventure World",
            "Adventure",
            developer,
            100000,
            "Game petualangan",
            20
        );

        Game game2 = new FreeGame(
            "GAME002",
            "Space Battle",
            "Action",
            developer,
            "Game perang luar angkasa"
        );

        System.out.println("\n[2] GAME BERHASIL DIBUAT");

        game1.tampilkanDetail();
        game2.tampilkanDetail();

        // =================================
        // 3. VERIFIKASI GAME
        // =================================

        game1.setStatus(GameStatus.APPROVED);
        game2.setStatus(GameStatus.APPROVED);

        System.out.println("\n[3] STATUS GAME");

        System.out.println(
            game1.getNamaGame() + " : " + game1.getStatus()
        );

        System.out.println(
            game2.getNamaGame() + " : " + game2.getStatus()
        );

        // =================================
        // 4. TOP UP SALDO
        // =================================

        System.out.println("\n[4] TOP UP SALDO");

        customer.topUp(200000);

        // =================================
        // 5. TESTING CART
        // =================================

        System.out.println("\n[5] TESTING CART");

        Cart cart = customer.getCart();

        cart.tambahGame(game1);
        cart.tambahGame(game2);

        cart.tampilkanCart();

        System.out.println(
            "Jumlah Item: " + cart.getJumlahItem()
        );

        System.out.println(
            "Total Cart: Rp" + cart.hitungTotal()
        );

        // =================================
        // 6. TESTING TRANSACTION
        // =================================

        System.out.println("\n[6] MEMBUAT TRANSAKSI");

        Transaction transaksi = new Transaction(
            "TRX001",
            customer,
            cart
        );

        transaksi.tampilkanDetail();

        // =================================
        // 7. TESTING PAYMENT
        // =================================

        System.out.println("\n[7] MEMBUAT PAYMENT");

        Payment payment = new Payment(
            "PAY001",
            transaksi
        );

        payment.tampilkanDetail();

        // =================================
        // 8. PROSES PEMBAYARAN
        // =================================

        System.out.println("\n[8] PROSES PEMBAYARAN");

        double total = transaksi.getTotalHarga();

        if (customer.kurangiSaldo(total)) {

            payment.setStatus(PaymentStatus.SUCCESS);

            transaksi.setStatus(TransactionStatus.PAID);

            System.out.println("Pembayaran berhasil!");

            // Masukkan game ke Library
            for (TransactionItem item :
                    transaksi.getDaftarItem()) {

                customer.tambahKeLibrary(item.getGame());
            }

            // Kosongkan Cart
            cart.kosongkanCart();

        } else {

            payment.setStatus(PaymentStatus.FAILED);

            transaksi.setStatus(TransactionStatus.CANCELLED);

            System.out.println("Pembayaran gagal!");
        }

        // =================================
        // 9. HASIL TRANSAKSI
        // =================================

        System.out.println("\n[9] HASIL TRANSAKSI");

        transaksi.tampilkanDetail();
        payment.tampilkanDetail();

        // =================================
        // 10. HASIL SALDO
        // =================================

        System.out.println("\n[10] SALDO CUSTOMER");

        System.out.println(
            "Saldo Akhir: Rp" + customer.getSaldo()
        );

        // =================================
        // 11. HASIL LIBRARY
        // =================================

        System.out.println("\n[11] LIBRARY CUSTOMER");

        customer.lihatLibrary();

        // =================================
        // 12. HASIL CART
        // =================================

        System.out.println("\n[12] CART SETELAH CHECKOUT");

        cart.tampilkanCart();

        System.out.println("\n================================");
        System.out.println("       TEST SELESAI");
        System.out.println("================================");

        input.close();
    }
}
