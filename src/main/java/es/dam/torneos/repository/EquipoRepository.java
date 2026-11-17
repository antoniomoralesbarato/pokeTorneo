package es.dam.torneos.repository;

import es.dam.torneos.model.Equipo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {

    Optional<Equipo> findByJugadorId(Long jugadorId);
}
