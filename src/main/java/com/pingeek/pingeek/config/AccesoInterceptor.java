package com.pingeek.pingeek.config;

import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AccesoInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        Object rol = req.getSession().getAttribute("rol");
        if (rol == null) {
            res.sendRedirect("/login");
            return false;
        }
        String uri = req.getRequestURI();
        String necesario = null;
        if (uri.startsWith("/cliente")) necesario = "CLIENTE";
        else if (uri.startsWith("/gestor")) necesario = "GESTOR";
        else if (uri.startsWith("/inventario")) necesario = "INVENTARIO";
        else if (uri.startsWith("/despacho")) necesario = "DESPACHADOR";
        else if (uri.startsWith("/admin")) necesario = "ADMIN";
        if (necesario != null && !necesario.equals(rol)) {
            res.sendError(403);
            return false;
        }
        return true;
    }
}