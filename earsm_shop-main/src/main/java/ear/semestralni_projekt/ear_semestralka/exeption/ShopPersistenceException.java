package ear.semestralni_projekt.ear_semestralka.exeption;

public class ShopPersistenceException extends ShopException {
    public ShopPersistenceException() {
        super();
    }

    public ShopPersistenceException(String message) {
        super(message);
    }

    public ShopPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

    public ShopPersistenceException(Throwable cause) {
        super(cause);
    }
}
