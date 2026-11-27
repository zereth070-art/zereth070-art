package es.daw.productojdbc.repository;

import es.daw.productojdbc.model.Producto;

import java.util.List;

/**
 * Repositorio de productos: hereda el CRUD fijando T = Producto, ID = Integer
 * y añade las consultas propias de productos.
 */
public interface ProductoRepository extends GenericRepository<Producto, Integer> {

    List<Producto> findByFabricanteCodigo(Integer codigoFabricante);
    /** ¿Hay algún producto de este fabricante? Lo usa FabricanteService antes de borrar. */
    boolean existsByFabricanteCodigo(Integer codigoFabricante);
}
