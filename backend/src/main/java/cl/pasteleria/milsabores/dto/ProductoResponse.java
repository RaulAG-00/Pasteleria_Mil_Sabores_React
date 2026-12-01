package cl.pasteleria.milsabores.dto;

import cl.pasteleria.milsabores.model.Producto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String categoria,
        int precio,
        int stock,
        String imagen,
        String descripcion
) {
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getCategoria(),
                p.getPrecio(), p.getStock(), p.getImagen(), p.getDescripcion());
    }
}
