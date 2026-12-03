package com.pingeek.pingeek.model;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.hibernate.annotations.Immutable;
import jakarta.persistence.*;

/** Registro de auditoría. Es inmutable: solo se crea, nunca se edita ni se borra. */
@Entity
@Immutable
@Table(name = "auditoria")
public class Auditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime fecha;
    private String usuario;
    private String accion;
    private String objeto;
    @Column(length = 500)
    private String detalle;

    protected Auditoria() {
    }

    public static Auditoria de(String usuario, String accion, String objeto, String detalle) {
        Auditoria a = new Auditoria();
        a.fecha = LocalDateTime.now(ZoneOffset.UTC);
        a.usuario = usuario;
        a.accion = accion;
        a.objeto = objeto;
        a.detalle = detalle != null && detalle.length() > 500 ? detalle.substring(0, 500) : detalle;
        return a;
    }

    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public String getUsuario() { return usuario; }
    public String getAccion() { return accion; }
    public String getObjeto() { return objeto; }
    public String getDetalle() { return detalle; }
}