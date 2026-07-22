package ear.semestralni_projekt.ear_semestralka.exeption;

public class ShopException extends RuntimeException {

    public ShopException() {
    }

    public ShopException(String message) {
        super(message);
    }

    public ShopException(String message, Throwable cause) {
        super(message, cause);
    }

    public ShopException(Throwable cause) {
        super(cause);
    }
}
