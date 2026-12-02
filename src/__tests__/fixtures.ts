import type { ClienteApi } from "../api/clientes";
import type { Producto } from "../types";

// Datos de prueba: son los mismos que carga el backend al arrancar con la base vacía
// (los ids coinciden con el orden de inserción: productos 1 a 16, clientes 1 a 4).

/** Un cliente de la API falsa: igual que ClienteApi pero con la contraseña guardada. */
export interface ClienteFalso extends ClienteApi {
  password: string;
}

export const PRODUCTOS_FIXTURE: Producto[] = [
  { id: 1, codigo: "TC001", nombre: "Torta Cuadrada de Chocolate", categoria: "Tortas Cuadradas", precio: 45000, stock: 12, imagen: "torta-cuadrada-chocolate.jpg", descripcion: "Bizcocho de chocolate húmedo, relleno de ganache y cubierto con frosting de cacao. Ideal para celebraciones familiares." },
  { id: 2, codigo: "TC002", nombre: "Torta Cuadrada de Frutas", categoria: "Tortas Cuadradas", precio: 50000, stock: 10, imagen: "torta-cuadrada-frutas.jpg", descripcion: "Torta de vainilla con crema pastelera y frutas de estación. Fresca, colorida y perfecta para meriendas." },
  { id: 3, codigo: "TT001", nombre: "Torta Circular de Vainilla", categoria: "Tortas Circulares", precio: 40000, stock: 14, imagen: "torta-circular-vainilla.jpg", descripcion: "Clásica torta circular de vainilla con manjar y merengue. Receta tradicional de la casa." },
  { id: 4, codigo: "TT002", nombre: "Torta Circular de Manjar", categoria: "Tortas Circulares", precio: 42000, stock: 11, imagen: "torta-circular-manjar.jpg", descripcion: "Elaborada con manjar casero y nueces de la zona central, siguiendo la receta artesanal chilena." },
  { id: 5, codigo: "PI001", nombre: "Mousse de Chocolate", categoria: "Postres Individuales", precio: 5000, stock: 30, imagen: "mousse-chocolate.jpg", descripcion: "Postre individual aireado de chocolate belga. Porción lista para servir." },
  { id: 6, codigo: "PI002", nombre: "Tiramisú Clásico", categoria: "Postres Individuales", precio: 5500, stock: 24, imagen: "tiramisu-clasico.jpg", descripcion: "Tiramisú en vaso con café, cacao y crema de mascarpone. Receta italiana adaptada en la pastelería." },
  { id: 7, codigo: "PSA001", nombre: "Torta Sin Azúcar de Naranja", categoria: "Productos Sin Azúcar", precio: 48000, stock: 8, imagen: "torta-sin-azucar-naranja.jpg", descripcion: "Torta de naranja endulzada con sucralosa. Pensada para quienes cuidan el consumo de azúcar." },
  { id: 8, codigo: "PSA002", nombre: "Cheesecake Sin Azúcar", categoria: "Productos Sin Azúcar", precio: 47000, stock: 9, imagen: "cheesecake-sin-azucar.jpg", descripcion: "Cheesecake cremoso sin azúcar añadida, con base de galleta y cobertura de berries." },
  { id: 9, codigo: "PT001", nombre: "Empanada de Manzana", categoria: "Pastelería Tradicional", precio: 3000, stock: 40, imagen: "empanada-manzana.jpg", descripcion: "Empanada hojaldrada rellena de manzana especiada con canela. Receta criolla chilena." },
  { id: 10, codigo: "PT002", nombre: "Tarta de Santiago", categoria: "Pastelería Tradicional", precio: 6000, stock: 18, imagen: "tarta-santiago.jpg", descripcion: "Tarta de almendras inspirada en la repostería española, coronada con la Cruz de Santiago." },
  { id: 11, codigo: "PG001", nombre: "Brownie Sin Gluten", categoria: "Productos Sin Gluten", precio: 4000, stock: 22, imagen: "brownie-sin-gluten.jpg", descripcion: "Brownie húmedo elaborado con harina de almendras. Sin gluten y con intenso sabor a cacao." },
  { id: 12, codigo: "PG002", nombre: "Pan Sin Gluten", categoria: "Productos Sin Gluten", precio: 3500, stock: 16, imagen: "pan-sin-gluten.jpg", descripcion: "Pan de molde sin gluten, suave y listo para acompañar meriendas o desayunos." },
  { id: 13, codigo: "PV001", nombre: "Torta Vegana de Chocolate", categoria: "Productos Veganos", precio: 50000, stock: 7, imagen: "torta-vegana-chocolate.jpg", descripcion: "Torta de chocolate sin ingredientes de origen animal. Esponjosa y con cobertura de cacao." },
  { id: 14, codigo: "PV002", nombre: "Galletas Veganas de Avena", categoria: "Productos Veganos", precio: 4500, stock: 28, imagen: "galletas-veganas-avena.jpg", descripcion: "Galletas crocantes de avena, pasas y chía. Envase de 6 unidades." },
  { id: 15, codigo: "TE001", nombre: "Torta Especial de Cumpleaños", categoria: "Tortas Especiales", precio: 55000, stock: 6, imagen: "torta-especial-cumpleanos.jpg", descripcion: "Torta decorada para cumpleaños, con relleno a elección y diseño personalizado al encargar." },
  { id: 16, codigo: "TE002", nombre: "Torta Especial de Boda", categoria: "Tortas Especiales", precio: 60000, stock: 4, imagen: "torta-especial-boda.jpg", descripcion: "Torta de dos pisos para matrimonios, con flores de azúcar y relleno de frutas o manjar." },
];

export const CLIENTES_FIXTURE: ClienteFalso[] = [
  { id: 1, run: "11.111.111-1", nombre: "Ana", apellidos: "Administradora", correo: "admin@gmail.com", fechaNacimiento: "1985-03-12", tipoUsuario: "ADMINISTRADOR", region: "Metropolitana de Santiago", comuna: "Santiago", direccion: "Av. Providencia 1000", password: "admin1" },
  { id: 2, run: "22.222.222-2", nombre: "Carlos", apellidos: "Cliente", correo: "cliente@gmail.com", fechaNacimiento: "1992-07-20", tipoUsuario: "CLIENTE", region: "Metropolitana de Santiago", comuna: "Ñuñoa", direccion: "Irarrázaval 2500", password: "1234" },
  { id: 3, run: "33.333.333-3", nombre: "Daniela", apellidos: "Estudiante", correo: "alumno@duoc.cl", fechaNacimiento: "2003-11-05", tipoUsuario: "CLIENTE", region: "Valparaíso", comuna: "Viña del Mar", direccion: "Av. Libertad 400", password: "duoc1" },
  { id: 4, run: "44.444.444-4", nombre: "Elena", apellidos: "Mayor", correo: "mayor@gmail.com", fechaNacimiento: "1968-01-30", tipoUsuario: "CLIENTE", region: "Metropolitana de Santiago", comuna: "Maipú", direccion: "Pajaritos 2100", password: "1234" },
];
