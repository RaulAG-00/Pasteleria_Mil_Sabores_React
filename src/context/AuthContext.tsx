import { createContext, useContext, type ReactNode } from "react";
import { useLocalStorage } from "../utils/useLocalStorage";
import { iniciarSesionApi } from "../api/auth";
import { crearCliente } from "../api/clientes";
import type { DatosUsuario, Sesion, Usuario } from "../types";

// Sesión del usuario. Los usuarios viven en la base de datos del backend; aquí solo se
// recuerda quién inició sesión (sin contraseña) en localStorage ("sesion").

interface AuthContextValue {
  sesion: Sesion | null;
  esAdministrador: boolean;
  /** Lanza un ApiError si el correo o la contraseña son incorrectos. */
  iniciarSesion: (correo: string, password: string) => Promise<Usuario>;
  /** Registro público: crea la cuenta como Cliente y deja la sesión iniciada. */
  registrarCliente: (datos: DatosUsuario) => Promise<Usuario>;
  /** Refresca la sesión si el administrador edita su propio usuario. */
  actualizarSesion: (usuario: Usuario) => void;
  cerrarSesion: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

// En la sesión NO se guarda la contraseña.
function sesionDesdeUsuario(usuario: Usuario): Sesion {
  return {
    id: usuario.id,
    run: usuario.run,
    nombre: usuario.nombre,
    apellidos: usuario.apellidos,
    correo: usuario.correo,
    fechaNacimiento: usuario.fechaNacimiento,
    tipoUsuario: usuario.tipoUsuario,
  };
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [guardada, setSesion] = useLocalStorage<Sesion | null>("sesion", null);

  // Una sesión guardada por la versión anterior (sin id del backend) ya no sirve.
  const sesion = guardada && typeof guardada.id === "number" ? guardada : null;
  const esAdministrador = sesion?.tipoUsuario === "Administrador";

  async function iniciarSesion(correo: string, password: string): Promise<Usuario> {
    const usuario = await iniciarSesionApi(correo.trim().toLowerCase(), password);
    setSesion(sesionDesdeUsuario(usuario));
    return usuario;
  }

  async function registrarCliente(datos: DatosUsuario): Promise<Usuario> {
    const usuario = await crearCliente({ ...datos, tipoUsuario: "Cliente" });
    setSesion(sesionDesdeUsuario(usuario));
    return usuario;
  }

  function actualizarSesion(usuario: Usuario): void {
    setSesion(sesionDesdeUsuario(usuario));
  }

  function cerrarSesion(): void {
    setSesion(null);
  }

  const valor: AuthContextValue = {
    sesion,
    esAdministrador,
    iniciarSesion,
    registrarCliente,
    actualizarSesion,
    cerrarSesion,
  };

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const contexto = useContext(AuthContext);
  if (!contexto) throw new Error("useAuth debe usarse dentro de <AuthProvider>");
  return contexto;
}
