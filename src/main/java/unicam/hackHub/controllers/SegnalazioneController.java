package unicam.hackHub.controllers;

import java.util.Date;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import unicam.hackHub.entities.hackathon.Segnalazione;
import unicam.hackHub.services.SegnalazioneService;

@RestController
@RequestMapping("/api/hackathon/{hackathonId}/segnalazioni")
public class SegnalazioneController {

    private final SegnalazioneService segnalazioneService;

    public SegnalazioneController(SegnalazioneService segnalazioneService) {
        this.segnalazioneService = segnalazioneService;
    }

    @GetMapping
    public List<SegnalazioneResponse> richiediSegnalazioni(
            @PathVariable("hackathonId") String hackathonId,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        return segnalazioneService
                .visualizzaSegnalazioni(
                        hackathonId, utenteAutenticato.getUsername())
                .stream()
                .map(SegnalazioneResponse::from)
                .toList();
    }

    public record SegnalazioneResponse(
            String id,
            Date data,
            String descrizione,
            String teamId,
            String mentoreId) {

        private static SegnalazioneResponse from(Segnalazione segnalazione) {
            return new SegnalazioneResponse(
                    segnalazione.getId(),
                    segnalazione.getData(),
                    segnalazione.getDescrizione(),
                    segnalazione.getIscrizione().getTeam().getId(),
                    segnalazione.getMentore().getId());
        }
    }
}