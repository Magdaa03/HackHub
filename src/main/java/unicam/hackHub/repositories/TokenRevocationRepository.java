package unicam.hackHub.repositories;

import unicam.hackHub.entities.security.TokenRevoca;

public interface TokenRevocationRepository {

    TokenRevoca salvaRevoca(TokenRevoca tokenRevoca);

    boolean isRevocato(String jti);
}
