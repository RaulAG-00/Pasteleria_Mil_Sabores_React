// Manejo del token JWT que entrega el backend al iniciar sesión o registrarse.
// Se guarda en localStorage (clave "token") para que la sesión sobreviva a recargar la página.

const CLAVE = "token";

/** Evento que se emite cuando el servidor rechaza el token (venció o no es válido). */
export const SESION_EXPIRADA = "sesion-expirada";

/** Datos que el backend escribe dentro del token (solo los que usa el frontend). */
interface ContenidoToken {
  /** Momento en que vence, en segundos desde 1970. */
  exp?: number;
}

/** Lee el contenido (payload) del token SIN verificar la firma: eso solo lo puede hacer el servidor. */
function leerContenido(token: string): ContenidoToken | null {
  try {
    const parte = token.split(".")[1];
    if (!parte) return null;
    // JWT usa base64 "seguro para URL": se vuelve al base64 normal antes de decodificar.
    const base64 = parte.replace(/-/g, "+").replace(/_/g, "/");
    return JSON.parse(atob(base64)) as ContenidoToken;
  } catch {
    return null;
  }
}

/** true si el token tiene fecha de expiración y todavía no ha pasado. */
export function tokenVigente(token: string): boolean {
  const contenido = leerContenido(token);
  return typeof contenido?.exp === "number" && contenido.exp * 1000 > Date.now();
}

export function guardarToken(token: string): void {
  try {
    localStorage.setItem(CLAVE, token);
  } catch {
    // localStorage lleno o bloqueado: no se puede recordar la sesión.
  }
}

export function borrarToken(): void {
  try {
    localStorage.removeItem(CLAVE);
  } catch {
    // nada que hacer
  }
}

/** Devuelve el token guardado, o null si no hay ninguno o ya venció (en ese caso lo elimina). */
export function leerToken(): string | null {
  try {
    const token = localStorage.getItem(CLAVE);
    if (!token) return null;
    if (!tokenVigente(token)) {
      borrarToken();
      return null;
    }
    return token;
  } catch {
    return null;
  }
}

/** true si hay un token guardado (aunque ya haya vencido). No modifica nada. */
export function hayTokenGuardado(): boolean {
  try {
    return localStorage.getItem(CLAVE) !== null;
  } catch {
    return false;
  }
}

/** true si hay un token guardado y todavía no vence. A diferencia de leerToken, no lo elimina. */
export function hayTokenVigente(): boolean {
  try {
    const token = localStorage.getItem(CLAVE);
    return token !== null && tokenVigente(token);
  } catch {
    return false;
  }
}

/** Avisa a la aplicación que la sesión terminó para que cierre la sesión y pida iniciar otra. */
export function avisarSesionExpirada(): void {
  borrarToken();
  window.dispatchEvent(new Event(SESION_EXPIRADA));
}
