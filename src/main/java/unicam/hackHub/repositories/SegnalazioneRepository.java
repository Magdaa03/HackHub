package unicam.hackHub.repositories;

import unicam.hackHub.entities.hackathon.Segnalazione;
import java.util.List;

public interface SegnalazioneRepository {

    <S extends Segnalazione> S save(S segnalazione);
    List<Segnalazione> findByIscrizione_Hackathon_Id(String hackathonId);
}

