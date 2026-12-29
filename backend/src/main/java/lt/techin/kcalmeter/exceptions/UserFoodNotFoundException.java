package lt.techin.kcalmeter.exceptions;

public class UserFoodNotFoundException extends RuntimeException {
    public UserFoodNotFoundException(String message) {
        super(message);
    }
}
