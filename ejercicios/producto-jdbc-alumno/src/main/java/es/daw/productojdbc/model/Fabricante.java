package es.daw.productojdbc.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Fila de la tabla FABRICANTE.
 * POJO sin anotaciones de persistencia: el mapeo fila → objeto lo hacemos a mano con JDBC.
 * (Las anotaciones de validación son para el formulario web, no para la BD).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Fabricante {

    private Integer codigo;

    public Integer getCodigo() {
        return codigo;
    }

    public void setCodigo(Integer codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    private String nombre;
}