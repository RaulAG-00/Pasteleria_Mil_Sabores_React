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
      api.peticiones.push({ metodo, ruta, cuerpo: init?.body ? cuerpo : undefined });

      // ----- productos -----
      if (metodo === "GET" && ruta === "/productos") return json(200, api.productos);

      // ----- autenticación -----
      if (metodo === "POST" && ruta === "/auth/login") {
        const cliente = api.clientes.find(
          (c) => c.correo === String(cuerpo.correo).toLowerCase() && c.password === cuerpo.password
        );
        return cliente ? json(200, sinPassword(cliente)) : error(401, "Correo o contraseña incorrectos.");
      }

      // ----- clientes -----
      if (metodo === "GET" && ruta === "/clientes") return json(200, api.clientes.map(sinPassword));

      if (metodo === "POST" && ruta === "/clientes") {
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
          tipoUsuario: cuerpo.tipoUsuario ?? "CLIENTE",
          region: cuerpo.region,
          comuna: cuerpo.comuna,
          direccion: cuerpo.direccion,
          password: cuerpo.password,
        };
        api.clientes.push(nuevo);
        return json(201, sinPassword(nuevo));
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
