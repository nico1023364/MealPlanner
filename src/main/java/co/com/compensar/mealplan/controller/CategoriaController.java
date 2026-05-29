package co.com.compensar.mealplan.controller;

import co.com.compensar.mealplan.model.Categoria;
import co.com.compensar.mealplan.repository.CategoriaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Catálogo de categorías de ingredientes")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository cr) {
        this.categoriaRepository = cr;
    }

    @Operation(summary = "Lista todas las categorías de ingredientes")
    @GetMapping
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }
}
