import { API_URL } from "./config";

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
}

/**
 * Hace una petición al backend y devuelve el JSON ya convertido.
 * Si el servidor responde con error lanza un ApiError con su mensaje.
 */
export async function http<T>(ruta: string, { metodo = "GET", cuerpo }: Opciones = {}): Promise<T> {
  let respuesta: Response;
  try {
    respuesta = await fetch(`${API_URL}${ruta}`, {
      method: metodo,
      headers: cuerpo !== undefined ? { "Content-Type": "application/json" } : undefined,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
    });
  } catch {
    throw new ApiError(0, "No se pudo conectar con el servidor. Revisa que el backend esté encendido.");
  }

  // 204 = "sin contenido" (así responde un DELETE exitoso).
  if (respuesta.status === 204) return undefined as T;

  const datos: unknown = await respuesta.json().catch(() => null);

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
