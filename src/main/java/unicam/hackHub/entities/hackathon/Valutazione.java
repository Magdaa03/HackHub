package unicam.hackHub.entities.hackathon;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import java.util.UUID;
import unicam.hackHub.entities.staff.Giudice;

@Entity
public class Valutazione {

    @Id
    private String id;

    private double punteggio;
    private String giudizio;

    @OneToOne(optional = false)
    @JoinColumn(name = "sottomissione_id", nullable = false, unique = true)
    private Sottomissione sottomissione;

    @ManyToOne(optional = false)
    @JoinColumn(name = "giudice_id", nullable = false)
    private Giudice giudice;

    protected Valutazione() { }

    public Valutazione(double punteggio, String giudizio,
                       Sottomissione sottomissione, Giudice giudice) {
        this.id = UUID.randomUUID().toString();
        modifica(punteggio, giudizio);
        this.sottomissione = sottomissione;
        this.giudice = giudice;
    }

    public void modifica(double punteggio, String giudizio) {
        if (punteggio < 0 || punteggio > 10) {
            throw new IllegalArgumentException("Il punteggio deve essere compreso tra 0 e 10.");
        }
        if (giudizio == null || giudizio.isBlank()) {
            throw new IllegalArgumentException("Il giudizio è obbligatorio.");
        }
        this.punteggio = punteggio;
        this.giudizio = giudizio.trim();
    }

    public String getId() { return id; }
    public double getPunteggio() { return punteggio; }
    public String getGiudizio() { return giudizio; }
    public Sottomissione getSottomissione() { return sottomissione; }
    public Giudice getGiudice() { return giudice; }
}
