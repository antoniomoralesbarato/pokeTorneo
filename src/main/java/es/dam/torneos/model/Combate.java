package es.dam.torneos.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "combate")
public class Combate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "torneo_id", nullable = false)
    private Torneo torneo;

    @Column(nullable = false)
    private int ronda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jugador1_id", nullable = false)
    private Jugador jugador1;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jugador2_id", nullable = false)
    private Jugador jugador2;

    /** Null mientras el combate no se ha jugado. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ganador_id")
    private Jugador ganador;

    private Integer turnos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCombate estado = EstadoCombate.PENDIENTE;

    /** Pokémon que participaron y ataques que usaron (se rellena al registrar el resultado). */
    @OneToMany(mappedBy = "combate", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PokemonCombate> detalle = new ArrayList<>();

    protected Combate() {
    }

    public Combate(int ronda, Jugador jugador1, Jugador jugador2) {
        this.ronda = ronda;
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
    }

    public void addDetalle(PokemonCombate pokemonCombate) {
        detalle.add(pokemonCombate);
        pokemonCombate.setCombate(this);
    }

    public Long getId() { return id; }
    public Torneo getTorneo() { return torneo; }
    void setTorneo(Torneo torneo) { this.torneo = torneo; }
    public int getRonda() { return ronda; }
    public Jugador getJugador1() { return jugador1; }
    public Jugador getJugador2() { return jugador2; }
    public Jugador getGanador() { return ganador; }
    public void setGanador(Jugador ganador) { this.ganador = ganador; }
    public Integer getTurnos() { return turnos; }
    public void setTurnos(Integer turnos) { this.turnos = turnos; }
    public EstadoCombate getEstado() { return estado; }
    public void setEstado(EstadoCombate estado) { this.estado = estado; }
    public List<PokemonCombate> getDetalle() { return detalle; }
}
