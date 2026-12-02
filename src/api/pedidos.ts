import type { Pedido, SolicitudPedido } from "../types";
import { http } from "./http";

// POST /api/pedidos  -> el servidor descuenta el stock y calcula descuentos y total
export function crearPedido(solicitud: SolicitudPedido): Promise<Pedido> {
  return http<Pedido>("/pedidos", { metodo: "POST", cuerpo: solicitud });
}
