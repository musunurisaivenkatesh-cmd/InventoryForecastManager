
public class InsufficientDataException extends Exception {
    
    public InsufficientDataException(String message) {
        super(message);
    }
    
    public InsufficientDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
