// Preparación de las pruebas: se ejecuta antes de cada archivo de pruebas
// (se registra en vite.config.ts con `setupFiles`).
//
// Las versiones recientes de Node (por ejemplo la 25) traen su propio `localStorage`
// experimental, que no funciona sin la opción --localstorage-file y tapa al `localStorage`
// de jsdom (el navegador simulado). Resultado: `localStorage` llega como undefined y todas
// las pruebas fallan. Si el que hay no sirve, se instala uno en memoria.

function almacenamientoEnMemoria(): Storage {
  const datos = new Map<string, string>();
  return {
    get length() {
      return datos.size;
    },
    clear: () => datos.clear(),
    getItem: (clave) => datos.get(clave) ?? null,
    key: (indice) => [...datos.keys()][indice] ?? null,
    removeItem: (clave) => {
      datos.delete(clave);
    },
    setItem: (clave, valor) => {
      datos.set(clave, String(valor));
    },
  };
}

function localStorageFunciona(): boolean {
  try {
    return typeof localStorage?.getItem === "function";
  } catch {
    return false;
  }
}

if (!localStorageFunciona()) {
  // defineProperty (y no vi.stubGlobal) para que vi.unstubAllGlobals() no lo quite.
  Object.defineProperty(globalThis, "localStorage", {
    value: almacenamientoEnMemoria(),
    configurable: true,
    writable: true,
  });
}

export {};
