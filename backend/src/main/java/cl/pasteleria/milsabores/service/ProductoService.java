package cl.pasteleria.milsabores.service;

import cl.pasteleria.milsabores.dto.ProductoRequest;
import cl.pasteleria.milsabores.dto.ProductoResponse;
import cl.pasteleria.milsabores.exception.ConflictoException;
import cl.pasteleria.milsabores.exception.RecursoNoEncontradoException;
import cl.pasteleria.milsabores.model.Producto;
import cl.pasteleria.milsabores.repository.DetallePedidoRepository;
import cl.pasteleria.milsabores.repository.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final DetallePedidoRepository detalles;

    public ProductoService(ProductoRepository productos, DetallePedidoRepository detalles) {
        this.productos = productos;
        this.detalles = detalles;
    }

    // Si viene una categoría, filtra por ella; si no, devuelve todos.
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String categoria) {
        List<Producto> lista = (categoria == null || categoria.isBlank())
                ? productos.findAll()
                : productos.findByCategoria(categoria.trim());
        return lista.stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorCodigo(String codigo) {
        Producto producto = productos.findByCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un producto con código " + codigo + "."));
        return ProductoResponse.from(producto);
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest datos) {
        String codigo = datos.codigo().trim().toUpperCase();
        if (productos.existsByCodigo(codigo)) {
            throw new ConflictoException("Ya existe un producto con el código " + codigo + ".");
        }

        Producto producto = new Producto();
        aplicar(producto, datos, codigo);
        return ProductoResponse.from(productos.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest datos) {
        Producto producto = buscar(id);
        String codigo = datos.codigo().trim().toUpperCase();
        if (productos.existsByCodigoAndIdNot(codigo, id)) {
            throw new ConflictoException("Ya existe otro producto con el código " + codigo + ".");
        }

        aplicar(producto, datos, codigo);
        return ProductoResponse.from(productos.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        if (detalles.existsByProductoId(id)) {
            throw new ConflictoException("No se puede eliminar el producto porque aparece en pedidos.");
        }
        productos.delete(producto);
    }

    private Producto buscar(Long id) {
        return productos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un producto con id " + id + "."));
    }

    private void aplicar(Producto producto, ProductoRequest datos, String codigo) {
        producto.setCodigo(codigo);
        producto.setNombre(datos.nombre().trim());
        producto.setCategoria(datos.categoria().trim());
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
        producto.setImagen(datos.imagen());
        producto.setDescripcion(datos.descripcion());
    }
}
