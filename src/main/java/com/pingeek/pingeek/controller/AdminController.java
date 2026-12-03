package com.pingeek.pingeek.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.pingeek.pingeek.model.*;
import com.pingeek.pingeek.repository.*;

/** El administrador solo consulta: no hay ninguna acción que cree, edite o borre datos. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductoRepository productos;
    private final MovimientoStockRepository movimientos;
    private final PedidoRepository pedidos;
    private final AuditoriaRepository auditorias;

    public AdminController(ProductoRepository productos, MovimientoStockRepository movimientos,
                           PedidoRepository pedidos, AuditoriaRepository auditorias) {
        this.productos = productos;
        this.movimientos = movimientos;
        this.pedidos = pedidos;
        this.auditorias = auditorias;
    }

    @GetMapping("/inventario")
    public String inventario(Model m) {
        List<Producto> lista = productos.findAll(Sort.by("id"));
        long activos = lista.stream().filter(Producto::isActivo).count();
        long agotados = lista.stream().filter(p -> p.isActivo() && p.getStock() == 0).count();
        long bajos = lista.stream().filter(p -> p.isActivo() && p.getStock() > 0 && p.getStock() <= 5).count();
        m.addAttribute("productos", lista);
        m.addAttribute("movimientos", movimientos.findTop10ByOrderByIdDesc());
        m.addAttribute("activos", activos);
        m.addAttribute("agotados", agotados);
        m.addAttribute("bajos", bajos);
        return "admin-inventario";
    }

    @GetMapping("/pedidos")
    public String listaPedidos(@RequestParam(defaultValue = "") String estado, Model m) {
        List<Pedido> todos = pedidos.findAllByOrderByFechaDesc();
        int ventas = 0;
        long cancelados = 0;
        long entregados = 0;
        for (Pedido p : todos) {
            if (p.getEstado() == EstadoPedido.CANCELADO) {
                cancelados++;
            } else {
                ventas += p.getTotal();
            }
            if (p.getEstado() == EstadoPedido.ENTREGADO) entregados++;
        }
        List<Pedido> filtrados = estado.isEmpty() ? todos
                : todos.stream().filter(p -> p.getEstado().name().equals(estado)).toList();

        m.addAttribute("pedidos", filtrados);
        m.addAttribute("estadoSel", estado);
        m.addAttribute("estados", List.of(EstadoPedido.PAGADO, EstadoPedido.EN_PREPARACION, EstadoPedido.ENVIADO,
                EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO));
        m.addAttribute("totalPedidos", todos.size());
        m.addAttribute("ventas", ventas);
        m.addAttribute("cancelados", cancelados);
        m.addAttribute("entregados", entregados);
        return "admin-pedidos";
    }

    @GetMapping("/pedidos/{id}")
    public String detallePedido(@PathVariable Long id, Model m) {
        Pedido p = pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        m.addAttribute("pedido", p);
        m.addAttribute("volver", "/admin/pedidos");
        m.addAttribute("volverTexto", "Pedidos");
        m.addAttribute("puedeCancelar", false);
        return "pedido-detalle";
    }

    @GetMapping("/auditoria")
    public String verAuditoria(@RequestParam(defaultValue = "") String usuario,
                               @RequestParam(defaultValue = "") String accion,
                               @RequestParam(defaultValue = "") String desde,
                               @RequestParam(defaultValue = "") String hasta,
                               @RequestParam(defaultValue = "0") int page, Model m) {
        LocalDate d = fecha(desde);
        LocalDate h = fecha(hasta);
        LocalDateTime ini = d == null ? LocalDateTime.of(2000, 1, 1, 0, 0) : d.atStartOfDay();
        LocalDateTime fin = h == null ? LocalDateTime.of(2100, 1, 1, 0, 0) : h.plusDays(1).atStartOfDay();
        Page<Auditoria> pagina = auditorias.filtrar(usuario.trim(), accion.trim(), ini, fin,
                PageRequest.of(Math.max(page, 0), 15));

        m.addAttribute("pagina", pagina);
        m.addAttribute("acciones", auditorias.acciones());
        m.addAttribute("fUsuario", usuario.trim());
        m.addAttribute("fAccion", accion.trim());
        m.addAttribute("fDesde", d == null ? "" : d.toString());
        m.addAttribute("fHasta", h == null ? "" : h.toString());
        return "admin-auditoria";
    }

    private LocalDate fecha(String texto) {
        try {
            return texto == null || texto.isBlank() ? null : LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}