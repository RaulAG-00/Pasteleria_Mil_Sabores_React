import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from "react";
import { listarProductos } from "../api/productos";
import { mensajeDeError } from "../api/http";
import type { Producto } from "../types";

// Catálogo con stock. Se carga desde el backend al abrir la aplicación y se vuelve a
// cargar después de cada compra, para mostrar el stock que quedó en la base de datos.

interface ProductosContextValue {
  productos: Producto[];
  /** true mientras llega la primera respuesta del servidor. */
  cargando: boolean;
  /** Mensaje si no se pudo cargar el catálogo; vacío si todo está bien. */
  error: string;
  obtenerProducto: (codigo: string) => Producto | undefined;
  recargar: () => Promise<void>;
}

const ProductosContext = createContext<ProductosContextValue | null>(null);

export function ProductosProvider({ children }: { children: ReactNode }) {
  const [productos, setProductos] = useState<Producto[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState("");

  const recargar = useCallback(async (): Promise<void> => {
    try {
      setProductos(await listarProductos());
      setError("");
    } catch (e) {
      setError(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => {
    void recargar();
  }, [recargar]);

  function obtenerProducto(codigo: string): Producto | undefined {
    return productos.find((p) => p.codigo === codigo);
  }

  return (
    <ProductosContext.Provider value={{ productos, cargando, error, obtenerProducto, recargar }}>
      {children}
    </ProductosContext.Provider>
  );
}

export function useProductos(): ProductosContextValue {
  const contexto = useContext(ProductosContext);
  if (!contexto) throw new Error("useProductos debe usarse dentro de <ProductosProvider>");
  return contexto;
}
