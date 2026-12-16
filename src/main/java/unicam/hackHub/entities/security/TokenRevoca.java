package unicam.hackHub.entities.security;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;
import java.util.Objects;

@Entity
public class TokenRevoca {

    @Id
    private String jti;

    @Temporal(TemporalType.TIMESTAMP)
    private Date scadenza;

    protected TokenRevoca() { }

    public TokenRevoca(String jti, Date scadenza) {
        if (jti == null || jti.isBlank()) {
            throw new IllegalArgumentException("L'identificativo del token è obbligatorio.");
        }
        this.jti = jti;
        this.scadenza = new Date(Objects.requireNonNull(
                scadenza, "La scadenza del token è obbligatoria.").getTime());
    }

    public String getJti() { return jti; }
    public Date getScadenza() { return new Date(scadenza.getTime()); }
}
