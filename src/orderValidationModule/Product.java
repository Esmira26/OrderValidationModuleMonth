package orderValidationModule;

public class Product {
    String name;
    int stock;
    double price;

    public Product(String name, int stock, double price) {
        this.name = name;
        this.stock = stock;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double calculateTotal(int quantity){
        if (quantity <= 0){
            return 0.0;
        }
        return this.getPrice() * quantity;
    }

    public double calculateTotalWithCoupon(int quantity, String couponCode){
        double baseMoney = calculateTotal(quantity);
        double discount = 0.0;

        if (couponCode != null && !couponCode.isEmpty()){
            if (couponCode.equalsIgnoreCase("DISCOUNT10")){
                discount = baseMoney * 0.10;
            }
            else if (couponCode.equalsIgnoreCase("SALE20")) {
                discount = baseMoney * 0.20;
            }
        }
        return baseMoney - discount;
    }

    public String displayName(){
        int startIndex = this.getName().indexOf("> ");
        if (startIndex != -1){
            return this.getName().substring(startIndex + 2);
        }
        return this.getName();
    }

    @Override
    public String toString() {
        return "Product{" +
                "name='" + name + '\'' +
                ", stock=" + stock +
                ", price=" + price +
                '}';
    }
}
