package exception;

import java.sql.SQLException;

/**
 * Exception unchecked untuk membungkus SQLException dari layer DAO,
 * sehingga service dan GUI tidak perlu bergantung pada java.sql.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    /** true jika error disebabkan pelanggaran constraint (UNIQUE / FOREIGN KEY). */
    public boolean isConstraintViolation() {
        Throwable c = getCause();
        while (c != null) {
            if (c instanceof SQLException sql && sql.getSQLState() != null
                    && sql.getSQLState().startsWith("23")) {
                return true;
            }
            c = c.getCause();
        }
        return false;
    }
}
