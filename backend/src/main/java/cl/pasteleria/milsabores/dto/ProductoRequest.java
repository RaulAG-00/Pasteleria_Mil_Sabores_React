package cl.pasteleria.milsabores.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos que se reciben para crear o editar un producto. */
public record ProductoRequest(
        @Schema(description = "Código único del producto", example = "PT003")
        @NotBlank(message = "El código es obligatorio.")
        @Size(max = 20, message = "El código no puede superar los 20 caracteres.")
        String codigo,

        @Schema(example = "Kuchen de Frambuesa")
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
        String nombre,

        @Schema(example = "Pastelería Tradicional")
        @NotBlank(message = "La categoría es obligatoria.")
        @Size(max = 60, message = "La categoría no puede superar los 60 caracteres.")
        String categoria,

        @Schema(description = "Precio en pesos chilenos", example = "7000")
        @NotNull(message = "El precio es obligatorio.")
        @Min(value = 0, message = "El precio no puede ser negativo.")
        Integer precio,

        @Schema(description = "Unidades disponibles", example = "15")
        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        Integer stock,

        @Schema(description = "Nombre del archivo dentro de public/images del frontend", example = "kuchen-frambuesa.jpg")
        @Size(max = 100, message = "El nombre de la imagen no puede superar los 100 caracteres.")
        String imagen,

        @Schema(example = "Kuchen artesanal con frambuesas frescas.")
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres.")
        String descripcion
) {
}
