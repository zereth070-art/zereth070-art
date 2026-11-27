package es.daw.bibliotecajdbc.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Filtros del listado de libros. Todos son opcionales. */
@Data
@NoArgsConstructor
public class FiltroLibrosDto {

    private Integer autorId;

    @Min(value = 1000, message = "{filtro.anio.rango}")
    @Max(value = 2100, message = "{filtro.anio.rango}")
    private Integer anioDesde;

    @Min(value = 1000, message = "{filtro.anio.rango}")
    @Max(value = 2100, message = "{filtro.anio.rango}")
    private Integer anioHasta;

    private String titulo;

    @Min(value = 1, message = "{filtro.limite.rango}")
    @Max(value = 50, message = "{filtro.limite.rango}")
    private Integer limite;

    private String orden = "fecha";

    private Boolean soloClasicos;
}
