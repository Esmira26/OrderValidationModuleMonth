package orderValidationModule;

public class Order {
    Product product;
    int quantity;
    String couponCode;

    public Order(Product product, int quantity, String couponCode) {
        this.product = product;
        this.quantity = quantity;
        this.couponCode = couponCode;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

}
