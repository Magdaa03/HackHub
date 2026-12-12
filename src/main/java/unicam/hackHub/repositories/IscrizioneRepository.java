package unicam.hackHub.repositories;

import java.util.List;
import unicam.hackHub.entities.hackathon.Iscrizione;

public interface IscrizioneRepository {

    Iscrizione save(Iscrizione iscrizione);

    boolean existsByTeamIdAndHackathonId(String teamId, String hackathonId);

    List<Iscrizione> findByHackathonId(String hackathonId);
}