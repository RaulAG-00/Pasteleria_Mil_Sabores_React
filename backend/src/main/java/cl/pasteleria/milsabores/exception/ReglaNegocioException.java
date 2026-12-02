package cl.pasteleria.milsabores.exception;

/** Los datos enviados no cumplen una regla de negocio (responde 400). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
