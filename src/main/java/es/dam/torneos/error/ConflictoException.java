package es.dam.torneos.error;

/** La petición choca con el estado actual, p. ej. el combate ya tiene resultado (HTTP 409). */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
