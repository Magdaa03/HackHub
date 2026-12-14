package unicam.hackHub.services;

import java.util.Date;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HackathonScheduler {

    private final HackathonLifecycleService lifecycleService;

    public HackathonScheduler(HackathonLifecycleService lifecycleService) {
        this.lifecycleService = lifecycleService;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void controllaScadenze() {
        Date dataOdierna = new Date();
        lifecycleService.gestisciFineHackathon(dataOdierna);
        lifecycleService.gestisciScadenzaIscrizioni(dataOdierna);
        lifecycleService.gestisciInizioHackathon(dataOdierna);
    }
}
