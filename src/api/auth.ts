import type { Usuario } from "../types";
import { aUsuario, type ClienteApi } from "./clientes";
import { http } from "./http";

// POST /api/auth/login  -> los datos del cliente (401 si el correo o la clave son incorrectos)
export async function iniciarSesionApi(correo: string, password: string): Promise<Usuario> {
  const cliente = await http<ClienteApi>("/auth/login", {
    metodo: "POST",
    cuerpo: { correo, password },
  });
  return aUsuario(cliente);
}
