package es.daw.bibliotecajdbc.service;

import es.daw.bibliotecajdbc.dto.FiltroLibrosDto;
import es.daw.bibliotecajdbc.exception.IsbnDuplicadoException;
import es.daw.bibliotecajdbc.exception.RecursoNoEncontradoException;
import es.daw.bibliotecajdbc.exception.SinEjemplaresException;
import es.daw.bibliotecajdbc.model.Autor;
import es.daw.bibliotecajdbc.model.Libro;
import es.daw.bibliotecajdbc.repository.AutorRepository;
import es.daw.bibliotecajdbc.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    /** Búsqueda con todos los filtros ampliados usando API Stream. */
    public List<Libro> buscar(FiltroLibrosDto filtro) {
        var stream = libroRepository.findAll().stream();

        if (filtro != null) {
            if (filtro.getAutorId() != null) {
                stream = stream.filter(l -> l.getAutor().getId().equals(filtro.getAutorId()));
            }
            if (filtro.getAnioDesde() != null) {
                stream = stream.filter(l -> l.getFechaPublicacion().getYear() >= filtro.getAnioDesde());
            }
            if (filtro.getAnioHasta() != null) {
                stream = stream.filter(l -> l.getFechaPublicacion().getYear() <= filtro.getAnioHasta());
            }
            if (filtro.getTitulo() != null && !filtro.getTitulo().isBlank()) {
                String filtroTitulo = filtro.getTitulo().trim().toLowerCase();
                stream = stream.filter(l -> l.getTitulo().toLowerCase().contains(filtroTitulo));
            }
            if (Boolean.TRUE.equals(filtro.getSoloClasicos())) {
                LocalDate limiteClasico = LocalDate.now().minusYears(50);
                stream = stream.filter(l -> l.getFechaPublicacion().isBefore(limiteClasico));
            }

            if ("titulo".equalsIgnoreCase(filtro.getOrden())) {
                stream = stream.sorted(Comparator.comparing(Libro::getTitulo, String.CASE_INSENSITIVE_ORDER));
            } else {
                stream = stream.sorted(Comparator.comparing(Libro::getFechaPublicacion).reversed()
                        .thenComparing(Libro::getTitulo, String.CASE_INSENSITIVE_ORDER));
            }
            if (filtro.getLimite() != null && filtro.getLimite() > 0) {
                stream = stream.limit(filtro.getLimite());
            }
        }
        return stream.toList();
    }

    /** Compatibilidad hacia atrás. */
    public List<Libro> buscar(Integer autorId, Integer anioDesde, Integer anioHasta) {
        FiltroLibrosDto f = new FiltroLibrosDto();
        f.setAutorId(autorId);
        f.setAnioDesde(anioDesde);
        f.setAnioHasta(anioHasta);
        return buscar(f);
    }

    public Libro buscarPorIsbn(String isbn) {
        return libroRepository.findByIsbn(isbn)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el libro con ISBN " + isbn));
    }

    public Libro crear(Libro libro) {
        // Regla de negocio: el ISBN no se puede repetir
        if (libroRepository.findByIsbn(libro.getIsbn()).isPresent()) {
            throw new IsbnDuplicadoException(libro.getIsbn());
        }
        prepararParaGuardar(libro);
        libroRepository.save(libro);
        return libro;
    }

    /**
     * El libro llega del mapper sin id, porque el DTO no lo lleva.
     * Lo localizamos por ISBN para recuperar su id, que es lo que usa el repositorio.
     */
    public Libro actualizar(Libro libro) {
        Libro existente = buscarPorIsbn(libro.getIsbn());
        libro.setId(existente.getId());
        prepararParaGuardar(libro);
        libroRepository.update(libro);
        return libro;
    }

    public void borrar(String isbn) {
        Libro libro = buscarPorIsbn(isbn);
        libroRepository.delete(libro.getId());
    }

    public Libro prestar(String isbn) {
        Libro libro = buscarPorIsbn(isbn);
        if (libro.getEjemplares() <= 0) {
            throw new SinEjemplaresException(libro.getTitulo());
        }
        libro.setEjemplares(libro.getEjemplares() - 1);
        libroRepository.update(libro);
        return libro;
    }

    // Reglas comunes a crear y actualizar
    private void prepararParaGuardar(Libro libro) {
        libro.setTitulo(libro.getTitulo().trim());

        // Regla de negocio: el autor tiene que existir
        Integer autorId = libro.getAutor().getId();
        Autor autor = autorRepository.findById(autorId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el autor indicado"));
        libro.setAutor(autor);   // ahora lleva también el nombre
    }
}
