import { createContext, useContext, useEffect, type ReactNode } from "react";
import { useLocalStorage } from "../utils/useLocalStorage";
import { useAviso } from "./AvisoContext";
import { iniciarSesionApi, registrarApi } from "../api/auth";
import { borrarToken, guardarToken, hayTokenVigente, SESION_EXPIRADA } from "../api/token";
import type { DatosUsuario, Sesion, Usuario } from "../types";

// Sesión del usuario. Los usuarios viven en la base de datos del backend; aquí solo se
// recuerda quién inició sesión (sin contraseña) en localStorage ("sesion") y el token JWT
// que entregó el backend ("token", ver api/token.ts), que viaja en cada petición protegida.

interface AuthContextValue {
  sesion: Sesion | null;
  esAdministrador: boolean;
  /** Lanza un ApiError si el correo o la contraseña son incorrectos. */
  iniciarSesion: (correo: string, password: string) => Promise<Usuario>;
  /** Registro público (POST /api/auth/registro): crea la cuenta como Cliente y deja la sesión iniciada. */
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
  const { mostrarAviso } = useAviso();

  // Una sesión guardada por la versión anterior (sin id del backend) ya no sirve, y tampoco
  // la que no tiene un token vigente (venció, o se borró el token).
  const formatoActual = guardada !== null && typeof guardada.id === "number";
  const sesion = formatoActual && hayTokenVigente() ? guardada : null;
  const esAdministrador = sesion?.tipoUsuario === "Administrador";

  // Había una sesión guardada pero ya no es válida: se limpia y, si era de este formato, se avisa.
  useEffect(() => {
    if (guardada !== null && sesion === null) {
      setSesion(null);
      if (formatoActual) mostrarAviso("Tu sesión expiró. Inicia sesión nuevamente.", "error");
    }
  }, [guardada, sesion, formatoActual, setSesion, mostrarAviso]);

  // El servidor respondió 401 a una petición con token (ver api/http.ts): se cierra la sesión.
  useEffect(() => {
    function alExpirar(): void {
      setSesion(null);
      mostrarAviso("Tu sesión expiró. Inicia sesión nuevamente.", "error");
    }
    window.addEventListener(SESION_EXPIRADA, alExpirar);
    return () => window.removeEventListener(SESION_EXPIRADA, alExpirar);
  }, [setSesion, mostrarAviso]);

  async function iniciarSesion(correo: string, password: string): Promise<Usuario> {
    const { usuario, token } = await iniciarSesionApi(correo.trim().toLowerCase(), password);
    guardarToken(token);
    setSesion(sesionDesdeUsuario(usuario));
    return usuario;
  }

  async function registrarCliente(datos: DatosUsuario): Promise<Usuario> {
    const { usuario, token } = await registrarApi({ ...datos, tipoUsuario: "Cliente" });
    guardarToken(token);
    setSesion(sesionDesdeUsuario(usuario));
    return usuario;
  }

  function actualizarSesion(usuario: Usuario): void {
    setSesion(sesionDesdeUsuario(usuario));
  }

  function cerrarSesion(): void {
    borrarToken();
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
