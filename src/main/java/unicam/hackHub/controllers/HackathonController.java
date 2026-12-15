package unicam.hackHub.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Date;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import unicam.hackHub.entities.hackathon.Hackathon;
import unicam.hackHub.entities.hackathon.Iscrizione;
import unicam.hackHub.entities.hackathon.Segnalazione;
import unicam.hackHub.services.EsitoPagamento;
import unicam.hackHub.services.HackathonService;


@RestController
@RequestMapping("/api/hackathon")
public class HackathonController {

    private final HackathonService hackathonService;

    public HackathonController(HackathonService hackathonService) {
        this.hackathonService = hackathonService;
    }

    @GetMapping
    public List<HackathonResponse> visualizzaHackathon() {
        return hackathonService.trovaTutti().stream()
                .map(HackathonResponse::from)
                .toList();
    }

    @GetMapping("/{hackathonId}")
    public HackathonResponse visualizzaDettagli(@PathVariable String hackathonId) {
        return HackathonResponse.from(hackathonService.trovaPerId(hackathonId));
    }

    @GetMapping("/{hackathonId}/team-partecipanti")
    public List<TeamPartecipanteResponse> visualizzaTeamPartecipanti(
            @PathVariable String hackathonId,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        return hackathonService
                .trovaTeamPartecipanti(
                        hackathonId, utenteAutenticato.getUsername())
                .stream()
                .map(team -> new TeamPartecipanteResponse(
                        team.getId(), team.getNome()))
                .toList();
    }

    @PutMapping("/{hackathonId}/vincitore")
    public HackathonResponse proclamaVincitore(
            @PathVariable String hackathonId,
            @Valid @RequestBody ProclamaVincitoreRequest request,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        return HackathonResponse.from(
                hackathonService.proclamaVincitore(
                        hackathonId,
                        request.teamId(),
                        utenteAutenticato.getUsername()));
    }

    @PutMapping("/{hackathonId}/teams/{teamId}/squalifica")
    public SqualificaTeamResponse squalificaTeam(
            @PathVariable String hackathonId,
            @PathVariable String teamId,
            @Valid @RequestBody SqualificaTeamRequest request,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        Iscrizione iscrizione = hackathonService.squalificaTeam(
                hackathonId, teamId, request.motivo(), utenteAutenticato.getUsername());
        return new SqualificaTeamResponse(
                iscrizione.getId(),
                iscrizione.getTeam().getId(),
                iscrizione.getStato().name(),
                iscrizione.getMotivazioneSqualifica());
    }

    @PostMapping("/{hackathonId}/teams/{teamId}/segnalazioni")
    @ResponseStatus(HttpStatus.CREATED)
    public SegnalazioneResponse segnalaTeam(
            @PathVariable String hackathonId,
            @PathVariable String teamId,
            @Valid @RequestBody SegnalaTeamRequest request,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        Segnalazione segnalazione = hackathonService.segnalaTeam(
                hackathonId, teamId, request.motivo(), utenteAutenticato.getUsername());
        return new SegnalazioneResponse(
                segnalazione.getId(),
                segnalazione.getData(),
                segnalazione.getDescrizione(),
                segnalazione.getIscrizione().getTeam().getId(),
                segnalazione.getMentore().getId());
    }

    @PostMapping("/{hackathonId}/premio")
    public EsitoPagamento erogaPremio(
            @PathVariable String hackathonId,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        return hackathonService.erogaPremio(
                hackathonId, utenteAutenticato.getUsername());
    }

    @GetMapping("/{hackathonId}/giudici-disponibili")
    public List<GiudiceResponse> visualizzaGiudiciDisponibili(
        @PathVariable String hackathonId,
        @AuthenticationPrincipal UserDetails utenteAutenticato) {
    return hackathonService
            .trovaGiudiciDisponibili(hackathonId, utenteAutenticato.getUsername())
            .stream()
            .map(giudice -> new GiudiceResponse(
                    giudice.getId(), giudice.getNome(), giudice.getEmail()))
            .toList();
    }

