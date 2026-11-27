package airline.ticket.reservation.system.persistence;

/** Unchecked wrapper for database errors, so screens do not have to deal with SQLException. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
