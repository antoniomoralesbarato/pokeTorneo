package es.dam.torneos.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipo")
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jugador_id", nullable = false, unique = true)
    private Jugador jugador;

    @OneToMany(mappedBy = "equipo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PokemonEquipo> pokemon = new ArrayList<>();

    public Equipo() {
    }

    public void addPokemon(PokemonEquipo p) {
        pokemon.add(p);
        p.setEquipo(this);
    }

    public Long getId() { return id; }
    public Jugador getJugador() { return jugador; }
    void setJugador(Jugador jugador) { this.jugador = jugador; }
    public List<PokemonEquipo> getPokemon() { return pokemon; }
}
