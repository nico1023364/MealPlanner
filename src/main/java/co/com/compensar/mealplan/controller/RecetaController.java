package co.com.compensar.mealplan.controller;

import co.com.compensar.mealplan.dto.RecetaRequest;
import co.com.compensar.mealplan.model.Receta;
import co.com.compensar.mealplan.service.RecetaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recetas")
@Tag(name = "Recetas", description = "CRUD de recetas del usuario autenticado")
public class RecetaController {

    private final RecetaService recetaService;

    public RecetaController(RecetaService rs) {
        this.recetaService = rs;
    }

    @Operation(summary = "Lista las recetas del usuario autenticado")
    @GetMapping
    public List<Receta> listar() {
        return recetaService.listarDelUsuario();
    }

    @Operation(summary = "Obtiene una receta por id")
    @GetMapping("/{id}")
    public Receta obtener(@PathVariable Long id) {
        return recetaService.obtener(id);
    }

    @Operation(summary = "Crea una nueva receta con sus ingredientes y pasos")
    @PostMapping
    public ResponseEntity<Receta> crear(@Valid @RequestBody RecetaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recetaService.crear(req));
    }

    @Operation(summary = "Actualiza una receta existente")
    @PutMapping("/{id}")
    public Receta actualizar(@PathVariable Long id, @Valid @RequestBody RecetaRequest req) {
        return recetaService.actualizar(id, req);
    }

    @Operation(summary = "Elimina una receta")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        recetaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Marca/desmarca una receta como favorita")
    @PutMapping("/{id}/favorita")
    public Receta toggleFavorita(@PathVariable Long id) {
        return recetaService.toggleFavorita(id);
    }
}
