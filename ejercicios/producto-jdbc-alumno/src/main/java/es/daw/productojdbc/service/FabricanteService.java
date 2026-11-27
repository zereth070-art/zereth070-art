package es.daw.productojdbc.service;

import es.daw.productojdbc.dto.FabricanteDTO;
import es.daw.productojdbc.exception.FabricanteConProductosException;
import es.daw.productojdbc.exception.FabricanteDuplicadoException;
import es.daw.productojdbc.exception.RecursoNoEncontradoException;
import es.daw.productojdbc.model.Fabricante;
import es.daw.productojdbc.repository.FabricanteRepository;
import es.daw.productojdbc.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FabricanteService {

    private final FabricanteRepository fabricanteRepository;
    private final ProductoRepository productoRepository;

    public FabricanteService(FabricanteRepository fabricanteRepository,
                             ProductoRepository productoRepository) {
        this.fabricanteRepository = fabricanteRepository;
        this.productoRepository = productoRepository;
    }

    public List<Fabricante> listar() {
        return fabricanteRepository.findAll();
    }

    public Fabricante buscarPorCodigo(Integer codigo) {
        return fabricanteRepository.findById(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el fabricante con código " + codigo));
    }

    public Fabricante crear(Fabricante fabricante) {
        fabricante.setNombre(fabricante.getNombre().strip());
        if (fabricanteRepository.existByNombreIgnoreCase(fabricante.getNombre())) {
            throw new FabricanteDuplicadoException(fabricante.getNombre());
        }
        fabricanteRepository.save(fabricante);
        return fabricante;
    }

    public FabricanteDTO actualizar(FabricanteDTO fabricante) {
        buscarPorCodigo(fabricante.getCodigo());
        fabricante.setNombre(fabricante.getNombre().strip());

        if (fabricanteRepository.existByNombreIgnoreCaseAndFabricanteCodigo(
                fabricante.getNombre(), fabricante.getCodigo())) {
            throw new FabricanteDuplicadoException(fabricante.getNombre());
        }

        fabricanteRepository.update(FabricanteDTO.toModelEntity(fabricante));
        return fabricante;
    }

    public void borrar(Integer codigo) {
        buscarPorCodigo(codigo);

        // Regla de negocio: comprobada aquí, antes de llegar a la BD
        if (productoRepository.existsByFabricanteCodigo(codigo)) {
            throw new FabricanteConProductosException(codigo);
        }
        fabricanteRepository.delete(codigo);
    }

}
