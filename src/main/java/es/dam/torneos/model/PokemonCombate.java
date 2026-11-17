package es.dam.torneos.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Detalle de un combate: qué Pokémon participó y qué ataques usó en esa pelea. */
@Entity
@Table(name = "pokemon_combate")
public class PokemonCombate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "combate_id", nullable = false)
    private Combate combate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pokemon_equipo_id", nullable = false)
    private PokemonEquipo pokemonEquipo;

    @ElementCollection
    @CollectionTable(name = "pokemon_combate_ataque", joinColumns = @JoinColumn(name = "pokemon_combate_id"))
    @Column(name = "ataque", nullable = false, length = 60)
    private List<String> ataques = new ArrayList<>();

    protected PokemonCombate() {
    }

    public PokemonCombate(PokemonEquipo pokemonEquipo, List<String> ataques) {
        this.pokemonEquipo = pokemonEquipo;
        if (ataques != null) {
            this.ataques.addAll(ataques);
        }
    }

    public Long getId() { return id; }
    public Combate getCombate() { return combate; }
    void setCombate(Combate combate) { this.combate = combate; }
    public PokemonEquipo getPokemonEquipo() { return pokemonEquipo; }
    public List<String> getAtaques() { return ataques; }
}
