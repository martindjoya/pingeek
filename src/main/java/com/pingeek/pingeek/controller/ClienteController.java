package com.pingeek.pingeek.controller;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.pingeek.pingeek.config.Formato;
import com.pingeek.pingeek.model.*;
import com.pingeek.pingeek.repository.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    private static final int MAX_UNIDADES = 10;
    private static final int COSTO_ENVIO = 10000;
    private static final int ENVIO_GRATIS_DESDE = 120000;
    private static final String TARJETA_RECHAZADA = "4000000000000002";

    private final ProductoRepository productos;
    private final PedidoRepository pedidos;
    private final UsuarioRepository usuarios;
    private final CodigoDescuentoRepository codigos;
    private final AuditoriaRepository auditorias;
    private final MovimientoStockRepository movimientos;

    public ClienteController(ProductoRepository productos, PedidoRepository pedidos, UsuarioRepository usuarios,
                             CodigoDescuentoRepository codigos, AuditoriaRepository auditorias,
                             MovimientoStockRepository movimientos) {
        this.productos = productos;
        this.pedidos = pedidos;
        this.usuarios = usuarios;
        this.codigos = codigos;
        this.auditorias = auditorias;
        this.movimientos = movimientos;
    }

    private record Totales(List<ItemCarrito> items, int subtotal, int descuento, int envio, int total,
                           CodigoDescuento codigo) {
    }

    // ---------- utilidades ----------
    @SuppressWarnings("unchecked")
    private Map<Long, Integer> carrito(HttpSession s) {
        Map<Long, Integer> c = (Map<Long, Integer>) s.getAttribute("carrito");
        if (c == null) {
            c = new LinkedHashMap<>();
            s.setAttribute("carrito", c);
        }
        return c;
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> envioSesion(HttpSession s) {
        return (Map<String, String>) s.getAttribute("envio");
    }

    private Map<String, String> datosPara(HttpSession s) {
        Map<String, String> d = envioSesion(s);
        if (d != null) return d;
        Map<String, String> nuevo = new HashMap<>();
        nuevo.put("nombre", String.valueOf(s.getAttribute("nombre")));
        nuevo.put("direccion", "");
        nuevo.put("ciudad", "");
        nuevo.put("telefono", "");
        return nuevo;
    }

    private Long uid(HttpSession s) {
        return (Long) s.getAttribute("uid");
    }

    private String quien(HttpSession s) {
        return s.getAttribute("nombre") + " (" + s.getAttribute("rol") + ")";
    }

    private List<ItemCarrito> items(Map<Long, Integer> c) {
        List<ItemCarrito> lista = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : c.entrySet()) {
            Producto p = productos.findById(e.getKey()).orElse(null);
            if (p != null) lista.add(new ItemCarrito(p, e.getValue()));
        }
        return lista;
    }

    private int subtotal(List<ItemCarrito> lista) {
        int t = 0;
        for (ItemCarrito i : lista) t += i.getSubtotal();
        return t;
    }

    /** El envío se calcula sobre el subtotal YA descontado (regla RN-12). */
    private int costoEnvio(int base) {
        return base >= ENVIO_GRATIS_DESDE ? 0 : COSTO_ENVIO;
    }

    private int descuentoDe(CodigoDescuento c, int sub) {
        return c == null ? 0 : (int) Math.round(sub * c.getPorcentaje() / 100.0);
    }

    private String validarCantidad(Producto p, int total) {
        if (p == null || !p.isActivo()) return "PRODUCTO_NO_DISPONIBLE: el producto ya no está disponible";
        if (total > p.getStock()) return "STOCK_INSUFICIENTE: Disponible: " + p.getStock();
        if (total > MAX_UNIDADES) return "LIMITE_EXCEDIDO: máximo " + MAX_UNIDADES + " unidades por producto";
        return null;
    }

    private String faltante(String nombre, String direccion, String ciudad, String telefono) {
        if (nombre.trim().isEmpty()) return "nombre";
        if (direccion.trim().isEmpty()) return "dirección";
        if (ciudad.trim().isEmpty()) return "ciudad";
        if (telefono.trim().isEmpty()) return "teléfono";
        return null;
    }

    private Totales calcular(HttpSession s) {
        List<ItemCarrito> lista = items(carrito(s));
        int sub = subtotal(lista);
        CodigoDescuento cod = null;
        Object guardado = s.getAttribute("codigo");
        if (guardado != null) {
            cod = codigos.findByCodigoIgnoreCase(guardado.toString()).orElse(null);
            if (cod == null || !cod.estaVigente()) {
                s.removeAttribute("codigo");
                cod = null;
            }
        }
        int desc = descuentoDe(cod, sub);
        int env = lista.isEmpty() ? 0 : costoEnvio(sub - desc);
        return new Totales(lista, sub, desc, env, sub - desc + env, cod);
    }

    private void cargarResumen(Model m, Totales t, HttpSession s) {
        m.addAttribute("items", t.items());
        m.addAttribute("subtotal", t.subtotal());
        m.addAttribute("descuento", t.descuento());
        m.addAttribute("envio", t.envio());
        m.addAttribute("total", t.total());
        m.addAttribute("datos", datosPara(s));
        if (t.codigo() != null) {
            m.addAttribute("codigo", t.codigo().getCodigo());
            m.addAttribute("porcentaje", t.codigo().getPorcentaje());
        }
    }

    private void movimiento(Producto p, String tipo, int cantidad, String motivo, HttpSession s, LocalDateTime fecha) {
        MovimientoStock mv = new MovimientoStock();
        mv.setProducto(p);
        mv.setUsuario(String.valueOf(s.getAttribute("nombre")));
        mv.setFecha(fecha);
        mv.setTipo(tipo);
        mv.setCantidad(cantidad);
        mv.setMotivo(motivo);
        mv.setStockResultante(p.getStock());
        movimientos.save(mv);
    }

    // ---------- carrito (HU-06) ----------
    @GetMapping("/carrito")
    public String ver(HttpSession s, Model m) {
        List<ItemCarrito> lista = items(carrito(s));
        int total = subtotal(lista);
        m.addAttribute("items", lista);
        m.addAttribute("total", total);
        m.addAttribute("faltaEnvio", Math.max(0, ENVIO_GRATIS_DESDE - total));
        m.addAttribute("pctEnvio", Math.min(100, total * 100 / ENVIO_GRATIS_DESDE));
        return "carrito";
    }

    @PostMapping("/carrito/agregar")
    public String agregar(@RequestParam Long id, @RequestParam(defaultValue = "1") int cantidad,
                          HttpSession s, RedirectAttributes ra) {
        Producto p = productos.findById(id).orElse(null);
        Map<Long, Integer> c = carrito(s);
        int total = c.getOrDefault(id, 0) + cantidad;
        String err = cantidad <= 0 ? "CANTIDAD_INVALIDA: la cantidad debe ser mayor que 0" : validarCantidad(p, total);
        if (err != null) {
            ra.addFlashAttribute("error", err);
            return "redirect:/producto/" + id;
        }
        c.put(id, total);
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/carrito/cambiar")
    public String cambiar(@RequestParam Long id, @RequestParam int cantidad, HttpSession s, RedirectAttributes ra) {
        Map<Long, Integer> c = carrito(s);
        if (!c.containsKey(id)) return "redirect:/cliente/carrito";
        if (cantidad <= 0) {
            c.remove(id);
            return "redirect:/cliente/carrito";
        }
        String err = validarCantidad(productos.findById(id).orElse(null), cantidad);
        if (err != null) {
            ra.addFlashAttribute("error", err);
        } else {
            c.put(id, cantidad);
        }
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/carrito/quitar")
    public String quitar(@RequestParam Long id, HttpSession s) {
        carrito(s).remove(id);
        return "redirect:/cliente/carrito";
    }

    // ---------- envío y resumen (HU-07) ----------
    @GetMapping("/checkout")
    public String checkout(HttpSession s, Model m) {
        if (carrito(s).isEmpty()) return "redirect:/catalogo";
        m.addAttribute("datos", datosPara(s));
        return "checkout";
    }

    @PostMapping("/resumen")
    public String guardarEnvio(@RequestParam(defaultValue = "") String nombre,
                               @RequestParam(defaultValue = "") String direccion,
                               @RequestParam(defaultValue = "") String ciudad,
                               @RequestParam(defaultValue = "") String telefono,
                               HttpSession s, Model m) {
        if (carrito(s).isEmpty()) return "redirect:/catalogo";
        Map<String, String> d = new HashMap<>();
        d.put("nombre", nombre.trim());
        d.put("direccion", direccion.trim());
        d.put("ciudad", ciudad.trim());
        d.put("telefono", telefono.trim());
        String falta = faltante(nombre, direccion, ciudad, telefono);
        if (falta != null) {
            m.addAttribute("datos", d);
            m.addAttribute("error", "DATO_OBLIGATORIO: falta el campo " + falta);
            return "checkout";
        }
        s.setAttribute("envio", d);
        return "redirect:/cliente/resumen";
    }

    @GetMapping("/resumen")
    public String resumen(HttpSession s, Model m) {
        if (carrito(s).isEmpty()) return "redirect:/catalogo";
        if (envioSesion(s) == null) return "redirect:/cliente/checkout";
        cargarResumen(m, calcular(s), s);
        return "resumen";
    }

    // ---------- código de descuento (HU-13) ----------
    @PostMapping("/descuento")
    public String aplicarCodigo(@RequestParam(defaultValue = "") String codigo, HttpSession s, RedirectAttributes ra) {
        if (carrito(s).isEmpty()) return "redirect:/catalogo";
        String texto = codigo.trim();
        if (s.getAttribute("codigo") != null) {
            ra.addFlashAttribute("error", "CODIGO_INVALIDO: este pedido ya tiene un código aplicado. Quítalo para usar otro.");
            return "redirect:/cliente/resumen";
        }
        CodigoDescuento c = texto.isEmpty() ? null : codigos.findByCodigoIgnoreCase(texto).orElse(null);
        if (c == null) {
            ra.addFlashAttribute("error", "CODIGO_INVALIDO: el código no existe");
        } else if (!c.estaVigente()) {
            ra.addFlashAttribute("error", "CODIGO_INVALIDO: el código está vencido");
        } else {
            s.setAttribute("codigo", c.getCodigo());
            ra.addFlashAttribute("ok", "Código " + c.getCodigo() + " aplicado: " + c.getPorcentaje() + "% de descuento");
        }
        return "redirect:/cliente/resumen";
    }

    @PostMapping("/descuento/quitar")
    public String quitarCodigo(HttpSession s) {
        s.removeAttribute("codigo");
        return "redirect:/cliente/resumen";
    }

    // ---------- pago simulado (HU-08) ----------
    @PostMapping("/pagar")
    @Transactional
    public String pagar(@RequestParam(defaultValue = "") String tarjeta, HttpSession s, Model m, RedirectAttributes ra) {
        Map<Long, Integer> c = carrito(s);
        if (c.isEmpty()) return "redirect:/catalogo";
        Long uid = uid(s);
        if (uid == null) return "redirect:/login";
        Map<String, String> datosEnvio = envioSesion(s);
        if (datosEnvio == null) return "redirect:/cliente/checkout";

        boolean teniaCodigo = s.getAttribute("codigo") != null;
        Totales t = calcular(s);
        if (teniaCodigo && t.codigo() == null) {
            ra.addFlashAttribute("error", "CODIGO_INVALIDO: el código ya no está vigente. Quitamos el descuento, revisa el total.");
            return "redirect:/cliente/resumen";
        }

        // Pasarela simulada: el número de tarjeta NO se guarda en ninguna parte
        if (tarjeta.trim().equals(TARJETA_RECHAZADA)) {
            cargarResumen(m, t, s);
            m.addAttribute("error", "Pago rechazado: la tarjeta fue rechazada. El stock y el carrito no cambiaron.");
            return "resumen";
        }

        // Bloquear productos en orden para evitar choques entre dos compras simultáneas
        Map<Long, Producto> bloqueados = new LinkedHashMap<>();
        for (Long pid : new TreeSet<>(c.keySet())) {
            Producto p = productos.bloquear(pid).orElse(null);
            int cant = c.get(pid);
            if (p == null || !p.isActivo()) {
                ra.addFlashAttribute("error", "PRODUCTO_NO_DISPONIBLE: un producto del carrito ya no está disponible");
                return "redirect:/cliente/carrito";
            }
            if (p.getStock() < cant) {
                ra.addFlashAttribute("error", "STOCK_INSUFICIENTE: " + p.getNombre() + " - Disponible: " + p.getStock());
                return "redirect:/cliente/carrito";
            }
            bloqueados.put(pid, p);
        }

        // Con los productos ya bloqueados se recalculan los valores finales
        int sub = 0;
        for (Map.Entry<Long, Producto> e : bloqueados.entrySet()) {
            sub += e.getValue().getPrecio() * c.get(e.getKey());
        }
        int desc = descuentoDe(t.codigo(), sub);
        int env = costoEnvio(sub - desc);
        LocalDateTime ahora = LocalDateTime.now(ZoneOffset.UTC);

        Pedido ped = new Pedido();
        ped.setCliente(usuarios.findById(uid).orElse(null));
        ped.setFecha(ahora);
        ped.setEstado(EstadoPedido.PAGADO);
        ped.setNombreEnvio(datosEnvio.get("nombre"));
        ped.setDireccion(datosEnvio.get("direccion"));
        ped.setCiudad(datosEnvio.get("ciudad"));
        ped.setTelefono(datosEnvio.get("telefono"));
        ped.setSubtotal(sub);
        ped.setDescuento(desc);
        ped.setCodigoDescuento(t.codigo() == null ? null : t.codigo().getCodigo());
        ped.setEnvio(env);
        ped.setTotal(sub - desc + env);
        ped.setEstadoActualizadoPor(String.valueOf(s.getAttribute("nombre")));
        ped.setEstadoActualizadoEn(ahora);

        int unidades = 0;
        for (Map.Entry<Long, Producto> e : bloqueados.entrySet()) {
            Producto p = e.getValue();
            int cant = c.get(e.getKey());
            p.setStock(p.getStock() - cant);
            productos.save(p);

            DetallePedido d = new DetallePedido();
            d.setPedido(ped);
            d.setProductoId(p.getId());
            d.setNombreProducto(p.getNombre());
            d.setPrecioUnitario(p.getPrecio());
            d.setCantidad(cant);
            ped.getDetalles().add(d);
            unidades += cant;
        }
        pedidos.save(ped);

        for (Map.Entry<Long, Producto> e : bloqueados.entrySet()) {
            movimiento(e.getValue(), "VENTA", -c.get(e.getKey()), "Venta del pedido #" + ped.getId(), s, ahora);
        }
        String extra = ped.getCodigoDescuento() == null ? "" : ", código " + ped.getCodigoDescuento() + " (-" + Formato.dinero(desc) + ")";
        auditorias.save(Auditoria.de(quien(s), "PEDIDO_PAGADO", "Pedido #" + ped.getId(),
                "Total " + Formato.dinero(ped.getTotal()) + ", " + unidades + " unidades" + extra));

        c.clear();
        s.removeAttribute("codigo");
        s.removeAttribute("envio");
        return "redirect:/cliente/confirmacion/" + ped.getId();
    }

    @GetMapping("/confirmacion/{id}")
    public String confirmacion(@PathVariable Long id, HttpSession s, Model m) {
        Pedido p = pedidos.findById(id).orElse(null);
        if (p == null || p.getCliente() == null || !p.getCliente().getId().equals(uid(s))) {
            return "redirect:/catalogo";
        }
        m.addAttribute("pedido", p);
        return "confirmacion";
    }

    // ---------- historial de pedidos (HU-09) ----------
    @GetMapping("/pedidos")
    public String misPedidos(HttpSession s, Model m) {
        Long uid = uid(s);
        if (uid == null) return "redirect:/login";
        m.addAttribute("pedidos", pedidos.findByClienteIdOrderByFechaDesc(uid));
        return "mis-pedidos";
    }

    @GetMapping("/pedidos/{id}")
    public String detalle(@PathVariable Long id, HttpSession s, Model m) {
        Pedido p = pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Long uid = uid(s);
        if (p.getCliente() == null || uid == null || !p.getCliente().getId().equals(uid)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        m.addAttribute("pedido", p);
        m.addAttribute("volver", "/cliente/pedidos");
        m.addAttribute("volverTexto", "Mis pedidos");
        m.addAttribute("puedeCancelar", p.isCancelable());
        return "pedido-detalle";
    }

    // ---------- cancelación (HU-11) ----------
    @PostMapping("/pedidos/{id}/cancelar")
    @Transactional
    public String cancelar(@PathVariable Long id, HttpSession s, RedirectAttributes ra) {
        Long uid = uid(s);
        if (uid == null) return "redirect:/login";
        Pedido p = pedidos.bloquear(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (p.getCliente() == null || !p.getCliente().getId().equals(uid)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (p.getEstado() != EstadoPedido.PAGADO) {
            ra.addFlashAttribute("error", "NO_CANCELABLE: el pedido #" + id + " está en estado "
                    + p.getEstado().getEtiqueta() + " y ya no se puede cancelar.");
            return "redirect:/cliente/pedidos";
        }

        LocalDateTime ahora = LocalDateTime.now(ZoneOffset.UTC);
        List<DetallePedido> lista = new ArrayList<>(p.getDetalles());
        lista.sort(Comparator.comparing(DetallePedido::getProductoId));
        StringBuilder repuesto = new StringBuilder();
        for (DetallePedido d : lista) {
            Producto pr = productos.bloquear(d.getProductoId()).orElse(null);
            if (pr == null) continue;
            pr.setStock(pr.getStock() + d.getCantidad());
            productos.save(pr);
            movimiento(pr, "CANCELACION", d.getCantidad(), "Cancelación del pedido #" + id, s, ahora);
            if (repuesto.length() > 0) repuesto.append(", ");
            repuesto.append(d.getCantidad()).append(" x ").append(d.getNombreProducto());
        }

        p.setEstado(EstadoPedido.CANCELADO);
        p.setEstadoActualizadoPor(String.valueOf(s.getAttribute("nombre")));
        p.setEstadoActualizadoEn(ahora);
        pedidos.save(p);
        auditorias.save(Auditoria.de(quien(s), "PEDIDO_CANCELADO", "Pedido #" + id,
                "Estado: PAGADO -> CANCELADO. Stock repuesto: " + repuesto));

        ra.addFlashAttribute("ok", "Pedido #" + id + " cancelado. Devolvimos las unidades al inventario.");
        return "redirect:/cliente/pedidos";
    }
}