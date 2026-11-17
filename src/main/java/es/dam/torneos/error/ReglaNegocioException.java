package es.dam.torneos.error;

/** Se incumple una regla del torneo o los datos enviados no son válidos (HTTP 400). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
