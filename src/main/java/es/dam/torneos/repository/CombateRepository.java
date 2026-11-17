package es.dam.torneos.repository;

import es.dam.torneos.model.Combate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CombateRepository extends JpaRepository<Combate, Long> {

    List<Combate> findByTorneoIdOrderByRondaAscIdAsc(Long torneoId);
}