    @PutMapping("/{hackathonId}/giudice")
    public HackathonResponse assegnaGiudice(
        @PathVariable String hackathonId,
        @Valid @RequestBody AssegnaGiudiceRequest request,
        @AuthenticationPrincipal UserDetails utenteAutenticato) {
    return HackathonResponse.from(
            hackathonService.assegnaGiudice(
                    hackathonId,
                    utenteAutenticato.getUsername(),
                    request.giudiceId()));
    }
    
    public record HackathonResponse(
            String id,
            String nome,
            String regolamento,
            Date scadenzaIscrizioni,
            Date dataInizio,
            Date dataFine,
            String luogo,
            double premio,
            int maxTeamSize,
            String stato,
            String teamVincitoreId) {

        private static HackathonResponse from(Hackathon hackathon) {
            return new HackathonResponse(
                    hackathon.getId(),
                    hackathon.getNome(),
                    hackathon.getRegolamento(),
                    hackathon.getScadenzaIscrizioni(),
                    hackathon.getDataInizio(),
                    hackathon.getDataFine(),
                    hackathon.getLuogo(),
                    hackathon.getPremio(),
                    hackathon.getMaxTeamSize(),
                    hackathon.getStato().getTipo().name(),
                    hackathon.getTeamVincitore() == null
                            ? null : hackathon.getTeamVincitore().getId());
        }

    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HackathonResponse creaHackathon(
            @RequestBody CreaHackathonRequest request,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        var hackathon = hackathonService.creaHackathon(
                utenteAutenticato.getUsername(),
                request.giudiceId(),
                request.mentoriIds(),
                request.nome(),
                request.regolamento(),
                request.scadenzaIscrizioni(),
                request.dataInizio(),
                request.dataFine(),
                request.luogo(),
                request.premio(),
                request.maxTeamSize());

        return HackathonResponse.from(hackathon);
    }

    @PostMapping("/{hackathonId}/mentori")
    public AggiungiMentoriResponse aggiungiMentori(
        @PathVariable String hackathonId,
        @Valid @RequestBody AggiungiMentoriRequest request,
        @AuthenticationPrincipal UserDetails utenteAutenticato) {

    var esito = hackathonService.aggiungiMentori(
            hackathonId,
            utenteAutenticato.getUsername(),
            request.emailMentori());

    return new AggiungiMentoriResponse(
            esito.confermaNecessaria(),
            esito.emailGiaAssegnate(),
            esito.emailDaAggiungere(),
            esito.emailAggiunte());
    }

    @PutMapping("/{hackathonId}/avvio")
    public HackathonResponse avviaHackathon(
            @PathVariable String hackathonId,
            @AuthenticationPrincipal UserDetails utenteAutenticato) {
        return HackathonResponse.from(
                hackathonService.avviaHackathon(hackathonId, utenteAutenticato.getUsername()));
    }

    public record AggiungiMentoriRequest(
        @NotEmpty List<@NotBlank @Email String> emailMentori) {
    }

    public record AggiungiMentoriResponse(
        boolean confermaNecessaria,
        List<String> emailGiaAssegnate,
        List<String> emailDaAggiungere,
        List<String> emailAggiunte) {
    }

    public record AssegnaGiudiceRequest(@NotBlank String giudiceId) { }

    public record ProclamaVincitoreRequest(@NotBlank String teamId) { }

    public record SqualificaTeamRequest(@NotBlank String motivo) { }

    public record SegnalaTeamRequest(@NotBlank String motivo) { }

    public record SqualificaTeamResponse(
            String iscrizioneId, String teamId, String stato, String motivazione) { }

    public record SegnalazioneResponse(
            String id, Date data, String descrizione, String teamId, String mentoreId) { }

    public record TeamPartecipanteResponse(String id, String nome) { }

    public record GiudiceResponse(String id, String nome, String email) { }

    public record CreaHackathonRequest(
            String giudiceId,
            List<String> mentoriIds,
            String nome,
            String regolamento,
            Date dataInizio,
            Date dataFine,
            Date scadenzaIscrizioni,
            String luogo,
            double premio,
            int maxTeamSize) { }
}
