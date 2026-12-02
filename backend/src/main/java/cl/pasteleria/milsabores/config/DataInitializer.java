package cl.pasteleria.milsabores.config;

import cl.pasteleria.milsabores.model.Cliente;
import cl.pasteleria.milsabores.model.Producto;
import cl.pasteleria.milsabores.model.TipoUsuario;
import cl.pasteleria.milsabores.repository.ClienteRepository;
import cl.pasteleria.milsabores.repository.ProductoRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Carga datos de ejemplo al iniciar, solo si las tablas están vacías:
 * los 16 productos del catálogo y las 4 cuentas de prueba del frontend.
 * Se ejecuta una sola vez: en los siguientes arranques no duplica nada.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductoRepository productos;
    private final ClienteRepository clientes;
    private final PasswordEncoder encoder;

    public DataInitializer(ProductoRepository productos, ClienteRepository clientes, PasswordEncoder encoder) {
        this.productos = productos;
        this.clientes = clientes;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (productos.count() == 0) {
            productos.saveAll(List.of(
                new Producto("TC001", "Torta Cuadrada de Chocolate", "Tortas Cuadradas", 45000, 12, "torta-cuadrada-chocolate.jpg",
                        "Bizcocho de chocolate húmedo, relleno de ganache y cubierto con frosting de cacao. Ideal para celebraciones familiares."),
                new Producto("TC002", "Torta Cuadrada de Frutas", "Tortas Cuadradas", 50000, 10, "torta-cuadrada-frutas.jpg",
                        "Torta de vainilla con crema pastelera y frutas de estación. Fresca, colorida y perfecta para meriendas."),
                new Producto("TT001", "Torta Circular de Vainilla", "Tortas Circulares", 40000, 14, "torta-circular-vainilla.jpg",
                        "Clásica torta circular de vainilla con manjar y merengue. Receta tradicional de la casa."),
                new Producto("TT002", "Torta Circular de Manjar", "Tortas Circulares", 42000, 11, "torta-circular-manjar.jpg",
                        "Elaborada con manjar casero y nueces de la zona central, siguiendo la receta artesanal chilena."),
                new Producto("PI001", "Mousse de Chocolate", "Postres Individuales", 5000, 30, "mousse-chocolate.jpg",
                        "Postre individual aireado de chocolate belga. Porción lista para servir."),
                new Producto("PI002", "Tiramisú Clásico", "Postres Individuales", 5500, 24, "tiramisu-clasico.jpg",
                        "Tiramisú en vaso con café, cacao y crema de mascarpone. Receta italiana adaptada en la pastelería."),
                new Producto("PSA001", "Torta Sin Azúcar de Naranja", "Productos Sin Azúcar", 48000, 8, "torta-sin-azucar-naranja.jpg",
                        "Torta de naranja endulzada con sucralosa. Pensada para quienes cuidan el consumo de azúcar."),
                new Producto("PSA002", "Cheesecake Sin Azúcar", "Productos Sin Azúcar", 47000, 9, "cheesecake-sin-azucar.jpg",
                        "Cheesecake cremoso sin azúcar añadida, con base de galleta y cobertura de berries."),
                new Producto("PT001", "Empanada de Manzana", "Pastelería Tradicional", 3000, 40, "empanada-manzana.jpg",
                        "Empanada hojaldrada rellena de manzana especiada con canela. Receta criolla chilena."),
                new Producto("PT002", "Tarta de Santiago", "Pastelería Tradicional", 6000, 18, "tarta-santiago.jpg",
                        "Tarta de almendras inspirada en la repostería española, coronada con la Cruz de Santiago."),
                new Producto("PG001", "Brownie Sin Gluten", "Productos Sin Gluten", 4000, 22, "brownie-sin-gluten.jpg",
                        "Brownie húmedo elaborado con harina de almendras. Sin gluten y con intenso sabor a cacao."),
                new Producto("PG002", "Pan Sin Gluten", "Productos Sin Gluten", 3500, 16, "pan-sin-gluten.jpg",
                        "Pan de molde sin gluten, suave y listo para acompañar meriendas o desayunos."),
                new Producto("PV001", "Torta Vegana de Chocolate", "Productos Veganos", 50000, 7, "torta-vegana-chocolate.jpg",
                        "Torta de chocolate sin ingredientes de origen animal. Esponjosa y con cobertura de cacao."),
                new Producto("PV002", "Galletas Veganas de Avena", "Productos Veganos", 4500, 28, "galletas-veganas-avena.jpg",
                        "Galletas crocantes de avena, pasas y chía. Envase de 6 unidades."),
                new Producto("TE001", "Torta Especial de Cumpleaños", "Tortas Especiales", 55000, 6, "torta-especial-cumpleanos.jpg",
                        "Torta decorada para cumpleaños, con relleno a elección y diseño personalizado al encargar."),
                new Producto("TE002", "Torta Especial de Boda", "Tortas Especiales", 60000, 4, "torta-especial-boda.jpg",
                        "Torta de dos pisos para matrimonios, con flores de azúcar y relleno de frutas o manjar.")
            ));
        }

        if (clientes.count() == 0) {
            clientes.saveAll(List.of(
                    cliente("11.111.111-1", "Ana", "Administradora", "admin@gmail.com", LocalDate.of(1985, 3, 12),
                            TipoUsuario.ADMINISTRADOR, "Metropolitana de Santiago", "Santiago", "Av. Providencia 1000", "admin1"),
                    cliente("22.222.222-2", "Carlos", "Cliente", "cliente@gmail.com", LocalDate.of(1992, 7, 20),
                            TipoUsuario.CLIENTE, "Metropolitana de Santiago", "Ñuñoa", "Irarrázaval 2500", "1234"),
                    cliente("33.333.333-3", "Daniela", "Estudiante", "alumno@duoc.cl", LocalDate.of(2003, 11, 5),
                            TipoUsuario.CLIENTE, "Valparaíso", "Viña del Mar", "Av. Libertad 400", "duoc1"),
                    cliente("44.444.444-4", "Elena", "Mayor", "mayor@gmail.com", LocalDate.of(1968, 1, 30),
                            TipoUsuario.CLIENTE, "Metropolitana de Santiago", "Maipú", "Pajaritos 2100", "1234")
            ));
        }
    }

    private Cliente cliente(String run, String nombre, String apellidos, String correo, LocalDate nacimiento,
                            TipoUsuario tipo, String region, String comuna, String direccion, String password) {
        Cliente c = new Cliente();
        c.setRun(run);
        c.setNombre(nombre);
        c.setApellidos(apellidos);
        c.setCorreo(correo);
        c.setFechaNacimiento(nacimiento);
        c.setTipoUsuario(tipo);
        c.setRegion(region);
        c.setComuna(comuna);
        c.setDireccion(direccion);
        c.setPassword(encoder.encode(password));
        return c;
    }
}
