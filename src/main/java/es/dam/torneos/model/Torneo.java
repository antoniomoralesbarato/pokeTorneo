package es.dam.torneos.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "torneo")
public class Torneo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FormatoTorneo formato = FormatoTorneo.LIGUILLA;

    /** Código del enlace público de solo lectura, p. ej. /torneo/k8f3x92a */
    @Column(name = "codigo_publico", nullable = false, unique = true, length = 8, updatable = false)
    private String codigoPublico;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @OneToMany(mappedBy = "torneo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Jugador> jugadores = new ArrayList<>();

    @OneToMany(mappedBy = "torneo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Combate> combates = new ArrayList<>();

    protected Torneo() {
    }

    public Torneo(String nombre, FormatoTorneo formato) {
        this.nombre = nombre;
        this.formato = formato;
    }

    @PrePersist
    void antesDeGuardar() {
        if (codigoPublico == null) {
            codigoPublico = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        }
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    public void addJugador(Jugador jugador) {
        jugadores.add(jugador);
        jugador.setTorneo(this);
    }

    public void addCombate(Combate combate) {
        combates.add(combate);
        combate.setTorneo(this);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public FormatoTorneo getFormato() { return formato; }
    public void setFormato(FormatoTorneo formato) { this.formato = formato; }
    public String getCodigoPublico() { return codigoPublico; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public List<Jugador> getJugadores() { return jugadores; }
    public List<Combate> getCombates() { return combates; }
}
