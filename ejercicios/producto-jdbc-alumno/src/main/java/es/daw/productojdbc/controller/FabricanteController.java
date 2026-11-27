package es.daw.productojdbc.controller;

import es.daw.productojdbc.dto.FabricanteDTO;
import es.daw.productojdbc.exception.FabricanteConProductosException;
import es.daw.productojdbc.exception.FabricanteDuplicadoException;
import es.daw.productojdbc.model.Fabricante;
import es.daw.productojdbc.service.FabricanteService;
// RETO 2: importamos también el servicio de productos
import es.daw.productojdbc.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/fabricantes")
@RequiredArgsConstructor
public class FabricanteController {

    private final FabricanteService fabricanteService;

    // RETO 2: el controlador necesita también el servicio de productos
    // para pedirle la lista de productos de un fabricante concreto.
    private final ProductoService productoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("fabricantes", fabricanteService.listar());
        return "fabricantes/lista";

    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("fabricanteDto", new FabricanteDTO());
        return "fabricantes/formulario";
    }

    @GetMapping("/editar/{codigo}")
    public String editar(@PathVariable Integer codigo, Model model) {
        model.addAttribute("fabricanteDto", FabricanteDTO.toDto(fabricanteService.buscarPorCodigo(codigo)));
        return "fabricantes/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("fabricanteDto") FabricanteDTO fabricanteDto,
                          BindingResult result,
                          RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "fabricantes/formulario";
        }

        try {
            if (fabricanteDto.getCodigo() == null) {
                Fabricante fabricante = fabricanteService.crear(FabricanteDTO.toModelEntity(fabricanteDto));
                redirectAttributes.addFlashAttribute("mensaje",
                        "Fabricante creado con código " + fabricante.getCodigo());
            } else {
                fabricanteService.actualizar(fabricanteDto);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Fabricante " + fabricanteDto.getCodigo() + " actualizado");
            }
        } catch (FabricanteDuplicadoException e) {
            result.rejectValue("nombre", "duplicado", e.getMessage());
            return "fabricantes/formulario";
        }
        return "redirect:/fabricantes";
    }

    @PostMapping("/borrar/{codigo}")
    public String borrar(@PathVariable Integer codigo,
                         RedirectAttributes redirectAttributes) {
        try {
            fabricanteService.borrar(codigo);
            redirectAttributes.addFlashAttribute("mensaje", "Fabricante " + codigo + " borrado");
        } catch (FabricanteConProductosException e) {
            // Regla de negocio incumplida: avisamos en el listado, no es una página de error
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/fabricantes";
    }
    // RETO 2: GET /fabricantes/{codigo}/productos
    // {codigo} es una variable de ruta y llega al método como @PathVariable.
    @GetMapping("/{codigo}/productos")
    public String productosDelFabricante(@PathVariable Integer codigo, Model model) {

        // 1) El fabricante se usa para el título de la página.
        //    Si no existe, buscarPorCodigo lanza RecursoNoEncontradoException -> 404.
        model.addAttribute("fabricante", fabricanteService.buscarPorCodigo(codigo));

        // 2) La lista de productos se pide a ProductoService (regla de negocio).
        //    ProductoService delega en ProductoRepository.findByFabricanteCodigo(...).
        model.addAttribute("productos", productoService.listarPorFabricante(codigo));

        // 3) Vista que pinta la tabla: src/main/resources/templates/fabricantes/productos.html
        return "fabricantes/productos";
    }


}
