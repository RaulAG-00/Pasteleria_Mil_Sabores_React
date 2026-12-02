import { useCallback, useEffect, useState } from "react";
import FormularioUsuario from "../components/FormularioUsuario";
import { useAuth } from "../context/AuthContext";
import { useAviso } from "../context/AvisoContext";
import { actualizarCliente, crearCliente, eliminarCliente, listarClientes } from "../api/clientes";
import { mensajeDeError } from "../api/http";
import type { DatosUsuario, Usuario } from "../types";

// Panel de administración de usuarios: listar, crear, editar y eliminar contra la API.
// La ruta está protegida por <RutaAdmin> en App.tsx.
export default function Admin() {
  const { sesion, actualizarSesion } = useAuth();
  const { mostrarAviso } = useAviso();

  const [usuarios, setUsuarios] = useState<Usuario[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState("");

  // Usuario que se está editando (null = creando uno nuevo).
  const [editando, setEditando] = useState<Usuario | null>(null);
  // Cambiar la `key` reinicia el formulario (lo deja vacío o con otro usuario).
  const [claveForm, setClaveForm] = useState(0);

  const cargar = useCallback(async (): Promise<void> => {
    try {
      setUsuarios(await listarClientes());
      setError("");
    } catch (e) {
      setError(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => {
    void cargar();
  }, [cargar]);

  function reiniciarFormulario(usuario: Usuario | null = null): void {
    setEditando(usuario);
    setClaveForm((k) => k + 1);
  }

  // Devuelve el error del servidor (por ejemplo correo duplicado) o "" si se guardó.
  async function guardar(datos: DatosUsuario): Promise<string> {
    try {
      const guardado = editando
        ? await actualizarCliente(editando.id, datos)
        : await crearCliente(datos);

      // Si el administrador se edita a sí mismo, la sesión refleja el cambio.
      if (editando && sesion?.id === guardado.id) actualizarSesion(guardado);

      mostrarAviso(editando ? "Usuario actualizado." : "Usuario creado.", "ok");
      reiniciarFormulario();
      await cargar();
      return "";
    } catch (e) {
      return mensajeDeError(e);
    }
  }

  function editar(usuario: Usuario): void {
    reiniciarFormulario(usuario);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function eliminar(usuario: Usuario): Promise<void> {
    if (sesion?.id === usuario.id) {
      mostrarAviso("No puedes eliminar tu propio usuario.", "error");
      return;
    }
    try {
      await eliminarCliente(usuario.id);
      mostrarAviso("Usuario eliminado.", "ok");
      if (editando && editando.id === usuario.id) reiniciarFormulario();
      await cargar();
    } catch (e) {
      mostrarAviso(mensajeDeError(e), "error");
    }
  }

  return (
    <main className="admin-pagina">
      <h1 className="titulo-principal">Usuarios</h1>
      <p className="texto-formulario">
        Listar, crear, editar y eliminar usuarios. Mismos campos que el registro público.
      </p>

      <section className="formulario-pagina ancho">
        <h2>{editando ? "Editar usuario" : "Crear usuario"}</h2>
        <FormularioUsuario
          key={claveForm}
          esAdmin
          usuario={editando}
          onGuardar={guardar}
          onCancelar={() => reiniciarFormulario()}
          textoBoton={editando ? "Actualizar usuario" : "Crear usuario"}
        />
      </section>

      <section className="tabla-contenedor">
        <h2>Listado de usuarios</h2>
        {cargando && <p className="texto-formulario">Cargando usuarios...</p>}
        {!cargando && error && <p className="error-campo" role="alert">{error}</p>}
        <div className="tabla-scroll">
          <table id="tabla-usuarios" className="tabla-admin">
            <thead>
              <tr>
                <th>RUN</th>
                <th>Nombre</th>
                <th>Correo</th>
                <th>Tipo</th>
                <th>Comuna</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {usuarios.map((u) => (
                <tr key={u.id}>
                  <td>{u.run}</td>
                  <td>{u.nombre} {u.apellidos}</td>
                  <td>{u.correo}</td>
                  <td>{u.tipoUsuario}</td>
                  <td>{u.comuna}</td>
                  <td>
                    <button type="button" className="btn btn-pequeno" onClick={() => editar(u)}>
                      Editar
                    </button>
                    <button type="button" className="btn btn-pequeno btn-eliminar" onClick={() => void eliminar(u)}>
                      Eliminar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </main>
  );
}
