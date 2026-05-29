package co.com.compensar.mealplan.controller;

import co.com.compensar.mealplan.dto.IngredienteRequest;
import co.com.compensar.mealplan.model.Ingrediente;
import co.com.compensar.mealplan.service.IngredienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ingredientes")
@Tag(name = "Ingredientes", description = "CRUD de ingredientes")
public class IngredienteController {

    private final IngredienteService ingredienteService;

    public IngredienteController(IngredienteService is) {
        this.ingredienteService = is;
    }

    @Operation(summary = "Lista todos los ingredientes")
    @GetMapping
    public List<Ingrediente> listar() {
        return ingredienteService.listar();
    }

    @Operation(summary = "Obtiene un ingrediente por id")
    @GetMapping("/{id}")
    public Ingrediente obtener(@PathVariable Long id) {
        return ingredienteService.obtener(id);
    }

    @Operation(summary = "Crea un nuevo ingrediente")
    @PostMapping
    public ResponseEntity<Ingrediente> crear(@Valid @RequestBody IngredienteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredienteService.crear(req));
    }

    @Operation(summary = "Actualiza un ingrediente existente")
    @PutMapping("/{id}")
    public Ingrediente actualizar(@PathVariable Long id, @Valid @RequestBody IngredienteRequest req) {
        return ingredienteService.actualizar(id, req);
    }

    @Operation(summary = "Elimina un ingrediente")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ingredienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
