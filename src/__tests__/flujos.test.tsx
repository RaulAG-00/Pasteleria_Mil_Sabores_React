import { describe, it, expect, beforeEach, afterEach, vi } from "vitest";
import { render, screen, within, cleanup, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import App from "../App";
import { AvisoProvider } from "../context/AvisoContext";
import { AuthProvider } from "../context/AuthContext";
import { ProductosProvider } from "../context/ProductosContext";
import { CarritoProvider } from "../context/CarritoContext";
import { listarClientes } from "../api/clientes";
import { ApiError } from "../api/http";
import { crearApiFalsa, fabricarToken, type ApiFalsa } from "./fakeApi";
import type { ClienteFalso } from "./fixtures";
import type { ItemCarrito, MensajeContacto, Sesion } from "../types";

// jsdom no implementa estos métodos del navegador (se reemplazan con mocks).
window.scrollTo = vi.fn() as unknown as typeof window.scrollTo;
window.HTMLElement.prototype.scrollIntoView = vi.fn();

// El frontend ahora llama a la API con fetch. En las pruebas se reemplaza por una API
// falsa en memoria (ver fakeApi.ts), así no hace falta tener el backend encendido.
let api: ApiFalsa;

function usarApi(opciones?: Parameters<typeof crearApiFalsa>[0]): void {
  api = crearApiFalsa(opciones);
  vi.stubGlobal("fetch", api.fetch);
}

function montar(ruta = "/") {
  return render(
    <MemoryRouter initialEntries={[ruta]}>
      <AvisoProvider>
        <AuthProvider>
          <ProductosProvider>
            <CarritoProvider>
              <App />
            </CarritoProvider>
          </ProductosProvider>
        </AuthProvider>
      </AvisoProvider>
    </MemoryRouter>
  );
}

// ---------- ayudas ----------
type Usuario = ReturnType<typeof userEvent.setup>;

const cabecera = () => screen.getByRole("banner");

const tarjetaDe = (nombre: string): HTMLElement =>
  screen.getByText(nombre).closest(".producto") as HTMLElement;

const filaDe = (texto: string): HTMLElement =>
  screen.getByText(texto).closest("tr") as HTMLElement;

const leer = <T,>(clave: string): T => JSON.parse(localStorage.getItem(clave) ?? "null") as T;

const textoDe = (selector: string): string =>
  document.querySelector(selector)?.textContent ?? "";

// El catálogo llega desde la API (asíncrono): se espera a que aparezca un producto.
const esperarCatalogo = () => screen.findByText("Pan Sin Gluten");

const pedidosCreados = () => api.peticiones.filter((p) => p.metodo === "POST" && p.ruta === "/pedidos");

async function iniciarSesion(user: Usuario, correo: string, pass: string) {
  await user.click(within(cabecera()).getByText("Iniciar sesión"));
  await user.type(screen.getByLabelText("Correo"), correo);
  await user.type(screen.getByLabelText("Contraseña"), pass);
  await user.click(screen.getByRole("button", { name: "Entrar" }));
  await within(cabecera()).findByText(/^Hola, /); // el login es asíncrono
}

async function agregarDesdeCatalogo(user: Usuario, nombre: string) {
  await user.click(within(tarjetaDe(nombre)).getByRole("button"));
}

beforeEach(() => {
  cleanup();
  localStorage.clear();
  usarApi();
});

afterEach(() => {
  vi.unstubAllGlobals();
});

describe("catálogo y carrito", () => {
  it("el catálogo se carga desde la API: 16 productos en 8 categorías", async () => {
    montar("/productos");
    expect(await screen.findAllByRole("button", { name: /Agregar al carrito/ })).toHaveLength(16);
    const principal = within(screen.getByRole("main"));
    expect(principal.getAllByRole("heading", { level: 2 })).toHaveLength(8);
    expect(api.peticiones[0]).toMatchObject({ metodo: "GET", ruta: "/productos" });
  });

  it("agregar suma al contador, no duplica y respeta el stock (TE002 = 4)", async () => {
    const user = userEvent.setup();
    montar("/productos");
    await esperarCatalogo();
    const boton = within(tarjetaDe("Torta Especial de Boda")).getByRole("button");
    for (let i = 0; i < 6; i++) await user.click(boton);

    expect(within(cabecera()).getByText(/Carrito \(4\)/)).toBeTruthy(); // tope = stock
    await user.click(within(cabecera()).getByText(/Carrito/));
    expect(screen.getAllByText("Torta Especial de Boda")).toHaveLength(1); // una sola línea
    expect(leer<ItemCarrito[]>("carrito")[0].cantidad).toBe(4);
  });

  it("el carrito persiste al recargar (localStorage)", async () => {
    const user = userEvent.setup();
    montar("/productos");
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Pan Sin Gluten");
    cleanup();
    montar("/carrito");
    expect(screen.getByText("Pan Sin Gluten")).toBeTruthy();
  });

  it("el botón − no baja de 1 y Eliminar vacía el carrito", async () => {
    const user = userEvent.setup();
    montar("/productos");
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Pan Sin Gluten");
    await user.click(within(cabecera()).getByText(/Carrito/));
    await user.click(screen.getByLabelText("Disminuir cantidad"));
    expect(leer<ItemCarrito[]>("carrito")[0].cantidad).toBe(1);
    await user.click(screen.getByRole("button", { name: "Eliminar" }));
    expect(screen.getByText("Tu carrito está vacío.")).toBeTruthy();
  });
});

describe("descuentos y compra", () => {
  it("sin sesión: sin descuento, y Comprar manda al login sin llamar al servidor", async () => {
    const user = userEvent.setup();
    montar("/productos");
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Torta Vegana de Chocolate"); // $50.000
    await user.click(within(cabecera()).getByText(/Carrito/));
    expect(textoDe("#total-carrito")).toBe("$50.000");
    expect(textoDe("#nombre-descuento")).toBe("Sin descuento");
    await user.click(screen.getByRole("button", { name: "Comprar" }));
    expect(await screen.findByRole("heading", { name: "Iniciar sesión" })).toBeTruthy();
    expect(pedidosCreados()).toHaveLength(0);
  });

  it("mayor de 50 → FELICES50 (50%)", async () => {
    const user = userEvent.setup();
    montar("/");
    await iniciarSesion(user, "mayor@gmail.com", "1234");
    await user.click(within(cabecera()).getByText(/Productos/));
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Torta Vegana de Chocolate");
    await user.click(within(cabecera()).getByText(/Carrito/));
    expect(textoDe("#descuento-carrito")).toBe("-$25.000");
    expect(textoDe("#total-carrito")).toBe("$25.000");
    expect(textoDe("#nombre-descuento")).toContain("FELICES50");
  });

  it("estudiante @duoc.cl → 20%; la compra crea el pedido en la API y baja el stock", async () => {
    const user = userEvent.setup();
    montar("/");
    await iniciarSesion(user, "alumno@duoc.cl", "duoc1");
    await user.click(within(cabecera()).getByText(/Productos/));
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Torta Vegana de Chocolate");
    await user.click(within(cabecera()).getByText(/Carrito/));
    expect(textoDe("#total-carrito")).toBe("$40.000");
    await user.click(screen.getByRole("button", { name: "Comprar" }));

    expect(await screen.findByText("Tu carrito está vacío.")).toBeTruthy();
    // El frontend envió el cliente y los ids de producto que espera el backend...
    expect(pedidosCreados()[0].cuerpo).toEqual({ clienteId: 3, items: [{ productoId: 13, cantidad: 1 }] });
    // ...y el servidor calculó el descuento y descontó el stock (7 - 1).
    expect(api.pedidos[0]).toMatchObject({ clienteId: 3, descuentoPorcentaje: 20, total: 40000 });
    expect(api.productos.find((p) => p.codigo === "PV001")?.stock).toBe(6);
    expect(await screen.findByText("Compra realizada por $40.000.")).toBeTruthy();
  });

  it("@profesor.duoc.cl NO recibe el 20%", async () => {
    const user = userEvent.setup();
    const profesor: ClienteFalso = {
      id: 5, run: "55.555.555-5", nombre: "Prof", apellidos: "X", correo: "p@profesor.duoc.cl",
      fechaNacimiento: "1990-01-01", tipoUsuario: "CLIENTE", region: "a", comuna: "b",
      direccion: "c", password: "1234",
    };
    usarApi({ clientesExtra: [profesor] });
    montar("/");
    await iniciarSesion(user, "p@profesor.duoc.cl", "1234");
    await user.click(within(cabecera()).getByText(/Productos/));
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Torta Vegana de Chocolate");
    await user.click(within(cabecera()).getByText(/Carrito/));
    expect(textoDe("#total-carrito")).toBe("$50.000");
  });

  it("si el servidor rechaza la compra por stock, avisa y el carrito se conserva", async () => {
    const user = userEvent.setup();
    montar("/");
    await iniciarSesion(user, "alumno@duoc.cl", "duoc1");
    await user.click(within(cabecera()).getByText(/Productos/));
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Torta Vegana de Chocolate");
    await user.click(within(cabecera()).getByText(/Carrito/));

    // Otra persona compra la última unidad mientras tanto: el frontend aún ve stock 7.
    const producto = api.productos.find((p) => p.codigo === "PV001");
    if (producto) producto.stock = 0;

    await user.click(screen.getByRole("button", { name: "Comprar" }));
    expect(await screen.findByText(/Stock insuficiente de Torta Vegana de Chocolate/)).toBeTruthy();
    expect(leer<ItemCarrito[]>("carrito")).toHaveLength(1);
    expect(api.pedidos).toHaveLength(0);
  });
});

describe("registro, login y admin", () => {
  it("login con clave incorrecta muestra el error que devuelve el servidor (401)", async () => {
    const user = userEvent.setup();
    montar("/login");
    await user.type(screen.getByLabelText("Correo"), "cliente@gmail.com");
    await user.type(screen.getByLabelText("Contraseña"), "mala");
    await user.click(screen.getByRole("button", { name: "Entrar" }));
    expect(await screen.findByText("Correo o contraseña incorrectos.")).toBeTruthy();
  });

  it("login rechaza correos de otros dominios sin llamar al servidor", async () => {
    const user = userEvent.setup();
    montar("/login");
    await user.type(screen.getByLabelText("Correo"), "x@hotmail.com");
    await user.type(screen.getByLabelText("Contraseña"), "1234");
    await user.click(screen.getByRole("button", { name: "Entrar" }));
    expect(screen.getByText(/Solo se permiten correos/)).toBeTruthy();
    expect(api.peticiones.some((p) => p.ruta === "/auth/login")).toBe(false);
  });

  it("registro: RUN inválido → error; RUN válido → crea Cliente en la API y abre sesión", async () => {
    const user = userEvent.setup();
    montar("/registro");
    const escribirRun = async (run: string) => {
      await user.clear(screen.getByLabelText("RUN"));
      await user.type(screen.getByLabelText("RUN"), run);
    };
    await escribirRun("12.345.678-9");
    await user.type(screen.getByLabelText("Correo"), "nuevo@gmail.com");
    await user.type(screen.getByLabelText("Nombre"), "Nora");
    await user.type(screen.getByLabelText("Apellidos"), "Prueba");
    await user.selectOptions(screen.getByLabelText("Región"), "Valparaíso");
    await user.selectOptions(screen.getByLabelText("Comuna"), "Quilpué");
    await user.type(screen.getByLabelText("Dirección"), "Calle 1");
    await user.type(screen.getByLabelText("Contraseña"), "abcd");
    await user.click(screen.getByRole("button", { name: "Registrarme" }));
    expect(screen.getByText(/RUN chileno válido/)).toBeTruthy();
    expect(api.peticiones.some((p) => p.ruta === "/auth/registro")).toBe(false); // no llegó al servidor

    await escribirRun("12.345.678-5");
    await user.click(screen.getByRole("button", { name: "Registrarme" }));
    await waitFor(() => expect(within(cabecera()).getByText("Hola, Nora")).toBeTruthy());

    const nuevo = api.clientes.find((c) => c.correo === "nuevo@gmail.com");
    expect(nuevo?.tipoUsuario).toBe("CLIENTE");
    expect(nuevo?.run).toBe("12.345.678-5");
    const sesion = leer<Sesion & { password?: string }>("sesion");
    expect(sesion.id).toBe(nuevo?.id); // la sesión guarda el id del backend
    expect(sesion.password).toBeUndefined();
    // El registro usa /auth/registro (público) y deja guardado el token que entregó el servidor.
    expect(api.peticiones.some((p) => p.metodo === "POST" && p.ruta === "/clientes")).toBe(false);
    expect(api.peticiones.find((p) => p.ruta === "/auth/registro")?.autorizacion).toBeUndefined();
    expect(localStorage.getItem("token")).toMatch(/^[\w-]+\.[\w-]+\.[\w-]+$/);
  });

  it("registro: un correo ya existente se rechaza (409)", async () => {
    const user = userEvent.setup();
    montar("/registro");
    await user.type(screen.getByLabelText("RUN"), "12.345.678-5");
    await user.type(screen.getByLabelText("Correo"), "cliente@gmail.com");
    await user.type(screen.getByLabelText("Nombre"), "N");
    await user.type(screen.getByLabelText("Apellidos"), "P");
    await user.selectOptions(screen.getByLabelText("Región"), "Maule");
    await user.selectOptions(screen.getByLabelText("Comuna"), "Talca");
    await user.type(screen.getByLabelText("Dirección"), "d");
    await user.type(screen.getByLabelText("Contraseña"), "abcd");
    await user.click(screen.getByRole("button", { name: "Registrarme" }));
    expect(await screen.findByText("Ya existe un cliente con ese correo.")).toBeTruthy();
  });

  it("cambiar la región reinicia la comuna", async () => {
    const user = userEvent.setup();
    montar("/registro");
    await user.selectOptions(screen.getByLabelText("Región"), "Maule");
    await user.selectOptions(screen.getByLabelText("Comuna"), "Talca");
    await user.selectOptions(screen.getByLabelText("Región"), "Aysén");
    expect((screen.getByLabelText("Comuna") as HTMLSelectElement).value).toBe("");
  });

  it("/admin sin ser administrador redirige al login", () => {
    montar("/admin");
    expect(screen.getByRole("heading", { name: "Iniciar sesión" })).toBeTruthy();
  });

  it("una sesión guardada por la versión anterior (sin id) se descarta", () => {
    localStorage.setItem("sesion", JSON.stringify({ nombre: "Viejo", tipoUsuario: "Administrador" }));
    montar("/admin");
    expect(screen.getByRole("heading", { name: "Iniciar sesión" })).toBeTruthy();
  });

  it("cliente no ve el link Admin; el administrador crea, edita y elimina usuarios en la API", async () => {
    const user = userEvent.setup();
    montar("/");
    await iniciarSesion(user, "cliente@gmail.com", "1234");
    expect(within(cabecera()).queryByText("Admin")).toBeNull();
    await user.click(within(cabecera()).getByText("Cerrar sesión"));
    expect(within(cabecera()).getByText("Iniciar sesión")).toBeTruthy();

    await iniciarSesion(user, "admin@gmail.com", "admin1");
    expect(await screen.findByRole("heading", { name: "Usuarios" })).toBeTruthy(); // admin → /admin
    await waitFor(() => expect(screen.getAllByRole("row")).toHaveLength(5)); // cabecera + 4

    // crear un Vendedor
    await user.type(screen.getByLabelText("RUN"), "9.999.999-3");
    await user.type(screen.getByLabelText("Correo"), "vende@gmail.com");
    await user.type(screen.getByLabelText("Nombre"), "Vera");
    await user.type(screen.getByLabelText("Apellidos"), "Vendedora");
    await user.selectOptions(screen.getByLabelText("Tipo de usuario"), "Vendedor");
    await user.selectOptions(screen.getByLabelText("Región"), "Maule");
    await user.selectOptions(screen.getByLabelText("Comuna"), "Talca");
    await user.type(screen.getByLabelText("Dirección"), "Calle 2");
    await user.type(screen.getByLabelText("Contraseña"), "vv11");
    await user.click(screen.getByRole("button", { name: "Crear usuario" }));
    await waitFor(() => expect(screen.getAllByRole("row")).toHaveLength(6));
    expect(screen.getByText("vende@gmail.com")).toBeTruthy();
    // El tipo viaja al backend en mayúsculas.
    expect(api.clientes.find((c) => c.correo === "vende@gmail.com")?.tipoUsuario).toBe("VENDEDOR");

    // editar sin tocar la contraseña → no se envía y el backend conserva la anterior
    await user.click(within(filaDe("vende@gmail.com")).getByRole("button", { name: "Editar" }));
    expect(screen.getByRole("heading", { name: "Editar usuario" })).toBeTruthy();
    await user.clear(screen.getByLabelText("Nombre"));
    await user.type(screen.getByLabelText("Nombre"), "Valeria");
    await user.click(screen.getByRole("button", { name: "Actualizar usuario" }));
    await waitFor(() => expect(api.clientes.find((c) => c.correo === "vende@gmail.com")?.nombre).toBe("Valeria"));
    expect(api.clientes.find((c) => c.correo === "vende@gmail.com")?.password).toBe("vv11");
    expect(api.peticiones.find((p) => p.metodo === "PUT")?.cuerpo).not.toHaveProperty("password");
    expect(await screen.findByRole("heading", { name: "Crear usuario" })).toBeTruthy();

    // eliminar a otro usuario funciona; eliminarse a sí mismo se bloquea
    await user.click(within(filaDe("vende@gmail.com")).getByRole("button", { name: "Eliminar" }));
    await waitFor(() => expect(screen.queryByText("vende@gmail.com")).toBeNull());
    await user.click(within(filaDe("admin@gmail.com")).getByRole("button", { name: "Eliminar" }));
    expect(await screen.findByText("No puedes eliminar tu propio usuario.")).toBeTruthy();
    expect(screen.getByText("admin@gmail.com")).toBeTruthy();
  });
});

describe("JWT: token de sesión", () => {
  it("el login guarda el token y lo envía en las peticiones protegidas", async () => {
    const user = userEvent.setup();
    montar("/");
    await iniciarSesion(user, "alumno@duoc.cl", "duoc1");
    const token = localStorage.getItem("token");
    expect(token).toBeTruthy();
    // El token no se envía al iniciar sesión (todavía no existe)...
    expect(api.peticiones.find((p) => p.ruta === "/auth/login")?.autorizacion).toBeUndefined();

    await user.click(within(cabecera()).getByText(/Productos/));
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Torta Vegana de Chocolate");
    await user.click(within(cabecera()).getByText(/Carrito/));
    await user.click(screen.getByRole("button", { name: "Comprar" }));
    expect(await screen.findByText("Compra realizada por $40.000.")).toBeTruthy();

    // ...pero sí viaja en cada petición protegida, como "Bearer <token>".
    expect(pedidosCreados()[0].autorizacion).toBe(`Bearer ${token}`);
  });

  it("sin sesión el catálogo se pide sin cabecera Authorization", async () => {
    montar("/productos");
    await esperarCatalogo();
    expect(api.peticiones[0]).toMatchObject({ metodo: "GET", ruta: "/productos" });
    expect(api.peticiones[0].autorizacion).toBeUndefined();
  });

  it("login y registro nunca envían el token, aunque haya uno guardado", async () => {
    const user = userEvent.setup();
    localStorage.setItem("token", fabricarToken({ id: 2, correo: "cliente@gmail.com", tipoUsuario: "CLIENTE" }));
    montar("/login");
    await user.type(screen.getByLabelText("Correo"), "alumno@duoc.cl");
    await user.type(screen.getByLabelText("Contraseña"), "duoc1");
    await user.click(screen.getByRole("button", { name: "Entrar" }));
    await within(cabecera()).findByText(/^Hola, /);
    expect(api.peticiones.find((p) => p.ruta === "/auth/login")?.autorizacion).toBeUndefined();
  });

  it("cerrar sesión borra el token", async () => {
    const user = userEvent.setup();
    montar("/");
    await iniciarSesion(user, "cliente@gmail.com", "1234");
    expect(localStorage.getItem("token")).toBeTruthy();
    await user.click(within(cabecera()).getByText("Cerrar sesión"));
    expect(localStorage.getItem("token")).toBeNull();
    expect(localStorage.getItem("sesion")).toBeNull();
  });

  it("un token vencido no se envía y se elimina", async () => {
    localStorage.setItem("token", fabricarToken({ id: 2, correo: "cliente@gmail.com", tipoUsuario: "CLIENTE" }, -5));
    montar("/productos");
    await esperarCatalogo();
    expect(api.peticiones[0].autorizacion).toBeUndefined();
    expect(localStorage.getItem("token")).toBeNull();
  });

  it("una sesión guardada cuyo token ya venció se cierra con un aviso", async () => {
    const cliente = { id: 2, correo: "cliente@gmail.com", tipoUsuario: "CLIENTE" as const };
    localStorage.setItem("token", fabricarToken(cliente, -5));
    localStorage.setItem("sesion", JSON.stringify({
      id: 2, run: "22.222.222-2", nombre: "Carlos", apellidos: "Cliente",
      correo: "cliente@gmail.com", fechaNacimiento: "1992-07-20", tipoUsuario: "Cliente",
    }));
    montar("/");
    expect(await screen.findByText("Tu sesión expiró. Inicia sesión nuevamente.")).toBeTruthy();
    expect(within(cabecera()).getByText("Iniciar sesión")).toBeTruthy();
    expect(localStorage.getItem("sesion")).toBeNull();
    expect(localStorage.getItem("token")).toBeNull();
  });

  it("si el servidor responde 401 mientras hay sesión, se cierra la sesión y se conserva el carrito", async () => {
    const user = userEvent.setup();
    montar("/");
    await iniciarSesion(user, "alumno@duoc.cl", "duoc1");
    await user.click(within(cabecera()).getByText(/Productos/));
    await esperarCatalogo();
    await agregarDesdeCatalogo(user, "Torta Vegana de Chocolate");
    await user.click(within(cabecera()).getByText(/Carrito/));

    // El token vence mientras la persona tiene la página abierta.
    localStorage.setItem("token", fabricarToken({ id: 3, correo: "alumno@duoc.cl", tipoUsuario: "CLIENTE" }, -1));
    await user.click(screen.getByRole("button", { name: "Comprar" }));

    await waitFor(() => expect(within(cabecera()).getByText("Iniciar sesión")).toBeTruthy());
    expect(localStorage.getItem("token")).toBeNull();
    expect(localStorage.getItem("sesion")).toBeNull();
    expect(leer<ItemCarrito[]>("carrito")).toHaveLength(1); // la compra no se pierde
    expect(api.pedidos).toHaveLength(0);
  });

  it("un 403 (rol insuficiente) NO cierra la sesión", async () => {
    const user = userEvent.setup();
    montar("/");
    await iniciarSesion(user, "cliente@gmail.com", "1234");

    // Un cliente intenta listar los usuarios: solo lo puede hacer el administrador.
    await expect(listarClientes()).rejects.toMatchObject({ status: 403 });
    await expect(listarClientes()).rejects.toBeInstanceOf(ApiError);
    expect(within(cabecera()).getByText(/^Hola, /)).toBeTruthy();
    expect(localStorage.getItem("token")).toBeTruthy();
  });
});

describe("otras páginas y errores de conexión", () => {
  it("si el servidor no responde, el catálogo muestra un mensaje claro", async () => {
    vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("Failed to fetch")));
    montar("/productos");
    expect(await screen.findByText(/No se pudo conectar con el servidor/)).toBeTruthy();
  });

  it("contacto valida y guarda el mensaje", async () => {
    const user = userEvent.setup();
    montar("/contacto");
    await user.click(screen.getByRole("button", { name: "Enviar mensaje" }));
    expect(screen.getByText("El nombre es obligatorio.")).toBeTruthy();
    expect(screen.getByText("El comentario es obligatorio.")).toBeTruthy();
    await user.type(screen.getByLabelText("Nombre"), "Ana");
    await user.type(screen.getByLabelText("Comentario"), "Hola");
    expect(screen.getByText("4 / 500")).toBeTruthy();
    await user.click(screen.getByRole("button", { name: "Enviar mensaje" }));
    expect(leer<MensajeContacto[]>("mensajesContacto")).toHaveLength(1);
    expect(screen.getByText("0 / 500")).toBeTruthy();
  });

  it("detalle de producto y producto inexistente", async () => {
    montar("/producto/PV001");
    expect(await screen.findByRole("heading", { name: "Torta Vegana de Chocolate" })).toBeTruthy();
    cleanup();
    montar("/producto/NOEXISTE");
    expect(await screen.findByText("No encontramos este producto.")).toBeTruthy();
  });

  it("home: las categorías enlazan a /productos?categoria=… y la sección existe", async () => {
    montar("/");
    const enlace = screen.getByText("Vegana").closest("a");
    expect(enlace?.getAttribute("href")).toContain("/productos?categoria=vegana");
    cleanup();
    montar("/productos?categoria=vegana");
    await waitFor(() => expect(document.getElementById("vegana")).toBeTruthy());
  });

  it("nosotros y blogs renderizan; el footer solo aparece en las páginas que corresponde", () => {
    montar("/blogs");
    expect(screen.getByText(/Alfajores Chilenos/)).toBeTruthy();
    expect(document.querySelector("footer")).toBeTruthy();
    cleanup();
    montar("/carrito");
    expect(document.querySelector("footer")).toBeNull();
  });
});
