package ec.edu.ups.gestioneducativa.common.exception;

public class DatabaseUnavailableException extends RuntimeException {
    public DatabaseUnavailableException() { super("Database unavailable"); }
    public DatabaseUnavailableException(Throwable cause) { super("Database unavailable", cause); }
}
