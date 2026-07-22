package ear.semestralni_projekt.ear_semestralka.exeption;

public class ShopNotFoundException extends ShopException {
    public ShopNotFoundException(String message) {
        super(message);
    }

    public ShopNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ShopNotFoundException create(String resourceName, Object identifier) {
        return new ShopNotFoundException(resourceName + " identified by " + identifier + " not found.");
    }
}
