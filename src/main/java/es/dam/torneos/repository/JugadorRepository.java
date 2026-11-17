package es.dam.torneos.repository;

import es.dam.torneos.model.Jugador;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {

    List<Jugador> findByTorneoId(Long torneoId);
}
