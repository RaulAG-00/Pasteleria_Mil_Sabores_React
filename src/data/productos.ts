import type { CategoriaInfo } from "../types";

// Categorías del Home y anclas del catálogo.
export const CATEGORIAS: CategoriaInfo[] = [
  { slug: "tortas-cuadradas", etiqueta: "Tortas Cuadradas", categoria: "Tortas Cuadradas", icono: "🎂" },
  { slug: "tortas-circulares", etiqueta: "Tortas Circulares", categoria: "Tortas Circulares", icono: "🍰" },
  { slug: "individuales", etiqueta: "Individuales", categoria: "Postres Individuales", icono: "🧁" },
  { slug: "sin-azucar", etiqueta: "Sin Azúcar", categoria: "Productos Sin Azúcar", icono: "🍊" },
  { slug: "tradicional", etiqueta: "Tradicional", categoria: "Pastelería Tradicional", icono: "🥧" },
  { slug: "sin-gluten", etiqueta: "Sin Gluten", categoria: "Productos Sin Gluten", icono: "🌾" },
  { slug: "vegana", etiqueta: "Vegana", categoria: "Productos Veganos", icono: "🌱" },
  { slug: "especiales", etiqueta: "Especiales", categoria: "Tortas Especiales", icono: "🎉" },
];

export const CODIGOS_DESTACADOS: string[] = ["TT002", "PI002", "PSA002"];
