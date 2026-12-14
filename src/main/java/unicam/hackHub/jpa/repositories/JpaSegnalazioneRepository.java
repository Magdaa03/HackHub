package unicam.hackHub.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import unicam.hackHub.entities.hackathon.Segnalazione;
import unicam.hackHub.repositories.SegnalazioneRepository;

@Repository
public interface JpaSegnalazioneRepository
        extends JpaRepository<Segnalazione, String>, SegnalazioneRepository {
}
