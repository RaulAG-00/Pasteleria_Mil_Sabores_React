import type { Producto } from "../types";
import { http } from "./http";

// En la base de datos la imagen y la descripción pueden estar vacías (null).
interface ProductoApi extends Omit<Producto, "imagen" | "descripcion"> {
  imagen: string | null;
  descripcion: string | null;
}

// GET /api/productos
export async function listarProductos(): Promise<Producto[]> {
  const lista = await http<ProductoApi[]>("/productos");
  return lista.map((p) => ({ ...p, imagen: p.imagen ?? "", descripcion: p.descripcion ?? "" }));
}
