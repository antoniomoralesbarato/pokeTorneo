package es.dam.torneos.error;

/** No existe el torneo, combate, etc. que se pide (HTTP 404). */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
