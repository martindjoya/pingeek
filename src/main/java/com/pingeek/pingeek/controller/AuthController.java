package com.pingeek.pingeek.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.pingeek.pingeek.model.*;
import com.pingeek.pingeek.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UsuarioRepository usuarios;
    private final BCryptPasswordEncoder enc = new BCryptPasswordEncoder();

    public AuthController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/")
    public String raiz() {
        return "redirect:/catalogo";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String correo, @RequestParam String clave, HttpSession session, Model model) {
        Usuario u = usuarios.findByCorreo(correo.trim()).orElse(null);
        if (u == null || !u.isActivo() || !enc.matches(clave, u.getClave())) {
            model.addAttribute("error", "Correo o contraseña incorrectos");
            return "login";
        }
        session.setAttribute("nombre", u.getNombre());
        session.setAttribute("uid", u.getId());
        session.setAttribute("rol", u.getRol().name());
        return "redirect:/inicio";
    }

    @GetMapping("/inicio")
    public String inicio(HttpSession session) {
        Object rol = session.getAttribute("rol");
        if (rol == null) return "redirect:/login";
        switch (rol.toString()) {
            case "GESTOR": return "redirect:/gestor/productos";
            case "INVENTARIO": return "redirect:/inventario/stock";
            case "DESPACHADOR": return "redirect:/despacho/pedidos";
            case "ADMIN": return "redirect:/admin/auditoria";
            default: return "redirect:/catalogo";
        }
    }

    @GetMapping("/registro")
    public String registroForm() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registro(@RequestParam String nombre, @RequestParam String correo,
                           @RequestParam String clave, Model model) {
        model.addAttribute("nombreVal", nombre);
        model.addAttribute("correoVal", correo);
        if (nombre.isBlank() || correo.isBlank()) {
            model.addAttribute("error", "DATO_OBLIGATORIO: complete nombre y correo");
            return "registro";
        }
        if (!clave.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,}$")) {
            model.addAttribute("error", "CONTRASENA_DEBIL: mínimo 8 caracteres con al menos una letra y un número");
            return "registro";
        }
        if (usuarios.existsByCorreo(correo.trim())) {
            model.addAttribute("error", "CORREO_DUPLICADO: ese correo ya está registrado");
            return "registro";
        }
        Usuario u = new Usuario();
        u.setNombre(nombre.trim());
        u.setCorreo(correo.trim());
        u.setClave(enc.encode(clave));
        u.setRol(Rol.CLIENTE);
        usuarios.save(u);
        return "redirect:/login?registrado";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}