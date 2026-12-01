package cl.pasteleria.milsabores.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marca un campo de texto que debe ser un RUN chileno válido. */
@Documented
@Constraint(validatedBy = RunValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface RunValido {

    String message() default "Ingresa un RUN chileno válido, por ejemplo 12.345.678-5.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
