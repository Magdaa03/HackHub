package unicam.hackHub.repositories;

import unicam.hackHub.entities.hackathon.Segnalazione;

public interface SegnalazioneRepository {

    <S extends Segnalazione> S save(S segnalazione);
}
