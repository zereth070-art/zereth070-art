package es.daw.bibliotecajdbc;

import es.daw.bibliotecajdbc.controller.EstadisticaController;
import es.daw.bibliotecajdbc.controller.LibroController;
import es.daw.bibliotecajdbc.dto.EstadisticaAutorDto;
import es.daw.bibliotecajdbc.dto.FiltroLibrosDto;
import es.daw.bibliotecajdbc.dto.LibroDto;
import es.daw.bibliotecajdbc.exception.SinEjemplaresException;
import es.daw.bibliotecajdbc.model.Libro;
import es.daw.bibliotecajdbc.repository.AutorRepository;
import es.daw.bibliotecajdbc.repository.LibroRepository;
import es.daw.bibliotecajdbc.service.AutorService;
import es.daw.bibliotecajdbc.service.LibroService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ExamenVerificationTest {

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private LibroService libroService;

    @Autowired
    private AutorService autorService;

    @Autowired
    private EstadisticaController estadisticaController;

    @Autowired
    private LibroController libroController;

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("Ejercicio 1 - Campo ejemplares existe y se lee correctamente")
    void testEjemplaresCargados() {
        Libro libro = libroService.buscarPorIsbn("9788490001479"); // Malena es un nombre de tango
        assertNotNull(libro);
        assertEquals("Malena es un nombre de tango", libro.getTitulo());
        assertEquals(2, libro.getEjemplares());
    }

    @Test
    @DisplayName("Ejercicio 1 - Validación de ejemplares entre 0 y 99")
    void testValidacionEjemplares() {
        LibroDto dtoValido0 = new LibroDto();
        dtoValido0.setIsbn("9788490009999");
        dtoValido0.setTitulo("Test");
        dtoValido0.setAutorId(1);
        dtoValido0.setFechaPublicacion(LocalDate.now());
        dtoValido0.setEjemplares(0);
        assertTrue(validator.validate(dtoValido0).isEmpty(), "0 ejemplares debe ser válido");

        LibroDto dtoValido99 = new LibroDto();
        dtoValido99.setIsbn("9788490009999");
        dtoValido99.setTitulo("Test");
        dtoValido99.setAutorId(1);
        dtoValido99.setFechaPublicacion(LocalDate.now());
        dtoValido99.setEjemplares(99);
        assertTrue(validator.validate(dtoValido99).isEmpty(), "99 ejemplares debe ser válido");

        LibroDto dtoInvalidoNegativo = new LibroDto();
        dtoInvalidoNegativo.setIsbn("9788490009999");
        dtoInvalidoNegativo.setTitulo("Test");
        dtoInvalidoNegativo.setAutorId(1);
        dtoInvalidoNegativo.setFechaPublicacion(LocalDate.now());
        dtoInvalidoNegativo.setEjemplares(-1);
        assertFalse(validator.validate(dtoInvalidoNegativo).isEmpty(), "-1 ejemplares no debe ser válido");

        LibroDto dtoInvalido100 = new LibroDto();
        dtoInvalido100.setIsbn("9788490009999");
        dtoInvalido100.setTitulo("Test");
        dtoInvalido100.setAutorId(1);
        dtoInvalido100.setFechaPublicacion(LocalDate.now());
        dtoInvalido100.setEjemplares(100);
        assertFalse(validator.validate(dtoInvalido100).isEmpty(), "100 ejemplares no debe ser válido");
    }

    @Test
    @DisplayName("Ejercicio 1 - Préstamo reduce ejemplares y falla con 0 ejemplares lanzando SinEjemplaresException")
    void testPrestamo() {
        // 'Los santos inocentes' (9788490001127) tiene 0 ejemplares
        assertThrows(SinEjemplaresException.class, () -> libroService.prestar("9788490001127"));

        // 'Malena es un nombre de tango' (9788490001479) tiene 2 ejemplares
        Libro libroAntes = libroService.buscarPorIsbn("9788490001479");
        int ejemplaresAntes = libroAntes.getEjemplares();
        assertTrue(ejemplaresAntes > 0);

        Libro libroDespues = libroService.prestar("9788490001479");
        assertEquals(ejemplaresAntes - 1, libroDespues.getEjemplares());
    }

    @Test
    @DisplayName("Ejercicio 2 - Búsqueda por título insensible a mayúsculas y solo clásicos")
    void testFiltroTituloYClasicos() {
        FiltroLibrosDto filtro = new FiltroLibrosDto();
        filtro.setTitulo("casa");
        filtro.setSoloClasicos(true);

        List<Libro> resultado = libroService.buscar(filtro);
        assertEquals(1, resultado.size());
        assertEquals("La casa verde", resultado.get(0).getTitulo());
    }

    @Test
    @DisplayName("Ejercicio 2 - Ordenar por título y límite")
    void testFiltroOrdenTituloYLimite() {
        FiltroLibrosDto filtro = new FiltroLibrosDto();
        filtro.setOrden("titulo");
        filtro.setLimite(3);

        List<Libro> resultado = libroService.buscar(filtro);
        assertEquals(3, resultado.size());
        assertEquals("Bestiario", resultado.get(0).getTitulo());
        assertEquals("Cien años de soledad", resultado.get(1).getTitulo());
        assertEquals("Cinco horas con Mario", resultado.get(2).getTitulo());
    }

    @Test
    @DisplayName("Ejercicio 2 - Validación de límite (entre 1 y 50)")
    void testValidacionLimite() {
        FiltroLibrosDto f0 = new FiltroLibrosDto();
        f0.setLimite(0);
        assertFalse(validator.validate(f0).isEmpty(), "0 no debe ser válido");

        FiltroLibrosDto f51 = new FiltroLibrosDto();
        f51.setLimite(51);
        assertFalse(validator.validate(f51).isEmpty(), "51 no debe ser válido");

        FiltroLibrosDto f1 = new FiltroLibrosDto();
        f1.setLimite(1);
        assertTrue(validator.validate(f1).isEmpty(), "1 debe ser válido");

        FiltroLibrosDto f50 = new FiltroLibrosDto();
        f50.setLimite(50);
        assertTrue(validator.validate(f50).isEmpty(), "50 debe ser válido");
    }

    @Test
    @DisplayName("Ejercicio 3 - Estadísticas por autor (Elena Poniatowska con 0 libros y 0 ejemplares)")
    void testEstadisticas() {
        List<EstadisticaAutorDto> estadisticas = autorService.obtenerEstadisticas();
        assertNotNull(estadisticas);
        assertFalse(estadisticas.isEmpty());

        // Elena Poniatowska no tiene libros
        EstadisticaAutorDto elena = estadisticas.stream()
                .filter(e -> "Elena Poniatowska".equals(e.getNombre()))
                .findFirst()
                .orElse(null);

        assertNotNull(elena, "Elena Poniatowska debe estar en las estadísticas");
        assertEquals(0, elena.getNumLibros());
        assertEquals(0, elena.getTotalEjemplares());

        // Almudena Grandes
        EstadisticaAutorDto almudena = estadisticas.stream()
                .filter(e -> "Almudena Grandes".equals(e.getNombre()))
                .findFirst()
                .orElse(null);

        assertNotNull(almudena);
        assertEquals(2, almudena.getNumLibros());
        // En data.sql: Las edades de Lulú (1) + Malena (original 2, o 1 tras el test de préstamo)
        assertTrue(almudena.getTotalEjemplares() >= 1);
    }
}
