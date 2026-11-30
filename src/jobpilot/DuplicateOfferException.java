package jobpilot;

public class DuplicateOfferException extends RuntimeException {
    public DuplicateOfferException(String message) {
        super(message);
    }
}
