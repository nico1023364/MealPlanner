package co.com.compensar.mealplan.controller;

import co.com.compensar.mealplan.dto.ComidaRequest;
import co.com.compensar.mealplan.model.ComidaProgramada;
import co.com.compensar.mealplan.service.ComidaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comidas")
@Tag(name = "Comidas Programadas", description = "Asignación de recetas a días del plan semanal")
public class ComidaController {

    private final ComidaService comidaService;

    public ComidaController(ComidaService cs) {
        this.comidaService = cs;
    }

    @Operation(summary = "Lista las comidas programadas de un plan")
    @GetMapping
    public List<ComidaProgramada> listar(@RequestParam Long planId) {
        return comidaService.listarPorPlan(planId);
    }

    @Operation(summary = "Obtiene una comida programada por id")
    @GetMapping("/{id}")
    public ComidaProgramada obtener(@PathVariable Long id) {
        return comidaService.obtener(id);
    }

    @Operation(summary = "Asigna una receta a un día y tipo de comida del plan")
    @PostMapping
    public ResponseEntity<ComidaProgramada> asignar(@Valid @RequestBody ComidaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comidaService.asignar(req));
    }

    @Operation(summary = "Modifica una comida programada existente")
    @PutMapping("/{id}")
    public ComidaProgramada modificar(@PathVariable Long id, @Valid @RequestBody ComidaRequest req) {
        return comidaService.modificar(id, req);
    }

    @Operation(summary = "Elimina una comida programada del plan")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        comidaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
