package orderValidationModule;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class Main {

    public static final Set<String> validCoupons = new HashSet<>(Arrays.asList("DISCOUNT10", "SALE20"));

    public static void validateOrder(Order order) throws InvalidCouponException, InvalidQuantityException, OutOfStockException{
        if (order.quantity <= 0){
            throw new InvalidQuantityException("❌ Miqdar düzgün deyil! 0 və ya mənfi ola bilməz.");
        }
        if (order.product.stock < order.quantity) {
            throw new OutOfStockException("❌ Məhsul '" + order.product.displayName() + "' anbarda kifayət qədər yoxdur! (Qalıb: " + order.product.stock + " ədəd)");
        }
        if (order.couponCode != null && !order.couponCode.isEmpty() && !validCoupons.contains(order.couponCode)){
            throw new InvalidCouponException("❌ Kupon kodu etibarsızdır: " + order.couponCode);
        }
    }

    public static void main(String[] args) throws IOException {

        File orderFile = new File("orders.csv");
        orderFile.delete();

        try {
            if (orderFile.createNewFile()){
                System.out.println("Orders.csv faylı yaradıldı.");
            } else {
                System.out.println("Orders.csv faylı artıq mövcuddur. Yeni sifarişlər əlavə olunacaq.");
            }
        }
        catch (IOException e){
            System.out.println(e.getMessage());
        }

        Scanner scanner = new Scanner(System.in);
        ArrayList<Product> products = new ArrayList<>();
        products.add(new Product("1 -> iPhone 14 128 GB Blue",12,1449.99));
        products.add(new Product("2 -> Samsung Galaxy A26 (SM-A266B) 8/256 GB Black",8,629.99));
        products.add(new Product("3 -> Xiaomi Redmi Note 14 6/128 GB Midnight Black",5,429.99));
        products.add(new Product("4 -> iPhone 16 Pro 256 GB Natural Titanium",7,2929.99));
        products.add(new Product("5 -> Poco X7 Pro 8/256 GB Black",11,799.99));
        products.add(new Product("6 -> OPPO A5 Pro 8/256 GB Mocha Brown",4,499.99));
        products.add(new Product("7 -> Samsung Galaxy S24 (SM-S921B) 8/256 GB Onyx Black",14,1699.99));

        int continueShopping = 1;

        do {
            System.out.println("Mövcud məhsullar \uD83D\uDC47");
            products.forEach(System.out::println);

            Product selected = null;
            int quantity = 0;
            int state = 0;

            while (true) {
                if (state == 0) {
                    System.out.print("\nMəhsul seç (1-" + products.size() + "): ");
                    int choice = scanner.nextInt();
                    if (choice < 1 || choice > products.size()) {
                        System.out.println("❌ Seçim yalnışdır! (1-" + products.size() + ") aralığında olmalıdır.");
                    } else {
                        selected = products.get(choice - 1);
                        if (selected.getStock() == 0){
                            System.out.println("❌ Bu məhsul anbarda bitmişdir! Zəhmət olmasa başqa məhsul seçin.");
                        }
                        else{
                            System.out.println("✅ Seçim edildi, Məhsulun: \nAdı-> " + selected.displayName() + "\nStok sayı -> " + selected.getStock() + " ədəd" + "\nQiyməti -> " + selected.getPrice() + "₼");
                            state = 1;
                        }
                    }
                } else if (state == 1) {
                    System.out.println("Neçə ədəd " + "(" + selected.displayName() + ")" + " almaq istəyirsiniz? ");
                    quantity = scanner.nextInt();

                    Order order = new Order(selected, quantity, null);
                    try {
                        validateOrder(order);
                        state = 2;
                    } catch (InvalidQuantityException | OutOfStockException e) {
                        System.out.println(e.getMessage());
                    }
                }
                else if (state == 2) {
                    System.out.println("Kupon kodu daxil edin (yoxdursa boş buraxın): ");
                    scanner.nextLine();
                    String coupon = scanner.nextLine();

                    System.out.println("(1 -> Sifarişi Təsdiqləyin) / (2 -> Düzəliş Edin)");
                    int confirmChoice = scanner.nextInt();
                    if (confirmChoice == 1){
                        Order order = new Order(selected, quantity, coupon);
                        try {
                            validateOrder(order);
                            System.out.println("✅ Sifariş uğurla qəbul edildi!");
                            selected.setStock(selected.getStock() - quantity);
                            double withoutDiscount = selected.calculateTotal(quantity);
                            double withDiscount = selected.calculateTotalWithCoupon(quantity,coupon);

                            System.out.println("\n--- Sifariş Detalları ---");
                            System.out.println("Məhsul: " + selected.displayName());
                            System.out.println("Alınan Miqdar: " + quantity + " ədəd");
                            System.out.println("Baza Qiyməti: " + selected.getPrice() + "₼");
                            System.out.println("Ümumi Qiymət (endirimsiz): " + withoutDiscount + "₼");

                            if (coupon != null && !coupon.isEmpty() && validCoupons.contains(coupon)){
                                System.out.println("Kupon Kodu: " + coupon);
                                System.out.println("Endirim: " + (withoutDiscount - withDiscount) + "₼");
                                System.out.println("Son Ödəniş (endirimli): " + withDiscount + "₼");
                            }
                            else {
                                System.out.println("Son Ödəniş: " + withDiscount + "₼");
                            }

                            System.out.println("Qalan Stok Sayı: " + selected.getStock() + " ədəd");
                            try(BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(orderFile, true))){
                                String orderData = String.format("\"%s\";%d;%.2f;%.2f;%.2f",
                                        selected.displayName(),
                                        quantity,
                                        selected.getPrice(),
                                        withoutDiscount,
                                        withDiscount
                                );
                                bufferedWriter.write(orderData);
                                bufferedWriter.newLine();
                                System.out.println("Sifariş orders.csv faylına uğurla yazıldı.");
                            }

                            catch (IOException e){
                                System.err.println("Sifarişi fayla yazmaq mümkün olmadı: " + e.getMessage());
                            }
                            break;
                        } catch (InvalidCouponException e) {
                            System.out.println(e.getMessage());
                        }
                    } else if (confirmChoice == 2) {
                        System.out.println("Sifariş ləğv edildi. Yenidən başlayın.");
                        state = 1;
                    }
                }

            }
            System.out.print("\nDavam etmək istəyirsiniz? (1 - Bəli, 0 - Xeyr): ");
            continueShopping = scanner.nextInt();
        }
        while(continueShopping == 1);
        System.out.println("Proqramdan çıxıldı. Sağ olun!");
        scanner.close();
    }
}