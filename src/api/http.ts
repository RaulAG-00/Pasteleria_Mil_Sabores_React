import { API_URL } from "./config";
import { avisarSesionExpirada, hayTokenGuardado, leerToken } from "./token";

/** Error devuelto por el backend (o por la falta de conexión con él). */
export class ApiError extends Error {
  /** Código HTTP (404, 409…). 0 significa que no hubo conexión con el servidor. */
  readonly status: number;
  /** Detalle por campo cuando el backend rechaza datos inválidos (400). */
  readonly errores: Record<string, string>;

  constructor(status: number, mensaje: string, errores: Record<string, string> = {}) {
    super(mensaje);
    this.name = "ApiError";
    this.status = status;
    this.errores = errores;
  }
}

interface Opciones {
  metodo?: "GET" | "POST" | "PUT" | "DELETE";
  cuerpo?: unknown;
  /** true = no enviar el token (login y registro, que son los que lo entregan). */
  publica?: boolean;
}

/**
 * Hace una petición al backend y devuelve el JSON ya convertido.
 * Si hay una sesión iniciada, agrega el token en la cabecera "Authorization: Bearer ...".
 * Si el servidor responde con error lanza un ApiError con su mensaje.
 */
export async function http<T>(
  ruta: string,
  { metodo = "GET", cuerpo, publica = false }: Opciones = {}
): Promise<T> {
  const cabeceras: Record<string, string> = {};
  if (cuerpo !== undefined) cabeceras["Content-Type"] = "application/json";
  // Se anota si había sesión ANTES de leer el token: leerToken descarta los tokens vencidos.
  const habiaSesion = !publica && hayTokenGuardado();
  const token = publica ? null : leerToken();
  if (token) cabeceras["Authorization"] = `Bearer ${token}`;

  let respuesta: Response;
  try {
    respuesta = await fetch(`${API_URL}${ruta}`, {
      method: metodo,
      headers: Object.keys(cabeceras).length > 0 ? cabeceras : undefined,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
    });
  } catch {
    throw new ApiError(0, "No se pudo conectar con el servidor. Revisa que el backend esté encendido.");
  }

  // 204 = "sin contenido" (así responde un DELETE exitoso).
  if (respuesta.status === 204) return undefined as T;

  const datos: unknown = await respuesta.json().catch(() => null);

  // 401 con una sesión iniciada = el token venció o ya no es válido: se cierra la sesión.
  // (Un 403 es distinto: el usuario sí inició sesión pero su rol no alcanza; la sesión sigue.)
  if (respuesta.status === 401 && habiaSesion) avisarSesionExpirada();

  if (!respuesta.ok) {
    const error = (datos ?? {}) as { mensaje?: string; errores?: Record<string, string> };
    throw new ApiError(
      respuesta.status,
      error.mensaje ?? "El servidor respondió con un error inesperado.",
      error.errores ?? {}
    );
  }
  return datos as T;
}

/** Convierte cualquier error en un texto para mostrarle al usuario. */
export function mensajeDeError(error: unknown): string {
  if (error instanceof ApiError) {
    const detalles = Object.values(error.errores);
    return detalles.length > 0 ? detalles.join(" ") : error.message;
  }
  return "Ocurrió un error inesperado.";
}
