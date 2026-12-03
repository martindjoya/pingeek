package com.pingeek.pingeek.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelController {

    private String vista(Model m, String titulo, String texto) {
        m.addAttribute("titulo", titulo);
        m.addAttribute("texto", texto);
        return "panel";
    }

    @GetMapping("/cliente/pedidos")
    public String cliPedidos(Model m) { return vista(m, "Mis pedidos", "Disponible en el Sprint 3."); }

    @GetMapping("/gestor/productos")
    public String gesProductos(Model m) { return vista(m, "Productos", "Aquí el Gestor creará y editará productos (Sprint 2)."); }

    @GetMapping("/inventario/stock")
    public String invStock(Model m) { return vista(m, "Stock", "Aquí el Encargado registrará ingresos y ajustes (Sprint 2)."); }

    @GetMapping("/despacho/pedidos")
    public String desPedidos(Model m) { return vista(m, "Pedidos", "Aquí el Despachador cambiará el estado de los pedidos (Sprint 3)."); }

    @GetMapping("/admin/inventario")
    public String admInventario(Model m) { return vista(m, "Inventario (solo lectura)", "Consulta del inventario."); }

    @GetMapping("/admin/pedidos")
    public String admPedidos(Model m) { return vista(m, "Pedidos (solo lectura)", "Consulta de pedidos."); }

    @GetMapping("/admin/auditoria")
    public String admAuditoria(Model m) { return vista(m, "Auditoría", "Aquí se consultará la auditoría (Sprint 3)."); }
}