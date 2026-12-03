package com.pingeek.pingeek.controller;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.pingeek.pingeek.model.Producto;
import com.pingeek.pingeek.repository.*;

@Controller
public class CatalogoController {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;

    public CatalogoController(ProductoRepository productos, CategoriaRepository categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "") String q,
                           @RequestParam(required = false) Long categoria, Model model) {
        Page<Producto> pagina = productos.buscar(q.trim(), categoria, PageRequest.of(page, 12, Sort.by("id")));
        model.addAttribute("pagina", pagina);
        model.addAttribute("categorias", categorias.findAll());
        model.addAttribute("q", q);
        model.addAttribute("categoriaSel", categoria);
        return "catalogo";
    }

    @GetMapping("/producto/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Producto p = productos.findById(id).orElse(null);
        if (p == null || !p.isActivo()) return "redirect:/catalogo";
        model.addAttribute("p", p);
        return "detalle";
    }
}