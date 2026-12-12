package unicam.hackHub.repositories;

import java.util.Optional;
import java.util.List;
import unicam.hackHub.entities.hackathon.Sottomissione;

public interface SottomissioneRepository {

    <S extends Sottomissione> S save(S sottomissione);

    Optional<Sottomissione> findById(String id);

    boolean existsByTeamIdAndHackathonId(String teamId, String hackathonId);

    List<Sottomissione> findByHackathonId(String hackathonId);
}