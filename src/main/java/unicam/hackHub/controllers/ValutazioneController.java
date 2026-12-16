package unicam.hackHub.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import unicam.hackHub.entities.hackathon.Valutazione;
import unicam.hackHub.services.ValutazioneService;

@RestController
@RequestMapping("/api/sottomissioni")
public class ValutazioneController {

    private final ValutazioneService valutazioneService;

    public ValutazioneController(ValutazioneService valutazioneService) {
        this.valutazioneService = valutazioneService;
    }

    @PostMapping("/{sottomissioneId}/valutazione")
    @ResponseStatus(HttpStatus.CREATED)
    public ValutazioneResponse valutaSottomissione(
            @PathVariable String sottomissioneId,
            @Valid @RequestBody ValutazioneRequest request,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        Valutazione valutazione = valutazioneService.valutaSottomissione(
                sottomissioneId,
                utenteAutenticato.getUsername(),
                request.punteggio(),
                request.giudizio());

        return ValutazioneResponse.from(valutazione);
    }

    @PutMapping("/{sottomissioneId}/valutazione")
    public ValutazioneResponse modificaValutazione(
            @PathVariable String sottomissioneId,
            @Valid @RequestBody ValutazioneRequest request,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        Valutazione valutazione = valutazioneService.modificaValutazione(
                sottomissioneId,
                utenteAutenticato.getUsername(),
                request.punteggio(),
                request.giudizio());

        return ValutazioneResponse.from(valutazione);
    }

    public record ValutazioneRequest(
            @DecimalMin("0.0") @DecimalMax("10.0") double punteggio,
            @NotBlank String giudizio) { }

    public record ValutazioneResponse(
            String id, double punteggio, String giudizio,
            String sottomissioneId, String giudiceId) {

        private static ValutazioneResponse from(Valutazione valutazione) {
            return new ValutazioneResponse(
                    valutazione.getId(),
                    valutazione.getPunteggio(),
                    valutazione.getGiudizio(),
                    valutazione.getSottomissione().getId(),
                    valutazione.getGiudice().getId());
        }
    }
}
