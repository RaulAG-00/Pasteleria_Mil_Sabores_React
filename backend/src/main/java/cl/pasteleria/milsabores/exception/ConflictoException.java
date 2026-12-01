package cl.pasteleria.milsabores.exception;

/** La operación choca con el estado actual: duplicado, sin stock, registro en uso (responde 409). */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
