package unicam.hackHub.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import unicam.hackHub.entities.staff.ProfiloStaff;
import java.util.Optional;

public interface ProfiloStaffRepository extends JpaRepository<ProfiloStaff, String> {

    Optional<ProfiloStaff> findByUtente_EmailIgnoreCase(String email);
}
