package unicam.hackHub.services;

import java.util.Date;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import unicam.hackHub.entities.hackathon.Hackathon;
import unicam.hackHub.entities.hackathon.Iscrizione;
import unicam.hackHub.entities.hackathon.Segnalazione;
import unicam.hackHub.entities.hackathon.Sottomissione;
import unicam.hackHub.entities.hackathon.StatoPartecipazione;
import unicam.hackHub.entities.team.Team;
import unicam.hackHub.repositories.IscrizioneRepository;
import unicam.hackHub.repositories.SottomissioneRepository;
import unicam.hackHub.repositories.ValutazioneRepository;
import unicam.hackHub.factory.HackathonBuilder;
import unicam.hackHub.repositories.HackathonRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import unicam.hackHub.entities.hackathon.StatoHackathon;
import unicam.hackHub.state.StatoInCorso;
import unicam.hackHub.entities.staff.ProfiloStaff;
import unicam.hackHub.entities.staff.Giudice;
import unicam.hackHub.entities.staff.Mentore;
import unicam.hackHub.entities.staff.Organizzatore;
import unicam.hackHub.repositories.ProfiloStaffRepository;
import unicam.hackHub.repositories.SegnalazioneRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class HackathonService {

    private final HackathonRepository hackathonRepository;
    private final ProfiloStaffRepository profiloStaffRepository;
    private final IscrizioneRepository iscrizioneRepository;
    private final SottomissioneRepository sottomissioneRepository;
    private final ValutazioneRepository valutazioneRepository;
    private final SegnalazioneRepository segnalazioneRepository;
    private final ISistemaPagamento sistemaPagamento;

    public HackathonService(
            HackathonRepository hackathonRepository,
            ProfiloStaffRepository profiloStaffRepository,
            IscrizioneRepository iscrizioneRepository,
            SottomissioneRepository sottomissioneRepository,
            ValutazioneRepository valutazioneRepository,
            SegnalazioneRepository segnalazioneRepository,
            ISistemaPagamento sistemaPagamento) {
        this.hackathonRepository = hackathonRepository;
        this.profiloStaffRepository = profiloStaffRepository;
        this.iscrizioneRepository = iscrizioneRepository;
        this.sottomissioneRepository = sottomissioneRepository;
        this.valutazioneRepository = valutazioneRepository;
        this.segnalazioneRepository = segnalazioneRepository;
        this.sistemaPagamento = sistemaPagamento;
    }

    @Transactional
    public Hackathon creaHackathon(
            String emailOrganizzatore,
            String giudiceId,
            List<String> mentoriIds,
            String nome,
            String regolamento,
            Date scadenzaIscrizioni,
            Date dataInizio,
            Date dataFine,
            String luogo,
            double premio,
            int maxTeamSize) {

        if (mentoriIds == null || mentoriIds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "È necessario assegnare almeno un mentore.");
        }

        Organizzatore organizzatore = profiloStaffRepository.findAll().stream()
                .filter(Organizzatore.class::isInstance)
                .map(Organizzatore.class::cast)
                .filter(profilo -> profilo.getEmail().equalsIgnoreCase(emailOrganizzatore))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Profilo organizzatore non trovato."));

        ProfiloStaff profiloGiudice = profiloStaffRepository.findById(giudiceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Giudice non trovato."));

        if (!(profiloGiudice instanceof Giudice giudice)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Il profilo selezionato non è un giudice.");
        }

        List<Mentore> mentori = new ArrayList<>();
        for (String mentoreId : mentoriIds) {
            ProfiloStaff profilo = profiloStaffRepository.findById(mentoreId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Mentore non trovato: " + mentoreId));

            if (!(profilo instanceof Mentore mentore)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Il profilo selezionato non è un mentore: " + mentoreId);
            }

            mentori.add(mentore);
        }

        Hackathon hackathon = new HackathonBuilder()
                .nome(nome)
                .regolamento(regolamento)
                .scadenzaIscrizione(scadenzaIscrizioni)
                .dataInizio(dataInizio)
                .dataFine(dataFine)
                .luogo(luogo)
                .premio(premio)
                .maxTeamSize(maxTeamSize)
                .build();

        hackathon.assegnaGiudice(giudice);
        hackathon.assegnaOrganizzatore(organizzatore);

        for (Mentore mentore : mentori) {
            hackathon.aggiungiMentore(mentore);
        }

        return hackathonRepository.save(hackathon);
    }

    @Transactional
    public EsitoAggiuntaMentori aggiungiMentori(
        String idHackathon,
        String emailOrganizzatore,
        List<String> emailMentori) {

        if (emailMentori == null || emailMentori.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                                 "Inserire almeno un indirizzo email.");
        }

        Hackathon hackathon = hackathonRepository
                              .findById(idHackathon)
                              .orElseThrow(() -> new ResponseStatusException
                              (HttpStatus.NOT_FOUND, "Hackathon non trovato."));
 
        if (hackathon.getOrganizzatore() == null || 
           !hackathon.getOrganizzatore()
                     .getEmail()
                     .equalsIgnoreCase(emailOrganizzatore)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                         "Solo l'organizzatore di questo hackathon può aggiungere mentori.");
        }

       StatoHackathon stato = hackathon.getStato().getTipo();
       if (stato != StatoHackathon.IN_ISCRIZIONE && 
           stato != StatoHackathon.IN_CORSO) {
                throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Non è possibile aggiungere mentori in questo stato dell'hackathon.");
        }

       Set<String> emailUniche = new LinkedHashSet<>();
       for (String email : emailMentori) {
           emailUniche.add(email.trim().toLowerCase(Locale.ROOT));
        }

       Map<String, Mentore> mentoriDaAggiungere = new LinkedHashMap<>();
       List<String> emailGiaAssegnate = new ArrayList<>();

       for (String email : emailUniche) {
           ProfiloStaff profilo = profiloStaffRepository
                .findByUtente_EmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException( HttpStatus.NOT_FOUND,
                                      "Account non trovato: " + email));

               if (!(profilo instanceof Mentore mentore)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "L'account non è associato a un profilo mentore: " + email);
            }

            if (mentore.getHackathon() != null
                    && mentore.getHackathon().getId().equals(hackathon.getId())) {
                emailGiaAssegnate.add(email);
                continue;
            }

            if (mentore.getHackathon() != null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Il mentore è già assegnato a un altro hackathon: " + email);
            }

            mentoriDaAggiungere.put(email, mentore);
        }

        if (!emailGiaAssegnate.isEmpty()) {
        return new EsitoAggiuntaMentori(
                true,
                List.copyOf(emailGiaAssegnate),
                List.copyOf(mentoriDaAggiungere.keySet()),
                List.of());
        }

       for (Mentore mentore : mentoriDaAggiungere.values()) {
        hackathon.aggiungiMentore(mentore);
       }

       profiloStaffRepository.saveAll(mentoriDaAggiungere.values());

         return new EsitoAggiuntaMentori(
            false,
            List.of(),
            List.of(),
            List.copyOf(mentoriDaAggiungere.keySet()));
        }

    @Transactional(readOnly = true)
    public List<Giudice> trovaGiudiciDisponibili(
        String idHackathon, String emailOrganizzatore) {

    Hackathon hackathon = hackathonRepository
            .findById(idHackathon)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                  "Hackathon non trovato."));

        if (hackathon.getOrganizzatore() == null||
            !hackathon.getOrganizzatore()
                      .getEmail()
                      .equalsIgnoreCase(emailOrganizzatore)) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                " Solo l'organizzatore dell'hackathon può vedere i giudici disponibili.");
        }

        List<String> giudiciAssegnatiAltrove = hackathonRepository.findAll().stream()
            .filter(altro -> !altro.getId().equals(hackathon.getId()))
            .map(Hackathon::getGiudice)
            .filter(giudice -> giudice != null)
            .map(Giudice::getId)
            .toList();

        return profiloStaffRepository.findAll().stream()
            .filter(Giudice.class::isInstance)
            .map(Giudice.class::cast)
            .filter(giudice -> !giudiciAssegnatiAltrove.contains(giudice.getId()))
            .toList();
        }

    @Transactional
    public Hackathon assegnaGiudice(
        String idHackathon, String emailOrganizzatore, String giudiceId) {

    Hackathon hackathon = hackathonRepository.findById(idHackathon)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Hackathon non trovato."));

    if (hackathon.getOrganizzatore() == null
            || !hackathon.getOrganizzatore().getEmail()
                    .equalsIgnoreCase(emailOrganizzatore)) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Solo l'organizzatore di questo hackathon può assegnare il giudice.");
    }

    ProfiloStaff profilo = profiloStaffRepository.findById(giudiceId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Giudice non trovato."));

    if (!(profilo instanceof Giudice giudice)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Il profilo selezionato non è un giudice.");
    }

    boolean assegnatoAdAltroHackathon = hackathonRepository.findAll().stream()
            .filter(altro -> !altro.getId().equals(hackathon.getId()))
            .map(Hackathon::getGiudice)
            .filter(giudiceAssegnato -> giudiceAssegnato != null)
            .anyMatch(giudiceAssegnato ->
                    giudiceAssegnato.getId().equals(giudice.getId()));

    if (assegnatoAdAltroHackathon) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Il giudice è già assegnato a un altro hackathon.");
    }

    hackathon.assegnaGiudice(giudice);
    return hackathonRepository.save(hackathon);
    }

    @Transactional
    public Hackathon avviaHackathon(String idHackathon, String emailOrganizzatore) {
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hackathon non trovato."));

        if (hackathon.getOrganizzatore() == null
                || !hackathon.getOrganizzatore().getEmail()
                        .equalsIgnoreCase(emailOrganizzatore)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Solo l'organizzatore dell'hackathon può avviarlo.");
        }

        if (hackathon.getStato().getTipo() != StatoHackathon.IN_ISCRIZIONE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "L'hackathon non è in stato di iscrizione.");
        }

        LocalDate oggi = LocalDate.now();
        LocalDate inizio = hackathon.getDataInizio().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate fine = hackathon.getDataFine().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();

        if (oggi.isBefore(inizio) || oggi.isAfter(fine)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "L'hackathon può essere avviato solo tra la data di inizio e quella di fine.");
        }

        hackathon.cambiaStato(new StatoInCorso());
        return hackathonRepository.save(hackathon);
    }

    @Transactional(readOnly = true)
    public List<Team> trovaTeamPartecipanti(
            String idHackathon, String emailOrganizzatore) {
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hackathon non trovato."));

        boolean organizzatore = hackathon.getOrganizzatore() != null
                && hackathon.getOrganizzatore().getEmail()
                        .equalsIgnoreCase(emailOrganizzatore);
        boolean mentoreAssegnato = hackathon.getMentori().stream()
                .anyMatch(mentore -> mentore.getEmail().equalsIgnoreCase(emailOrganizzatore));

        if (!organizzatore && !mentoreAssegnato) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo l'organizzatore o un mentore assegnato può visualizzare i team.");
        }

        return iscrizioneRepository.findByHackathonId(idHackathon).stream()
                .filter(iscrizione -> iscrizione.getStato() == StatoPartecipazione.ATTIVA)
                .map(Iscrizione::getTeam)
                .toList();
    }

    @Transactional
    public Iscrizione squalificaTeam(
            String idHackathon, String idTeam, String motivo, String emailOrganizzatore) {
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hackathon non trovato."));

        verificaOrganizzatore(hackathon, emailOrganizzatore);

        Iscrizione iscrizione = iscrizioneRepository.findByHackathonId(idHackathon).stream()
                .filter(elemento -> elemento.getTeam().getId().equals(idTeam))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Il team non è iscritto a questo hackathon."));

        try {
            iscrizione.squalifica(motivo);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }

        return iscrizioneRepository.save(iscrizione);
    }

    @Transactional
    public Segnalazione segnalaTeam(
            String idHackathon, String idTeam, String motivo, String emailMentore) {
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hackathon non trovato."));

        ProfiloStaff profilo = profiloStaffRepository.findByUtente_EmailIgnoreCase(emailMentore)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Profilo mentore non trovato."));

        if (!(profilo instanceof Mentore mentore)
                || mentore.getHackathon() == null
                || !mentore.getHackathon().getId().equals(idHackathon)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo un mentore assegnato all'hackathon può segnalare un team.");
        }

        Iscrizione iscrizione = iscrizioneRepository.findByHackathonId(idHackathon).stream()
                .filter(elemento -> elemento.getTeam().getId().equals(idTeam))
                .filter(elemento -> elemento.getStato() == StatoPartecipazione.ATTIVA)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Il team non risulta attivo in questo hackathon."));

        try {
            return segnalazioneRepository.save(
                    new Segnalazione(iscrizione, mentore, motivo));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public EsitoPagamento erogaPremio(
            String idHackathon, String emailOrganizzatore) {
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hackathon non trovato."));

        verificaOrganizzatore(hackathon, emailOrganizzatore);

        if (hackathon.getTeamVincitore() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Prima deve essere proclamato il team vincitore.");
        }

        return sistemaPagamento.erogaPremio(
                hackathon.getTeamVincitore().getId(), hackathon.getPremio());
    }

    @Transactional
    public Hackathon proclamaVincitore(
            String idHackathon, String teamId, String emailOrganizzatore) {
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hackathon non trovato."));

        verificaOrganizzatore(hackathon, emailOrganizzatore);

        if (hackathon.getTeamVincitore() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Il vincitore è già stato proclamato.");
        }

        List<Sottomissione> sottomissioni =
                sottomissioneRepository.findByHackathonId(idHackathon);

        if (sottomissioni.isEmpty()
                || sottomissioni.stream().anyMatch(sottomissione ->
                        valutazioneRepository
                                .findBySottomissioneId(sottomissione.getId())
                                .isEmpty())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Non è possibile proclamare il vincitore prima che tutte le sottomissioni siano state valutate.");
        }

        Team teamVincitore = iscrizioneRepository.findByHackathonId(idHackathon).stream()
                .filter(iscrizione -> iscrizione.getStato() == StatoPartecipazione.ATTIVA)
                .map(Iscrizione::getTeam)
                .filter(team -> team.getId().equals(teamId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Il team selezionato non è iscritto a questo hackathon."));

        hackathon.proclamaVincitore(teamVincitore);
        return hackathonRepository.save(hackathon);
    }

    private void verificaOrganizzatore(
            Hackathon hackathon, String emailOrganizzatore) {
        if (hackathon.getOrganizzatore() == null
                || !hackathon.getOrganizzatore().getEmail()
                        .equalsIgnoreCase(emailOrganizzatore)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo l'organizzatore di questo hackathon può eseguire l'operazione.");
        }
    }

    @Transactional(readOnly = true)
    public Hackathon trovaPerId(String id) {
        return hackathonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hackathon non trovato."));
    }

    @Transactional(readOnly = true)
    public List<Hackathon> trovaTutti() {
        return hackathonRepository.findAll();
    }

    public record EsitoAggiuntaMentori(
        boolean confermaNecessaria,
        List<String> emailGiaAssegnate,
        List<String> emailDaAggiungere,
        List<String> emailAggiunte) {
   }
}
