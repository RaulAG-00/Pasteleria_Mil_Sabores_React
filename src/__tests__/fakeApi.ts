import { API_URL } from "../api/config";
import type { ClienteApi } from "../api/clientes";
import type { ItemPedido, Pedido, Producto } from "../types";
import { CLIENTES_FIXTURE, PRODUCTOS_FIXTURE, type ClienteFalso } from "./fixtures";

// API FALSA (mock) para las pruebas: reemplaza a fetch y imita al backend en memoria,
// incluidas sus reglas (stock, descuentos FELICES50 y DUOC, duplicados, login).
// Así las pruebas no dependen de que el servidor Spring Boot esté encendido.

export interface PeticionRegistrada {
  metodo: string;
  ruta: string;
  cuerpo: unknown;
  /** Valor de la cabecera Authorization que envió el frontend (undefined si no la envió). */
  autorizacion?: string;
}

export interface ApiFalsa {
  /** Se instala con vi.stubGlobal("fetch", api.fetch). */
  fetch: typeof fetch;
  /** "Base de datos" en memoria: se puede leer y modificar desde las pruebas. */
  productos: Producto[];
  clientes: ClienteFalso[];
  pedidos: Pedido[];
  /** Todas las peticiones recibidas, para comprobar qué envió el frontend. */
  peticiones: PeticionRegistrada[];
}

function json(estado: number, cuerpo?: unknown): Response {
  return new Response(cuerpo === undefined ? null : JSON.stringify(cuerpo), {
    status: estado,
    headers: { "Content-Type": "application/json" },
  });
}

// Mismo formato de error que devuelve el backend.
function error(estado: number, mensaje: string): Response {
  return json(estado, { timestamp: new Date().toISOString(), status: estado, mensaje, errores: {} });
}

const sinPassword = ({ password: _password, ...resto }: ClienteFalso): ClienteApi => resto;

// ---------- Tokens JWT falsos ----------
// Tienen la misma forma que los del backend (cabecera.contenido.firma, en base64 de URL) para que
// el frontend pueda leer su fecha de expiración. La firma es falsa: aquí no se verifica.
const aBase64Url = (objeto: unknown): string =>
  btoa(JSON.stringify(objeto)).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");

/** Crea un token como el que entrega el backend. `minutos` negativos = ya vencido. */
export function fabricarToken(cliente: Pick<ClienteApi, "id" | "correo" | "tipoUsuario">, minutos = 120): string {
  const ahora = Math.floor(Date.now() / 1000);
  const contenido = {
    iss: "milsabores-api",
    sub: cliente.correo,
    uid: cliente.id,
    rol: cliente.tipoUsuario,
    iat: ahora,
    exp: ahora + minutos * 60,
  };
  return `${aBase64Url({ alg: "HS256", typ: "JWT" })}.${aBase64Url(contenido)}.firma-falsa`;
}

interface ContenidoToken {
  uid: number;
  rol: string;
  exp: number;
}

/** Lee el token de la cabecera Authorization; null si falta, está mal formado o ya venció. */
function leerContenido(autorizacion: string | undefined): ContenidoToken | null {
  if (!autorizacion?.startsWith("Bearer ")) return null;
  try {
    const parte = autorizacion.slice(7).split(".")[1];
    const contenido = JSON.parse(atob(parte.replace(/-/g, "+").replace(/_/g, "/"))) as ContenidoToken;
    return contenido.exp * 1000 > Date.now() ? contenido : null;
  } catch {
    return null;
  }
}

function edadDe(fechaNacimiento: string | null): number | null {
  if (!fechaNacimiento) return null;
  const hoy = new Date();
  const nacimiento = new Date(fechaNacimiento + "T00:00:00");
  let edad = hoy.getFullYear() - nacimiento.getFullYear();
  const mes = hoy.getMonth() - nacimiento.getMonth();
  if (mes < 0 || (mes === 0 && hoy.getDate() < nacimiento.getDate())) edad--;
  return edad;
}

