package unicam.hackHub.repositories;

import java.util.Optional;
import unicam.hackHub.entities.hackathon.Valutazione;

public interface ValutazioneRepository {

    <S extends Valutazione> S save(S valutazione);

    Optional<Valutazione> findBySottomissioneId(String sottomissioneId);
}
