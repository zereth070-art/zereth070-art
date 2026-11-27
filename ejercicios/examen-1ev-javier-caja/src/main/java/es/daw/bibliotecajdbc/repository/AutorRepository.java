package es.daw.bibliotecajdbc.repository;

import es.daw.bibliotecajdbc.dto.EstadisticaAutorDto;
import es.daw.bibliotecajdbc.model.Autor;

import java.util.List;

public interface AutorRepository extends GenericRepository<Autor, Integer> {

    List<EstadisticaAutorDto> findEstadisticas();
}
