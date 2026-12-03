package com.pingeek.pingeek.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import com.pingeek.pingeek.model.*;
import com.pingeek.pingeek.repository.*;

@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final CodigoDescuentoRepository codigos;
    private final PedidoRepository pedidos;

    public DataLoader(UsuarioRepository usuarios, CategoriaRepository categorias, ProductoRepository productos,
                      CodigoDescuentoRepository codigos, PedidoRepository pedidos) {
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.productos = productos;
        this.codigos = codigos;
        this.pedidos = pedidos;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() == 0) {
            BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
            crear("Cliente Demo", "cliente@pingeek.com", Rol.CLIENTE, enc);
            crear("Gestor Demo", "gestor@pingeek.com", Rol.GESTOR, enc);
            crear("Inventario Demo", "inventario@pingeek.com", Rol.INVENTARIO, enc);
            crear("Despachador Demo", "despachador@pingeek.com", Rol.DESPACHADOR, enc);
            crear("Admin Demo", "admin@pingeek.com", Rol.ADMIN, enc);
        }
        if (categorias.count() == 0) {
            String[] cats = {"Pines", "Stickers", "Llaveros", "Camisetas", "Figuras"};
            String[] sing = {"Pin", "Sticker", "Llavero", "Camiseta", "Figura"};
            String[] estilos = {"Pixel", "Galactico", "Neon", "Retro", "Cosmico", "Dragon"};
            for (int c = 0; c < cats.length; c++) {
                Categoria cat = new Categoria();
                cat.setNombre(cats[c]);
                categorias.save(cat);
                for (int i = 0; i < estilos.length; i++) {
                    Producto p = new Producto();
                    String nombre = sing[c] + " " + estilos[i];
                    p.setNombre(nombre);
                    p.setDescripcion(nombre + ": diseno propio de PinGeek, ideal para coleccionistas geek.");
                    p.setPrecio(5000 + c * 4000 + i * 1500);
                    p.setStock(i == 5 ? 0 : 5 + i * 3);
                    p.setImagen("https://placehold.co/400x300/6f42c1/ffffff?text=" + nombre.replace(" ", "+"));
                    p.setActivo(true);
                    p.setCategoria(cat);
                    productos.save(p);
                }
            }
        }
        if (codigos.count() == 0) {
            codigos.save(codigo("PINGEEK10", 10, LocalDate.now(ZoneOffset.UTC).plusMonths(6)));
            codigos.save(codigo("GEEK20", 20, LocalDate.now(ZoneOffset.UTC).plusMonths(6)));
            codigos.save(codigo("VENCIDO5", 5, LocalDate.now(ZoneOffset.UTC).minusDays(30)));
        }
        if (pedidos.count() == 0) {
            crearPedidosDemo();
        }
    }

    private void crear(String nombre, String correo, Rol rol, BCryptPasswordEncoder enc) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setClave(enc.encode("Clave1234"));
        u.setRol(rol);
        u.setActivo(true);
        usuarios.save(u);
    }

    private CodigoDescuento codigo(String texto, int porcentaje, LocalDate hasta) {
        CodigoDescuento c = new CodigoDescuento();
        c.setCodigo(texto);
        c.setPorcentaje(porcentaje);
        c.setVigenteHasta(hasta);
        c.setActivo(true);
        return c;
    }

    /** Cuatro pedidos ficticios del cliente de prueba, uno por estado, para poder demostrar el flujo. */
    private void crearPedidosDemo() {
        Usuario cliente = usuarios.findByCorreo("cliente@pingeek.com").orElse(null);
        List<Producto> lista = productos.findAll(Sort.by("id"));
        if (cliente == null || lista.size() < 5) return;
        LocalDateTime ahora = LocalDateTime.now(ZoneOffset.UTC);
        Producto galactico = lista.get(1);
        Producto neon = lista.get(2);
        Producto retro = lista.get(3);
        Producto cosmico = lista.get(4);

        demo(cliente, EstadoPedido.ENTREGADO, ahora.minusDays(6), "Bucaramanga", null, 0,
                new Producto[]{galactico, neon}, new int[]{2, 1});
        demo(cliente, EstadoPedido.ENVIADO, ahora.minusDays(3), "Floridablanca", null, 0,
                new Producto[]{retro, cosmico}, new int[]{1, 1});
        demo(cliente, EstadoPedido.EN_PREPARACION, ahora.minusDays(1), "Piedecuesta", null, 0,
                new Producto[]{neon}, new int[]{3});
        demo(cliente, EstadoPedido.PAGADO, ahora.minusHours(2), "Bucaramanga", "PINGEEK10", 10,
                new Producto[]{cosmico}, new int[]{1});
    }

    private void demo(Usuario cliente, EstadoPedido estado, LocalDateTime fecha, String ciudad,
                      String codigo, int porcentaje, Producto[] ps, int[] cantidades) {
        Pedido p = new Pedido();
        p.setCliente(cliente);
        p.setFecha(fecha);
        p.setEstado(estado);
        p.setNombreEnvio(cliente.getNombre());
        p.setDireccion("Calle 10 # 5-20");
        p.setCiudad(ciudad);
        p.setTelefono("3000000000");
        int sub = 0;
        for (int i = 0; i < ps.length; i++) {
            Producto pr = ps[i];
            DetallePedido d = new DetallePedido();
            d.setPedido(p);
            d.setProductoId(pr.getId());
            d.setNombreProducto(pr.getNombre());
            d.setPrecioUnitario(pr.getPrecio());
            d.setCantidad(cantidades[i]);
            p.getDetalles().add(d);
            sub += pr.getPrecio() * cantidades[i];
            pr.setStock(Math.max(0, pr.getStock() - cantidades[i]));
            productos.save(pr);
        }
        int desc = porcentaje == 0 ? 0 : (int) Math.round(sub * porcentaje / 100.0);
        int envio = (sub - desc) >= 120000 ? 0 : 10000;
        p.setSubtotal(sub);
        p.setDescuento(desc);
        p.setCodigoDescuento(codigo);
        p.setEnvio(envio);
        p.setTotal(sub - desc + envio);
        p.setEstadoActualizadoPor(estado == EstadoPedido.PAGADO ? cliente.getNombre() : "Despachador Demo");
        p.setEstadoActualizadoEn(fecha);
        pedidos.save(p);
    }
}