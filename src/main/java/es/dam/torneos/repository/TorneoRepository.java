package es.dam.torneos.repository;

import es.dam.torneos.model.Torneo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TorneoRepository extends JpaRepository<Torneo, Long> {

    Optional<Torneo> findByCodigoPublico(String codigoPublico);
}
