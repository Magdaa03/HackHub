package unicam.hackHub.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import unicam.hackHub.entities.hackathon.Valutazione;
import unicam.hackHub.repositories.ValutazioneRepository;

@Repository
public interface JpaValutazioneRepository
        extends JpaRepository<Valutazione, String>, ValutazioneRepository {
}
