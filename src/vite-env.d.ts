/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** Dirección del backend (ver .env.example). */
  readonly VITE_API_URL?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
