package es.daw.productojdbc.dto;


import es.daw.productojdbc.model.Fabricante;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class FabricanteDTO {
    @NotBlank(message = "El fabricante no puede estar vacio")
    @Size(max = 100, message = "Maximo 100 caracteres")
    private String nombre;
    private Integer codigo;
    /** Producto (modelo) → formulario (vista). Se usa al editar. */
    public static FabricanteDTO toDto(Fabricante f) {
        FabricanteDTO fabricanteDTO = new FabricanteDTO();
        fabricanteDTO.setCodigo(f.getCodigo());
        fabricanteDTO.setNombre(f.getNombre());
        return fabricanteDTO;
    }

    /** Formulario (vista) → Fabricante (modelo). */
    public static Fabricante toModelEntity(FabricanteDTO dto) {
        return new Fabricante(dto.getCodigo(), dto.getNombre());
    }


}
