package es.daw.productojdbc.repository;

import es.daw.productojdbc.model.Fabricante;

public interface FabricanteRepository extends GenericRepository<Fabricante, Integer> {
    //------------ RETO 3 ---------------------

    boolean existByNombreIgnoreCase(String nombre);

    boolean existByNombreIgnoreCaseAndFabricanteCodigo(String nombre, Integer codigo);
}
