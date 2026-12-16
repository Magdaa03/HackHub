package unicam.hackHub.services;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import unicam.hackHub.entities.hackathon.Hackathon;
import unicam.hackHub.entities.hackathon.Segnalazione;
import unicam.hackHub.repositories.HackathonRepository;
import unicam.hackHub.repositories.SegnalazioneRepository;

@Service
public class SegnalazioneService {

    private final SegnalazioneRepository segnalazioneRepository;
    private final HackathonRepository hackathonRepository;

    public SegnalazioneService(
            SegnalazioneRepository segnalazioneRepository,
            HackathonRepository hackathonRepository) {
        this.segnalazioneRepository = segnalazioneRepository;
        this.hackathonRepository = hackathonRepository;
    }

    @Transactional(readOnly = true)
    public List<Segnalazione> visualizzaSegnalazioni(
            String hackathonId, String emailOrganizzatore) {
        Hackathon hackathon = hackathonRepository.findById(hackathonId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hackathon non trovato."));

        if (hackathon.getOrganizzatore() == null
                || !hackathon.getOrganizzatore().getEmail()
                .equalsIgnoreCase(emailOrganizzatore)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo l'organizzatore dell'hackathon può visualizzare le segnalazioni.");
        }

        return segnalazioneRepository
                .findByIscrizione_Hackathon_Id(hackathonId);
    }
}