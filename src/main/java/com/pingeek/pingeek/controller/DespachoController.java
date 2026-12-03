package com.pingeek.pingeek.controller;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.pingeek.pingeek.model.*;
import com.pingeek.pingeek.repository.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/despacho/pedidos")
public class DespachoController {

    private final PedidoRepository pedidos;
    private final AuditoriaRepository auditorias;

    public DespachoController(PedidoRepository pedidos, AuditoriaRepository auditorias) {
        this.pedidos = pedidos;
        this.auditorias = auditorias;
    }

    @GetMapping
    public String lista(@RequestParam(defaultValue = "") String estado, Model m) {
        List<Pedido> todos = pedidos.findAllByOrderByFechaDesc();
        long porPreparar = todos.stream().filter(p -> p.getEstado() == EstadoPedido.PAGADO).count();
        long enPreparacion = todos.stream().filter(p -> p.getEstado() == EstadoPedido.EN_PREPARACION).count();
        long enviados = todos.stream().filter(p -> p.getEstado() == EstadoPedido.ENVIADO).count();
        List<Pedido> filtrados = estado.isEmpty() ? todos
                : todos.stream().filter(p -> p.getEstado().name().equals(estado)).toList();

        m.addAttribute("pedidos", filtrados);
        m.addAttribute("estadoSel", estado);
        m.addAttribute("estados", List.of(EstadoPedido.PAGADO, EstadoPedido.EN_PREPARACION, EstadoPedido.ENVIADO,
                EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO));
        m.addAttribute("destinos", List.of(EstadoPedido.EN_PREPARACION, EstadoPedido.ENVIADO, EstadoPedido.ENTREGADO));
        m.addAttribute("porPreparar", porPreparar);
        m.addAttribute("enPreparacion", enPreparacion);
        m.addAttribute("enviados", enviados);
        return "despacho-pedidos";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model m) {
        Pedido p = pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        m.addAttribute("pedido", p);
        m.addAttribute("volver", "/despacho/pedidos");
        m.addAttribute("volverTexto", "Pedidos");
        m.addAttribute("puedeCancelar", false);
        return "pedido-detalle";
    }

    @PostMapping("/{id}/estado")
    @Transactional
    public String cambiar(@PathVariable Long id, @RequestParam String nuevo,
                          @RequestParam(defaultValue = "") String filtro,
                          HttpSession session, RedirectAttributes ra) {
        ra.addAttribute("estado", filtro);
        Pedido p = pedidos.bloquear(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        EstadoPedido anterior = p.getEstado();

        EstadoPedido destino;
        try {
            destino = EstadoPedido.valueOf(nuevo);
        } catch (IllegalArgumentException e) {
            destino = null;
        }
        EstadoPedido permitido = p.getSiguienteEstado();
        if (destino == null || permitido == null || destino != permitido) {
            String texto = permitido == null
                    ? "El pedido #" + id + " está " + anterior.getEtiqueta() + " y ya no admite cambios."
                    : "No se puede pasar el pedido #" + id + " de " + anterior.getEtiqueta() + " a "
                      + (destino == null ? nuevo : destino.getEtiqueta()) + ". El siguiente paso permitido es "
                      + permitido.getEtiqueta() + ".";
            ra.addFlashAttribute("error", "ESTADO_INVALIDO: " + texto);
            return "redirect:/despacho/pedidos";
        }

        String usuario = session.getAttribute("nombre") + " (" + session.getAttribute("rol") + ")";
        p.setEstado(destino);
        p.setEstadoActualizadoPor(String.valueOf(session.getAttribute("nombre")));
        p.setEstadoActualizadoEn(LocalDateTime.now(ZoneOffset.UTC));
        pedidos.save(p);
        auditorias.save(Auditoria.de(usuario, "PEDIDO_ESTADO", "Pedido #" + id,
                "Estado: " + anterior.name() + " -> " + destino.name()));

        ra.addFlashAttribute("ok", "Pedido #" + id + " ahora está " + destino.getEtiqueta());
        return "redirect:/despacho/pedidos";
    }
}