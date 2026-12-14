package unicam.hackHub.services;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import unicam.hackHub.entities.hackathon.Hackathon;
import unicam.hackHub.entities.hackathon.StatoHackathon;
import unicam.hackHub.repositories.HackathonRepository;
import unicam.hackHub.state.StatoInValutazione;
import unicam.hackHub.state.StatoInCorso;

@Service
public class HackathonLifecycleService {

    private final HackathonRepository hackathonRepository;

    public HackathonLifecycleService(HackathonRepository hackathonRepository) {
        this.hackathonRepository = hackathonRepository;
    }

    @Transactional
    public void gestisciInizioHackathon(Date dataOdierna) {
        for (Hackathon hackathon :
                hackathonRepository.trovaHackathonConDataInizio(dataOdierna)) {
            if (hackathon.getStato().getTipo() == StatoHackathon.IN_ISCRIZIONE) {
                hackathon.cambiaStato(new StatoInCorso());
                hackathonRepository.save(hackathon);
            }
        }
    }

    @Transactional
    public void gestisciScadenzaIscrizioni(Date dataOdierna) {
        for (Hackathon hackathon :
                hackathonRepository.trovaHackathonConScadenza(dataOdierna)) {
            if (hackathon.getStato().getTipo() == StatoHackathon.IN_ISCRIZIONE) {
                hackathon.cambiaStato(new StatoInCorso());
                hackathonRepository.save(hackathon);
            }
        }
    }

    @Transactional
    public boolean gestisciFineHackathon(Date dataOdierna) {
        LocalDate oggi = dataOdierna.toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        boolean almenoUnoConcluso = false;

        for (Hackathon hackathon : hackathonRepository.findAll()) {
            LocalDate dataFine = hackathon.getDataFine().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();

            if (hackathon.getStato().getTipo() == StatoHackathon.IN_CORSO
                    && dataFine.isBefore(oggi)) {
                hackathon.cambiaStato(new StatoInValutazione());
                hackathonRepository.save(hackathon);
                almenoUnoConcluso = true;
            }
        }

        return almenoUnoConcluso;
    }
}
