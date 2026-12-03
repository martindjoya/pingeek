package com.pingeek.pingeek.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.pingeek.pingeek.config.Formato;
import com.pingeek.pingeek.config.UploadConfig;
import com.pingeek.pingeek.model.*;
import com.pingeek.pingeek.repository.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/gestor/productos")
public class GestorController {

    private static final long MAX_FOTO = 5L * 1024 * 1024;
    private static final Map<String, String> TIPOS = Map.of(
            "image/png", ".png",
            "image/jpeg", ".jpg",
            "image/webp", ".webp",
            "image/gif", ".gif");

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final AuditoriaRepository auditorias;

    public GestorController(ProductoRepository productos, CategoriaRepository categorias,
                            AuditoriaRepository auditorias) {
        this.productos = productos;
        this.categorias = categorias;
        this.auditorias = auditorias;
    }

    private String quien(HttpSession s) {
        return s.getAttribute("nombre") + " (" + s.getAttribute("rol") + ")";
    }

    @GetMapping
    public String lista(Model m) {
        m.addAttribute("productos", productos.findAll(Sort.by("id")));
        return "gestor-productos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model m) {
        m.addAttribute("p", new Producto());
        m.addAttribute("categorias", categorias.findAll());
        return "gestor-form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model m) {
        Producto p = productos.findById(id).orElse(null);
        if (p == null) return "redirect:/gestor/productos";
        m.addAttribute("p", p);
        m.addAttribute("categorias", categorias.findAll());
        return "gestor-form";
    }

    private String formConError(Model m, String error, Long id, String nombre, String descripcion,
                                String imagen, int precio, Categoria cat) {
        Producto vista = new Producto();
        vista.setId(id);
        vista.setNombre(nombre.trim());
        vista.setDescripcion(descripcion.trim());
        vista.setImagen(imagen);
        vista.setPrecio(precio);
        vista.setCategoria(cat);
        m.addAttribute("error", error);
        m.addAttribute("p", vista);
        m.addAttribute("categorias", categorias.findAll());
        return "gestor-form";
    }

    private String guardarFoto(MultipartFile foto) throws IOException {
        Files.createDirectories(UploadConfig.CARPETA);
        String archivo = UUID.randomUUID() + TIPOS.get(foto.getContentType());
        try (InputStream in = foto.getInputStream()) {
            Files.copy(in, UploadConfig.CARPETA.resolve(archivo));
        }
        return "/uploads/" + archivo;
    }

    private void borrarFoto(String ruta) {
        if (ruta == null || !ruta.startsWith("/uploads/")) return;
        try {
            Files.deleteIfExists(UploadConfig.CARPETA.resolve(Paths.get(ruta).getFileName().toString()));
        } catch (IOException e) {
            // si no se puede borrar la foto vieja no pasa nada, solo queda un archivo suelto
        }
    }

    @PostMapping("/guardar")
    @Transactional
    public String guardar(@RequestParam(required = false) Long id,
                          @RequestParam(defaultValue = "") String nombre,
                          @RequestParam(defaultValue = "") String descripcion,
                          @RequestParam(required = false) Long categoria,
                          @RequestParam(defaultValue = "") String precio,
                          @RequestParam(required = false) MultipartFile foto,
                          HttpSession session, Model m, RedirectAttributes ra) {
        int valor;
        try {
            valor = Integer.parseInt(precio.trim().replace(".", ""));
        } catch (NumberFormatException e) {
            valor = 0;
        }
        Categoria cat = categoria == null ? null : categorias.findById(categoria).orElse(null);
        Producto existente = id == null ? null : productos.findById(id).orElse(null);
        String imagenActual = existente == null || existente.getImagen() == null ? "" : existente.getImagen();
        boolean hayFoto = foto != null && !foto.isEmpty();
        String tipo = hayFoto && foto.getContentType() != null ? foto.getContentType().toLowerCase() : "";

        // Primero se valida con variables sueltas: no se toca la entidad hasta que todo esté bien
        String error = null;
        if (nombre.trim().isEmpty() || cat == null) {
            error = "DATO_OBLIGATORIO: nombre y categoría son obligatorios";
        } else if (valor <= 0) {
            error = "PRECIO_INVALIDO: el precio debe ser mayor que 0";
        } else if (!hayFoto && imagenActual.isEmpty()) {
            error = "IMAGEN_OBLIGATORIA: sube una foto del producto";
        } else if (hayFoto && !TIPOS.containsKey(tipo)) {
            error = "IMAGEN_INVALIDA: la foto debe ser PNG, JPG, WEBP o GIF";
        } else if (hayFoto && foto.getSize() > MAX_FOTO) {
            error = "IMAGEN_MUY_GRANDE: la foto no puede pesar más de 5 MB";
        }
        if (error != null) {
            return formConError(m, error, id, nombre, descripcion, imagenActual, valor, cat);
        }

        String rutaNueva = null;
        if (hayFoto) {
            try {
                rutaNueva = guardarFoto(foto);
            } catch (IOException e) {
                return formConError(m, "IMAGEN_INVALIDA: no se pudo guardar la foto, intenta de nuevo",
                        id, nombre, descripcion, imagenActual, valor, cat);
            }
        }

        Producto p = existente != null ? existente : new Producto();
        boolean esNuevo = p.getId() == null;
        int precioAnterior = p.getPrecio();
        String fotoAnterior = p.getImagen();
        p.setNombre(nombre.trim());
        p.setDescripcion(descripcion.trim());
        p.setImagen(rutaNueva != null ? rutaNueva : imagenActual);
        p.setPrecio(valor);
        p.setCategoria(cat);
        productos.save(p);
        if (rutaNueva != null && !esNuevo) borrarFoto(fotoAnterior);

        String detalle;
        if (esNuevo) {
            detalle = "Precio " + Formato.dinero(valor) + ", categoria " + cat.getNombre();
        } else if (precioAnterior != valor) {
            detalle = "Precio " + Formato.dinero(precioAnterior) + " -> " + Formato.dinero(valor);
        } else {
            detalle = "Datos del producto actualizados";
        }
        if (rutaNueva != null && !esNuevo) detalle += " (foto nueva)";
        auditorias.save(Auditoria.de(quien(session), esNuevo ? "PRODUCTO_CREADO" : "PRODUCTO_EDITADO",
                "Producto #" + p.getId() + " " + p.getNombre(), detalle));

        ra.addFlashAttribute("ok", "Producto guardado correctamente");
        return "redirect:/gestor/productos";
    }

    @PostMapping("/{id}/estado")
    @Transactional
    public String estado(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Producto p = productos.findById(id).orElse(null);
        if (p != null) {
            p.setActivo(!p.isActivo());
            productos.save(p);
            auditorias.save(Auditoria.de(quien(session), p.isActivo() ? "PRODUCTO_ACTIVADO" : "PRODUCTO_DESACTIVADO",
                    "Producto #" + p.getId() + " " + p.getNombre(),
                    p.isActivo() ? "Vuelve a mostrarse en el catalogo" : "Se oculta del catalogo"));
            ra.addFlashAttribute("ok", p.isActivo() ? "Producto activado" : "Producto desactivado");
        }
        return "redirect:/gestor/productos";
    }
}