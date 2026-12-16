package unicam.hackHub.jpa.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import unicam.hackHub.entities.security.TokenRevoca;
import unicam.hackHub.repositories.TokenRevocationRepository;

@Repository
public interface JpaTokenRevocationRepository
        extends JpaRepository<TokenRevoca, String>, TokenRevocationRepository {

    @Override
    default TokenRevoca salvaRevoca(TokenRevoca tokenRevoca) {
        return save(tokenRevoca);
    }

    @Override
    default boolean isRevocato(String jti) {
        return existsById(jti);
    }
}
