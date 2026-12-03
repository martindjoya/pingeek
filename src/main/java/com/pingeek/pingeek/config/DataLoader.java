package com.pingeek.pingeek.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import com.pingeek.pingeek.model.*;
import com.pingeek.pingeek.repository.*;

@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public DataLoader(UsuarioRepository usuarios, CategoriaRepository categorias, ProductoRepository productos) {
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.productos = productos;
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
}