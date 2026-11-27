package airline.ticket.reservation.system.persistence;

import java.util.Optional;

/** Access to the employee_login table. */
public interface AdminRepository {

    Optional<String> findPasswordHash(String employeeId);

    void updatePasswordHash(String employeeId, String passwordHash);
}
