package es.dam.torneos.model;

import jakarta.persistence.*;

/** Organizador de torneos. La contraseña se guarda siempre cifrada con BCrypt. */
@Entity
@Table(name = "administrador")
public class Administrador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String usuario;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    protected Administrador() {
    }

    public Administrador(String usuario, String passwordHash) {
        this.usuario = usuario;
        this.passwordHash = passwordHash;
    }

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getPasswordHash() { return passwordHash; }
}
