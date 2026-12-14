package unicam.hackHub.entities.hackathon;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;
import java.util.UUID;
import unicam.hackHub.entities.staff.Mentore;

@Entity
public class Segnalazione {

    @Id
    private String id;

    @Temporal(TemporalType.DATE)
    private Date data;

    private String descrizione;

    @ManyToOne(optional = false)
    @JoinColumn(name = "iscrizione_id", nullable = false)
    private Iscrizione iscrizione;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mentore_id", nullable = false)
    private Mentore mentore;

    protected Segnalazione() { }

    public Segnalazione(Iscrizione iscrizione, Mentore mentore, String descrizione) {
        if (descrizione == null || descrizione.isBlank()) {
            throw new IllegalArgumentException("La descrizione della segnalazione è obbligatoria.");
        }
        this.id = UUID.randomUUID().toString();
        this.data = new Date();
        this.descrizione = descrizione.trim();
        this.iscrizione = iscrizione;
        this.mentore = mentore;
    }

    public String getId() { return id; }
    public Date getData() { return data == null ? null : new Date(data.getTime()); }
    public String getDescrizione() { return descrizione; }
    public Iscrizione getIscrizione() { return iscrizione; }
    public Mentore getMentore() { return mentore; }
}
