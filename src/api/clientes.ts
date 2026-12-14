import type { DatosUsuario, TipoUsuario, Usuario } from "../types";
import { http } from "./http";

// ---------- Formato del backend ----------
type TipoApi = "ADMINISTRADOR" | "CLIENTE" | "VENDEDOR";

/** Un cliente tal como lo devuelve el backend. */
export interface ClienteApi {
  id: number;
  run: string;
  nombre: string;
  apellidos: string;
  correo: string;
  fechaNacimiento: string | null;
  tipoUsuario: TipoApi;
  region: string;
  comuna: string;
  direccion: string;
}

// El backend escribe los tipos en mayúsculas; el frontend usa "Administrador", "Cliente"...
const TIPO_A_FRONTEND: Record<TipoApi, TipoUsuario> = {
  ADMINISTRADOR: "Administrador",
  CLIENTE: "Cliente",
  VENDEDOR: "Vendedor",
};

const TIPO_A_BACKEND: Record<TipoUsuario, TipoApi> = {
  Administrador: "ADMINISTRADOR",
  Cliente: "CLIENTE",
  Vendedor: "VENDEDOR",
};

/** Backend -> frontend. */
export function aUsuario(c: ClienteApi): Usuario {
  return {
    id: c.id,
    run: c.run,
    nombre: c.nombre,
    apellidos: c.apellidos,
    correo: c.correo,
    fechaNacimiento: c.fechaNacimiento ?? "",
    tipoUsuario: TIPO_A_FRONTEND[c.tipoUsuario],
    region: c.region,
    comuna: c.comuna,
    direccion: c.direccion,
  };
}

/** Frontend -> backend. */
export function aSolicitud(datos: DatosUsuario) {
  return {
    run: datos.run,
    nombre: datos.nombre,
    apellidos: datos.apellidos,
    correo: datos.correo,
    fechaNacimiento: datos.fechaNacimiento || null,
    tipoUsuario: TIPO_A_BACKEND[datos.tipoUsuario],
    region: datos.region,
    comuna: datos.comuna,
    direccion: datos.direccion,
    // Sin contraseña (undefined) el campo no se envía y el backend conserva la anterior.
    password: datos.password || undefined,
  };
}

// GET /api/clientes
export async function listarClientes(): Promise<Usuario[]> {
  const lista = await http<ClienteApi[]>("/clientes");
  return lista.map(aUsuario);
}

// POST /api/clientes
export async function crearCliente(datos: DatosUsuario): Promise<Usuario> {
  return aUsuario(await http<ClienteApi>("/clientes", { metodo: "POST", cuerpo: aSolicitud(datos) }));
}

// PUT /api/clientes/{id}
export async function actualizarCliente(id: number, datos: DatosUsuario): Promise<Usuario> {
  return aUsuario(await http<ClienteApi>(`/clientes/${id}`, { metodo: "PUT", cuerpo: aSolicitud(datos) }));
}

// DELETE /api/clientes/{id}
export async function eliminarCliente(id: number): Promise<void> {
  await http<void>(`/clientes/${id}`, { metodo: "DELETE" });
}
