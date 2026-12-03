package com.pingeek.pingeek.config;

import java.util.Locale;

/** Utilidad de formato (no es una capa de servicio): pesos colombianos con punto de miles. */
public final class Formato {

    private Formato() {
    }

    public static String dinero(int valor) {
        return "$" + String.format(Locale.US, "%,d", valor).replace(',', '.');
    }
}