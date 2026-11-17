package es.dam.torneos.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Un Pokémon dentro del equipo de un jugador, con sus ataques, objeto y habilidad. */
@Entity
@Table(name = "pokemon_equipo")
public class PokemonEquipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipo_id", nullable = false)
    private Equipo equipo;

    /** Nombre en la PokéAPI, p. ej. "garchomp". */
    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(length = 60)
    private String objeto;

    @Column(length = 60)
    private String habilidad;

    /** Nombres de los ataques (máximo 4, se valida en la lógica de negocio). */
    @ElementCollection
    @CollectionTable(name = "pokemon_ataque", joinColumns = @JoinColumn(name = "pokemon_equipo_id"))
    @Column(name = "ataque", nullable = false, length = 60)
    private List<String> ataques = new ArrayList<>();

    protected PokemonEquipo() {
    }

    public PokemonEquipo(String nombre, String objeto, String habilidad, List<String> ataques) {
        this.nombre = nombre;
        this.objeto = objeto;
        this.habilidad = habilidad;
        if (ataques != null) {
            this.ataques.addAll(ataques);
        }
    }

    public Long getId() { return id; }
    public Equipo getEquipo() { return equipo; }
    void setEquipo(Equipo equipo) { this.equipo = equipo; }
    public String getNombre() { return nombre; }
    public String getObjeto() { return objeto; }
    public String getHabilidad() { return habilidad; }
    public List<String> getAtaques() { return ataques; }
}
