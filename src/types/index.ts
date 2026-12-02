// Modelos de dominio compartidos por toda la aplicación.

// ---------- Catálogo ----------
export interface Producto {
  /** Id que asigna la base de datos (el backend lo usa para crear pedidos). */
  id: number;
  /** Código visible del producto, por ejemplo TC001. */
  codigo: string;
  nombre: string;
  categoria: string;
  precio: number;
  stock: number;
  /** Solo el nombre del archivo dentro de public/images */
  imagen: string;
  descripcion: string;
}

export interface CategoriaInfo {
  /** Ancla de la URL: /productos?categoria=<slug> */
  slug: string;
  etiqueta: string;
  /** Nombre exacto de la categoría que usan los productos */
  categoria: string;
  icono: string;
}

// ---------- Usuarios y sesión ----------
export type TipoUsuario = "Administrador" | "Cliente" | "Vendedor";

/** Un usuario tal como lo devuelve el backend. Nunca incluye la contraseña. */
export interface Usuario {
  id: number;
  run: string;
  nombre: string;
  apellidos: string;
  correo: string;
  /** Formato YYYY-MM-DD (puede ir vacío) */
  fechaNacimiento: string;
  tipoUsuario: TipoUsuario;
  region: string;
  comuna: string;
  direccion: string;
}

/**
 * Lo que se envía al backend para crear o editar un usuario.
 * Al editar, una contraseña vacía significa "conservar la actual".
 */
export type DatosUsuario = Omit<Usuario, "id"> & { password: string };

/** Lo que se guarda al iniciar sesión: sin contraseña y con el id del backend. */
export type Sesion = Pick<
  Usuario,
  "id" | "run" | "nombre" | "apellidos" | "correo" | "fechaNacimiento" | "tipoUsuario"
>;

/** Valores del formulario de usuario: el tipo puede estar sin elegir (""). */
export type ValoresFormularioUsuario = Omit<DatosUsuario, "tipoUsuario"> & {
  tipoUsuario: TipoUsuario | "";
};

// ---------- Carrito y pedidos ----------
export interface ItemCarrito {
  codigo: string;
  nombre: string;
  precio: number;
  imagen: string;
  cantidad: number;
}

export interface Descuento {
  porcentaje: number;
  nombre: string;
}

export interface TotalesCarrito {
  subtotal: number;
  descuento: Descuento;
  montoDescuento: number;
  total: number;
}

export interface ResultadoCompra {
  ok: boolean;
  requiereLogin?: boolean;
}

export type EstadoPedido = "PENDIENTE" | "PAGADO" | "ENVIADO" | "ENTREGADO" | "CANCELADO";

export interface ItemPedido {
  productoId: number;
  codigo: string;
  nombre: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

/** Un pedido ya registrado en el backend, con los totales que calculó el servidor. */
export interface Pedido {
  id: number;
  clienteId: number;
  clienteNombre: string;
  /** Fecha ISO */
  fecha: string;
  estado: EstadoPedido;
  subtotal: number;
  descuentoPorcentaje: number;
  montoDescuento: number;
  total: number;
  items: ItemPedido[];
}

/** Lo que se envía al backend para crear un pedido. */
export interface SolicitudPedido {
  clienteId: number;
  items: { productoId: number; cantidad: number }[];
}

// ---------- Interfaz ----------
export type TipoAviso = "ok" | "error";

/** Mensajes de error por campo; un campo sin error no aparece o va vacío. */
export type Errores<Campo extends string> = Partial<Record<Campo, string>>;

export type ErroresUsuario = Errores<keyof DatosUsuario>;

export interface MensajeContacto {
  nombre: string;
  correo: string;
  comentario: string;
  /** Fecha ISO */
  fecha: string;
}