interface Opciones {
  /** Clientes adicionales (por ejemplo un profesor) además de las 4 cuentas base. */
  clientesExtra?: ClienteFalso[];
}

export function crearApiFalsa({ clientesExtra = [] }: Opciones = {}): ApiFalsa {
  const api: ApiFalsa = {
    productos: PRODUCTOS_FIXTURE.map((p) => ({ ...p })),
    clientes: [...CLIENTES_FIXTURE, ...clientesExtra].map((c) => ({ ...c })),
    pedidos: [],
    peticiones: [],

    fetch: async (entrada, init) => {
      const url = typeof entrada === "string" ? entrada : entrada instanceof URL ? entrada.href : entrada.url;
      const ruta = url.replace(API_URL, "");
      const metodo = (init?.method ?? "GET").toUpperCase();
      const cuerpo: Record<string, any> = init?.body ? JSON.parse(String(init.body)) : {};
      const cabeceras = (init?.headers ?? {}) as Record<string, string>;
      const autorizacion = cabeceras["Authorization"];
      api.peticiones.push({ metodo, ruta, cuerpo: init?.body ? cuerpo : undefined, autorizacion });

      // Crea un cliente validando duplicados (lo usan POST /clientes y POST /auth/registro).
      const crearCliente = (tipoForzado?: string): ClienteFalso | Response => {
        const correo = String(cuerpo.correo).toLowerCase();
        if (api.clientes.some((c) => c.correo === correo)) return error(409, "Ya existe un cliente con ese correo.");
        if (api.clientes.some((c) => c.run === cuerpo.run)) return error(409, "Ya existe un cliente con ese RUN.");
        if (!cuerpo.password) return error(400, "La contraseña es obligatoria al crear un cliente.");

        const nuevo: ClienteFalso = {
          id: Math.max(0, ...api.clientes.map((c) => c.id)) + 1,
          run: cuerpo.run,
          nombre: cuerpo.nombre,
          apellidos: cuerpo.apellidos,
          correo,
          fechaNacimiento: cuerpo.fechaNacimiento ?? null,
          tipoUsuario: tipoForzado ?? cuerpo.tipoUsuario ?? "CLIENTE",
          region: cuerpo.region,
          comuna: cuerpo.comuna,
          direccion: cuerpo.direccion,
          password: cuerpo.password,
        };
        api.clientes.push(nuevo);
        return nuevo;
      };

      // Respuesta de login y registro: datos del cliente + token (igual que AuthResponse del backend).
      const conToken = (cliente: ClienteFalso) => ({
        ...sinPassword(cliente),
        token: fabricarToken(cliente),
        tipoToken: "Bearer",
        expiraEnSegundos: 7200,
      });

      // ----- rutas públicas (no piden token) -----
      if (metodo === "GET" && ruta === "/productos") return json(200, api.productos);

      if (metodo === "POST" && ruta === "/auth/login") {
        const cliente = api.clientes.find(
          (c) => c.correo === String(cuerpo.correo).toLowerCase() && c.password === cuerpo.password
        );
        return cliente ? json(200, conToken(cliente)) : error(401, "Correo o contraseña incorrectos.");
      }

      // El registro siempre crea un CLIENTE, sin importar el tipo que venga en el JSON.
      if (metodo === "POST" && ruta === "/auth/registro") {
        const resultado = crearCliente("CLIENTE");
        return resultado instanceof Response ? resultado : json(201, conToken(resultado));
      }

      // ----- desde aquí todo exige un token válido (como las reglas de SecurityConfig) -----
      const sesion = leerContenido(autorizacion);
      if (!sesion) return error(401, "Debes iniciar sesión para acceder a este recurso.");
      const esAdmin = sesion.rol === "ADMINISTRADOR";
      const sinPermiso = () => error(403, "No tienes permisos para realizar esta acción.");

      // ----- clientes (solo el administrador) -----
      if (ruta.startsWith("/clientes") && !esAdmin) return sinPermiso();

      if (metodo === "GET" && ruta === "/clientes") return json(200, api.clientes.map(sinPassword));

      if (metodo === "POST" && ruta === "/clientes") {
        const resultado = crearCliente();
        return resultado instanceof Response ? resultado : json(201, sinPassword(resultado));
      }

      const coincidencia = ruta.match(/^\/clientes\/(\d+)$/);
      if (coincidencia) {
        const id = Number(coincidencia[1]);
        const cliente = api.clientes.find((c) => c.id === id);
        if (!cliente) return error(404, "No existe un cliente con id " + id + ".");

        if (metodo === "PUT") {
          const correo = String(cuerpo.correo).toLowerCase();
          if (api.clientes.some((c) => c.correo === correo && c.id !== id)) {
            return error(409, "Ya existe otro cliente con ese correo.");
          }
          Object.assign(cliente, {
            run: cuerpo.run, nombre: cuerpo.nombre, apellidos: cuerpo.apellidos, correo,
            fechaNacimiento: cuerpo.fechaNacimiento ?? null,
            tipoUsuario: cuerpo.tipoUsuario ?? "CLIENTE",
            region: cuerpo.region, comuna: cuerpo.comuna, direccion: cuerpo.direccion,
          });
          if (cuerpo.password) cliente.password = cuerpo.password; // si no viene, se conserva
          return json(200, sinPassword(cliente));
        }
        if (metodo === "DELETE") {
          if (api.pedidos.some((p) => p.clienteId === id)) {
            return error(409, "No se puede eliminar el cliente porque tiene pedidos asociados.");
          }
          api.clientes.splice(api.clientes.indexOf(cliente), 1);
          return json(204);
        }
      }

      // ----- pedidos -----
      if (metodo === "POST" && ruta === "/pedidos") {
        // Un cliente solo puede crear pedidos a su nombre.
        if (!esAdmin && cuerpo.clienteId !== sesion.uid) return sinPermiso();
        const cliente = api.clientes.find((c) => c.id === cuerpo.clienteId);
        if (!cliente) return error(404, "No existe un cliente con id " + cuerpo.clienteId + ".");

        const lineas = cuerpo.items as { productoId: number; cantidad: number }[];

        // Primero se valida todo y recién después se descuenta, para no dejar el stock a medias.
        for (const linea of lineas) {
          const producto = api.productos.find((p) => p.id === linea.productoId);
          if (!producto) return error(404, "No existe un producto con id " + linea.productoId + ".");
          if (producto.stock < linea.cantidad) {
            return error(409, `Stock insuficiente de ${producto.nombre} (disponible: ${producto.stock}).`);
          }
        }

        const items: ItemPedido[] = [];
        let subtotal = 0;
        for (const linea of lineas) {
          const producto = api.productos.find((p) => p.id === linea.productoId) as Producto;
          producto.stock -= linea.cantidad;
          subtotal += producto.precio * linea.cantidad;
          items.push({
            productoId: producto.id, codigo: producto.codigo, nombre: producto.nombre,
            cantidad: linea.cantidad, precioUnitario: producto.precio,
            subtotal: producto.precio * linea.cantidad,
          });
        }

        const edad = edadDe(cliente.fechaNacimiento);
        const porcentaje = edad !== null && edad >= 50 ? 50 : cliente.correo.endsWith("@duoc.cl") ? 20 : 0;
        const montoDescuento = Math.round(subtotal * (porcentaje / 100));

        const pedido: Pedido = {
          id: api.pedidos.length + 1,
          clienteId: cliente.id,
          clienteNombre: `${cliente.nombre} ${cliente.apellidos}`,
          fecha: new Date().toISOString(),
          estado: "PENDIENTE",
          subtotal, descuentoPorcentaje: porcentaje, montoDescuento,
          total: subtotal - montoDescuento,
          items,
        };
        api.pedidos.push(pedido);
        return json(201, pedido);
      }

      return error(404, `La API falsa no conoce la ruta ${metodo} ${ruta}`);
    },
  };
  return api;
}
