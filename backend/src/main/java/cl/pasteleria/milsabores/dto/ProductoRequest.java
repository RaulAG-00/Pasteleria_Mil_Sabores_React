package cl.pasteleria.milsabores.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos que se reciben para crear o editar un producto. */
public record ProductoRequest(
        @NotBlank(message = "El código es obligatorio.")
        @Size(max = 20, message = "El código no puede superar los 20 caracteres.")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
        String nombre,

        @NotBlank(message = "La categoría es obligatoria.")
        @Size(max = 60, message = "La categoría no puede superar los 60 caracteres.")
        String categoria,

        @NotNull(message = "El precio es obligatorio.")
        @Min(value = 0, message = "El precio no puede ser negativo.")
        Integer precio,

        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        Integer stock,

        @Size(max = 100, message = "El nombre de la imagen no puede superar los 100 caracteres.")
        String imagen,

        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres.")
        String descripcion
) {
}
