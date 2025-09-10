package orderValidationModule;

public class InvalidCouponException extends RuntimeException {
    public InvalidCouponException(String message) {
      super(message);
    }
}
