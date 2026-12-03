package com.pingeek.pingeek.controller;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.pingeek.pingeek.model.*;
import com.pingeek.pingeek.repository.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/inventario/stock")
public class InventarioController {

    private final ProductoRepository productos;
    private final MovimientoStockRepository movimientos;
    private final AuditoriaRepository auditorias;

    public InventarioController(ProductoRepository productos, MovimientoStockRepository movimientos,
                                AuditoriaRepository auditorias) {
        this.productos = productos;
        this.movimientos = movimientos;
        this.auditorias = auditorias;
    }

    @GetMapping
    public String lista(Model m) {
        m.addAttribute("productos", productos.findAll(Sort.by("id")));
        m.addAttribute("movimientos", movimientos.findTop10ByOrderByIdDesc());
        return "inventario-stock";
    }

    @PostMapping("/{id}")
    @Transactional
    public String registrar(@PathVariable Long id,
                            @RequestParam String tipo,
                            @RequestParam int cantidad,
                            @RequestParam(defaultValue = "") String motivo,
                            HttpSession session, RedirectAttributes ra) {
        Producto p = productos.bloquear(id).orElse(null);
        if (p == null) return "redirect:/inventario/stock";
        if (!tipo.equals("INGRESO")) tipo = "AJUSTE";

        if (motivo.trim().isEmpty()) {
            ra.addFlashAttribute("error", "MOTIVO_OBLIGATORIO: escribe el motivo del movimiento");
            return "redirect:/inventario/stock";
        }
        if (cantidad == 0 || (tipo.equals("INGRESO") && cantidad < 0)) {
            ra.addFlashAttribute("error", "CANTIDAD_INVALIDA: un ingreso debe ser mayor que 0 y un ajuste distinto de 0");
            return "redirect:/inventario/stock";
        }
        int anterior = p.getStock();
        int nuevo = anterior + cantidad;
        if (nuevo < 0) {
            ra.addFlashAttribute("error", "STOCK_NEGATIVO: el stock no puede quedar negativo. Actual: " + anterior);
            return "redirect:/inventario/stock";
        }
        p.setStock(nuevo);
        productos.save(p);

        String usuario = String.valueOf(session.getAttribute("nombre"));
        MovimientoStock mov = new MovimientoStock();
        mov.setProducto(p);
        mov.setUsuario(usuario);
        mov.setFecha(LocalDateTime.now(ZoneOffset.UTC));
        mov.setTipo(tipo);
        mov.setCantidad(cantidad);
        mov.setMotivo(motivo.trim());
        mov.setStockResultante(nuevo);
        movimientos.save(mov);

        auditorias.save(Auditoria.de(usuario + " (" + session.getAttribute("rol") + ")", "STOCK_" + tipo,
                "Producto #" + p.getId() + " " + p.getNombre(),
                "Stock " + anterior + " -> " + nuevo + ". Motivo: " + motivo.trim()));

        ra.addFlashAttribute("ok", "Stock actualizado: " + p.getNombre() + " ahora tiene " + nuevo);
        return "redirect:/inventario/stock";
    }
}