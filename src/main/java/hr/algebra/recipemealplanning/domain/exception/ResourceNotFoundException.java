package hr.algebra.recipemealplanning.domain.exception;

/**
 * A requested entity does not exist. Extends {@link IllegalArgumentException} so the web controllers that
 * already translate that exception into a form error keep working unchanged.
 */
public class ResourceNotFoundException extends IllegalArgumentException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
