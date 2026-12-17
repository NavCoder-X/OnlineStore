package model;

import java.util.Objects;
import java.util.Locale;

public class Categoria {
    private final String tipo;

    public Categoria(String tipo) {
        if(tipo == null || tipo.isBlank())
            throw new IllegalArgumentException("Tipo Categoria non valido");
        this.tipo = tipo;
    }

    public String getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Categoria categoria)) return false;
        return Objects.equals(
                tipo.toLowerCase(Locale.ROOT), categoria.tipo.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(tipo.toLowerCase(Locale.ROOT));
    }

}
