package unicam.hackHub.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;
import unicam.hackHub.entities.hackathon.Hackathon;
import unicam.hackHub.repositories.HackathonRepository;

@Repository
public interface JpaHackathonRepository
        extends JpaRepository<Hackathon, String>, HackathonRepository {

    @Override
    @Query("select h from Hackathon h where h.dataInizio <= :dataOdierna")
    List<Hackathon> trovaHackathonConDataInizio(
            @Param("dataOdierna") Date dataOdierna);

    @Override
    @Query("select h from Hackathon h where h.scadenzaIscrizioni < :dataOdierna")
    List<Hackathon> trovaHackathonConScadenza(
            @Param("dataOdierna") Date dataOdierna);
}
