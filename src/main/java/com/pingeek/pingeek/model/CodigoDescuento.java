package com.pingeek.pingeek.model;

import java.time.LocalDate;
import java.time.ZoneOffset;
import jakarta.persistence.*;

@Entity
@Table(name = "codigos_descuento")
public class CodigoDescuento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String codigo;
    private int porcentaje;
    private LocalDate vigenteHasta;
    private boolean activo = true;

    public boolean estaVigente() {
        return activo && vigenteHasta != null && !vigenteHasta.isBefore(LocalDate.now(ZoneOffset.UTC));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public int getPorcentaje() { return porcentaje; }
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }
    public LocalDate getVigenteHasta() { return vigenteHasta; }
    public void setVigenteHasta(LocalDate vigenteHasta) { this.vigenteHasta = vigenteHasta; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}