package com.pingeek.pingeek.model;

public enum EstadoPedido {
    PENDIENTE_PAGO("Pendiente de pago"),
    PAGADO("Pagado"),
    EN_PREPARACION("En preparación"),
    ENVIADO("Enviado"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}