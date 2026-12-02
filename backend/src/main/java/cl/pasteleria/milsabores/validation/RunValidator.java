package cl.pasteleria.milsabores.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RunValidator implements ConstraintValidator<RunValido, String> {

    @Override
    public boolean isValid(String run, ConstraintValidatorContext contexto) {
        // Si viene vacío no se queja aquí: eso lo controla @NotBlank.
        if (run == null || run.isBlank()) return true;
        return RunUtil.esValido(run);
    }
}
