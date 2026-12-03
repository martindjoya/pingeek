package com.pingeek.pingeek.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Usuario cliente;
    private LocalDateTime fecha;
    @Enumerated(EnumType.STRING)
    private EstadoPedido estado;
    private String nombreEnvio;
    private String direccion;
    private String ciudad;
    private String telefono;
    private int subtotal;
    private int descuento;
    private String codigoDescuento;
    private int envio;
    private int total;
    private String estadoActualizadoPor;
    private LocalDateTime estadoActualizadoEn;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    private List<DetallePedido> detalles = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuario getCliente() { return cliente; }
    public void setCliente(Usuario cliente) { this.cliente = cliente; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public String getNombreEnvio() { return nombreEnvio; }
    public void setNombreEnvio(String nombreEnvio) { this.nombreEnvio = nombreEnvio; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public int getSubtotal() { return subtotal; }
    public void setSubtotal(int subtotal) { this.subtotal = subtotal; }
    public int getDescuento() { return descuento; }
    public void setDescuento(int descuento) { this.descuento = descuento; }
    public String getCodigoDescuento() { return codigoDescuento; }
    public void setCodigoDescuento(String codigoDescuento) { this.codigoDescuento = codigoDescuento; }
    public int getEnvio() { return envio; }
    public void setEnvio(int envio) { this.envio = envio; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public String getEstadoActualizadoPor() { return estadoActualizadoPor; }
    public void setEstadoActualizadoPor(String estadoActualizadoPor) { this.estadoActualizadoPor = estadoActualizadoPor; }
    public LocalDateTime getEstadoActualizadoEn() { return estadoActualizadoEn; }
    public void setEstadoActualizadoEn(LocalDateTime estadoActualizadoEn) { this.estadoActualizadoEn = estadoActualizadoEn; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }

    // ---- ayudas para las vistas (no son columnas) ----

    /** Único paso permitido desde el estado actual, o null si ya no hay cambios posibles. */
    public EstadoPedido getSiguienteEstado() {
        if (estado == EstadoPedido.PAGADO) return EstadoPedido.EN_PREPARACION;
        if (estado == EstadoPedido.EN_PREPARACION) return EstadoPedido.ENVIADO;
        if (estado == EstadoPedido.ENVIADO) return EstadoPedido.ENTREGADO;
        return null;
    }

    /** 1 = pagado ... 4 = entregado; 0 si está cancelado o pendiente. */
    public int getProgreso() {
        if (estado == EstadoPedido.PAGADO) return 1;
        if (estado == EstadoPedido.EN_PREPARACION) return 2;
        if (estado == EstadoPedido.ENVIADO) return 3;
        if (estado == EstadoPedido.ENTREGADO) return 4;
        return 0;
    }

    public boolean isCancelable() {
        return estado == EstadoPedido.PAGADO;
    }

    public int getUnidades() {
        int n = 0;
        for (DetallePedido d : detalles) n += d.getCantidad();
        return n;
    }
}