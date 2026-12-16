package unicam.hackHub.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import unicam.hackHub.entities.hackathon.StatoHackathon;
import unicam.hackHub.entities.hackathon.Sottomissione;
import unicam.hackHub.entities.hackathon.Valutazione;
import unicam.hackHub.entities.staff.Giudice;
import unicam.hackHub.repositories.SottomissioneRepository;
import unicam.hackHub.repositories.ValutazioneRepository;

@Service
public class ValutazioneService {

    private final ValutazioneRepository valutazioneRepository;
    private final SottomissioneRepository sottomissioneRepository;

    public ValutazioneService(
            ValutazioneRepository valutazioneRepository,
            SottomissioneRepository sottomissioneRepository) {
        this.valutazioneRepository = valutazioneRepository;
        this.sottomissioneRepository = sottomissioneRepository;
    }

    @Transactional
    public Valutazione valutaSottomissione(
            String sottomissioneId, String emailGiudice,
            double punteggio, String giudizio) {
        Sottomissione sottomissione = sottomissioneRepository.findById(sottomissioneId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sottomissione non trovata."));

        if (sottomissione.getHackathon().getStato().getTipo()
                != StatoHackathon.IN_VALUTAZIONE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La sottomissione può essere valutata solo durante la fase di valutazione.");
        }

        Giudice giudiceAssegnato = sottomissione.getHackathon().getGiudice();
        if (giudiceAssegnato == null
                || !giudiceAssegnato.getEmail().equalsIgnoreCase(emailGiudice)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo il giudice assegnato all'hackathon può valutare la sottomissione.");
        }

        if (valutazioneRepository.findBySottomissioneId(sottomissioneId).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La sottomissione è già stata valutata.");
        }

        try {
            return valutazioneRepository.save(
                    new Valutazione(punteggio, giudizio, sottomissione, giudiceAssegnato));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @Transactional
    public Valutazione modificaValutazione(
            String sottomissioneId, String emailGiudice,
            double punteggio, String giudizio) {
        Sottomissione sottomissione = sottomissioneRepository.findById(sottomissioneId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sottomissione non trovata."));

        Giudice giudiceAssegnato = sottomissione.getHackathon().getGiudice();
        if (giudiceAssegnato == null
                || !giudiceAssegnato.getEmail().equalsIgnoreCase(emailGiudice)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo il giudice assegnato all'hackathon può modificare la valutazione.");
        }

        Valutazione valutazione = valutazioneRepository.findBySottomissioneId(sottomissioneId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La valutazione della sottomissione non esiste."));

        try {
            valutazione.modifica(punteggio, giudizio);
            return valutazioneRepository.save(valutazione);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }
}
