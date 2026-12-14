import type { DatosUsuario, Usuario } from "../types";
import { aSolicitud, aUsuario, type ClienteApi } from "./clientes";
import { http } from "./http";

/** Respuesta de login y registro: los datos del cliente más el token JWT. */
interface RespuestaAuth extends ClienteApi {
  token: string;
  tipoToken: string;
  expiraEnSegundos: number;
}

/** Lo que devuelven login y registro, ya convertido al formato del frontend. */
export interface SesionIniciada {
  usuario: Usuario;
  token: string;
}

function aSesionIniciada(respuesta: RespuestaAuth): SesionIniciada {
  return { usuario: aUsuario(respuesta), token: respuesta.token };
}

// POST /api/auth/login  -> token + datos del cliente (401 si el correo o la clave son incorrectos)
export async function iniciarSesionApi(correo: string, password: string): Promise<SesionIniciada> {
  const respuesta = await http<RespuestaAuth>("/auth/login", {
    metodo: "POST",
    cuerpo: { correo, password },
    publica: true,
  });
  return aSesionIniciada(respuesta);
}

// POST /api/auth/registro  -> crea la cuenta como Cliente y devuelve token + datos (409 si ya existe)
export async function registrarApi(datos: DatosUsuario): Promise<SesionIniciada> {
  const respuesta = await http<RespuestaAuth>("/auth/registro", {
    metodo: "POST",
    cuerpo: aSolicitud(datos),
    publica: true,
  });
  return aSesionIniciada(respuesta);
}
