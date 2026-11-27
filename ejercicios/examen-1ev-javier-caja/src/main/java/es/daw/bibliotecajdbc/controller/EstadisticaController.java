package es.daw.bibliotecajdbc.controller;

import es.daw.bibliotecajdbc.dto.EstadisticaAutorDto;
import es.daw.bibliotecajdbc.service.AutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/estadisticas")
@RequiredArgsConstructor
public class EstadisticaController {

    private final AutorService autorService;

    @GetMapping
    public String estadisticas(Model model) {
        List<EstadisticaAutorDto> estadisticas = autorService.obtenerEstadisticas();
        model.addAttribute("estadisticas", estadisticas);
        return "estadisticas";
    }
}
